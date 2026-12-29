import { getApps } from "https://www.gstatic.com/firebasejs/11.1.0/firebase-app.js";
import { getAuth, onAuthStateChanged } from "https://www.gstatic.com/firebasejs/11.1.0/firebase-auth.js";
import { getFirestore, doc, getDoc, setDoc, onSnapshot, updateDoc, serverTimestamp } from "https://www.gstatic.com/firebasejs/11.1.0/firebase-firestore.js";
import { isSoundEnabled } from "./effects.js";

const FIRESTORE_DB_ID = "ai-studio-android-amordiar-1a8c6604-314f-4792-bf00-a9ec158ac92f";
const RUNAWAY_HOURS = 48;
const DECEASED_HOURS = 96;
const PET91_STORAGE_KEY = "amor_diario_pet91_state";
const PET91_MUTE_KEY = "amor_diario_pet91_sfx_muted";
const PETCOOP_STORAGE_KEY = "amor_diario_petcoop_state";
const PET_PENDING_OPS_KEY = "amor_diario_pet_pending_ops_v1";
const PETCOOP_GOAL = 100;
const PETCOOP_REWARD = "Aurora Real ✨";
const MAX_PROCESSED_OPS = 30;
const MAX_PENDING_OPS = 12;
const DEFAULT_COINS = 120;
const STARTER_PETS = ["chick", "kitty", "puppy"];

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

// Exact match with PetSpecies & PetEconomyHelper in Android
const SPECIES = [
  // Clásicos
  { key: "chick", name: "Pollito", emoji: "🐥", family: "Clásicos", familyKey: "classic", familyEmoji: "💖", price: 0, line: "¡Pío pío! Te mando un piquito de amor" },
  { key: "kitty", name: "Gatito", emoji: "🐱", family: "Clásicos", familyKey: "classic", familyEmoji: "💖", price: 0, line: "Miau~ Ronroneando por ustedes" },
  { key: "puppy", name: "Perrito", emoji: "🐶", family: "Clásicos", familyKey: "classic", familyEmoji: "💖", price: 0, line: "¡Guau! Muevo la colita feliz por su amor" },
  { key: "bunny", name: "Conejito", emoji: "🐰", family: "Clásicos", familyKey: "classic", familyEmoji: "💖", price: 40, line: "Saltando de emoción por su próximo abrazo" },
  // Bosque
  { key: "bear", name: "Osito", emoji: "🐻", family: "Bosque", familyKey: "forest", familyEmoji: "🌲", price: 45, line: "Abrazote de oso cálido en camino" },
  { key: "fox", name: "Zorrito", emoji: "🦊", family: "Bosque", familyKey: "forest", familyEmoji: "🌲", price: 55, line: "¡Astuto y enamorado como ustedes!" },
  { key: "wolf", name: "Lobito", emoji: "🐺", family: "Bosque", familyKey: "forest", familyEmoji: "🌲", price: 65, line: "¡Auuu! Siempre cuidando tu corazón bajo la luna" },
  { key: "owl", name: "Búho", emoji: "🦉", family: "Bosque", familyKey: "forest", familyEmoji: "🌲", price: 70, line: "Cuidando sus noches bajo las estrellas" },
  // Acuáticos
  { key: "frog", name: "Ranita", emoji: "🐸", family: "Acuáticos", familyKey: "aquatic", familyEmoji: "🌊", price: 55, line: "¡Croac croac! Saltando feliz hasta tu corazón" },
  { key: "penguin", name: "Pingüino", emoji: "🐧", family: "Acuáticos", familyKey: "aquatic", familyEmoji: "🌊", price: 60, line: "El pingüino solo elige una pareja para siempre" },
  { key: "otter", name: "Nutria", emoji: "🦦", family: "Acuáticos", familyKey: "aquatic", familyEmoji: "🌊", price: 70, line: "Tomados de la mano para no separarse" },
  { key: "dolphin", name: "Delfín", emoji: "🐬", family: "Acuáticos", familyKey: "aquatic", familyEmoji: "🌊", price: 80, line: "¡Iiik! Nadando junto a ti en cada ola" },
  { key: "seal", name: "Foca", emoji: "🦭", family: "Acuáticos", familyKey: "aquatic", familyEmoji: "🌊", price: 85, line: "¡Arf arf! Te mando un aplauso de foca lleno de amor" },
  // Salvajes
  { key: "hamster", name: "Hámster", emoji: "🐹", family: "Salvajes", familyKey: "wild", familyEmoji: "✨", price: 50, line: "Cachetes llenos de besitos guardados" },
  { key: "koala", name: "Koala", emoji: "🐨", family: "Salvajes", familyKey: "wild", familyEmoji: "✨", price: 60, line: "Abrazadito como koala contigo" },
  { key: "panda", name: "Panda", emoji: "🐼", family: "Salvajes", familyKey: "wild", familyEmoji: "✨", price: 75, line: "Relajado esperando su cita especial" },
  { key: "lion", name: "Leoncito", emoji: "🦁", family: "Salvajes", familyKey: "wild", familyEmoji: "✨", price: 90, line: "¡Rugiendo amor por toda la distancia!" },
  { key: "tiger", name: "Tigrito", emoji: "🐯", family: "Salvajes", familyKey: "wild", familyEmoji: "✨", price: 95, line: "¡Grrr! Rayas llenas de fuerza y cariño" },
  { key: "elephant", name: "Elefantito", emoji: "🐘", family: "Salvajes", familyKey: "wild", familyEmoji: "✨", price: 100, line: "¡Prrruu! Nunca olvido cuánto te amo" },
  { key: "dino", name: "Dinosaurio", emoji: "🦖", family: "Salvajes", familyKey: "wild", familyEmoji: "✨", price: 110, line: "¡Te amo tamaño dinosaurio!" }
];
const SPECIES_MAP = Object.fromEntries(SPECIES.map((s) => [s.key, s]));
const FAMILIES = [
  { key: "all", label: "Todas" },
  { key: "classic", label: "💖 Clásicos" },
  { key: "forest", label: "🌲 Bosque" },
  { key: "aquatic", label: "🌊 Acuáticos" },
  { key: "wild", label: "✨ Salvajes" }
];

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
const newOpId = (prefix = "petop") => `${prefix}_${Date.now()}_${Math.random().toString(36).slice(2, 9)}`;

function effectiveUnlockedPets(storedUnlocked, activeKey) {
  const set = new Set(STARTER_PETS);
  if (Array.isArray(storedUnlocked)) {
    for (const raw of storedUnlocked) {
      const k = String(raw || "").trim().toLowerCase();
      if (SPECIES_MAP[k]) set.add(k);
    }
  }
  const active = String(activeKey || "").trim().toLowerCase();
  if (SPECIES_MAP[active]) set.add(active);
  return [...set];
}

function loadPendingOps() {
  try {
    const raw = localStorage.getItem(PET_PENDING_OPS_KEY);
    const arr = raw ? JSON.parse(raw) : [];
    return Array.isArray(arr) ? arr.slice(-MAX_PENDING_OPS) : [];
  } catch { return []; }
}

function savePendingOps(ops) {
  try {
    const safe = Array.isArray(ops) ? ops.slice(-MAX_PENDING_OPS) : [];
    if (!safe.length) localStorage.removeItem(PET_PENDING_OPS_KEY);
    else localStorage.setItem(PET_PENDING_OPS_KEY, JSON.stringify(safe));
  } catch { /* ignore */ }
}

// 20 distinct WebAudio sound profiles matching Android PetSfxPlayer.kt
// Respects BOTH global mute (isSoundEnabled) and local pet SFX mute + cooldown.
const SPECIES_SFX_PROFILES = {
  chick: [
    { f0: 1180, f1: 1480, dur: 0.06, delay: 0, type: "sine", vol: 0.14 },
    { f0: 1280, f1: 1620, dur: 0.075, delay: 0.085, type: "sine", vol: 0.15 }
  ],
  kitty: [
    { f0: 610, f1: 890, dur: 0.115, delay: 0, type: "triangle", vol: 0.15 },
    { f0: 870, f1: 560, dur: 0.145, delay: 0.12, type: "triangle", vol: 0.13 }
  ],
  puppy: [
    { f0: 320, f1: 460, dur: 0.065, delay: 0, type: "sawtooth", vol: 0.09 },
    { f0: 360, f1: 520, dur: 0.075, delay: 0.105, type: "sawtooth", vol: 0.1 }
  ],
  bunny: [
    { f0: 720, f1: 820, dur: 0.045, delay: 0, type: "sine", vol: 0.12 },
    { f0: 840, f1: 960, dur: 0.045, delay: 0.07, type: "sine", vol: 0.13 },
    { f0: 980, f1: 1120, dur: 0.055, delay: 0.14, type: "sine", vol: 0.14 }
  ],
  bear: [
    { f0: 196, f1: 224, dur: 0.13, delay: 0, type: "triangle", vol: 0.17 },
    { f0: 174, f1: 198, dur: 0.15, delay: 0.15, type: "sine", vol: 0.15 }
  ],
  fox: [
    { f0: 690, f1: 1120, dur: 0.07, delay: 0, type: "triangle", vol: 0.14 },
    { f0: 980, f1: 740, dur: 0.065, delay: 0.09, type: "triangle", vol: 0.12 },
    { f0: 1060, f1: 1320, dur: 0.065, delay: 0.17, type: "sine", vol: 0.13 }
  ],
  panda: [
    { f0: 330, f1: 340, dur: 0.095, delay: 0, type: "sine", vol: 0.15 },
    { f0: 392, f1: 404, dur: 0.095, delay: 0.12, type: "sine", vol: 0.15 },
    { f0: 294, f1: 278, dur: 0.135, delay: 0.24, type: "sine", vol: 0.14 }
  ],
  koala: [
    { f0: 246, f1: 212, dur: 0.145, delay: 0, type: "sine", vol: 0.14 },
    { f0: 220, f1: 186, dur: 0.175, delay: 0.17, type: "sine", vol: 0.12 }
  ],
  penguin: [
    { f0: 490, f1: 560, dur: 0.08, delay: 0, type: "sawtooth", vol: 0.08 },
    { f0: 620, f1: 580, dur: 0.09, delay: 0.1, type: "square", vol: 0.06 }
  ],
  otter: [
    { f0: 760, f1: 940, dur: 0.05, delay: 0, type: "sine", vol: 0.13 },
    { f0: 880, f1: 1080, dur: 0.05, delay: 0.065, type: "sine", vol: 0.14 },
    { f0: 790, f1: 1020, dur: 0.062, delay: 0.13, type: "triangle", vol: 0.14 }
  ],
  lion: [
    { f0: 220, f1: 260, dur: 0.095, delay: 0, type: "sawtooth", vol: 0.09 },
    { f0: 248, f1: 128, dur: 0.22, delay: 0.105, type: "sawtooth", vol: 0.1 }
  ],
  hamster: [
    { f0: 1480, f1: 1780, dur: 0.036, delay: 0, type: "sine", vol: 0.11 },
    { f0: 1620, f1: 1920, dur: 0.036, delay: 0.052, type: "sine", vol: 0.11 },
    { f0: 1760, f1: 2060, dur: 0.044, delay: 0.104, type: "sine", vol: 0.12 }
  ],
  owl: [
    { f0: 415, f1: 392, dur: 0.155, delay: 0, type: "sine", vol: 0.15 },
    { f0: 392, f1: 349, dur: 0.23, delay: 0.22, type: "sine", vol: 0.14 }
  ],
  dino: [
    { f0: 116, f1: 92, dur: 0.14, delay: 0, type: "sawtooth", vol: 0.11 },
    { f0: 152, f1: 102, dur: 0.19, delay: 0.16, type: "triangle", vol: 0.17 }
  ],
  seal: [
    { f0: 540, f1: 760, dur: 0.08, delay: 0, type: "triangle", vol: 0.14 },
    { f0: 760, f1: 620, dur: 0.09, delay: 0.09, type: "sine", vol: 0.15 },
    { f0: 620, f1: 860, dur: 0.11, delay: 0.19, type: "triangle", vol: 0.14 }
  ],
  wolf: [
    { f0: 290, f1: 520, dur: 0.18, delay: 0, type: "sine", vol: 0.16 },
    { f0: 520, f1: 480, dur: 0.22, delay: 0.18, type: "triangle", vol: 0.15 },
    { f0: 480, f1: 280, dur: 0.24, delay: 0.40, type: "sine", vol: 0.13 }
  ],
  frog: [
    { f0: 240, f1: 190, dur: 0.08, delay: 0, type: "sawtooth", vol: 0.09 },
    { f0: 260, f1: 200, dur: 0.09, delay: 0.11, type: "sawtooth", vol: 0.1 }
  ],
  dolphin: [
    { f0: 1450, f1: 2250, dur: 0.09, delay: 0, type: "sine", vol: 0.11 },
    { f0: 2250, f1: 1700, dur: 0.11, delay: 0.1, type: "sine", vol: 0.11 }
  ],
  tiger: [
    { f0: 185, f1: 230, dur: 0.11, delay: 0, type: "sawtooth", vol: 0.1 },
    { f0: 220, f1: 112, dur: 0.23, delay: 0.12, type: "sawtooth", vol: 0.11 }
  ],
  elephant: [
    { f0: 260, f1: 620, dur: 0.17, delay: 0, type: "sawtooth", vol: 0.1 },
    { f0: 620, f1: 420, dur: 0.21, delay: 0.18, type: "triangle", vol: 0.13 }
  ]
};

const REAL_PET_SFX_CLIPS = {
  eat: "./sounds/accion_alimentar.wav",
  bath: "./sounds/accion_banar.wav",
  sleep: "./sounds/accion_dormir.wav",
  play: "./sounds/accion_jugar.wav",
  puppy: "./sounds/animal_perro.mp3",
  perro: "./sounds/animal_perro.mp3",
  kitty: "./sounds/animal_gato.mp3",
  gato: "./sounds/animal_gato.mp3",
  lion: "./sounds/animal_leon.mp3",
  leon: "./sounds/animal_leon.mp3",
  wolf: "./sounds/animal_lobo.mp3",
  lobo: "./sounds/animal_lobo.mp3",
  elephant: "./sounds/animal_elefante.mp3",
  elefante: "./sounds/animal_elefante.mp3",
  monkey: "./sounds/animal_mono.mp3",
  mono: "./sounds/animal_mono.mp3",
  bird: "./sounds/animal_pajaro.mp3",
  pajaro: "./sounds/animal_pajaro.mp3",
  owl: "./sounds/animal_buho.mp3",
  buho: "./sounds/animal_buho.mp3",
  cow: "./sounds/animal_vaca.mp3",
  vaca: "./sounds/animal_vaca.mp3",
  horse: "./sounds/animal_caballo.mp3",
  caballo: "./sounds/animal_caballo.mp3",
  sheep: "./sounds/animal_oveja.mp3",
  oveja: "./sounds/animal_oveja.mp3",
  pig: "./sounds/animal_cerdo.mp3",
  cerdo: "./sounds/animal_cerdo.mp3",
  duck: "./sounds/animal_pato.mp3",
  pato: "./sounds/animal_pato.mp3",
  frog: "./sounds/animal_rana.mp3",
  rana: "./sounds/animal_rana.mp3",
  dolphin: "./sounds/animal_delfin.mp3",
  delfin: "./sounds/animal_delfin.mp3",
  cricket: "./sounds/animal_grillo.mp3",
  grillo: "./sounds/animal_grillo.mp3",
  fox: "./sounds/animal_zorro.mp3",
  zorro: "./sounds/animal_zorro.mp3",
  tiger: "./sounds/animal_tigre.mp3",
  tigre: "./sounds/animal_tigre.mp3",
  bear: "./sounds/animal_oso.mp3",
  oso: "./sounds/animal_oso.mp3",
  eagle: "./sounds/animal_aguila.mp3",
  aguila: "./sounds/animal_aguila.mp3",
  seal: "./sounds/pet_seal.wav",
  foca: "./sounds/pet_seal.wav"
};

const petSfx = (() => {
  let ctx = null;
  let muted = false;
  let activeAudio = null;
  let activePlayingKind = null;
  let fallbackEndTimer = null;
  let sequenceTimer = null;
  const audioPool = new Map();
  const playbackListeners = new Set();
  const lastMs = {};
  try { muted = localStorage.getItem(PET91_MUTE_KEY) === "1"; } catch { /* ignore */ }

  function emitPlayback(kind) {
    const normalized = kind ? String(kind).trim().toLowerCase() : null;
    if (activePlayingKind === normalized) return;
    activePlayingKind = normalized;
    playbackListeners.forEach((fn) => {
      try { fn(activePlayingKind); } catch { /* ignore */ }
    });
    try {
      if (typeof window !== "undefined" && typeof window.dispatchEvent === "function" && typeof CustomEvent === "function") {
        window.dispatchEvent(new CustomEvent("amor-pet-sfx-change", { detail: { kind: activePlayingKind } }));
      }
    } catch { /* ignore */ }
  }

  function ensureCtx() {
    if (ctx) return ctx;
    const AudioCtx = window.AudioContext || window.webkitAudioContext;
    if (!AudioCtx) return null;
    try { ctx = new AudioCtx(); } catch { return null; }
    return ctx;
  }

  function isGloballyMuted() {
    try { return typeof isSoundEnabled === "function" ? !isSoundEnabled() : false; }
    catch { return false; }
  }

  function stopRealAudio() {
    if (sequenceTimer) {
      clearTimeout(sequenceTimer);
      sequenceTimer = null;
    }
    if (fallbackEndTimer) {
      clearTimeout(fallbackEndTimer);
      fallbackEndTimer = null;
    }
    if (activeAudio) {
      try {
        activeAudio.pause();
        activeAudio.currentTime = 0;
      } catch { /* ignore */ }
      activeAudio = null;
    }
    if (activePlayingKind) emitPlayback(null);
  }

  function getRealAudio(src) {
    let audio = audioPool.get(src);
    if (!audio) {
      audio = new Audio(src);
      audio.preload = "auto";
      audioPool.set(src, audio);
    }
    return audio;
  }

  function playRealClip(kind, onEnded = null) {
    const src = REAL_PET_SFX_CLIPS[kind];
    if (!src || typeof Audio !== "function") return false;
    try {
      stopRealAudio();
      const audio = getRealAudio(src);
      audio.volume = ["eat", "bath", "sleep", "play"].includes(kind) ? 0.72 : 0.78;
      audio.currentTime = 0;
      activeAudio = audio;
      audio.onplay = () => {
        if (activeAudio === audio) emitPlayback(kind);
      };
      audio.onended = () => {
        if (activeAudio === audio) {
          activeAudio = null;
          emitPlayback(null);
        }
        if (typeof onEnded === "function") onEnded();
      };
      audio.onerror = () => {
        if (activeAudio === audio) {
          activeAudio = null;
          emitPlayback(null);
        }
        if (typeof onEnded === "function") onEnded();
      };
      emitPlayback(kind);
      const playPromise = audio.play();
      if (playPromise && typeof playPromise.catch === "function") {
        playPromise.catch(() => {
          if (activeAudio === audio) {
            activeAudio = null;
            emitPlayback(null);
          }
        });
      }
      return true;
    } catch {
      emitPlayback(null);
      return false;
    }
  }

  function toneGlide(f0, f1, durSec, type = "sine", delay = 0, vol = 0.14) {
    const c = ensureCtx();
    if (!c) return;
    if (c.state === "suspended") c.resume().catch(() => {});
    const now = c.currentTime + delay;
    const osc = c.createOscillator();
    const gain = c.createGain();
    osc.type = type;
    osc.frequency.setValueAtTime(Math.max(40, f0), now);
    if (Math.abs(f1 - f0) > 1) {
      osc.frequency.exponentialRampToValueAtTime(Math.max(40, f1), now + durSec);
    }
    gain.gain.setValueAtTime(0.0001, now);
    gain.gain.exponentialRampToValueAtTime(vol, now + 0.015);
    gain.gain.exponentialRampToValueAtTime(0.0001, now + durSec);
    osc.connect(gain);
    gain.connect(c.destination);
    osc.start(now);
    osc.stop(now + durSec + 0.025);
  }

  return {
    isMuted: () => muted,
    isEffectivelyMuted: () => muted || isGloballyMuted(),
    getPlayingKind: () => activePlayingKind,
    isPlaying: () => Boolean(activePlayingKind),
    onPlaybackChange: (fn) => {
      if (typeof fn !== "function") return () => {};
      playbackListeners.add(fn);
      return () => playbackListeners.delete(fn);
    },
    toggleMute: () => {
      muted = !muted;
      if (muted) stopRealAudio();
      try { localStorage.setItem(PET91_MUTE_KEY, muted ? "1" : "0"); } catch { /* ignore */ }
      if (!muted && !isGloballyMuted()) toneGlide(620, 680, 0.08, "sine", 0, 0.1);
      return muted;
    },
    playSpecies: (speciesKey) => {
      const k = String(speciesKey || "").trim().toLowerCase();
      if (REAL_PET_SFX_CLIPS[k] || SPECIES_SFX_PROFILES[k]) {
        petSfx.play(k);
      } else {
        petSfx.play("tap");
      }
    },
    play: (kind) => {
      if (muted || isGloballyMuted()) return;
      const k = String(kind || "").trim().toLowerCase();
      const now = Date.now();
      const isHeavySpecies = ["seal", "foca", "wolf", "lobo", "lion", "leon", "tiger", "tigre", "elephant", "elefante", "dino"].includes(k);
      const isSpecies = Boolean(REAL_PET_SFX_CLIPS[k] && !["eat", "bath", "sleep", "play"].includes(k)) || Boolean(SPECIES_SFX_PROFILES[k]);
      const cd = k === "tap" ? 90 : isHeavySpecies ? 680 : isSpecies ? 560 : 200;
      if (lastMs[k] && now - lastMs[k] < cd) return;
      lastMs[k] = now;

      if (REAL_PET_SFX_CLIPS[k] && playRealClip(k)) {
        return;
      }

      const spNotes = SPECIES_SFX_PROFILES[k];
      if (spNotes) {
        let maxEndSec = 0;
        for (const n of spNotes) {
          toneGlide(n.f0, n.f1, n.dur, n.type, n.delay, n.vol);
          maxEndSec = Math.max(maxEndSec, (n.delay || 0) + (n.dur || 0));
        }
        emitPlayback(k);
        if (fallbackEndTimer) clearTimeout(fallbackEndTimer);
        fallbackEndTimer = setTimeout(() => {
          fallbackEndTimer = null;
          if (activePlayingKind === k && !activeAudio) emitPlayback(null);
        }, Math.max(220, Math.round(maxEndSec * 1000) + 60));
        return;
      }
      if (k === "eat") { toneGlide(420, 420, 0.08, "triangle", 0, 0.16); toneGlide(320, 320, 0.08, "triangle", 0.09, 0.14); toneGlide(510, 560, 0.1, "sine", 0.18, 0.16); }
      else if (k === "bath") { toneGlide(680, 740, 0.07, "sine", 0, 0.12); toneGlide(920, 990, 0.08, "sine", 0.08, 0.12); toneGlide(1220, 1280, 0.1, "sine", 0.16, 0.11); }
      else if (k === "sleep") { toneGlide(392, 370, 0.16, "sine", 0, 0.1); toneGlide(330, 310, 0.2, "sine", 0.17, 0.08); toneGlide(262, 246, 0.26, "sine", 0.36, 0.06); }
      else if (k === "play") { toneGlide(523, 540, 0.08, "triangle", 0, 0.14); toneGlide(659, 680, 0.08, "triangle", 0.09, 0.15); toneGlide(784, 840, 0.12, "sine", 0.18, 0.16); }
      else if (k === "sick") { toneGlide(310, 270, 0.14, "sawtooth", 0, 0.08); toneGlide(230, 196, 0.2, "sawtooth", 0.15, 0.07); }
      else if (k === "cure") { toneGlide(523, 523, 0.09, "sine", 0, 0.14); toneGlide(659, 659, 0.09, "sine", 0.1, 0.14); toneGlide(784, 784, 0.1, "sine", 0.2, 0.15); toneGlide(1046, 1080, 0.22, "sine", 0.3, 0.16); }
      else if (k === "win") { toneGlide(523, 523, 0.09, "triangle", 0, 0.15); toneGlide(659, 659, 0.09, "triangle", 0.09, 0.16); toneGlide(784, 784, 0.1, "triangle", 0.18, 0.16); toneGlide(1046, 1060, 0.25, "sine", 0.28, 0.18); }
      else { toneGlide(580, 600, 0.06, "sine", 0, 0.1); }
    },
    playActionThenSpecies: (actionKind, speciesKey, gapSec = 0.14) => {
      if (muted || isGloballyMuted()) return;
      const now = Date.now();
      const act = String(actionKind || "").trim().toLowerCase();
      const k = String(speciesKey || "").trim().toLowerCase();
      const hasRealAction = Boolean(REAL_PET_SFX_CLIPS[act]);
      const hasRealSpecies = Boolean(REAL_PET_SFX_CLIPS[k] && !["eat", "bath", "sleep", "play"].includes(k));
      const spNotes = SPECIES_SFX_PROFILES[k];

      if (hasRealAction) {
        const actCd = 200;
        const canPlayAction = !lastMs[act] || now - lastMs[act] >= actCd;
        if (canPlayAction) {
          lastMs[act] = now;
          const played = playRealClip(act, () => {
            if (muted || isGloballyMuted()) return;
            if (hasRealSpecies || spNotes) {
              sequenceTimer = setTimeout(() => {
                sequenceTimer = null;
                if (!muted && !isGloballyMuted()) {
                  petSfx.play(k);
                }
              }, Math.max(0, Math.round(gapSec * 1000)));
            }
          });
          if (played) return;
        } else if (hasRealSpecies || spNotes) {
          petSfx.play(k);
          return;
        }
      }

      const actionMap = {
        eat: [
          { f0: 420, f1: 400, dur: 0.075, delay: 0, type: "triangle", vol: 0.15 },
          { f0: 320, f1: 300, dur: 0.07, delay: 0.085, type: "triangle", vol: 0.13 },
          { f0: 510, f1: 560, dur: 0.095, delay: 0.165, type: "sine", vol: 0.15 }
        ],
        bath: [
          { f0: 680, f1: 740, dur: 0.07, delay: 0, type: "sine", vol: 0.12 },
          { f0: 920, f1: 990, dur: 0.075, delay: 0.08, type: "sine", vol: 0.12 },
          { f0: 1200, f1: 1280, dur: 0.09, delay: 0.16, type: "sine", vol: 0.11 }
        ],
        sleep: [
          { f0: 392, f1: 370, dur: 0.14, delay: 0, type: "sine", vol: 0.1 },
          { f0: 330, f1: 310, dur: 0.17, delay: 0.15, type: "sine", vol: 0.085 },
          { f0: 262, f1: 246, dur: 0.21, delay: 0.32, type: "sine", vol: 0.065 }
        ],
        play: [
          { f0: 523, f1: 545, dur: 0.07, delay: 0, type: "triangle", vol: 0.13 },
          { f0: 659, f1: 685, dur: 0.07, delay: 0.08, type: "triangle", vol: 0.14 },
          { f0: 784, f1: 850, dur: 0.105, delay: 0.16, type: "sine", vol: 0.15 }
        ],
        cure: [
          { f0: 523, f1: 523, dur: 0.08, delay: 0, type: "sine", vol: 0.13 },
          { f0: 659, f1: 659, dur: 0.08, delay: 0.09, type: "sine", vol: 0.13 },
          { f0: 784, f1: 820, dur: 0.11, delay: 0.18, type: "sine", vol: 0.14 }
        ]
      };
      const actNotes = actionMap[act];
      let endOffset = 0;
      const actCd = 200;
      if (actNotes && (!lastMs[act] || now - lastMs[act] >= actCd)) {
        lastMs[act] = now;
        for (const n of actNotes) {
          toneGlide(n.f0, n.f1, n.dur, n.type, n.delay, n.vol);
          endOffset = Math.max(endOffset, n.delay + n.dur);
        }
      }
      if (hasRealSpecies) {
        sequenceTimer = setTimeout(() => {
          sequenceTimer = null;
          if (!muted && !isGloballyMuted()) {
            petSfx.play(k);
          }
        }, Math.max(0, Math.round(((endOffset > 0 ? endOffset + gapSec : 0)) * 1000)));
        return;
      }
      if (spNotes) {
        const isHeavy = ["seal", "wolf", "lion", "tiger", "elephant", "dino"].includes(k);
        const spCd = isHeavy ? 680 : 560;
        if (!lastMs[k] || now - lastMs[k] >= spCd) {
          lastMs[k] = now + Math.round(endOffset * 1000);
          const baseDelay = endOffset > 0 ? endOffset + gapSec : 0;
          for (const n of spNotes) {
            toneGlide(n.f0, n.f1, n.dur, n.type, baseDelay + n.delay, n.vol);
          }
        }
      }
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

function applyOfflineDecay(raw, nowMs = Date.now(), fallbackActiveSpecies = "chick") {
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
  const activePetId = SPECIES_MAP[base.activePetId] ? base.activePetId : (SPECIES_MAP[fallbackActiveSpecies] ? fallbackActiveSpecies : "chick");
  const unlockedPets = effectiveUnlockedPets(base.unlockedPets, activePetId);
  const processedOpIds = Array.isArray(base.processedOpIds)
    ? [...new Set(base.processedOpIds.map((x) => String(x || "").trim()).filter(Boolean))].slice(-MAX_PROCESSED_OPS)
    : [];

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
    updatedAtMs: Number(base.updatedAtMs) || 0,
    activePetId,
    unlockedPets,
    processedOpIds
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

  const coins = Math.max(0, Number(safe.petCoins ?? DEFAULT_COINS));
  const unlockedPets = effectiveUnlockedPets(p91?.unlockedPets, species.key);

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
    coins,
    unlockedPets,
    activePetId: species.key,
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
let selectorOpen = false;
let selectedFamily = "all";
let miniGameOpen = false;
let miniTab = "treats";
let draftSpecies = "chick";
let draftOutfit = "crown";
let draftName = "";
let draftInitialized = false;
let flushingPending = false;

const make = (tag, css = "", text = "", cls = "") => {
  const e = document.createElement(tag);
  if (cls) e.className = cls;
  if (css) e.style.cssText = css;
  if (text) e.textContent = text;
  return e;
};

const mkBtn = (text, fn, variant = "primary") => {
  const b = make(
    "button",
    "padding:10px 14px;min-height:48px;font-weight:700;font-size:0.9rem;white-space:nowrap;overflow:hidden;text-overflow:ellipsis;max-width:100%",
    text,
    `amor-pet-btn ${variant}`
  );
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

function animateElementBounce(node) {
  if (!node || prefersReducedMotion() || typeof node.animate !== "function") return;
  node.animate(
    [
      { transform: "scale(1) translateY(0px)" },
      { transform: "scale(1.14) translateY(-8px) rotate(-5deg)" },
      { transform: "scale(0.96) translateY(0px) rotate(3deg)" },
      { transform: "scale(1) translateY(0px)" }
    ],
    { duration: 400, easing: "cubic-bezier(0.22, 1, 0.36, 1)" }
  );
}

const open = mkBtn("🐾 Mascota", () => {
  petSfx.playSpecies(pet?.petSpecies || "chick");
  panel.style.display = "flex";
  notice = null;
  renderPanel();
}, "soft");
open.style.display = "none";

const panel = make(
  "div",
  "position:fixed;inset:0;z-index:998;display:none;flex-direction:column;align-items:center;justify-content:flex-start;overflow-y:auto;-webkit-overflow-scrolling:touch;padding:calc(20px + env(safe-area-inset-top)) 16px calc(88px + env(safe-area-inset-bottom));box-sizing:border-box",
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

async function unlockOrSwitchPet(speciesKey, rawName, outfitKey, options = {}) {
  if (!pet || busy) return;
  const sp = SPECIES_MAP[speciesKey];
  if (!sp) {
    showNotice("err", "Mascota no válida.");
    return;
  }
  const opId = options.opId || newOpId("switch");
  const isAdoptReset = Boolean(options.isAdoptReset);
  const nowMs = Date.now();
  const prevPet = { ...pet };
  const prevPet91 = { ...pet91 };

  const currentSpecies = prevPet.petSpecies || "chick";
  const currentCoins = Math.max(0, Number(prevPet.petCoins ?? DEFAULT_COINS));
  const unlockedSet = new Set(effectiveUnlockedPets(prevPet91.unlockedPets, currentSpecies));
  const processedOps = Array.isArray(prevPet91.processedOpIds) ? [...prevPet91.processedOpIds] : [];
  if (processedOps.includes(opId)) {
    showNotice("ok", `Cambio ya sincronizado (${sp.name}).`);
    return;
  }

  const alreadyUnlocked = unlockedSet.has(sp.key) || sp.price <= 0;
  const charge = alreadyUnlocked ? 0 : sp.price;
  if (!alreadyUnlocked && currentCoins < charge) {
    petSfx.play("sick");
    showNotice("err", `Necesitas ${charge} monedas 🪙 (tienes ${currentCoins}).`);
    return;
  }

  const unlockedOutfits = parseUnlockedOutfits(prevPet.petUnlockedOutfits);
  const safeOutfit = unlockedOutfits.has(outfitKey) && OUTFIT_MAP[outfitKey] ? outfitKey : (prevPet.petOutfit || "crown");
  const cleanName = (String(rawName || "").trim() || sp.name).slice(0, 40);
  const nextCoins = Math.max(0, currentCoins - charge);
  unlockedSet.add(sp.key);
  const nextUnlocked = [...unlockedSet];
  const nextOps = [...new Set([...processedOps, opId])].slice(-MAX_PROCESSED_OPS);

  if (!ref || !pet91Ref || !currentUid) {
    const queue = loadPendingOps();
    if (!queue.some((q) => q.opId === opId)) {
      queue.push({ opId, speciesKey: sp.key, petName: cleanName, outfitKey: safeOutfit, isAdoptReset, createdAtMs: nowMs });
      savePendingOps(queue);
    }
    showNotice("err", "Sin conexión: cambio guardado en cola para sincronizar.");
    return;
  }

  busy = true;
  renderPanel();
  try {
    // Re-read latest coins/pet91 if possible before debiting
    const latestRoomSnap = await getDoc(ref);
    const latestCoins = latestRoomSnap.exists()
      ? Math.max(0, Number(latestRoomSnap.data()?.petCoins ?? currentCoins))
      : currentCoins;
    const latestSpecies = latestRoomSnap.exists()
      ? (latestRoomSnap.data()?.petSpecies || currentSpecies)
      : currentSpecies;
    const latestP91Snap = await getDoc(pet91Ref).catch(() => null);
    let latestP91 = prevPet91;
    if (latestP91Snap?.exists?.() && latestP91Snap.data()?.body) {
      try { latestP91 = applyOfflineDecay(JSON.parse(latestP91Snap.data().body), nowMs, latestSpecies); } catch { /* ignore */ }
    }
    const serverOps = Array.isArray(latestP91.processedOpIds) ? latestP91.processedOpIds : [];
    if (serverOps.includes(opId)) {
      pet91 = latestP91;
      saveLocalPet91(pet91);
      savePendingOps(loadPendingOps().filter((q) => q.opId !== opId));
      busy = false;
      showNotice("ok", `Cambio ya sincronizado (${sp.name}).`);
      return;
    }
    const serverUnlocked = new Set(effectiveUnlockedPets(latestP91.unlockedPets, latestSpecies));
    const serverAlreadyOwned = serverUnlocked.has(sp.key) || sp.price <= 0;
    const serverCharge = serverAlreadyOwned ? 0 : sp.price;
    if (!serverAlreadyOwned && latestCoins < serverCharge) {
      petSfx.play("sick");
      busy = false;
      showNotice("err", `Necesitas ${serverCharge} monedas 🪙 (tienes ${latestCoins}).`);
      return;
    }

    const finalCoins = Math.max(0, latestCoins - serverCharge);
    serverUnlocked.add(sp.key);
    const roomPayload = {
      petSpecies: sp.key,
      petName: cleanName,
      petOutfit: safeOutfit,
      petLastCaredAtMillis: nowMs,
      updatedAt: serverTimestamp()
    };
    if (serverCharge > 0) roomPayload.petCoins = finalCoins;
    if (isAdoptReset) {
      roomPayload.petHappiness = 90;
      roomPayload.petEnergy = 90;
      roomPayload.petHunger = 90;
      roomPayload.petLastFedAtMillis = nowMs;
      roomPayload.petStageBonusXp = 0;
      roomPayload.petStatus = "active";
    }

    const nextPet91State = {
      ...(isAdoptReset ? {
        v: 91, hunger: 90, hygiene: 90, energy: 90, happiness: 90, health: 95,
        isSick: false, isSleeping: false, isBathing: false, currentAction: "idle",
        lastFedAt: nowMs, lastBathedAt: nowMs, lastTickAt: nowMs, actionEndsAt: 0
      } : latestP91),
      activePetId: sp.key,
      unlockedPets: [...serverUnlocked],
      processedOpIds: [...new Set([...serverOps, opId])].slice(-MAX_PROCESSED_OPS),
      updatedAtMs: nowMs
    };

    await updateDoc(ref, roomPayload);
    try {
      const members = Array.isArray(prevPet.memberUids) && prevPet.memberUids.length ? prevPet.memberUids.slice(0, 2) : [currentUid];
      await setDoc(pet91Ref, {
        coupleId: currentCoupleId,
        authorUid: currentUid,
        memberUids: members.includes(currentUid) ? members : [currentUid, ...members].slice(0, 2),
        memoryType: "tastes",
        category: "turn_game",
        title: "Estado Mascota 9.1",
        body: JSON.stringify(nextPet91State).slice(0, 3900),
        emoji: "🐾",
        eventTimestamp: nowMs,
        updatedAt: serverTimestamp()
      }, { merge: true });
    } catch (innerErr) {
      // Roll back room fields if saving unlockedPets/opId fails
      try {
        await updateDoc(ref, {
          petSpecies: latestSpecies,
          petCoins: latestCoins,
          updatedAt: serverTimestamp()
        });
      } catch { /* ignore */ }
      throw innerErr;
    }

    pet = { ...prevPet, ...roomPayload, petCoins: finalCoins };
    pet91 = nextPet91State;
    saveLocalPet91(pet91);
    savePendingOps(loadPendingOps().filter((q) => q.opId !== opId));
    adoptOpen = false;
    selectorOpen = false;
    draftInitialized = false;
    petSfx.playSpecies(sp.key);
    pulse();
    const okMsg = serverCharge > 0
      ? `¡Desbloqueaste a ${sp.name} ${sp.emoji} por ${serverCharge} 🪙 y ahora es ${cleanName}!`
      : isAdoptReset
        ? `¡Adoptaron de nuevo a ${cleanName}! 🥚💖`
        : `¡Activaste a ${cleanName} (${sp.name}) ${sp.emoji}!`;
    showNotice("ok", okMsg);
    return { ok: true, msg: okMsg, charged: serverCharge, opId, activePetId: sp.key, unlockedPets: [...serverUnlocked], coins: finalCoins };
  } catch (e) {
    // Revert local state cleanly
    pet = prevPet;
    pet91 = prevPet91;
    saveLocalPet91(prevPet91);
    const msg = String(e?.message || "");
    const looksOffline = !navigator.onLine || /offline|network|unavailable|timeout/i.test(msg);
    if (looksOffline) {
      const queue = loadPendingOps();
      if (!queue.some((q) => q.opId === opId)) {
        queue.push({ opId, speciesKey: sp.key, petName: cleanName, outfitKey: safeOutfit, isAdoptReset, createdAtMs: nowMs });
        savePendingOps(queue);
      }
    }
    petSfx.play("sick");
    const errMsg = looksOffline
      ? "Sin conexión: se revirtió el cambio y quedó en cola."
      : `No se pudo guardar (${msg || "error"}); se revirtió el cambio.`;
    showNotice("err", errMsg);
    return { ok: false, msg: errMsg, queued: looksOffline, reverted: true, opId };
  } finally {
    busy = false;
    renderPanel();
  }
}

async function flushPendingOps() {
  if (flushingPending || !ref || !pet91Ref || !pet || !navigator.onLine) return;
  const queue = loadPendingOps();
  if (!queue.length) return;
  flushingPending = true;
  try {
    for (const op of queue) {
      await unlockOrSwitchPet(op.speciesKey, op.petName, op.outfitKey, { opId: op.opId, isAdoptReset: op.isAdoptReset });
    }
  } finally {
    flushingPending = false;
  }
}

window.addEventListener("online", () => { flushPendingOps(); });

async function executeAction(actionKey, fromQueue = false) {
  if (!pet) return;
  const now = Date.now();
  const base = applyOfflineDecay(pet91, now, pet.petSpecies || "chick");
  let next = { ...base, lastTickAt: now, updatedAtMs: now };
  let roomChanges = {};
  let msg = "";
  let sfxKey = "tap";

  if (actionKey === "eating") {
    next = { ...next, hunger: clamp(base.hunger + 26, 0, 100), happiness: clamp(base.happiness + 8, 0, 100), energy: clamp(base.energy + 4, 0, 100), isSleeping: false, isBathing: false, currentAction: "eating", lastFedAt: now, actionEndsAt: now + ACTION_DURATIONS.eating };
    roomChanges = { petHunger: next.hunger, petHappiness: next.happiness, petEnergy: next.energy, petLastFedAtMillis: now, petStatus: "active" };
    msg = "¡Qué rico snack, ñam ñam! 🍓";
    sfxKey = pet.petSpecies && SPECIES_SFX_PROFILES[pet.petSpecies] ? pet.petSpecies : "eat";
  } else if (actionKey === "bathing") {
    next = { ...next, hygiene: clamp(base.hygiene + 34, 0, 100), happiness: clamp(base.happiness + 7, 0, 100), health: clamp(base.health + 5, 0, 100), isSleeping: false, isBathing: true, currentAction: "bathing", lastBathedAt: now, actionEndsAt: now + ACTION_DURATIONS.bathing };
    roomChanges = { petHappiness: next.happiness, petLastCaredAtMillis: now };
    msg = "¡Burbujas frescas! Qué bien huelo 🫧";
    sfxKey = "bath";
  } else if (actionKey === "playing") {
    next = { ...next, happiness: clamp(base.happiness + 14, 0, 100), energy: clamp(base.energy - 6, 0, 100), hunger: clamp(base.hunger - 4, 0, 100), hygiene: clamp(base.hygiene - 3, 0, 100), isSleeping: false, isBathing: false, currentAction: "playing", actionEndsAt: now + ACTION_DURATIONS.playing };
    roomChanges = { petHappiness: next.happiness, petEnergy: next.energy, petLastCaredAtMillis: now };
    msg = "¡Jugar juntos es lo mejor! 🎾";
    sfxKey = pet.petSpecies && SPECIES_SFX_PROFILES[pet.petSpecies] ? pet.petSpecies : "play";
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

  const actionSfxKey = actionKey === "eating"
    ? "eat"
    : actionKey === "bathing"
      ? "bath"
      : actionKey === "playing"
        ? "play"
        : actionKey === "sleeping"
          ? "sleep"
          : actionKey === "curing"
            ? "cure"
            : sfxKey;
  if (actionSfxKey === "eat" || actionSfxKey === "bath" || actionSfxKey === "play" || actionSfxKey === "sleep" || actionSfxKey === "cure") {
    petSfx.playActionThenSpecies(actionSfxKey, pet.petSpecies || "chick");
  } else {
    petSfx.play(sfxKey);
  }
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

setInterval(() => {
  if (document.hidden || panel.style.display !== "flex" || !pet) return;
  const now = Date.now();
  const running = Number(pet91.actionEndsAt) > now && ACTION_DURATIONS[pet91.currentAction];
  if (!running && actionQueue.length > 0) {
    const nextAct = actionQueue.shift();
    executeAction(nextAct, true);
  } else if (!running && (pet91.actionEndsAt > 0 || queueNotice)) {
    pet91 = applyOfflineDecay(pet91, now, pet.petSpecies || "chick");
    saveLocalPet91(pet91);
    queueNotice = "";
    renderPanel();
  }
}, 500);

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
    const base = applyOfflineDecay(pet91, now, pet?.petSpecies || "chick");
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
    for (let i = 0; i < 4; i++) {
      const b = make("button", "min-height:60px;border-radius:12px;font-size:1.4rem", "🎁", "amor-pet-chip");
      b.type = "button";
      b.onclick = () => {
        if (i === target) {
          b.textContent = c.species.emoji;
          petSfx.playSpecies(c.species.key);
          rewardPet("Escondite Express", 12, 0, 8, -2);
        } else {
          b.textContent = "💨";
          petSfx.play("tap");
          info.textContent = "No estaba ahí — prueba otra vez 🎁";
        }
        target = Math.floor(Math.random() * 4);
      };
      row.append(b);
    }
    wrap.append(info, row);
  }
  return wrap;
}

function renderPetSelectorBox(computed, isAdoptReset = false) {
  if (!draftInitialized) {
    draftSpecies = computed.species.key;
    draftOutfit = computed.unlockedOutfits.has(computed.outfit.key) ? computed.outfit.key : "crown";
    draftName = computed.petName;
    draftInitialized = true;
  }
  const unlockedSet = new Set(computed.unlockedPets || STARTER_PETS);
  const previewSp = SPECIES_MAP[draftSpecies] || SPECIES_MAP.chick;
  const isPreviewActive = previewSp.key === computed.activePetId && !isAdoptReset;
  const isPreviewUnlocked = unlockedSet.has(previewSp.key) || previewSp.price <= 0;
  const canAffordPreview = computed.coins >= previewSp.price;

  const wrap = make("div", "width:100%;padding:14px;display:flex;flex-direction:column;gap:12px;text-align:left;box-sizing:border-box", "", "amor-pet-subcard");
  const head = make("div", "display:flex;justify-content:space-between;align-items:center;gap:8px;flex-wrap:wrap");
  head.append(
    make("div", "font-weight:800;font-size:0.98rem", isAdoptReset ? "Adoptar nueva mascota" : "Mascotas (16 modelos)"),
    make("div", "font-weight:800;font-size:0.84rem;padding:4px 10px;border-radius:999px;background:rgba(245,158,11,0.18);color:#92400e", `🪙 ${computed.coins}`)
  );
  wrap.append(head);

  // Live preview strip (does NOT charge coins!)
  const previewBox = make("div", "display:flex;align-items:center;gap:12px;padding:10px 12px;border-radius:14px;border:1px solid rgba(148,163,184,0.3);background:rgba(255,255,255,0.55)");
  const pvEmoji = make("div", "font-size:2.4rem;line-height:1;cursor:pointer", previewSp.emoji);
  if (previewSp.filter) pvEmoji.style.filter = previewSp.filter;
  pvEmoji.onclick = () => {
    petSfx.playSpecies(previewSp.key);
    animateElementBounce(pvEmoji);
  };
  const pvText = make("div", "flex:1;min-width:0;display:flex;flex-direction:column;gap:2px");
  pvText.append(
    make("div", "font-weight:800;font-size:0.92rem", `${previewSp.name} · ${previewSp.familyEmoji} ${previewSp.family}`),
    make("div", "font-size:0.78rem;opacity:0.85", previewSp.line),
    make("div", "font-size:0.74rem;font-weight:700;opacity:0.72", "Vista previa sin costo · se cobra solo al confirmar")
  );
  previewBox.append(pvEmoji, pvText);
  wrap.append(previewBox);

  // Name field
  const nameInput = make("input", "width:100%;box-sizing:border-box;min-height:48px;padding:10px 12px;font-size:0.94rem", "", "amor-pet-input");
  nameInput.type = "text";
  nameInput.maxLength = 40;
  nameInput.value = draftName;
  nameInput.placeholder = previewSp.name;
  nameInput.oninput = (e) => { draftName = e.target.value; };
  wrap.append(nameInput);

  // Family filter chips (single-line horizontal scroll, >=48px)
  const famRow = make("div", "display:flex;flex-wrap:nowrap;overflow-x:auto;gap:6px;padding-bottom:2px;-webkit-overflow-scrolling:touch");
  for (const fam of FAMILIES) {
    const fBtn = make("button", "padding:8px 12px;min-height:48px;white-space:nowrap;flex:0 0 auto;font-size:0.78rem;font-weight:700", fam.label, `amor-pet-chip${selectedFamily === fam.key ? " is-selected" : ""}`);
    fBtn.type = "button";
    fBtn.onclick = () => {
      selectedFamily = fam.key;
      petSfx.play("tap");
      renderPanel();
    };
    famRow.append(fBtn);
  }
  wrap.append(famRow);

  // 16-species card grid differentiated by family and state
  const grid = make("div", "", "", "pet16-grid");
  const visible = selectedFamily === "all" ? SPECIES : SPECIES.filter((s) => s.familyKey === selectedFamily);
  for (const sp of visible) {
    const spActive = sp.key === computed.activePetId && !isAdoptReset;
    const spUnlocked = unlockedSet.has(sp.key) || sp.price <= 0;
    const spPreview = draftSpecies === sp.key;
    const stateCls = spActive ? "is-active" : spUnlocked ? "is-unlocked" : "is-locked";
    const cardBtn = make(
      "button",
      "",
      "",
      `pet16-card pet16-fam-${sp.familyKey} ${stateCls}${spPreview ? " is-preview" : ""}`
    );
    cardBtn.type = "button";
    cardBtn.setAttribute("aria-pressed", String(spPreview));
    const top = make("div", "", "", "pet16-card-top");
    const ico = make("span", `font-size:1.55rem;line-height:1;${sp.filter ? `filter:${sp.filter}` : ""}`, sp.emoji);
    const famTag = make("span", "", `${sp.familyEmoji} ${sp.family}`, "pet16-family-tag");
    top.append(ico, famTag);

    const nm = make("div", "", sp.name, "pet16-name");
    const stLabel = spActive ? "● Activa" : spUnlocked ? "✓ Desbloqueada" : `🔒 ${sp.price} 🪙`;
    const st = make("div", "", stLabel, "pet16-state");

    cardBtn.append(top, nm, st);
    cardBtn.onclick = () => {
      draftSpecies = sp.key;
      petSfx.playSpecies(sp.key);
      renderPanel();
    };
    grid.append(cardBtn);
  }
  wrap.append(grid);

  // Pending offline queue notice
  const pendingCount = loadPendingOps().length;
  if (pendingCount > 0) {
    wrap.append(make("div", "font-size:0.75rem;font-weight:700;color:#b45309", `⏳ ${pendingCount} cambio(s) pendiente(s) por sincronizar.`));
  }

  // Confirm / Cancel row
  let confirmLabel = "Activar";
  let confirmEnabled = !busy;
  if (isAdoptReset) {
    confirmLabel = isPreviewUnlocked ? "Confirmar adopción" : `Desbloquear y adoptar · ${previewSp.price} 🪙`;
    confirmEnabled = !busy && (isPreviewUnlocked || canAffordPreview);
  } else if (isPreviewActive) {
    confirmLabel = "Guardar nombre";
    confirmEnabled = !busy;
  } else if (isPreviewUnlocked) {
    confirmLabel = `Activar ${previewSp.emoji}`;
    confirmEnabled = !busy;
  } else if (canAffordPreview) {
    confirmLabel = `Desbloquear · ${previewSp.price} 🪙`;
    confirmEnabled = !busy;
  } else {
    confirmLabel = `Faltan ${previewSp.price - computed.coins} 🪙`;
    confirmEnabled = false;
  }

  const confirmBtn = mkBtn(confirmLabel, () => unlockOrSwitchPet(draftSpecies, draftName, draftOutfit, { isAdoptReset }), "primary");
  confirmBtn.disabled = !confirmEnabled;
  confirmBtn.style.flex = "1";
  const cancelBtn = mkBtn("Cancelar", () => {
    adoptOpen = false;
    selectorOpen = false;
    draftInitialized = false;
    renderPanel();
  }, "ghost");
  const actRow = make("div", "display:flex;gap:8px;margin-top:4px");
  actRow.append(confirmBtn, cancelBtn);
  wrap.append(actRow);
  return wrap;
}

function renderPanel() {
  if (!pet) return;
  const c = computePet(pet, pet91);
  const children = [];

  // Header row with title + Coins + Mute SFX toggle
  const header = make("div", "width:100%;display:flex;align-items:center;justify-content:space-between;gap:8px");
  header.append(make("span", "font-size:0.8rem;font-weight:800;opacity:0.78", `MASCOTA 9.1 · 🪙 ${c.coins}`));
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

  const coopDone = coopTotal(petCoop) >= (petCoop.goal || PETCOOP_GOAL);
  const auroraClass = coopDone && petCoop.equippedEffect ? " has-aurora" : "";
  const stageClass = c.status === "deceased" ? "is-deceased" : `act-${c.currentAction}${c.isSick ? " is-sick" : ""}${auroraClass}`;
  const stage = make("div", "", "", `pet91-stage ${stageClass}`);
  const face = make("div", "font-size:4.2rem;line-height:1.1;cursor:pointer;position:relative;z-index:2", c.status === "runaway" ? "🧺" : c.species.emoji, "amor-pet-face");
  if (c.status !== "runaway" && c.species.filter) face.style.filter = c.species.filter;
  face.onclick = () => {
    petSfx.playSpecies(c.species.key);
    animateElementBounce(face);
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
  children.push(make("div", "font-size:0.86rem;font-weight:700", `${c.outfit.emoji} ${c.outfit.name} · ${c.species.familyEmoji} ${c.species.family} · ${ACTION_LABELS[c.currentAction] || "Tranquilo"}`, "amor-pet-sub"));

  if (notice?.text) children.push(make("div", "width:100%;box-sizing:border-box;padding:10px 12px;font-size:0.85rem;font-weight:700", notice.text, `amor-pet-notice ${notice.kind}`));
  if (queueNotice) children.push(make("div", "width:100%;box-sizing:border-box;padding:8px 12px;font-size:0.8rem;font-weight:700", `⏳ ${queueNotice}`, "amor-pet-notice ok"));

  if (c.status === "deceased") {
    if (adoptOpen) children.push(renderPetSelectorBox(c, true));
    else children.push(mkBtn("🥚 Adoptar nueva mascota", () => { petSfx.play("tap"); adoptOpen = true; draftInitialized = false; renderPanel(); }, "primary"));
  } else {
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

    const switchPetsBtn = mkBtn(
      selectorOpen ? "Ocultar mascotas" : `🐾 Mascotas (16) · ${c.unlockedPets.length}/16`,
      () => {
        petSfx.playSpecies(c.species.key);
        selectorOpen = !selectorOpen;
        if (selectorOpen) draftInitialized = false;
        renderPanel();
      },
      selectorOpen ? "primary" : "soft"
    );
    switchPetsBtn.style.width = "100%";
    children.push(switchPetsBtn);

    if (selectorOpen) children.push(renderPetSelectorBox(c, false));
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
      petSfx.playSpecies(c.species.key);
      pulse();
      const ev = {
        eventId: `pet_${Date.now()}_${Math.random().toString(36).slice(2, 7)}`,
        senderUid: currentUid,
        targetUid: partnerMember,
        sticker: c.species.emoji,
        label: `${c.petName} (${c.species.name})`,
        reaction: c.species.line || `¡${c.petName} te manda cariñitos!`,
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

  const closeBtn = mkBtn("Cerrar", () => {
    petSfx.play("tap");
    panel.style.display = "none";
    adoptOpen = false;
    selectorOpen = false;
    miniGameOpen = false;
    notice = null;
  }, "ghost");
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
  selectorOpen = false;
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
        flushPendingOps();
      });
      stopPet91 = onSnapshot(pet91Ref, (s) => {
        const body = s.data()?.body;
        if (!body) return;
        try {
          const parsed = JSON.parse(body);
          if ((parsed.updatedAtMs || 0) >= (pet91.updatedAtMs || 0)) {
            pet91 = applyOfflineDecay(parsed, Date.now(), pet?.petSpecies || "chick");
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

window.__amorPetBridge = {
  sfx: petSfx,
  species: SPECIES,
  getState: () => {
    const activePetId = pet?.petSpecies || pet91?.activePetId || "chick";
    const unlockedPets = effectiveUnlockedPets(pet91?.unlockedPets, activePetId);
    return {
      activePetId,
      unlockedPets,
      coins: Math.max(0, Number(pet?.petCoins ?? DEFAULT_COINS)),
      pendingCount: loadPendingOps().length,
      ready: Boolean(ref && pet91Ref && pet)
    };
  },
  unlockOrSwitchPet: (speciesKey, rawName, outfitKey, options) =>
    unlockOrSwitchPet(speciesKey, rawName, outfitKey, options),
  flushPendingOps: () => flushPendingOps()
};

const wait = setInterval(() => {
  const app = getApps()[0];
  if (!app) return;
  clearInterval(wait);
  db = getFirestore(app, FIRESTORE_DB_ID);
  onAuthStateChanged(getAuth(app), watch);
}, 500);
