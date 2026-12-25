import { getApps } from "https://www.gstatic.com/firebasejs/11.1.0/firebase-app.js";
import { getAuth, onAuthStateChanged } from "https://www.gstatic.com/firebasejs/11.1.0/firebase-auth.js";
import { getFirestore, doc, setDoc, onSnapshot, updateDoc, serverTimestamp } from "https://www.gstatic.com/firebasejs/11.1.0/firebase-firestore.js";

const FIRESTORE_DB_ID = "ai-studio-android-amordiar-1a8c6604-314f-4792-bf00-a9ec158ac92f";
const RUNAWAY_HOURS = 48;
const DECEASED_HOURS = 96;
const PET91_STORAGE_KEY = "amor_diario_pet91_state";
const PET91_MUTE_KEY = "amor_diario_pet91_sfx_muted";
const PETCOOP_STORAGE_KEY = "amor_diario_petcoop_state";
const PETCOOP_GOAL = 100;
const PETCOOP_REWARD = "Aurora Real ✨";

function currentIsoWeekKey(nowMs = Date.now()) {
  const d = new Date(nowMs);
  const target = new Date(Date.UTC(d.getFullYear(), d.getMonth(), d.getDate()));
  const dayNum = target.getUTCDay() || 7;
  target.setUTCDate(target.getUTCDate() + 4 - dayNum);
  const yearStart = new Date(Date.UTC(target.getUTCFullYear(), 0, 1));
  const weekNo = Math.ceil((((target - yearStart) / 86400000) + 1) / 7);
  return `${target.getUTCFullYear()}-W${String(weekNo).padStart(2, "0")}`;
}

function loadLocalCoop() {
  const wk = currentIsoWeekKey();
  try {
    const raw = localStorage.getItem(PETCOOP_STORAGE_KEY);
    const parsed = raw ? JSON.parse(raw) : null;
    if (parsed && parsed.weekKey === wk) return parsed;
  } catch { /* ignore */ }
  return { weekKey: wk, goal: PETCOOP_GOAL, contributions: {}, seenIds: [], equippedEffect: false, updatedAtMs: 0 };
}

function saveLocalCoop(s) {
  try { localStorage.setItem(PETCOOP_STORAGE_KEY, JSON.stringify(s)); } catch { /* ignore */ }
}

function coopTotal(s) {
  return Object.values(s?.contributions || {}).reduce((a, b) => a + Math.max(0, Number(b) || 0), 0);
}

// Exact match with PetSpecies in Android LoveModels.kt
const SPECIES = [
  { key: "chick", name: "Pollito", emoji: "🐥" },
  { key: "kitty", name: "Gatito", emoji: "🐱" },
  { key: "puppy", name: "Perrito", emoji: "🐶" },
  { key: "bunny", name: "Conejito", emoji: "🐰" },
  { key: "bear", name: "Osito", emoji: "🐻" },
  { key: "fox", name: "Zorrito", emoji: "🦊" },
  { key: "panda", name: "Panda", emoji: "🐼" },
  { key: "koala", name: "Koala", emoji: "🐨" },
  { key: "penguin", name: "Pingüino", emoji: "🐧" },
  { key: "otter", name: "Nutria", emoji: "🦦" },
  { key: "lion", name: "Leoncito", emoji: "🦁" },
  { key: "hamster", name: "Hámster", emoji: "🐹" },
  { key: "owl", name: "Búho", emoji: "🦉" },
  { key: "dino", name: "Dinosaurio", emoji: "🦖" },
  { key: "seal", name: "Foca", emoji: "🦭" },
  { key: "gray_bear", name: "Oso gris", emoji: "🐻", filter: "grayscale(0.95) brightness(0.96) contrast(1.06)" }
];
const SPECIES_MAP = Object.fromEntries(SPECIES.map((s) => [s.key, s]));

// Exact match with PetOutfit in Android LoveModels.kt
const OUTFITS = [
  { key: "crown", name: "Corona Real", emoji: "👑" },
  { key: "bow", name: "Moñito Rosa", emoji: "🎀" },
  { key: "flower", name: "Flor Sakura", emoji: "🌸" },
  { key: "star", name: "Collar Estrella", emoji: "⭐" },
  { key: "heart", name: "Collar Corazón", emoji: "💖" },
  { key: "scarf", name: "Bufanda Cálida", emoji: "🧣" },
  { key: "glasses", name: "Lentes Cool", emoji: "🕶️" },
  { key: "butterfly", name: "Mariposa", emoji: "🦋" },
  { key: "heart_glasses", name: "Lentes Corazón", emoji: "😍" },
  { key: "tophat", name: "Sombrero", emoji: "🎩" },
  { key: "chef_hat", name: "Gorro Chef", emoji: "👨‍🍳" },
  { key: "headphones", name: "Audífonos", emoji: "🎧" },
  { key: "cozy_sweater", name: "Suéter Amor", emoji: "🧶" },
  { key: "explorer_hat", name: "Sombrero Viajero", emoji: "🧭" },
  { key: "hero_cape", name: "Capa Héroe", emoji: "🦸" },
  { key: "angel_wings", name: "Alas Celestiales", emoji: "🪽" },
  { key: "vault_suit", name: "Traje Refugio", emoji: "🛡️" }
];
const OUTFIT_MAP = Object.fromEntries(OUTFITS.map((o) => [o.key, o]));

const ACTION_DURATIONS = {
  eating: 2200,
  bathing: 2600,
  playing: 2200,
  curing: 2400
};
const ACTION_LABELS = {
  eating: "Comiendo 🍓",
  bathing: "Bañándose 🫧",
  sleeping: "Durmiendo 😴",
  playing: "Jugando 🎾",
  curing: "Curándose 💊",
  sick: "Enfermito 🤒",
  idle: "Tranquilo 🐾"
};

const clamp = (v, min, max) => Math.min(max, Math.max(min, Math.round(v)));

// Dedicated independent WebAudio SFX channel for Pet 9.1 (cooldown + mute)
const petSfx = (() => {
  let ctx = null;
  let muted = false;
  const lastMs = {};
  try { muted = localStorage.getItem(PET91_MUTE_KEY) === "1"; } catch { /* ignore */ }

  function ensureCtx() {
    if (ctx) return ctx;
    const AudioCtx = window.AudioContext || window.webkitAudioContext;
    if (!AudioCtx) return null;
    try { ctx = new AudioCtx(); } catch { return null; }
    return ctx;
  }

  function tone(freq, durSec, type = "sine", delay = 0, vol = 0.14) {
    const c = ensureCtx();
    if (!c) return;
    if (c.state === "suspended") c.resume().catch(() => {});
    const now = c.currentTime + delay;
    const osc = c.createOscillator();
    const gain = c.createGain();
    osc.type = type;
    osc.frequency.setValueAtTime(freq, now);
    gain.gain.setValueAtTime(0.0001, now);
    gain.gain.exponentialRampToValueAtTime(vol, now + 0.015);
    gain.gain.exponentialRampToValueAtTime(0.0001, now + durSec);
    osc.connect(gain);
    gain.connect(c.destination);
    osc.start(now);
    osc.stop(now + durSec + 0.02);
  }

  return {
    isMuted: () => muted,
    toggleMute: () => {
      muted = !muted;
      try { localStorage.setItem(PET91_MUTE_KEY, muted ? "1" : "0"); } catch { /* ignore */ }
      if (!muted) tone(620, 0.08, "sine", 0, 0.1);
      return muted;
    },
    play: (kind) => {
      if (muted) return;
      const now = Date.now();
      const cd = kind === "tap" ? 90 : (kind === "seal" || kind === "gray_bear") ? 700 : 200;
      if (lastMs[kind] && now - lastMs[kind] < cd) return;
      lastMs[kind] = now;
      if (kind === "eat") { tone(420, 0.08, "triangle", 0, 0.16); tone(320, 0.08, "triangle", 0.09, 0.14); tone(510, 0.1, "sine", 0.18, 0.16); }
      else if (kind === "bath") { tone(680, 0.07, "sine", 0, 0.12); tone(920, 0.08, "sine", 0.08, 0.12); tone(1220, 0.1, "sine", 0.16, 0.11); }
      else if (kind === "sleep") { tone(392, 0.16, "sine", 0, 0.1); tone(330, 0.2, "sine", 0.17, 0.08); tone(262, 0.26, "sine", 0.36, 0.06); }
      else if (kind === "play") { tone(523, 0.08, "triangle", 0, 0.14); tone(659, 0.08, "triangle", 0.09, 0.15); tone(784, 0.12, "sine", 0.18, 0.16); }
      else if (kind === "sick") { tone(310, 0.14, "sawtooth", 0, 0.08); tone(230, 0.2, "sawtooth", 0.15, 0.07); }
      else if (kind === "cure") { tone(523, 0.09, "sine", 0, 0.14); tone(659, 0.09, "sine", 0.1, 0.14); tone(784, 0.1, "sine", 0.2, 0.15); tone(1046, 0.22, "sine", 0.3, 0.16); }
      else if (kind === "win") { tone(523, 0.09, "triangle", 0, 0.15); tone(659, 0.09, "triangle", 0.09, 0.16); tone(784, 0.1, "triangle", 0.18, 0.16); tone(1046, 0.25, "sine", 0.28, 0.18); }
      else if (kind === "seal") {
        // Seal: playful rising chirp-bark double call
        tone(540, 0.08, "triangle", 0, 0.14);
        tone(760, 0.1, "sine", 0.08, 0.15);
        tone(620, 0.07, "triangle", 0.19, 0.12);
        tone(860, 0.12, "sine", 0.27, 0.15);
      } else if (kind === "gray_bear") {
        // Gray Bear: warm low cozy double grumble
        tone(142, 0.14, "sawtooth", 0, 0.09);
        tone(118, 0.18, "triangle", 0.14, 0.13);
        tone(156, 0.12, "sine", 0.32, 0.12);
      }
      else { tone(580, 0.06, "sine", 0, 0.1); }
    }
  };
})();

function parseUnlockedOutfits(rawCsv) {
  const set = new Set(String(rawCsv || "").split(",").map((s) => s.trim()).filter(Boolean));
  set.add("crown");
  set.add("bow");
  return set;
}

function loadLocalPet91() {
  try {
    const raw = localStorage.getItem(PET91_STORAGE_KEY);
    return raw ? JSON.parse(raw) : null;
  } catch { return null; }
}

function saveLocalPet91(st) {
  try { localStorage.setItem(PET91_STORAGE_KEY, JSON.stringify(st)); } catch { /* ignore */ }
}

function applyOfflineDecay(raw, nowMs = Date.now()) {
  const base = raw || {};
  const lastTick = Number(base.lastTickAt) > 0 ? Number(base.lastTickAt) : nowMs;
  const elapsedMs = Math.min(7 * 24 * 3600000, Math.max(0, nowMs - lastTick));
  const hours = elapsedMs / 3600000;

  const hunger = clamp((base.hunger ?? 82) - Math.round(hours * 3.2), 0, 100);
  const hygiene = clamp((base.hygiene ?? 84) - Math.round(hours * 2.5), 0, 100);
  const energyDelta = base.isSleeping ? Math.round(hours * 9.0) : -Math.round(hours * 2.1);
  const energy = clamp((base.energy ?? 86) + energyDelta, 0, 100);

  const neglect = (hunger < 25 ? 1.5 : 0) + (hygiene < 25 ? 1.3 : 0) + (energy < 20 ? 0.9 : 0);
  const happiness = clamp((base.happiness ?? 88) - Math.round(hours * (0.9 + neglect)), 0, 100);
  const healthDelta = neglect > 0 ? -Math.round(hours * neglect * 2.4) : (hunger >= 55 && hygiene >= 55 && !base.isSick ? Math.round(hours * 1.4) : 0);
  const health = clamp((base.health ?? 92) + healthDelta, 0, 100);
  const isSick = Boolean(base.isSick) || health < 45 || (hunger < 18 && hygiene < 25);

  const stillRunning = Number(base.actionEndsAt) > nowMs && Boolean(ACTION_DURATIONS[base.currentAction]);
  const currentAction = stillRunning ? base.currentAction : isSick ? "sick" : base.isSleeping ? "sleeping" : "idle";

  return {
    v: 91,
    hunger,
    hygiene,
    energy,
    happiness,
    health,
    isSick,
    isSleeping: Boolean(base.isSleeping),
    isBathing: stillRunning && base.currentAction === "bathing",
    currentAction,
    lastFedAt: Number(base.lastFedAt) || nowMs,
    lastBathedAt: Number(base.lastBathedAt) || nowMs,
    lastTickAt: elapsedMs >= 60000 ? nowMs : lastTick,
    actionEndsAt: stillRunning ? Number(base.actionEndsAt) : 0,
    updatedAtMs: Number(base.updatedAtMs) || 0
  };
}

function computePet(room, p91, nowMs = Date.now()) {
  const safe = room || {};
  const species = SPECIES_MAP[safe.petSpecies] || SPECIES_MAP.chick;
  const outfit = OUTFIT_MAP[safe.petOutfit] || OUTFIT_MAP.crown;
  const lastFed = (typeof safe.petLastFedAtMillis === "number" && safe.petLastFedAtMillis > 0 ? safe.petLastFedAtMillis : null) ??
    safe.updatedAt?.toMillis?.() ?? nowMs;
  const elapsedHours = Math.floor(Math.max(0, nowMs - lastFed) / 3600000);

  let status = "active";
  if (safe.petStatus === "deceased" || elapsedHours >= DECEASED_HOURS) status = "deceased";
  else if (safe.petStatus === "runaway" || elapsedHours >= RUNAWAY_HOURS) status = "runaway";
  else if ((p91?.hunger ?? safe.petHunger ?? 80) < 25 || elapsedHours >= 24) status = "hungry";

  return {
    species,
    outfit,
    petName: String(safe.petName || "").trim() || species.name,
    effectiveHunger: p91?.hunger ?? clamp((safe.petHunger ?? 80) - elapsedHours * 2, 0, 100),
    effectiveHappiness: p91?.happiness ?? clamp((safe.petHappiness ?? 80) - Math.floor(elapsedHours * 1.2), 0, 100),
    effectiveEnergy: p91?.energy ?? clamp(safe.petEnergy ?? 80, 0, 100),
    effectiveHygiene: p91?.hygiene ?? 84,
    effectiveHealth: p91?.health ?? 92,
    isSick: Boolean(p91?.isSick),
    isSleeping: Boolean(p91?.isSleeping),
    currentAction: p91?.currentAction || "idle",
    status,
    elapsedHours,
    hoursUntilRunaway: Math.max(0, RUNAWAY_HOURS - elapsedHours),
    hoursUntilDeceased: Math.max(0, DECEASED_HOURS - elapsedHours),
    unlockedOutfits: parseUnlockedOutfits(safe.petUnlockedOutfits)
  };
}

let db = null;
let currentUid = "";
let currentCoupleId = "";
let stops = [];
let pet = null;
let ref = null;
let pet91Ref = null;
let petCoopRef = null;
let pet91 = applyOfflineDecay(loadLocalPet91() || {});
let petCoop = loadLocalCoop();
let actionQueue = [];
let queueNotice = "";
let busy = false;
let notice = null;
let adoptOpen = false;
let miniGameOpen = false;
let miniTab = "treats"; // treats | rhythm | hide
let draftSpecies = "chick";
let draftOutfit = "crown";
let draftName = "";
let draftInitialized = false;

const make = (tag, css = "", text = "", cls = "") => {
  const e = document.createElement(tag);
  if (cls) e.className = cls;
  if (css) e.style.cssText = css;
  if (text) e.textContent = text;
  return e;
};

const mkBtn = (text, fn, variant = "primary") => {
  const b = make("button", "padding:12px 14px;min-height:48px;font-weight:700;font-size:0.92rem", text, `amor-pet-btn ${variant}`);
  b.type = "button";
  b.onclick = fn;
  return b;
};

const prefersReducedMotion = () => {
  try { return Boolean(window.matchMedia && window.matchMedia("(prefers-reduced-motion: reduce)").matches); }
  catch { return false; }
};
const pulse = () => {
  if (prefersReducedMotion()) return;
  window.AmorEffects?.triggerHeartPulse?.();
};

const open = mkBtn("🐾 Mascota", () => {
  petSfx.play("tap");
  panel.style.display = "flex";
  notice = null;
  renderPanel();
}, "soft");
open.style.display = "none";

const panel = make(
  "div",
  "position:fixed;inset:0;z-index:998;display:none;flex-direction:column;align-items:center;justify-content:flex-start;overflow-y:auto;-webkit-overflow-scrolling:touch;padding:calc(20px + env(safe-area-inset-top)) 16px calc(28px + env(safe-area-inset-bottom));box-sizing:border-box",
  "",
  "amor-pet-panel"
);

const card = make(
  "div",
  "width:100%;max-width:480px;padding:22px 18px;display:flex;flex-direction:column;align-items:center;gap:14px;text-align:center;margin:auto 0;box-sizing:border-box",
  "",
  "amor-pet-card"
);

panel.append(card);
const dockItems = document.getElementById("dock-items");
if (dockItems) dockItems.append(open);
document.body.append(panel);

function showNotice(kind, text) {
  notice = { kind, text };
  renderPanel();
}

async function persistPet91(nextState) {
  pet91 = nextState;
  saveLocalPet91(nextState);
  if (!pet91Ref || !currentUid || !currentCoupleId) return;
  try {
    const members = Array.isArray(pet?.memberUids) && pet.memberUids.length ? pet.memberUids.slice(0, 2) : [currentUid];
    await setDoc(pet91Ref, {
      coupleId: currentCoupleId,
      authorUid: currentUid,
      memberUids: members.includes(currentUid) ? members : [currentUid, ...members].slice(0, 2),
      memoryType: "tastes",
      category: "turn_game",
      title: "Estado Mascota 9.1",
      body: JSON.stringify(nextState).slice(0, 3900),
      emoji: "🐾",
      eventTimestamp: Date.now(),
      updatedAt: serverTimestamp()
    }, { merge: true });
  } catch (e) {
    console.warn("pet91 sync deferred:", e?.message || e);
  }
}

async function contributeCoopPoints(points, tag) {
  if (!currentUid || points <= 0) return;
  const now = Date.now();
  const wk = currentIsoWeekKey(now);
  const base = petCoop.weekKey === wk
    ? petCoop
    : { weekKey: wk, goal: PETCOOP_GOAL, contributions: {}, seenIds: [], equippedEffect: false, updatedAtMs: 0 };
  const contribId = `${tag}_${currentUid.slice(0, 6)}_${Math.floor(now / 1500)}`;
  const seen = Array.isArray(base.seenIds) ? base.seenIds : [];
  if (seen.includes(contribId)) return;
  const wasDone = coopTotal(base) >= (base.goal || PETCOOP_GOAL);
  const nextContrib = { ...(base.contributions || {}) };
  nextContrib[currentUid] = (Number(nextContrib[currentUid]) || 0) + points;
  const next = {
    weekKey: wk,
    goal: base.goal || PETCOOP_GOAL,
    contributions: nextContrib,
    seenIds: [...seen, contribId].slice(-40),
    equippedEffect: Boolean(base.equippedEffect),
    updatedAtMs: now
  };
  petCoop = next;
  saveLocalCoop(next);
  if (!wasDone && coopTotal(next) >= next.goal) {
    petSfx.play("win");
    notice = { kind: "ok", text: `¡Meta semanal lograda! Desbloqueado ${PETCOOP_REWARD}` };
  }
  await persistCoopState(next);
}

async function persistCoopState(next) {
  saveLocalCoop(next);
  if (!petCoopRef || !currentUid || !currentCoupleId) return;
  try {
    const memberUids = Array.isArray(pet?.memberUids) && pet.memberUids.length ? pet.memberUids : [currentUid];
    await setDoc(petCoopRef, {
      coupleId: currentCoupleId,
      authorUid: currentUid,
      memberUids,
      memoryType: "quiz",
      title: "Reto Semanal Mascota",
      body: JSON.stringify(next).slice(0, 3900),
      category: "turngame_petcoop",
      emoji: "✨",
      eventTimestamp: next.updatedAtMs || Date.now(),
      updatedAt: serverTimestamp()
    }, { merge: true });
  } catch (e) {
    console.warn("petcoop sync deferred:", e?.message || e);
  }
}

async function executeAction(actionKey, fromQueue = false) {
  if (!pet) return;
  const now = Date.now();
  const base = applyOfflineDecay(pet91, now);
  let next = { ...base, lastTickAt: now, updatedAtMs: now };
  let roomChanges = {};
  let msg = "";
  let sfxKey = "tap";

  if (actionKey === "eating") {
    next = { ...next, hunger: clamp(base.hunger + 26, 0, 100), happiness: clamp(base.happiness + 8, 0, 100), energy: clamp(base.energy + 4, 0, 100), isSleeping: false, isBathing: false, currentAction: "eating", lastFedAt: now, actionEndsAt: now + ACTION_DURATIONS.eating };
    roomChanges = { petHunger: next.hunger, petHappiness: next.happiness, petEnergy: next.energy, petLastFedAtMillis: now, petStatus: "active" };
    msg = "¡Qué rico snack, ñam ñam! 🍓";
    sfxKey = "eat";
  } else if (actionKey === "bathing") {
    next = { ...next, hygiene: clamp(base.hygiene + 34, 0, 100), happiness: clamp(base.happiness + 7, 0, 100), health: clamp(base.health + 5, 0, 100), isSleeping: false, isBathing: true, currentAction: "bathing", lastBathedAt: now, actionEndsAt: now + ACTION_DURATIONS.bathing };
    roomChanges = { petHappiness: next.happiness, petLastCaredAtMillis: now };
    msg = "¡Burbujas frescas! Qué bien huelo 🫧";
    sfxKey = "bath";
  } else if (actionKey === "playing") {
    next = { ...next, happiness: clamp(base.happiness + 14, 0, 100), energy: clamp(base.energy - 6, 0, 100), hunger: clamp(base.hunger - 4, 0, 100), hygiene: clamp(base.hygiene - 3, 0, 100), isSleeping: false, isBathing: false, currentAction: "playing", actionEndsAt: now + ACTION_DURATIONS.playing };
    roomChanges = { petHappiness: next.happiness, petEnergy: next.energy, petLastCaredAtMillis: now };
    msg = "¡Jugar juntos es lo mejor! 🎾";
    sfxKey = "play";
  } else if (actionKey === "sleeping") {
    const waking = base.isSleeping;
    next = { ...next, energy: waking ? base.energy : clamp(base.energy + 18, 0, 100), happiness: waking ? base.happiness : clamp(base.happiness + 4, 0, 100), isSleeping: !waking, isBathing: false, currentAction: waking ? (base.isSick ? "sick" : "idle") : "sleeping", actionEndsAt: 0 };
    roomChanges = { petEnergy: next.energy, petLastCaredAtMillis: now };
    msg = waking ? "¡Buenos días! Ya desperté ☀️" : "Zzz... recargando energía con amor 😴";
    sfxKey = "sleep";
  } else if (actionKey === "curing") {
    next = { ...next, health: clamp(base.health + 42, 0, 100), happiness: clamp(base.happiness + 10, 0, 100), isSick: false, isSleeping: false, isBathing: false, currentAction: "curing", actionEndsAt: now + ACTION_DURATIONS.curing };
    roomChanges = { petHappiness: next.happiness, petStatus: "active", petLastCaredAtMillis: now };
    msg = "¡Ya me siento muchísimo mejor! Gracias 💊💖";
    sfxKey = "cure";
  }

  petSfx.play(sfxKey);
  pulse();
  if (fromQueue) queueNotice = `Ejecutando: ${ACTION_LABELS[actionKey]}`;
  notice = { kind: "ok", text: msg };
  if (actionKey === "eating") await contributeCoopPoints(6, "feed");
  else if (actionKey === "bathing") await contributeCoopPoints(6, "bath");
  else if (actionKey === "curing") await contributeCoopPoints(10, "cure");
  await persistPet91(next);
  renderPanel();

  if (ref && Object.keys(roomChanges).length) {
    try {
      await updateDoc(ref, { ...roomChanges, updatedAt: serverTimestamp() });
    } catch (e) {
      console.warn("updateDoc pet deferred:", e?.message || e);
    }
  }
}

function requestAction(actionKey) {
  const now = Date.now();
  const running = Number(pet91.actionEndsAt) > now && ACTION_DURATIONS[pet91.currentAction];
  if (running && actionKey !== "curing") {
    if (actionQueue.length < 2 && !actionQueue.includes(actionKey)) {
      actionQueue.push(actionKey);
      queueNotice = `En cola: ${ACTION_LABELS[actionKey]}`;
      petSfx.play("tap");
    } else {
      queueNotice = `Espera: ${ACTION_LABELS[pet91.currentAction]}`;
    }
    renderPanel();
    return;
  }
  executeAction(actionKey);
}

// Drain queued actions smoothly without cutting animations mid-way
setInterval(() => {
  if (document.hidden || panel.style.display !== "flex" || !pet) return;
  const now = Date.now();
  const running = Number(pet91.actionEndsAt) > now && ACTION_DURATIONS[pet91.currentAction];
  if (!running && actionQueue.length > 0) {
    const nextAct = actionQueue.shift();
    executeAction(nextAct, true);
  } else if (!running && (pet91.actionEndsAt > 0 || queueNotice)) {
    pet91 = applyOfflineDecay(pet91, now);
    saveLocalPet91(pet91);
    queueNotice = "";
    renderPanel();
  }
}, 500);

async function adoptNewPet(speciesKey, rawName, outfitKey) {
  if (!ref || busy || !pet) return;
  const sp = SPECIES_MAP[speciesKey] || SPECIES_MAP.chick;
  const unlocked = parseUnlockedOutfits(pet.petUnlockedOutfits);
  const safeOutfit = unlocked.has(outfitKey) && OUTFIT_MAP[outfitKey] ? outfitKey : "crown";
  const cleanName = (String(rawName || "").trim() || sp.name).slice(0, 40);
  const nowMs = Date.now();
  busy = true;
  renderPanel();
  try {
    await updateDoc(ref, {
      petSpecies: sp.key,
      petName: cleanName,
      petOutfit: safeOutfit,
      petHappiness: 90,
      petEnergy: 90,
      petHunger: 90,
      petLastFedAtMillis: nowMs,
      petLastCaredAtMillis: nowMs,
      petStageBonusXp: 0,
      petStatus: "active",
      updatedAt: serverTimestamp()
    });
    await persistPet91({
      v: 91, hunger: 90, hygiene: 90, energy: 90, happiness: 90, health: 95,
      isSick: false, isSleeping: false, isBathing: false, currentAction: "idle",
      lastFedAt: nowMs, lastBathedAt: nowMs, lastTickAt: nowMs, actionEndsAt: 0, updatedAtMs: nowMs
    });
    adoptOpen = false;
    draftInitialized = false;
    petSfx.play("win");
    pulse();
    showNotice("ok", `¡Adoptaron de nuevo a ${cleanName}! 🥚💖`);
  } catch (e) {
    petSfx.play("sick");
    showNotice("err", `No se pudo adoptar: ${e?.message || "Error de conexión."}`);
  } finally {
    busy = false;
    renderPanel();
  }
}

function renderMiniGamesBox(c) {
  const wrap = make("div", "width:100%;padding:14px;display:flex;flex-direction:column;gap:10px;box-sizing:border-box", "", "amor-pet-subcard pet91-minigame-box");
  const tabs = make("div", "display:flex;gap:6px;justify-content:center");
  for (const [key, label] of [["treats", "🍓 Premios"], ["rhythm", "🎵 Ritmo"], ["hide", "🎁 Escondite"]]) {
    const b = mkBtn(label, () => { miniTab = key; petSfx.play("tap"); renderPanel(); }, miniTab === key ? "primary" : "soft");
    b.style.padding = "8px 10px";
    b.style.fontSize = "0.82rem";
    tabs.append(b);
  }
  wrap.append(tabs);

  const rewardPet = async (name, hGain, fGain, hyGain, eGain) => {
    const now = Date.now();
    const base = applyOfflineDecay(pet91, now);
    const next = {
      ...base,
      happiness: clamp(base.happiness + hGain, 0, 100),
      hunger: clamp(base.hunger + fGain, 0, 100),
      hygiene: clamp(base.hygiene + hyGain, 0, 100),
      energy: clamp(base.energy + eGain, 0, 100),
      health: clamp(base.health + 3, 0, 100),
      isSleeping: false,
      currentAction: "playing",
      actionEndsAt: now + 1800,
      lastTickAt: now,
      updatedAtMs: now
    };
    petSfx.play("win");
    pulse();
    const pts = String(name || "").toLowerCase().includes("ritmo") ? 12 : 10;
    await contributeCoopPoints(pts, `mg_${String(name || "g").slice(0, 6).toLowerCase()}`);
    await persistPet91(next);
    showNotice("ok", `¡Ganaste en ${name}! +${hGain} amor · +${pts} pts reto 🎉`);
  };

  if (miniTab === "treats") {
    const info = make("div", "font-size:0.85rem;font-weight:700", "Atrapa los premios durante 20s ⏱️");
    const grid = make("div", "display:grid;grid-template-columns:repeat(3,1fr);gap:8px;width:100%");
    const cells = [];
    for (let i = 0; i < 9; i++) {
      const cell = make("button", "min-height:54px;border-radius:12px;font-size:1.3rem", "·", "amor-pet-chip");
      cell.type = "button";
      cells.push(cell);
      grid.append(cell);
    }
    const startBtn = mkBtn("Iniciar (20s)", () => {
      startBtn.disabled = true;
      let score = 0; let left = 20; let slot = -1;
      const treats = ["🍓", "🍪", "🧁", "🍎", "🦴"];
      const tick = () => {
        cells.forEach((cl, idx) => {
          cl.textContent = idx === slot ? treats[Math.floor(Math.random() * treats.length)] : "·";
          cl.onclick = () => {
            if (idx === slot) { score += 1; petSfx.play("eat"); slot = -1; cl.textContent = "✨"; info.textContent = `⏱️ ${left}s · Premios: ${score}`; }
          };
        });
      };
      const timer = setInterval(() => {
        if (left <= 0) {
          clearInterval(timer);
          slot = -1;
          tick();
          startBtn.disabled = false;
          startBtn.textContent = "Jugar otra vez";
          rewardPet(`Atrapa Premios (${score})`, score >= 4 ? 12 : 6, score >= 4 ? 10 : 4, 0, -2);
          return;
        }
        slot = Math.floor(Math.random() * 9);
        info.textContent = `⏱️ ${left}s · Premios: ${score}`;
        tick();
        left -= 1;
      }, 850);
    }, "primary");
    wrap.append(info, grid, startBtn);
  } else if (miniTab === "rhythm") {
    const info = make("div", "font-size:0.85rem;font-weight:700", "Repite la secuencia de 3 pasos 🎶");
    const pads = ["💖", "🐾", "⭐", "🎵"];
    const row = make("div", "display:grid;grid-template-columns:repeat(4,1fr);gap:6px;width:100%");
    let seq = []; let idx = 0; let accepting = false;
    const padEls = pads.map((em, pIdx) => {
      const b = make("button", "min-height:58px;border-radius:12px;font-size:1.35rem", em, "amor-pet-chip");
      b.type = "button";
      b.onclick = () => {
        if (!accepting) return;
        petSfx.play("play");
        if (seq[idx] === pIdx) {
          idx += 1;
          if (idx >= seq.length) {
            accepting = false;
            rewardPet("Ritmo de Caricias", 14, 0, 0, 6);
          }
        } else {
          accepting = false;
          petSfx.play("sick");
          info.textContent = "¡Casi! Intenta otra vez 💪";
        }
      };
      row.append(b);
      return b;
    });
    const goBtn = mkBtn("Mostrar secuencia", () => {
      seq = [Math.floor(Math.random() * 4), Math.floor(Math.random() * 4), Math.floor(Math.random() * 4)];
      idx = 0; accepting = false;
      info.textContent = "Observa...";
      seq.forEach((step, k) => {
        setTimeout(() => {
          padEls[step].classList.add("is-selected");
          petSfx.play("tap");
          setTimeout(() => padEls[step].classList.remove("is-selected"), 320);
        }, 420 * k + 180);
      });
      setTimeout(() => { accepting = true; info.textContent = "Tu turno: repite los 3 pasos"; }, 420 * seq.length + 280);
    }, "primary");
    wrap.append(info, row, goBtn);
  } else {
    let target = Math.floor(Math.random() * 4);
    const info = make("div", "font-size:0.85rem;font-weight:700", "¿En qué cajita se escondió? 🎁");
    const row = make("div", "display:grid;grid-template-columns:repeat(4,1fr);gap:8px;width:100%");
    const boxes = [];
    for (let i = 0; i < 4; i++) {
      const b = make("button", "min-height:60px;border-radius:12px;font-size:1.4rem", "🎁", "amor-pet-chip");
      b.type = "button";
      b.onclick = () => {
        if (i === target) {
          b.textContent = c.species.emoji;
          petSfx.play("bath");
          rewardPet("Escondite Express", 12, 0, 8, -2);
        } else {
          b.textContent = "💨";
          petSfx.play("tap");
          info.textContent = "No estaba ahí — prueba otra vez 🎁";
        }
        target = Math.floor(Math.random() * 4);
      };
      boxes.push(b);
      row.append(b);
    }
    wrap.append(info, row);
  }

  return wrap;
}

function renderAdoptForm(computed) {
  if (!draftInitialized) {
    draftSpecies = computed.species.key;
    draftOutfit = computed.unlockedOutfits.has(computed.outfit.key) ? computed.outfit.key : "crown";
    draftName = computed.petName;
    draftInitialized = true;
  }
  const wrap = make("div", "width:100%;padding:14px;display:flex;flex-direction:column;gap:12px;text-align:left;box-sizing:border-box", "", "amor-pet-subcard");
  wrap.append(make("div", "font-weight:800;font-size:1rem;text-align:center", "Adoptar nueva mascota"));

  const nameInput = make("input", "width:100%;box-sizing:border-box;min-height:46px;padding:10px 12px;font-size:0.95rem", "", "amor-pet-input");
  nameInput.type = "text";
  nameInput.maxLength = 40;
  nameInput.value = draftName;
  nameInput.placeholder = SPECIES_MAP[draftSpecies]?.name || "Pollito";
  nameInput.oninput = (e) => { draftName = e.target.value; };
  wrap.append(nameInput);

  const spGrid = make("div", "display:flex;flex-wrap:wrap;gap:6px");
  for (const sp of SPECIES) {
    const chip = make("button", "padding:7px 10px;min-height:48px;font-size:0.82rem;font-weight:700;display:inline-flex;align-items:center;gap:4px", "", `amor-pet-chip${draftSpecies === sp.key ? " is-selected" : ""}`);
    const ico = make("span", sp.filter ? `filter:${sp.filter}` : "", sp.emoji);
    chip.append(ico, make("span", "", sp.name));
    chip.type = "button";
    chip.onclick = () => {
      const sfxKey = sp.key === "seal" ? "seal" : sp.key === "gray_bear" ? "gray_bear" : "tap";
      petSfx.play(sfxKey);
      draftSpecies = sp.key;
      renderPanel();
    };
    spGrid.append(chip);
  }
  wrap.append(spGrid);

  const actRow = make("div", "display:flex;gap:8px;margin-top:4px");
  actRow.append(
    mkBtn("Confirmar adopción", () => adoptNewPet(draftSpecies, draftName, draftOutfit), "primary"),
    mkBtn("Cancelar", () => { adoptOpen = false; draftInitialized = false; renderPanel(); }, "ghost")
  );
  wrap.append(actRow);
  return wrap;
}

function renderPanel() {
  if (!pet) return;
  const c = computePet(pet, pet91);
  const children = [];

  // Header row with title + accessible Mute SFX toggle
  const header = make("div", "width:100%;display:flex;align-items:center;justify-content:space-between;gap:8px");
  header.append(make("span", "font-size:0.8rem;font-weight:800;opacity:0.75", "MASCOTA 9.1"));
  const muteBtn = mkBtn(petSfx.isMuted() ? "🔇 Silenciado" : "🔊 SFX", () => {
    petSfx.toggleMute();
    renderPanel();
  }, "soft");
  muteBtn.style.minHeight = "48px";
  muteBtn.style.padding = "6px 12px";
  muteBtn.style.fontSize = "0.8rem";
  muteBtn.setAttribute("aria-label", petSfx.isMuted() ? "Activar sonidos de mascota" : "Silenciar sonidos de mascota");
  header.append(muteBtn);
  children.push(header);

  // Pet visual stage with contextual animation class (eating, bathing, sleeping, playing, sick, curing)
  const coopDone = coopTotal(petCoop) >= (petCoop.goal || PETCOOP_GOAL);
  const auroraClass = coopDone && petCoop.equippedEffect ? " has-aurora" : "";
  const stageClass = c.status === "deceased" ? "is-deceased" : `act-${c.currentAction}${c.isSick ? " is-sick" : ""}${auroraClass}`;
  const stage = make("div", "", "", `pet91-stage ${stageClass}`);
  const face = make("div", "font-size:4.2rem;line-height:1.1;cursor:pointer;position:relative;z-index:2", c.status === "runaway" ? "🧺" : c.species.emoji, "amor-pet-face");
  if (c.status !== "runaway" && c.species.filter) face.style.filter = c.species.filter;
  face.onclick = () => {
    const sfxKey = c.species.key === "seal" ? "seal" : c.species.key === "gray_bear" ? "gray_bear" : "tap";
    petSfx.play(sfxKey);
    if (!prefersReducedMotion() && typeof face.animate === "function") {
      face.animate(
        [
          { transform: "scale(1) translateY(0px)" },
          { transform: "scale(1.16) translateY(-10px) rotate(-6deg)" },
          { transform: "scale(0.96) translateY(0px) rotate(4deg)" },
          { transform: "scale(1) translateY(0px)" }
        ],
        { duration: 420, easing: "cubic-bezier(0.22, 1, 0.36, 1)" }
      );
    }
    pulse();
  };
  stage.append(face);
  if (c.currentAction === "bathing") {
    stage.append(make("span", "", "🫧", "pet91-fx fx-b1"), make("span", "", "🫧", "pet91-fx fx-b2"), make("span", "", "✨", "pet91-fx fx-b3"));
  } else if (c.currentAction === "eating") {
    stage.append(make("span", "", "🍓", "pet91-fx fx-eat"));
  } else if (c.currentAction === "sleeping") {
    stage.append(make("span", "", "Zzz", "pet91-fx fx-zzz"));
  } else if (c.currentAction === "playing") {
    stage.append(make("span", "", "✨", "pet91-fx fx-play1"), make("span", "", "💖", "pet91-fx fx-play2"));
  } else if (c.currentAction === "curing") {
    stage.append(make("span", "", "💊", "pet91-fx fx-cure"));
  } else if (c.isSick) {
    stage.append(make("span", "", "🤒", "pet91-fx fx-sick"));
  }
  children.push(stage);

  children.push(make("h2", "margin:0;font-size:1.35rem", c.status === "deceased" ? `${c.petName} descansa en paz` : `${c.petName} · ${c.species.name}`));
  children.push(make("div", "font-size:0.86rem;font-weight:700", `${c.outfit.emoji} ${c.outfit.name} · ${ACTION_LABELS[c.currentAction] || "Tranquilo"}`, "amor-pet-sub"));

  if (notice?.text) children.push(make("div", "width:100%;box-sizing:border-box;padding:10px 12px;font-size:0.85rem;font-weight:700", notice.text, `amor-pet-notice ${notice.kind}`));
  if (queueNotice) children.push(make("div", "width:100%;box-sizing:border-box;padding:8px 12px;font-size:0.8rem;font-weight:700", `⏳ ${queueNotice}`, "amor-pet-notice ok"));

  if (c.status === "deceased") {
    if (adoptOpen) children.push(renderAdoptForm(c));
    else children.push(mkBtn("🥚 Adoptar nueva mascota", () => { petSfx.play("tap"); adoptOpen = true; renderPanel(); }, "primary"));
  } else {
    // 5 metrics grid
    const statsWrap = make("div", "width:100%;display:grid;grid-template-columns:repeat(3,1fr);gap:8px");
    for (const [label, val] of [
      ["💖 Amor", c.effectiveHappiness],
      ["🍓 Comida", c.effectiveHunger],
      ["⚡ Energía", c.effectiveEnergy],
      ["🫧 Higiene", c.effectiveHygiene],
      [c.isSick ? "🤒 Salud" : "💚 Salud", c.effectiveHealth]
    ]) {
      const pill = make("div", "padding:9px 6px;display:flex;flex-direction:column;gap:2px", "", "amor-pet-stat");
      pill.append(make("span", "font-size:0.72rem;font-weight:700", label, "amor-pet-sub"), make("strong", "font-size:1rem", `${val}%`));
      statsWrap.append(pill);
    }
    children.push(statsWrap);

    // Reto cooperativo semanal de mascota (bar + per-UID points + unlockable Aurora Real effect)
    const wkGoal = petCoop.goal || PETCOOP_GOAL;
    const wkTotal = coopTotal(petCoop);
    const wkPct = Math.min(100, Math.round((wkTotal / Math.max(1, wkGoal)) * 100));
    const wkMyPts = Number(petCoop.contributions?.[currentUid] || 0);
    const wkPartnerPts = Math.max(0, wkTotal - wkMyPts);
    const wkDone = wkTotal >= wkGoal;
    const coopBox = make("div", "width:100%;box-sizing:border-box;padding:10px 12px;display:flex;flex-direction:column;gap:6px", "", "amor-pet-subcard petcoop-box");
    const coopHead = make("div", "display:flex;justify-content:space-between;align-items:center;gap:6px;font-size:0.8rem;font-weight:800");
    coopHead.append(make("span", "", "✨ Reto semanal"), make("span", "", `${wkTotal}/${wkGoal} pts`));
    const barTrack = make("div", "", "", "petcoop-bar-track");
    const barFill = make("div", `width:${wkPct}%`, "", "petcoop-bar-fill");
    barTrack.append(barFill);
    coopBox.append(coopHead, barTrack, make("div", "font-size:0.75rem;text-align:left", `Tú: ${wkMyPts} pts · Pareja: ${wkPartnerPts} pts`, "amor-pet-sub"));
    if (wkDone) {
      const equipRow = make("div", "display:flex;justify-content:space-between;align-items:center;gap:8px");
      equipRow.append(
        make("span", "font-size:0.75rem;font-weight:800", `Desbloqueado: ${PETCOOP_REWARD}`),
        mkBtn(petCoop.equippedEffect ? "Quitar" : "Equipar", async () => {
          const toggled = { ...petCoop, equippedEffect: !petCoop.equippedEffect, updatedAtMs: Date.now() };
          petCoop = toggled;
          petSfx.play("tap");
          await persistCoopState(toggled);
          renderPanel();
        }, petCoop.equippedEffect ? "ghost" : "primary")
      );
      coopBox.append(equipRow);
    }
    children.push(coopBox);

    if (c.isSick) {
      children.push(make("div", "width:100%;box-sizing:border-box;padding:10px 12px;font-size:0.84rem;font-weight:700", `🤒 ${c.petName} está enfermito. Dale Medicina 💊 y báñalo para curarlo.`, "amor-pet-notice err"));
    }

    const row1 = make("div", "display:grid;grid-template-columns:repeat(3,1fr);gap:8px;width:100%");
    row1.append(
      mkBtn("🍓 Comer", () => requestAction("eating"), "primary"),
      mkBtn("🫧 Bañar", () => requestAction("bathing"), "soft"),
      mkBtn(c.isSleeping ? "☀️ Despertar" : "😴 Dormir", () => requestAction("sleeping"), "soft")
    );
    children.push(row1);

    const row2 = make("div", "display:grid;grid-template-columns:repeat(2,1fr);gap:8px;width:100%");
    row2.append(
      mkBtn(miniGameOpen ? "Ocultar juegos" : "🎮 Minijuegos", () => { petSfx.play("play"); miniGameOpen = !miniGameOpen; renderPanel(); }, "primary"),
      c.isSick || c.effectiveHealth < 75
        ? mkBtn("💊 Medicina", () => requestAction("curing"), "danger")
        : mkBtn("🎾 Jugar", () => requestAction("playing"), "soft")
    );
    children.push(row2);

    if (miniGameOpen) children.push(renderMiniGamesBox(c));

    const sendReactionBtn = mkBtn(`💬 Enviar reacción de ${c.species.name}`, async () => {
      if (!currentCoupleId || !currentUid) {
        showNotice("err", "Vincula a tu pareja para enviar reacciones.");
        return;
      }
      const partnerMember = (pet?.memberUids || []).find((u) => u && u !== currentUid) || "";
      if (!partnerMember) {
        showNotice("err", "No hay pareja vinculada aún.");
        return;
      }
      const sfxKey = c.species.key === "seal" ? "seal" : c.species.key === "gray_bear" ? "gray_bear" : "play";
      petSfx.play(sfxKey);
      pulse();
      const ev = {
        eventId: `pet_${Date.now()}_${Math.random().toString(36).slice(2, 7)}`,
        senderUid: currentUid,
        targetUid: partnerMember,
        sticker: c.species.emoji,
        label: `${c.petName} (${c.species.name})`,
        reaction: c.species.key === "seal"
          ? "¡Arf arf! Te mando un aplauso de foca lleno de amor"
          : c.species.key === "gray_bear"
            ? "Abrazote de oso gris suave y calentito"
            : `¡${c.petName} te manda cariñitos!`,
        kind: "love_tap",
        createdAtMs: Date.now()
      };
      try {
        await setDoc(doc(db, "couples", currentCoupleId, "memories", "turngame_invasion"), {
          memoryType: "quiz",
          category: "turngame_invasion",
          title: "Cariño de mascota",
          body: JSON.stringify(ev),
          emoji: ev.sticker,
          authorUid: currentUid,
          eventTimestamp: ev.createdAtMs,
          updatedAt: serverTimestamp()
        }, { merge: true });
        showNotice("ok", `Reacción de ${c.species.name} enviada a la sala 💖`);
      } catch (e) {
        showNotice("err", `No se pudo enviar: ${e?.message || "Sin conexión."}`);
      }
    }, "soft");
    sendReactionBtn.style.minHeight = "48px";
    sendReactionBtn.style.width = "100%";
    children.push(sendReactionBtn);
  }

  const closeBtn = mkBtn("Cerrar", () => { petSfx.play("tap"); panel.style.display = "none"; adoptOpen = false; miniGameOpen = false; notice = null; }, "ghost");
  children.push(closeBtn);

  card.replaceChildren(...children);
}

function watch(user) {
  stops.forEach((s) => { try { s(); } catch { /* ignore */ } });
  stops = [];
  open.style.display = "none";
  panel.style.display = "none";
  pet = null;
  ref = null;
  pet91Ref = null;
  petCoopRef = null;
  currentUid = user?.uid || "";
  currentCoupleId = "";
  adoptOpen = false;
  miniGameOpen = false;
  draftInitialized = false;
  if (!user) return;

  let current = "";
  let stopPet = () => {};
  let stopPet91 = () => {};
  let stopPetCoop = () => {};
  stops.push(
    onSnapshot(doc(db, "users", user.uid), (u) => {
      const id = (u.data()?.coupleId || "").trim();
      if (!id || id === current) return;
      current = id;
      currentCoupleId = id;
      stopPet();
      stopPet91();
      stopPetCoop();
      ref = doc(db, "couples", id);
      pet91Ref = doc(db, "couples", id, "memories", "turngame_pet91");
      petCoopRef = doc(db, "couples", id, "memories", "turngame_petcoop");
      stopPet = onSnapshot(ref, (s) => {
        pet = s.data();
        if (!pet) return;
        const c = computePet(pet, pet91);
        open.style.display = "block";
        open.textContent = c.status === "deceased" ? "🕊️ Adoptar mascota" : `🐾 ${c.petName}`;
        if (panel.style.display === "flex") renderPanel();
      });
      stopPet91 = onSnapshot(pet91Ref, (s) => {
        const body = s.data()?.body;
        if (!body) return;
        try {
          const parsed = JSON.parse(body);
          if ((parsed.updatedAtMs || 0) >= (pet91.updatedAtMs || 0)) {
            pet91 = applyOfflineDecay(parsed);
            saveLocalPet91(pet91);
            if (panel.style.display === "flex") renderPanel();
          }
        } catch { /* ignore */ }
      });
      stopPetCoop = onSnapshot(petCoopRef, (s) => {
        const body = s.data()?.body;
        if (!body) return;
        try {
          const parsed = JSON.parse(body);
          const wk = currentIsoWeekKey();
          if (parsed.weekKey === wk && (parsed.updatedAtMs || 0) >= (petCoop.updatedAtMs || 0)) {
            petCoop = parsed;
            saveLocalCoop(petCoop);
            if (panel.style.display === "flex") renderPanel();
          }
        } catch { /* ignore */ }
      });
    }),
    () => { stopPet(); stopPet91(); stopPetCoop(); }
  );
}

const wait = setInterval(() => {
  const app = getApps()[0];
  if (!app) return;
  clearInterval(wait);
  db = getFirestore(app, FIRESTORE_DB_ID);
  onAuthStateChanged(getAuth(app), watch);
}, 500);
