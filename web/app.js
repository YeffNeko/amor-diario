import { LANGUAGES, getInitialLanguage, t, tDecQuestion } from "./i18n.js";
import {
  DEFAULT_FIREBASE_CONFIG,
  clearFirebaseOverride,
  resolveFirebaseConfig,
  saveFirebaseOverride
} from "./firebase-config.js";

// ---------------------------------------------------------------------------
// Constants matching Android com.example.amordiario (v8.0 Build 9)
// ---------------------------------------------------------------------------
const CACHE_KEY = "amor_diario_web_cache_v8";
const PREFS_KEY = "amor_diario_web_prefs_v8";
const TREE_DOC_ID = "xmas_tree_cfg";
const TREE_CATEGORY = "xmas_tree_config";
const GIFT_PREFIX = "xmas_gift|";
const TIMELOCK_PREFIX = "timelock|";
const THINKING_CATEGORY = "thinking_now";
const WEEKLY_TARGET = 14;

const MOODS = [
  { id: "miss", emoji: "🥺" },
  { id: "thinking", emoji: "💭" },
  { id: "happy", emoji: "🥰" },
  { id: "hug", emoji: "🤗" },
  { id: "kiss", emoji: "💋" },
  { id: "sleepy", emoji: "😴" }
];

const THINKING_PRESETS = [
  { key: "miss", emoji: "💭" },
  { key: "busy", emoji: "☕" },
  { key: "hug", emoji: "🫂" },
  { key: "soon", emoji: "✨" }
];

const LIGHT_STYLES = {
  warm_gold: ["#FFD54F", "#FFE082", "#FFB300"],
  candy: ["#FF4D5A", "#3AD07E", "#FFD54F"],
  winter_blue: ["#7CE8FF", "#E3F9FF", "#5FA8FF"],
  pastel: ["#FF9EC7", "#B8A1FF", "#9BF6FF", "#FFE699"],
  rainbow: ["#FF4D6D", "#FFB703", "#2EC4B6", "#4CC9F0", "#B5179E"]
};

const ORNAMENT_STYLES = {
  classic_red: { primary: "#D62839", secondary: "#FFD166" },
  golden_star: { primary: "#FFC857", secondary: "#FFF3B0" },
  snow_white: { primary: "#F4F7FB", secondary: "#A9D6E5" },
  rose_heart: { primary: "#FF6B9E", secondary: "#FFC2D4" },
  emerald: { primary: "#2A9D8F", secondary: "#E9C46A" }
};

const STAR_STYLES = {
  gold_star: "#FFD54F",
  moon: "#FFE6A7",
  ice_diamond: "#9CEBFF",
  heart_top: "#FF5C8A"
};

const WRAP_COLORS = {
  crimson: { box: "#D62839", shade: "#9B1C28" },
  emerald: { box: "#1F7A5C", shade: "#13503C" },
  royal_blue: { box: "#2A62B5", shade: "#1C437E" },
  rose_gold: { box: "#E07A9A", shade: "#B05371" },
  purple: { box: "#6B4E9B", shade: "#47306D" },
  ivory: { box: "#F3EFE8", shade: "#D4CBBF" }
};

const RIBBON_COLORS = {
  gold: "#FFD166",
  silver: "#E2E8F0",
  crimson: "#E63946",
  mint: "#6EE7B7",
  rose: "#FFA6C1"
};

const DEC_QUESTION_IDS = Array.from({ length: 12 }, (_, i) => `dec_${i + 1}`);

// ---------------------------------------------------------------------------
// Safe DOM / SVG Helpers (no innerHTML with user strings)
// ---------------------------------------------------------------------------
function el(tag, attrs = {}, children = []) {
  const node = document.createElement(tag);
  for (const [k, v] of Object.entries(attrs || {})) {
    if (v === undefined || v === null || v === false) continue;
    if (k === "class") node.className = String(v);
    else if (k === "text") node.textContent = String(v);
    else if (k === "dataset" && typeof v === "object") {
      for (const [dk, dv] of Object.entries(v)) node.dataset[dk] = String(dv);
    } else if (k === "style" && typeof v === "object") {
      Object.assign(node.style, v);
    } else if (k.startsWith("on") && typeof v === "function") {
      node.addEventListener(k.slice(2).toLowerCase(), v);
    } else {
      node.setAttribute(k, v === true ? "" : String(v));
    }
  }
  const list = Array.isArray(children) ? children : [children];
  for (const child of list) {
    if (child === undefined || child === null || child === false) continue;
    node.appendChild(typeof child === "string" || typeof child === "number"
      ? document.createTextNode(String(child))
      : child);
  }
  return node;
}

function svgEl(tag, attrs = {}, children = []) {
  const node = document.createElementNS("http://www.w3.org/2000/svg", tag);
  for (const [k, v] of Object.entries(attrs || {})) {
    if (v === undefined || v === null) continue;
    node.setAttribute(k, String(v));
  }
  for (const child of children) {
    if (child) node.appendChild(child);
  }
  return node;
}

// ---------------------------------------------------------------------------
// Date & Logic Helpers matching Android Kotlin implementations
// ---------------------------------------------------------------------------
function javaHashCode(str) {
  let h = 0;
  for (let i = 0; i < str.length; i++) {
    h = (Math.imul(31, h) + str.charCodeAt(i)) | 0;
  }
  return h;
}

function currentDayKey(ms = Date.now()) {
  const d = new Date(ms);
  const y = d.getFullYear();
  const m = String(d.getMonth() + 1).padStart(2, "0");
  const day = String(d.getDate()).padStart(2, "0");
  return `${y}-${m}-${day}`;
}

function getTodayDecQuestionId(dayKey = currentDayKey()) {
  const idx = (javaHashCode(dayKey) & 0x7fffffff) % DEC_QUESTION_IDS.length;
  return DEC_QUESTION_IDS[idx];
}

function isDecemberNow(ms = Date.now()) {
  return new Date(ms).getMonth() === 11;
}

function shouldShowTreeInNav(vis, ms = Date.now()) {
  if (vis === "always") return true;
  if (vis === "home_only") return false;
  return isDecemberNow(ms);
}

function dec25UnlockMillis(refMs = Date.now()) {
  const d = new Date(refMs);
  return new Date(d.getFullYear(), 11, 25, 0, 0, 0, 0).getTime();
}

function computeCountdown(targetMs, nowMs) {
  const diff = targetMs - nowMs;
  if (diff <= 0) return { days: 0, hours: 0, minutes: 0, isUnlocked: true };
  const totalMin = Math.ceil(diff / 60000);
  const days = Math.floor(totalMin / (24 * 60));
  const hours = Math.floor((totalMin % (24 * 60)) / 60);
  const minutes = totalMin % 60;
  return { days, hours, minutes, isUnlocked: false };
}

function encodeTreeConfig(cfg) {
  const msg = (cfg.baseMessage || "").replace(/[|\n]/g, " ").trim().slice(0, 60);
  return `v1|${cfg.lightsStyle}|${cfg.ornamentStyle}|${cfg.starStyle}|${cfg.updatedAtMillis || Date.now()}|${msg}`;
}

function decodeTreeConfig(raw) {
  const fallback = {
    lightsStyle: "warm_gold",
    ornamentStyle: "classic_red",
    starStyle: "gold_star",
    updatedAtMillis: 0,
    baseMessage: ""
  };
  if (!raw || typeof raw !== "string" || !raw.startsWith("v1|")) return fallback;
  const parts = raw.trim().split("|");
  const baseMessage = parts.slice(5).join(" ").trim().slice(0, 60);
  return {
    lightsStyle: LIGHT_STYLES[parts[1]] ? parts[1] : "warm_gold",
    ornamentStyle: ORNAMENT_STYLES[parts[2]] ? parts[2] : "classic_red",
    starStyle: STAR_STYLES[parts[3]] ? parts[3] : "gold_star",
    updatedAtMillis: Number(parts[4]) || 0,
    baseMessage
  };
}

function parseGiftCategory(cat) {
  if (!cat || !cat.startsWith(GIFT_PREFIX)) return { wrap: "crimson", ribbon: "gold" };
  const parts = cat.slice(GIFT_PREFIX.length).split("|");
  return {
    wrap: WRAP_COLORS[parts[0]] ? parts[0] : "crimson",
    ribbon: RIBBON_COLORS[parts[1]] ? parts[1] : "gold"
  };
}

function packGiftCategory(wrap, ribbon) {
  return `${GIFT_PREFIX}${wrap}|${ribbon}`.slice(0, 60);
}

function tsToMillis(val) {
  if (!val) return 0;
  if (typeof val === "number") return val;
  if (typeof val.toMillis === "function") return val.toMillis();
  if (typeof val.seconds === "number") return val.seconds * 1000;
  return 0;
}

function formatDateTime(ms, lang) {
  if (!ms) return "";
  try {
    return new Intl.DateTimeFormat(lang, {
      year: "numeric", month: "short", day: "numeric", hour: "2-digit", minute: "2-digit"
    }).format(new Date(ms));
  } catch {
    return new Date(ms).toLocaleString();
  }
}

function defaultWeekRangeMs(nowMs = Date.now()) {
  const d = new Date(nowMs);
  d.setHours(0, 0, 0, 0);
  const dow = d.getDay(); // 0 Sun..6 Sat
  const daysSinceMon = (dow + 6) % 7;
  d.setDate(d.getDate() - daysSinceMon);
  const start = d.getTime();
  return { start, end: start + 7 * 86400000 };
}

function makeLocalId(prefix) {
  const rand = (globalThis.crypto?.randomUUID?.() || `${Date.now()}${Math.random().toString(16).slice(2)}`)
    .replace(/-/g, "").slice(0, 18);
  return `${prefix}_${rand}`;
}

// ---------------------------------------------------------------------------
// Preferences & Offline Cache
// ---------------------------------------------------------------------------
function loadPrefs() {
  try {
    const raw = localStorage.getItem(PREFS_KEY);
    if (raw) {
      const p = JSON.parse(raw);
      return {
        snowEnabled: p.snowEnabled !== false,
        treeTabVisibility: ["auto_dec", "always", "home_only"].includes(p.treeTabVisibility)
          ? p.treeTabVisibility
          : "auto_dec"
      };
    }
  } catch {
    // ignore
  }
  return { snowEnabled: true, treeTabVisibility: "auto_dec" };
}

function savePrefs(prefs) {
  try {
    localStorage.setItem(PREFS_KEY, JSON.stringify(prefs));
  } catch {
    // ignore
  }
}

function loadCache() {
  try {
    const raw = localStorage.getItem(CACHE_KEY);
    if (raw) return JSON.parse(raw);
  } catch {
    // ignore
  }
  return null;
}

function persistCache() {
  try {
    localStorage.setItem(CACHE_KEY, JSON.stringify({
      savedAt: Date.now(),
      profile: state.profile,
      couple: state.couple,
      members: state.members,
      memories: state.memories,
      blindQuestions: state.blindQuestions,
      messages: state.messages.slice(-150),
      treeDraft: state.treeDraft
    }));
  } catch {
    // ignore quota errors
  }
}

function buildSeedPreviewData() {
  const now = Date.now();
  const unlockMs = dec25UnlockMillis(now);
  return {
    members: [
      {
        userId: "local_me",
        displayName: "Tú",
        moodEmoji: "🥰",
        moodLabel: "Feliz",
        updatedAtMs: now - 3600000
      },
      {
        userId: "local_partner",
        displayName: "Tu pareja",
        moodEmoji: "💭",
        moodLabel: "Pensando en ti",
        updatedAtMs: now - 1800000
      }
    ],
    memories: [
      {
        id: TREE_DOC_ID,
        coupleId: "preview",
        authorUid: "local_me",
        memoryType: "tastes",
        category: TREE_CATEGORY,
        title: "Árbol de Navidad",
        body: encodeTreeConfig({
          lightsStyle: "warm_gold",
          ornamentStyle: "classic_red",
          starStyle: "heart_top",
          baseMessage: "Amor Diario · Navidad",
          updatedAtMillis: now
        }),
        emoji: "🎄",
        eventTimestamp: now,
        createdAtMs: now - 86400000,
        updatedAtMs: now
      },
      {
        id: "thinking_local_partner",
        coupleId: "preview",
        authorUid: "local_partner",
        memoryType: "tastes",
        category: THINKING_CATEGORY,
        title: "Pensando en ti",
        body: "Pensando en ti",
        emoji: "💭",
        eventTimestamp: now + 3 * 3600000,
        createdAtMs: now - 900000,
        updatedAtMs: now - 900000
      },
      {
        id: "xmas_demo_current",
        coupleId: "preview",
        authorUid: "local_partner",
        memoryType: "capsule",
        category: packGiftCategory("crimson", "gold"),
        title: "Para nuestra mañana de Navidad",
        body: "Gracias por llenar este año de risas, abrazos y calma. Qué suerte compartir otra Navidad contigo. Feliz Navidad, mi amor.",
        emoji: "🎁",
        eventTimestamp: unlockMs,
        openedAtMillis: null,
        openedByUid: null,
        createdAtMs: now - 7200000,
        updatedAtMs: now - 7200000
      },
      {
        id: "xmas_demo_2025",
        coupleId: "preview",
        authorUid: "local_me",
        memoryType: "capsule",
        category: packGiftCategory("emerald", "gold"),
        title: "Navidad 2025 · Recuerdo",
        body: "Esta carta queda guardada como nuestro recuerdo especial del año pasado.",
        emoji: "🎁",
        eventTimestamp: new Date(new Date().getFullYear() - 1, 11, 25, 0, 0, 0).getTime(),
        openedAtMillis: new Date(new Date().getFullYear() - 1, 11, 25, 9, 15, 0).getTime(),
        openedByUid: "local_partner",
        createdAtMs: new Date(new Date().getFullYear() - 1, 11, 20, 12, 0, 0).getTime(),
        updatedAtMs: new Date(new Date().getFullYear() - 1, 11, 25, 9, 15, 0).getTime()
      }
    ],
    blindQuestions: [],
    messages: [
      {
        id: "chat_demo_1",
        coupleId: "preview",
        senderUid: "local_partner",
        senderName: "Tu pareja",
        messageText: "¡Feliz Navidad! Cuando conectes tu Couple ID en Ajustes aquí aparecerán nuestros mensajes reales.",
        msgType: "text",
        heartReaction: true,
        reactionEmoji: "❤️",
        createdAtMs: now - 1800000
      }
    ]
  };
}

// ---------------------------------------------------------------------------
// Global App State
// ---------------------------------------------------------------------------
const initialPrefs = loadPrefs();
const cached = loadCache();
const seed = cached && (cached.memories?.length || cached.members?.length)
  ? cached
  : buildSeedPreviewData();

const state = {
  lang: getInitialLanguage(),
  tab: "home",
  prefs: initialPrefs,
  online: navigator.onLine,
  firebaseSource: "unconfigured",
  firebaseConfig: { ...DEFAULT_FIREBASE_CONFIG },
  fb: null, // { app, auth, db, fsMod, authMod }
  user: null,
  profile: cached?.profile || null,
  couple: cached?.couple || null,
  members: seed.members || [],
  memories: seed.memories || [],
  blindQuestions: seed.blindQuestions || [],
  messages: seed.messages || [],
  treeDraft: null,
  archiveExpanded: false,
  selectedDecQ: getTodayDecQuestionId(),
  modal: null, // { type: 'send_gift'|'open_gift'|'new_capsule'|'view_capsule', payload }
  giftAnimPhase: "idle", // idle | shaking | revealed
  installPromptEvent: null,
  toastTimer: null,
  unsubs: [],
  serverOffsetMs: 0,
  syncError: null, // { code, message, area }
  authResolved: false
};

function effectiveNow() {
  return Date.now() + state.serverOffsetMs;
}

function myUid() {
  return state.user?.uid || "local_me";
}

function memberUids() {
  const fromCouple = Array.isArray(state.couple?.memberUids) ? state.couple.memberUids : [];
  const uid = myUid();
  const merged = fromCouple.includes(uid) ? fromCouple : [uid, ...fromCouple];
  return [...new Set(merged.filter(Boolean))].slice(0, 2);
}

function isCloudReady() {
  return Boolean(state.fb && state.user && state.profile?.coupleId && state.online);
}

function getTreeConfig() {
  const doc = state.memories
    .filter((m) => m.id === TREE_DOC_ID || m.category === TREE_CATEGORY)
    .sort((a, b) => (b.updatedAtMs || b.eventTimestamp || 0) - (a.updatedAtMs || a.eventTimestamp || 0))[0];
  return decodeTreeConfig(doc?.body);
}

function getTreeDraft() {
  if (!state.treeDraft) state.treeDraft = { ...getTreeConfig() };
  return state.treeDraft;
}

function getGiftsSplit() {
  const nowMs = effectiveNow();
  const curYear = new Date(nowMs).getFullYear();
  const all = state.memories
    .filter((m) => m.memoryType === "capsule" && typeof m.category === "string" && m.category.startsWith(GIFT_PREFIX))
    .map((m) => {
      const { wrap, ribbon } = parseGiftCategory(m.category);
      const createdAtMs = m.createdAtMs || m.eventTimestamp || nowMs;
      const unlockAtMillis = m.eventTimestamp > 0 ? m.eventTimestamp : dec25UnlockMillis(createdAtMs);
      return {
        id: m.id,
        authorUid: m.authorUid,
        titleHint: m.title || "Regalo especial",
        letterBody: m.body || "",
        wrap,
        ribbon,
        unlockAtMillis,
        openedAtMillis: m.openedAtMillis > 0 ? m.openedAtMillis : null,
        openedByUid: m.openedByUid || null,
        createdAtMs
      };
    });

  const current = [];
  const archived = [];
  for (const g of all) {
    const giftYear = new Date(g.unlockAtMillis || g.createdAtMs || nowMs).getFullYear();
    if (g.openedAtMillis && giftYear < curYear) archived.push(g);
    else current.push(g);
  }
  current.sort((a, b) => Number(Boolean(a.openedAtMillis)) - Number(Boolean(b.openedAtMillis)) || b.createdAtMs - a.createdAtMs);
  archived.sort((a, b) => (b.unlockAtMillis || b.createdAtMs) - (a.unlockAtMillis || a.createdAtMs));
  return { current, archived };
}

function getCapsules() {
  return state.memories
    .filter((m) => m.memoryType === "capsule" && !(typeof m.category === "string" && m.category.startsWith(GIFT_PREFIX)))
    .sort((a, b) => (b.createdAtMs || 0) - (a.createdAtMs || 0));
}

function getMyMember() {
  return state.members.find((m) => m.userId === myUid()) || null;
}

function getPartnerMember() {
  return state.members.find((m) => m.userId !== myUid()) || null;
}

function getActiveThinking(excludeSelf = false) {
  const now = effectiveNow();
  return state.memories
    .filter((m) => m.category === THINKING_CATEGORY && m.title && (m.eventTimestamp || 0) > now)
    .filter((m) => !excludeSelf || m.authorUid !== myUid())
    .sort((a, b) => (b.updatedAtMs || b.eventTimestamp || 0) - (a.updatedAtMs || a.eventTimestamp || 0))[0] || null;
}

function computeStats() {
  const now = effectiveNow();
  const uid = myUid();
  const { start, end } = defaultWeekRangeMs(now);
  const myDays = new Set();
  const partnerDays = new Set();
  const weekDays = new Set();

  let myContrib = 0;
  let partnerContrib = 0;
  let weekAnswers = 0;
  let weekMemories = 0;
  let moodsShared = 0;

  for (const ans of state.blindQuestions) {
    const k = ans.dayKey && ans.dayKey.length === 10 ? ans.dayKey : currentDayKey(ans.createdAtMs || now);
    if (ans.authorUid === uid) myDays.add(k);
    else if (ans.authorUid) partnerDays.add(k);
    const ts = ans.createdAtMs || now;
    if (ts >= start && ts < end) {
      weekDays.add(k);
      weekAnswers++;
      if (ans.authorUid === uid) myContrib++;
      else partnerContrib++;
    }
  }

  for (const mem of state.memories) {
    if (mem.id === TREE_DOC_ID || mem.category === TREE_CATEGORY) continue;
    const ts = mem.createdAtMs || mem.eventTimestamp || 0;
    if (mem.category === THINKING_CATEGORY) {
      if (ts >= start && ts < end) moodsShared++;
      continue;
    }
    if (ts > 0) {
      const k = currentDayKey(ts);
      if (mem.authorUid === uid) myDays.add(k);
      else if (mem.authorUid) partnerDays.add(k);
      if (ts >= start && ts < end) {
        weekDays.add(k);
        weekMemories++;
        if (mem.authorUid === uid) myContrib++;
        else partnerContrib++;
      }
    }
  }

  for (const mb of state.members) {
    if ((mb.updatedAtMs || 0) >= start && (mb.updatedAtMs || 0) < end) moodsShared++;
  }

  const sharedSet = partnerDays.size > 0
    ? new Set([...myDays].filter((d) => partnerDays.has(d)))
    : myDays;

  let streak = 0;
  const cursor = new Date(now);
  cursor.setHours(12, 0, 0, 0);
  if (!sharedSet.has(currentDayKey(cursor.getTime()))) {
    cursor.setDate(cursor.getDate() - 1);
  }
  while (streak < 365 && sharedSet.has(currentDayKey(cursor.getTime()))) {
    streak++;
    cursor.setDate(cursor.getDate() - 1);
  }

  const totalProgress = Math.min(WEEKLY_TARGET, myContrib + partnerContrib);
  return {
    streak,
    weekDays: Math.min(7, weekDays.size),
    weekAnswers,
    weekMemories,
    moodsShared,
    myContrib,
    partnerContrib,
    totalProgress,
    rawProgress: myContrib + partnerContrib,
    progressPct: Math.min(100, Math.round((totalProgress / WEEKLY_TARGET) * 100))
  };
}

// ---------------------------------------------------------------------------
// Snowfall Canvas Overlay (Active only on Home & Tree when enabled)
// ---------------------------------------------------------------------------
const snowController = (() => {
  const canvas = document.getElementById("snow-canvas");
  const ctx = canvas.getContext("2d");
  let flakes = [];
  let rafId = null;
  let running = false;

  function resize() {
    const dpr = Math.min(window.devicePixelRatio || 1, 2);
    canvas.width = Math.floor(window.innerWidth * dpr);
    canvas.height = Math.floor(window.innerHeight * dpr);
    ctx.setTransform(dpr, 0, 0, dpr, 0, 0);
  }

  function seedFlakes() {
    const count = Math.min(58, Math.max(26, Math.floor(window.innerWidth / 22)));
    flakes = Array.from({ length: count }, () => ({
      x: Math.random() * window.innerWidth,
      y: Math.random() * window.innerHeight,
      r: 1.2 + Math.random() * 2.7,
      speed: 18 + Math.random() * 30,
      drift: (Math.random() - 0.5) * 18,
      phase: Math.random() * Math.PI * 2,
      alpha: 0.35 + Math.random() * 0.5
    }));
  }

  let lastTs = 0;
  function frame(ts) {
    if (!running) return;
    const dt = lastTs ? Math.min(0.05, (ts - lastTs) / 1000) : 0.016;
    lastTs = ts;
    const w = window.innerWidth;
    const h = window.innerHeight;
    ctx.clearRect(0, 0, w, h);

    for (const f of flakes) {
      f.y += f.speed * dt;
      f.x += (f.drift + Math.sin(ts * 0.001 + f.phase) * 12) * dt;
      if (f.y > h + 8) {
        f.y = -8;
        f.x = Math.random() * w;
      }
      if (f.x < -10) f.x = w + 10;
      if (f.x > w + 10) f.x = -10;
      ctx.beginPath();
      ctx.arc(f.x, f.y, f.r, 0, Math.PI * 2);
      ctx.fillStyle = `rgba(244, 248, 255, ${f.alpha})`;
      ctx.fill();
    }
    rafId = requestAnimationFrame(frame);
  }

  window.addEventListener("resize", () => {
    if (running) {
      resize();
      seedFlakes();
    }
  });

  return {
    sync(shouldRun) {
      if (shouldRun && !running) {
        running = true;
        canvas.classList.add("active");
        resize();
        seedFlakes();
        lastTs = 0;
        rafId = requestAnimationFrame(frame);
      } else if (!shouldRun && running) {
        running = false;
        canvas.classList.remove("active");
        if (rafId) cancelAnimationFrame(rafId);
        rafId = null;
        ctx.clearRect(0, 0, window.innerWidth, window.innerHeight);
      }
    }
  };
})();

// ---------------------------------------------------------------------------
// Toast notification
// ---------------------------------------------------------------------------
function showToast(msg) {
  const root = document.getElementById("toast-root");
  root.replaceChildren(el("div", { class: "toast", text: msg }));
  clearTimeout(state.toastTimer);
  state.toastTimer = setTimeout(() => root.replaceChildren(), 3200);
}

// ---------------------------------------------------------------------------
// Firebase v11 Modular CDN Integration
// ---------------------------------------------------------------------------
function describeFirebaseError(err, area = "firestore") {
  const code = err?.code || "unknown";
  if (code === "permission-denied") {
    return {
      code,
      area,
      message: "Permiso denegado en Firestore. Verifica que tu cuenta pertenezca al mismo Couple ID y que estés autenticado con Google."
    };
  }
  if (code === "unavailable" || code === "network-request-failed") {
    return {
      code,
      area,
      message: "No se pudo contactar a Firebase. Revisa tu conexión a internet o el estado de Firestore."
    };
  }
  if (code === "failed-precondition") {
    return {
      code,
      area,
      message: "Falta una condición o índice de Firestore para esta consulta."
    };
  }
  if (code === "not-found") {
    return {
      code,
      area,
      message: "No se encontró el documento en Firestore (revisa tu Couple ID)."
    };
  }
  if (code === "auth/popup-blocked" || code === "auth/cancelled-popup-request") {
    return {
      code,
      area,
      message: "Safari bloqueó la ventana de Google. Se usará redirección automática."
    };
  }
  if (code === "auth/unauthorized-domain") {
    return {
      code,
      area,
      message: "Este dominio no está autorizado en Firebase Authentication -> Dominios autorizados."
    };
  }
  return {
    code,
    area,
    message: String(err?.message || "Error al conectar con Firebase.")
  };
}

function getSyncPhase() {
  if (!state.online) return "offline";
  if (state.firebaseSource === "unconfigured" || !state.fb) return "no_config";
  if (!state.user) return "need_login";
  if (!state.profile?.coupleId) return "no_couple";
  if (state.syncError) return "error";
  return "synced";
}

function isIosStandaloneOrSafari() {
  const ua = navigator.userAgent || "";
  const isIOS = /iPad|iPhone|iPod/.test(ua) || (navigator.platform === "MacIntel" && navigator.maxTouchPoints > 1);
  const isStandalone = window.navigator.standalone === true || window.matchMedia?.("(display-mode: standalone)")?.matches;
  return isIOS && (isStandalone || /Safari/.test(ua));
}

async function initFirebaseIfConfigured() {
  const { config, source } = await resolveFirebaseConfig();
  state.firebaseConfig = config;
  state.firebaseSource = source;
  state.syncError = null;
  if (source === "unconfigured") {
    state.authResolved = true;
    render();
    return;
  }

  try {
    const [{ initializeApp }, authMod, fsMod] = await Promise.all([
      import("https://www.gstatic.com/firebasejs/11.1.0/firebase-app.js"),
      import("https://www.gstatic.com/firebasejs/11.1.0/firebase-auth.js"),
      import("https://www.gstatic.com/firebasejs/11.1.0/firebase-firestore.js")
    ]);
    const app = initializeApp(config);
    const auth = authMod.getAuth(app);
    const db = fsMod.getFirestore(app);
    state.fb = { app, auth, db, authMod, fsMod };

    // Handle Google redirect sign-in result (important on iPhone Safari / PWA)
    try {
      await authMod.getRedirectResult(auth);
    } catch (redirectErr) {
      console.warn("Redirect sign-in error:", redirectErr);
      state.syncError = describeFirebaseError(redirectErr, "auth");
    }

    authMod.onAuthStateChanged(auth, async (user) => {
      detachListeners();
      state.user = user || null;
      state.authResolved = true;
      state.syncError = null;
      if (!user) {
        render();
        return;
      }
      await loadUserProfileAndSubscribe(user);
    });
  } catch (err) {
    console.warn("Firebase init error:", err);
    state.syncError = describeFirebaseError(err, "init");
    state.authResolved = true;
    render();
  }
}

function detachListeners() {
  while (state.unsubs.length) {
    const fn = state.unsubs.pop();
    try { fn(); } catch { /* ignore */ }
  }
}

async function loadUserProfileAndSubscribe(user) {
  if (!state.fb) return;
  const { db, fsMod } = state.fb;
  state.syncError = null;

  try {
    const uRef = fsMod.doc(db, "users", user.uid);
    const uSnap = await fsMod.getDoc(uRef);
    const cachedCoupleId = state.profile?.userId === user.uid ? (state.profile?.coupleId || "") : "";
    if (uSnap.exists()) {
      const remoteData = uSnap.data();
      state.profile = { ...remoteData, userId: user.uid, coupleId: remoteData.coupleId || cachedCoupleId || "" };
    } else {
      state.profile = { userId: user.uid, coupleId: cachedCoupleId || "" };
    }
    persistCache();

    const coupleId = (state.profile?.coupleId || "").trim();
    if (!coupleId) {
      render();
      return;
    }

    const onSnapError = (area) => (err) => {
      console.warn(`Firestore listener error (${area}):`, err);
      state.syncError = describeFirebaseError(err, area);
      render();
    };

    const cRef = fsMod.doc(db, "couples", coupleId);
    state.unsubs.push(fsMod.onSnapshot(cRef, (snap) => {
      if (snap.exists()) {
        state.couple = { id: snap.id, ...snap.data() };
        state.syncError = null;
        persistCache();
        render();
      }
    }, onSnapError("couples")));

    const membersQ = fsMod.query(
      fsMod.collection(db, "couples", coupleId, "members"),
      fsMod.where("memberUids", "array-contains", user.uid)
    );
    state.unsubs.push(fsMod.onSnapshot(membersQ, (snap) => {
      state.members = snap.docs.map((d) => {
        const data = d.data();
        return {
          userId: data.userId || d.id,
          displayName: data.displayName || "",
          moodEmoji: data.moodEmoji || "🥰",
          moodLabel: data.moodLabel || "",
          moodNote: data.moodNote || "",
          updatedAtMs: tsToMillis(data.updatedAt) || data.lastActiveAtMillis || 0
        };
      });
      persistCache();
      render();
    }, onSnapError("members")));

    const memQ = fsMod.query(
      fsMod.collection(db, "couples", coupleId, "memories"),
      fsMod.where("memberUids", "array-contains", user.uid)
    );
    state.unsubs.push(fsMod.onSnapshot(memQ, (snap) => {
      const list = snap.docs.map((d) => {
        const data = d.data();
        return {
          id: d.id,
          ...data,
          createdAtMs: tsToMillis(data.createdAt) || data.eventTimestamp || 0,
          updatedAtMs: tsToMillis(data.updatedAt) || tsToMillis(data.createdAt) || 0
        };
      });
      const newestServer = Math.max(0, ...list.map((m) => Math.max(m.updatedAtMs || 0, m.createdAtMs || 0)));
      const diff = newestServer - Date.now();
      state.serverOffsetMs = diff > 5000 && diff <= 14 * 86400000 ? diff : 0;
      state.memories = list;
      state.treeDraft = null;
      state.syncError = null;
      persistCache();
      render();
    }, onSnapError("memories")));

    const bqQ = fsMod.query(
      fsMod.collection(db, "couples", coupleId, "blindQuestions"),
      fsMod.where("memberUids", "array-contains", user.uid)
    );
    state.unsubs.push(fsMod.onSnapshot(bqQ, (snap) => {
      state.blindQuestions = snap.docs.map((d) => {
        const data = d.data();
        return {
          id: d.id,
          ...data,
          createdAtMs: tsToMillis(data.createdAt),
          updatedAtMs: tsToMillis(data.updatedAt)
        };
      });
      persistCache();
      render();
    }, onSnapError("blindQuestions")));

    const msgQ = fsMod.query(
      fsMod.collection(db, "couples", coupleId, "messages"),
      fsMod.where("memberUids", "array-contains", user.uid)
    );
    state.unsubs.push(fsMod.onSnapshot(msgQ, (snap) => {
      const list = snap.docs.map((d) => {
        const data = d.data();
        return {
          id: d.id,
          ...data,
          createdAtMs: tsToMillis(data.createdAt) || tsToMillis(data.updatedAt) || Date.now()
        };
      });
      list.sort((a, b) => (a.createdAtMs || 0) - (b.createdAtMs || 0));
      state.messages = list.slice(-200);
      persistCache();
      render();
      if (state.tab === "chat") scrollChatToBottom();
    }, onSnapError("messages")));
  } catch (err) {
    console.warn("Firestore subscribe error:", err);
    state.syncError = describeFirebaseError(err, "profile");
    showToast(state.syncError.message);
    render();
  }
}

async function retrySync() {
  if (!state.fb) {
    await initFirebaseIfConfigured();
    return;
  }
  if (!state.user) {
    await signInWithGoogle();
    return;
  }
  detachListeners();
  await loadUserProfileAndSubscribe(state.user);
}

async function saveManualCoupleId(rawId) {
  const cleanId = (rawId || "").trim().slice(0, 128);
  if (cleanId.length < 4) {
    showToast(t(state.lang, "diagLinkInvalid"));
    return;
  }
  if (!state.fb || !state.user) {
    state.profile = { ...(state.profile || {}), coupleId: cleanId };
    persistCache();
    showToast(t(state.lang, "diagBannerNeedLoginTitle"));
    render();
    return;
  }
  try {
    const { db, fsMod } = state.fb;
    const uid = state.user.uid;
    const uRef = fsMod.doc(db, "users", uid);
    const uSnap = await fsMod.getDoc(uRef);
    if (uSnap.exists()) {
      await fsMod.updateDoc(uRef, {
        coupleId: cleanId,
        updatedAt: fsMod.serverTimestamp()
      });
    } else {
      const code = `AMOR-${uid.slice(0, 6).toUpperCase()}`;
      await fsMod.setDoc(uRef, {
        userId: uid,
        myLoveId: code,
        coupleId: cleanId,
        createdAt: fsMod.serverTimestamp(),
        updatedAt: fsMod.serverTimestamp()
      });
    }
    state.profile = { ...(state.profile || {}), userId: uid, coupleId: cleanId };
    persistCache();
    showToast(t(state.lang, "diagLinkSaved"));
    detachListeners();
    await loadUserProfileAndSubscribe(state.user);
  } catch (err) {
    console.warn("Save coupleId failed:", err);
    state.syncError = describeFirebaseError(err, "couple_link");
    showToast(state.syncError.message);
    render();
  }
}

async function signInWithGoogle() {
  if (!state.fb) {
    showToast(t(state.lang, "toastErrInvalidCfg"));
    return;
  }
  const provider = new state.fb.authMod.GoogleAuthProvider();
  provider.setCustomParameters({ prompt: "select_account" });

  // iPhone Safari standalone / Home Screen handles redirect more reliably than popup
  if (isIosStandaloneOrSafari() && (window.navigator.standalone === true || window.matchMedia?.("(display-mode: standalone)")?.matches)) {
    try {
      await state.fb.authMod.signInWithRedirect(state.fb.auth, provider);
    } catch (err) {
      state.syncError = describeFirebaseError(err, "auth");
      showToast(state.syncError.message);
      render();
    }
    return;
  }

  try {
    await state.fb.authMod.signInWithPopup(state.fb.auth, provider);
  } catch (err) {
    if (err?.code === "auth/popup-blocked" || err?.code === "auth/operation-not-supported-in-this-environment") {
      try {
        await state.fb.authMod.signInWithRedirect(state.fb.auth, provider);
        return;
      } catch (rErr) {
        state.syncError = describeFirebaseError(rErr, "auth");
      }
    } else {
      state.syncError = describeFirebaseError(err, "auth");
    }
    console.warn("Google Sign-In failed:", err);
    showToast(state.syncError.message);
    render();
  }
}

async function signOutGoogle() {
  if (!state.fb) return;
  try {
    detachListeners();
    await state.fb.authMod.signOut(state.fb.auth);
    state.user = null;
    state.syncError = null;
    render();
  } catch (err) {
    console.warn(err);
  }
}

async function sendChatMessage(rawText, stickerEmoji = null) {
  const cleanText = (rawText || "").trim().slice(0, 4000);
  if (!cleanText && !stickerEmoji) return false;
  const uid = myUid();
  const senderName = (state.user?.displayName || state.profile?.boyfriendName || t(state.lang, "weeklyMine")).slice(0, 60);
  const coupleId = state.profile?.coupleId || "preview";
  const msgId = makeLocalId("msg");
  const now = Date.now();
  const msgType = stickerEmoji && !cleanText ? "sticker" : "text";
  const finalText = cleanText || stickerEmoji;

  const localMsg = {
    id: msgId,
    coupleId,
    senderUid: uid,
    senderName,
    memberUids: memberUids(),
    messageText: finalText,
    stickerEmoji: stickerEmoji || null,
    msgType,
    heartReaction: false,
    reactionEmoji: null,
    createdAtMs: now
  };
  state.messages = [...state.messages, localMsg].slice(-200);
  persistCache();
  render();
  scrollChatToBottom();

  if (isCloudReady()) {
    try {
      const { db, fsMod } = state.fb;
      const payload = {
        coupleId,
        senderUid: uid,
        senderName,
        memberUids: memberUids(),
        messageText: finalText,
        msgType,
        heartReaction: false,
        createdAt: fsMod.serverTimestamp(),
        updatedAt: fsMod.serverTimestamp()
      };
      if (stickerEmoji) payload.stickerEmoji = String(stickerEmoji).slice(0, 32);
      await fsMod.setDoc(fsMod.doc(db, "couples", coupleId, "messages", msgId), payload);
    } catch (err) {
      console.warn("Send chat failed:", err);
      state.syncError = describeFirebaseError(err, "messages_write");
      showToast(state.syncError.message);
      render();
      return false;
    }
  }
  showToast(t(state.lang, "chatSentToast"));
  return true;
}

async function toggleChatHeart(msg) {
  const nextHeart = !msg.heartReaction;
  const nextEmoji = nextHeart ? "❤️" : null;
  msg.heartReaction = nextHeart;
  msg.reactionEmoji = nextEmoji;
  persistCache();
  render();

  if (isCloudReady() && !String(msg.id).startsWith("chat_demo_")) {
    try {
      const { db, fsMod } = state.fb;
      await fsMod.updateDoc(fsMod.doc(db, "couples", state.profile.coupleId, "messages", msg.id), {
        heartReaction: nextHeart,
        reactionEmoji: nextEmoji,
        updatedAt: fsMod.serverTimestamp()
      });
    } catch (err) {
      console.warn("React chat failed:", err);
      state.syncError = describeFirebaseError(err, "messages_react");
      showToast(state.syncError.message);
      render();
    }
  }
}

function scrollChatToBottom() {
  requestAnimationFrame(() => {
    const box = document.getElementById("chat-messages-box");
    if (box) box.scrollTop = box.scrollHeight;
  });
}

// ---------------------------------------------------------------------------
// Actions (Firestore synced when signed in + instant local cache update)
// ---------------------------------------------------------------------------
async function setQuickMood(mood) {
  const label = t(state.lang, `mood_${mood.id}`).slice(0, 40);
  const uid = myUid();
  const displayName = (state.user?.displayName || state.profile?.boyfriendName || t(state.lang, "weeklyMine")).slice(0, 60);
  const now = Date.now();

  const existingIdx = state.members.findIndex((m) => m.userId === uid);
  const updated = { userId: uid, displayName, moodEmoji: mood.emoji, moodLabel: label, updatedAtMs: now };
  if (existingIdx >= 0) state.members[existingIdx] = { ...state.members[existingIdx], ...updated };
  else state.members.unshift(updated);
  persistCache();
  render();

  if (isCloudReady()) {
    try {
      const { db, fsMod } = state.fb;
      const coupleId = state.profile.coupleId;
      const ref = fsMod.doc(db, "couples", coupleId, "members", uid);
      const snap = await fsMod.getDoc(ref);
      if (snap.exists()) {
        await fsMod.updateDoc(ref, {
          memberUids: memberUids(),
          displayName,
          moodEmoji: mood.emoji,
          moodLabel: label,
          lastActiveAtMillis: now,
          updatedAt: fsMod.serverTimestamp()
        });
      } else {
        await fsMod.setDoc(ref, {
          userId: uid,
          memberUids: memberUids(),
          displayName,
          moodEmoji: mood.emoji,
          moodLabel: label,
          locationShared: false,
          lastActiveAtMillis: now,
          createdAt: fsMod.serverTimestamp(),
          updatedAt: fsMod.serverTimestamp()
        });
      }
    } catch (err) {
      console.warn(err);
      showToast(t(state.lang, "toastErrGeneric"));
      return;
    }
  }
  showToast(t(state.lang, "toastMoodSaved"));
}

async function publishThinkingStatus(message, emoji = "💭", hours = 4) {
  const cleanMsg = (message || "").trim().slice(0, 160);
  if (!cleanMsg) {
    showToast(t(state.lang, "toastErrNeedText"));
    return;
  }
  const uid = myUid();
  const safeUid = uid.replace(/[^a-zA-Z0-9_-]/g, "_").slice(0, 80) || "user";
  const docId = `thinking_${safeUid}`;
  const now = Date.now();
  const expiresAt = now + Math.max(1, Math.min(12, hours)) * 3600000;

  upsertLocalMemory({
    id: docId,
    coupleId: state.profile?.coupleId || "preview",
    authorUid: uid,
    memoryType: "tastes",
    category: THINKING_CATEGORY,
    title: cleanMsg,
    body: cleanMsg,
    emoji,
    eventTimestamp: expiresAt,
    createdAtMs: now,
    updatedAtMs: now
  });
  persistCache();
  render();

  if (isCloudReady()) {
    try {
      const { db, fsMod } = state.fb;
      const coupleId = state.profile.coupleId;
      const ref = fsMod.doc(db, "couples", coupleId, "memories", docId);
      const snap = await fsMod.getDoc(ref);
      if (snap.exists()) {
        await fsMod.updateDoc(ref, {
          title: cleanMsg,
          body: cleanMsg,
          category: THINKING_CATEGORY,
          emoji,
          eventTimestamp: expiresAt,
          updatedAt: fsMod.serverTimestamp()
        });
      } else {
        await fsMod.setDoc(ref, {
          coupleId,
          authorUid: uid,
          memberUids: memberUids(),
          memoryType: "tastes",
          title: cleanMsg,
          body: cleanMsg,
          category: THINKING_CATEGORY,
          emoji,
          eventTimestamp: expiresAt,
          createdAt: fsMod.serverTimestamp(),
          updatedAt: fsMod.serverTimestamp()
        });
      }
    } catch (err) {
      console.warn(err);
      showToast(t(state.lang, "toastErrGeneric"));
      return;
    }
  }
  showToast(t(state.lang, "toastThinkingSaved"));
}

async function clearMyThinkingStatus() {
  const uid = myUid();
  const safeUid = uid.replace(/[^a-zA-Z0-9_-]/g, "_").slice(0, 80) || "user";
  const docId = `thinking_${safeUid}`;
  state.memories = state.memories.filter((m) => m.id !== docId);
  persistCache();
  render();
  if (isCloudReady()) {
    try {
      const { db, fsMod } = state.fb;
      await fsMod.deleteDoc(fsMod.doc(db, "couples", state.profile.coupleId, "memories", docId));
    } catch {
      // ignore if absent
    }
  }
}

async function saveTreeConfig(cfg) {
  const now = Date.now();
  const encoded = encodeTreeConfig({ ...cfg, updatedAtMillis: now });
  const uid = myUid();
  upsertLocalMemory({
    id: TREE_DOC_ID,
    coupleId: state.profile?.coupleId || "preview",
    authorUid: uid,
    memoryType: "tastes",
    category: TREE_CATEGORY,
    title: "Árbol de Navidad",
    body: encoded,
    emoji: "🎄",
    eventTimestamp: now,
    createdAtMs: now,
    updatedAtMs: now
  });
  state.treeDraft = { ...cfg, updatedAtMillis: now };
  persistCache();
  render();

  if (isCloudReady()) {
    try {
      const { db, fsMod } = state.fb;
      const coupleId = state.profile.coupleId;
      const ref = fsMod.doc(db, "couples", coupleId, "memories", TREE_DOC_ID);
      const snap = await fsMod.getDoc(ref);
      if (snap.exists()) {
        await fsMod.updateDoc(ref, {
          title: "Árbol de Navidad",
          body: encoded,
          category: TREE_CATEGORY,
          emoji: "🎄",
          eventTimestamp: now,
          updatedAt: fsMod.serverTimestamp()
        });
      } else {
        await fsMod.setDoc(ref, {
          coupleId,
          authorUid: uid,
          memberUids: memberUids(),
          memoryType: "tastes",
          title: "Árbol de Navidad",
          body: encoded,
          category: TREE_CATEGORY,
          emoji: "🎄",
          eventTimestamp: now,
          createdAt: fsMod.serverTimestamp(),
          updatedAt: fsMod.serverTimestamp()
        });
      }
    } catch (err) {
      console.warn(err);
      showToast(t(state.lang, "toastErrGeneric"));
      return;
    }
  }
  showToast(t(state.lang, "toastTreeSaved"));
}

async function sendGift({ hint, letter, wrap, ribbon }) {
  const cleanHint = (hint || "").trim().slice(0, 160);
  const cleanLetter = (letter || "").trim().slice(0, 4000);
  if (!cleanLetter) {
    showToast(t(state.lang, "toastErrNeedText"));
    return false;
  }
  const id = makeLocalId("xmas");
  const now = Date.now();
  const unlockAt = dec25UnlockMillis(now);
  const category = packGiftCategory(wrap, ribbon);
  const finalTitle = cleanHint || t(state.lang, "giftsTitle");

  upsertLocalMemory({
    id,
    coupleId: state.profile?.coupleId || "preview",
    authorUid: myUid(),
    memoryType: "capsule",
    category,
    title: finalTitle,
    body: cleanLetter,
    emoji: "🎁",
    eventTimestamp: unlockAt,
    openedAtMillis: null,
    openedByUid: null,
    createdAtMs: now,
    updatedAtMs: now
  });
  persistCache();

  if (isCloudReady()) {
    try {
      const { db, fsMod } = state.fb;
      const coupleId = state.profile.coupleId;
      await fsMod.setDoc(fsMod.doc(db, "couples", coupleId, "memories", id), {
        coupleId,
        authorUid: myUid(),
        memberUids: memberUids(),
        memoryType: "capsule",
        title: finalTitle,
        body: cleanLetter,
        category,
        emoji: "🎁",
        eventTimestamp: unlockAt,
        createdAt: fsMod.serverTimestamp(),
        updatedAt: fsMod.serverTimestamp()
      });
    } catch (err) {
      console.warn(err);
      showToast(t(state.lang, "toastErrGeneric"));
      return false;
    }
  }
  showToast(t(state.lang, "toastGiftSent"));
  return true;
}

async function markMemoryOpened(memoryId) {
  const now = Date.now();
  const target = state.memories.find((m) => m.id === memoryId);
  if (!target || target.openedAtMillis) return;
  target.openedAtMillis = now;
  target.openedByUid = myUid();
  target.updatedAtMs = now;
  persistCache();

  if (isCloudReady()) {
    try {
      const { db, fsMod } = state.fb;
      await fsMod.updateDoc(fsMod.doc(db, "couples", state.profile.coupleId, "memories", memoryId), {
        openedByUid: myUid(),
        openedAtMillis: now,
        updatedAt: fsMod.serverTimestamp()
      });
    } catch (err) {
      console.warn(err);
    }
  }
}

async function saveCapsule({ title, body, unlockAtMs }) {
  const cleanTitle = (title || "").trim().slice(0, 160);
  const cleanBody = (body || "").trim().slice(0, 4000);
  if (!cleanTitle || !cleanBody || !unlockAtMs) {
    showToast(t(state.lang, "toastErrNeedText"));
    return false;
  }
  const id = makeLocalId("cap");
  const now = Date.now();
  const authorName = (state.user?.displayName || t(state.lang, "weeklyMine")).slice(0, 40);
  const category = `${TIMELOCK_PREFIX}${authorName}`.slice(0, 60);

  upsertLocalMemory({
    id,
    coupleId: state.profile?.coupleId || "preview",
    authorUid: myUid(),
    memoryType: "capsule",
    category,
    title: cleanTitle,
    body: cleanBody,
    emoji: "💌",
    eventTimestamp: unlockAtMs,
    openedAtMillis: null,
    openedByUid: null,
    createdAtMs: now,
    updatedAtMs: now
  });
  persistCache();

  if (isCloudReady()) {
    try {
      const { db, fsMod } = state.fb;
      const coupleId = state.profile.coupleId;
      await fsMod.setDoc(fsMod.doc(db, "couples", coupleId, "memories", id), {
        coupleId,
        authorUid: myUid(),
        memberUids: memberUids(),
        memoryType: "capsule",
        title: cleanTitle,
        body: cleanBody,
        category,
        emoji: "💌",
        eventTimestamp: unlockAtMs,
        createdAt: fsMod.serverTimestamp(),
        updatedAt: fsMod.serverTimestamp()
      });
    } catch (err) {
      console.warn(err);
      showToast(t(state.lang, "toastErrGeneric"));
      return false;
    }
  }
  showToast(t(state.lang, "toastCapsuleSaved"));
  return true;
}

async function submitDecAnswer(questionId, answerText) {
  const clean = (answerText || "").trim().slice(0, 1000);
  if (!clean) {
    showToast(t(state.lang, "toastErrNeedText"));
    return;
  }
  const dayKey = currentDayKey();
  const uid = myUid();
  const docId = `${dayKey}_${questionId}_${uid}`;
  const authorName = (state.user?.displayName || t(state.lang, "weeklyMine")).slice(0, 60);
  const questionText = tDecQuestion(state.lang, questionId).slice(0, 300);
  const now = Date.now();

  const existingIdx = state.blindQuestions.findIndex((b) => b.id === docId || (b.questionId === questionId && b.authorUid === uid && b.dayKey === dayKey));
  const entry = {
    id: docId,
    coupleId: state.profile?.coupleId || "preview",
    authorUid: uid,
    authorName,
    dayKey,
    questionId,
    questionText,
    answerText: clean,
    createdAtMs: now,
    updatedAtMs: now
  };
  if (existingIdx >= 0) state.blindQuestions[existingIdx] = entry;
  else state.blindQuestions.push(entry);
  persistCache();
  render();

  if (isCloudReady()) {
    try {
      const { db, fsMod } = state.fb;
      const coupleId = state.profile.coupleId;
      const ref = fsMod.doc(db, "couples", coupleId, "blindQuestions", docId);
      const snap = await fsMod.getDoc(ref);
      if (snap.exists()) {
        await fsMod.updateDoc(ref, {
          answerText: clean,
          authorName,
          updatedAt: fsMod.serverTimestamp()
        });
      } else {
        await fsMod.setDoc(ref, {
          coupleId,
          authorUid: uid,
          authorName,
          memberUids: memberUids(),
          dayKey,
          questionId,
          questionText,
          answerText: clean,
          createdAt: fsMod.serverTimestamp(),
          updatedAt: fsMod.serverTimestamp()
        });
      }
    } catch (err) {
      console.warn(err);
      showToast(t(state.lang, "toastErrGeneric"));
      return;
    }
  }
  showToast(t(state.lang, "toastAnswerSaved"));
}

function upsertLocalMemory(item) {
  const idx = state.memories.findIndex((m) => m.id === item.id);
  if (idx >= 0) state.memories[idx] = { ...state.memories[idx], ...item };
  else state.memories.unshift(item);
}

// ---------------------------------------------------------------------------
// SVG Christmas Tree Builder (Lights, Ornaments, Topper, Glow)
// ---------------------------------------------------------------------------
function buildChristmasTreeSvg(cfg) {
  const lightPalette = LIGHT_STYLES[cfg.lightsStyle] || LIGHT_STYLES.warm_gold;
  const ornPalette = ORNAMENT_STYLES[cfg.ornamentStyle] || ORNAMENT_STYLES.classic_red;
  const starColor = STAR_STYLES[cfg.starStyle] || STAR_STYLES.gold_star;

  const defs = svgEl("defs", {}, [
    svgEl("linearGradient", { id: "treeGrad1", x1: "0%", y1: "0%", x2: "0%", y2: "100%" }, [
      svgEl("stop", { offset: "0%", "stop-color": "#2f9e6f" }),
      svgEl("stop", { offset: "100%", "stop-color": "#14573e" })
    ]),
    svgEl("linearGradient", { id: "treeGrad2", x1: "0%", y1: "0%", x2: "0%", y2: "100%" }, [
      svgEl("stop", { offset: "0%", "stop-color": "#25865d" }),
      svgEl("stop", { offset: "100%", "stop-color": "#0e402f" })
    ]),
    svgEl("radialGradient", { id: "topGlow", cx: "50%", cy: "50%", r: "50%" }, [
      svgEl("stop", { offset: "0%", "stop-color": starColor, "stop-opacity": "0.65" }),
      svgEl("stop", { offset: "100%", "stop-color": starColor, "stop-opacity": "0" })
    ])
  ]);

  // Decorative background stars & moon
  const bgStars = [
    [40, 46, 2], [278, 52, 2.2], [72, 92, 1.5], [250, 108, 1.8], [34, 152, 1.4], [286, 178, 1.7]
  ].map(([cx, cy, r]) => svgEl("circle", { cx, cy, r, fill: "#FFF3C4", opacity: "0.75" }));

  // Snow mound base & trunk
  const snowBase = svgEl("ellipse", { cx: 160, cy: 336, rx: 122, ry: 22, fill: "#dce9f8", opacity: "0.24" });
  const trunk = svgEl("rect", { x: 142, y: 294, width: 36, height: 42, rx: 6, fill: "#6f4428" });

  // Tree tiers
  const tier3 = svgEl("path", { d: "M160 156 L264 300 Q160 318 56 300 Z", fill: "url(#treeGrad2)" });
  const tier2 = svgEl("path", { d: "M160 104 L236 226 Q160 242 84 226 Z", fill: "url(#treeGrad1)" });
  const tier1 = svgEl("path", { d: "M160 54 L208 150 Q160 162 112 150 Z", fill: "url(#treeGrad1)" });

  // Soft garlands
  const garlands = [
    svgEl("path", { d: "M124 134 Q160 150 196 134", fill: "none", stroke: "#FFE6A7", "stroke-width": "2.4", "stroke-opacity": "0.65", "stroke-linecap": "round" }),
    svgEl("path", { d: "M102 204 Q160 228 218 204", fill: "none", stroke: "#FFE6A7", "stroke-width": "2.8", "stroke-opacity": "0.65", "stroke-linecap": "round" }),
    svgEl("path", { d: "M76 274 Q160 302 244 274", fill: "none", stroke: "#FFE6A7", "stroke-width": "3", "stroke-opacity": "0.6", "stroke-linecap": "round" })
  ];

  // Twinkling lights
  const lightCoords = [
    [142, 114], [174, 122], [128, 138], [160, 142], [192, 136],
    [122, 184], [150, 194], [182, 186], [206, 200], [104, 210],
    [138, 222], [178, 220], [216, 214], [96, 256], [134, 266],
    [172, 260], [212, 256], [234, 276], [80, 282], [120, 288],
    [162, 290], [204, 286], [240, 290]
  ];
  const lights = lightCoords.map(([cx, cy], idx) =>
    svgEl("circle", {
      cx, cy, r: 4.3,
      fill: lightPalette[idx % lightPalette.length],
      class: `light-bulb delay-${idx % 4}`
    })
  );

  // Ornaments
  const ornCoords = [
    [156, 98], [138, 158], [184, 162], [122, 224], [162, 232],
    [198, 226], [108, 278], [146, 278], [188, 276], [224, 280]
  ];
  const ornaments = ornCoords.map(([cx, cy], idx) => {
    const color = idx % 2 === 0 ? ornPalette.primary : ornPalette.secondary;
    if (cfg.ornamentStyle === "rose_heart") {
      return svgEl("text", { x: cx, y: cy + 5, "text-anchor": "middle", "font-size": "14", fill: color }, [document.createTextNode("♥")]);
    }
    if (cfg.ornamentStyle === "golden_star") {
      return svgEl("text", { x: cx, y: cy + 5, "text-anchor": "middle", "font-size": "14", fill: color }, [document.createTextNode("★")]);
    }
    return svgEl("g", {}, [
      svgEl("circle", { cx, cy, r: 6.8, fill: color, stroke: "#FFFFFF", "stroke-opacity": "0.35", "stroke-width": "1" }),
      svgEl("circle", { cx: cx - 2, cy: cy - 2, r: 1.9, fill: "#FFFFFF", opacity: "0.7" })
    ]);
  });

  // Topper
  const topGlow = svgEl("circle", { cx: 160, cy: 42, r: 34, fill: "url(#topGlow)" });
  let topperShape;
  if (cfg.starStyle === "heart_top") {
    topperShape = svgEl("path", {
      d: "M160 56 C160 56 140 44 140 31 C140 23 147 18 154 22 C157 24 159 26 160 28 C161 26 163 24 166 22 C173 18 180 23 180 31 C180 44 160 56 160 56 Z",
      fill: starColor,
      class: "tree-topper"
    });
  } else if (cfg.starStyle === "moon") {
    topperShape = svgEl("path", {
      d: "M168 22 A18 18 0 1 0 168 58 A14 14 0 1 1 168 22 Z",
      fill: starColor,
      class: "tree-topper"
    });
  } else if (cfg.starStyle === "ice_diamond") {
    topperShape = svgEl("polygon", {
      points: "160,18 176,40 160,62 144,40",
      fill: starColor,
      stroke: "#FFFFFF",
      "stroke-width": "1.2",
      class: "tree-topper"
    });
  } else {
    topperShape = svgEl("polygon", {
      points: "160,16 166,31 182,32 169,42 173,58 160,49 147,58 151,42 138,32 154,31",
      fill: starColor,
      class: "tree-topper"
    });
  }

  return svgEl("svg", { viewBox: "0 0 320 365", role: "img", "aria-label": t(state.lang, "treeTitle") }, [
    defs, ...bgStars, snowBase, trunk, tier3, tier2, tier1, ...garlands, ...lights, ...ornaments, topGlow, topperShape
  ]);
}

function buildMiniGiftVisual(wrapKey, ribbonKey) {
  const wrap = WRAP_COLORS[wrapKey] || WRAP_COLORS.crimson;
  const ribbon = RIBBON_COLORS[ribbonKey] || RIBBON_COLORS.gold;
  return el("div", { class: "gift-mini-box", style: { background: `linear-gradient(135deg, ${wrap.box}, ${wrap.shade})` } }, [
    el("div", { class: "gift-mini-lid", style: { background: wrap.box } }),
    el("div", { class: "gift-mini-ribbon-v", style: { background: ribbon } }),
    el("div", { class: "gift-mini-ribbon-h", style: { background: ribbon } })
  ]);
}

// ---------------------------------------------------------------------------
// Navigation & Chrome Rendering
// ---------------------------------------------------------------------------
function visibleNavItems() {
  const items = [{ id: "home", icon: "🏠", label: t(state.lang, "navHome") }];
  if (shouldShowTreeInNav(state.prefs.treeTabVisibility, effectiveNow())) {
    items.push({ id: "tree", icon: "🎄", label: t(state.lang, "navTree") });
  }
  items.push({ id: "moments", icon: "💌", label: t(state.lang, "navMoments"), short: t(state.lang, "navMomentsShort") });
  items.push({ id: "chat", icon: "💬", label: t(state.lang, "navChat") });
  items.push({ id: "settings", icon: "⚙️", label: t(state.lang, "navSettings") });
  return items;
}

function setTab(tabId) {
  state.tab = tabId;
  render();
  if (tabId === "chat") scrollChatToBottom();
  else window.scrollTo({ top: 0, behavior: "smooth" });
}

function statusBadgeInfo() {
  const phase = getSyncPhase();
  if (phase === "synced") return { cls: "synced", text: t(state.lang, "statusSynced") };
  if (phase === "offline") return { cls: "offline", text: t(state.lang, "statusOffline") };
  if (phase === "no_config") return { cls: "warn", text: t(state.lang, "statusNoConfig") };
  if (phase === "need_login") return { cls: "warn", text: t(state.lang, "statusNeedLogin") };
  if (phase === "no_couple") return { cls: "warn", text: t(state.lang, "statusNoCouple") };
  if (phase === "error") return { cls: "error", text: t(state.lang, "statusSyncError") };
  return { cls: "warn", text: t(state.lang, "statusPreview") };
}

function renderSyncBanner() {
  const root = document.getElementById("sync-banner-root");
  if (!root) return;
  const phase = getSyncPhase();
  if (phase === "synced" || state.tab === "settings") {
    root.replaceChildren();
    return;
  }

  let title = "";
  let body = "";
  let isError = false;
  let actionBtn = null;

  if (phase === "offline") {
    title = t(state.lang, "statusOffline");
    body = t(state.lang, "chatOfflineNotice");
  } else if (phase === "no_config") {
    title = t(state.lang, "diagBannerNoConfigTitle");
    body = t(state.lang, "diagBannerNoConfigBody");
    actionBtn = el("button", { type: "button", class: "btn btn-gold btn-sm", text: t(state.lang, "chatGoSettings"), onclick: () => setTab("settings") });
  } else if (phase === "need_login") {
    title = t(state.lang, "diagBannerNeedLoginTitle");
    body = t(state.lang, "diagBannerNeedLoginBody");
    actionBtn = el("button", { type: "button", class: "btn btn-gold btn-sm", text: t(state.lang, "settingsSignInGoogle"), onclick: signInWithGoogle });
  } else if (phase === "no_couple") {
    title = t(state.lang, "diagBannerNoCoupleTitle");
    body = t(state.lang, "diagBannerNoCoupleBody");
    actionBtn = el("button", { type: "button", class: "btn btn-gold btn-sm", text: t(state.lang, "chatGoSettings"), onclick: () => setTab("settings") });
  } else if (phase === "error") {
    isError = true;
    title = t(state.lang, "diagBannerErrorTitle");
    body = `${state.syncError?.code ? `[${state.syncError.code}] ` : ""}${state.syncError?.message || t(state.lang, "toastErrGeneric")}`;
    actionBtn = el("button", { type: "button", class: "btn btn-ghost btn-sm", text: t(state.lang, "diagRetryBtn"), onclick: retrySync });
  }

  root.replaceChildren(
    el("div", { class: `diag-banner ${isError ? "is-error" : ""}` }, [
      el("div", { class: "diag-banner-text" }, [
        el("div", { class: "diag-banner-title", text: title }),
        el("div", { class: "diag-banner-body", text: body })
      ]),
      actionBtn
    ])
  );
}

function renderSidebar() {
  const sb = document.getElementById("sidebar");
  const navItems = visibleNavItems();
  const badge = statusBadgeInfo();
  sb.replaceChildren(
    el("div", { class: "brand" }, [
      el("img", { src: "./icons/icon-192.png", alt: t(state.lang, "appName"), class: "brand-logo" }),
      el("div", { class: "brand-text" }, [
        el("h1", { text: t(state.lang, "appName") }),
        el("span", { text: t(state.lang, "edition") })
      ])
    ]),
    el("nav", { class: "nav-list" }, navItems.map((it) =>
      el("button", {
        type: "button",
        class: `nav-btn ${state.tab === it.id ? "active" : ""}`,
        onclick: () => setTab(it.id)
      }, [
        el("span", { class: "nav-icon", text: it.icon }),
        el("span", { text: it.label })
      ])
    )),
    el("div", { class: "sidebar-footer" }, [
      el("div", { class: `pill ${badge.cls}` }, [
        el("span", { class: "pill-dot" }),
        el("span", { text: badge.text })
      ]),
      el("span", { text: "com.example.amordiario · v8.0" })
    ])
  );
}

function renderTopbar() {
  const tb = document.getElementById("topbar");
  const badge = statusBadgeInfo();
  const activeNav = visibleNavItems().find((i) => i.id === state.tab);
  const titleText = activeNav ? activeNav.label : t(state.lang, "appName");

  tb.replaceChildren(
    el("div", { class: "topbar-left" }, [
      el("img", { src: "./icons/icon-192.png", alt: t(state.lang, "appName"), class: "topbar-logo" }),
      el("div", { class: "topbar-title-wrap" }, [
        el("h2", { class: "topbar-title", text: titleText }),
        el("div", { class: "topbar-sub", text: `${t(state.lang, "appName")} · ${t(state.lang, "edition")}` })
      ])
    ]),
    el("div", { class: "status-pills" }, [
      el("div", { class: `pill ${badge.cls}` }, [
        el("span", { class: "pill-dot" }),
        el("span", { text: badge.text })
      ])
    ])
  );
}

function renderBottomNav() {
  const bn = document.getElementById("bottom-nav");
  bn.replaceChildren(...visibleNavItems().map((it) =>
    el("button", {
      type: "button",
      class: `bnav-btn ${state.tab === it.id ? "active" : ""}`,
      onclick: () => setTab(it.id)
    }, [
      el("span", { class: "nav-icon", text: it.icon }),
      el("span", { class: "label", text: it.short || it.label })
    ])
  ));
}

// ---------------------------------------------------------------------------
// View 1: Home (Inicio)
// ---------------------------------------------------------------------------
function renderHomeView() {
  const stats = computeStats();
  const hr = new Date().getHours();
  const greetKey = hr < 12 ? "greetingMorning" : hr < 19 ? "greetingAfternoon" : "greetingEvening";
  const myName = state.user?.displayName?.split(" ")[0] || state.profile?.boyfriendName || "";
  const greetText = myName ? `${t(state.lang, greetKey)}, ${myName}` : t(state.lang, greetKey);

  const myMember = getMyMember();
  const partnerMember = getPartnerMember();
  const partnerThinking = getActiveThinking(true);
  const myThinking = state.memories.find((m) => m.id === `thinking_${myUid().replace(/[^a-zA-Z0-9_-]/g, "_").slice(0, 80) || "user"}` && (m.eventTimestamp || 0) > effectiveNow());

  const thinkingInput = el("input", {
    type: "text",
    class: "input",
    maxlength: 140,
    placeholder: t(state.lang, "thinkingInputPlaceholder")
  });
  let selectedPresetEmoji = "💭";
  let selectedHours = 4;

  const durationChips = [2, 4, 6].map((h) => {
    const chip = el("button", {
      type: "button",
      class: `chip ${selectedHours === h ? "active" : ""}`,
      text: `${h}h`,
      onclick: () => {
        selectedHours = h;
        durationChips.forEach((c, idx) => c.classList.toggle("active", [2, 4, 6][idx] === h));
      }
    });
    return chip;
  });

  const presetChips = THINKING_PRESETS.map((p) =>
    el("button", {
      type: "button",
      class: "chip",
      text: `${p.emoji} ${t(state.lang, `thinkingPreset_${p.key}`)}`,
      onclick: () => {
        thinkingInput.value = t(state.lang, `thinkingPreset_${p.key}`);
        selectedPresetEmoji = p.emoji;
      }
    })
  );

  const { current: currentGifts } = getGiftsSplit();
  const dec25Cd = computeCountdown(dec25UnlockMillis(effectiveNow()), effectiveNow());

  return el("div", { class: "view-stack" }, [
    // Hero Greeting + Streak
    el("section", { class: "card card-hero" }, [
      el("div", { class: "hero-row" }, [
        el("div", {}, [
          el("div", { class: "hero-eyebrow", text: t(state.lang, "heroEyebrow") }),
          el("h2", { class: "hero-heading", text: greetText }),
          el("p", { class: "hero-sub", text: t(state.lang, "heroSub") })
        ]),
        el("div", { class: "streak-badge" }, [
          el("span", { style: { fontSize: "1.6rem" }, text: "🔥" }),
          el("div", {}, [
            el("div", { class: "streak-num", text: String(stats.streak) }),
            el("div", { class: "streak-label", text: t(state.lang, "streakLabel") })
          ])
        ])
      ])
    ]),

    // Shortcut to Christmas Tree
    el("button", {
      type: "button",
      class: "tree-shortcut",
      onclick: () => setTab("tree")
    }, [
      el("div", { class: "stack-sm", style: { gap: "4px" } }, [
        el("div", { style: { fontWeight: "800", fontSize: "1.02rem" }, text: `🎄 ${t(state.lang, "treeShortcutTitle")}` }),
        el("div", { style: { fontSize: "0.84rem", color: "#d5e4ff" }, text: t(state.lang, "treeShortcutSub") }),
        el("div", { class: "countdown-chip" }, [
          el("span", {
            text: dec25Cd.isUnlocked
              ? `✨ ${t(state.lang, "treeUnlockedBanner")}`
              : `🎁 ${currentGifts.length} · ${dec25Cd.days}d ${dec25Cd.hours}h ${dec25Cd.minutes}m`
          })
        ])
      ]),
      el("span", { style: { fontSize: "1.6rem" }, text: "→" })
    ]),

    // Weekly Scoreboard + Quick Mood Grid
    el("div", { class: "grid-2" }, [
      el("section", { class: "card" }, [
        el("div", { class: "card-header" }, [
          el("div", {}, [
            el("h3", { class: "card-title", text: `🏆 ${t(state.lang, "weeklyTitle")}` }),
            el("p", { class: "card-subtitle", text: t(state.lang, "weeklySub") })
          ]),
          el("strong", { style: { color: "var(--gold)", fontSize: "1.05rem" }, text: `${stats.totalProgress}/${WEEKLY_TARGET}` })
        ]),
        el("div", { class: "progress-track" }, [
          el("div", { class: "progress-fill", style: { width: `${stats.progressPct}%` } })
        ]),
        el("div", { class: "score-split" }, [
          el("span", {}, [t(state.lang, "weeklyMine") + ": ", el("strong", { text: String(stats.myContrib) })]),
          el("span", {}, [t(state.lang, "weeklyPartner") + ": ", el("strong", { text: String(stats.partnerContrib) })]),
          el("span", { style: { color: "var(--gold-soft)", fontWeight: "700" }, text: stats.rawProgress >= WEEKLY_TARGET ? t(state.lang, "weeklyGoalDone") : `${stats.progressPct}%` })
        ])
      ]),

      el("section", { class: "card" }, [
        el("div", { class: "card-header" }, [
          el("div", {}, [
            el("h3", { class: "card-title", text: `💭 ${t(state.lang, "thinkingTitle")}` }),
            el("p", { class: "card-subtitle", text: t(state.lang, "thinkingSub") })
          ])
        ]),
        partnerThinking ? el("div", { class: "thinking-active-box" }, [
          el("div", {}, [
            el("div", { style: { fontWeight: "800", fontSize: "0.94rem" }, text: `${partnerThinking.emoji || "💭"} ${partnerThinking.title}` }),
            el("div", { style: { fontSize: "0.76rem", color: "var(--text-muted)" }, text: `${t(state.lang, "weeklyPartner")} · ${t(state.lang, "thinkingExpiresIn")} ${formatRemainingShort(partnerThinking.eventTimestamp - effectiveNow())}` })
          ])
        ]) : null,
        myThinking ? el("div", { class: "partner-status-row", style: { justifyContent: "space-between" } }, [
          el("div", {}, [
            el("div", { style: { fontWeight: "700", fontSize: "0.88rem" }, text: `${myThinking.emoji || "💭"} ${myThinking.title}` }),
            el("div", { style: { fontSize: "0.74rem", color: "var(--text-muted)" }, text: `${t(state.lang, "weeklyMine")} · ${t(state.lang, "thinkingExpiresIn")} ${formatRemainingShort(myThinking.eventTimestamp - effectiveNow())}` })
          ]),
          el("button", { type: "button", class: "btn btn-ghost", style: { minHeight: "38px", padding: "6px 12px" }, text: t(state.lang, "thinkingClear"), onclick: clearMyThinkingStatus })
        ]) : null,
        el("div", { class: "stack-sm" }, [
          el("div", { class: "chip-row" }, presetChips),
          thinkingInput,
          el("div", { class: "row-gap", style: { justifyContent: "space-between" } }, [
            el("div", { class: "chip-row" }, durationChips),
            el("button", {
              type: "button",
              class: "btn btn-primary",
              text: t(state.lang, "thinkingPublish"),
              onclick: () => publishThinkingStatus(thinkingInput.value, selectedPresetEmoji, selectedHours)
            })
          ])
        ])
      ])
    ]),

    // 6-Mood Quick Picker
    el("section", { class: "card" }, [
      el("div", { class: "card-header" }, [
        el("div", {}, [
          el("h3", { class: "card-title", text: `✨ ${t(state.lang, "moodTitle")}` }),
          el("p", { class: "card-subtitle", text: t(state.lang, "moodSub") })
        ])
      ]),
      el("div", { class: "partner-status-row" }, [
        el("div", { class: "partner-emoji", text: partnerMember?.moodEmoji || "🤍" }),
        el("div", {}, [
          el("div", { style: { fontSize: "0.76rem", color: "var(--text-muted)", fontWeight: "700" }, text: t(state.lang, "partnerMoodLabel") }),
          el("div", { style: { fontWeight: "800", fontSize: "0.96rem" }, text: partnerMember?.moodLabel || t(state.lang, "partnerMoodEmpty") })
        ])
      ]),
      el("div", { class: "mood-grid" }, MOODS.map((m) => {
        const isSelected = myMember?.moodEmoji === m.emoji;
        return el("button", {
          type: "button",
          class: `mood-btn ${isSelected ? "active" : ""}`,
          onclick: () => setQuickMood(m)
        }, [
          el("span", { class: "emoji", text: m.emoji }),
          el("span", { class: "text", text: t(state.lang, `mood_${m.id}`) })
        ]);
      }))
    ])
  ]);
}

function formatRemainingShort(ms) {
  const cd = computeCountdown(Date.now() + Math.max(0, ms), Date.now());
  if (cd.days > 0) return `${cd.days}d ${cd.hours}h`;
  if (cd.hours > 0) return `${cd.hours}h ${cd.minutes}m`;
  return `${Math.max(1, cd.minutes)}m`;
}

// ---------------------------------------------------------------------------
// View 2: Christmas Tree & Gifts
// ---------------------------------------------------------------------------
function renderTreeView() {
  const draft = getTreeDraft();
  const { current, archived } = getGiftsSplit();
  const nowMs = effectiveNow();
  const dec25Cd = computeCountdown(dec25UnlockMillis(nowMs), nowMs);

  const baseInput = el("input", {
    type: "text",
    class: "input",
    maxlength: 60,
    value: draft.baseMessage,
    placeholder: t(state.lang, "treeBasePlaceholder"),
    oninput: (e) => {
      draft.baseMessage = e.target.value;
      const plaque = document.getElementById("tree-plaque-live");
      if (plaque) plaque.textContent = e.target.value.trim() || `${t(state.lang, "appName")} · 🎄`;
    }
  });

  const makeLightSwatches = () => el("div", { class: "swatch-row" }, Object.entries(LIGHT_STYLES).map(([k, colors]) =>
    el("button", {
      type: "button",
      class: `swatch-btn ${draft.lightsStyle === k ? "active" : ""}`,
      onclick: () => { draft.lightsStyle = k; render(); }
    }, [
      el("span", { class: "swatch-dot", style: { background: `linear-gradient(135deg, ${colors[0]}, ${colors[1] || colors[0]})` } }),
      el("span", { text: t(state.lang, `lights_${k}`) })
    ])
  ));

  const makeOrnSwatches = () => el("div", { class: "swatch-row" }, Object.entries(ORNAMENT_STYLES).map(([k, c]) =>
    el("button", {
      type: "button",
      class: `swatch-btn ${draft.ornamentStyle === k ? "active" : ""}`,
      onclick: () => { draft.ornamentStyle = k; render(); }
    }, [
      el("span", { class: "swatch-dot", style: { background: c.primary } }),
      el("span", { text: t(state.lang, `orn_${k}`) })
    ])
  ));

  const makeStarSwatches = () => el("div", { class: "swatch-row" }, Object.entries(STAR_STYLES).map(([k, color]) =>
    el("button", {
      type: "button",
      class: `swatch-btn ${draft.starStyle === k ? "active" : ""}`,
      onclick: () => { draft.starStyle = k; render(); }
    }, [
      el("span", { class: "swatch-dot", style: { background: color } }),
      el("span", { text: t(state.lang, `star_${k}`) })
    ])
  ));

  return el("div", { class: "view-stack" }, [
    // Dec 25 Countdown Hero
    el("section", { class: "card card-hero", style: { textAlign: "center" } }, [
      el("h2", { class: "card-title", style: { justifyContent: "center" }, text: `🎄 ${t(state.lang, "treeTitle")}` }),
      el("p", { class: "card-subtitle", text: dec25Cd.isUnlocked ? t(state.lang, "treeUnlockedBanner") : t(state.lang, "treeCountdownTitle") }),
      dec25Cd.isUnlocked ? null : el("div", { class: "countdown-hero" }, [
        el("div", { class: "countdown-box" }, [el("span", { class: "num", text: String(dec25Cd.days) }), el("span", { class: "unit", text: t(state.lang, "days") })]),
        el("div", { class: "countdown-box" }, [el("span", { class: "num", text: String(dec25Cd.hours).padStart(2, "0") }), el("span", { class: "unit", text: t(state.lang, "hours") })]),
        el("div", { class: "countdown-box" }, [el("span", { class: "num", text: String(dec25Cd.minutes).padStart(2, "0") }), el("span", { class: "unit", text: t(state.lang, "minutes") })])
      ])
    ]),

    // Tree Stage + Customizer
    el("div", { class: "tree-layout" }, [
      el("section", { class: "tree-stage" }, [
        el("div", { class: "tree-svg-wrap" }, [buildChristmasTreeSvg(draft)]),
        el("div", {
          id: "tree-plaque-live",
          class: "tree-plaque",
          text: draft.baseMessage.trim() || `${t(state.lang, "appName")} · 🎄`
        }),
        current.length > 0 ? el("div", { class: "gifts-shelf" }, current.slice(0, 6).map((g) =>
          el("button", {
            type: "button",
            class: "gift-mini",
            title: g.titleHint,
            onclick: () => openGiftModal(g)
          }, [
            buildMiniGiftVisual(g.wrap, g.ribbon),
            el("span", { class: "gift-mini-label", text: g.titleHint })
          ])
        )) : null
      ]),

      el("section", { class: "card stack-md" }, [
        el("div", {}, [
          el("h3", { class: "card-title", text: `✨ ${t(state.lang, "treeCustomizeTitle")}` }),
          el("p", { class: "card-subtitle", text: t(state.lang, "treeSub") })
        ]),
        el("div", { class: "field" }, [el("label", { text: t(state.lang, "treeLights") }), makeLightSwatches()]),
        el("div", { class: "field" }, [el("label", { text: t(state.lang, "treeOrnaments") }), makeOrnSwatches()]),
        el("div", { class: "field" }, [el("label", { text: t(state.lang, "treeTopper") }), makeStarSwatches()]),
        el("div", { class: "field" }, [el("label", { text: t(state.lang, "treeBaseLabel") }), baseInput]),
        el("div", { class: "row-gap" }, [
          el("button", {
            type: "button",
            class: "btn btn-gold",
            style: { flex: "1" },
            text: t(state.lang, "treeSaveBtn"),
            onclick: () => saveTreeConfig(draft)
          }),
          el("button", {
            type: "button",
            class: "btn btn-primary",
            style: { flex: "1" },
            text: `🎁 ${t(state.lang, "sendGiftBtn")}`,
            onclick: () => {
              state.modal = { type: "send_gift" };
              renderModal();
            }
          })
        ])
      ])
    ]),

    // Gifts List & Archive
    el("section", { class: "card stack-md" }, [
      el("div", { class: "card-header", style: { marginBottom: "4px" } }, [
        el("div", {}, [
          el("h3", { class: "card-title", text: `🎁 ${t(state.lang, "giftsTitle")}` }),
          el("p", { class: "card-subtitle", text: t(state.lang, "giftsSub") })
        ]),
        el("button", {
          type: "button",
          class: "btn btn-primary",
          text: `+ ${t(state.lang, "sendGiftBtn")}`,
          onclick: () => {
            state.modal = { type: "send_gift" };
            renderModal();
          }
        })
      ]),

      current.length === 0
        ? el("div", { class: "empty-note", text: t(state.lang, "noGifts") })
        : el("div", { class: "stack-sm" }, current.map((g) => renderGiftCard(g, nowMs))),

      archived.length > 0 ? el("div", {}, [
        el("div", { class: "divider" }),
        el("button", {
          type: "button",
          class: "btn btn-ghost",
          style: { width: "100%", justifyContent: "space-between" },
          onclick: () => { state.archiveExpanded = !state.archiveExpanded; render(); }
        }, [
          el("span", { text: `📦 ${t(state.lang, "giftArchiveToggle")} (${archived.length})` }),
          el("span", { text: state.archiveExpanded ? "▲" : "▼" })
        ]),
        state.archiveExpanded
          ? el("div", { class: "stack-sm", style: { marginTop: "10px" } }, archived.map((g) => renderGiftCard(g, nowMs)))
          : null
      ]) : null
    ])
  ]);
}

function renderGiftCard(gift, nowMs) {
  const unlocked = Boolean(gift.openedAtMillis) || nowMs >= gift.unlockAtMillis;
  const cd = computeCountdown(gift.unlockAtMillis, nowMs);
  const fromMe = gift.authorUid === myUid();
  const metaText = `${t(state.lang, "giftFrom")}: ${fromMe ? t(state.lang, "giftYou") : t(state.lang, "weeklyPartner")}`;

  return el("div", { class: `gift-card ${unlocked ? "unlocked" : ""}` }, [
    el("div", { class: "gift-card-icon" }, [buildMiniGiftVisual(gift.wrap, gift.ribbon)]),
    el("div", { class: "gift-card-info" }, [
      el("div", { class: "gift-card-title", text: gift.titleHint }),
      el("div", { class: "gift-card-meta", text: metaText }),
      el("div", { class: "countdown-chip" }, [
        el("span", {
          text: gift.openedAtMillis
            ? `💌 ${t(state.lang, "giftOpened")}`
            : unlocked
              ? `✨ ${t(state.lang, "giftReady")}`
              : `🔒 ${t(state.lang, "giftLocked")} ${cd.days}d ${cd.hours}h ${cd.minutes}m`
        })
      ])
    ]),
    unlocked ? el("button", {
      type: "button",
      class: gift.openedAtMillis ? "btn btn-ghost" : "btn btn-gold",
      text: gift.openedAtMillis ? t(state.lang, "giftReadAction") : t(state.lang, "giftOpenAction"),
      onclick: () => openGiftModal(gift)
    }) : el("span", { style: { fontSize: "1.3rem", opacity: "0.7" }, text: "🔒" })
  ]);
}

function openGiftModal(gift) {
  state.giftAnimPhase = gift.openedAtMillis ? "revealed" : "idle";
  state.modal = { type: "open_gift", payload: gift };
  renderModal();
}

// ---------------------------------------------------------------------------
// View 3: Questions & Time Capsules (Preguntas y Cápsulas)
// ---------------------------------------------------------------------------
function renderMomentsView() {
  const stats = computeStats();
  const todayQId = getTodayDecQuestionId();
  const activeQId = state.selectedDecQ || todayQId;
  const uid = myUid();
  const dayKey = currentDayKey();

  const myAns = state.blindQuestions.find((a) => a.questionId === activeQId && a.authorUid === uid && a.dayKey === dayKey);
  const partnerAns = state.blindQuestions.find((a) => a.questionId === activeQId && a.authorUid !== uid && a.dayKey === dayKey);

  const answerArea = el("textarea", {
    class: "textarea",
    maxlength: 1000,
    placeholder: t(state.lang, "yourAnswerPlaceholder")
  });
  answerArea.value = myAns?.answerText || "";

  const capsules = getCapsules();
  const nowMs = effectiveNow();

  return el("div", { class: "view-stack" }, [
    // Weekly Recap Grid
    el("section", { class: "card" }, [
      el("h3", { class: "card-title", style: { marginBottom: "12px" }, text: `📊 ${t(state.lang, "recapTitle")}` }),
      el("div", { class: "grid-3" }, [
        el("div", { class: "stat-tile" }, [el("span", { class: "val", text: `${stats.weekDays}/7` }), el("span", { class: "lbl", text: t(state.lang, "recapActiveDays") })]),
        el("div", { class: "stat-tile" }, [el("span", { class: "val", text: String(stats.weekAnswers) }), el("span", { class: "lbl", text: t(state.lang, "recapQuestions") })]),
        el("div", { class: "stat-tile" }, [el("span", { class: "val", text: String(stats.weekMemories) }), el("span", { class: "lbl", text: t(state.lang, "recapMemories") })]),
        el("div", { class: "stat-tile" }, [el("span", { class: "val", text: String(stats.moodsShared) }), el("span", { class: "lbl", text: t(state.lang, "recapMoods") })])
      ])
    ]),

    // 12 Daily December Questions
    el("section", { class: "card stack-md" }, [
      el("div", {}, [
        el("h3", { class: "card-title", text: `🎄 ${t(state.lang, "decQuestionsTitle")}` }),
        el("p", { class: "card-subtitle", text: t(state.lang, "decQuestionsSub") })
      ]),
      el("div", { class: "question-pill-list" }, DEC_QUESTION_IDS.map((qid, i) =>
        el("button", {
          type: "button",
          class: `chip ${activeQId === qid ? "active" : ""}`,
          style: { flexShrink: "0" },
          text: `${qid === todayQId ? "★ " : ""}${i + 1}`,
          onclick: () => { state.selectedDecQ = qid; render(); }
        })
      )),
      el("div", { class: "question-card-featured" }, [
        el("div", { class: "hero-eyebrow", text: `${activeQId.toUpperCase()}${activeQId === todayQId ? " · Hoy" : ""}` }),
        el("div", { class: "question-text", text: tDecQuestion(state.lang, activeQId) }),
        el("div", { class: "field" }, [
          el("label", { text: t(state.lang, "yourAnswerLabel") }),
          answerArea
        ]),
        el("div", { class: "row-gap", style: { marginTop: "10px", justifyContent: "flex-end" } }, [
          el("button", {
            type: "button",
            class: "btn btn-gold",
            text: t(state.lang, "saveAnswerBtn"),
            onclick: () => submitDecAnswer(activeQId, answerArea.value)
          })
        ]),
        el("div", { class: "answer-box" }, [
          el("strong", { text: t(state.lang, "partnerAnswerLabel") }),
          el("div", {
            text: !myAns
              ? `🔒 ${t(state.lang, "partnerAnswerLocked")}`
              : partnerAns
                ? partnerAns.answerText
                : t(state.lang, "partnerAnswerPending")
          })
        ])
      ])
    ]),

    // Time Capsules
    el("section", { class: "card stack-md" }, [
      el("div", { class: "card-header", style: { marginBottom: "0" } }, [
        el("div", {}, [
          el("h3", { class: "card-title", text: `⏳ ${t(state.lang, "capsulesTitle")}` }),
          el("p", { class: "card-subtitle", text: t(state.lang, "capsulesSub") })
        ]),
        el("button", {
          type: "button",
          class: "btn btn-primary",
          text: `+ ${t(state.lang, "newCapsuleBtn")}`,
          onclick: () => {
            state.modal = { type: "new_capsule" };
            renderModal();
          }
        })
      ]),
      capsules.length === 0
        ? el("div", { class: "empty-note", text: t(state.lang, "noCapsules") })
        : el("div", { class: "stack-sm" }, capsules.map((cap) => {
            const unlockAt = cap.eventTimestamp || nowMs;
            const unlocked = Boolean(cap.openedAtMillis) || nowMs >= unlockAt;
            const cd = computeCountdown(unlockAt, nowMs);
            return el("div", { class: `gift-card ${unlocked ? "unlocked" : ""}` }, [
              el("div", { class: "partner-emoji", text: unlocked ? "💌" : "⏳" }),
              el("div", { class: "gift-card-info" }, [
                el("div", { class: "gift-card-title", text: cap.title }),
                el("div", { class: "gift-card-meta", text: formatDateTime(unlockAt, state.lang) }),
                el("div", { class: "countdown-chip" }, [
                  el("span", {
                    text: unlocked
                      ? `✨ ${t(state.lang, "giftReady")}`
                      : `🔒 ${t(state.lang, "capsuleLocked")} ${cd.days}d ${cd.hours}h ${cd.minutes}m`
                  })
                ])
              ]),
              unlocked ? el("button", {
                type: "button",
                class: "btn btn-gold",
                text: t(state.lang, "giftReadAction"),
                onclick: async () => {
                  await markMemoryOpened(cap.id);
                  state.modal = { type: "view_capsule", payload: cap };
                  renderModal();
                }
              }) : null
            ]);
          }))
    ])
  ]);
}

// ---------------------------------------------------------------------------
// View 4: Settings (Ajustes)
// ---------------------------------------------------------------------------
// ---------------------------------------------------------------------------
// View 4: Couple Chat (Real-time Firestore messages)
// ---------------------------------------------------------------------------
function renderChatView() {
  const phase = getSyncPhase();
  const uid = myUid();
  const msgInput = el("input", {
    type: "text",
    class: "input",
    maxlength: 4000,
    placeholder: t(state.lang, "chatPlaceholder"),
    onkeydown: async (e) => {
      if (e.key === "Enter" && !e.shiftKey) {
        e.preventDefault();
        const val = msgInput.value;
        msgInput.value = "";
        await sendChatMessage(val);
      }
    }
  });

  const stickers = ["❤️", "🥰", "🎄", "🫂", "💋", "✨", "🎁", "❄️"];
  const msgNodes = state.messages.length === 0
    ? [el("div", { class: "empty-note", text: t(state.lang, "chatEmpty") })]
    : state.messages.map((m) => {
        const mine = m.senderUid === uid;
        const isStickerOnly = m.msgType === "sticker" || (m.stickerEmoji && (!m.messageText || m.messageText === m.stickerEmoji));
        const bodyText = m.msgType === "voice"
          ? `🎤 ${t(state.lang, "chatVoiceNoteFallback")}`
          : (m.msgType === "noteit" || m.imageBase64)
            ? `🖼️ ${m.messageText || t(state.lang, "chatImageNoteFallback")}`
            : (m.messageText || m.stickerEmoji || "");
        const timeText = m.createdAtMs ? new Date(m.createdAtMs).toLocaleTimeString(state.lang, { hour: "2-digit", minute: "2-digit" }) : "";

        return el("div", { class: `chat-row ${mine ? "mine" : "partner"}` }, [
          el("div", { class: isStickerOnly ? "chat-bubble-sticker" : "chat-bubble" }, [
            m.replyToPreview ? el("div", { class: "chat-quote", text: `${m.replyToSenderName || ""}: ${m.replyToPreview}` }) : null,
            el("span", { text: bodyText })
          ]),
          el("div", { class: "chat-meta" }, [
            el("span", { text: `${mine ? t(state.lang, "weeklyMine") : (m.senderName || t(state.lang, "weeklyPartner"))}${timeText ? ` · ${timeText}` : ""}` }),
            el("button", {
              type: "button",
              class: `chat-react-btn ${m.heartReaction ? "active" : ""}`,
              "aria-label": t(state.lang, "chatReactHint"),
              text: m.heartReaction ? (m.reactionEmoji || "❤️") : "🤍",
              onclick: () => toggleChatHeart(m)
            })
          ])
        ]);
      });

  const needsLink = phase === "no_config" || phase === "need_login" || phase === "no_couple";

  return el("div", { class: "view-stack" }, [
    needsLink ? el("section", { class: "card", style: { borderColor: "var(--border-strong)" } }, [
      el("h3", { class: "card-title", text: `🔗 ${t(state.lang, "chatNeedLinkTitle")}` }),
      el("p", { class: "card-subtitle", style: { marginBottom: "12px" }, text: t(state.lang, "chatNeedLinkBody") }),
      el("div", { class: "row-gap" }, [
        el("button", { type: "button", class: "btn btn-gold btn-sm", text: t(state.lang, "chatGoSettings"), onclick: () => setTab("settings") }),
        state.fb && !state.user
          ? el("button", { type: "button", class: "btn btn-primary btn-sm", text: t(state.lang, "settingsSignInGoogle"), onclick: signInWithGoogle })
          : null
      ])
    ]) : null,

    el("section", { class: "card chat-card" }, [
      el("div", { class: "chat-header" }, [
        el("div", {}, [
          el("h3", { class: "card-title", text: `💬 ${t(state.lang, "chatTitle")}` }),
          el("p", { class: "card-subtitle", text: t(state.lang, "chatSub") })
        ]),
        el("button", {
          type: "button",
          class: "btn btn-ghost btn-sm",
          text: `↻ ${t(state.lang, "chatRetry")}`,
          onclick: retrySync
        })
      ]),
      el("div", { id: "chat-messages-box", class: "chat-messages" }, msgNodes),
      el("div", { class: "chat-quick-bar" }, stickers.map((stk) =>
        el("button", {
          type: "button",
          class: "chat-sticker-btn",
          text: stk,
          onclick: () => sendChatMessage("", stk)
        })
      )),
      el("div", { class: "chat-composer" }, [
        msgInput,
        el("button", {
          type: "button",
          class: "btn btn-primary",
          text: t(state.lang, "chatSend"),
          onclick: async () => {
            const val = msgInput.value;
            msgInput.value = "";
            await sendChatMessage(val);
          }
        })
      ])
    ])
  ]);
}

// ---------------------------------------------------------------------------
// View 5: Settings (Ajustes)
// ---------------------------------------------------------------------------
function renderSettingsView() {
  const apiKeyInput = el("input", {
    type: "text",
    class: "input",
    value: state.firebaseConfig?.apiKey || "",
    placeholder: "AIzaSy..."
  });
  const appIdInput = el("input", {
    type: "text",
    class: "input",
    value: state.firebaseConfig?.appId || "",
    placeholder: "1:276942397016:web:..."
  });

  const snowToggle = el("input", {
    type: "checkbox",
    checked: state.prefs.snowEnabled,
    onchange: (e) => {
      state.prefs.snowEnabled = e.target.checked;
      savePrefs(state.prefs);
      syncSnowState();
    }
  });

  return el("div", { class: "view-stack" }, [
    // Appearance & Language
    el("section", { class: "card" }, [
      el("h3", { class: "card-title", style: { marginBottom: "8px" }, text: `🎨 ${t(state.lang, "settingsTitle")}` }),

      el("div", { class: "toggle-row" }, [
        el("div", {}, [
          el("div", { style: { fontWeight: "700" }, text: `❄️ ${t(state.lang, "settingsSnow")}` }),
          el("div", { style: { fontSize: "0.8rem", color: "var(--text-muted)" }, text: t(state.lang, "settingsSnowSub") })
        ]),
        el("label", { class: "switch" }, [snowToggle, el("span", { class: "slider" })])
      ]),

      el("div", { class: "toggle-row", style: { flexDirection: "column", alignItems: "stretch" } }, [
        el("div", {}, [
          el("div", { style: { fontWeight: "700" }, text: `🎄 ${t(state.lang, "settingsTreeVis")}` }),
          el("div", { style: { fontSize: "0.8rem", color: "var(--text-muted)" }, text: t(state.lang, "settingsTreeVisSub") })
        ]),
        el("div", { class: "chip-row" }, ["auto_dec", "always", "home_only"].map((mode) =>
          el("button", {
            type: "button",
            class: `chip ${state.prefs.treeTabVisibility === mode ? "active" : ""}`,
            text: t(state.lang, `vis_${mode}`),
            onclick: () => {
              state.prefs.treeTabVisibility = mode;
              savePrefs(state.prefs);
              render();
            }
          })
        ))
      ]),

      el("div", { class: "toggle-row", style: { flexDirection: "column", alignItems: "stretch" } }, [
        el("div", { style: { fontWeight: "700" }, text: `🌐 ${t(state.lang, "settingsLang")}` }),
        el("div", { class: "chip-row" }, LANGUAGES.map((l) =>
          el("button", {
            type: "button",
            class: `chip ${state.lang === l.code ? "active" : ""}`,
            text: l.label,
            onclick: () => {
              state.lang = l.code;
              try { localStorage.setItem("amor_diario_web_lang_v1", l.code); } catch { /* ignore */ }
              document.documentElement.lang = l.code;
              render();
            }
          })
        ))
      ])
    ]),

    // PWA Install
    el("section", { class: "card" }, [
      el("h3", { class: "card-title", text: `📲 ${t(state.lang, "settingsInstallTitle")}` }),
      el("p", { class: "card-subtitle", style: { marginBottom: "12px" }, text: t(state.lang, "settingsInstalled") }),
      state.installPromptEvent ? el("button", {
        type: "button",
        class: "btn btn-gold",
        text: t(state.lang, "settingsInstallBtn"),
        onclick: async () => {
          state.installPromptEvent.prompt();
          await state.installPromptEvent.userChoice.catch(() => {});
          state.installPromptEvent = null;
          render();
        }
      }) : null
    ]),

    // Firebase Web Connection
    el("section", { class: "card stack-md" }, [
      el("div", {}, [
        el("h3", { class: "card-title", text: `☁️ ${t(state.lang, "settingsFirebaseTitle")}` }),
        el("p", { class: "card-subtitle", text: t(state.lang, "settingsFirebaseSub") })
      ]),

      state.fb ? el("div", { class: "stack-sm" }, [
        state.user ? el("div", { class: "row-gap", style: { width: "100%", justifyContent: "space-between" } }, [
          el("div", { style: { minWidth: "0", flex: "1 1 180px" } }, [
            el("div", { style: { fontWeight: "800", wordBreak: "break-word" }, text: state.user.displayName || state.user.email || state.user.uid }),
            el("div", { style: { fontSize: "0.78rem", color: "var(--text-muted)", wordBreak: "break-all" }, text: `${t(state.lang, "settingsCoupleId")}: ${state.profile?.coupleId || "—"}` })
          ]),
          el("button", { type: "button", class: "btn btn-danger btn-sm", text: t(state.lang, "settingsSignOut"), onclick: signOutGoogle })
        ]) : el("div", { class: "stack-sm" }, [
          el("button", { type: "button", class: "btn btn-gold", text: t(state.lang, "settingsSignInGoogle"), onclick: signInWithGoogle }),
          el("div", { style: { fontSize: "0.78rem", color: "var(--text-muted)" }, text: t(state.lang, "diagAuthRedirectNote") })
        ])
      ]) : null,

      // Diagnostic Status Panel
      el("div", { class: "diag-list" }, [
        el("div", { style: { fontWeight: "800", color: "var(--gold-soft)", marginBottom: "2px" }, text: t(state.lang, "diagTitle") }),
        el("div", { class: "diag-item" }, [el("span", { class: "k", text: t(state.lang, "diagFirebaseCfg") }), el("strong", { text: state.firebaseSource === "unconfigured" ? t(state.lang, "diagMissing") : `${t(state.lang, "diagReady")} (${state.firebaseSource})` })]),
        el("div", { class: "diag-item" }, [el("span", { class: "k", text: t(state.lang, "diagAuthUser") }), el("strong", { text: state.user ? (state.user.email || state.user.uid) : t(state.lang, "diagNoSession") })]),
        el("div", { class: "diag-item" }, [el("span", { class: "k", text: t(state.lang, "diagCoupleId") }), el("strong", { text: state.profile?.coupleId || t(state.lang, "diagMissing") })]),
        el("div", { class: "diag-item" }, [el("span", { class: "k", text: t(state.lang, "diagLastError") }), el("strong", { style: state.syncError ? { color: "#ff99aa" } : {}, text: state.syncError ? `${state.syncError.code}: ${state.syncError.message}` : t(state.lang, "diagNone") })])
      ]),

      // Manual Couple ID linking input
      (() => {
        const coupleInput = el("input", {
          type: "text",
          class: "input",
          value: state.profile?.coupleId || "",
          placeholder: t(state.lang, "diagLinkPlaceholder")
        });
        return el("div", { class: "field" }, [
          el("label", { text: t(state.lang, "diagLinkTitle") }),
          el("div", { style: { fontSize: "0.78rem", color: "var(--text-muted)" }, text: t(state.lang, "diagLinkHelp") }),
          el("div", { class: "row-gap" }, [
            el("div", { style: { flex: "1 1 200px", minWidth: "0" } }, [coupleInput]),
            el("button", { type: "button", class: "btn btn-gold btn-sm", text: t(state.lang, "diagLinkSaveBtn"), onclick: () => saveManualCoupleId(coupleInput.value) }),
            el("button", { type: "button", class: "btn btn-ghost btn-sm", text: t(state.lang, "diagRetryBtn"), onclick: retrySync })
          ])
        ]);
      })(),

      el("div", { class: "divider" }),

      el("div", { class: "grid-2" }, [
        el("div", { class: "field" }, [el("label", { text: t(state.lang, "settingsApiKey") }), apiKeyInput]),
        el("div", { class: "field" }, [el("label", { text: t(state.lang, "settingsAppId") }), appIdInput])
      ]),
      el("div", { class: "row-gap" }, [
        el("button", {
          type: "button",
          class: "btn btn-primary",
          text: t(state.lang, "settingsSaveCfg"),
          onclick: () => {
            try {
              saveFirebaseOverride({ apiKey: apiKeyInput.value, appId: appIdInput.value });
              showToast(t(state.lang, "toastCfgSaved"));
              setTimeout(() => location.reload(), 650);
            } catch {
              showToast(t(state.lang, "toastErrInvalidCfg"));
            }
          }
        }),
        el("button", {
          type: "button",
          class: "btn btn-ghost",
          text: t(state.lang, "settingsClearCfg"),
          onclick: () => {
            clearFirebaseOverride();
            location.reload();
          }
        }),
        el("button", {
          type: "button",
          class: "btn btn-ghost",
          text: t(state.lang, "settingsClearCache"),
          onclick: () => {
            try { localStorage.removeItem(CACHE_KEY); } catch { /* ignore */ }
            const fresh = buildSeedPreviewData();
            state.memories = fresh.memories;
            state.members = fresh.members;
            state.blindQuestions = fresh.blindQuestions;
            state.messages = fresh.messages;
            state.treeDraft = null;
            showToast(t(state.lang, "toastSaved"));
            render();
          }
        })
      ])
    ]),

    // Android / Wear OS-only notice
    el("section", { class: "card", style: { borderColor: "rgba(169, 214, 229, 0.28)" } }, [
      el("h3", { class: "card-title", text: `⌚ ${t(state.lang, "settingsNativeOnlyTitle")}` }),
      el("p", { class: "card-subtitle", style: { marginTop: "6px" }, text: t(state.lang, "settingsNativeOnlyBody") })
    ])
  ]);
}

// ---------------------------------------------------------------------------
// Modals (Send Gift, Open Gift with Animation, New/View Capsule)
// ---------------------------------------------------------------------------
function closeModal() {
  state.modal = null;
  document.body.classList.remove("modal-open");
  document.getElementById("modal-root").replaceChildren();
}

function renderModal() {
  const root = document.getElementById("modal-root");
  if (!state.modal) {
    document.body.classList.remove("modal-open");
    root.replaceChildren();
    return;
  }
  document.body.classList.add("modal-open");

  let panel;
  if (state.modal.type === "send_gift") panel = buildSendGiftModal();
  else if (state.modal.type === "open_gift") panel = buildOpenGiftModal(state.modal.payload);
  else if (state.modal.type === "new_capsule") panel = buildNewCapsuleModal();
  else if (state.modal.type === "view_capsule") panel = buildViewCapsuleModal(state.modal.payload);
  else return closeModal();

  const backdrop = el("div", {
    class: "modal-backdrop",
    onclick: (e) => { if (e.target === backdrop) closeModal(); }
  }, [panel]);

  root.replaceChildren(backdrop);
}

function buildSendGiftModal() {
  let wrap = "crimson";
  let ribbon = "gold";
  const hintInput = el("input", { type: "text", class: "input", maxlength: 160, placeholder: t(state.lang, "giftHintPlaceholder") });
  const letterInput = el("textarea", { class: "textarea", maxlength: 4000, placeholder: t(state.lang, "giftLetterPlaceholder") });
  const previewWrap = el("div", { style: { display: "flex", justifyContent: "center", padding: "12px 0" } }, [buildMiniGiftVisual(wrap, ribbon)]);

  const refreshPreview = () => previewWrap.replaceChildren(buildMiniGiftVisual(wrap, ribbon));

  const wrapBtns = Object.entries(WRAP_COLORS).map(([k, v]) => {
    const b = el("button", {
      type: "button",
      class: `swatch-btn ${wrap === k ? "active" : ""}`,
      onclick: () => {
        wrap = k;
        wrapBtns.forEach((btn, idx) => btn.classList.toggle("active", Object.keys(WRAP_COLORS)[idx] === k));
        refreshPreview();
      }
    }, [
      el("span", { class: "swatch-dot", style: { background: v.box } }),
      el("span", { text: t(state.lang, `wrap_${k}`) })
    ]);
    return b;
  });

  const ribBtns = Object.entries(RIBBON_COLORS).map(([k, color]) => {
    const b = el("button", {
      type: "button",
      class: `swatch-btn ${ribbon === k ? "active" : ""}`,
      onclick: () => {
        ribbon = k;
        ribBtns.forEach((btn, idx) => btn.classList.toggle("active", Object.keys(RIBBON_COLORS)[idx] === k));
        refreshPreview();
      }
    }, [
      el("span", { class: "swatch-dot", style: { background: color } }),
      el("span", { text: t(state.lang, `rib_${k}`) })
    ]);
    return b;
  });

  return el("div", { class: "modal-panel stack-md", role: "dialog", "aria-modal": "true" }, [
    el("div", { class: "modal-header", style: { marginBottom: "0" } }, [
      el("h3", { class: "modal-title", text: `🎁 ${t(state.lang, "modalGiftTitle")}` }),
      el("button", { type: "button", class: "icon-close", "aria-label": t(state.lang, "giftCancel"), text: "✕", onclick: closeModal })
    ]),
    previewWrap,
    el("div", { class: "field" }, [el("label", { text: t(state.lang, "giftHintLabel") }), hintInput]),
    el("div", { class: "field" }, [el("label", { text: t(state.lang, "giftLetterLabel") }), letterInput]),
    el("div", { class: "field" }, [el("label", { text: t(state.lang, "giftWrapLabel") }), el("div", { class: "swatch-row" }, wrapBtns)]),
    el("div", { class: "field" }, [el("label", { text: t(state.lang, "giftRibbonLabel") }), el("div", { class: "swatch-row" }, ribBtns)]),
    el("div", { class: "row-gap", style: { justifyContent: "flex-end" } }, [
      el("button", { type: "button", class: "btn btn-ghost", text: t(state.lang, "giftCancel"), onclick: closeModal }),
      el("button", {
        type: "button",
        class: "btn btn-primary",
        text: t(state.lang, "giftSendSubmit"),
        onclick: async () => {
          const ok = await sendGift({ hint: hintInput.value, letter: letterInput.value, wrap, ribbon });
          if (ok) {
            closeModal();
            render();
          }
        }
      })
    ])
  ]);
}

function buildOpenGiftModal(gift) {
  const wrap = WRAP_COLORS[gift.wrap] || WRAP_COLORS.crimson;
  const ribbon = RIBBON_COLORS[gift.ribbon] || RIBBON_COLORS.gold;
  const nowMs = effectiveNow();
  const unlocked = Boolean(gift.openedAtMillis) || nowMs >= gift.unlockAtMillis;
  const cd = computeCountdown(gift.unlockAtMillis, nowMs);

  const stage = el("div", { class: `gift-open-stage ${state.giftAnimPhase === "revealed" ? "revealed" : ""}` });
  const boxEl = el("div", { class: `gift-3d ${state.giftAnimPhase === "shaking" ? "shaking" : ""} ${state.giftAnimPhase === "revealed" ? "opened" : ""}` }, [
    el("div", { class: "box-body", style: { background: `linear-gradient(135deg, ${wrap.box}, ${wrap.shade})` } }, [
      el("div", { class: "ribbon-v", style: { background: ribbon } }),
      el("div", { class: "ribbon-h", style: { background: ribbon } })
    ]),
    el("div", { class: "box-lid", style: { background: wrap.box } }, [
      el("div", { class: "ribbon-v", style: { background: ribbon } }),
      el("div", { class: "bow", text: "🎀" })
    ])
  ]);

  const sparkles = [
    ["-88px", "-64px", "✨"], ["86px", "-72px", "⭐"], ["-104px", "8px", "❄️"],
    ["104px", "10px", "✨"], ["-48px", "-92px", "💛"], ["52px", "-90px", "💖"]
  ].map(([dx, dy, sym]) => el("span", { class: "sparkle", style: { "--dx": dx, "--dy": dy }, text: sym }));

  stage.appendChild(el("div", { class: "light-burst" }));
  sparkles.forEach((s) => stage.appendChild(s));
  stage.appendChild(boxEl);

  const triggerUnwrap = async () => {
    if (!unlocked || state.giftAnimPhase === "shaking") return;
    state.giftAnimPhase = "shaking";
    renderModal();
    await new Promise((r) => setTimeout(r, 620));
    state.giftAnimPhase = "revealed";
    await markMemoryOpened(gift.id);
    gift.openedAtMillis = gift.openedAtMillis || Date.now();
    renderModal();
    render();
  };

  if (unlocked) boxEl.addEventListener("click", triggerUnwrap);

  return el("div", { class: "modal-panel stack-md", role: "dialog", "aria-modal": "true" }, [
    el("div", { class: "modal-header", style: { marginBottom: "0" } }, [
      el("h3", { class: "modal-title", text: `🎁 ${gift.titleHint}` }),
      el("button", { type: "button", class: "icon-close", "aria-label": t(state.lang, "giftCancel"), text: "✕", onclick: closeModal })
    ]),
    stage,
    !unlocked
      ? el("div", { class: "empty-note", text: `🔒 ${t(state.lang, "giftLocked")} ${cd.days}d ${cd.hours}h ${cd.minutes}m` })
      : state.giftAnimPhase !== "revealed"
        ? el("button", { type: "button", class: "btn btn-gold", style: { width: "100%" }, text: `✨ ${t(state.lang, "giftRevealTap")}`, onclick: triggerUnwrap })
        : el("div", { class: "stack-sm" }, [
            el("div", { class: "letter-paper" }, [
              el("h4", { text: gift.titleHint }),
              el("div", { text: gift.letterBody })
            ]),
            el("div", { style: { fontSize: "0.78rem", color: "var(--text-muted)", textAlign: "center" }, text: t(state.lang, "giftOpenedByNote") }),
            el("button", {
              type: "button",
              class: "btn btn-ghost",
              style: { width: "100%" },
              text: `↺ ${t(state.lang, "giftReplayAnim")}`,
              onclick: () => {
                state.giftAnimPhase = "idle";
                renderModal();
                setTimeout(triggerUnwrap, 80);
              }
            })
          ])
  ]);
}

function buildNewCapsuleModal() {
  const titleInput = el("input", { type: "text", class: "input", maxlength: 160, placeholder: t(state.lang, "capsuleTitlePlaceholder") });
  const bodyInput = el("textarea", { class: "textarea", maxlength: 4000, placeholder: t(state.lang, "capsuleBodyPlaceholder") });
  const tomorrow = new Date(Date.now() + 86400000);
  const pad = (n) => String(n).padStart(2, "0");
  const defaultVal = `${tomorrow.getFullYear()}-${pad(tomorrow.getMonth() + 1)}-${pad(tomorrow.getDate())}T20:00`;
  const dateInput = el("input", { type: "datetime-local", class: "input", value: defaultVal });

  return el("div", { class: "modal-panel stack-md", role: "dialog", "aria-modal": "true" }, [
    el("div", { class: "modal-header", style: { marginBottom: "0" } }, [
      el("h3", { class: "modal-title", text: `⏳ ${t(state.lang, "newCapsuleBtn")}` }),
      el("button", { type: "button", class: "icon-close", "aria-label": t(state.lang, "giftCancel"), text: "✕", onclick: closeModal })
    ]),
    el("div", { class: "field" }, [el("label", { text: t(state.lang, "capsuleTitleLabel") }), titleInput]),
    el("div", { class: "field" }, [el("label", { text: t(state.lang, "capsuleBodyLabel") }), bodyInput]),
    el("div", { class: "field" }, [el("label", { text: t(state.lang, "capsuleUnlockLabel") }), dateInput]),
    el("div", { class: "row-gap", style: { justifyContent: "flex-end" } }, [
      el("button", { type: "button", class: "btn btn-ghost", text: t(state.lang, "giftCancel"), onclick: closeModal }),
      el("button", {
        type: "button",
        class: "btn btn-primary",
        text: t(state.lang, "capsuleSaveBtn"),
        onclick: async () => {
          const ts = new Date(dateInput.value).getTime();
          const ok = await saveCapsule({ title: titleInput.value, body: bodyInput.value, unlockAtMs: ts });
          if (ok) {
            closeModal();
            render();
          }
        }
      })
    ])
  ]);
}

function buildViewCapsuleModal(cap) {
  return el("div", { class: "modal-panel stack-md", role: "dialog", "aria-modal": "true" }, [
    el("div", { class: "modal-header", style: { marginBottom: "0" } }, [
      el("h3", { class: "modal-title", text: `💌 ${cap.title}` }),
      el("button", { type: "button", class: "icon-close", "aria-label": t(state.lang, "giftCancel"), text: "✕", onclick: closeModal })
    ]),
    el("div", { class: "letter-paper" }, [
      el("h4", { text: cap.title }),
      el("div", { text: cap.body || "" })
    ])
  ]);
}

// ---------------------------------------------------------------------------
// Main Render
// ---------------------------------------------------------------------------
function syncSnowState() {
  const showSnow = state.prefs.snowEnabled && (state.tab === "home" || state.tab === "tree");
  snowController.sync(showSnow);
}

function render() {
  renderSidebar();
  renderTopbar();
  renderSyncBanner();
  renderBottomNav();

  const root = document.getElementById("view-root");
  let view;
  if (state.tab === "tree") view = renderTreeView();
  else if (state.tab === "moments") view = renderMomentsView();
  else if (state.tab === "chat") view = renderChatView();
  else if (state.tab === "settings") view = renderSettingsView();
  else view = renderHomeView();

  root.replaceChildren(view);
  syncSnowState();
  if (state.tab === "chat") scrollChatToBottom();
}

// ---------------------------------------------------------------------------
// Boot
// ---------------------------------------------------------------------------
document.documentElement.lang = state.lang;
render();

window.addEventListener("online", () => { state.online = true; render(); });
window.addEventListener("offline", () => { state.online = false; render(); });
window.addEventListener("beforeinstallprompt", (e) => {
  e.preventDefault();
  state.installPromptEvent = e;
  if (state.tab === "settings") render();
});

// Keep countdowns fresh every 30s without disrupting focused inputs
setInterval(() => {
  if (!state.modal && (state.tab === "tree" || state.tab === "home") && !["INPUT", "TEXTAREA"].includes(document.activeElement?.tagName || "")) {
    render();
  }
}, 30000);

if ("serviceWorker" in navigator) {
  window.addEventListener("load", () => {
    navigator.serviceWorker.register("./sw.js").catch(() => {});
  });
}

initFirebaseIfConfigured();
