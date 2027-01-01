import { LANGUAGES, getInitialLanguage, t, tDecQuestion } from "./i18n.js";
import {
  DEFAULT_FIREBASE_CONFIG,
  clearFirebaseOverride,
  isValidFirebaseConfig,
  resolveFirebaseConfig,
  saveFirebaseOverride
} from "./firebase-config.js";
import {
  COLOR_ACCENTS,
  FONT_PRESETS,
  QUICK_THEME_CHIPS,
  THEME_CATEGORIES,
  THEME_PRESETS,
  applyThemeToDocument,
  getCategoryMeta,
  getColorAccent,
  getFontPreset,
  getSortedThemes,
  getThemePreset,
  getToneTag,
  loadThemePrefs,
  resolveThemeState,
  saveThemePrefs
} from "./themes.js";
import {
  ambientBg,
  getSoundVolume,
  installAudioUnlock,
  isAnimationsEnabled,
  isChristmasMusicEnabled,
  isSoundEnabled,
  playSound,
  playTabSound,
  runEntrySplash,
  setAnimationsEnabled,
  setChristmasMusicEnabled,
  setSoundEnabled,
  setSoundVolume,
  stopAllAudio,
  syncAnimationDataset,
  triggerHeartPulse
} from "./effects.js";
import {
  LOVE_LETTERS_CATALOG,
  MAX_IMAGE_BASE64,
  MAX_VOICE_BASE64,
  REACTION_CHOICES,
  WebVoicePlayer,
  WebVoiceRecorder,
  buildReplyPreview,
  formatChatDateHeader,
  formatLastSeen,
  formatLoveText,
  formatVarkaCountdown,
  getOptimisticSendClass,
  getRemainingVarkaWindowMs,
  getVarkaWindowIndex,
  getVarkaWindowNumber,
  isSameCalendarDay,
  sanitizeBase64,
  sanitizeVarkaMarkdown,
  VARKA_MANUAL_COOLDOWN_MS,
  VARKA_SPEECH_LINES
} from "./chat-extras.js";
import {
  addLocalWeekly3DScore,
  buildAddFitnessModal,
  buildAddKaraokeModal,
  buildWeeklyRecapModal,
  categoryForWeek,
  createInitialGamesState,
  currentWeekKey,
  loadLocalWeekly3DScores,
  memoryDocIdFor3D,
  renderGamesView,
  stopGamesRuntime
} from "./games.js";
import {
  createInitialCoupleState,
  encodeBondMode,
  extractBondMode,
  parseUnlockedOutfits,
  renderCoupleView,
  stopCoupleRuntime
} from "./couple.js";

const voiceRecorder = new WebVoiceRecorder();
const voicePlayer = new WebVoicePlayer();

// ---------------------------------------------------------------------------
// Constants matching Android com.example.amordiario (v9.5)
// ---------------------------------------------------------------------------
const FIRESTORE_DB_ID = "ai-studio-android-amordiar-1a8c6604-314f-4792-bf00-a9ec158ac92f";
const CACHE_KEY = "amor_diario_web_cache_v8";
const PREFS_KEY = "amor_diario_web_prefs_v8";
const TREE_DOC_ID = "xmas_tree_cfg";
const TREE_CATEGORY = "xmas_tree_config";
const THEME_CATEGORY = "user_theme_config";
const GIFT_PREFIX = "xmas_gift|";
const TIMELOCK_PREFIX = "timelock|";
const THINKING_CATEGORY = "thinking_now";
const CHAT_EDIT_CATEGORY = "chat_edit";
const CHAT_BG_CATEGORY = "chat_bg_config";
const PARTNER_AVATAR_CACHE_KEY = "amor_diario_partner_avatar_v1";
const SELF_AVATAR_CACHE_KEY = "amor_diario_self_avatar_v1";
const ACTIVITY_HISTORY_KEY = "amor_diario_activity_history_v1";
const WIND_DOWN_STATE_KEY = "amor_diario_wind_down_state_v1";
const WIND_DOWN_TAG_PREFIX = "amor_wind_down_";
const WIND_DOWN_LEAD_MIN = 60;
const WIND_DOWN_EARLY_WIN_MIN = 90;
const WIND_DOWN_LATE_WIN_MIN = 30;
const WIND_DOWN_MAX_STALENESS_MS = 45 * 60 * 1000;
const WIND_DOWN_EARLY_TOLERANCE_MS = 15 * 60 * 1000;
const WIND_DOWN_NIGHT_PIVOT_MIN = 18 * 60;
const WIND_DOWN_LATE_CUTOFF_MIN = 270;
const WIND_DOWN_MAX_TIMER_CHUNK_MS = 6 * 60 * 60 * 1000;
const CHAT_BG_CACHE_KEY = "amor_diario_chat_bg_v1";
const MAX_CHAT_BG_BASE64 = 240000;
const CHAT_BG_PRESETS = [
  { id: "default", emoji: "✨", labelEs: "Tema", labelEn: "Theme" },
  { id: "night", emoji: "🌙", labelEs: "Noche suave", labelEn: "Soft night" },
  { id: "sunset", emoji: "🌅", labelEs: "Atardecer", labelEn: "Sunset" },
  { id: "mesh", emoji: "◈", labelEs: "Malla sutil", labelEn: "Subtle mesh" }
];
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
        seasonalEffectsEnabled: p.seasonalEffectsEnabled !== false,
        readReceiptsEnabled: p.readReceiptsEnabled !== false,
        nightReminderEnabled: p.nightReminderEnabled !== false,
        webNotificationsEnabled: p.webNotificationsEnabled !== false,
        treeTabVisibility: ["auto_dec", "always", "home_only"].includes(p.treeTabVisibility)
          ? p.treeTabVisibility
          : "auto_dec"
      };
    }
  } catch {
    // ignore
  }
  return {
    snowEnabled: true,
    seasonalEffectsEnabled: true,
    readReceiptsEnabled: true,
    nightReminderEnabled: true,
    webNotificationsEnabled: true,
    treeTabVisibility: "auto_dec"
  };
}

function savePrefs(prefs) {
  try {
    localStorage.setItem(PREFS_KEY, JSON.stringify(prefs));
  } catch {
    // ignore
  }
}

// ---------------------------------------------------------------------------
// Adaptive "Hora de bajar el ritmo" Notification Scheduler (mirrors Android)
// ---------------------------------------------------------------------------
let windDownTimerId = null;

function pad2(n) {
  return String(Math.floor(n)).padStart(2, "0");
}

function fmtClockMinutes(minutes) {
  const safe = ((Math.round(minutes) % 1440) + 1440) % 1440;
  return `${pad2(Math.floor(safe / 60))}:${pad2(safe % 60)}`;
}

function loadActivityHistoryWeb() {
  try {
    const raw = localStorage.getItem(ACTIVITY_HISTORY_KEY);
    if (!raw) return [];
    const arr = JSON.parse(raw);
    if (!Array.isArray(arr)) return [];
    return arr.map(Number).filter((ts) => Number.isFinite(ts) && ts > 0).sort((a, b) => a - b).slice(-40);
  } catch {
    return [];
  }
}

function recordLocalActivityPingWeb(tsMs = Date.now()) {
  if (!Number.isFinite(tsMs) || tsMs <= 0) return;
  try {
    const list = loadActivityHistoryWeb();
    const last = list[list.length - 1] || 0;
    if (tsMs - last < 5 * 60 * 1000) return;
    const cutoff = tsMs - 14 * 86400000;
    const next = [...list, Math.round(tsMs)].filter((t) => t >= cutoff).slice(-40);
    localStorage.setItem(ACTIVITY_HISTORY_KEY, JSON.stringify(next));
  } catch {
    // ignore quota
  }
}

function loadWindDownStateWeb() {
  try {
    const raw = localStorage.getItem(WIND_DOWN_STATE_KEY);
    if (raw) {
      const p = JSON.parse(raw);
      return {
        lastSentCycleKey: typeof p.lastSentCycleKey === "string" ? p.lastSentCycleKey : "",
        scheduledCycleKey: typeof p.scheduledCycleKey === "string" ? p.scheduledCycleKey : "",
        scheduledForMillis: Number(p.scheduledForMillis || 0) || 0
      };
    }
  } catch {
    // ignore
  }
  return { lastSentCycleKey: "", scheduledCycleKey: "", scheduledForMillis: 0 };
}

function saveWindDownStateWeb(next) {
  try {
    localStorage.setItem(WIND_DOWN_STATE_KEY, JSON.stringify({
      lastSentCycleKey: String(next.lastSentCycleKey || ""),
      scheduledCycleKey: String(next.scheduledCycleKey || ""),
      scheduledForMillis: Number(next.scheduledForMillis || 0) || 0
    }));
  } catch {
    // ignore
  }
}

function computeNightCycleDayKeyWeb(nowMs) {
  const d = new Date(nowMs);
  const mod = d.getHours() * 60 + d.getMinutes();
  if (mod <= WIND_DOWN_LATE_CUTOFF_MIN) {
    d.setDate(d.getDate() - 1);
  }
  return `${d.getFullYear()}-${pad2(d.getMonth() + 1)}-${pad2(d.getDate())}`;
}

function localFallbackBedtimeMinutesWeb(nowMs) {
  const dow = new Date(nowMs).getDay(); // 0=Sun..6=Sat
  return (dow === 5 || dow === 6) ? 23 * 60 : 22 * 60 + 30;
}

function toNightOffsetWeb(minuteOfDay) {
  const safe = ((Math.round(minuteOfDay) % 1440) + 1440) % 1440;
  return (safe - WIND_DOWN_NIGHT_PIVOT_MIN + 1440) % 1440;
}

function fromNightOffsetWeb(offsetMinutes) {
  const rounded = Math.max(0, Math.min(720, Math.floor((offsetMinutes + 2) / 5) * 5));
  return (WIND_DOWN_NIGHT_PIVOT_MIN + rounded) % 1440;
}

function isLoggedTonightWeb(nowMs, sleepLogs, myUid) {
  const list = Array.isArray(sleepLogs) ? sleepLogs : [];
  const mine = list.filter((s) => !myUid || s.userId === myUid);
  const candidates = mine.length ? mine : list;
  let latest = 0;
  for (const s of candidates) {
    const ts = Number(s.loggedAtMillis || s.createdAtMs || 0);
    if (ts > latest) latest = ts;
  }
  if (!latest) return false;
  return latest >= nowMs - 8 * 3600000 && latest <= nowMs + 15 * 60000;
}

function computeHabitualBedtimeWeb(nowMs, sleepLogs, activityHistory, myUid) {
  const cutoff = nowMs - 14 * 86400000;

  // 1) Recent sleep logs (weighted by recency)
  const relevantSleeps = (Array.isArray(sleepLogs) ? sleepLogs : [])
    .filter((s) => (!myUid || s.userId === myUid) && (Number(s.loggedAtMillis || 0) === 0 || Number(s.loggedAtMillis || 0) >= cutoff))
    .sort((a, b) => Number(a.loggedAtMillis || 0) - Number(b.loggedAtMillis || 0))
    .slice(-14);
  const sleepOffsets = relevantSleeps
    .map((s) => toNightOffsetWeb(Number(s.bedTimeMinutes)))
    .filter((o) => Number.isFinite(o) && o >= 0 && o <= 660);
  if (sleepOffsets.length > 0) {
    let wSum = 0;
    let wTotal = 0;
    sleepOffsets.forEach((off, idx) => {
      const w = idx + 1;
      wSum += off * w;
      wTotal += w;
    });
    const avg = Math.max(120, Math.min(570, Math.floor(wSum / wTotal)));
    return { bedtimeMinutes: fromNightOffsetWeb(avg), source: "sleep_history", sampleCount: sleepOffsets.length };
  }

  // 2) Recent local evening/night activity history (latest per night cycle)
  const latestByCycle = new Map();
  (Array.isArray(activityHistory) ? activityHistory : [])
    .filter((ts) => ts >= cutoff && ts <= nowMs)
    .sort((a, b) => a - b)
    .forEach((ts) => {
      const d = new Date(ts);
      const off = toNightOffsetWeb(d.getHours() * 60 + d.getMinutes());
      if (off >= 60 && off <= 630) {
        const cycle = computeNightCycleDayKeyWeb(ts);
        const prev = latestByCycle.get(cycle);
        if (prev == null || off > prev) latestByCycle.set(cycle, off);
      }
    });
  if (latestByCycle.size > 0) {
    const offsets = [...latestByCycle.entries()]
      .sort(([a], [b]) => a.localeCompare(b))
      .map(([, v]) => v)
      .slice(-14);
    let wSum = 0;
    let wTotal = 0;
    offsets.forEach((off, idx) => {
      const w = idx + 1;
      wSum += off * w;
      wTotal += w;
    });
    const avg = Math.max(150, Math.min(570, Math.floor(wSum / wTotal) + 15));
    return { bedtimeMinutes: fromNightOffsetWeb(avg), source: "activity_history", sampleCount: offsets.length };
  }

  // 3) Dynamic local device calendar fallback (no fixed 21:00)
  return { bedtimeMinutes: localFallbackBedtimeMinutesWeb(nowMs), source: "local_fallback", sampleCount: 0 };
}

function cycleBoundsMillisWeb(cycleDayKey, bedtimeMinutes) {
  const parts = String(cycleDayKey || "").split("-").map(Number);
  if (parts.length !== 3 || parts.some((n) => !Number.isFinite(n))) return null;
  const [year, month, day] = parts;
  const offset = toNightOffsetWeb(bedtimeMinutes);
  const bedDate = new Date(year, month - 1, day, 18, 0, 0, 0);
  bedDate.setMinutes(bedDate.getMinutes() + offset);
  const bedMs = bedDate.getTime();
  const triggerMs = bedMs - WIND_DOWN_LEAD_MIN * 60000;
  const windowStartMs = bedMs - WIND_DOWN_EARLY_WIN_MIN * 60000;
  const rawEndMs = bedMs + WIND_DOWN_LATE_WIN_MIN * 60000;
  const lateCap = new Date(year, month - 1, day + 1, 4, 30, 0, 0).getTime();
  const windowEndMs = Math.max(windowStartMs + 30 * 60000, Math.min(rawEndMs, lateCap));
  return { triggerMs, windowStartMs, windowEndMs, bedMs };
}

function planNextWindDownWeb(nowMs, bedtimeInfo, lastSentCycleKey, loggedTonight) {
  const curCycle = computeNightCycleDayKeyWeb(nowMs);
  const curBounds = cycleBoundsMillisWeb(curCycle, bedtimeInfo.bedtimeMinutes)
    || { triggerMs: nowMs + 60000, windowStartMs: nowMs, windowEndMs: nowMs + 90 * 60000 };
  const alreadyHandled = (lastSentCycleKey && lastSentCycleKey === curCycle) || loggedTonight;
  const pastWindow = nowMs > curBounds.windowEndMs;

  if (!alreadyHandled && !pastWindow) {
    const shouldTriggerNow = nowMs >= curBounds.windowStartMs
      && nowMs <= curBounds.windowEndMs
      && nowMs >= curBounds.triggerMs - WIND_DOWN_EARLY_TOLERANCE_MS;
    return {
      cycleDayKey: curCycle,
      tag: `${WIND_DOWN_TAG_PREFIX}${curCycle}`,
      bedtimeMinutes: bedtimeInfo.bedtimeMinutes,
      bedtimeLabel: fmtClockMinutes(bedtimeInfo.bedtimeMinutes),
      triggerAtMillis: curBounds.triggerMs,
      windowStartMillis: curBounds.windowStartMs,
      windowEndMillis: curBounds.windowEndMs,
      delayMillis: shouldTriggerNow ? 0 : Math.max(60000, curBounds.triggerMs - nowMs),
      source: bedtimeInfo.source,
      shouldTriggerNow
    };
  }

  const nextNoon = new Date(nowMs);
  nextNoon.setDate(nextNoon.getDate() + 1);
  nextNoon.setHours(12, 0, 0, 0);
  const nextCycle = computeNightCycleDayKeyWeb(nextNoon.getTime());
  const nextBed = bedtimeInfo.source === "local_fallback"
    ? localFallbackBedtimeMinutesWeb(nextNoon.getTime())
    : bedtimeInfo.bedtimeMinutes;
  const nextBounds = cycleBoundsMillisWeb(nextCycle, nextBed)
    || { triggerMs: nowMs + 12 * 3600000, windowStartMs: nowMs + 11 * 3600000, windowEndMs: nowMs + 14 * 3600000 };
  return {
    cycleDayKey: nextCycle,
    tag: `${WIND_DOWN_TAG_PREFIX}${nextCycle}`,
    bedtimeMinutes: nextBed,
    bedtimeLabel: fmtClockMinutes(nextBed),
    triggerAtMillis: nextBounds.triggerMs,
    windowStartMillis: nextBounds.windowStartMs,
    windowEndMillis: nextBounds.windowEndMs,
    delayMillis: Math.max(60000, nextBounds.triggerMs - nowMs),
    source: bedtimeInfo.source,
    shouldTriggerNow: false
  };
}

function validateWindDownDeliveryWeb({
  nowMs,
  scheduledForMillis,
  windowStartMillis,
  windowEndMillis,
  enabled,
  quietMode,
  hasPermission,
  loggedTonight,
  lastSentCycleKey,
  currentCycleKey
}) {
  if (!enabled || quietMode || !hasPermission) return "skip_disabled";
  if (loggedTonight) return "skip_logged_tonight";
  if (lastSentCycleKey && lastSentCycleKey === currentCycleKey) return "skip_already_sent";
  if (scheduledForMillis > 0) {
    if (nowMs - scheduledForMillis > WIND_DOWN_MAX_STALENESS_MS) return "skip_stale_delayed";
    if (scheduledForMillis - nowMs > WIND_DOWN_EARLY_TOLERANCE_MS) return "skip_too_early";
  }
  if (nowMs < windowStartMillis || nowMs > windowEndMillis) return "skip_outside_window";
  return "send";
}

function getWebNotificationPermission() {
  try {
    return typeof Notification !== "undefined" ? Notification.permission : "unsupported";
  } catch {
    return "unsupported";
  }
}

const _lastWebNotifByTag = new Map();

function webNotifStorageKey(kind, uid) {
  const safeUid = String(uid || "anon").replace(/[^a-zA-Z0-9_-]/g, "_").slice(0, 64);
  return `amor_web_last_notified_${kind}_${safeUid}`;
}

function readLastNotifiedWebId(kind, uid) {
  try {
    return localStorage.getItem(webNotifStorageKey(kind, uid)) || "";
  } catch {
    return "";
  }
}

function writeLastNotifiedWebId(kind, uid, value) {
  try {
    const key = webNotifStorageKey(kind, uid);
    if (value) {
      localStorage.setItem(key, String(value));
    } else {
      localStorage.removeItem(key);
    }
  } catch {
    // ignore storage quota / private mode
  }
}

async function showWebEventNotification({
  title,
  body,
  tag = "amor-diario-event",
  tab = "chat",
  forceWhenVisible = false
}) {
  if (!state.prefs?.webNotificationsEnabled) return false;
  if (getWebNotificationPermission() !== "granted") return false;
  const hidden = typeof document !== "undefined" ? Boolean(document.hidden) : false;
  if (!hidden && !forceWhenVisible && state.tab === tab) return false;
  const now = Date.now();
  const prevTs = _lastWebNotifByTag.get(tag) || 0;
  if (now - prevTs < 3500) return false;
  _lastWebNotifByTag.set(tag, now);

  const safeTitle = String(title || "Amor Diario 💌").slice(0, 80);
  const safeBody = String(body || "Tienes una novedad de tu pareja.").slice(0, 220);
  const options = {
    body: safeBody,
    tag: String(tag).slice(0, 64),
    renotify: true,
    icon: "./icons/icon-192.png?v=9.5.5-ios",
    badge: "./icons/icon-192.png?v=9.5.5-ios",
    silent: Boolean(state.themePrefs?.quietModeEnabled || isAudioMuted()),
    data: { url: "./", tab }
  };
  try {
    if ("serviceWorker" in navigator) {
      const reg = await navigator.serviceWorker.getRegistration();
      if (reg && typeof reg.showNotification === "function") {
        await reg.showNotification(safeTitle, options);
        return true;
      }
    }
    if (typeof Notification !== "undefined" && Notification.permission === "granted") {
      const n = new Notification(safeTitle, options);
      n.onclick = () => {
        try { window.focus(); } catch {}
        if (tab) setTab(tab);
        try { n.close(); } catch {}
      };
      return true;
    }
  } catch {
    // Non-blocking: ignore browser notification denials or platform limits
  }
  return false;
}

if ("serviceWorker" in navigator) {
  navigator.serviceWorker.addEventListener("message", (event) => {
    const data = event?.data;
    if (data && data.type === "AMOR_NAV_TAB" && typeof data.tab === "string") {
      const allowed = new Set(["home", "moments", "games", "couple", "chat", "settings"]);
      if (data.tab === "tree") setTab("home");
      else if (allowed.has(data.tab)) setTab(data.tab);
    }
  });
}

async function showWindDownNotificationWeb(plan) {
  const title = state.lang === "en" ? "Time to wind down 🌙" : "Hora de bajar el ritmo 🌙";
  const body = state.lang === "en"
    ? `Your usual rest window starts around ${plan.bedtimeLabel}. Unplug for a few minutes and enjoy a calm night.`
    : `Tu descanso habitual inicia cerca de las ${plan.bedtimeLabel}. Desconéctense unos minutos y preparen una noche tranquila.`;
  const options = {
    body,
    tag: plan.tag,
    renotify: false,
    icon: "./icons/icon-192.png?v=9.5.5-ios",
    badge: "./icons/icon-192.png?v=9.5.5-ios",
    silent: Boolean(state.themePrefs?.quietModeEnabled || isAudioMuted()),
    data: { url: "./", cycleDayKey: plan.cycleDayKey }
  };
  try {
    if ("serviceWorker" in navigator) {
      const reg = await navigator.serviceWorker.getRegistration();
      if (reg && typeof reg.showNotification === "function") {
        await reg.showNotification(title, options);
        return true;
      }
    }
    if (typeof Notification !== "undefined" && Notification.permission === "granted") {
      new Notification(title, options);
      return true;
    }
  } catch {
    // ignore browser notification errors
  }
  return false;
}

async function runWindDownCheckWeb() {
  const nowMs = Date.now();
  const enabled = Boolean(state.prefs?.nightReminderEnabled);
  const quietMode = Boolean(state.themePrefs?.quietModeEnabled);
  const hasPermission = getWebNotificationPermission() === "granted";
  const myUid = state.user?.uid || "";
  const stored = loadWindDownStateWeb();
  const habitual = computeHabitualBedtimeWeb(nowMs, state.sleepLogs, loadActivityHistoryWeb(), myUid);
  const curCycle = computeNightCycleDayKeyWeb(nowMs);
  const loggedTonight = isLoggedTonightWeb(nowMs, state.sleepLogs, myUid);
  const curPlan = planNextWindDownWeb(nowMs, habitual, "", false);
  const effectiveScheduledMs = (stored.scheduledCycleKey === curCycle && stored.scheduledForMillis > 0)
    ? stored.scheduledForMillis
    : curPlan.triggerAtMillis;

  const decision = validateWindDownDeliveryWeb({
    nowMs,
    scheduledForMillis: effectiveScheduledMs,
    windowStartMillis: curPlan.windowStartMillis,
    windowEndMillis: curPlan.windowEndMillis,
    enabled,
    quietMode,
    hasPermission,
    loggedTonight,
    lastSentCycleKey: stored.lastSentCycleKey,
    currentCycleKey: curCycle
  });

  if (decision === "send") {
    const shown = await showWindDownNotificationWeb(curPlan);
    if (shown) {
      saveWindDownStateWeb({
        ...stored,
        lastSentCycleKey: curCycle
      });
    }
  }
  // Always reschedule next adaptive check (even when stale/delayed delivery was discarded)
  scheduleNextWindDownCheckWeb();
}

function scheduleNextWindDownCheckWeb() {
  if (windDownTimerId) {
    clearTimeout(windDownTimerId);
    windDownTimerId = null;
  }
  if (!state.prefs?.nightReminderEnabled) return;
  const nowMs = Date.now();
  const myUid = state.user?.uid || "";
  const stored = loadWindDownStateWeb();
  const habitual = computeHabitualBedtimeWeb(nowMs, state.sleepLogs, loadActivityHistoryWeb(), myUid);
  const loggedTonight = isLoggedTonightWeb(nowMs, state.sleepLogs, myUid);
  const plan = planNextWindDownWeb(nowMs, habitual, stored.lastSentCycleKey, loggedTonight);

  saveWindDownStateWeb({
    lastSentCycleKey: stored.lastSentCycleKey,
    scheduledCycleKey: plan.cycleDayKey,
    scheduledForMillis: plan.triggerAtMillis
  });

  const waitMs = Math.min(WIND_DOWN_MAX_TIMER_CHUNK_MS, Math.max(5000, plan.delayMillis));
  windDownTimerId = setTimeout(() => {
    runWindDownCheckWeb().catch(() => {
      scheduleNextWindDownCheckWeb();
    });
  }, waitMs);
}

// ---------------------------------------------------------------------------
// Custom Daily Message & Anniversary Reminders (local-only, mirrors Android)
// ---------------------------------------------------------------------------
const CUSTOM_REMINDERS_KEY = "amor_diario_custom_reminders_v1";
const CUSTOM_REMINDERS_MAX_CHUNK_MS = 30 * 60 * 1000;
let customRemindersTimerId = null;

function defaultCustomRemindersWeb() {
  return {
    dailyEnabled: false,
    dailyHour: 9,
    dailyMinute: 0,
    dailyTitle: "",
    dailyMessage: "",
    dailyLastSentDayKey: "",
    anniversaryEnabled: true,
    anniversaryDaysBefore: 7,
    anniversaryHour: 9,
    anniversaryMinute: 0,
    anniversaryMessage: "",
    anniversaryLastSentKey: ""
  };
}

function loadCustomRemindersWeb() {
  const base = defaultCustomRemindersWeb();
  try {
    const raw = localStorage.getItem(CUSTOM_REMINDERS_KEY);
    if (!raw) return base;
    const p = JSON.parse(raw);
    return {
      dailyEnabled: Boolean(p.dailyEnabled),
      dailyHour: Math.max(0, Math.min(23, Number(p.dailyHour ?? 9) || 0)),
      dailyMinute: Math.max(0, Math.min(59, Number(p.dailyMinute ?? 0) || 0)),
      dailyTitle: String(p.dailyTitle || "").slice(0, 80),
      dailyMessage: String(p.dailyMessage || "").slice(0, 240),
      dailyLastSentDayKey: String(p.dailyLastSentDayKey || ""),
      anniversaryEnabled: p.anniversaryEnabled !== false,
      anniversaryDaysBefore: Math.max(0, Math.min(30, Number(p.anniversaryDaysBefore ?? 7) || 0)),
      anniversaryHour: Math.max(0, Math.min(23, Number(p.anniversaryHour ?? 9) || 0)),
      anniversaryMinute: Math.max(0, Math.min(59, Number(p.anniversaryMinute ?? 0) || 0)),
      anniversaryMessage: String(p.anniversaryMessage || "").slice(0, 240),
      anniversaryLastSentKey: String(p.anniversaryLastSentKey || "")
    };
  } catch {
    return base;
  }
}

function saveCustomRemindersWeb(cfg) {
  try {
    localStorage.setItem(CUSTOM_REMINDERS_KEY, JSON.stringify(cfg));
  } catch {
    // ignore quota errors
  }
}

function formatReminderClockWeb(hour, minute) {
  const h = String(Math.max(0, Math.min(23, Number(hour) || 0))).padStart(2, "0");
  const m = String(Math.max(0, Math.min(59, Number(minute) || 0))).padStart(2, "0");
  return `${h}:${m}`;
}

function todayLocalDayKeyWeb(nowMs = Date.now()) {
  const d = new Date(nowMs);
  return `${d.getFullYear()}-${String(d.getMonth() + 1).padStart(2, "0")}-${String(d.getDate()).padStart(2, "0")}`;
}

function formatReminderTemplateWeb(template, { partnerName, daysTogether, daysRemaining = 0, upcomingYears = 1 }) {
  const safeName = String(partnerName || "").trim() || "mi amor";
  const safeDays = Math.max(1, Number(daysTogether) || 1);
  let out = String(template || "")
    .replace(/\{nombre\}/gi, safeName)
    .replace(/\{dias\}/gi, String(safeDays))
    .replace(/\{faltan\}/gi, String(Math.max(0, Number(daysRemaining) || 0)))
    .replace(/\{a[ñn]os\}/gi, String(Math.max(1, Number(upcomingYears) || 1)));
  if (safeDays === 1) {
    out = out.replace(/\b1\s+d[ií]as\b/gi, "1 día");
  }
  return out;
}

function computeAnniversaryCountdownWeb(anniversaryMillis, nowMs = Date.now()) {
  const annivMs = Number(anniversaryMillis || 0);
  if (!Number.isFinite(annivMs) || annivMs <= 0) return null;
  const start = new Date(annivMs);
  const now = new Date(nowMs);
  const todayUtc = Date.UTC(now.getFullYear(), now.getMonth(), now.getDate());
  const startUtc = Date.UTC(start.getFullYear(), start.getMonth(), start.getDate());
  const DAY = 86400000;
  const daysTogether = Math.max(1, Math.floor((todayUtc - startUtc) / DAY) + 1);
  if (startUtc > todayUtc) {
    const daysRemaining = Math.max(0, Math.round((startUtc - todayUtc) / DAY));
    return { daysTogether: 1, daysRemaining, upcomingYearNumber: 1, isToday: false };
  }
  const occUtc = (year) => {
    const maxDay = new Date(Date.UTC(year, start.getMonth() + 1, 0)).getUTCDate();
    return Date.UTC(year, start.getMonth(), Math.min(start.getDate(), maxDay));
  };
  let nextYear = now.getFullYear();
  let nextUtc = occUtc(nextYear);
  if (nextUtc < todayUtc) {
    nextYear += 1;
    nextUtc = occUtc(nextYear);
  }
  const daysRemaining = Math.max(0, Math.round((nextUtc - todayUtc) / DAY));
  return {
    daysTogether,
    daysRemaining,
    upcomingYearNumber: Math.max(1, nextYear - start.getFullYear()),
    isToday: daysRemaining === 0
  };
}

function getReminderPartnerNameWeb() {
  return String(
    state.profile?.girlfriendNickname ||
    state.profile?.girlfriendName ||
    state.members?.find((m) => m.userId && m.userId !== state.user?.uid)?.displayName ||
    "mi amor"
  ).trim();
}

function buildDailyReminderPayloadWeb(cfg, nowMs = Date.now()) {
  const annivInfo = computeAnniversaryCountdownWeb(state.profile?.anniversaryMillis || 0, nowMs);
  const daysTogether = annivInfo?.daysTogether || 1;
  const partnerName = getReminderPartnerNameWeb();
  const titleRaw = String(cfg.dailyTitle || "").trim() || "💌 Mensaje diario · Amor Diario";
  const bodyRaw = String(cfg.dailyMessage || "").trim() || "Un detalle bonito para ti hoy, {nombre}. ¡Ya van {dias} días juntos! 💖";
  return {
    title: formatReminderTemplateWeb(titleRaw, { partnerName, daysTogether }).slice(0, 80),
    body: formatReminderTemplateWeb(bodyRaw, { partnerName, daysTogether }).slice(0, 240)
  };
}

function buildAnniversaryReminderPayloadWeb(cfg, nowMs = Date.now(), forcePreview = false) {
  const annivInfo = computeAnniversaryCountdownWeb(state.profile?.anniversaryMillis || 0, nowMs);
  if (!annivInfo && !forcePreview) return null;
  const daysLeft = annivInfo ? annivInfo.daysRemaining : cfg.anniversaryDaysBefore;
  const upcomingYears = annivInfo ? annivInfo.upcomingYearNumber : 1;
  const isToday = annivInfo ? annivInfo.isToday : daysLeft === 0;
  const daysTogether = annivInfo ? annivInfo.daysTogether : 1;
  const shouldFire = forcePreview || isToday || (cfg.anniversaryDaysBefore > 0 && daysLeft === cfg.anniversaryDaysBefore);
  if (!shouldFire) return null;

  const partnerName = getReminderPartnerNameWeb();
  const title = isToday
    ? `🎉 ¡Feliz aniversario #${upcomingYears}!`
    : daysLeft === 1
      ? `💍 ¡Mañana es su aniversario #${upcomingYears}!`
      : `💍 Faltan ${daysLeft} días para su aniversario`;
  const defaultBody = isToday
    ? "¡Hoy celebran {años} año(s) y {dias} días juntos, {nombre}! 💖"
    : daysLeft === 1
      ? "Mañana cumplen {años} año(s) juntos. Prepara un detalle especial para {nombre}."
      : "En {faltan} días cumplen {años} año(s) juntos con {nombre}. ¡Un recuerdo inolvidable se acerca!";
  const bodyRaw = String(cfg.anniversaryMessage || "").trim() || defaultBody;
  return {
    title,
    body: formatReminderTemplateWeb(bodyRaw, { partnerName, daysTogether, daysRemaining: daysLeft, upcomingYears }).slice(0, 240),
    key: `${todayLocalDayKeyWeb(nowMs)}:${daysLeft}`
  };
}

async function showCustomReminderNotificationWeb({ title, body, tag }) {
  if (!state.prefs?.webNotificationsEnabled) {
    showToast(title);
    return false;
  }
  const shown = await showWebEventNotification({
    title,
    body,
    tag,
    tab: "home"
  });
  if (!shown) {
    showToast(`${title}: ${body}`);
  }
  return shown;
}

async function runCustomRemindersCheckWeb() {
  const cfg = loadCustomRemindersWeb();
  const now = new Date();
  const nowMs = now.getTime();
  const nowMinutes = now.getHours() * 60 + now.getMinutes();
  const today = todayLocalDayKeyWeb(nowMs);
  let changed = false;

  if (state.prefs?.webNotificationsEnabled && !state.themePrefs?.quietModeEnabled && getWebNotificationPermission() === "granted") {
    const dailyTarget = cfg.dailyHour * 60 + cfg.dailyMinute;
    if (cfg.dailyEnabled && cfg.dailyLastSentDayKey !== today && nowMinutes >= dailyTarget && nowMinutes <= dailyTarget + 180) {
      const p = buildDailyReminderPayloadWeb(cfg, nowMs);
      const shown = await showCustomReminderNotificationWeb({ ...p, tag: `amor-daily-${today}` });
      if (shown) {
        cfg.dailyLastSentDayKey = today;
        changed = true;
      }
    }

    const annivTarget = cfg.anniversaryHour * 60 + cfg.anniversaryMinute;
    if (cfg.anniversaryEnabled && nowMinutes >= annivTarget && nowMinutes <= annivTarget + 180) {
      const p = buildAnniversaryReminderPayloadWeb(cfg, nowMs, false);
      if (p && cfg.anniversaryLastSentKey !== p.key) {
        const shown = await showCustomReminderNotificationWeb({ ...p, tag: `amor-anniv-${p.key}` });
        if (shown) {
          cfg.anniversaryLastSentKey = p.key;
          changed = true;
        }
      }
    }
  }

  if (changed) saveCustomRemindersWeb(cfg);
  scheduleCustomRemindersWeb();
}

function scheduleCustomRemindersWeb() {
  if (customRemindersTimerId) {
    clearTimeout(customRemindersTimerId);
    customRemindersTimerId = null;
  }
  const cfg = loadCustomRemindersWeb();
  if (!cfg.dailyEnabled && !cfg.anniversaryEnabled) return;
  const now = new Date();
  const nextTriggerMs = (hour, minute) => {
    const d = new Date(now.getFullYear(), now.getMonth(), now.getDate(), hour, minute, 0, 0);
    if (d.getTime() <= now.getTime() + 2000) {
      d.setDate(d.getDate() + 1);
    }
    return d.getTime() - now.getTime();
  };
  const delays = [];
  if (cfg.dailyEnabled) delays.push(nextTriggerMs(cfg.dailyHour, cfg.dailyMinute));
  if (cfg.anniversaryEnabled) delays.push(nextTriggerMs(cfg.anniversaryHour, cfg.anniversaryMinute));
  const waitMs = Math.min(CUSTOM_REMINDERS_MAX_CHUNK_MS, Math.max(5000, Math.min(...delays)));
  customRemindersTimerId = setTimeout(() => {
    runCustomRemindersCheckWeb().catch(() => scheduleCustomRemindersWeb());
  }, waitMs);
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

function loadCachedPartnerAvatar() {
  try {
    const raw = localStorage.getItem(PARTNER_AVATAR_CACHE_KEY);
    if (!raw) return null;
    const parsed = JSON.parse(raw);
    if (parsed && (parsed.avatarBase64 || parsed.photoUrl)) return parsed;
  } catch {
    // ignore
  }
  return null;
}

function saveCachedPartnerAvatar(member) {
  if (!member) return;
  const avatarBase64 = member.avatarBase64 ? sanitizeBase64(member.avatarBase64).slice(0, 120000) : null;
  const photoUrl = typeof member.photoUrl === "string" && /^https?:\/\//i.test(member.photoUrl)
    ? member.photoUrl.trim().slice(0, 500)
    : null;
  if (!avatarBase64 && !photoUrl) return;
  try {
    localStorage.setItem(PARTNER_AVATAR_CACHE_KEY, JSON.stringify({
      avatarBase64,
      photoUrl,
      name: String(member.displayName || "").slice(0, 60),
      savedAt: Date.now()
    }));
  } catch {
    // ignore quota errors
  }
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
      recipes: state.recipes,
      wishlist: state.wishlist,
      sleepLogs: state.sleepLogs.slice(-60),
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
      }
    ],
    blindQuestions: [],
    messages: [
      {
        id: "chat_demo_1",
        coupleId: "preview",
        senderUid: "local_partner",
        senderName: "Tu pareja",
        messageText: "¡Hola! Cuando conectes tu @usuario o UID en Ajustes aquí aparecerán nuestros mensajes reales.",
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
  themePrefs: loadThemePrefs(),
  themeFilter: null,
  lastAppliedThemeSyncMs: (() => {
    try { return Number(localStorage.getItem("amor_diario_theme_sync_ms") || 0) || 0; } catch { return 0; }
  })(),
  moodNoteDraft: "",
  moodNoteDirty: false,
  online: navigator.onLine,
  firebaseSource: "resolving",
  firebaseConfig: { ...DEFAULT_FIREBASE_CONFIG },
  firebaseCfgDraft: null,
  fb: null, // { app, auth, db, fsMod, authMod }
  user: null,
  profile: cached?.profile || null,
  couple: cached?.couple || null,
  members: seed.members || [],
  memories: seed.memories || [],
  blindQuestions: seed.blindQuestions || [],
  messages: seed.messages || [],
  recipes: Array.isArray(cached?.recipes) ? cached.recipes : [],
  wishlist: Array.isArray(cached?.wishlist) ? cached.wishlist : [],
  sleepLogs: Array.isArray(cached?.sleepLogs) ? cached.sleepLogs : [],
  coupleSubs: [],
  coupleSubRoomId: "",
  coupleTabState: createInitialCoupleState(),
  treeDraft: null,
  archiveExpanded: false,
  selectedDecQ: getTodayDecQuestionId(),
  modal: null, // { type: 'send_gift'|'open_gift'|'new_capsule'|'view_capsule', payload }
  giftAnimPhase: "idle", // idle | shaking | revealed
  installPromptEvent: null,
  toastTimer: null,
  unsubs: [],
  userUnsubs: [],
  reqUnsubs: [],
  activeCoupleSubId: "",
  coupleSyncConfirmed: false,
  lastSyncAtMs: 0,
  clearingCoupleId: "",
  clearedInvalidIds: new Set(),
  serverOffsetMs: 0,
  syncError: null, // { code, message, area }
  authResolved: false,
  pairing: {
    usernameInput: "",
    usernameDirty: false,
    displayNameInput: "",
    displayNameDirty: false,
    searchInput: "",
    relationshipMode: "distance", // "distance" | "nearby"
    availability: null, // { kind: 'ok'|'err'|'info', text: string }
    searchStatus: null, // { kind: 'ok'|'err'|'info', text: string }
    searchResult: null, // { ownerUid, handle, handleKey, displayName }
    unlinkedNotice: "",
    busy: false,
    unlinkBusy: false,
    incomingRequests: [],
    outgoingRequests: [],
    completingIds: new Set()
  },
  chat: {
    draft: "",
    replyingTo: null,
    activeReactionPickerId: null,
    showBubbleAvatars: true,
    showHeaderMenu: false,
    showEmojiPicker: false,
    isRecording: false,
    recordingSec: 0,
    playingMessageId: null,
    voiceError: "",
    unreadWhileScrolledUp: 0,
    isNearBottom: true,
    lastScrollTop: 0,
    lastActionSentBySelf: false,
    initialScrollDone: false,
    prevMessageCount: 0,
    lastTypingWriteMs: 0,
    typingIdleTimerId: null,
    lastReadSentMs: 0,
    isSendCooldown: false,
    enteringMsgIds: new Set(),
    enteringMsgMap: new Map(),
    recentLocalSentKeys: [],
    highlightMsgId: "",
    presenceTimerId: null,
    showBgPicker: false,
    bgUploading: false,
    bgError: "",
    bgFailedKey: "",
    bgState: null
  },
  gps: {
    loading: false,
    error: "",
    accuracy: null,
    lastAtMs: 0
  },
  games: createInitialGamesState(),
  localWeekly3DScores: loadLocalWeekly3DScores()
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
    if (mem.id === TREE_DOC_ID || mem.category === TREE_CATEGORY || mem.category === CHAT_EDIT_CATEGORY || mem.category === CHAT_BG_CATEGORY || (typeof mem.category === "string" && mem.category.startsWith("turngame_"))) continue;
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
// Snowfall and seasonal overlays retired
const snowController = {
  sync() {}
};

const seasonalController = {
  getActiveMode: () => null,
  sync() {}
};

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
    const linked = Boolean(typeof getPartnerMember === "function" && getPartnerMember());
    return {
      code,
      area,
      message: linked
        ? `No tienes permisos para acceder a ${area} en este momento. Tu pareja sigue vinculada 2/2; intenta de nuevo en unos segundos.`
        : `Permiso denegado en ${area}. Verifica que tu cuenta pertenezca al mismo Couple ID y que estés autenticado con Google.`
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
  if (code === "auth/popup-blocked") {
    return {
      code,
      area,
      message: "El navegador bloqueó la ventana de Google. Se usará redirección automática."
    };
  }
  if (code === "auth/popup-closed-by-user" || code === "auth/cancelled-popup-request") {
    return {
      code,
      area,
      message: "Se cerró la ventana de inicio de sesión antes de completar el acceso."
    };
  }
  if (code === "auth/unauthorized-domain") {
    const host = globalThis.location?.hostname || "este dominio";
    return {
      code,
      area,
      message: `El dominio "${host}" no está autorizado. Agrégalo en Firebase Console → Authentication → Settings → Authorized domains.`
    };
  }
  if (code === "auth/invalid-api-key") {
    return {
      code,
      area,
      message: "La Web API Key de Firebase no es válida. Verifícala en Ajustes o en firebase-config.js."
    };
  }
  if (code === "auth/operation-not-allowed") {
    return {
      code,
      area,
      message: "El proveedor de Google está deshabilitado en Firebase Authentication → Sign-in method."
    };
  }
  if (code === "auth/network-request-failed") {
    return {
      code,
      area,
      message: "Sin conexión para autenticar con Google. Verifica tu red e intenta de nuevo."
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
  if (state.firebaseSource === "resolving" || (!state.authResolved && !state.fb && state.firebaseSource !== "unconfigured")) {
    return "connecting";
  }
  if (state.firebaseSource === "unconfigured") return "no_config";
  if (!state.fb) return "error";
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

function isIosDeviceWeb() {
  const ua = navigator.userAgent || "";
  return /iPad|iPhone|iPod/.test(ua) || (navigator.platform === "MacIntel" && navigator.maxTouchPoints > 1);
}

function isStandaloneWebApp() {
  return window.navigator.standalone === true || Boolean(window.matchMedia?.("(display-mode: standalone)")?.matches);
}

function needsIosAddToHomeScreenForPush() {
  return isIosDeviceWeb() && !isStandaloneWebApp();
}

const IOS_A2HS_DISMISSED_KEY = "amor_ios_a2hs_dismissed_v1";

function isIosA2hsBannerDismissed() {
  try {
    return localStorage.getItem(IOS_A2HS_DISMISSED_KEY) === "1";
  } catch {
    return false;
  }
}

function dismissIosA2hsBanner() {
  try {
    localStorage.setItem(IOS_A2HS_DISMISSED_KEY, "1");
  } catch { /* ignore */ }
  render();
}

function renderIosA2hsHomeBanner() {
  if (!needsIosAddToHomeScreenForPush() || isIosA2hsBannerDismissed()) return null;
  const isEn = state.lang === "en";
  return el("section", {
    class: "card ios-a2hs-banner",
    role: "note",
    "data-testid": "ios_a2hs_home_banner"
  }, [
    el("div", { class: "ios-a2hs-banner-copy" }, [
      el("div", {
        class: "ios-a2hs-banner-title",
        text: isEn ? "📲 Install Amor Diario on your iPhone" : "📲 Instala Amor Diario en tu iPhone"
      }),
      el("div", {
        class: "ios-a2hs-banner-sub",
        text: isEn
          ? "Tap Share → «Add to Home Screen» to enable push alerts and full-screen view."
          : "Toca Compartir → «Agregar a Inicio» para activar notificaciones push y pantalla completa."
      })
    ]),
    el("div", { class: "ios-a2hs-banner-actions" }, [
      el("button", {
        type: "button",
        class: "btn btn-soft btn-sm ios-a2hs-cta",
        "data-testid": "ios_a2hs_view_steps_btn",
        text: isEn ? "Steps" : "Ver pasos",
        onclick: () => {
          state.settingsCategory = "sonido";
          setTab("settings");
        }
      }),
      el("button", {
        type: "button",
        class: "ios-a2hs-dismiss",
        "aria-label": isEn ? "Dismiss install banner" : "Ocultar aviso de instalación",
        "data-testid": "ios_a2hs_dismiss_btn",
        text: "✕",
        onclick: dismissIosA2hsBanner
      })
    ])
  ]);
}

async function initFirebaseIfConfigured() {
  const { config, source } = await resolveFirebaseConfig();
  state.firebaseConfig = config;
  state.firebaseSource = source;
  state.syncError = null;
  if (source === "unconfigured") {
    state.fb = null;
    state.user = null;
    state.authResolved = true;
    render();
    return;
  }

  try {
    const [appMod, authMod, fsMod] = await Promise.all([
      import("https://www.gstatic.com/firebasejs/11.1.0/firebase-app.js"),
      import("https://www.gstatic.com/firebasejs/11.1.0/firebase-auth.js"),
      import("https://www.gstatic.com/firebasejs/11.1.0/firebase-firestore.js")
    ]);

    const appName = "amor-diario-web";
    const existing = appMod.getApps().find((a) => a.name === appName);
    let app = existing;
    if (existing) {
      const prev = existing.options || {};
      const changed =
        prev.apiKey !== config.apiKey ||
        prev.authDomain !== config.authDomain ||
        prev.projectId !== config.projectId ||
        prev.appId !== config.appId;
      if (changed) {
        detachListeners();
        try { await appMod.deleteApp(existing); } catch { /* ignore */ }
        app = appMod.initializeApp(config, appName);
      }
    } else {
      app = appMod.initializeApp(config, appName);
    }

    const auth = authMod.getAuth(app);
    try {
      await authMod.setPersistence(auth, authMod.browserLocalPersistence);
    } catch {
      // Some private browsing modes restrict persistence
    }
    const db = fsMod.getFirestore(app, FIRESTORE_DB_ID);
    state.fb = { app, auth, db, authMod, fsMod, appMod };

    // Handle Google redirect sign-in result (fallback when popups are blocked or iPhone PWA)
    try {
      await authMod.getRedirectResult(auth);
    } catch (redirectErr) {
      console.warn("Redirect sign-in error:", redirectErr);
      if (redirectErr?.code !== "auth/popup-closed-by-user") {
        state.syncError = describeFirebaseError(redirectErr, "auth");
      }
    }

    if (typeof state.authUnsub === "function") {
      try { state.authUnsub(); } catch { /* ignore */ }
    }
    state.authUnsub = authMod.onAuthStateChanged(auth, async (user) => {
      detachListeners();
      state.user = user || null;
      state.authResolved = true;
      state.syncError = null;
      state.coupleSyncConfirmed = false;
      state.lastSyncAtMs = 0;
      state.activeCoupleSubId = "";
      if (!user) {
        state.pairing.incomingRequests = [];
        state.pairing.outgoingRequests = [];
        state.pairing.searchResult = null;
        state.pairing.availability = null;
        state.pairing.searchStatus = null;
        render();
        return;
      }
      await loadUserProfileAndSubscribe(user);
    });
  } catch (err) {
    console.warn("Firebase init error:", err);
    state.fb = null;
    state.syncError = describeFirebaseError(err, "init");
    state.authResolved = true;
    render();
  }
}

function detachCoupleTabListeners() {
  stopCoupleRuntime();
  while (state.coupleSubs.length) {
    const fn = state.coupleSubs.pop();
    try { fn(); } catch { /* ignore */ }
  }
  state.coupleSubRoomId = "";
}

function attachCoupleTabListeners() {
  if (!state.fb || !state.user || !state.profile?.coupleId) return;
  const docId = resolveCoupleDocId(state.profile.coupleId);
  if (!docId) return;
  if (state.coupleSubRoomId === docId && state.coupleSubs.length > 0) return;

  detachCoupleTabListeners();
  state.coupleSubRoomId = docId;

  const { db, fsMod } = state.fb;
  const uid = state.user.uid;
  const onErr = (area) => (err) => {
    console.warn(`Firestore listener error (${area}):`, err);
    state.syncError = describeFirebaseError(err, area);
    render();
  };

  const recipesQ = fsMod.query(
    fsMod.collection(db, "couples", docId, "recipes"),
    fsMod.where("memberUids", "array-contains", uid)
  );
  state.coupleSubs.push(fsMod.onSnapshot(recipesQ, (snap) => {
    state.recipes = snap.docs
      .map((d) => ({
        id: d.id,
        ...d.data(),
        createdAtMs: tsToMillis(d.data().createdAt) || 0,
        updatedAtMs: tsToMillis(d.data().updatedAt) || 0
      }))
      .sort((a, b) => b.createdAtMs - a.createdAtMs);
    persistCache();
    render();
  }, onErr("recipes")));

  const wishQ = fsMod.query(
    fsMod.collection(db, "couples", docId, "wishlist"),
    fsMod.where("memberUids", "array-contains", uid)
  );
  state.coupleSubs.push(fsMod.onSnapshot(wishQ, (snap) => {
    state.wishlist = snap.docs
      .map((d) => ({
        id: d.id,
        ...d.data(),
        createdAtMs: tsToMillis(d.data().createdAt) || 0,
        updatedAtMs: tsToMillis(d.data().updatedAt) || 0
      }))
      .sort((a, b) => b.createdAtMs - a.createdAtMs);
    persistCache();
    render();
  }, onErr("wishlist")));

  const sleepQ = fsMod.query(
    fsMod.collection(db, "couples", docId, "sleepLogs"),
    fsMod.where("memberUids", "array-contains", uid)
  );
  state.coupleSubs.push(fsMod.onSnapshot(sleepQ, (snap) => {
    state.sleepLogs = snap.docs
      .map((d) => {
        const data = d.data() || {};
        return {
          id: d.id,
          ...data,
          loggedAtMillis: Number(data.loggedAtMillis || tsToMillis(data.createdAt) || 0),
          createdAtMs: tsToMillis(data.createdAt) || 0
        };
      })
      .sort((a, b) => (b.loggedAtMillis || 0) - (a.loggedAtMillis || 0));
    persistCache();
    scheduleNextWindDownCheckWeb();
    render();
  }, onErr("sleepLogs")));
}

function detachCoupleListeners() {
  detachCoupleTabListeners();
  while (state.unsubs.length) {
    const fn = state.unsubs.pop();
    try { fn(); } catch { /* ignore */ }
  }
  state.activeCoupleSubId = "";
}

function detachListeners() {
  detachCoupleListeners();
  while (state.userUnsubs.length) {
    const fn = state.userUnsubs.pop();
    try { fn(); } catch { /* ignore */ }
  }
  while (state.reqUnsubs.length) {
    const fn = state.reqUnsubs.pop();
    try { fn(); } catch { /* ignore */ }
  }
}

// ---------------------------------------------------------------------------
// Couple ID normalization (.trim().toLowerCase()) & safe room ID helper
// ---------------------------------------------------------------------------
function normalizeCoupleId(raw) {
  return String(raw || "").trim().toLowerCase().slice(0, 128);
}

// Preserve uppercase ONLY for legacy Android-generated PAREJA-*/AMOR-* rooms already stored in Firestore
function resolveCoupleDocId(raw) {
  const trimmed = String(raw || "").trim().slice(0, 128);
  if (!trimmed) return "";
  if (/^(PAREJA|AMOR)-[A-Z0-9]{6,}$/.test(trimmed)) return trimmed;
  return normalizeCoupleId(trimmed);
}

function isValidCoupleDocId(raw) {
  return /^[a-zA-Z0-9_-]{4,128}$/.test(String(raw || "").trim());
}

// ---------------------------------------------------------------------------
// Task 1: Android-compatible @usuario & Friendship Request Helpers
// ---------------------------------------------------------------------------
const USERNAME_VALID_RE = /^[a-z0-9._]+$/;

function stripDiacritics(raw) {
  return String(raw || "")
    .normalize("NFD")
    .replace(/[\u0300-\u036f]/g, "");
}

function normalizeUsername(raw) {
  return stripDiacritics(raw)
    .trim()
    .replace(/^[@\s]+/, "")
    .replace(/\s+/g, "")
    .toLowerCase();
}

function sanitizeUsernameInput(raw) {
  return stripDiacritics(raw)
    .replace(/^[@\s]+/, "")
    .replace(/\s+/g, "")
    .toLowerCase()
    .slice(0, 20);
}

function sanitizeUsernameFallback(raw) {
  return normalizeUsername(raw)
    .replace(/[^a-z0-9._]/g, "")
    .replace(/^\.+|\.+$/g, "")
    .slice(0, 20);
}

function isValidUsername(norm) {
  return norm.length >= 3 && norm.length <= 20 && norm !== "." && norm !== ".." && USERNAME_VALID_RE.test(norm);
}

function usernameValidationError(raw) {
  const norm = normalizeUsername(raw);
  if (!norm) return "Escribe un nombre de usuario (3 a 20 caracteres).";
  if (norm === "." || norm === "..") return "No puedes usar '.' ni '..' como @usuario.";
  if (!USERNAME_VALID_RE.test(norm)) return "Solo se permiten letras a-z, números 0-9, punto (.) y guion bajo (_).";
  if (norm.length < 3) return "Debe tener al menos 3 caracteres.";
  if (norm.length > 20) return "Máximo 20 caracteres permitidos.";
  return null;
}

function normalizeHandleKey(raw) {
  return stripDiacritics(raw)
    .trim()
    .replace(/^[@\s]+/, "")
    .replace(/\s+/g, "")
    .toLowerCase()
    .replace(/[^a-z0-9_]/g, "")
    .slice(0, 32);
}

function normalizeHandleForStorage(raw, fallbackUid = "") {
  const trimmed = String(raw || "").trim();
  if (/^uid:/i.test(trimmed)) {
    return `uid:${trimmed.slice(4).trim().slice(0, 28)}`;
  }
  const clean = sanitizeUsernameFallback(trimmed);
  if (isValidUsername(clean)) return clean;
  const legacy = normalizeHandleKey(trimmed);
  if (legacy.length >= 3) return legacy;
  return fallbackUid ? `uid:${String(fallbackUid).slice(0, 8)}` : "";
}

function formatHandleDisplay(raw) {
  const trimmed = String(raw || "").trim();
  if (!trimmed) return "";
  if (/^uid:/i.test(trimmed)) {
    return `uid:${trimmed.slice(4).trim().slice(0, 28)}`;
  }
  const clean = sanitizeUsernameFallback(trimmed);
  if (clean) return `@${clean}`;
  const legacy = normalizeHandleKey(trimmed);
  return legacy ? `@${legacy}` : "";
}

function generateInternalRoomId(uid) {
  const clean = String(uid || "").toUpperCase().replace(/[^A-Z0-9]/g, "").slice(0, 6).padEnd(6, "7");
  return `AMOR-${clean}`;
}

function randomHex(len) {
  const bytes = new Uint8Array(Math.ceil(len / 2));
  if (window.crypto?.getRandomValues) {
    window.crypto.getRandomValues(bytes);
  } else {
    for (let i = 0; i < bytes.length; i++) bytes[i] = Math.floor(Math.random() * 256);
  }
  return Array.from(bytes, (b) => b.toString(16).padStart(2, "0")).join("").slice(0, len);
}

function getResolvedDisplayName(user = state.user, profile = state.profile) {
  const typed = (state.pairing.displayNameInput || "").trim();
  if (typed) return typed.slice(0, 60);
  const fromProfile = (profile?.boyfriendName || "").trim();
  if (fromProfile && fromProfile !== "Tú") return fromProfile.slice(0, 60);
  const fromAuth = (user?.displayName || "").trim();
  if (fromAuth) return fromAuth.slice(0, 60);
  const emailPrefix = (user?.email || "").split("@")[0]?.trim();
  if (emailPrefix) return emailPrefix.slice(0, 60);
  return "Tú";
}

function getMyActiveNormalizedUsername(profile = state.profile) {
  const candidates = [profile?.username, profile?.usernameLower, profile?.handle, profile?.handleKey];
  for (const raw of candidates) {
    const norm = normalizeUsername(raw);
    if (isValidUsername(norm)) return norm;
  }
  const legacy = normalizeHandleKey(profile?.handleKey || "");
  return legacy.length >= 3 ? legacy : "";
}

function getMyActiveHandle(profile = state.profile) {
  const norm = getMyActiveNormalizedUsername(profile);
  if (norm) return `@${norm}`;
  return formatHandleDisplay(profile?.handle || "");
}

function subscribeFriendshipRequests(user) {
  if (!state.fb || !user) return;
  const { db, fsMod } = state.fb;
  const uid = user.uid;

  while (state.reqUnsubs.length) {
    const fn = state.reqUnsubs.pop();
    try { fn(); } catch { /* ignore */ }
  }

  const incomingQ = fsMod.query(
    fsMod.collection(db, "friendshipRequests"),
    fsMod.where("toUid", "==", uid)
  );
  let incomingReqSeeded = false;
  const knownIncomingReqIds = new Set();
  state.reqUnsubs.push(fsMod.onSnapshot(incomingQ, (snap) => {
    const list = snap.docs
      .map((d) => {
        const data = d.data();
        return {
          id: d.id,
          ...data,
          createdAtMs: tsToMillis(data.createdAt) || 0,
          updatedAtMs: tsToMillis(data.updatedAt) || 0
        };
      })
      .filter((r) => r.status === "pending")
      .sort((a, b) => b.createdAtMs - a.createdAtMs);
    if (!incomingReqSeeded) {
      incomingReqSeeded = true;
      for (const req of list) {
        if (req.id) knownIncomingReqIds.add(req.id);
      }
      if (list[0]?.id && !readLastNotifiedWebId("req", uid)) {
        writeLastNotifiedWebId("req", uid, list[0].id);
      }
    } else {
      const latestNew = list.find((req) => req.id && !knownIncomingReqIds.has(req.id));
      for (const req of list) {
        if (req.id) knownIncomingReqIds.add(req.id);
      }
      if (latestNew && latestNew.id !== readLastNotifiedWebId("req", uid)) {
        writeLastNotifiedWebId("req", uid, latestNew.id);
        const rawHandle = String(latestNew.fromHandle || latestNew.fromUsername || "").replace(/^@+/, "").trim();
        const fromLabel = latestNew.fromName
          ? (rawHandle ? `${latestNew.fromName} (@${rawHandle})` : latestNew.fromName)
          : (rawHandle ? `@${rawHandle}` : "Tu conexión");
        showWebEventNotification({
          title: state.lang === "en" ? "💞 New linking request" : "💞 Nueva solicitud de vinculación",
          body: state.lang === "en"
            ? `${fromLabel} wants to link with you in Amor Diario.`
            : `${fromLabel} quiere vincularse contigo en Amor Diario.`,
          tag: `pair-req-${latestNew.id}`,
          tab: "settings",
          forceWhenVisible: true
        });
      }
    }
    state.pairing.incomingRequests = list;
    render();
  }, (err) => {
    console.warn("Incoming friendshipRequests error:", err);
  }));

  const outgoingQ = fsMod.query(
    fsMod.collection(db, "friendshipRequests"),
    fsMod.where("fromUid", "==", uid)
  );
  state.reqUnsubs.push(fsMod.onSnapshot(outgoingQ, (snap) => {
    const list = snap.docs
      .map((d) => {
        const data = d.data();
        return {
          id: d.id,
          ...data,
          createdAtMs: tsToMillis(data.createdAt) || 0,
          updatedAtMs: tsToMillis(data.updatedAt) || 0
        };
      })
      .sort((a, b) => b.createdAtMs - a.createdAtMs);
    state.pairing.outgoingRequests = list;
    render();

    // Auto-complete accepted outgoing requests just like Android
    for (const req of list) {
      if (req.status === "accepted" && req.coupleId && !state.pairing.completingIds.has(req.id)) {
        completeAcceptedFriendshipRequest(req);
      }
    }
  }, (err) => {
    console.warn("Outgoing friendshipRequests error:", err);
  }));
}

async function checkUsernameAvailability(rawInput) {
  const errMsg = usernameValidationError(rawInput);
  if (errMsg) {
    state.pairing.availability = { kind: "err", text: errMsg };
    render();
    return;
  }
  if (!state.fb || !state.user) {
    state.pairing.availability = { kind: "err", text: t(state.lang, "pairNeedLogin") };
    render();
    return;
  }
  const normalized = normalizeUsername(rawInput);
  state.pairing.availability = { kind: "info", text: t(state.lang, "pairAvailChecking") };
  render();
  try {
    const { db, fsMod } = state.fb;
    const snap = await fsMod.getDoc(fsMod.doc(db, "usernames", normalized));
    if (!snap.exists()) {
      state.pairing.availability = { kind: "ok", text: t(state.lang, "pairAvailOk").replace("{u}", normalized) };
    } else if (snap.data()?.uid === state.user.uid) {
      state.pairing.availability = { kind: "info", text: t(state.lang, "pairAvailSame").replace("{u}", normalized) };
    } else {
      state.pairing.availability = { kind: "err", text: t(state.lang, "pairAvailTaken").replace("{u}", normalized) };
    }
  } catch (err) {
    console.warn("checkUsernameAvailability error:", err);
    state.pairing.availability = { kind: "err", text: describeFirebaseError(err, "usernames").message };
  }
  render();
}

async function saveUsernameAtomically(rawInput, rawDisplayName) {
  const errMsg = usernameValidationError(rawInput);
  if (errMsg) {
    state.pairing.availability = { kind: "err", text: errMsg };
    showToast(errMsg);
    render();
    return;
  }
  if (!state.fb || !state.user) {
    showToast(t(state.lang, "pairNeedLogin"));
    return;
  }
  const { db, fsMod } = state.fb;
  const uid = state.user.uid;
  const newUsername = normalizeUsername(rawInput);
  const newHandleStored = newUsername;
  const rawLegacy = normalizeHandleKey(newUsername);
  const newLegacyKey = rawLegacy.length >= 3 ? rawLegacy : "";
  const resolvedDisplayName = (String(rawDisplayName || "").trim() || getResolvedDisplayName()).slice(0, 60);

  state.pairing.busy = true;
  state.pairing.availability = { kind: "info", text: t(state.lang, "pairAvailChecking") };
  render();

  let oldLegacyKeyToRemove = "";
  try {
    const userRef = fsMod.doc(db, "users", uid);
    const newUsernameRef = fsMod.doc(db, "usernames", newUsername);

    await fsMod.runTransaction(db, async (tx) => {
      // 1. All reads MUST happen before any writes
      const userSnap = await tx.get(userRef);
      if (!userSnap.exists()) {
        throw new Error("Tu perfil aún no está listo. Intenta en unos segundos.");
      }
      const userData = userSnap.data() || {};
      const protectedNums = new Set(candidateNumericUids(uid));
      const oldCandidates = [
        normalizeUsername(userData.username || ""),
        normalizeUsername(userData.usernameLower || ""),
        normalizeUsername(userData.handle || ""),
        normalizeUsername(userData.handleKey || "")
      ].filter((c, i, arr) => isValidUsername(c) && c !== newUsername && !protectedNums.has(c) && arr.indexOf(c) === i);

      const oldHandleKey = String(userData.handleKey || "");
      if (oldHandleKey && oldHandleKey !== newLegacyKey && !protectedNums.has(oldHandleKey)) {
        oldLegacyKeyToRemove = oldHandleKey;
      }

      const targetSnap = await tx.get(newUsernameRef);
      const oldSnaps = [];
      for (const oldName of oldCandidates) {
        const oldRef = fsMod.doc(db, "usernames", oldName);
        const oldSnap = await tx.get(oldRef);
        oldSnaps.push({ oldRef, oldSnap });
      }

      // 2. Verify uniqueness
      if (targetSnap.exists() && targetSnap.data()?.uid !== uid) {
        throw new Error(t(state.lang, "pairAvailTaken").replace("{u}", newUsername));
      }

      // 3. Atomic writes matching LoveRepository.kt (clean lowercase without @)
      tx.set(newUsernameRef, {
        uid,
        username: newUsername,
        displayName: resolvedDisplayName,
        updatedAt: fsMod.serverTimestamp()
      });

      const userUpdates = {
        username: newUsername,
        usernameLower: newUsername,
        handle: newHandleStored,
        handleKey: newLegacyKey,
        updatedAt: fsMod.serverTimestamp()
      };
      if (resolvedDisplayName && resolvedDisplayName !== "Tú") {
        userUpdates.boyfriendName = resolvedDisplayName;
      }
      tx.set(userRef, userUpdates, { merge: true });

      for (const { oldRef, oldSnap } of oldSnaps) {
        if (oldSnap.exists() && oldSnap.data()?.uid === uid) {
          tx.delete(oldRef);
        }
      }
    });

    // Best-effort sync of legacy userHandles index (exact keys required by firestore.rules)
    if (oldLegacyKeyToRemove) {
      try {
        const oldRef = fsMod.doc(db, "userHandles", oldLegacyKeyToRemove);
        const oldSnap = await fsMod.getDoc(oldRef);
        if (oldSnap.exists() && oldSnap.data()?.ownerUid === uid) {
          await fsMod.deleteDoc(oldRef);
        }
      } catch { /* best effort */ }
    }
    if (newLegacyKey) {
      try {
        const legacyRef = fsMod.doc(db, "userHandles", newLegacyKey);
        const legacySnap = await fsMod.getDoc(legacyRef);
        if (!legacySnap.exists()) {
          await fsMod.setDoc(legacyRef, {
            ownerUid: uid,
            handle: newHandleStored,
            handleKey: newLegacyKey,
            displayName: resolvedDisplayName,
            createdAt: fsMod.serverTimestamp(),
            updatedAt: fsMod.serverTimestamp()
          });
        } else if (legacySnap.data()?.ownerUid === uid) {
          await fsMod.updateDoc(legacyRef, {
            handle: newHandleStored,
            displayName: resolvedDisplayName,
            updatedAt: fsMod.serverTimestamp()
          });
        }
      } catch { /* best effort */ }
    }

    state.profile = {
      ...(state.profile || {}),
      userId: uid,
      username: newUsername,
      usernameLower: newUsername,
      handle: newHandleStored,
      handleKey: newLegacyKey,
      boyfriendName: resolvedDisplayName
    };
    state.pairing.usernameInput = newUsername;
    state.pairing.usernameDirty = false;
    state.pairing.displayNameInput = resolvedDisplayName;
    state.pairing.displayNameDirty = false;
    state.pairing.availability = { kind: "ok", text: t(state.lang, "pairUsernameSaved").replace("{u}", newUsername) };
    state.syncError = null;
    state.lastSyncAtMs = Date.now();
    persistCache();
    playSound("HANDLE_SAVED");
    showToast(t(state.lang, "pairUsernameSaved").replace("{u}", newUsername));
  } catch (err) {
    console.warn("saveUsernameAtomically error:", err);
    playSound("ERROR");
    if (err?.code) {
      const desc = describeFirebaseError(err, "usernames");
      state.syncError = desc;
      state.pairing.availability = { kind: "err", text: `${desc.code}: ${desc.message}` };
      showToast(desc.message);
    } else {
      const msg = String(err?.message || t(state.lang, "toastErrGeneric"));
      state.pairing.availability = { kind: "err", text: msg };
      showToast(msg);
    }
  } finally {
    state.pairing.busy = false;
    render();
  }
}

function isTransientFirestoreError(err) {
  const code = String(err?.code || "").toLowerCase();
  const msg = String(err?.message || "").toLowerCase();
  return (
    code === "unavailable" ||
    code === "deadline-exceeded" ||
    code === "resource-exhausted" ||
    code === "aborted" ||
    code === "internal" ||
    code === "cancelled" ||
    msg.includes("offline") ||
    msg.includes("network") ||
    msg.includes("unavailable") ||
    msg.includes("timeout")
  );
}

function isValidDirectUidInput(raw) {
  const trimmed = String(raw || "").trim();
  if (trimmed.startsWith("@") || trimmed.includes(".")) return false;
  return /^[A-Za-z0-9_-]{20,128}$/.test(trimmed);
}

/**
 * Single source-of-truth verifier comparing users/{uid}.coupleId with
 * couples/{coupleId}.memberUids. Preserves the active link on transient network errors
 * without forcing or protecting any hardcoded coupleId.
 */
async function verifyActiveCoupleLink(user, preferredCoupleId = "") {
  if (!state.fb || !user?.uid) {
    return { status: "no_auth", coupleId: "", memberUids: [], partnerUid: "" };
  }
  const { db, fsMod } = state.fb;
  const uid = user.uid;
  const cleanCandidate = resolveCoupleDocId(preferredCoupleId || state.profile?.coupleId || "");

  const tryReadRoom = async (roomId) => {
    if (!roomId || !isValidCoupleDocId(roomId)) return { status: "invalid" };
    try {
      const snap = await fsMod.getDoc(fsMod.doc(db, "couples", roomId));
      if (!snap.exists()) return { status: "missing" };
      const data = snap.data() || {};
      const members = Array.isArray(data.memberUids) ? data.memberUids.filter(Boolean) : [];
      if (!members.includes(uid)) return { status: "not_member", members };
      const partnerUid = members.find((m) => m !== uid) || "";
      return { status: "ok", coupleId: snap.id, data, memberUids: members, partnerUid };
    } catch (err) {
      if (isTransientFirestoreError(err)) {
        return { status: "transient_error", error: err };
      }
      if (err?.code === "permission-denied") {
        return { status: "not_member", error: err };
      }
      return { status: "transient_error", error: err };
    }
  };

  if (cleanCandidate) {
    const res = await tryReadRoom(cleanCandidate);
    if (res.status === "ok" || res.status === "transient_error") {
      return res;
    }
  }

  return { status: "unlinked", coupleId: "", memberUids: [], partnerUid: "" };
}

function splitTargetQueryAndFallback(rawInput, explicitFallback = "") {
  const trimmed = String(rawInput || "").trim();
  const extFb = String(explicitFallback || "").trim();
  if (!trimmed) return { primary: "", fallback: extFb };

  // Support pasting e.g. "123456789 @usuario" or "123-456-789 (@usuario)"
  const atMatch = trimmed.match(/(@[a-zA-Z0-9._]+)/);
  if (atMatch) {
    const extractedHandle = atMatch[1];
    const withoutHandle = trimmed
      .replace(extractedHandle, "")
      .replace(/[()[\],/|;]+/g, " ")
      .trim();
    if (normalizeNumericUid(withoutHandle)) {
      return { primary: withoutHandle, fallback: extFb || extractedHandle };
    }
  }
  return { primary: trimmed, fallback: extFb };
}

/**
 * Symmetric target resolver for @usuario, 9-digit numericUid, and direct Firebase UID.
 * Keeps compatibility with firestore.rules indexes (usernames/* and userHandles/*).
 * Falls back cleanly from numericUid -> @usuario through the exact same validation gate.
 */
async function resolveTarget(rawQuery, fallbackHandle = "") {
  if (!state.fb || !state.user) {
    return {
      ok: false,
      target: null,
      errorKind: "no_auth",
      queryKind: "invalid",
      usedFallback: false,
      message: t(state.lang, "pairNeedLogin")
    };
  }
  if (state.online === false || (typeof navigator !== "undefined" && navigator.onLine === false)) {
    return {
      ok: false,
      target: null,
      errorKind: "offline",
      queryKind: "invalid",
      usedFallback: false,
      message: "Sin conexión: no pudimos buscar al usuario. Verifica tu internet e inténtalo de nuevo."
    };
  }

  const { primary, fallback } = splitTargetQueryAndFallback(rawQuery, fallbackHandle);
  if (!primary && !fallback) {
    return {
      ok: false,
      target: null,
      errorKind: "empty",
      queryKind: "invalid",
      usedFallback: false,
      message: "Escribe un @usuario (sin importar mayúsculas) o el UID numérico de 9 dígitos de tu pareja."
    };
  }

  const { db, fsMod } = state.fb;
  const selfUid = state.user.uid;
  const numericUidQuery = normalizeNumericUid(primary);
  const queryKind = numericUidQuery
    ? "numeric_uid"
    : isValidDirectUidInput(primary)
      ? "direct_uid"
      : "username";

  const lookupByNumericUid = async (numId) => {
    const unameSnap = await fsMod.getDoc(fsMod.doc(db, "usernames", numId));
    if (unameSnap.exists()) {
      const data = unameSnap.data() || {};
      if (data.uid) {
        return {
          ownerUid: data.uid,
          targetUid: data.uid,
          handle: `uid:${numId}`,
          handleKey: numId,
          displayName: (data.displayName || `Usuario (${numId})`).slice(0, 60),
          isDirectUid: true,
          resolvedVia: "numeric_uid"
        };
      }
    }
    const handleSnap = await fsMod.getDoc(fsMod.doc(db, "userHandles", numId));
    if (handleSnap.exists()) {
      const data = handleSnap.data() || {};
      if (data.ownerUid) {
        return {
          ownerUid: data.ownerUid,
          targetUid: data.ownerUid,
          handle: `uid:${numId}`,
          handleKey: numId,
          displayName: (data.displayName || `Usuario (${numId})`).slice(0, 60),
          isDirectUid: true,
          resolvedVia: "numeric_uid"
        };
      }
    }
    return null;
  };

  const lookupByUsername = async (rawHandle) => {
    const cleanUsername = normalizeUsername(rawHandle);
    const legacyKey = normalizeHandleKey(rawHandle);
    if (!isValidUsername(cleanUsername) && legacyKey.length < 3) {
      return { invalidFormat: true, doc: null, label: rawHandle };
    }
    if (isValidUsername(cleanUsername)) {
      const unameSnap = await fsMod.getDoc(fsMod.doc(db, "usernames", cleanUsername));
      if (unameSnap.exists()) {
        const data = unameSnap.data() || {};
        if (data.uid) {
          const uname = normalizeUsername(data.username || cleanUsername) || cleanUsername;
          return {
            invalidFormat: false,
            label: `@${uname}`,
            doc: {
              ownerUid: data.uid,
              targetUid: data.uid,
              handle: `@${uname}`,
              handleKey: uname,
              displayName: (data.displayName || `@${uname}`).slice(0, 60),
              isDirectUid: false,
              resolvedVia: "username"
            }
          };
        }
      }
    }
    if (legacyKey.length >= 3) {
      const legacySnap = await fsMod.getDoc(fsMod.doc(db, "userHandles", legacyKey));
      if (legacySnap.exists()) {
        const data = legacySnap.data() || {};
        if (data.ownerUid) {
          const cleanLegacyKey = normalizeHandleKey(data.handleKey || legacyKey) || legacyKey;
          const displayHandle = formatHandleDisplay(data.handle || cleanLegacyKey) || `@${cleanLegacyKey}`;
          return {
            invalidFormat: false,
            label: displayHandle,
            doc: {
              ownerUid: data.ownerUid,
              targetUid: data.ownerUid,
              handle: displayHandle,
              handleKey: cleanLegacyKey,
              displayName: (data.displayName || displayHandle).slice(0, 60),
              isDirectUid: false,
              resolvedVia: "username"
            }
          };
        }
      }
    }
    return {
      invalidFormat: false,
      doc: null,
      label: cleanUsername ? `@${cleanUsername}` : (legacyKey ? `@${legacyKey}` : rawHandle)
    };
  };

  let resolved = null;
  let usedFallback = false;
  let missingLabel = primary;

  try {
    if (numericUidQuery) {
      missingLabel = numericUidQuery;
      let numericErr = null;
      try {
        resolved = await lookupByNumericUid(numericUidQuery);
      } catch (err) {
        numericErr = err;
        console.warn("resolveTarget numericUid lookup failed, checking fallback:", err);
      }

      // Clean fallback from numericUid -> equivalent @usuario if provided or distinguishable
      if (!resolved) {
        const fallbackCandidate = fallback || (normalizeUsername(primary) !== numericUidQuery ? primary : "");
        if (fallbackCandidate) {
          const fbRes = await lookupByUsername(fallbackCandidate);
          if (fbRes.doc) {
            resolved = { ...fbRes.doc, resolvedVia: "username_fallback" };
            usedFallback = true;
          } else if (numericErr) {
            throw numericErr;
          }
        } else if (numericErr) {
          throw numericErr;
        }
      }
    } else if (queryKind === "direct_uid") {
      missingLabel = primary;
      resolved = {
        ownerUid: primary,
        targetUid: primary,
        handle: `uid:${primary.slice(0, 8)}`,
        handleKey: primary,
        displayName: `Usuario (${primary.slice(0, 8)}…)`,
        isDirectUid: true,
        resolvedVia: "direct_uid"
      };
    } else {
      const userRes = await lookupByUsername(primary);
      missingLabel = userRes.label || primary;
      if (userRes.invalidFormat) {
        return {
          ok: false,
          target: null,
          errorKind: "invalid",
          queryKind: "invalid",
          usedFallback: false,
          message: "Escribe un @usuario válido (3 a 20 caracteres: a-z, 0-9, . o _) o el UID numérico de 9 dígitos."
        };
      }
      resolved = userRes.doc;
    }
  } catch (err) {
    console.warn("resolveTarget error:", err);
    return {
      ok: false,
      target: null,
      errorKind: "network",
      queryKind,
      usedFallback: false,
      message: describeFirebaseError(err, "search").message
    };
  }

  // Single unified validation gate for all paths (numericUid, fallback, directUid, @usuario)
  if (!resolved || !resolved.ownerUid) {
    const notFoundText = queryKind === "numeric_uid"
      ? (fallback
        ? `No encontramos el UID ${numericUidQuery} ni el usuario ${missingLabel}. Verifica ambos datos.`
        : `No encontramos ningún usuario con el UID ${numericUidQuery}. Verifica los 9 dígitos o usa su @usuario.`)
      : t(state.lang, "pairSearchNotFound").replace("{u}", String(missingLabel).replace(/^@/, ""));
    return {
      ok: false,
      target: null,
      errorKind: "not_found",
      queryKind,
      usedFallback,
      message: notFoundText
    };
  }

  if (resolved.ownerUid === selfUid) {
    return {
      ok: false,
      target: null,
      errorKind: "self",
      queryKind,
      usedFallback,
      message: queryKind === "numeric_uid" && !usedFallback
        ? "Ese es tu propio UID. Pega el UID o @usuario de tu pareja."
        : t(state.lang, "pairSearchSelf")
    };
  }

  const okMessage = usedFallback
    ? `No encontramos ese UID numérico, pero ubicamos a ${resolved.handle}. Envía la solicitud para confirmar.`
    : resolved.isDirectUid
      ? "Usuario encontrado por UID. Envía la solicitud para esperar su confirmación."
      : "";

  return {
    ok: true,
    target: resolved,
    errorKind: null,
    queryKind,
    usedFallback,
    message: okMessage
  };
}

async function searchUserByHandle(rawInput, fallbackHandle = "") {
  if (!state.fb || !state.user) {
    state.pairing.searchStatus = { kind: "err", text: t(state.lang, "pairNeedLogin") };
    render();
    return;
  }

  state.pairing.busy = true;
  state.pairing.searchResult = null;
  state.pairing.searchStatus = { kind: "info", text: "Buscando..." };
  render();

  try {
    const resolution = await resolveTarget(rawInput, fallbackHandle);
    if (resolution.ok && resolution.target) {
      state.pairing.searchResult = resolution.target;
      state.pairing.searchStatus = resolution.message
        ? { kind: "ok", text: resolution.message }
        : null;
    } else {
      state.pairing.searchResult = null;
      state.pairing.searchStatus = {
        kind: resolution.errorKind === "self" ? "info" : "err",
        text: resolution.message
      };
    }
  } finally {
    state.pairing.busy = false;
    render();
  }
}

async function sendFriendshipRequest(targetDocOrQuery, fallbackHandle = "") {
  if (!state.fb || !state.user) return;
  const uid = state.user.uid;
  if (state.online === false || (typeof navigator !== "undefined" && navigator.onLine === false)) {
    playSound("ERROR");
    const offlineMsg = "Sin conexión: no se pudo enviar la solicitud. Verifica tu internet e inténtalo de nuevo.";
    state.pairing.searchStatus = { kind: "err", text: offlineMsg };
    showToast(offlineMsg);
    render();
    return;
  }

  let targetDoc = targetDocOrQuery && typeof targetDocOrQuery === "object"
    ? targetDocOrQuery
    : null;
  if (!targetDoc || !targetDoc.ownerUid) {
    const rawFallback = typeof targetDocOrQuery === "string" ? targetDocOrQuery : fallbackHandle;
    const resolution = await resolveTarget(rawFallback, fallbackHandle);
    if (!resolution.ok || !resolution.target) {
      state.pairing.searchStatus = {
        kind: resolution.errorKind === "self" ? "info" : "err",
        text: resolution.message
      };
      showToast(resolution.message);
      render();
      return;
    }
    targetDoc = resolution.target;
  }

  if (targetDoc.ownerUid === uid) {
    const msg = t(state.lang, "pairSearchSelf");
    state.pairing.searchStatus = { kind: "info", text: msg };
    showToast(msg);
    render();
    return;
  }
  const myHandleRaw = getMyActiveHandle();
  const activeStatuses = new Set(["pending", "accepted", "linked"]);

  state.pairing.busy = true;
  render();
  try {
    const { db, fsMod } = state.fb;
    // Check Firestore directly to block active duplicates (pending, accepted, or linked) in either direction
    const reqCol = fsMod.collection(db, "friendshipRequests");
    const [outSnap, inSnap] = await Promise.all([
      fsMod.getDocs(fsMod.query(reqCol, fsMod.where("fromUid", "==", uid))),
      fsMod.getDocs(fsMod.query(reqCol, fsMod.where("toUid", "==", uid)))
    ]);
    const outActive = outSnap.docs
      .map((d) => d.data() || {})
      .find((r) => r.toUid === targetDoc.ownerUid && activeStatuses.has(String(r.status || "").toLowerCase()));
    if (outActive) {
      const msg = outActive.status === "pending"
        ? t(state.lang, "pairReqDup").replace("{h}", targetDoc.handle)
        : `Ya existe un vínculo o solicitud activa con ${targetDoc.handle}. Desvincula primero si deseas volver a conectar.`;
      state.pairing.searchStatus = { kind: "info", text: msg };
      showToast(msg);
      return;
    }
    const inActive = inSnap.docs
      .map((d) => d.data() || {})
      .find((r) => r.fromUid === targetDoc.ownerUid && activeStatuses.has(String(r.status || "").toLowerCase()));
    if (inActive) {
      const msg = inActive.status === "pending"
        ? `Ya tienes una solicitud pendiente de ${targetDoc.handle}. Acéptala en "Solicitudes recibidas".`
        : `Ya existe un vínculo o solicitud activa con ${targetDoc.handle}. Desvincula primero si deseas volver a conectar.`;
      state.pairing.searchStatus = { kind: "info", text: msg };
      showToast(msg);
      return;
    }

    const reqId = randomHex(24);
    const safeMode = state.pairing.relationshipMode === "nearby" ? "nearby" : "distance";
    const senderName = getResolvedDisplayName().slice(0, 60) || "Tu Amor";
    const fromHandle = normalizeHandleForStorage(getMyActiveNormalizedUsername() || myHandleRaw, uid) || `uid:${uid.slice(0, 8)}`;
    const toHandle = normalizeHandleForStorage(targetDoc.handle || targetDoc.handleKey, targetDoc.ownerUid) || `uid:${targetDoc.ownerUid.slice(0, 8)}`;

    await fsMod.setDoc(fsMod.doc(db, "friendshipRequests", reqId), {
      fromUid: uid,
      fromHandle,
      fromName: senderName,
      toUid: targetDoc.ownerUid,
      toHandle,
      toName: (targetDoc.displayName || targetDoc.handle || "Mi Amor").slice(0, 60),
      relationshipMode: safeMode,
      status: "pending",
      createdAt: fsMod.serverTimestamp(),
      updatedAt: fsMod.serverTimestamp()
    });

    const okMsg = t(state.lang, "pairReqSent").replace("{h}", targetDoc.handle);
    state.pairing.searchResult = null;
    state.pairing.searchInput = "";
    state.pairing.searchStatus = { kind: "ok", text: okMsg };
    playSound("MSG_SENT");
    showToast(okMsg);
  } catch (err) {
    console.warn("sendFriendshipRequest error:", err);
    playSound("ERROR");
    const msg = describeFirebaseError(err, "friendshipRequests").message;
    state.pairing.searchStatus = { kind: "err", text: msg };
    showToast(msg);
  } finally {
    state.pairing.busy = false;
    render();
  }
}

async function respondToFriendshipRequest(request, accept, selectedMode) {
  if (!state.fb || !state.user || !request?.id) return;
  const uid = state.user.uid;
  if (request.toUid !== uid) return;
  if (state.online === false || (typeof navigator !== "undefined" && navigator.onLine === false)) {
    playSound("ERROR");
    const offlineMsg = "Sin conexión: no se pudo responder la solicitud. Conéctate e inténtalo de nuevo.";
    state.syncError = { code: "unavailable", message: offlineMsg };
    showToast(offlineMsg);
    render();
    return;
  }

  state.pairing.busy = true;
  render();
  let createdCoupleRef = null;
  let createdMemberRef = null;
  try {
    const { db, fsMod } = state.fb;
    const reqRef = fsMod.doc(db, "friendshipRequests", request.id);

    // Re-read request on server to prevent double-accept / stale duplicate rooms
    const latestReqSnap = await fsMod.getDoc(reqRef);
    if (!latestReqSnap.exists()) {
      showToast("Esta solicitud ya no existe o fue eliminada.");
      return;
    }
    const latestReq = latestReqSnap.data() || {};
    if (latestReq.status !== "pending") {
      showToast("Esta solicitud ya fue procesada.");
      return;
    }

    if (!accept) {
      await fsMod.updateDoc(reqRef, {
        status: "rejected",
        updatedAt: fsMod.serverTimestamp()
      });
      playSound("FRIEND_REJECT");
      showToast(t(state.lang, "pairReqRejected"));
      return;
    }

    const safeMode = selectedMode === "nearby" ? "nearby" : "distance";
    const newCoupleId = `PAREJA-${randomHex(10).toUpperCase()}`;
    const members = [uid, request.fromUid];
    const nowMs = Date.now();
    const myName = getResolvedDisplayName().slice(0, 60) || "Tú";

    // 1. Create shared CoupleRoom with BOTH UIDs (exact Android schema)
    const coupleRef = fsMod.doc(db, "couples", newCoupleId);
    await fsMod.setDoc(coupleRef, {
      ownerUid: uid,
      memberUids: members,
      relationshipMode: safeMode,
      petSpecies: "chick",
      petName: "Pío",
      petOutfit: "crown",
      petHappiness: 92,
      petEnergy: 92,
      petHunger: 90,
      petLastFedAtMillis: nowMs,
      petLastCaredAtMillis: nowMs,
      petStageBonusXp: 10,
      petStatus: "active",
      petCoins: 120,
      petUnlockedOutfits: "crown,bow",
      reunionMillis: nowMs + 86400000 * 14,
      coupleTastes: "",
      createdAt: fsMod.serverTimestamp(),
      updatedAt: fsMod.serverTimestamp()
    });
    createdCoupleRef = coupleRef;

    // 2. Create recipient's member doc inside the new shared room (mirroring real avatar)
    const selfAv = getUnifiedSelfAvatar();
    const myB64 = selfAv.avatarBase64 || (state.profile?.avatarBase64 ? sanitizeBase64(state.profile.avatarBase64).slice(0, MAX_AVATAR_BASE64_CHARS) : null);
    const myUrl = selfAv.photoUrl || state.profile?.photoUrl || (typeof state.user?.photoURL === "string" && /^https?:\/\//i.test(state.user.photoURL) ? state.user.photoURL : null);
    const memberRef = fsMod.doc(db, "couples", newCoupleId, "members", uid);
    await fsMod.setDoc(memberRef, {
      userId: uid,
      memberUids: members,
      displayName: myName,
      moodEmoji: "💞",
      moodLabel: "Esperando confirmación",
      locationShared: false,
      ...(myB64 ? { avatarBase64: myB64 } : {}),
      ...(myUrl ? { photoUrl: myUrl } : {}),
      createdAt: fsMod.serverTimestamp(),
      updatedAt: fsMod.serverTimestamp()
    });
    createdMemberRef = memberRef;

    // 3. Mark friendshipRequest as accepted (sender transitions to 'linked' once synced)
    await fsMod.updateDoc(reqRef, {
      status: "accepted",
      coupleId: newCoupleId,
      relationshipMode: safeMode,
      toName: myName || request.toName,
      updatedAt: fsMod.serverTimestamp()
    });

    // 4. Update recipient's private user profile to point to newCoupleId without inverting roles
    const partnerNameClean = String(request.fromName || "").trim().slice(0, 60);
    const selfNameClean = String(myName || request.toName || "").trim().slice(0, 60);
    const cleanPartnerHandle = normalizeHandleForStorage(request.fromHandle, request.fromUid);
    const profilePatch = {
      userId: uid,
      coupleId: newCoupleId,
      partnerUid: request.fromUid,
      partnerHandle: cleanPartnerHandle,
      partnerLoveId: cleanPartnerHandle,
      updatedAt: fsMod.serverTimestamp()
    };
    if (selfNameClean) profilePatch.boyfriendName = selfNameClean;
    if (partnerNameClean && partnerNameClean !== selfNameClean) profilePatch.girlfriendName = partnerNameClean;
    await fsMod.setDoc(fsMod.doc(db, "users", uid), profilePatch, { merge: true });

    state.profile = {
      ...(state.profile || {}),
      userId: uid,
      coupleId: newCoupleId,
      partnerUid: request.fromUid,
      partnerHandle: cleanPartnerHandle,
      partnerLoveId: cleanPartnerHandle,
      ...(selfNameClean ? { boyfriendName: selfNameClean } : {}),
      ...(partnerNameClean && partnerNameClean !== selfNameClean ? { girlfriendName: partnerNameClean } : {})
    };
    state.pairing.unlinkedNotice = "";
    persistCache();
    playSound("FRIEND_ACCEPT");
    triggerHeartPulse();
    showToast("Solicitud aceptada. Esperando confirmación de tu pareja para completar el vínculo.");
    detachListeners();
    await loadUserProfileAndSubscribe(state.user);
  } catch (err) {
    console.warn("respondToFriendshipRequest error:", err);
    // Roll back orphan member/room if accept failed before confirming
    if (createdMemberRef) {
      await state.fb.fsMod.deleteDoc(createdMemberRef).catch(() => {});
    }
    if (createdCoupleRef) {
      await state.fb.fsMod.deleteDoc(createdCoupleRef).catch(() => {});
    }
    playSound("ERROR");
    state.syncError = describeFirebaseError(err, "friendshipRequests");
    showToast(state.syncError.message);
  } finally {
    state.pairing.busy = false;
    render();
  }
}

async function cancelOutgoingRequest(requestId) {
  if (!state.fb || !state.user || !requestId) return;
  try {
    const { db, fsMod } = state.fb;
    await fsMod.updateDoc(fsMod.doc(db, "friendshipRequests", requestId), {
      status: "cancelled",
      updatedAt: fsMod.serverTimestamp()
    });
    showToast(t(state.lang, "pairReqCancelled"));
  } catch (err) {
    console.warn("cancelOutgoingRequest error:", err);
    state.syncError = describeFirebaseError(err, "friendshipRequests");
    showToast(`[${state.syncError.code}] ${state.syncError.message}`);
    render();
  }
}

async function completeAcceptedFriendshipRequest(request) {
  if (!state.fb || !state.user || !request?.id || !request?.coupleId) return;
  const uid = state.user.uid;
  if (request.fromUid !== uid) return;
  if (state.pairing.completingIds.has(request.id)) return;
  state.pairing.completingIds.add(request.id);

  try {
    const { db, fsMod } = state.fb;
    const sharedCoupleId = request.coupleId;
    const members = [request.toUid, uid];

    // 0. Verify shared room still exists and contains both members before linking sender
    const coupleSnap = await fsMod.getDoc(fsMod.doc(db, "couples", sharedCoupleId));
    if (!coupleSnap.exists()) {
      console.warn("completeAcceptedFriendshipRequest: room no longer exists:", sharedCoupleId);
      await fsMod.deleteDoc(fsMod.doc(db, "friendshipRequests", request.id)).catch(() => {});
      return;
    }
    const roomMembers = Array.isArray(coupleSnap.data()?.memberUids) ? coupleSnap.data().memberUids : [];
    if (!roomMembers.includes(uid)) {
      console.warn("completeAcceptedFriendshipRequest: sender not in room memberUids:", sharedCoupleId);
      return;
    }

    // 1. Ensure sender's member doc exists in the shared room and mirrors real avatar
    const selfAv = getUnifiedSelfAvatar();
    const myB64 = selfAv.avatarBase64 || (state.profile?.avatarBase64 ? sanitizeBase64(state.profile.avatarBase64).slice(0, MAX_AVATAR_BASE64_CHARS) : null);
    const myUrl = selfAv.photoUrl || state.profile?.photoUrl || (typeof state.user?.photoURL === "string" && /^https?:\/\//i.test(state.user.photoURL) ? state.user.photoURL : null);
    const memberRef = fsMod.doc(db, "couples", sharedCoupleId, "members", uid);
    const memberSnap = await fsMod.getDoc(memberRef);
    if (!memberSnap.exists()) {
      await fsMod.setDoc(memberRef, {
        userId: uid,
        memberUids: members,
        displayName: String(request.fromName || getResolvedDisplayName()).trim().slice(0, 60) || "Tú",
        moodEmoji: "💞",
        moodLabel: "¡Recién vinculados!",
        locationShared: false,
        ...(myB64 ? { avatarBase64: myB64 } : {}),
        ...(myUrl ? { photoUrl: myUrl } : {}),
        createdAt: fsMod.serverTimestamp(),
        updatedAt: fsMod.serverTimestamp()
      });
    } else {
      const existing = memberSnap.data() || {};
      const missingB64 = Boolean(myB64 && !existing.avatarBase64);
      const missingUrl = Boolean(myUrl && !existing.photoUrl);
      if (missingB64 || missingUrl) {
        await fsMod.setDoc(memberRef, {
          ...(missingB64 ? { avatarBase64: myB64 } : {}),
          ...(missingUrl ? { photoUrl: myUrl } : {}),
          updatedAt: fsMod.serverTimestamp()
        }, { merge: true });
      }
    }

    // 2. Point sender's private user profile to sharedCoupleId without inverting roles
    const senderSelfClean = String(request.fromName || getResolvedDisplayName()).trim().slice(0, 60);
    const senderPartnerClean = String(request.toName || "").trim().slice(0, 60);
    const cleanPartnerHandle = normalizeHandleForStorage(request.toHandle, request.toUid);
    const senderPatch = {
      userId: uid,
      coupleId: sharedCoupleId,
      partnerUid: request.toUid,
      partnerHandle: cleanPartnerHandle,
      partnerLoveId: cleanPartnerHandle,
      updatedAt: fsMod.serverTimestamp()
    };
    if (senderSelfClean) senderPatch.boyfriendName = senderSelfClean;
    if (senderPartnerClean && senderPartnerClean !== senderSelfClean) senderPatch.girlfriendName = senderPartnerClean;
    await fsMod.setDoc(fsMod.doc(db, "users", uid), senderPatch, { merge: true });

    // 3. Mark request as linked so it won't re-trigger
    await fsMod.updateDoc(fsMod.doc(db, "friendshipRequests", request.id), {
      status: "linked",
      updatedAt: fsMod.serverTimestamp()
    });

    state.profile = {
      ...(state.profile || {}),
      userId: uid,
      coupleId: sharedCoupleId,
      partnerUid: request.toUid,
      partnerHandle: cleanPartnerHandle,
      partnerLoveId: cleanPartnerHandle,
      ...(senderSelfClean ? { boyfriendName: senderSelfClean } : {}),
      ...(senderPartnerClean && senderPartnerClean !== senderSelfClean ? { girlfriendName: senderPartnerClean } : {})
    };
    persistCache();
    showToast(t(state.lang, "pairReqLinked"));
    detachListeners();
    await loadUserProfileAndSubscribe(state.user);
  } catch (err) {
    console.warn("completeAcceptedFriendshipRequest error:", err);
    state.syncError = describeFirebaseError(err, "friendshipRequests");
    showToast(`[${state.syncError.code}] ${state.syncError.message}`);
    render();
  } finally {
    state.pairing.completingIds.delete(request.id);
  }
}

function openPairingSection() {
  setTab("settings");
  requestAnimationFrame(() => {
    const card = document.getElementById("pairing-card");
    if (card) card.scrollIntoView({ behavior: "smooth", block: "start" });
  });
}

function subscribeToCoupleRoom(coupleId, user) {
  if (!state.fb || !user) return;
  const { db, fsMod } = state.fb;
  const docId = resolveCoupleDocId(coupleId);
  if (!docId) {
    detachCoupleListeners();
    state.couple = null;
    state.coupleSyncConfirmed = false;
    render();
    return;
  }

  if (state.activeCoupleSubId === docId && state.unsubs.length > 0) {
    return;
  }

  // Clear stale room state & partner avatar cache whenever switching rooms.
  if (state.activeCoupleSubId && state.activeCoupleSubId !== docId) {
    state.couple = null;
    state.members = [];
    state.memories = [];
    state.blindQuestions = [];
    state.messages = [];
    state.treeDraft = null;
    state.coupleSyncConfirmed = false;
    try { localStorage.removeItem(PARTNER_AVATAR_CACHE_KEY); } catch { /* ignore */ }
    try { localStorage.removeItem(CHAT_BG_CACHE_KEY); } catch { /* ignore */ }
  }

  detachCoupleListeners();
  state.activeCoupleSubId = docId;

  const onSnapError = (area) => (err) => {
    console.warn(`Firestore listener error (${area}):`, err);
    if (area === "couples") {
      if (isTransientFirestoreError(err)) {
        // Preserve active link on transient network/cache errors
        state.syncError = describeFirebaseError(err, area);
        render();
        return;
      }
      state.coupleSyncConfirmed = false;
      if (err?.code === "permission-denied" || err?.code === "not-found") {
        clearInvalidCoupleLink(docId, err.code);
        return;
      }
    }
    state.syncError = describeFirebaseError(err, area);
    render();
  };

  let prevCoupleMemberCount = 0;
  let coupleSnapInitialized = false;
  const cRef = fsMod.doc(db, "couples", docId);
  state.unsubs.push(fsMod.onSnapshot(cRef, (snap) => {
    if (snap.exists()) {
      const data = snap.data() || {};
      const members = Array.isArray(data.memberUids) ? data.memberUids.filter(Boolean) : [];
      if (!members.includes(user.uid)) {
        clearInvalidCoupleLink(docId, "not-member");
        return;
      }
      if (coupleSnapInitialized && members.length >= 2 && prevCoupleMemberCount < 2) {
        showWebEventNotification({
          title: "💞 ¡Pareja vinculada!",
          body: "Tu sala compartida ya está conectada en Amor Diario.",
          tag: `couple-linked-${snap.id}`,
          tab: "home",
          forceWhenVisible: true
        });
      }
      prevCoupleMemberCount = members.length;
      coupleSnapInitialized = true;
      state.couple = { id: snap.id, ...data };
      state.coupleSyncConfirmed = true;
      state.lastSyncAtMs = tsToMillis(data.updatedAt) || Date.now();
      state.pairing.unlinkedNotice = "";
      if (state.syncError?.area === "couples") {
        state.syncError = null;
      }
      persistCache();
      if (state.tab === "couple") attachCoupleTabListeners();
      render();
    } else {
      clearInvalidCoupleLink(docId, "not-found");
    }
  }, onSnapError("couples")));

  let memberSnapInitialized = false;
  let hadPartnerMember = false;
  let selfAvatarMirroredForRoom = false;
  let lastPartnerMoodSig = "";
  let lastPartnerHugMs = 0;
  const membersQ = fsMod.query(
    fsMod.collection(db, "couples", docId, "members"),
    fsMod.where("memberUids", "array-contains", user.uid)
  );
  state.unsubs.push(fsMod.onSnapshot(membersQ, (snap) => {
    state.members = snap.docs.map((d) => {
      const data = d.data() || {};
      return {
        userId: data.userId || d.id,
        displayName: data.displayName || "",
        moodEmoji: data.moodEmoji || "🥰",
        moodLabel: data.moodLabel || "",
        moodNote: data.moodNote || "",
        avatarBase64: data.avatarBase64 || null,
        photoUrl: data.photoUrl || null,
        latitude: typeof data.latitude === "number" && Number.isFinite(data.latitude) ? data.latitude : null,
        longitude: typeof data.longitude === "number" && Number.isFinite(data.longitude) ? data.longitude : null,
        cityLabel: data.cityLabel || "",
        locationShared: Boolean(data.locationShared),
        locationUpdatedAtMillis: Number(data.locationUpdatedAtMillis || 0),
        onlineNow: Boolean(data.onlineNow),
        lastActiveAtMillis: Number(data.lastActiveAtMillis || 0),
        typingUntilMillis: Number(data.typingUntilMillis || 0),
        lastReadChatMillis: Number(data.lastReadChatMillis || 0),
        readReceiptsEnabled: data.readReceiptsEnabled !== false,
        lastHugAtMs: tsToMillis(data.lastHugAt),
        updatedAtMs: tsToMillis(data.updatedAt) || Number(data.lastActiveAtMillis || 0)
      };
    });
    const selfMem = state.members.find((mem) => mem.userId === user.uid);
    if (selfMem) {
      if (selfMem.avatarBase64 || selfMem.photoUrl) {
        saveCachedSelfAvatar(selfMem.avatarBase64, selfMem.photoUrl);
      } else if (!selfAvatarMirroredForRoom) {
        const profileB64 = state.profile?.avatarBase64 ? sanitizeBase64(state.profile.avatarBase64).slice(0, MAX_AVATAR_BASE64_CHARS) : null;
        const profileUrl = typeof state.profile?.photoUrl === "string" && /^https?:\/\//i.test(state.profile.photoUrl) ? state.profile.photoUrl.trim() : null;
        if (profileB64 || profileUrl) {
          selfAvatarMirroredForRoom = true;
          fsMod.setDoc(fsMod.doc(db, "couples", docId, "members", user.uid), {
            ...(profileB64 ? { avatarBase64: profileB64 } : {}),
            ...(profileUrl ? { photoUrl: profileUrl } : {}),
            updatedAt: fsMod.serverTimestamp()
          }, { merge: true }).catch(() => { selfAvatarMirroredForRoom = false; });
        }
      }
    }
    const partner = state.members.find((mem) => mem.userId && mem.userId !== user.uid);
    const fromCache = Boolean(snap.metadata?.fromCache);
    if (partner) {
      if (!fromCache) hadPartnerMember = true;
      if (partner.avatarBase64 || partner.photoUrl) {
        saveCachedPartnerAvatar(partner);
      }
      const moodSig = `${partner.moodEmoji || ""}|${partner.moodLabel || ""}|${partner.moodNote || ""}`;
      if (memberSnapInitialized) {
        const pName = getChatPartnerName();
        if (partner.lastHugAtMs > lastPartnerHugMs) {
          showWebEventNotification({
            title: `🫂 Abrazo de ${pName}`,
            body: "¡Te envió un abrazo enorme!",
            tag: `partner-hug-${docId}`,
            tab: "home"
          });
        } else if (moodSig !== lastPartnerMoodSig && partner.moodLabel) {
          showWebEventNotification({
            title: `${partner.moodEmoji || "💞"} ${pName} actualizó su ánimo`,
            body: partner.moodNote ? `${partner.moodLabel} — ${partner.moodNote}` : partner.moodLabel,
            tag: `partner-mood-${docId}`,
            tab: "home"
          });
        }
      }
      lastPartnerMoodSig = moodSig;
      lastPartnerHugMs = partner.lastHugAtMs || 0;
    } else if (hadPartnerMember && !fromCache) {
      hadPartnerMember = false;
      try { localStorage.removeItem(PARTNER_AVATAR_CACHE_KEY); } catch { /* ignore */ }
      state.pairing.unlinkedNotice = "Tu pareja se desvinculó de la sala. Puedes desvincular o conectar a alguien nuevo.";
    }
    memberSnapInitialized = true;
    persistCache();
    // Avoid tearing down the focused chat input on presence/typing heartbeats
    if (state.tab === "chat" && document.activeElement?.id === "chat-message-input") {
      return;
    }
    scheduleRender();
  }, onSnapError("members")));

  let memSnapInitialized = false;
  const knownMemoryIds = new Set(state.memories.map((m) => m.id));
  const memQ = fsMod.query(
    fsMod.collection(db, "couples", docId, "memories"),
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
    if (memSnapInitialized) {
      const addedFromPartner = list.filter(
        (m) => m.id && !knownMemoryIds.has(m.id) && m.authorUid && m.authorUid !== user.uid && m.category !== THEME_CATEGORY
      );
      if (addedFromPartner.length > 0) {
        const newestMem = addedFromPartner[addedFromPartner.length - 1];
        const pName = getChatPartnerName();
        showWebEventNotification({
          title: `${newestMem.emoji || "💌"} Nuevo recuerdo de ${pName}`,
          body: String(newestMem.title || newestMem.body || "Abrió un nuevo momento compartido.").slice(0, 140),
          tag: `memory-${newestMem.id}`,
          tab: "couple"
        });
      }
    }
    list.forEach((m) => { if (m.id) knownMemoryIds.add(m.id); });
    memSnapInitialized = true;
    const newestServer = Math.max(0, ...list.map((m) => Math.max(m.updatedAtMs || 0, m.createdAtMs || 0)));
    const diff = newestServer - Date.now();
    state.serverOffsetMs = diff > 5000 && diff <= 14 * 86400000 ? diff : 0;
    state.memories = list;
    state.treeDraft = null;

    // Apply remote theme config synced from Android/Web if newer
    const uidNow = user.uid;
    const safeUid = uidNow.replace(/[^a-zA-Z0-9_-]/g, "_").slice(0, 80) || "user";
    const themeDocId = `theme_cfg_${safeUid}`;
    const remoteTheme = list.find((m) => m.id === themeDocId || (m.category === THEME_CATEGORY && m.authorUid === uidNow));
    if (remoteTheme && remoteTheme.body) {
      try {
        const parsed = JSON.parse(remoteTheme.body);
        const remoteMs = Number(parsed.updatedAtMs || remoteTheme.eventTimestamp || 0);
        if (remoteMs > state.lastAppliedThemeSyncMs) {
          const next = {
            themePreset: getThemePreset(parsed.themePreset || state.themePrefs.themePreset).key,
            colorAccentPreset: getColorAccent(parsed.colorAccentPreset || state.themePrefs.colorAccentPreset).key,
            quietModeEnabled: typeof parsed.quietModeEnabled === "boolean" ? parsed.quietModeEnabled : state.themePrefs.quietModeEnabled,
            fontPreset: getFontPreset(parsed.fontPreset || state.themePrefs.fontPreset).key
          };
          applyAndSyncThemePrefs(next, { syncCloud: false, playSfx: false, persistSyncMs: remoteMs, useScheduledRender: true });
        }
      } catch {
        // ignore malformed theme json
      }
    }

    // Apply latest shared chat background config from either partner
    const remoteBg = extractLatestRemoteChatBg(list);
    if (remoteBg) {
      const localBg = state.chat.bgState || loadCachedChatBg();
      if (!localBg || remoteBg.updatedAtMs >= Number(localBg.updatedAtMs || 0)) {
        state.chat.bgState = remoteBg;
        state.chat.bgFailedKey = "";
        saveCachedChatBg(remoteBg);
      }
    }

    persistCache();
    scheduleRender();
  }, onSnapError("memories")));

  const bqQ = fsMod.query(
    fsMod.collection(db, "couples", docId, "blindQuestions"),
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
    scheduleRender();
  }, onSnapError("blindQuestions")));

  const msgQ = fsMod.query(
    fsMod.collection(db, "couples", docId, "messages"),
    fsMod.where("memberUids", "array-contains", user.uid)
  );
  let msgSnapInitialized = false;
  const knownMsgIds = new Set(state.messages.map((m) => m.id));
  state.unsubs.push(fsMod.onSnapshot(msgQ, (snap) => {
    const list = snap.docs.map((d) => {
      const data = d.data() || {};
      const cleanSenderUid = String(data.senderUid || "").trim();
      const cleanActorUid = String(data.actorUid || data.lastActorUid || "").trim();
      return {
        id: d.id,
        ...data,
        senderUid: cleanSenderUid,
        actorUid: cleanActorUid || cleanSenderUid,
        createdAtMs: tsToMillis(data.createdAt) || tsToMillis(data.updatedAt) || Date.now()
      };
    });
    list.sort((a, b) => (a.createdAtMs || 0) - (b.createdAtMs || 0));
    const prevCount = state.messages.length;
    const newAllMsgs = msgSnapInitialized
      ? list.filter((m) => !knownMsgIds.has(m.id))
      : [];
    const newPartnerMsgs = newAllMsgs.filter((m) => m.senderUid && m.senderUid !== user.uid);
    const hasNewPartnerMsg = newPartnerMsgs.length > 0;
    const newestMsg = list[list.length - 1];
    if (newAllMsgs.length > 0 && isAnimationsEnabled()) {
      if (!state.chat.enteringMsgMap) state.chat.enteringMsgMap = new Map();
      const nowPerf = performance.now();
      const nowWall = Date.now();
      state.chat.recentLocalSentKeys = (state.chat.recentLocalSentKeys || []).filter((k) => nowWall - k.ts < 8000);
      newAllMsgs.forEach((m) => {
        if (!m.id) return;
        const fp = `${m.senderUid || ""}|${m.msgType || ""}|${String(m.messageText || m.stickerEmoji || "").trim().slice(0, 40)}`;
        const matchIdx = m.senderUid === user.uid
          ? state.chat.recentLocalSentKeys.findIndex((k) => k.fp === fp)
          : -1;
        if (matchIdx >= 0) {
          state.chat.recentLocalSentKeys.splice(matchIdx, 1);
          return;
        }
        state.chat.enteringMsgIds.add(m.id);
        state.chat.enteringMsgMap.set(m.id, nowPerf);
        setTimeout(() => {
          state.chat.enteringMsgIds?.delete(m.id);
          state.chat.enteringMsgMap?.delete(m.id);
        }, 700);
      });
    }
    list.forEach((m) => knownMsgIds.add(m.id));
    msgSnapInitialized = true;
    state.messages = mergeMessagesWithOutbox(list.slice(-200));
    const delta = state.messages.length - prevCount;
    const shouldScroll = !state.chat.initialScrollDone ||
      state.chat.isNearBottom ||
      state.chat.lastActionSentBySelf ||
      (delta > 0 && newestMsg?.senderUid === user.uid);
    if (delta > 0 && !shouldScroll && state.tab === "chat") {
      state.chat.unreadWhileScrolledUp += delta;
    }
    state.chat.lastActionSentBySelf = false;
    if (hasNewPartnerMsg) {
      const latestNew = newPartnerMsgs[newPartnerMsgs.length - 1];
      const incomingText = String(latestNew?.messageText || "");
      const isLetter = latestNew?.msgType === "letter" || incomingText.startsWith("[CARTA_ROMANTICA]:");
      if (latestNew?.msgType === "hug") {
        playSound("HEARTBEAT");
      } else if (latestNew?.msgType === "voice") {
        playSound("WHISPER");
      } else if (isLetter) {
        playSound("LETTER_RECEIVED");
      } else {
        playSound("MSG_RECEIVED");
      }
      const pName = getChatPartnerName();
      const preview = latestNew?.msgType === "hug"
        ? "🫂 Te envió un Abrazo Virtual"
        : latestNew?.msgType === "voice"
          ? "🎙️ Nota de voz nueva"
          : latestNew?.msgType === "image"
            ? "📸 Te envió una foto"
            : isLetter
              ? "💌 Te envió una carta"
              : incomingText.slice(0, 140) || "Tienes un mensaje nuevo";
      showWebEventNotification({
        title: `💬 ${pName}`,
        body: preview,
        tag: `chat-msg-${docId}`,
        tab: "chat"
      });
    }
    persistCache();
    scheduleRender();
    if (state.tab === "chat") {
      if (shouldScroll) {
        state.chat.initialScrollDone = true;
        state.chat.unreadWhileScrolledUp = 0;
        requestAnimationFrame(() => scrollChatToBottom());
      }
      markLatestPartnerMessagesRead();
    }
  }, onSnapError("messages")));
}

async function loadUserProfileAndSubscribe(user) {
  if (!state.fb) return;
  const { db, fsMod } = state.fb;

  try {
    const uRef = fsMod.doc(db, "users", user.uid);

    // Detach previous user listener before attaching real-time onSnapshot
    while (state.userUnsubs.length) {
      const fn = state.userUnsubs.pop();
      try { fn(); } catch { /* ignore */ }
    }

    // Real-time listener on users/{uid} so Web & Android reflect changes immediately
    let roomLinkSeeded = false;
    let prevObservedCoupleId = "";
    state.userUnsubs.push(
      fsMod.onSnapshot(
        uRef,
        async (uSnap) => {
          try {
            const defaultName = getResolvedDisplayName(user, null);

            if (uSnap.exists()) {
              const remoteData = uSnap.data() || {};
              const rawCoupleId = String(remoteData.coupleId || "").trim();
              const resolvedId = resolveCoupleDocId(rawCoupleId);
              if (rawCoupleId && !isValidCoupleDocId(resolvedId)) {
                state.profile = {
                  ...remoteData,
                  userId: user.uid,
                  coupleId: rawCoupleId
                };
                await clearInvalidCoupleLink(rawCoupleId, "invalid-id");
                return;
              }
              state.profile = {
                ...remoteData,
                userId: user.uid,
                coupleId: resolvedId
              };
              if (remoteData.avatarBase64 || remoteData.photoUrl) {
                saveCachedSelfAvatar(remoteData.avatarBase64, remoteData.photoUrl);
              }
              // Best-effort lazy normalization for dirty @/uppercase/space handles or missing usernameLower
              const normalizedUser = getMyActiveNormalizedUsername(remoteData);
              if (normalizedUser && isValidUsername(normalizedUser)) {
                const cleanKey = normalizeHandleKey(normalizedUser);
                const needsHandleClean =
                  remoteData.username !== normalizedUser ||
                  remoteData.usernameLower !== normalizedUser ||
                  remoteData.handle !== normalizedUser ||
                  (cleanKey.length >= 3 && remoteData.handleKey !== cleanKey);
                if (needsHandleClean) {
                  const cleanPatch = {
                    username: normalizedUser,
                    usernameLower: normalizedUser,
                    handle: normalizedUser,
                    ...(cleanKey.length >= 3 ? { handleKey: cleanKey } : {}),
                    updatedAt: fsMod.serverTimestamp()
                  };
                  state.profile = { ...state.profile, ...cleanPatch, updatedAt: remoteData.updatedAt };
                  fsMod.setDoc(uRef, cleanPatch, { merge: true }).catch(() => { /* best effort */ });
                }
              }
              if (state.syncError?.area === "profile") {
                state.syncError = null;
              }
              // Ensure permanent numericUid mapping exists in Firestore (idempotent, collision-safe, non-blocking)
              if (!state.pairing._numericUidIndexedFor || state.pairing._numericUidIndexedFor !== user.uid) {
                state.pairing._numericUidIndexedFor = user.uid;
                const dName = getResolvedDisplayName(user, state.profile);
                ensureNumericUidRegisteredWeb(user, dName, state.profile).catch(() => {
                  state.pairing._numericUidIndexedFor = "";
                });
              }
            } else {
              // Brand-new profile in empty/clean Firestore: atomically create users/{uid} + numericUid mapping + auth photoUrl
              const myLoveId = generateInternalRoomId(user.uid);
              const authPhotoUrl = typeof user.photoURL === "string" && /^https?:\/\//i.test(user.photoURL)
                ? user.photoURL.trim().slice(0, 500)
                : "";
              const reservedNumId = await ensureCleanProfileAndNumericUidWeb(user, myLoveId, defaultName, authPhotoUrl);
              state.pairing._numericUidIndexedFor = user.uid;
              if (reservedNumId) state.pairing.resolvedNumericUid = reservedNumId;
              state.profile = {
                userId: user.uid,
                myLoveId,
                boyfriendName: defaultName,
                ...(authPhotoUrl ? { photoUrl: authPhotoUrl } : {}),
                coupleId: ""
              };
              if (authPhotoUrl) {
                saveCachedSelfAvatar(null, authPhotoUrl);
              }
            }

            if (!state.pairing.usernameDirty) {
              state.pairing.usernameInput = getMyActiveNormalizedUsername(state.profile);
            }
            if (!state.pairing.displayNameDirty) {
              state.pairing.displayNameInput = getResolvedDisplayName(user, state.profile);
            }
            state.lastSyncAtMs = Date.now();
            persistCache();

            let coupleId = resolveCoupleDocId(state.profile?.coupleId || "");
            if (!coupleId) {
              const verified = await verifyActiveCoupleLink(user, "");
              if (verified.status === "ok" && verified.coupleId) {
                coupleId = verified.coupleId;
                state.profile = {
                  ...(state.profile || {}),
                  userId: user.uid,
                  coupleId,
                  ...(verified.partnerUid ? { partnerUid: verified.partnerUid } : {})
                };
                persistCache();
              } else if (verified.status === "transient_error" && state.activeCoupleSubId) {
                // Keep active room visible during transient offline/cache hiccups
                coupleId = state.activeCoupleSubId;
              }
            }
            if (!coupleId) {
              if (roomLinkSeeded && prevObservedCoupleId) {
                writeLastNotifiedWebId("room", user.uid, "");
              }
              prevObservedCoupleId = "";
              roomLinkSeeded = true;
              detachCoupleListeners();
              state.couple = null;
              state.members = [];
              state.memories = [];
              state.blindQuestions = [];
              state.messages = [];
              state.treeDraft = null;
              state.coupleSyncConfirmed = false;
              state.activeCoupleSubId = "";
              try { localStorage.removeItem(PARTNER_AVATAR_CACHE_KEY); } catch { /* ignore */ }
              persistCache();
              render();
              return;
            }

            const lastNotifiedRoom = readLastNotifiedWebId("room", user.uid);
            if (!roomLinkSeeded) {
              roomLinkSeeded = true;
              prevObservedCoupleId = coupleId;
              if (!lastNotifiedRoom) {
                writeLastNotifiedWebId("room", user.uid, coupleId);
              }
            } else if (coupleId !== prevObservedCoupleId) {
              prevObservedCoupleId = coupleId;
              if (coupleId !== lastNotifiedRoom) {
                writeLastNotifiedWebId("room", user.uid, coupleId);
                showWebEventNotification({
                  title: state.lang === "en" ? "🔗 Room linked" : "🔗 Sala vinculada",
                  body: state.lang === "en"
                    ? `Connected to ${coupleId} in Amor Diario.`
                    : `Conectada a ${coupleId} en Amor Diario.`,
                  tag: `couple-room-${coupleId}`,
                  tab: "settings",
                  forceWhenVisible: true
                });
              }
            }

            subscribeToCoupleRoom(coupleId, user);
            render();
          } catch (innerErr) {
            console.warn("User profile sync error:", innerErr);
            if (!isTransientFirestoreError(innerErr)) {
              state.coupleSyncConfirmed = false;
            }
            state.syncError = describeFirebaseError(innerErr, "profile");
            render();
          }
        },
        (err) => {
          console.warn("Firestore listener error (users):", err);
          if (!isTransientFirestoreError(err)) {
            state.coupleSyncConfirmed = false;
          }
          state.syncError = describeFirebaseError(err, "profile");
          render();
        }
      )
    );

    // Always listen to friendshipRequests once signed in (even before coupleId exists)
    subscribeFriendshipRequests(user);
  } catch (err) {
    console.warn("Firestore subscribe error:", err);
    state.coupleSyncConfirmed = false;
    state.syncError = describeFirebaseError(err, "profile");
    showToast(`[${state.syncError.code}] ${state.syncError.message}`);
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
  state.syncError = null;
  detachListeners();
  await loadUserProfileAndSubscribe(state.user);
}

async function clearInvalidCoupleLink(badCoupleId, reason = "not-found") {
  if (!state.fb || !state.user) return;
  if (state.pairing.busy || state.pairing.completingIds.size > 0) return;

  const key = String(badCoupleId || "").trim() || "__empty__";
  if (state.clearingCoupleId === key || state.clearedInvalidIds.has(key)) return;
  state.clearingCoupleId = key;
  state.clearedInvalidIds.add(key);

  const { db, fsMod } = state.fb;
  const uid = state.user.uid;
  const displayBad = normalizeCoupleId(badCoupleId) || String(badCoupleId || "").trim();
  const reasonLabel = reason === "not-member" || reason === "permission-denied"
    ? "no eres miembro de esa sala"
    : reason === "invalid-id"
      ? "el identificador no es válido"
      : "la pareja no existe";
  const notice = `Se quitó el vínculo anterior (${displayBad}) porque ${reasonLabel}. Vincula tu pareja con @usuario y una solicitud aceptada.`;

  try {
    detachCoupleListeners();
    state.couple = null;
    state.members = [];
    state.memories = [];
    state.blindQuestions = [];
    state.messages = [];
    state.treeDraft = null;
    state.coupleSyncConfirmed = false;
    state.activeCoupleSubId = "";

    const uRef = fsMod.doc(db, "users", uid);
    const deleteFieldFn = typeof fsMod.deleteField === "function" ? fsMod.deleteField : () => null;
    await fsMod.setDoc(
      uRef,
      {
        coupleId: deleteFieldFn(),
        partnerUid: deleteFieldFn(),
        partnerHandle: deleteFieldFn(),
        partnerLoveId: deleteFieldFn(),
        updatedAt: fsMod.serverTimestamp()
      },
      { merge: true }
    );

    const nextProfile = { ...(state.profile || {}), userId: uid };
    delete nextProfile.partnerUid;
    delete nextProfile.partnerHandle;
    delete nextProfile.partnerLoveId;
    nextProfile.coupleId = "";
    state.profile = nextProfile;
    state.pairing.unlinkedNotice = notice;
    state.syncError = null;
    persistCache();
    showToast(notice);
    openPairingSection();
  } catch (err) {
    console.warn("clearInvalidCoupleLink error:", err);
    state.syncError = describeFirebaseError(err, "profile");
    showToast(`[${state.syncError.code}] ${state.syncError.message}`);
    render();
  } finally {
    if (state.clearingCoupleId === key) {
      state.clearingCoupleId = "";
    }
  }
}

function openUnlinkConfirmDialog(coupleId, partnerLabel) {
  state.modal = {
    type: "custom",
    render: () => el("div", {
      class: "modal-card stack-md",
      role: "alertdialog",
      "aria-modal": "true",
      "aria-labelledby": "unlink-dialog-title"
    }, [
      el("h3", { id: "unlink-dialog-title", class: "card-title", text: "¿Eliminar vínculo de pareja?" }),
      el("p", {
        class: "card-subtitle",
        text: `Se desvinculará tu cuenta de ${partnerLabel || coupleId}. Podrán volver a vincularse más tarde con @usuario y una nueva solicitud.`
      }),
      el("div", { class: "row-gap", style: { justifyContent: "flex-end" } }, [
        el("button", {
          type: "button",
          class: "btn btn-ghost",
          text: "Cancelar",
          onclick: () => { playSound("TAP"); state.modal = null; render(); }
        }),
        el("button", {
          type: "button",
          class: "btn btn-danger",
          disabled: state.pairing.unlinkBusy,
          text: state.pairing.unlinkBusy ? "Eliminando..." : "Eliminar",
          onclick: async () => {
            await unlinkCurrentPartner(coupleId);
            state.modal = null;
            render();
          }
        })
      ])
    ])
  };
  render();
}

async function unlinkCurrentPartner(coupleId) {
  if (!state.fb || !state.user || state.pairing.unlinkBusy) return;
  if (state.online === false || (typeof navigator !== "undefined" && navigator.onLine === false)) {
    playSound("ERROR");
    showToast("Sin conexión: no se pudo desvincular en Firestore. Intenta de nuevo al reconectarte.");
    return;
  }
  const { db, fsMod } = state.fb;
  const uid = state.user.uid;
  const targetCoupleId = String(coupleId || state.profile?.coupleId || "").trim();
  const targetPartnerUid = String(
    state.profile?.partnerUid ||
    state.members?.find((m) => m.userId && m.userId !== uid)?.userId ||
    ""
  ).trim();
  state.pairing.unlinkBusy = true;
  render();

  const withTimeout = (promise, ms = 12000) => Promise.race([
    promise,
    new Promise((_, reject) => setTimeout(() => reject(new Error("Tiempo de espera agotado al confirmar con Firestore.")), ms))
  ]);

  try {
    // 1. Delete matching friendshipRequests FIRST (keeps UI & listeners intact if offline/failing)
    const reqRef = fsMod.collection(db, "friendshipRequests");
    const [fromSnap, toSnap] = await withTimeout(Promise.all([
      fsMod.getDocs(fsMod.query(reqRef, fsMod.where("fromUid", "==", uid))),
      fsMod.getDocs(fsMod.query(reqRef, fsMod.where("toUid", "==", uid)))
    ]));
    const seenIds = new Set();
    const delErrors = [];
    for (const d of [...fromSnap.docs, ...toSnap.docs]) {
      if (seenIds.has(d.id)) continue;
      seenIds.add(d.id);
      const data = d.data() || {};
      const sameCouple = Boolean(targetCoupleId && data.coupleId === targetCoupleId);
      const samePartner = Boolean(
        targetPartnerUid && (data.fromUid === targetPartnerUid || data.toUid === targetPartnerUid)
      );
      const isLinkedStatus = ["accepted", "linked"].includes(String(data.status || "").toLowerCase());
      if (sameCouple || samePartner || isLinkedStatus) {
        try {
          await withTimeout(fsMod.deleteDoc(d.ref));
        } catch (err) {
          if (err?.code !== "not-found") delErrors.push(err);
        }
      }
    }
    if (delErrors.length > 0) {
      throw delErrors[0];
    }

    // 2. Delete own membership doc in shared room (required by firestore.rules)
    if (targetCoupleId) {
      try {
        await withTimeout(fsMod.deleteDoc(fsMod.doc(db, "couples", targetCoupleId, "members", uid)));
      } catch (err) {
        if (err?.code !== "not-found") throw err;
      }
    }

    // 3. Clear couple link fields on users/{uid} (authoritative owner update)
    const deleteFieldFn = typeof fsMod.deleteField === "function" ? fsMod.deleteField : () => null;
    await withTimeout(fsMod.setDoc(
      fsMod.doc(db, "users", uid),
      {
        coupleId: deleteFieldFn(),
        partnerUid: deleteFieldFn(),
        partnerHandle: deleteFieldFn(),
        partnerLoveId: deleteFieldFn(),
        updatedAt: fsMod.serverTimestamp()
      },
      { merge: true }
    ));

    // 4. ONLY AFTER Firestore confirms all writes, detach listeners and clear local state/cache
    detachCoupleListeners();
    state.couple = null;
    state.members = [];
    state.memories = [];
    state.blindQuestions = [];
    state.messages = [];
    state.treeDraft = null;
    state.coupleSyncConfirmed = false;
    state.activeCoupleSubId = "";
    state.pairing.incomingRequests = (state.pairing.incomingRequests || []).filter((r) => {
      if (targetCoupleId && r.coupleId === targetCoupleId) return false;
      if (targetPartnerUid && r.fromUid === targetPartnerUid) return false;
      return !["accepted", "linked"].includes(String(r.status || "").toLowerCase());
    });
    state.pairing.outgoingRequests = (state.pairing.outgoingRequests || []).filter((r) => {
      if (targetCoupleId && r.coupleId === targetCoupleId) return false;
      if (targetPartnerUid && r.toUid === targetPartnerUid) return false;
      return !["accepted", "linked"].includes(String(r.status || "").toLowerCase());
    });
    try { localStorage.removeItem(PARTNER_AVATAR_CACHE_KEY); } catch { /* ignore */ }
    try { localStorage.removeItem(CHAT_BG_CACHE_KEY); } catch { /* ignore */ }
    try {
      sessionStorage.removeItem("amor_active_couple_id");
      sessionStorage.removeItem("amor_last_room");
    } catch { /* ignore */ }
    const nextProfile = { ...(state.profile || {}), userId: uid };
    delete nextProfile.partnerUid;
    delete nextProfile.partnerHandle;
    delete nextProfile.partnerLoveId;
    nextProfile.coupleId = "";
    state.profile = nextProfile;
    writeLastNotifiedWebId("room", uid, "");
    state.pairing.unlinkedNotice = "Vínculo con tu pareja eliminado correctamente.";
    persistCache();
    playSound("TAP");
    showToast(state.pairing.unlinkedNotice);
  } catch (err) {
    console.warn("unlinkCurrentPartner error:", err);
    playSound("ERROR");
    const msg = describeFirebaseError(err, "profile").message || err?.message || "Error";
    showToast(`No se pudo eliminar el vínculo (se mantuvo tu estado actual): ${msg}`);
  } finally {
    state.pairing.unlinkBusy = false;
    render();
  }
}

function openResetAllConfirmDialog() {
  state.modal = {
    type: "custom",
    render: () => el("div", {
      class: "modal-card stack-md",
      role: "alertdialog",
      "aria-modal": "true",
      "aria-labelledby": "reset-all-dialog-title"
    }, [
      el("h3", { id: "reset-all-dialog-title", class: "card-title", text: "¿Reiniciar caché y vinculación?" }),
      el("p", {
        class: "card-subtitle",
        text: "Esto borrará por completo la caché local, almacenamiento de sesión, Service Worker y estado local de pareja para empezar desde cero con cualquier nueva pareja."
      }),
      el("div", { class: "row-gap", style: { justifyContent: "flex-end" } }, [
        el("button", {
          type: "button",
          class: "btn btn-ghost",
          text: "Cancelar",
          onclick: () => { playSound("TAP"); state.modal = null; render(); }
        }),
        el("button", {
          type: "button",
          class: "btn btn-danger",
          "data-testid": "pair_reset_all_confirm_button",
          text: "Reiniciar",
          onclick: async () => {
            state.modal = null;
            await resetAllLocalPairingAndCaches();
          }
        })
      ])
    ])
  };
  render();
}

async function resetAllLocalPairingAndCaches() {
  if (state.pairing?.unlinkBusy) return;
  if (state.pairing) state.pairing.unlinkBusy = true;

  const uid = state.user?.uid || "";
  const activeCoupleId = resolveCoupleDocId(state.profile?.coupleId || state.couple?.id || state.activeCoupleSubId || "");
  const myLoveId = String(state.profile?.myLoveId || "").trim();

  // 1. If authenticated, unlink and clear pairing state in Firestore FIRST (respecting firestore.rules)
  if (state.fb && uid) {
    if (state.online === false || (typeof navigator !== "undefined" && navigator.onLine === false)) {
      if (state.pairing) state.pairing.unlinkBusy = false;
      playSound("ERROR");
      showToast("Sin conexión: no se pudo reiniciar el vínculo en Firestore. Conéctate e inténtalo de nuevo.");
      render();
      return;
    }
    const { db, fsMod } = state.fb;
    try {
      detachCoupleListeners();

      // 1a. Delete all friendshipRequests involving this user (allowed by firestore.rules)
      const reqRef = fsMod.collection(db, "friendshipRequests");
      const [fromSnap, toSnap] = await Promise.all([
        fsMod.getDocs(fsMod.query(reqRef, fsMod.where("fromUid", "==", uid))).catch(() => null),
        fsMod.getDocs(fsMod.query(reqRef, fsMod.where("toUid", "==", uid))).catch(() => null)
      ]);
      const seenReqIds = new Set();
      const delPromises = [];
      for (const snap of [fromSnap, toSnap]) {
        if (!snap?.docs) continue;
        for (const d of snap.docs) {
          if (seenReqIds.has(d.id)) continue;
          seenReqIds.add(d.id);
          delPromises.push(fsMod.deleteDoc(d.ref).catch(() => {}));
        }
      }
      await Promise.all(delPromises);

      // 1b. Delete own member presence doc (preserves couples/* base structure)
      if (activeCoupleId) {
        await fsMod.deleteDoc(fsMod.doc(db, "couples", activeCoupleId, "members", uid)).catch(() => {});
      }

      // 1c. Delete own legacy loveCodes/{myLoveId} mapping if present and owned by current user
      if (myLoveId && /^[a-zA-Z0-9_-]+$/.test(myLoveId)) {
        try {
          const codeRef = fsMod.doc(db, "loveCodes", myLoveId);
          const codeSnap = await fsMod.getDoc(codeRef);
          if (codeSnap.exists() && codeSnap.data()?.ownerUid === uid) {
            await fsMod.deleteDoc(codeRef).catch(() => {});
          }
        } catch { /* ignore if absent or not owned */ }
      }

      // 1d. Clear partner link fields on users/{uid} (strictly owner-only update)
      const deleteFieldFn = typeof fsMod.deleteField === "function" ? fsMod.deleteField : () => null;
      await Promise.race([
        fsMod.setDoc(
          fsMod.doc(db, "users", uid),
          {
            coupleId: deleteFieldFn(),
            partnerUid: deleteFieldFn(),
            partnerHandle: deleteFieldFn(),
            partnerLoveId: deleteFieldFn(),
            updatedAt: fsMod.serverTimestamp()
          },
          { merge: true }
        ),
        new Promise((_, reject) => setTimeout(() => reject(new Error("Tiempo de espera agotado sin conexión.")), 12000))
      ]);
    } catch (err) {
      console.warn("resetAllLocalPairingAndCaches Firestore error:", err);
      if (state.pairing) state.pairing.unlinkBusy = false;
      playSound("ERROR");
      showToast(`No se pudo reiniciar el vínculo en la nube: ${err?.message || "Verifica tu conexión"}`);
      render();
      return;
    }
  }

  // 2. Detach listeners & clear in-memory pairing/room state
  try { detachListeners(); } catch { /* ignore */ }
  state.couple = null;
  state.members = [];
  state.memories = [];
  state.blindQuestions = [];
  state.messages = [];
  state.treeDraft = null;
  state.activeCoupleSubId = "";
  state.coupleSyncConfirmed = false;
  if (state.profile) {
    const nextProfile = { ...state.profile, coupleId: "" };
    delete nextProfile.partnerUid;
    delete nextProfile.partnerHandle;
    delete nextProfile.partnerLoveId;
    state.profile = nextProfile;
  }
  if (state.pairing) {
    state.pairing.incomingRequests = [];
    state.pairing.outgoingRequests = [];
    state.pairing.searchResult = null;
    state.pairing.searchStatus = null;
    state.pairing.unlinkedNotice = "";
    state.pairing.unlinkBusy = false;
  }

  // 3. Clear local/session/avatar/background/notification-dedupe caches
  try {
    if (uid) writeLastNotifiedWebId("room", uid, "");
    if (uid) writeLastNotifiedWebId("req", uid, "");
  } catch { /* ignore */ }
  try { localStorage.clear(); } catch { /* ignore */ }
  try { sessionStorage.clear(); } catch { /* ignore */ }

  // 4. Close any residual web notifications & unregister Service Worker + CacheStorage
  try {
    if (typeof navigator !== "undefined" && navigator.serviceWorker?.getRegistrations) {
      const regs = await navigator.serviceWorker.getRegistrations();
      await Promise.all(regs.map(async (r) => {
        try {
          if (typeof r.getNotifications === "function") {
            const notifs = await r.getNotifications();
            notifs.forEach((n) => { try { n.close(); } catch { /* ignore */ } });
          }
        } catch { /* ignore */ }
        return r.unregister().catch(() => false);
      }));
    }
  } catch { /* ignore */ }
  try {
    if (typeof caches !== "undefined" && caches?.keys) {
      const keys = await caches.keys();
      await Promise.all(keys.map((k) => caches.delete(k).catch(() => false)));
    }
  } catch { /* ignore */ }

  showToast("Vínculo y caché reiniciados. Listo para vincular a una persona nueva.");
  setTimeout(() => {
    try {
      window.location.replace(window.location.pathname);
    } catch {
      window.location.reload();
    }
  }, 250);
}

async function signInWithGoogle() {
  if (!state.fb && state.firebaseSource !== "unconfigured") {
    await initFirebaseIfConfigured();
  }
  if (!state.fb) {
    showToast(t(state.lang, "toastErrInvalidCfg"));
    return;
  }
  state.syncError = null;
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
    const code = err?.code || "";
    if (code === "auth/popup-closed-by-user" || code === "auth/cancelled-popup-request") {
      // User closed or superseded the popup; keep UI calm without error banner
      return;
    }
    if (code === "auth/popup-blocked" || code === "auth/operation-not-supported-in-this-environment") {
      showToast(describeFirebaseError(err, "auth").message);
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

function clearLocalSessionAndRoomCache({ clearSelfAvatar = true } = {}) {
  try {
    localStorage.removeItem(CACHE_KEY);
    localStorage.removeItem(PARTNER_AVATAR_CACHE_KEY);
    localStorage.removeItem(CHAT_BG_CACHE_KEY);
    localStorage.removeItem(HISTORY_CACHE_KEY);
    if (clearSelfAvatar) {
      localStorage.removeItem(SELF_AVATAR_CACHE_KEY);
    }
    localStorage.removeItem("amor_diario_active_pair_code_v1");
    localStorage.removeItem("amor_diario_last_paired_couple_id_v1");
  } catch { /* ignore */ }
  state.profile = null;
  state.couple = null;
  state.members = [];
  state.memories = [];
  state.blindQuestions = [];
  state.messages = [];
  state.treeDraft = null;
  state.coupleSyncConfirmed = false;
  state.activeCoupleSubId = "";
}

async function signOutGoogle() {
  if (!state.fb) return;
  try {
    detachListeners();
    await state.fb.authMod.signOut(state.fb.auth);
    state.user = null;
    state.syncError = null;
    clearLocalSessionAndRoomCache({ clearSelfAvatar: true });
    render();
  } catch (err) {
    console.warn(err);
  }
}

function getSelfMemberStatus() {
  const uid = myUid();
  return state.members.find((m) => m.userId === uid) || null;
}

function getPartnerMemberStatus() {
  const uid = myUid();
  const linkedPartnerUid = String(state.profile?.partnerUid || "").trim();
  if (linkedPartnerUid) {
    const exact = state.members.find((m) => m.userId === linkedPartnerUid);
    if (exact) return exact;
  }
  return state.members.find((m) => m.userId && m.userId !== uid) || null;
}

const MAX_AVATAR_BASE64_CHARS = 120000;

/**
 * Centralized identity reader for Ajustes, Chat, and Couple views.
 * Always resolves displayName, partnerUid, photoUrl, and bounded avatarBase64 (<= 120000 chars).
 */
function getUnifiedIdentity(role = "partner") {
  const uid = myUid();
  if (role === "self") {
    const selfStatus = getSelfMemberStatus();
    const cachedSelf = loadCachedSelfAvatar();
    const rawB64 = selfStatus?.avatarBase64 || state.profile?.avatarBase64 || cachedSelf?.avatarBase64 || null;
    const avatarBase64 = rawB64 ? sanitizeBase64(rawB64).slice(0, MAX_AVATAR_BASE64_CHARS) : null;
    const userPhoto = typeof state.user?.photoURL === "string" && /^https?:\/\//i.test(state.user.photoURL) ? state.user.photoURL.trim() : null;
    const photoUrl = selfStatus?.photoUrl || state.profile?.photoUrl || cachedSelf?.photoUrl || userPhoto || null;
    const displayName = String(
      selfStatus?.displayName || state.profile?.boyfriendName || state.user?.displayName || "Tú"
    ).trim().slice(0, 60);
    return { uid, displayName, partnerUid: "", photoUrl, avatarBase64 };
  }
  const partnerStatus = getPartnerMemberStatus();
  const cachedPartner = loadCachedPartnerAvatar();
  const rawB64 = partnerStatus?.avatarBase64 || cachedPartner?.avatarBase64 || null;
  const avatarBase64 = rawB64 ? sanitizeBase64(rawB64).slice(0, MAX_AVATAR_BASE64_CHARS) : null;
  const photoUrl = partnerStatus?.photoUrl || cachedPartner?.photoUrl || null;
  const partnerUid = String(partnerStatus?.userId || state.profile?.partnerUid || "").trim();
  const selfStatus = getSelfMemberStatus();
  const myName = String(selfStatus?.displayName || state.profile?.boyfriendName || "").trim();
  const nick = String(state.profile?.girlfriendNickname || "").trim();
  const livePartnerName = String(partnerStatus?.displayName || "").trim();
  const storedPartnerName = String(state.profile?.girlfriendName || "").trim();
  const displayName = (
    nick ||
    (livePartnerName && livePartnerName !== myName ? livePartnerName : "") ||
    (storedPartnerName && storedPartnerName !== myName ? storedPartnerName : "") ||
    (state.lang === "en" ? "My love" : "Mi amor")
  ).slice(0, 60);
  return { uid: partnerUid, displayName, partnerUid, photoUrl, avatarBase64 };
}

function getUnifiedSelfAvatar() {
  const { avatarBase64, photoUrl } = getUnifiedIdentity("self");
  return { avatarBase64, photoUrl };
}

function getUnifiedPartnerAvatar() {
  const { avatarBase64, photoUrl } = getUnifiedIdentity("partner");
  return { avatarBase64, photoUrl };
}

function getChatPartnerName() {
  return getUnifiedIdentity("partner").displayName;
}

function getChatPresenceInfo() {
  const isEn = state.lang === "en";
  const uid = myUid();
  const linkedPartnerUid = String(state.profile?.partnerUid || "").trim();
  const partner = getPartnerMemberStatus();
  const isVerifiedPartner = Boolean(
    partner &&
    partner.userId &&
    partner.userId !== uid &&
    (!linkedPartnerUid || partner.userId === linkedPartnerUid)
  );
  const now = Date.now();
  const isTyping = Boolean(isVerifiedPartner && Number(partner.typingUntilMillis || 0) > now);
  const isOnline = Boolean(
    isVerifiedPartner &&
    partner.onlineNow === true &&
    now - Number(partner.lastActiveAtMillis || 0) < 150000
  );
  if (isTyping) {
    return { isTyping: true, isOnline: true, text: isEn ? "typing… ✍️" : "escribiendo… ✍️" };
  }
  if (isOnline) {
    const moodPart = `${partner?.moodEmoji || "💞"} ${partner?.moodLabel || ""}`.trim();
    return {
      isTyping: false,
      isOnline: true,
      text: isEn ? `Online · ${moodPart}` : `En línea · ${moodPart}`
    };
  }
  if (isVerifiedPartner && Number(partner.lastActiveAtMillis || 0) > 0) {
    const last = formatLastSeen(partner.lastActiveAtMillis, state.lang);
    return {
      isTyping: false,
      isOnline: false,
      text: isEn ? `last seen ${last}` : `últ. vez ${last}`
    };
  }
  if (isVerifiedPartner && (partner.moodEmoji || partner.moodLabel)) {
    return {
      isTyping: false,
      isOnline: false,
      text: `${partner.moodEmoji || ""} ${partner.moodLabel || ""}`.trim()
    };
  }
  return {
    isTyping: false,
    isOnline: false,
    text: isEn ? "Private love room" : "Sala privada de amor"
  };
}

function updateChatPresenceDomOnly() {
  if (state.tab !== "chat") return;
  const elPres = document.getElementById("chat-presence-text");
  const elDot = document.getElementById("chat-partner-online-dot");
  const elBubble = document.getElementById("chat-typing-bubble");
  const info = getChatPresenceInfo();
  if (elPres) {
    elPres.textContent = info.text;
    elPres.classList.toggle("is-active", info.isTyping || info.isOnline);
  }
  if (elDot) elDot.style.display = info.isOnline || info.isTyping ? "block" : "none";
  if (elBubble) elBubble.classList.toggle("is-visible", info.isTyping);
}

function ensureChatPresenceTimer() {
  if (state.tab === "chat") {
    if (!state.chat.presenceTimerId) {
      state.chat.presenceTimerId = setInterval(updateChatPresenceDomOnly, 1000);
    }
  } else if (state.chat.presenceTimerId) {
    clearInterval(state.chat.presenceTimerId);
    state.chat.presenceTimerId = null;
  }
}

async function updateMyPresence(patch = {}) {
  if (!isCloudReady()) return false;
  const uid = myUid();
  const coupleId = state.profile.coupleId;
  if (!uid || !coupleId) return false;
  try {
    const { db, fsMod } = state.fb;
    const payload = { updatedAt: fsMod.serverTimestamp() };
    if (typeof patch.onlineNow === "boolean") payload.onlineNow = patch.onlineNow;
    if (typeof patch.lastActiveAtMillis === "number") payload.lastActiveAtMillis = Math.max(0, Math.floor(patch.lastActiveAtMillis));
    if (typeof patch.typingUntilMillis === "number") payload.typingUntilMillis = Math.max(0, Math.floor(patch.typingUntilMillis));
    if (typeof patch.lastReadChatMillis === "number") payload.lastReadChatMillis = Math.max(0, Math.floor(patch.lastReadChatMillis));
    if (typeof patch.readReceiptsEnabled === "boolean") payload.readReceiptsEnabled = patch.readReceiptsEnabled;
    if (Object.prototype.hasOwnProperty.call(patch, "avatarBase64")) payload.avatarBase64 = patch.avatarBase64;
    if (Object.prototype.hasOwnProperty.call(patch, "photoUrl")) payload.photoUrl = patch.photoUrl;
    if (typeof patch.latitude === "number" && Number.isFinite(patch.latitude)) {
      payload.latitude = Math.max(-90, Math.min(90, patch.latitude));
    }
    if (typeof patch.longitude === "number" && Number.isFinite(patch.longitude)) {
      payload.longitude = Math.max(-180, Math.min(180, patch.longitude));
    }
    if (Object.prototype.hasOwnProperty.call(patch, "cityLabel")) {
      payload.cityLabel = patch.cityLabel ? String(patch.cityLabel).trim().slice(0, 80) : null;
    }
    if (typeof patch.locationShared === "boolean") payload.locationShared = patch.locationShared;
    if (typeof patch.locationUpdatedAtMillis === "number" && Number.isFinite(patch.locationUpdatedAtMillis)) {
      payload.locationUpdatedAtMillis = Math.max(0, Math.floor(patch.locationUpdatedAtMillis));
    }
    if (patch.lastHugAtNow) payload.lastHugAt = fsMod.serverTimestamp();

    const keys = Object.keys(payload);
    if (keys.length <= 1) return true;

    const ref = fsMod.doc(db, "couples", coupleId, "members", uid);
    const snap = await fsMod.getDoc(ref);
    if (snap.exists()) {
      await fsMod.updateDoc(ref, payload);
    } else {
      const displayName = (state.user?.displayName || state.profile?.boyfriendName || "Tú").slice(0, 60);
      await fsMod.setDoc(ref, {
        userId: uid,
        memberUids: memberUids(),
        displayName,
        moodEmoji: "💞",
        moodLabel: "Aquí contigo",
        locationShared: false,
        createdAt: fsMod.serverTimestamp(),
        ...payload
      });
    }
    return true;
  } catch (err) {
    console.warn("updateMyPresence skipped:", err);
    return false;
  }
}

function loadCachedSelfAvatar() {
  try {
    const raw = localStorage.getItem(SELF_AVATAR_CACHE_KEY);
    if (!raw) return null;
    const parsed = JSON.parse(raw);
    if (parsed && (parsed.avatarBase64 || parsed.photoUrl)) return parsed;
  } catch { /* ignore */ }
  return null;
}

function saveCachedSelfAvatar(avatarBase64, photoUrl) {
  try {
    const cleanB64 = avatarBase64 ? sanitizeBase64(avatarBase64) : "";
    const safeB64 = cleanB64 && cleanB64.length <= 120000 ? cleanB64 : null;
    const safeUrl = typeof photoUrl === "string" && /^https?:\/\//i.test(photoUrl) ? photoUrl.trim().slice(0, 500) : null;
    if (!safeB64 && !safeUrl) {
      localStorage.removeItem(SELF_AVATAR_CACHE_KEY);
      return;
    }
    localStorage.setItem(SELF_AVATAR_CACHE_KEY, JSON.stringify({
      avatarBase64: safeB64,
      photoUrl: safeUrl,
      updatedAtMs: Date.now()
    }));
  } catch { /* ignore */ }
}

function compressAvatarFile(file) {
  return new Promise((resolve, reject) => {
    if (!file || !/^image\//i.test(file.type || "")) {
      reject(new Error("Selecciona una imagen válida."));
      return;
    }
    const reader = new FileReader();
    reader.onerror = () => reject(new Error("No se pudo leer la imagen."));
    reader.onload = () => {
      const img = new Image();
      img.onerror = () => reject(new Error("Formato de imagen no compatible."));
      img.onload = () => {
        const sides = [220, 180, 148, 120, 96];
        const qualities = [0.78, 0.64, 0.5, 0.38];
        for (const maxSide of sides) {
          const scale = Math.min(1, maxSide / Math.max(img.width || 1, img.height || 1));
          const w = Math.max(1, Math.round((img.width || maxSide) * scale));
          const h = Math.max(1, Math.round((img.height || maxSide) * scale));
          const canvas = document.createElement("canvas");
          canvas.width = w;
          canvas.height = h;
          const ctx = canvas.getContext("2d");
          ctx.drawImage(img, 0, 0, w, h);
          for (const q of qualities) {
            const b64 = (canvas.toDataURL("image/jpeg", q).split(",")[1] || "").trim();
            if (b64 && b64.length <= 120000) {
              resolve(b64);
              return;
            }
          }
        }
        reject(new Error("La imagen sigue siendo demasiado grande (> 120000 chars). Elige otra."));
      };
      img.src = String(reader.result || "");
    };
    reader.readAsDataURL(file);
  });
}

async function updateMyAvatarInCloud(avatarBase64, photoUrl = null) {
  const uid = myUid();
  const rawB64 = avatarBase64 ? sanitizeBase64(avatarBase64) : "";
  if (rawB64 && rawB64.length > 120000) {
    playSound("ERROR");
    showToast("La imagen supera el límite permitido (120000 chars).");
    return;
  }
  const cleanB64 = rawB64 || null;
  const cleanUrl = typeof photoUrl === "string" && /^https?:\/\//i.test(photoUrl) ? photoUrl.trim().slice(0, 500) : null;
  saveCachedSelfAvatar(cleanB64, cleanUrl);
  const idx = state.members.findIndex((m) => m.userId === uid);
  if (idx >= 0) {
    state.members[idx] = { ...state.members[idx], avatarBase64: cleanB64, photoUrl: cleanUrl };
  } else if (uid) {
    state.members.push({ userId: uid, displayName: state.user?.displayName || state.profile?.boyfriendName || "Tú", avatarBase64: cleanB64, photoUrl: cleanUrl });
  }
  if (state.profile) {
    state.profile = { ...state.profile, avatarBase64: cleanB64, photoUrl: cleanUrl };
  }
  persistCache();
  render();
  if (isCloudReady() && uid) {
    const { db, fsMod } = state.fb;
    const coupleId = resolveCoupleDocId(state.profile?.coupleId || "");
    let ok = false;
    // Always mirror to users/{uid} so Ajustes, Tu UID directo, and future rooms share one source.
    try {
      await fsMod.setDoc(
        fsMod.doc(db, "users", uid),
        {
          userId: uid,
          avatarBase64: cleanB64,
          photoUrl: cleanUrl,
          updatedAt: fsMod.serverTimestamp()
        },
        { merge: true }
      );
      ok = true;
    } catch (err) {
      console.warn("users avatar mirror failed:", err);
    }
    if (coupleId) {
      try {
        await fsMod.setDoc(
          fsMod.doc(db, "couples", coupleId, "members", uid),
          {
            userId: uid,
            avatarBase64: cleanB64,
            photoUrl: cleanUrl,
            updatedAt: fsMod.serverTimestamp()
          },
          { merge: true }
        );
        ok = true;
      } catch (err) {
        console.warn("members avatar merge failed:", err);
      }
    }
    if (ok) {
      playSound("SUCCESS");
      showToast(cleanB64 ? "Foto de perfil actualizada ✨" : "Foto de perfil restaurada");
    } else {
      showToast("Foto guardada localmente; se sincronizará al conectar.");
    }
  } else {
    showToast(cleanB64 ? "Foto guardada localmente ✨" : "Foto restaurada");
  }
}

function computeDistanceKmWeb(lat1, lon1, lat2, lon2) {
  if (![lat1, lon1, lat2, lon2].every((n) => typeof n === "number" && Number.isFinite(n))) return null;
  const R = 6371;
  const toRad = (deg) => (deg * Math.PI) / 180;
  const dLat = toRad(lat2 - lat1);
  const dLon = toRad(lon2 - lon1);
  const a = Math.sin(dLat / 2) ** 2 + Math.cos(toRad(lat1)) * Math.cos(toRad(lat2)) * Math.sin(dLon / 2) ** 2;
  return R * 2 * Math.atan2(Math.sqrt(a), Math.sqrt(1 - a));
}

function requestPositionPromise(opts) {
  return new Promise((resolve, reject) => {
    navigator.geolocation.getCurrentPosition(resolve, reject, opts);
  });
}

async function captureAndSyncWebGps() {
  if (state.gps.loading) return;
  if (!navigator.geolocation) {
    state.gps.error = "Este navegador no soporta geolocalización.";
    render();
    return;
  }
  state.gps.loading = true;
  state.gps.error = "";
  render();
  try {
    let pos;
    try {
      pos = await requestPositionPromise({ enableHighAccuracy: true, timeout: 12000, maximumAge: 60000 });
    } catch (firstErr) {
      if (firstErr?.code === 1) throw firstErr;
      // Fallback to faster low-accuracy fix if high-accuracy times out
      pos = await requestPositionPromise({ enableHighAccuracy: false, timeout: 10000, maximumAge: 180000 });
    }
    const lat = Number(pos.coords?.latitude);
    const lng = Number(pos.coords?.longitude);
    const accuracy = Math.round(Number(pos.coords?.accuracy || 0));
    const now = Date.now();
    state.gps = { loading: false, error: "", accuracy, lastAtMs: now };
    const uid = myUid();
    const cityLabel = `${lat.toFixed(3)}, ${lng.toFixed(3)}`;
    const idx = state.members.findIndex((m) => m.userId === uid);
    if (idx >= 0) {
      state.members[idx] = { ...state.members[idx], latitude: lat, longitude: lng, cityLabel, locationShared: true, locationUpdatedAtMillis: now };
    }
    persistCache();
    render();
    if (isCloudReady()) {
      await updateMyPresence({
        latitude: lat,
        longitude: lng,
        cityLabel,
        locationShared: true,
        locationUpdatedAtMillis: now
      });
    }
    playSound("SUCCESS");
    showToast(`Ubicación actualizada (±${accuracy} m) 📍`);
  } catch (err) {
    const code = Number(err?.code || 0);
    const msg = code === 1
      ? "Permiso de ubicación denegado. Actívalo en el navegador."
      : code === 2
        ? "Señal GPS no disponible en este momento."
        : code === 3
          ? "Tiempo de espera agotado al obtener GPS. Reintenta al aire libre."
          : "No se pudo obtener tu ubicación.";
    state.gps = { ...state.gps, loading: false, error: msg };
    playSound("ERROR");
    showToast(msg);
    render();
  }
}

function setTypingActive(active) {
  if (state.chat.typingIdleTimerId) {
    clearTimeout(state.chat.typingIdleTimerId);
    state.chat.typingIdleTimerId = null;
  }
  if (!isCloudReady()) return;
  const now = Date.now();
  if (active) {
    state.chat.typingIdleTimerId = setTimeout(() => {
      state.chat.typingIdleTimerId = null;
      setTypingActive(false);
    }, 3500);
    if (now - state.chat.lastTypingWriteMs < 2000) return;
    state.chat.lastTypingWriteMs = now;
  } else {
    if (state.chat.lastTypingWriteMs === 0) return;
    state.chat.lastTypingWriteMs = 0;
  }
  updateMyPresence({
    onlineNow: true,
    lastActiveAtMillis: now,
    typingUntilMillis: active ? now + 5000 : 0
  });
}

function markLatestPartnerMessagesRead() {
  if (!state.prefs.readReceiptsEnabled || !isCloudReady()) return;
  const uid = myUid();
  let latestTs = 0;
  for (const m of state.messages) {
    if (m.senderUid && m.senderUid !== uid) {
      const ts = Number(m.createdAtMs || 0);
      if (ts > latestTs) latestTs = ts;
    }
  }
  if (latestTs > 0 && latestTs > state.chat.lastReadSentMs) {
    state.chat.lastReadSentMs = latestTs;
    updateMyPresence({
      lastReadChatMillis: latestTs,
      readReceiptsEnabled: true
    });
  }
}

async function setReadReceiptsEnabled(enabled) {
  state.prefs.readReceiptsEnabled = Boolean(enabled);
  savePrefs(state.prefs);
  playSound("SWITCH_TOGGLE");
  const idx = state.members.findIndex((m) => m.userId === myUid());
  if (idx >= 0) state.members[idx].readReceiptsEnabled = Boolean(enabled);
  render();
  if (isCloudReady()) {
    await updateMyPresence({ readReceiptsEnabled: Boolean(enabled) });
    if (enabled) markLatestPartnerMessagesRead();
  }
}

async function sendVirtualHugWithReply() {
  const isEn = state.lang === "en";
  const hugText = isEn
    ? "🫂 Hug returned with all my love! 💖"
    : "🫂 ¡Abrazo devuelto con todo mi amor! 💖";
  const ok = await sendChatMessage({
    text: hugText,
    stickerEmoji: "🫂",
    msgType: "hug"
  });
  if (ok && isCloudReady()) {
    await updateMyPresence({ lastHugAtNow: true });
  }
  return ok;
}

// ---------------------------------------------------------------------------
// Persistent Offline Chat Outbox (Tap-to-Retry + Zero-Duplicate Dedup)
// ---------------------------------------------------------------------------
const CHAT_OUTBOX_KEY = "amor_diario_chat_outbox_v1";
let _flushingOutbox = false;

function loadChatOutbox() {
  try {
    const raw = localStorage.getItem(CHAT_OUTBOX_KEY);
    if (!raw) return [];
    const parsed = JSON.parse(raw);
    return Array.isArray(parsed) ? parsed.filter((m) => m && m.id && m.coupleId && m.senderUid) : [];
  } catch {
    return [];
  }
}

function saveChatOutbox(items) {
  try {
    const trimmed = Array.isArray(items) ? items.slice(-40) : [];
    localStorage.setItem(CHAT_OUTBOX_KEY, JSON.stringify(trimmed));
  } catch {
    // ignore quota errors
  }
}

function getScopedOutboxItems() {
  const uid = myUid();
  const coupleId = state.profile?.coupleId || "preview";
  return loadChatOutbox().filter((m) => m.senderUid === uid && m.coupleId === coupleId);
}

function upsertChatOutboxItem(item) {
  const all = loadChatOutbox().filter((m) => m.id !== item.id);
  all.push({ ...item });
  saveChatOutbox(all);
}

function removeChatOutboxItem(msgId) {
  const all = loadChatOutbox().filter((m) => m.id !== msgId);
  saveChatOutbox(all);
}

function mergeMessagesWithOutbox(serverList) {
  const base = Array.isArray(serverList) ? serverList : [];
  const serverIds = new Set(base.map((m) => m?.id).filter(Boolean));
  const pending = getScopedOutboxItems().filter((m) => {
    if (serverIds.has(m.id)) {
      removeChatOutboxItem(m.id);
      return false;
    }
    return true;
  });
  return [...base, ...pending].slice(-200);
}

function buildChatCloudPayload(localMsg) {
  const payload = {
    coupleId: localMsg.coupleId,
    senderUid: localMsg.senderUid,
    senderName: localMsg.senderName,
    memberUids: Array.isArray(localMsg.memberUids) && localMsg.memberUids.length
      ? localMsg.memberUids
      : memberUids(),
    messageText: localMsg.messageText,
    msgType: localMsg.msgType,
    heartReaction: false,
    createdAt: state.fb.fsMod.serverTimestamp(),
    updatedAt: state.fb.fsMod.serverTimestamp()
  };
  if (localMsg.stickerEmoji) payload.stickerEmoji = localMsg.stickerEmoji;
  if (localMsg.audioBase64) payload.audioBase64 = localMsg.audioBase64;
  if (localMsg.audioDurationSec !== null && localMsg.audioDurationSec !== undefined) {
    payload.audioDurationSec = localMsg.audioDurationSec;
  }
  if (localMsg.imageBase64) payload.imageBase64 = localMsg.imageBase64;
  if (localMsg.mediaUrl) payload.mediaUrl = localMsg.mediaUrl;
  if (localMsg.replyToId) payload.replyToId = localMsg.replyToId;
  if (localMsg.replyToSenderName) payload.replyToSenderName = localMsg.replyToSenderName;
  if (localMsg.replyToPreview) payload.replyToPreview = localMsg.replyToPreview;
  return payload;
}

async function deliverChatMessageToCloud(localMsg, { silentErrorToast = false } = {}) {
  if (!isCloudReady()) return false;
  if (!state.online) {
    localMsg._localPending = false;
    localMsg._localFailed = true;
    localMsg._localQueuedOffline = true;
    upsertChatOutboxItem(localMsg);
    state.messages = mergeMessagesWithOutbox(state.messages.filter((m) => m.id !== localMsg.id));
    if (state.tab === "chat") render();
    return false;
  }
  localMsg._localPending = true;
  localMsg._localFailed = false;
  localMsg._localQueuedOffline = false;
  upsertChatOutboxItem(localMsg);
  if (state.tab === "chat") render();
  try {
    const { db, fsMod } = state.fb;
    const payload = buildChatCloudPayload(localMsg);
    await fsMod.setDoc(fsMod.doc(db, "couples", localMsg.coupleId, "messages", localMsg.id), payload);
    localMsg._localPending = false;
    localMsg._localFailed = false;
    localMsg._localQueuedOffline = false;
    removeChatOutboxItem(localMsg.id);
    state.syncError = null;
    persistCache();
    if (state.tab === "chat") render();
    return true;
  } catch (err) {
    console.warn("Send chat failed:", err);
    localMsg._localPending = false;
    localMsg._localFailed = true;
    upsertChatOutboxItem(localMsg);
    if (!silentErrorToast) {
      playSound("ERROR");
      state.syncError = describeFirebaseError(err, "messages_write");
      showToast(state.lang === "en"
        ? "Saved in offline queue · Tap Retry to resend"
        : "Guardado en cola · Toca Reintentar para reenviar");
    }
    persistCache();
    if (state.tab === "chat") render();
    return false;
  }
}

async function retryChatOutboxMessage(msgId) {
  const target = getScopedOutboxItems().find((m) => m.id === msgId) ||
    state.messages.find((m) => m.id === msgId && (m._localFailed || m._localQueuedOffline));
  if (!target) return;
  playSound("TAP");
  const ok = await deliverChatMessageToCloud(target, { silentErrorToast: false });
  if (ok) {
    playSound("MSG_SENT");
    showToast(state.lang === "en" ? "Message sent ✓" : "Mensaje enviado ✓");
  }
}

function discardChatOutboxMessage(msgId) {
  playSound("TAP");
  removeChatOutboxItem(msgId);
  state.messages = state.messages.filter((m) => m.id !== msgId);
  persistCache();
  render();
}

async function flushChatOutboxQueue() {
  if (_flushingOutbox || !isCloudReady() || !state.online) return;
  const queue = getScopedOutboxItems();
  if (!queue.length) return;
  _flushingOutbox = true;
  let sentCount = 0;
  try {
    for (const item of queue) {
      if (!state.online) break;
      const ok = await deliverChatMessageToCloud(item, { silentErrorToast: true });
      if (ok) sentCount += 1;
    }
  } finally {
    _flushingOutbox = false;
  }
  if (sentCount > 0) {
    playSound("MSG_SENT");
    showToast(state.lang === "en"
      ? `${sentCount} queued message(s) sent ✓`
      : `${sentCount} mensaje(s) de la cola enviado(s) ✓`);
  }
}

async function sendChatMessage(rawTextOrOpts, legacyStickerEmoji = null) {
  const opts = typeof rawTextOrOpts === "object" && rawTextOrOpts !== null
    ? rawTextOrOpts
    : { text: rawTextOrOpts, stickerEmoji: legacyStickerEmoji };

  if (state.chat.isSendCooldown) return false;
  const cleanText = String(opts.text || "").trim().slice(0, 4000);
  const stickerEmoji = opts.stickerEmoji ? String(opts.stickerEmoji).slice(0, 32) : null;
  const audioBase64 = opts.audioBase64 ? sanitizeBase64(opts.audioBase64).slice(0, MAX_VOICE_BASE64) : null;
  const audioDurationSec = typeof opts.audioDurationSec === "number"
    ? Math.max(0, Math.min(120, Math.floor(opts.audioDurationSec)))
    : null;
  const imageBase64 = opts.imageBase64 ? sanitizeBase64(opts.imageBase64).slice(0, MAX_IMAGE_BASE64) : null;
  const mediaUrl = opts.mediaUrl ? String(opts.mediaUrl).trim().slice(0, 500) : null;

  if (!cleanText && !stickerEmoji && !audioBase64 && !imageBase64) return false;

  const allowedTypes = new Set(["text", "letter", "quiz", "voice", "hug", "call_invite", "sticker", "karaoke", "plan", "fitness", "noteit", "video_call", "voice_call"]);
  let msgType = opts.msgType && allowedTypes.has(opts.msgType) ? opts.msgType : (stickerEmoji && !cleanText ? "sticker" : "text");
  const finalText = cleanText || stickerEmoji || (msgType === "noteit" ? "🎨 Dibujo NoteIt" : "");

  const reply = opts.skipReply ? null : state.chat.replyingTo;
  const replyToId = reply?.id ? String(reply.id).trim().slice(0, 128) : null;
  const replyToSenderName = reply?.senderName ? String(reply.senderName).trim().slice(0, 60) : null;
  const replyToPreview = reply ? buildReplyPreview(reply, state.lang).slice(0, 160) : null;

  state.chat.isSendCooldown = true;
  state.chat.lastActionSentBySelf = true;
  setTypingActive(false);

  const uid = myUid();
  const senderName = (state.user?.displayName || state.profile?.boyfriendName || t(state.lang, "weeklyMine")).trim().slice(0, 60) || "Tú";
  const coupleId = state.profile?.coupleId || "preview";
  const msgId = makeLocalId("msg");
  const now = Date.now();

  const localMsg = {
    id: msgId,
    coupleId,
    senderUid: uid,
    senderName,
    memberUids: memberUids(),
    messageText: finalText,
    stickerEmoji,
    msgType,
    audioBase64,
    audioDurationSec,
    imageBase64,
    mediaUrl,
    replyToId,
    replyToSenderName,
    replyToPreview,
    heartReaction: false,
    reactionEmoji: null,
    createdAtMs: now,
    _localPending: true
  };
  state.chat.replyingTo = null;
  state.chat.activeReactionPickerId = null;
  state.chat.unreadWhileScrolledUp = 0;
  if (!state.chat.enteringMsgMap) state.chat.enteringMsgMap = new Map();
  if (!state.chat.enteringMsgIds) state.chat.enteringMsgIds = new Set();
  if (!state.chat.recentLocalSentKeys) state.chat.recentLocalSentKeys = [];
  state.chat.recentLocalSentKeys.push({
    fp: `${uid}|${msgType}|${String(finalText || stickerEmoji || "").trim().slice(0, 40)}`,
    ts: now
  });
  if (isAnimationsEnabled()) {
    state.chat.enteringMsgIds.add(msgId);
    state.chat.enteringMsgMap.set(msgId, performance.now());
    setTimeout(() => {
      state.chat.enteringMsgIds?.delete(msgId);
      state.chat.enteringMsgMap?.delete(msgId);
    }, 700);
  }
  state.messages = [...state.messages, localMsg].slice(-200);
  persistCache();
  render();
  const sendBtn = document.getElementById("chat-send-mic-btn");
  if (sendBtn && isAnimationsEnabled()) {
    sendBtn.classList.remove("is-sending-pop");
    void sendBtn.offsetWidth;
    sendBtn.classList.add("is-sending-pop");
    setTimeout(() => sendBtn.classList.remove("is-sending-pop"), 320);
  }
  scrollChatToBottom();

  setTimeout(() => { state.chat.isSendCooldown = false; }, 260);

  const isLetterSent = msgType === "letter" || String(finalText || "").startsWith("[CARTA_ROMANTICA]:");
  playSound(
    msgType === "hug"
      ? "HEARTBEAT"
      : msgType === "voice"
        ? "WHISPER"
        : isLetterSent
          ? "LETTER_SENT"
          : "MSG_SENT"
  );
  if (msgType !== "text") triggerHeartPulse();
  if (msgType === "text") {
    maybeTriggerEasterEggChatEffect(finalText);
  }

  if (isCloudReady()) {
    deliverChatMessageToCloud(localMsg, { silentErrorToast: false });
  } else {
    setTimeout(() => {
      localMsg._localPending = false;
      persistCache();
      if (state.tab === "chat") render();
    }, 300);
  }
  showToast(state.online
    ? t(state.lang, "chatSentToast")
    : (state.lang === "en" ? "Offline · Queued for retry" : "Sin conexión · Guardado en cola"));
  return true;
}

async function reactToChatMessage(msg, emoji) {
  if (!msg || !msg.id) return;
  const currentEmoji = msg.reactionEmoji || (msg.heartReaction ? "❤️" : null);
  const nextEmoji = currentEmoji === emoji ? null : String(emoji || "").trim().slice(0, 16) || null;
  const nextHeart = nextEmoji !== null;

  msg.heartReaction = nextHeart;
  msg.reactionEmoji = nextEmoji;
  state.chat.activeReactionPickerId = null;

  if (nextHeart && (nextEmoji === "❤️" || nextEmoji === "🫂" || nextEmoji === "🥰")) {
    playSound("HEARTBEAT");
    triggerHeartPulse();
  } else {
    playSound("CHAT_REACTION");
  }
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
      state.syncError = null;
    } catch (err) {
      console.warn("React chat failed:", err);
      playSound("ERROR");
      state.syncError = describeFirebaseError(err, "messages_react");
      showToast(`${state.syncError.code}: ${state.syncError.message}`);
      render();
    }
  }
}

async function toggleChatHeart(msg) {
  const current = msg?.reactionEmoji || (msg?.heartReaction ? "❤️" : null);
  await reactToChatMessage(msg, current === null ? "❤️" : current);
}

const CHAT_POLL_PREFIX = "[ENCUESTA_CHAT]:";
const CHAT_POLL_VOTE_CATEGORY = "chat_poll_vote";
const DAILY_CHAT_POLL_PRESETS = [
  {
    kind: "challenge",
    q: "Mini reto de hoy: ¿qué plan nos recarga más?",
    opts: ["Noche de película y manta", "Llamada con cena juntos", "Paseo sorpresa al atardecer"]
  },
  {
    kind: "poll",
    q: "¿Qué nos antojamos hoy?",
    opts: ["Pizza casera", "Tacos o sushi", "Postre y café"]
  },
  {
    kind: "challenge",
    q: "Reto rápido: ¿qué canción define nuestro día?",
    opts: ["Algo tranquilo y romántico", "Un temazo para bailar", "Nostalgia de la buena"]
  }
];

function parseChatPollMessage(rawText) {
  const trimmed = String(rawText || "").trim();
  if (!trimmed.startsWith(CHAT_POLL_PREFIX)) return null;
  try {
    const obj = JSON.parse(trimmed.slice(CHAT_POLL_PREFIX.length).trim());
    const id = String(obj?.id || "").trim().slice(0, 64);
    const q = String(obj?.q || "").trim().slice(0, 180);
    const kind = obj?.kind === "challenge" ? "challenge" : "poll";
    const opts = Array.isArray(obj?.opts)
      ? obj.opts.map((x) => String(x || "").trim().slice(0, 80)).filter(Boolean).slice(0, 4)
      : [];
    if (!id || !q || opts.length < 2) return null;
    return { id, kind, q, opts };
  } catch {
    return null;
  }
}

function getChatPollVoteDocId(pollId, uid) {
  const safePoll = String(pollId || "").replace(/[^a-zA-Z0-9_-]/g, "").slice(0, 48);
  const safeUid = String(uid || "").replace(/[^a-zA-Z0-9_-]/g, "").slice(0, 48);
  return `pollvote_${safePoll}_${safeUid}`;
}

async function voteChatPollInCloud(pollId, optionIndex) {
  const uid = myUid();
  if (!pollId || !uid) return;
  const idx = Math.max(0, Math.min(9, Number(optionIndex) || 0));
  const docId = getChatPollVoteDocId(pollId, uid);
  const coupleId = resolveCoupleDocId(state.profile?.coupleId || "");
  const existing = state.memories.find((m) => m.id === docId);
  const optimistic = {
    id: docId,
    coupleId: coupleId || "local",
    authorUid: uid,
    memberUids: getMemberUids(),
    memoryType: "quiz",
    title: "Voto encuesta",
    body: String(idx),
    category: CHAT_POLL_VOTE_CATEGORY,
    emoji: String(pollId).slice(0, 16),
    eventTimestamp: Date.now()
  };
  if (existing) {
    Object.assign(existing, { body: String(idx), emoji: String(pollId).slice(0, 16), eventTimestamp: Date.now() });
  } else {
    state.memories.push(optimistic);
  }
  playSound("CHIP_SELECT");
  persistCache();
  render();

  if (isCloudReady() && coupleId) {
    try {
      const { db, fsMod } = state.fb;
      const ref = fsMod.doc(db, "couples", coupleId, "memories", docId);
      if (existing) {
        await fsMod.updateDoc(ref, {
          title: "Voto encuesta",
          body: String(idx),
          category: CHAT_POLL_VOTE_CATEGORY,
          emoji: String(pollId).slice(0, 16),
          updatedAt: fsMod.serverTimestamp()
        });
      } else {
        await fsMod.setDoc(ref, {
          coupleId,
          authorUid: uid,
          memberUids: getMemberUids(),
          memoryType: "quiz",
          title: "Voto encuesta",
          body: String(idx),
          category: CHAT_POLL_VOTE_CATEGORY,
          emoji: String(pollId).slice(0, 16),
          createdAt: fsMod.serverTimestamp(),
          updatedAt: fsMod.serverTimestamp()
        });
      }
    } catch (err) {
      console.warn("voteChatPollInCloud error:", err);
      playSound("ERROR");
      showToast(state.lang === "en" ? "Could not save vote. Try again." : "No se pudo guardar tu voto. Intenta de nuevo.");
    }
  }
}

function renderChatPollCard(poll, uid, partnerName, isEn) {
  const votes = state.memories.filter((m) => m.category === CHAT_POLL_VOTE_CATEGORY && m.emoji === poll.id);
  const counts = new Array(poll.opts.length).fill(0);
  let myVote = null;
  let partnerVote = null;
  votes.forEach((v) => {
    const idx = Number.parseInt(String(v.body || "").trim(), 10);
    if (!Number.isFinite(idx) || idx < 0 || idx >= counts.length) return;
    counts[idx] += 1;
    if (v.authorUid === uid) myVote = idx;
    else partnerVote = idx;
  });
  const total = counts.reduce((a, b) => a + b, 0);
  const isChallenge = poll.kind === "challenge";

  return el("div", { class: "chat-poll-card", "data-testid": `chat_poll_card_${poll.id}` }, [
    el("div", { class: "chat-poll-head" }, [
      el("span", {
        class: "chat-poll-badge",
        text: isChallenge
          ? (isEn ? "🎯 Daily mini challenge" : "🎯 Mini reto diario")
          : (isEn ? "📊 Quick poll" : "📊 Encuesta rápida")
      }),
      el("span", { class: "chat-poll-count", text: `${total}/2 ${isEn ? "votes" : "votos"}` })
    ]),
    el("div", { class: "chat-poll-question", text: poll.q }),
    el("div", { class: "chat-poll-options" }, poll.opts.map((optLabel, idx) => {
      const c = counts[idx] || 0;
      const pct = total > 0 ? Math.round((c / total) * 100) : 0;
      const isMine = myVote === idx;
      const isPartner = partnerVote === idx;
      const who = [isMine ? (isEn ? "You" : "Tú") : "", isPartner ? (partnerName || (isEn ? "Partner" : "Tu pareja")) : ""].filter(Boolean).join(" · ");
      return el("button", {
        type: "button",
        class: `chat-poll-opt${isMine ? " is-selected" : ""}`,
        "aria-pressed": isMine ? "true" : "false",
        "data-testid": `chat_poll_opt_${poll.id}_${idx}`,
        onclick: (e) => {
          e.stopPropagation();
          voteChatPollInCloud(poll.id, idx);
        }
      }, [
        el("div", { class: "chat-poll-opt-row" }, [
          el("span", { class: "chat-poll-opt-label", text: `${isMine ? "✓ " : ""}${optLabel}` }),
          el("span", { class: "chat-poll-opt-pct", text: `${pct}%` })
        ]),
        total > 0 ? el("div", { class: "chat-poll-bar-track", "aria-hidden": "true" }, [
          el("div", { class: "chat-poll-bar-fill", style: { width: `${pct}%` } })
        ]) : null,
        who ? el("div", { class: "chat-poll-opt-who", text: who }) : null
      ]);
    })),
    (myVote !== null && partnerVote !== null && myVote === partnerVote)
      ? el("div", {
          class: "chat-poll-match",
          text: isEn ? "✨ You both picked the same option!" : "✨ ¡Coincidieron en la misma opción!"
        })
      : null
  ]);
}

function openChatPollCreatorModal() {
  const isEn = state.lang === "en";
  let kind = "poll";
  const qInput = el("input", {
    type: "text",
    class: "input",
    maxlength: 180,
    placeholder: isEn ? "Ask a question or mini challenge..." : "Escribe una pregunta o mini reto...",
    "data-testid": "chat_poll_question_input"
  });
  const o1 = el("input", { type: "text", class: "input", maxlength: 80, placeholder: isEn ? "Option 1" : "Opción 1" });
  const o2 = el("input", { type: "text", class: "input", maxlength: 80, placeholder: isEn ? "Option 2" : "Opción 2" });
  const o3 = el("input", { type: "text", class: "input", maxlength: 80, placeholder: isEn ? "Option 3 (optional)" : "Opción 3 (opcional)" });

  state.modal = {
    type: "custom",
    render: () => {
      const pollChip = el("button", {
        type: "button",
        class: `chip${kind === "poll" ? " active" : ""}`,
        style: { minHeight: "44px" },
        text: isEn ? "📊 Poll" : "📊 Encuesta",
        onclick: () => {
          kind = "poll";
          pollChip.classList.add("active");
          chalChip.classList.remove("active");
        }
      });
      const chalChip = el("button", {
        type: "button",
        class: `chip${kind === "challenge" ? " active" : ""}`,
        style: { minHeight: "44px" },
        text: isEn ? "🎯 Mini challenge" : "🎯 Mini reto",
        onclick: () => {
          kind = "challenge";
          chalChip.classList.add("active");
          pollChip.classList.remove("active");
        }
      });
      return el("div", { class: "modal-card stack-sm", "data-testid": "chat_poll_creator_modal" }, [
        el("h3", { class: "card-title", text: isEn ? "📊 New poll or mini challenge" : "📊 Nueva encuesta o mini reto" }),
        el("div", { class: "chip-row" }, [pollChip, chalChip]),
        el("div", { class: "muted", style: { fontSize: "0.78rem" }, text: isEn ? "Daily presets" : "Atajos del día" }),
        el("div", { class: "stack-sm" }, DAILY_CHAT_POLL_PRESETS.map((p) =>
          el("button", {
            type: "button",
            class: "btn btn-soft btn-sm",
            style: { textAlign: "left", justifyContent: "flex-start", minHeight: "44px" },
            text: `+ ${p.q}`,
            onclick: () => {
              kind = p.kind;
              pollChip.classList.toggle("active", kind === "poll");
              chalChip.classList.toggle("active", kind === "challenge");
              qInput.value = p.q;
              o1.value = p.opts[0] || "";
              o2.value = p.opts[1] || "";
              o3.value = p.opts[2] || "";
            }
          })
        )),
        qInput,
        o1,
        o2,
        o3,
        el("div", { class: "row-gap", style: { justifyContent: "flex-end", marginTop: "4px" } }, [
          el("button", { type: "button", class: "btn btn-ghost", style: { minHeight: "44px" }, text: isEn ? "Cancel" : "Cancelar", onclick: closeModal }),
          el("button", {
            type: "button",
            class: "btn btn-primary",
            style: { minHeight: "44px" },
            "data-testid": "chat_poll_send_button",
            text: isEn ? "Send to chat" : "Enviar al chat",
            onclick: async () => {
              const q = qInput.value.trim();
              const opts = [o1.value, o2.value, o3.value].map((s) => s.trim()).filter(Boolean).slice(0, 4);
              if (q.length < 3 || opts.length < 2) {
                playSound("ERROR");
                showToast(isEn ? "Add a question and at least 2 options." : "Escribe una pregunta y al menos 2 opciones.");
                return;
              }
              const id = `p${Date.now().toString(36)}${Math.random().toString(36).slice(2, 6)}`;
              const payload = `${CHAT_POLL_PREFIX}${JSON.stringify({ id, kind, q, opts })}`;
              closeModal();
              await sendChatMessage({
                text: payload,
                stickerEmoji: kind === "challenge" ? "🎯" : "📊",
                msgType: "quiz"
              });
            }
          })
        ])
      ]);
    }
  };
  renderModal();
}

function getChatEditsMap() {
  const map = new Map();
  for (const mem of state.memories) {
    if (mem.memoryType === "tastes" && mem.category === CHAT_EDIT_CATEGORY && mem.title) {
      const prev = map.get(mem.title);
      if (!prev || (mem.eventTimestamp || 0) >= (prev.eventTimestamp || 0)) {
        map.set(mem.title, mem);
      }
    }
  }
  return map;
}

function normalizeChatBgPreset(raw) {
  const key = String(raw || "").trim().toLowerCase();
  if (key === "night" || key === "sunset" || key === "mesh" || key === "custom") return key;
  return "default";
}

function detectChatBgMime(b64) {
  if (typeof b64 === "string" && b64.startsWith("UklGR")) return "image/webp";
  return "image/jpeg";
}

function sanitizeChatBgBase64(raw) {
  const clean = sanitizeBase64(raw);
  if (!clean || clean.length > MAX_CHAT_BG_BASE64) return null;
  return clean;
}

function loadCachedChatBg() {
  try {
    const raw = localStorage.getItem(CHAT_BG_CACHE_KEY);
    if (!raw) return null;
    const parsed = JSON.parse(raw);
    if (!parsed || typeof parsed !== "object") return null;
    const preset = normalizeChatBgPreset(parsed.preset);
    const b64 = preset === "custom" ? sanitizeChatBgBase64(parsed.imageBase64) : null;
    return {
      preset: preset === "custom" && !b64 ? "default" : preset,
      imageBase64: b64,
      updatedAtMs: Number(parsed.updatedAtMs || 0),
      authorUid: String(parsed.authorUid || ""),
      authorName: String(parsed.authorName || "")
    };
  } catch {
    return null;
  }
}

function saveCachedChatBg(cfg) {
  try {
    if (!cfg || (cfg.preset === "default" && !cfg.updatedAtMs)) {
      localStorage.removeItem(CHAT_BG_CACHE_KEY);
      return;
    }
    const preset = normalizeChatBgPreset(cfg.preset);
    const b64 = preset === "custom" ? sanitizeChatBgBase64(cfg.imageBase64) : null;
    localStorage.setItem(CHAT_BG_CACHE_KEY, JSON.stringify({
      preset: preset === "custom" && !b64 ? "default" : preset,
      imageBase64: b64,
      updatedAtMs: Number(cfg.updatedAtMs || Date.now()),
      authorUid: String(cfg.authorUid || ""),
      authorName: String(cfg.authorName || "").slice(0, 60)
    }));
  } catch {
    // quota fallback: keep preset only
    try {
      const preset = normalizeChatBgPreset(cfg?.preset);
      localStorage.setItem(CHAT_BG_CACHE_KEY, JSON.stringify({
        preset: preset === "custom" ? "default" : preset,
        imageBase64: null,
        updatedAtMs: Number(cfg?.updatedAtMs || Date.now()),
        authorUid: String(cfg?.authorUid || ""),
        authorName: String(cfg?.authorName || "").slice(0, 60)
      }));
    } catch { /* ignore */ }
  }
}

function extractLatestRemoteChatBg(list) {
  if (!Array.isArray(list) || list.length === 0) return null;
  let best = null;
  for (const mem of list) {
    if (!mem || mem.category !== CHAT_BG_CATEGORY || mem.memoryType !== "tastes") continue;
    let parsedBody = {};
    if (typeof mem.body === "string" && mem.body.trim().startsWith("{")) {
      try { parsedBody = JSON.parse(mem.body); } catch { parsedBody = {}; }
    }
    const ts = Number(parsedBody.updatedAtMs || mem.eventTimestamp || mem.updatedAtMs || mem.createdAtMs || 0);
    if (best && ts < best.updatedAtMs) continue;
    const rawPreset = normalizeChatBgPreset(parsedBody.preset || mem.title);
    const b64 = rawPreset === "custom" ? sanitizeChatBgBase64(mem.imageBase64) : null;
    best = {
      preset: rawPreset === "custom" && !b64 ? "default" : rawPreset,
      imageBase64: b64,
      updatedAtMs: ts,
      authorUid: String(mem.authorUid || ""),
      authorName: String(parsedBody.authorName || "").slice(0, 60)
    };
  }
  return best;
}

function getEffectiveChatBg() {
  if (!state.chat.bgState) {
    state.chat.bgState = loadCachedChatBg() || { preset: "default", imageBase64: null, updatedAtMs: 0, authorUid: "", authorName: "" };
  }
  const remote = extractLatestRemoteChatBg(state.memories);
  const local = state.chat.bgState;
  const chosen = (remote && Number(remote.updatedAtMs || 0) >= Number(local?.updatedAtMs || 0))
    ? remote
    : local;
  if (!chosen) return { preset: "default", imageBase64: null, updatedAtMs: 0, authorUid: "", authorName: "" };
  if (chosen.preset === "custom" && (!chosen.imageBase64 || state.chat.bgFailedKey === `${chosen.updatedAtMs}_${chosen.imageBase64.length}`)) {
    return { ...chosen, preset: "default", imageBase64: null };
  }
  return chosen;
}

function compressChatBgFile(file) {
  return new Promise((resolve, reject) => {
    if (!file || !/^image\//i.test(file.type || "")) {
      reject(new Error(state.lang === "en" ? "Select a valid image file." : "Selecciona una imagen válida."));
      return;
    }
    const reader = new FileReader();
    reader.onerror = () => reject(new Error(state.lang === "en" ? "Could not read image." : "No se pudo leer la imagen."));
    reader.onload = () => {
      const img = new Image();
      img.onerror = () => reject(new Error(state.lang === "en" ? "Unsupported image format." : "Formato de imagen no compatible."));
      img.onload = () => {
        const attempts = [
          { maxSide: 720, mime: "image/webp", q: 0.72 },
          { maxSide: 640, mime: "image/webp", q: 0.56 },
          { maxSide: 720, mime: "image/jpeg", q: 0.72 },
          { maxSide: 600, mime: "image/jpeg", q: 0.58 },
          { maxSide: 520, mime: "image/jpeg", q: 0.5 }
        ];
        let best = "";
        for (const a of attempts) {
          const scale = Math.min(1, a.maxSide / Math.max(img.width || 1, img.height || 1));
          const w = Math.max(1, Math.round((img.width || a.maxSide) * scale));
          const h = Math.max(1, Math.round((img.height || a.maxSide) * scale));
          const canvas = document.createElement("canvas");
          canvas.width = w;
          canvas.height = h;
          const ctx = canvas.getContext("2d");
          ctx.drawImage(img, 0, 0, w, h);
          const dataUrl = canvas.toDataURL(a.mime, a.q);
          if (a.mime === "image/webp" && !dataUrl.startsWith("data:image/webp")) continue;
          const b64 = dataUrl.split(",")[1] || "";
          if (b64 && b64.length <= MAX_CHAT_BG_BASE64 - 20000) {
            resolve(b64);
            return;
          }
          if (!best || (b64 && b64.length < best.length)) best = b64;
        }
        if (best && best.length <= MAX_CHAT_BG_BASE64) {
          resolve(best);
        } else {
          reject(new Error(state.lang === "en" ? "Image is too large even after compression." : "La imagen es demasiado pesada incluso comprimida."));
        }
      };
      img.src = String(reader.result || "");
    };
    reader.readAsDataURL(file);
  });
}

async function applyAndSyncChatBg({ preset, imageBase64 = null }) {
  const isEn = state.lang === "en";
  const uid = myUid() || "local";
  const cleanPreset = normalizeChatBgPreset(preset);
  const cleanB64 = cleanPreset === "custom" ? sanitizeChatBgBase64(imageBase64) : null;
  if (cleanPreset === "custom" && !cleanB64) {
    state.chat.bgError = isEn ? "Could not load selected photo." : "No se pudo cargar la foto seleccionada.";
    render();
    return false;
  }
  const now = Date.now();
  const selfName = (
    getSelfMemberStatus()?.displayName ||
    state.user?.displayName ||
    state.profile?.boyfriendName ||
    (isEn ? "You" : "Tú")
  ).slice(0, 60);
  const nextCfg = {
    preset: cleanPreset,
    imageBase64: cleanB64,
    updatedAtMs: now,
    authorUid: uid,
    authorName: selfName
  };
  state.chat.bgError = "";
  state.chat.bgFailedKey = "";
  state.chat.bgState = nextCfg;
  saveCachedChatBg(nextCfg);

  const safeUid = uid.replace(/[^a-zA-Z0-9_-]/g, "_").slice(0, 80) || "user";
  const docId = `chatbg_${safeUid}`;
  const docIdTarget = resolveCoupleDocId(state.profile?.coupleId || "") || "preview";
  const bodyJson = JSON.stringify({
    preset: cleanPreset,
    updatedAtMs: now,
    authorName: selfName
  }).slice(0, 4000);
  const knownExists = state.memories.some((m) => m.id === docId);
  const optimistic = {
    id: docId,
    coupleId: docIdTarget,
    authorUid: uid,
    memberUids: memberUids(),
    memoryType: "tastes",
    title: cleanPreset,
    body: bodyJson,
    category: CHAT_BG_CATEGORY,
    emoji: "🖼️",
    imageBase64: cleanB64,
    eventTimestamp: now,
    createdAtMs: now,
    updatedAtMs: now
  };
  state.memories = [...state.memories.filter((m) => m.id !== docId), optimistic];
  persistCache();
  render();

  if (!isCloudReady()) {
    playSound("SUCCESS");
    showToast(isEn ? "Chat background saved locally." : "Fondo del chat guardado localmente.");
    return true;
  }
  try {
    const createPayload = {
      coupleId: docIdTarget,
      authorUid: uid,
      memberUids: memberUids(),
      memoryType: "tastes",
      title: cleanPreset,
      body: bodyJson,
      category: CHAT_BG_CATEGORY,
      emoji: "🖼️",
      imageBase64: cleanB64,
      eventTimestamp: now,
      createdAt: fsMod.serverTimestamp(),
      updatedAt: fsMod.serverTimestamp()
    };
    const updatePayload = {
      title: cleanPreset,
      body: bodyJson,
      category: CHAT_BG_CATEGORY,
      emoji: "🖼️",
      imageBase64: cleanB64,
      eventTimestamp: now,
      updatedAt: fsMod.serverTimestamp()
    };
    await upsertMemoryNoGetWeb(docIdTarget, docId, knownExists, createPayload, updatePayload);
    state.syncError = null;
    playSound("SUCCESS");
    showToast(
      cleanPreset === "default"
        ? (isEn ? "Chat background reset." : "Fondo del chat restaurado.")
        : (isEn ? "Chat background synced." : "Fondo del chat sincronizado.")
    );
    return true;
  } catch (err) {
    console.warn("applyAndSyncChatBg failed:", err);
    const info = describeFirebaseError(err, "memories");
    state.chat.bgError = info.message;
    state.syncError = info;
    playSound("ERROR");
    showToast(info.message);
    render();
    return false;
  }
}

async function editChatMessage(msg, rawNewText) {
  const uid = myUid();
  if (!msg?.id) return false;
  if (msg.senderUid !== uid) {
    playSound("ERROR");
    showToast(state.lang === "en" ? "You can only edit your own messages." : "Solo puedes editar tus propios mensajes.");
    return false;
  }
  const cleanText = String(rawNewText || "").trim().slice(0, 4000);
  if (!cleanText) {
    playSound("ERROR");
    showToast(state.lang === "en" ? "Message cannot be empty." : "El mensaje no puede estar vacío.");
    return false;
  }
  const docId = resolveCoupleDocId(state.profile?.coupleId || "") || "preview";
  const editDocId = `cedit_${String(msg.id).trim().slice(0, 110)}`;
  const editedAt = Date.now();
  const prevMem = state.memories.find((m) => m.id === editDocId) || null;
  const optimistic = {
    id: editDocId,
    coupleId: docId,
    authorUid: uid,
    memberUids: memberUids(),
    memoryType: "tastes",
    title: String(msg.id).trim().slice(0, 160),
    body: cleanText,
    category: CHAT_EDIT_CATEGORY,
    eventTimestamp: editedAt,
    createdAtMs: prevMem?.createdAtMs || editedAt,
    updatedAtMs: editedAt
  };
  state.memories = [...state.memories.filter((m) => m.id !== editDocId), optimistic];
  persistCache();
  render();

  if (!isCloudReady()) {
    playSound("SUCCESS");
    return true;
  }
  try {
    await upsertMemoryNoGetWeb(docId, editDocId, Boolean(prevMem), {
      coupleId: docId,
      authorUid: uid,
      memberUids: memberUids(),
      memoryType: "tastes",
      title: optimistic.title,
      body: cleanText,
      category: CHAT_EDIT_CATEGORY,
      eventTimestamp: editedAt,
      createdAt: fsMod.serverTimestamp(),
      updatedAt: fsMod.serverTimestamp()
    }, {
      title: optimistic.title,
      body: cleanText,
      category: CHAT_EDIT_CATEGORY,
      eventTimestamp: editedAt,
      updatedAt: fsMod.serverTimestamp()
    });
    state.syncError = null;
    playSound("SUCCESS");
    return true;
  } catch (err) {
    console.warn("editChatMessage failed:", err);
    state.memories = prevMem
      ? [...state.memories.filter((m) => m.id !== editDocId), prevMem]
      : state.memories.filter((m) => m.id !== editDocId);
    persistCache();
    playSound("ERROR");
    state.syncError = describeFirebaseError(err, "messages_edit");
    showToast(`${state.syncError.code}: ${state.syncError.message}`);
    render();
    return false;
  }
}

async function deleteChatMessage(msg) {
  const uid = myUid();
  if (!msg?.id) return false;
  if (msg.senderUid !== uid) {
    playSound("ERROR");
    showToast(state.lang === "en" ? "You can only delete your own messages." : "Solo puedes borrar tus propios mensajes.");
    return false;
  }
  const prevMessages = state.messages;
  const editDocId = `cedit_${String(msg.id).trim().slice(0, 110)}`;
  const prevEdit = state.memories.find((m) => m.id === editDocId) || null;
  state.messages = state.messages.filter((m) => m.id !== msg.id);
  if (prevEdit) state.memories = state.memories.filter((m) => m.id !== editDocId);
  persistCache();
  render();

  if (!isCloudReady()) {
    playSound("CHIP_SELECT");
    return true;
  }
  try {
    const { db, fsMod } = state.fb;
    const docId = resolveCoupleDocId(state.profile?.coupleId || "");
    await fsMod.deleteDoc(fsMod.doc(db, "couples", docId, "messages", msg.id));
    try {
      await fsMod.deleteDoc(fsMod.doc(db, "couples", docId, "memories", editDocId));
    } catch { /* ignore if no edit doc */ }
    state.syncError = null;
    playSound("CHIP_SELECT");
    return true;
  } catch (err) {
    console.warn("deleteChatMessage failed:", err);
    state.messages = prevMessages;
    if (prevEdit) state.memories = [...state.memories, prevEdit];
    persistCache();
    playSound("ERROR");
    state.syncError = describeFirebaseError(err, "messages_delete");
    showToast(`${state.syncError.code}: ${state.syncError.message}`);
    render();
    return false;
  }
}

async function saveChatMemoryItem({ memoryType, title, body, emoji, imageBase64 = null }) {
  const uid = myUid();
  const coupleId = state.profile?.coupleId || "preview";
  const cleanTitle = String(title || "Recuerdo").trim().slice(0, 160) || "Recuerdo";
  const cleanBody = String(body || "").trim().slice(0, 4000);
  const safeImg = imageBase64 ? sanitizeBase64(imageBase64).slice(0, MAX_IMAGE_BASE64) : null;
  const memId = makeLocalId("mem");

  state.memories = [
    ...state.memories,
    {
      id: memId,
      coupleId,
      authorUid: uid,
      memberUids: memberUids(),
      memoryType,
      title: cleanTitle,
      body: cleanBody,
      emoji: emoji || "💌",
      imageBase64: safeImg,
      createdAtMs: Date.now(),
      updatedAtMs: Date.now()
    }
  ];
  persistCache();

  if (isCloudReady()) {
    try {
      const { db, fsMod } = state.fb;
      const payload = {
        coupleId,
        authorUid: uid,
        memberUids: memberUids(),
        memoryType,
        title: cleanTitle,
        body: cleanBody,
        emoji: emoji || "💌",
        createdAt: fsMod.serverTimestamp(),
        updatedAt: fsMod.serverTimestamp()
      };
      if (safeImg) payload.imageBase64 = safeImg;
      await fsMod.setDoc(fsMod.doc(db, "couples", coupleId, "memories", memId), payload);
      state.syncError = null;
    } catch (err) {
      console.warn("saveChatMemoryItem failed:", err);
      playSound("ERROR");
      state.syncError = describeFirebaseError(err, "memories_write");
      showToast(`${state.syncError.code}: ${state.syncError.message}`);
      render();
      return false;
    }
  }
  playSound("SUCCESS");
  triggerHeartPulse();
  showToast(memoryType === "noteit"
    ? (state.lang === "en" ? "NoteIt saved to gallery 🎨" : "Dibujo NoteIt guardado en galería 🎨")
    : (state.lang === "en" ? "Saved to Love Jar 💌" : "Guardado en el frasco de recuerdos 💌"));
  return true;
}

// ---------------------------------------------------------------------------
// Section 2: Games, Arena 3D Weekly Scoreboard, Karaoke & Fitness Helpers
// ---------------------------------------------------------------------------
let _game3dSyncTimer = null;
let _pendingGame3dScore = 0;

async function flushWeekly3DScoreToCloud(weekKey, scoreToSave) {
  if (!isCloudReady()) return;
  const uid = myUid();
  const coupleId = normalizeCoupleId(state.profile?.coupleId || "");
  if (!coupleId || coupleId.length < 4) return;
  const docId = memoryDocIdFor3D(weekKey, uid);
  const myName = (state.user?.displayName || state.profile?.boyfriendName || "Tú").trim().slice(0, 60) || "Tú";
  const safeScore = Math.max(0, Math.floor(scoreToSave || 0));
  try {
    const { db, fsMod } = state.fb;
    const docRef = fsMod.doc(db, "couples", coupleId, "memories", docId);
    const existing = await fsMod.getDoc(docRef);
    if (existing.exists()) {
      const prev = parseInt(String(existing.data()?.title || "0").trim(), 10) || 0;
      const best = Math.max(prev, safeScore);
      await fsMod.updateDoc(docRef, {
        title: String(best),
        body: myName,
        eventTimestamp: Date.now(),
        updatedAt: fsMod.serverTimestamp()
      });
    } else {
      await fsMod.setDoc(docRef, {
        coupleId,
        authorUid: uid,
        memberUids: memberUids(),
        memoryType: "quiz",
        title: String(safeScore),
        body: myName,
        category: categoryForWeek(weekKey),
        emoji: "💎",
        eventTimestamp: Date.now(),
        createdAt: fsMod.serverTimestamp(),
        updatedAt: fsMod.serverTimestamp()
      });
    }
    state.syncError = null;
  } catch (err) {
    console.warn("saveWeekly3DGameScore failed:", err);
    state.syncError = describeFirebaseError(err, "game3d_score_write");
    showToast(`${state.syncError.code}: ${state.syncError.message}`);
  }
}

function recordWeekly3DGameScore(forMe, delta, currentDisplayed) {
  if (!delta || delta <= 0) return state.localWeekly3DScores;
  const weekKey = currentWeekKey();
  const next = addLocalWeekly3DScore(weekKey, forMe, delta, currentDisplayed);
  state.localWeekly3DScores = next;
  if (forMe && isCloudReady()) {
    _pendingGame3dScore = Math.max(_pendingGame3dScore, next.myScore);
    if (_game3dSyncTimer) clearTimeout(_game3dSyncTimer);
    _game3dSyncTimer = setTimeout(() => {
      const toSend = _pendingGame3dScore;
      _pendingGame3dScore = 0;
      _game3dSyncTimer = null;
      flushWeekly3DScoreToCloud(weekKey, toSend);
    }, 600);
  }
  return next;
}

async function saveGameMemory({ memoryType, title, body, category = null, emoji = "✨", mediaUrl = null, eventTimestamp = null }) {
  const uid = myUid();
  const coupleId = normalizeCoupleId(state.profile?.coupleId || "") || "preview";
  const cleanTitle = String(title || "Recuerdo").trim().slice(0, 160) || "Recuerdo";
  const cleanBody = String(body || "").trim().slice(0, 4000);
  const memId = makeLocalId("mem");

  const localItem = {
    id: memId,
    coupleId,
    authorUid: uid,
    memberUids: memberUids(),
    memoryType,
    title: cleanTitle,
    body: cleanBody,
    emoji: emoji ? String(emoji).slice(0, 16) : "✨",
    createdAtMs: Date.now(),
    updatedAtMs: Date.now()
  };
  if (category) localItem.category = String(category).slice(0, 60);
  if (mediaUrl) localItem.mediaUrl = String(mediaUrl).slice(0, 500);
  if (typeof eventTimestamp === "number" && Number.isFinite(eventTimestamp)) {
    localItem.eventTimestamp = Math.floor(eventTimestamp);
  }

  state.memories = [...state.memories, localItem];
  persistCache();

  if (isCloudReady()) {
    try {
      const { db, fsMod } = state.fb;
      const payload = {
        coupleId,
        authorUid: uid,
        memberUids: memberUids(),
        memoryType,
        title: cleanTitle,
        body: cleanBody,
        emoji: localItem.emoji,
        createdAt: fsMod.serverTimestamp(),
        updatedAt: fsMod.serverTimestamp()
      };
      if (localItem.category) payload.category = localItem.category;
      if (localItem.mediaUrl) payload.mediaUrl = localItem.mediaUrl;
      if (typeof localItem.eventTimestamp === "number") payload.eventTimestamp = localItem.eventTimestamp;
      await fsMod.setDoc(fsMod.doc(db, "couples", coupleId, "memories", memId), payload);
      state.syncError = null;
    } catch (err) {
      console.warn("saveGameMemory failed:", err);
      playSound("ERROR");
      state.syncError = describeFirebaseError(err, "memories_write");
      showToast(`${state.syncError.code}: ${state.syncError.message}`);
      render();
      return false;
    }
  }
  playSound("SUCCESS");
  render();
  return true;
}

async function deleteSharedMemory(memId) {
  if (!memId) return;
  state.memories = state.memories.filter((m) => m.id !== memId);
  persistCache();
  if (isCloudReady()) {
    try {
      const { db, fsMod } = state.fb;
      const coupleId = normalizeCoupleId(state.profile?.coupleId || "");
      await fsMod.deleteDoc(fsMod.doc(db, "couples", coupleId, "memories", memId));
      state.syncError = null;
    } catch (err) {
      console.warn("deleteSharedMemory failed:", err);
      playSound("ERROR");
      state.syncError = describeFirebaseError(err, "memories_delete");
      showToast(`${state.syncError.code}: ${state.syncError.message}`);
    }
  }
  render();
}

// ---------------------------------------------------------------------------
// Section 3: Pareja Cloud Handlers (strictly matching firestore.rules)
// ---------------------------------------------------------------------------
async function updateCoupleFields(patch, area = "couples_update") {
  const clean = { ...patch };
  state.couple = { ...(state.couple || {}), ...clean };
  persistCache();
  render();

  if (!isCloudReady()) return true;
  try {
    const { db, fsMod } = state.fb;
    const docId = resolveCoupleDocId(state.profile?.coupleId || "");
    if (!docId) return false;
    await fsMod.updateDoc(fsMod.doc(db, "couples", docId), {
      ...clean,
      updatedAt: fsMod.serverTimestamp()
    });
    state.syncError = null;
    return true;
  } catch (err) {
    console.warn(`updateCoupleFields (${area}) failed:`, err);
    playSound("ERROR");
    state.syncError = describeFirebaseError(err, area);
    showToast(`${state.syncError.code}: ${state.syncError.message}`);
    render();
    return false;
  }
}

async function updatePetInCloud(patch) {
  const intKeys = [
    "petHappiness", "petEnergy", "petHunger",
    "petLastFedAtMillis", "petLastCaredAtMillis",
    "petStageBonusXp", "petCoins"
  ];
  const safe = {};
  for (const [k, v] of Object.entries(patch || {})) {
    if (intKeys.includes(k)) safe[k] = Math.max(0, Math.round(Number(v) || 0));
    else if (typeof v === "string") safe[k] = v.slice(0, k === "petUnlockedOutfits" ? 1200 : 40);
    else safe[k] = v;
  }
  return updateCoupleFields(safe, "pet_update");
}

async function purchaseOrEquipPetOutfitInCloud(outfit, pet) {
  const unlocked = parseUnlockedOutfits(state.couple?.petUnlockedOutfits);
  const already = unlocked.has(outfit.id) || outfit.price === 0;
  if (!already && pet.coins < outfit.price) {
    showToast("Monedas insuficientes");
    return false;
  }
  const nextUnlocked = new Set(unlocked);
  nextUnlocked.add(outfit.id);
  const patch = {
    petOutfit: outfit.id,
    petUnlockedOutfits: [...nextUnlocked].join(",").slice(0, 1200)
  };
  if (!already) {
    patch.petCoins = Math.max(0, Math.round(pet.coins - outfit.price));
  }
  return updatePetInCloud(patch);
}

async function saveCoupleTastesInCloud(rawEncoded) {
  const mode = extractBondMode(state.couple?.coupleTastes);
  const next = encodeBondMode(mode, rawEncoded);
  return updateCoupleFields({ coupleTastes: next }, "couple_tastes");
}

async function setBondModeInCloud(mode) {
  const safeMode = mode === "friends" ? "friends" : "couple";
  const next = encodeBondMode(safeMode, state.couple?.coupleTastes || "");
  state.profile = { ...(state.profile || {}), bondMode: safeMode };
  return updateCoupleFields({ coupleTastes: next }, "bond_mode");
}

async function saveSpecialDatesInCloud(anniversaryMillis, reunionMillis) {
  const annivVal = typeof anniversaryMillis === "number" && Number.isFinite(anniversaryMillis) ? Math.round(anniversaryMillis) : null;
  const reunVal = typeof reunionMillis === "number" && Number.isFinite(reunionMillis) ? Math.round(reunionMillis) : null;
  state.profile = { ...(state.profile || {}), anniversaryMillis: annivVal, reunionMillis: reunVal };
  if (state.couple) state.couple = { ...state.couple, reunionMillis: reunVal };
  persistCache();
  render();

  if (!isCloudReady()) return true;
  try {
    const { db, fsMod } = state.fb;
    const uid = state.user.uid;
    await fsMod.setDoc(fsMod.doc(db, "users", uid), {
      anniversaryMillis: annivVal,
      reunionMillis: reunVal,
      updatedAt: fsMod.serverTimestamp()
    }, { merge: true });
    const docId = resolveCoupleDocId(state.profile?.coupleId || "");
    if (docId) {
      await fsMod.updateDoc(fsMod.doc(db, "couples", docId), {
        reunionMillis: reunVal,
        updatedAt: fsMod.serverTimestamp()
      });
    }
    state.syncError = null;
    return true;
  } catch (err) {
    console.warn("saveSpecialDatesInCloud failed:", err);
    playSound("ERROR");
    state.syncError = describeFirebaseError(err, "dates_update");
    showToast(`${state.syncError.code}: ${state.syncError.message}`);
    render();
    return false;
  }
}

async function addRecipeInCloud({ title, ingredients, notes, emoji }) {
  const uid = myUid();
  const docId = resolveCoupleDocId(state.profile?.coupleId || "") || "preview";
  const id = makeLocalId("rec");
  const cleanTitle = String(title || "").trim().slice(0, 160);
  if (!cleanTitle) return false;
  const local = {
    id,
    coupleId: docId,
    authorUid: uid,
    memberUids: memberUids(),
    title: cleanTitle,
    ingredients: String(ingredients || "").trim().slice(0, 2000),
    notes: String(notes || "").trim().slice(0, 2000),
    emoji: String(emoji || "🍝").slice(0, 16),
    status: "pending",
    createdAtMs: Date.now(),
    updatedAtMs: Date.now()
  };
  state.recipes = [local, ...state.recipes];
  persistCache();
  render();
  if (!isCloudReady()) return true;
  try {
    const { db, fsMod } = state.fb;
    await fsMod.setDoc(fsMod.doc(db, "couples", docId, "recipes", id), {
      coupleId: docId,
      authorUid: uid,
      memberUids: memberUids(),
      title: local.title,
      ingredients: local.ingredients,
      notes: local.notes,
      emoji: local.emoji,
      status: "pending",
      createdAt: fsMod.serverTimestamp(),
      updatedAt: fsMod.serverTimestamp()
    });
    state.syncError = null;
    return true;
  } catch (err) {
    playSound("ERROR");
    state.syncError = describeFirebaseError(err, "recipes_write");
    showToast(`${state.syncError.code}: ${state.syncError.message}`);
    render();
    return false;
  }
}

async function toggleRecipeInCloud(recipe) {
  if (!recipe?.id) return;
  const nextStatus = recipe.status === "completed" ? "pending" : "completed";
  const completedByUid = nextStatus === "completed" ? myUid() : "";
  state.recipes = state.recipes.map((r) => (r.id === recipe.id ? { ...r, status: nextStatus, completedByUid } : r));
  persistCache();
  render();
  if (!isCloudReady()) return;
  try {
    const { db, fsMod } = state.fb;
    const docId = resolveCoupleDocId(state.profile?.coupleId || "");
    await fsMod.updateDoc(fsMod.doc(db, "couples", docId, "recipes", recipe.id), {
      status: nextStatus,
      completedByUid,
      updatedAt: fsMod.serverTimestamp()
    });
    state.syncError = null;
  } catch (err) {
    playSound("ERROR");
    state.syncError = describeFirebaseError(err, "recipes_update");
    showToast(`${state.syncError.code}: ${state.syncError.message}`);
    render();
  }
}

async function deleteRecipeInCloud(recipeId) {
  if (!recipeId) return;
  state.recipes = state.recipes.filter((r) => r.id !== recipeId);
  persistCache();
  render();
  if (!isCloudReady()) return;
  try {
    const { db, fsMod } = state.fb;
    const docId = resolveCoupleDocId(state.profile?.coupleId || "");
    await fsMod.deleteDoc(fsMod.doc(db, "couples", docId, "recipes", recipeId));
    state.syncError = null;
  } catch (err) {
    playSound("ERROR");
    state.syncError = describeFirebaseError(err, "recipes_delete");
    showToast(`${state.syncError.code}: ${state.syncError.message}`);
    render();
  }
}

async function addWishlistInCloud({ title, details, category, emoji }) {
  const uid = myUid();
  const docId = resolveCoupleDocId(state.profile?.coupleId || "") || "preview";
  const id = makeLocalId("wish");
  const cleanTitle = String(title || "").trim().slice(0, 160);
  if (!cleanTitle) return false;
  const local = {
    id,
    coupleId: docId,
    authorUid: uid,
    memberUids: memberUids(),
    title: cleanTitle,
    details: String(details || "").trim().slice(0, 1500),
    category: String(category || "Sueños").trim().slice(0, 60),
    emoji: String(emoji || "🌟").slice(0, 16),
    status: "pending",
    createdAtMs: Date.now(),
    updatedAtMs: Date.now()
  };
  state.wishlist = [local, ...state.wishlist];
  persistCache();
  render();
  if (!isCloudReady()) return true;
  try {
    const { db, fsMod } = state.fb;
    await fsMod.setDoc(fsMod.doc(db, "couples", docId, "wishlist", id), {
      coupleId: docId,
      authorUid: uid,
      memberUids: memberUids(),
      title: local.title,
      details: local.details,
      category: local.category,
      emoji: local.emoji,
      status: "pending",
      createdAt: fsMod.serverTimestamp(),
      updatedAt: fsMod.serverTimestamp()
    });
    state.syncError = null;
    return true;
  } catch (err) {
    playSound("ERROR");
    state.syncError = describeFirebaseError(err, "wishlist_write");
    showToast(`${state.syncError.code}: ${state.syncError.message}`);
    render();
    return false;
  }
}

async function toggleWishlistInCloud(item) {
  if (!item?.id) return;
  const nextStatus = item.status === "completed" ? "pending" : "completed";
  const completedByUid = nextStatus === "completed" ? myUid() : "";
  state.wishlist = state.wishlist.map((w) => (w.id === item.id ? { ...w, status: nextStatus, completedByUid } : w));
  persistCache();
  render();
  if (!isCloudReady()) return;
  try {
    const { db, fsMod } = state.fb;
    const docId = resolveCoupleDocId(state.profile?.coupleId || "");
    await fsMod.updateDoc(fsMod.doc(db, "couples", docId, "wishlist", item.id), {
      status: nextStatus,
      completedByUid,
      updatedAt: fsMod.serverTimestamp()
    });
    state.syncError = null;
  } catch (err) {
    playSound("ERROR");
    state.syncError = describeFirebaseError(err, "wishlist_update");
    showToast(`${state.syncError.code}: ${state.syncError.message}`);
    render();
  }
}

async function deleteWishlistInCloud(itemId) {
  if (!itemId) return;
  state.wishlist = state.wishlist.filter((w) => w.id !== itemId);
  persistCache();
  render();
  if (!isCloudReady()) return;
  try {
    const { db, fsMod } = state.fb;
    const docId = resolveCoupleDocId(state.profile?.coupleId || "");
    await fsMod.deleteDoc(fsMod.doc(db, "couples", docId, "wishlist", itemId));
    state.syncError = null;
  } catch (err) {
    playSound("ERROR");
    state.syncError = describeFirebaseError(err, "wishlist_delete");
    showToast(`${state.syncError.code}: ${state.syncError.message}`);
    render();
  }
}

async function saveNoteItGalleryInCloud(title, imageBase64) {
  const uid = myUid();
  if (!uid) {
    playSound("ERROR");
    showToast(state.lang === "en" ? "Sign in to save NoteIt drawings." : "Inicia sesión para guardar dibujos NoteIt.");
    return false;
  }
  const docId = resolveCoupleDocId(state.profile?.coupleId || "") || "preview";
  if (isCloudReady() && docId !== "preview") {
    const members = memberUids();
    if (members.length && !members.includes(uid)) {
      playSound("ERROR");
      showToast(state.lang === "en" ? "UID mismatch with couple room." : "Tu sesión (UID) no coincide con la sala de pareja.");
      return false;
    }
  }
  const cleanTitle = String(title || "Dibujo NoteIt").trim().slice(0, 160);
  const safeImg = sanitizeBase64(imageBase64).slice(0, 280000);
  if (!safeImg) {
    playSound("ERROR");
    showToast(state.lang === "en" ? "Invalid or empty drawing." : "El dibujo está vacío o no es válido.");
    return false;
  }
  const duplicate = state.memories.find((m) =>
    m.memoryType === "noteit" &&
    m.imageBase64 &&
    m.imageBase64.length === safeImg.length &&
    m.imageBase64.slice(0, 120) === safeImg.slice(0, 120)
  );
  if (duplicate) {
    showToast(state.lang === "en" ? "Drawing is already in gallery 🎨" : "Ese dibujo ya está guardado en tu galería 🎨");
    return true;
  }
  const memId = makeLocalId("noteit");
  const nowMs = Date.now();
  const local = {
    id: memId,
    coupleId: docId,
    authorUid: uid,
    memberUids: memberUids(),
    memoryType: "noteit",
    title: cleanTitle,
    body: "Dibujo NoteIt",
    imageBase64: safeImg,
    emoji: "🎨",
    createdAtMs: nowMs,
    updatedAtMs: nowMs
  };
  const deduped = new Map([[local.id, local]]);
  state.memories.forEach((m) => { if (!deduped.has(m.id)) deduped.set(m.id, m); });
  state.memories = Array.from(deduped.values());
  persistCache();
  scheduleRender();
  if (!isCloudReady() || !navigator.onLine) {
    if (!navigator.onLine) {
      showToast(state.lang === "en" ? "Offline: saved in local cache." : "Sin conexión: guardado en caché local.");
    }
    return true;
  }
  try {
    const { db, fsMod } = state.fb;
    await fsMod.setDoc(fsMod.doc(db, "couples", docId, "memories", memId), {
      coupleId: docId,
      authorUid: uid,
      memberUids: memberUids(),
      memoryType: "noteit",
      title: cleanTitle,
      body: "Dibujo NoteIt",
      imageBase64: safeImg,
      emoji: "🎨",
      createdAt: fsMod.serverTimestamp(),
      updatedAt: fsMod.serverTimestamp()
    });
    state.syncError = null;
    playSound("SUCCESS");
    return true;
  } catch (err) {
    playSound("ERROR");
    state.syncError = describeFirebaseError(err, "noteit_write");
    showToast(`${state.syncError.code}: ${state.syncError.message}`);
    scheduleRender();
    return false;
  }
}

async function saveWhisperInCloud({ title, tag, audioBase64, audioDurationSec }) {
  const uid = myUid();
  const docId = resolveCoupleDocId(state.profile?.coupleId || "") || "preview";
  const memId = makeLocalId("whisp");
  const safeAudio = sanitizeBase64(audioBase64).slice(0, 350000);
  const safeDur = Math.max(1, Math.min(60, Math.round(Number(audioDurationSec) || 1)));
  if (!safeAudio) return false;
  const cleanTitle = String(title || "Susurro de voz").trim().slice(0, 160);
  const cleanTag = String(tag || "Voz").trim().slice(0, 60);
  const local = {
    id: memId,
    coupleId: docId,
    authorUid: uid,
    memberUids: memberUids(),
    memoryType: "whisper",
    title: cleanTitle,
    body: cleanTag,
    category: cleanTag,
    emoji: "🎙️",
    audioBase64: safeAudio,
    audioDurationSec: safeDur,
    createdAtMs: Date.now(),
    updatedAtMs: Date.now()
  };
  state.memories = [local, ...state.memories];
  persistCache();
  render();
  if (!isCloudReady()) return true;
  try {
    const { db, fsMod } = state.fb;
    await fsMod.setDoc(fsMod.doc(db, "couples", docId, "memories", memId), {
      coupleId: docId,
      authorUid: uid,
      memberUids: memberUids(),
      memoryType: "whisper",
      title: cleanTitle,
      body: cleanTag,
      category: cleanTag,
      emoji: "🎙️",
      audioBase64: safeAudio,
      audioDurationSec: safeDur,
      createdAt: fsMod.serverTimestamp(),
      updatedAt: fsMod.serverTimestamp()
    });
    state.syncError = null;
    return true;
  } catch (err) {
    playSound("ERROR");
    state.syncError = describeFirebaseError(err, "whisper_write");
    showToast(`${state.syncError.code}: ${state.syncError.message}`);
    render();
    return false;
  }
}

async function openSupportCapsuleInCloud(memId) {
  if (!memId) return;
  const now = Date.now();
  const uid = myUid();
  state.memories = state.memories.map((m) => (m.id === memId ? { ...m, openedAtMillis: now, openedByUid: uid } : m));
  persistCache();
  render();
  if (!isCloudReady()) return;
  try {
    const { db, fsMod } = state.fb;
    const docId = resolveCoupleDocId(state.profile?.coupleId || "");
    await fsMod.updateDoc(fsMod.doc(db, "couples", docId, "memories", memId), {
      openedAtMillis: now,
      openedByUid: uid,
      updatedAt: fsMod.serverTimestamp()
    });
    state.syncError = null;
  } catch (err) {
    playSound("ERROR");
    state.syncError = describeFirebaseError(err, "capsule_open");
    showToast(`${state.syncError.code}: ${state.syncError.message}`);
    render();
  }
}

async function saveSleepLogInCloud({ bedTimeMinutes, wakeTimeMinutes, durationMinutes, qualityKey, note }) {
  const uid = myUid();
  const docId = resolveCoupleDocId(state.profile?.coupleId || "") || "preview";
  const id = makeLocalId("sleep");
  const authorName = (state.user?.displayName?.split(" ")[0] || state.profile?.boyfriendName || "Tú").trim().slice(0, 60) || "Tú";
  const now = Date.now();
  const dayKey = currentDayKey(now);
  const local = {
    id,
    coupleId: docId,
    userId: uid,
    authorName,
    memberUids: memberUids(),
    dayKey,
    bedTimeMinutes: Math.max(0, Math.min(1439, Math.round(bedTimeMinutes))),
    wakeTimeMinutes: Math.max(0, Math.min(1439, Math.round(wakeTimeMinutes))),
    durationMinutes: Math.max(15, Math.min(1440, Math.round(durationMinutes))),
    qualityKey: ["short", "light", "full"].includes(qualityKey) ? qualityKey : "light",
    note: String(note || "").trim().slice(0, 240),
    loggedAtMillis: now,
    createdAtMs: now
  };
  state.sleepLogs = [local, ...state.sleepLogs];
  persistCache();
  recordLocalActivityPingWeb(now);
  scheduleNextWindDownCheckWeb();
  render();
  if (!isCloudReady()) return true;
  try {
    const { db, fsMod } = state.fb;
    await fsMod.setDoc(fsMod.doc(db, "couples", docId, "sleepLogs", id), {
      coupleId: docId,
      userId: uid,
      authorName: local.authorName,
      memberUids: memberUids(),
      dayKey: local.dayKey,
      bedTimeMinutes: local.bedTimeMinutes,
      wakeTimeMinutes: local.wakeTimeMinutes,
      durationMinutes: local.durationMinutes,
      qualityKey: local.qualityKey,
      note: local.note,
      loggedAtMillis: now,
      createdAt: fsMod.serverTimestamp(),
      updatedAt: fsMod.serverTimestamp()
    });
    state.syncError = null;
    return true;
  } catch (err) {
    playSound("ERROR");
    state.syncError = describeFirebaseError(err, "sleep_write");
    showToast(`${state.syncError.code}: ${state.syncError.message}`);
    render();
    return false;
  }
}

async function deleteSleepLogInCloud(logId) {
  if (!logId) return;
  state.sleepLogs = state.sleepLogs.filter((s) => s.id !== logId);
  persistCache();
  render();
  if (!isCloudReady()) return;
  try {
    const { db, fsMod } = state.fb;
    const docId = resolveCoupleDocId(state.profile?.coupleId || "");
    await fsMod.deleteDoc(fsMod.doc(db, "couples", docId, "sleepLogs", logId));
    state.syncError = null;
  } catch (err) {
    playSound("ERROR");
    state.syncError = describeFirebaseError(err, "sleep_delete");
    showToast(`${state.syncError.code}: ${state.syncError.message}`);
    render();
  }
}

function renderCoupleViewWrapper() {
  const myName = state.user?.displayName?.split(" ")[0] || state.profile?.boyfriendName || (state.lang === "en" ? "You" : "Tú");
  const partnerName = getChatPartnerName();
  const partnerMember = getPartnerMember();
  const annivMs = Number(state.profile?.anniversaryMillis || 0) || null;
  const reunMs = Number(state.couple?.reunionMillis || state.profile?.reunionMillis || 0) || null;
  const daysTogether = annivMs ? (() => {
    const aD = new Date(annivMs);
    const nD = new Date(effectiveNow());
    const aUtc = Date.UTC(annivMs % 86400000 === 0 ? aD.getUTCFullYear() : aD.getFullYear(), annivMs % 86400000 === 0 ? aD.getUTCMonth() : aD.getMonth(), annivMs % 86400000 === 0 ? aD.getUTCDate() : aD.getDate(), 12);
    const nUtc = Date.UTC(nD.getFullYear(), nD.getMonth(), nD.getDate(), 12);
    return Math.max(1, Math.round((nUtc - aUtc) / 86400000) + 1);
  })() : 1;

  const selfAv = getUnifiedSelfAvatar();
  const partnerAv = getUnifiedPartnerAvatar();
  const currentUid = myUid();
  const activeCoupleId = String(state.profile?.coupleId || "").trim();
  const memberUidsArr = Array.isArray(state.couple?.memberUids) ? state.couple.memberUids.filter(Boolean) : [];
  const hasPartnerDoc = state.members.some((m) => m.userId && m.userId !== currentUid);
  const isFullyLinked = Boolean(
    activeCoupleId &&
    state.coupleSyncConfirmed &&
    memberUidsArr.length >= 2 &&
    memberUidsArr.includes(currentUid) &&
    hasPartnerDoc
  );
  const hasCouplePointer = Boolean(activeCoupleId || state.profile?.partnerUid || state.profile?.partnerHandle);
  const hasPendingLink = !isFullyLinked && hasCouplePointer;
  return renderCoupleView({
    el,
    lang: state.lang,
    cs: state.coupleTabState,
    couple: state.couple,
    profile: state.profile,
    myUid: currentUid,
    myName,
    partnerName,
    partnerHandle: formatHandleDisplay(partnerMember?.handle || state.profile?.partnerHandle || ""),
    myAvatarBase64: selfAv.avatarBase64,
    myPhotoUrl: selfAv.photoUrl,
    partnerAvatarBase64: partnerAv.avatarBase64,
    partnerPhotoUrl: partnerAv.photoUrl,
    isLinked: isFullyLinked,
    hasCouplePointer,
    hasPendingLink,
    unlinkBusy: Boolean(state.pairing?.unlinkBusy),
    daysTogether,
    anniversaryMillis: annivMs,
    reunionMillis: reunMs,
    memories: state.memories,
    blindQuestions: state.blindQuestions,
    recipes: state.recipes,
    wishlist: state.wishlist,
    sleepLogs: state.sleepLogs,
    nowMs: effectiveNow(),
    toast: showToast,
    rerender: render,
    onOpenPairing: openPairingSection,
    onUnlink: () => openUnlinkConfirmDialog(activeCoupleId, partnerName),
    onSetBondMode: setBondModeInCloud,
    onSaveDates: saveSpecialDatesInCloud,
    onUpdatePet: updatePetInCloud,
    onPurchaseOrEquipOutfit: purchaseOrEquipPetOutfitInCloud,
    onAddRecipe: addRecipeInCloud,
    onToggleRecipe: toggleRecipeInCloud,
    onDeleteRecipe: deleteRecipeInCloud,
    onAddWishlist: addWishlistInCloud,
    onToggleWishlist: toggleWishlistInCloud,
    onDeleteWishlist: deleteWishlistInCloud,
    onSaveMemory: saveGameMemory,
    onDeleteMemory: deleteSharedMemory,
    onOpenCapsule: openSupportCapsuleInCloud,
    onSaveNoteItGallery: saveNoteItGalleryInCloud,
    onSendNoteItToChat: async (title, imageBase64) => {
      await sendChatMessage({ text: title, msgType: "noteit", imageBase64, skipReply: true });
      setTab("chat");
    },
    onSaveTastes: saveCoupleTastesInCloud,
    onSaveWhisper: saveWhisperInCloud,
    onSaveSleep: saveSleepLogInCloud,
    onDeleteSleep: deleteSleepLogInCloud,
    onSendTextToChat: async (text, msgType = "text") => {
      await sendChatMessage({ text, msgType, skipReply: true });
      setTab("chat");
    }
  });
}

function renderGamesViewWrapper() {
  const myName = state.user?.displayName?.split(" ")[0] || state.profile?.boyfriendName || (state.lang === "en" ? "You" : "Tú");
  const partnerName = getChatPartnerName();
  const partnerMember = getPartnerMember();
  const stats = computeStats();
  return renderGamesView({
    el,
    lang: state.lang,
    gs: state.games,
    isFriendsMode: state.profile?.bondMode === "friends",
    myName,
    partnerName,
    myUid: myUid(),
    partnerUid: partnerMember?.userId || state.profile?.partnerUid || "",
    memories: state.memories,
    getMemories: () => state.memories,
    blindAnswers: state.blindQuestions,
    chatMessages: state.messages,
    sleepLogs: state.sleepLogs,
    members: state.members,
    sharedStreakDays: stats.streak || 0,
    localWeeklyScores: state.localWeekly3DScores,
    getLocalWeeklyScores: () => state.localWeekly3DScores,
    themePreset: state.themePrefs.themePreset,
    soundEnabled: isSoundEnabled(),
    onToggleSound: () => {
      const next = !isSoundEnabled();
      setSoundEnabled(next);
      if (!next) stopVarkaSpeech();
      state.prefs.soundEnabled = next;
      savePrefs(state.prefs);
      if (next) playSound("SWITCH_TOGGLE");
      render();
    },
    onAddWeekly3DPoints: (forMe, delta, currentDisplayed) => recordWeekly3DGameScore(forMe, delta, currentDisplayed),
    onSaveTurnGame: (gameKey, title, jsonBody, emoji) => saveTurnGameStateToCloud(gameKey, title, jsonBody, emoji),
    onShareQuizToChat: async (summary) => {
      await sendChatMessage({ text: summary, stickerEmoji: "✨", msgType: "quiz" });
      setTab("chat");
    },
    onSaveQuizToJar: async (title, body) => {
      await saveGameMemory({ memoryType: "quiz", title, body, emoji: "🎴" });
      showToast(state.lang === "en" ? "Saved to Love Jar 💌" : "Guardado en el frasco 💌");
    },
    onOpenRecap: (recap) => {
      state.modal = { type: "weekly_recap", payload: recap };
      renderModal();
    },
    onOpenCapsules: () => {
      setTab("moments");
    },
    onAddKaraokeSong: async (title, playlist, body, mediaUrl) => {
      await saveGameMemory({ memoryType: "karaoke", title, body, category: playlist, emoji: "🎤", mediaUrl });
      showToast(state.lang === "en" ? "Song added to Karaoke 🎶" : "Canción añadida al Karaoke 🎶");
    },
    onDeleteMemory: (id) => deleteSharedMemory(id),
    onSendVoiceKaraokeToChat: async (audioBase64, durationSec, songTitle) => {
      await sendChatMessage({
        text: `🎤 Dueto Karaoke: ${songTitle} (${durationSec}s)`,
        stickerEmoji: "🎤",
        msgType: "voice",
        audioBase64,
        audioDurationSec: Math.max(1, Math.min(60, Math.round(durationSec || 1)))
      });
      setTab("chat");
    },
    onInviteKaraokeChat: async (songTitle) => {
      await sendChatMessage({
        text: `🎤 ¡Te invito a cantar "${songTitle}" en nuestro Karaoke de pareja! 🎶`,
        stickerEmoji: "🎤",
        msgType: "karaoke"
      });
      setTab("chat");
    },
    onCompleteWorkout: async (title, summary, emoji) => {
      await saveGameMemory({ memoryType: "fitness", title, body: summary, emoji });
      triggerHeartPulse();
      showToast(summary);
    },
    onCreateCustomWorkout: async (title, mins, desc) => {
      await saveGameMemory({
        memoryType: "fitness",
        title,
        body: desc,
        category: "custom",
        emoji: "🏋️",
        eventTimestamp: mins
      });
    },
    onOpenAddKaraokeModal: () => {
      state.modal = { type: "add_karaoke" };
      renderModal();
    },
    onOpenAddFitnessModal: () => {
      state.modal = { type: "add_fitness" };
      renderModal();
    },
    voiceRecorder,
    playSound,
    triggerHeartPulse,
    isAnimationsEnabled,
    rerender: () => render()
  });
}

function sanitizeLetterMarkdown(raw) {
  return sanitizeVarkaMarkdown(raw);
}

// ---------------------------------------------------------------------------
// Varka 5-Hour Deterministic Letter Widget + Mute-Aware Read-Aloud
// ---------------------------------------------------------------------------
const VARKA_WIDGET_STORAGE_KEY = "amor_diario_varka_widget_v1";
let _varkaSpeaking = false;
let _varkaCooldownTimerId = null;

function loadVarkaWidgetState() {
  const nowWin = getVarkaWindowNumber(Date.now());
  try {
    const raw = localStorage.getItem(VARKA_WIDGET_STORAGE_KEY);
    if (raw) {
      const parsed = JSON.parse(raw);
      if (parsed && typeof parsed === "object") {
        const sameWindow = Number(parsed.windowNum) === nowWin;
        return {
          windowNum: nowWin,
          offset: sameWindow ? Math.max(0, Number(parsed.offset) || 0) : 0,
          lastManualSwitchMs: Math.max(0, Number(parsed.lastManualSwitchMs) || 0)
        };
      }
    }
  } catch {
    // ignore
  }
  return { windowNum: nowWin, offset: 0, lastManualSwitchMs: 0 };
}

function saveVarkaWidgetState(next) {
  try {
    localStorage.setItem(VARKA_WIDGET_STORAGE_KEY, JSON.stringify(next));
  } catch {
    // ignore
  }
}

function stopVarkaSpeech() {
  _varkaSpeaking = false;
  try {
    if (typeof window !== "undefined" && "speechSynthesis" in window) {
      window.speechSynthesis.cancel();
    }
  } catch {
    // ignore
  }
}

function refreshVarkaView() {
  if (state.tab === "home") render();
  if (state.modal?.type === "varka_widget") renderModal();
}

function toggleVarkaSpeech(textToRead) {
  const isEn = state.lang === "en";
  if (_varkaSpeaking) {
    stopVarkaSpeech();
    refreshVarkaView();
    return;
  }
  if (!isSoundEnabled()) {
    stopVarkaSpeech();
    showToast(isEn ? "Global Mute is active. Unmute sound to listen." : "El silencio global está activo. Activa el sonido para escuchar.");
    return;
  }
  if (typeof window === "undefined" || !("speechSynthesis" in window) || typeof SpeechSynthesisUtterance === "undefined") {
    showToast(isEn ? "Read-aloud is not supported in this browser." : "Tu navegador no admite lectura en voz alta.");
    return;
  }
  const cleanText = sanitizeVarkaMarkdown(textToRead);
  if (!cleanText) return;
  try {
    window.speechSynthesis.cancel();
    const utter = new SpeechSynthesisUtterance(cleanText);
    utter.lang = isEn ? "en-US" : "es-ES";
    utter.rate = 0.96;
    utter.pitch = 1.02;
    utter.volume = Math.max(0.15, Math.min(1, Number(getSoundVolume()) || 0.85));
    utter.onend = () => {
      _varkaSpeaking = false;
      refreshVarkaView();
    };
    utter.onerror = () => {
      _varkaSpeaking = false;
      refreshVarkaView();
    };
    _varkaSpeaking = true;
    window.speechSynthesis.speak(utter);
    refreshVarkaView();
  } catch {
    _varkaSpeaking = false;
    showToast(isEn ? "Could not start voice playback." : "No se pudo iniciar la lectura en voz alta.");
  }
}

function renderVarkaWidgetCard({ inModal = false } = {}) {
  const isEn = state.lang === "en";
  const now = Date.now();
  const widgetState = loadVarkaWidgetState();
  const baseIdx = getVarkaWindowIndex(now, LOVE_LETTERS_CATALOG.length);
  const letterIdx = (baseIdx + widgetState.offset) % LOVE_LETTERS_CATALOG.length;
  const letter = LOVE_LETTERS_CATALOG[letterIdx] || LOVE_LETTERS_CATALOG[0];
  const partnerName = state.profile?.girlfriendNickname || state.profile?.girlfriendName || (isEn ? "my love" : "mi amor");
  const myName = state.user?.displayName?.split(" ")[0] || state.profile?.boyfriendName || (isEn ? "Me" : "Yo");

  const titleClean = sanitizeVarkaMarkdown(letter.title);
  const bodyClean = sanitizeVarkaMarkdown(formatLoveText(letter.text, partnerName, myName));
  const signClean = sanitizeVarkaMarkdown(formatLoveText(letter.signOff, partnerName, myName));
  const speechEntry = VARKA_SPEECH_LINES[letterIdx % VARKA_SPEECH_LINES.length];
  const speechText = sanitizeVarkaMarkdown(isEn ? speechEntry.en : speechEntry.es);
  const remainingAuto = formatVarkaCountdown(getRemainingVarkaWindowMs(now), state.lang);

  const cooldownRemMs = Math.max(0, VARKA_MANUAL_COOLDOWN_MS - (now - widgetState.lastManualSwitchMs));
  const inCooldown = cooldownRemMs > 0;
  const cooldownSec = Math.ceil(cooldownRemMs / 1000);

  if (inCooldown && !_varkaCooldownTimerId) {
    _varkaCooldownTimerId = setTimeout(() => {
      _varkaCooldownTimerId = null;
      refreshVarkaView();
    }, Math.min(1000, cooldownRemMs + 40));
  }

  const switchBtn = el("button", {
    type: "button",
    class: "btn btn-secondary",
    disabled: inCooldown,
    "data-testid": "varka_switch_letter_btn",
    text: inCooldown
      ? (isEn ? `⏳ Wait ${cooldownSec}s…` : `⏳ Espera ${cooldownSec}s…`)
      : (isEn ? "🔄 Next letter" : "🔄 Cambiar carta"),
    onclick: () => {
      const clickNow = Date.now();
      const cur = loadVarkaWidgetState();
      if (clickNow - cur.lastManualSwitchMs < VARKA_MANUAL_COOLDOWN_MS) return;
      stopVarkaSpeech();
      playSound("FLIP");
      saveVarkaWidgetState({
        windowNum: getVarkaWindowNumber(clickNow),
        offset: (cur.offset + 1) % LOVE_LETTERS_CATALOG.length,
        lastManualSwitchMs: clickNow
      });
      refreshVarkaView();
    }
  });

  const speakBtn = el("button", {
    type: "button",
    class: `btn ${_varkaSpeaking ? "btn-primary" : "btn-secondary"}`,
    "data-testid": "varka_speak_btn",
    text: !isSoundEnabled()
      ? (isEn ? "🔇 Muted" : "🔇 Silenciado")
      : _varkaSpeaking
        ? (isEn ? "⏹ Stop voice" : "⏹ Detener voz")
        : (isEn ? "🔊 Read aloud" : "🔊 Leer en voz alta"),
    onclick: () => {
      toggleVarkaSpeech(`${titleClean}. ${bodyClean}. ${speechText}`);
    }
  });

  const sendBtn = el("button", {
    type: "button",
    class: "btn btn-primary",
    "data-testid": "varka_send_letter_btn",
    text: isEn ? "💌 Send to chat" : "💌 Enviar al chat",
    onclick: async () => {
      stopVarkaSpeech();
      const formattedMsg = `✨ Varka · ${titleClean}\n\n${bodyClean}\n\n${signClean}`;
      if (inModal) closeModal();
      await sendChatMessage({
        text: formattedMsg,
        msgType: "letter",
        skipReply: true
      });
      if (state.tab !== "chat") setTab("chat");
    }
  });

  return el("section", {
    class: `card stack-sm varka-widget-card${inModal ? " varka-widget-card--modal" : ""}`,
    role: "region",
    "aria-label": isEn ? "Varka's Letter" : "Carta de Varka",
    "data-testid": inModal ? "varka_modal_widget_card" : "varka_widget_card"
  }, [
    el("div", { class: "varka-widget-head" }, [
      el("div", { class: "varka-widget-title-wrap" }, [
        el("div", { class: "varka-widget-avatar", "aria-hidden": "true", text: "✨" }),
        el("div", {}, [
          el("h3", { class: "card-title", text: isEn ? "Varka's Letter" : "Carta de Varka" }),
          el("p", {
            class: "card-subtitle",
            text: isEn ? "Auto-rotates every 5 hours" : "Rota automáticamente cada 5 horas"
          })
        ])
      ]),
      el("span", {
        class: "varka-window-pill",
        role: "status",
        "aria-live": "polite",
        text: isEn ? `⏱ Next in ${remainingAuto}` : `⏱ Cambio en ${remainingAuto}`
      })
    ]),
    el("div", { class: "varka-letter-box" }, [
      el("div", { class: "varka-letter-title", text: `${letter.emoji || "💌"} ${titleClean}` }),
      el("div", { class: "varka-letter-body", text: bodyClean }),
      el("div", { class: "varka-letter-sign", text: signClean })
    ]),
    el("div", { class: "varka-speech-line" }, [
      el("span", { class: "varka-speech-tag", text: "✨ Varka:" }),
      el("span", { text: `“${speechText}”` })
    ]),
    el("div", { class: "varka-widget-actions" }, [switchBtn, speakBtn, sendBtn])
  ]);
}

function isVarkaMessage(msg, textOverride = null) {
  if (!msg) return false;
  if (msg.isVarka === true) return true;
  const msgType = String(msg.msgType || "").trim().toLowerCase();
  if (msgType === "varka" || msgType === "varka_ai" || msgType === "cupido_ai") return true;
  const senderToken = String(msg.senderUid || "").trim().toLowerCase();
  const actorToken = String(msg.actorUid || msg.lastActorUid || "").trim().toLowerCase();
  const aiTokens = new Set(["varka", "varka_ai", "varka-ai", "cupido", "cupido_ai", "ai_assistant"]);
  if (aiTokens.has(senderToken) || aiTokens.has(actorToken)) return true;
  const senderNameLower = String(msg.senderName || "").trim().toLowerCase();
  if (senderNameLower === "varka" || senderNameLower === "varka ia" || senderNameLower === "varka ai") return true;
  const body = String(textOverride ?? msg.messageText ?? "")
    .replace(/^\[CARTA_ROMANTICA\]:\s*/i, "")
    .replace(/^\[DUELO_PREGUNTAS\]:\s*/i, "")
    .trim();
  return /^(?:✨\s*varka\b|🧠\s*consejo\s+varka\b|🎤\s*dueto\s+varka\b|🗓️\s*plan\s+de\s+cita\s+varka\b|\[varka(?:_ai)?\]:?)/i.test(body);
}

function resolveChatAuthorMeta(msg, uid, partnerName, isEn, textOverride = null) {
  const rawSenderUid = String(msg?.senderUid || "").trim();
  const rawActorUid = String(msg?.actorUid || msg?.lastActorUid || rawSenderUid).trim();
  const varka = isVarkaMessage(msg, textOverride);
  if (varka) {
    const sharerName = rawSenderUid && rawSenderUid === uid
      ? (isEn ? "you" : "ti")
      : (String(msg?.senderName || "").trim() || partnerName || "");
    const aiTokens = new Set(["varka", "varka_ai", "varka-ai", "cupido", "cupido_ai", "ai_assistant"]);
    const hasHumanSharer = Boolean(rawSenderUid && !aiTokens.has(rawSenderUid.toLowerCase()));
    return {
      role: "varka",
      mine: false,
      isVarka: true,
      isSystem: false,
      rawSenderUid,
      rawActorUid,
      displayAuthor: isEn ? "✨ Varka AI" : "✨ Varka IA",
      sharedByLabel: hasHumanSharer && sharerName
        ? (isEn ? `Shared by ${sharerName}` : `Compartido por ${sharerName}`)
        : ""
    };
  }
  if (!rawSenderUid) {
    return {
      role: "system",
      mine: false,
      isVarka: false,
      isSystem: true,
      rawSenderUid: "",
      rawActorUid,
      displayAuthor: isEn ? "Amor Diario" : "Amor Diario",
      sharedByLabel: ""
    };
  }
  const mine = Boolean(uid && rawSenderUid === uid);
  return {
    role: mine ? "mine" : "partner",
    mine,
    isVarka: false,
    isSystem: false,
    rawSenderUid,
    rawActorUid,
    displayAuthor: String(msg?.senderName || "").trim() || (mine ? t(state.lang, "weeklyMine") : partnerName),
    sharedByLabel: ""
  };
}

async function saveChatLetterToJar(msg) {
  const stripped = String(msg.messageText || "")
    .replace(/^\[CARTA_ROMANTICA\]:/, "")
    .replace(/^\[DUELO_PREGUNTAS\]:/, "")
    .trim();
  const cleaned = sanitizeLetterMarkdown(stripped);
  const varka = isVarkaMessage(msg, stripped);
  const title = varka
    ? (state.lang === "en" ? "Special letter from Varka AI" : "Carta especial de Varka IA")
    : (state.lang === "en"
      ? `Letter from ${msg.senderName || "Partner"}`
      : `Carta de ${msg.senderName || "Tu pareja"}`);
  await saveChatMemoryItem({ memoryType: "note", title, body: cleaned, emoji: varka ? "✨" : "💌" });
}

async function saveChatNoteItToGallery(msg) {
  const safeImg = sanitizeBase64(msg?.imageBase64 || "");
  if (!safeImg) return;
  const existing = state.memories.find((m) =>
    m.memoryType === "noteit" &&
    m.imageBase64 &&
    m.imageBase64.length === safeImg.length &&
    m.imageBase64.slice(0, 120) === safeImg.slice(0, 120)
  );
  if (existing) {
    showToast(state.lang === "en" ? "Already saved in gallery 🎨" : "Este NoteIt ya está en tu galería 🎨");
    return;
  }
  const title = state.lang === "en"
    ? `NoteIt from ${msg.senderName || "Partner"}`
    : `NoteIt de ${msg.senderName || "Tu pareja"}`;
  await saveChatMemoryItem({
    memoryType: "noteit",
    title,
    body: "NoteIt guardado desde el chat",
    emoji: "🎨",
    imageBase64: safeImg
  });
}

async function handleVoiceToggleClick() {
  const isEn = state.lang === "en";
  if (state.chat.isRecording) {
    const result = await voiceRecorder.stopAndEncode();
    state.chat.isRecording = false;
    state.chat.recordingSec = 0;
    if (!result || result.error) {
      playSound("ERROR");
      state.chat.voiceError = isEn
        ? "Audio is empty or too large (max 15s / ~240 KB)."
        : "El audio está vacío o es muy largo (máx. 15s / ~240 KB).";
      render();
      return;
    }
    state.chat.voiceError = result.isWebmFallback
      ? (isEn
          ? "Note: your browser recorded in WebM; iPhone Safari uses M4A/AAC matching Android."
          : "Nota: este navegador grabó en WebM; en iPhone Safari se graba en M4A/AAC compatible con Android.")
      : "";
    await sendChatMessage({
      text: isEn ? `🎙️ Voice note (${result.durationSec}s)` : `🎙️ Nota de voz (${result.durationSec}s)`,
      msgType: "voice",
      audioBase64: result.base64,
      audioDurationSec: result.durationSec
    });
    return;
  }

  state.chat.voiceError = "";
  const started = await voiceRecorder.start({
    onTick: (sec) => {
      state.chat.recordingSec = sec;
      const timerNode = document.getElementById("chat-rec-timer");
      if (timerNode) timerNode.textContent = `${isEn ? "Recording…" : "Grabando…"} ${sec}s / 15s`;
    },
    onAutoStop: () => {
      if (state.chat.isRecording) handleVoiceToggleClick();
    }
  });
  if (started.ok) {
    state.chat.isRecording = true;
    state.chat.recordingSec = 0;
    playSound("WHISPER");
  } else {
    playSound("ERROR");
    if (started.reason === "permission") {
      state.chat.voiceError = isEn
        ? "Enable microphone permission to send voice notes."
        : "Activa el permiso de micrófono para enviar notas de voz.";
    } else if (started.reason === "unsupported") {
      state.chat.voiceError = isEn
        ? "This browser does not support audio recording."
        : "Este navegador no admite grabación de audio.";
    } else {
      state.chat.voiceError = isEn
        ? "Could not start voice recording."
        : "No se pudo iniciar la grabación de voz.";
    }
  }
  render();
}

function handleVoiceCancelClick() {
  voiceRecorder.stopSilently();
  state.chat.isRecording = false;
  state.chat.recordingSec = 0;
  playSound("TAP");
  render();
}

function handlePlayVoice(msg) {
  if (!msg || !msg.audioBase64) return;
  playSound("TAP");
  if (state.chat.playingMessageId === msg.id) {
    voicePlayer.stop();
    state.chat.playingMessageId = null;
    render();
    return;
  }
  state.chat.voiceError = "";
  state.chat.playingMessageId = msg.id;
  render();
  voicePlayer.playBase64(
    msg.id,
    msg.audioBase64,
    () => {
      state.chat.playingMessageId = null;
      render();
    },
    () => {
      state.chat.playingMessageId = null;
      state.chat.voiceError = state.lang === "en"
        ? "Could not play this audio format in your browser."
        : "No se pudo reproducir este formato de audio en este navegador.";
      render();
    }
  );
}

function jumpToMessageById(msgId) {
  if (!msgId) return;
  const node = document.getElementById(`chat-msg-${msgId}`);
  if (node) {
    node.scrollIntoView({ behavior: "smooth", block: "center" });
    state.chat.highlightMsgId = msgId;
    node.classList.add("is-highlight");
    setTimeout(() => {
      node.classList.remove("is-highlight");
      if (state.chat.highlightMsgId === msgId) state.chat.highlightMsgId = "";
    }, 1400);
  }
}

function scrollChatToBottom(smooth = false) {
  requestAnimationFrame(() => {
    const box = document.getElementById("chat-messages-box");
    if (box) {
      box.scrollTo({ top: box.scrollHeight, behavior: smooth ? "smooth" : "auto" });
      state.chat.isNearBottom = true;
      state.chat.lastScrollTop = box.scrollTop;
    }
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
        await fsMod.setDoc(ref, {
          memberUids: memberUids(),
          displayName,
          moodEmoji: mood.emoji,
          moodLabel: label,
          lastActiveAtMillis: now,
          updatedAt: fsMod.serverTimestamp()
        }, { merge: true });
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
      state.syncError = null;
      state.lastSyncAtMs = Date.now();
    } catch (err) {
      console.warn(err);
      state.syncError = describeFirebaseError(err, "members");
      playSound("ERROR");
      showToast(`${state.syncError.code}: ${state.syncError.message}`);
      render();
      return;
    }
  }
  playSound(mood.id === "kiss" ? "KISS" : (mood.id === "hug" || mood.id === "miss" || mood.id === "thinking") ? "HEARTBEAT" : "CHIP_SELECT");
  triggerHeartPulse();
  showToast(t(state.lang, "toastMoodSaved"));
}

async function saveMoodNote(rawNote) {
  const cleanNote = String(rawNote || "").trim().slice(0, 160);
  const uid = myUid();
  const existing = getMyMember();
  const displayName = (state.user?.displayName || state.profile?.boyfriendName || existing?.displayName || t(state.lang, "weeklyMine")).slice(0, 60);
  const moodEmoji = (existing?.moodEmoji || "🥰").slice(0, 16);
  const moodLabel = (existing?.moodLabel || t(state.lang, "mood_happy") || "Feliz").slice(0, 40);
  const now = Date.now();

  const existingIdx = state.members.findIndex((m) => m.userId === uid);
  const updated = { userId: uid, displayName, moodEmoji, moodLabel, moodNote: cleanNote, updatedAtMs: now };
  if (existingIdx >= 0) state.members[existingIdx] = { ...state.members[existingIdx], ...updated };
  else state.members.unshift(updated);
  state.moodNoteDraft = cleanNote;
  state.moodNoteDirty = false;
  persistCache();
  render();

  if (isCloudReady()) {
    try {
      const { db, fsMod } = state.fb;
      const coupleId = state.profile.coupleId;
      const ref = fsMod.doc(db, "couples", coupleId, "members", uid);
      const snap = await fsMod.getDoc(ref);
      const payload = {
        memberUids: memberUids(),
        displayName,
        moodEmoji,
        moodLabel,
        moodNote: cleanNote || null,
        lastActiveAtMillis: now,
        updatedAt: fsMod.serverTimestamp()
      };
      if (snap.exists()) {
        await fsMod.setDoc(ref, payload, { merge: true });
      } else {
        await fsMod.setDoc(ref, {
          userId: uid,
          ...payload,
          locationShared: false,
          createdAt: fsMod.serverTimestamp()
        });
      }
      state.syncError = null;
      state.lastSyncAtMs = Date.now();
    } catch (err) {
      console.warn("saveMoodNote error:", err);
      state.syncError = describeFirebaseError(err, "members");
      playSound("ERROR");
      showToast(`${state.syncError.code}: ${state.syncError.message}`);
      render();
      return;
    }
  }
  playSound(cleanNote ? "SUCCESS" : "TAP");
  showToast(cleanNote ? "Nota rápida diaria guardada 💌" : "Nota rápida borrada");
}

async function upsertMemoryNoGetWeb(coupleId, docId, knownExists, createPayload, updatePayload, useMerge = false) {
  const { db, fsMod } = state.fb;
  const ref = fsMod.doc(db, "couples", coupleId, "memories", docId);
  const writeCreate = () => (useMerge ? fsMod.setDoc(ref, createPayload, { merge: true }) : fsMod.setDoc(ref, createPayload));
  if (knownExists) {
    try {
      await fsMod.updateDoc(ref, updatePayload);
      return;
    } catch (err) {
      if (err?.code === "not-found" || err?.code === "permission-denied") {
        await writeCreate();
        return;
      }
      throw err;
    }
  }
  try {
    await writeCreate();
  } catch (err) {
    if (err?.code === "permission-denied" || err?.code === "already-exists") {
      await fsMod.updateDoc(ref, updatePayload);
      return;
    }
    throw err;
  }
}

async function saveTurnGameStateToCloud(gameKey, title, jsonBody, emoji = "🎮") {
  const safeKey = String(gameKey || "").replace(/[^a-z0-9_]/gi, "").toLowerCase().slice(0, 16);
  if (!safeKey) return;
  const uid = myUid();
  const docId = `turngame_${safeKey}`;
  const category = `turngame_${safeKey}`;
  const cleanTitle = String(title || "Minijuego").trim().slice(0, 120) || "Minijuego";
  const cleanBody = String(jsonBody || "{}").slice(0, 4000);
  const cleanEmoji = String(emoji || "🎮").slice(0, 16);
  const now = Date.now();
  const knownExists = state.memories.some((m) => m.id === docId);
  const coupleFallback = normalizeCoupleId(state.profile?.coupleId || "") || "preview";

  upsertLocalMemory({
    id: docId,
    coupleId: coupleFallback,
    authorUid: uid,
    memberUids: memberUids(),
    memoryType: "quiz",
    title: cleanTitle,
    body: cleanBody,
    category,
    emoji: cleanEmoji,
    eventTimestamp: now,
    createdAtMs: now,
    updatedAtMs: now
  });
  persistCache();

  if (!isCloudReady()) return;
  try {
    const { fsMod } = state.fb;
    const coupleId = resolveCoupleDocId(state.profile?.coupleId || "");
    if (!coupleId || coupleId.length < 4) return;
    await upsertMemoryNoGetWeb(coupleId, docId, knownExists, {
      coupleId,
      authorUid: uid,
      memberUids: memberUids(),
      memoryType: "quiz",
      title: cleanTitle,
      body: cleanBody,
      category,
      emoji: cleanEmoji,
      eventTimestamp: now,
      createdAt: fsMod.serverTimestamp(),
      updatedAt: fsMod.serverTimestamp()
    }, {
      title: cleanTitle,
      body: cleanBody,
      category,
      emoji: cleanEmoji,
      eventTimestamp: now,
      updatedAt: fsMod.serverTimestamp()
    });
    state.syncError = null;
    state.lastSyncAtMs = Date.now();
  } catch (err) {
    console.warn("saveTurnGameStateToCloud error:", err);
    const linked = Boolean(typeof getPartnerMember === "function" && getPartnerMember());
    if (!(linked && err?.code === "permission-denied")) {
      state.syncError = describeFirebaseError(err, "memories");
      showToast(`${state.syncError.code}: ${state.syncError.message}`);
    }
    scheduleRender();
  }
  if (safeKey === "ttt" || safeKey === "c4" || safeKey === "rps" || safeKey === "kiss") {
    recordChallengeHistoryWeb(safeKey, cleanBody);
  }
}

// ---------------------------------------------------------------------------
// v9.1 Social Modules: Screen Invasion (turngame_invasion) & Challenge History
// ---------------------------------------------------------------------------
const INVASION_SEEN_KEY = "amor_diario_invasion_seen_ids";
const HISTORY_CACHE_KEY = "amor_diario_challenge_history_v1";
const INVASION_COOLDOWN_MS = 4000;
const INVASION_MAX_AGE_MS = 30 * 60 * 1000;
const INVASION_STICKERS = [
  ["🐙", "Pulpito travieso"],
  ["🐱", "Michi curioso"],
  ["👻", "Fantasmita dulce"],
  ["🧸", "Osito abrazo"],
  ["🦋", "Mariposa rápida"],
  ["🐸", "Ranita saltarina"],
  ["💖", "Lluvia de amor"],
  ["✨", "Chispa mágica"]
];
let lastInvasionSentAtMs = 0;
let lastNotifiedInvasionId = "";

function loadSeenInvasionIds() {
  try {
    const raw = localStorage.getItem(INVASION_SEEN_KEY) || "";
    return new Set(raw.split(",").map((s) => s.trim()).filter(Boolean));
  } catch {
    return new Set();
  }
}

function markInvasionSeen(eventId) {
  if (!eventId) return;
  const set = loadSeenInvasionIds();
  set.add(eventId);
  const next = Array.from(set).slice(-60);
  try { localStorage.setItem(INVASION_SEEN_KEY, next.join(",")); } catch { /* ignore */ }
}

function getActivePartnerUidForSocial() {
  const pm = typeof getPartnerMember === "function" ? getPartnerMember() : null;
  return (pm?.userId || state.profile?.partnerUid || "").trim();
}

function isCoupleLinkedForSocial() {
  const pUid = getActivePartnerUidForSocial();
  const members = Array.isArray(state.couple?.memberUids) ? state.couple.memberUids.filter(Boolean) : [];
  return Boolean(pUid && myUid() && pUid !== myUid() && members.length >= 2);
}

function getValidIncomingInvasion() {
  if (!isCoupleLinkedForSocial()) return null;
  const doc = (state.memories || []).find((m) => m.id === "turngame_invasion");
  if (!doc?.body) return null;
  try {
    const ev = JSON.parse(doc.body);
    const id = String(ev?.eventId || "").trim();
    const sender = String(ev?.senderUid || "").trim();
    const target = String(ev?.targetUid || "").trim();
    const pUid = getActivePartnerUidForSocial();
    const uId = myUid();
    if (!id || sender !== pUid || target !== uId) return null;
    if (loadSeenInvasionIds().has(id)) return null;
    const created = Number(ev?.createdAtMs || 0);
    if (created > 0 && Date.now() - created > INVASION_MAX_AGE_MS) return null;
    return ev;
  } catch {
    return null;
  }
}

async function sendScreenInvasion(sticker, label, reaction = "", kind = "invasion") {
  if (!isCoupleLinkedForSocial()) {
    showToast("Vincula a tu pareja antes de enviar invasiones.");
    return;
  }
  const now = Date.now();
  if (now - lastInvasionSentAtMs < INVASION_COOLDOWN_MS) {
    showToast("Espera unos segundos antes de volver a invadir.");
    return;
  }
  lastInvasionSentAtMs = now;
  const ev = {
    eventId: `inv_${now}_${Math.random().toString(36).slice(2, 10)}`,
    senderUid: myUid(),
    targetUid: getActivePartnerUidForSocial(),
    sticker: String(sticker || "🐙").slice(0, 12),
    label: String(label || (kind === "love_tap" ? "¡Cariño enviado!" : "¡Te invadí!")).slice(0, 40),
    reaction: String(reaction || "").trim().slice(0, 60),
    kind: kind === "love_tap" ? "love_tap" : "invasion",
    createdAtMs: now
  };
  playSound(kind === "love_tap" ? "HEARTBEAT" : "MSG_SENT");
  if (kind === "love_tap") triggerHeartPulse();
  await saveTurnGameStateToCloud("invasion", kind === "love_tap" ? "Cariño enviado" : "Invasión de pantalla", JSON.stringify(ev), ev.sticker);
  showToast(kind === "love_tap" ? "Cariño enviado 💖" : `¡Invasión ${ev.sticker} enviada!`);
}

function openSendInvasionDialog() {
  if (!isCoupleLinkedForSocial()) {
    showToast("Vincula a tu pareja antes de enviar invasiones.");
    return;
  }
  let chosen = INVASION_STICKERS[0];
  let noteText = "";
  const build = () => {
    const input = el("input", {
      type: "text",
      class: "input",
      maxlength: 60,
      value: noteText,
      placeholder: "Reacción corta opcional (ej: ¡Vine a saludar!)",
      oninput: (e) => { noteText = e.target.value; }
    });
    const grid = el("div", { class: "invasion-picker-grid" }, INVASION_STICKERS.map((opt) =>
      el("button", {
        type: "button",
        class: `btn btn-sm ${chosen[0] === opt[0] ? "btn-primary" : "btn-ghost"}`,
        text: `${opt[0]} ${opt[1]}`,
        onclick: () => {
          chosen = opt;
          playSound("CHIP_SELECT");
          state.modal = { type: "custom", content: build() };
          renderModal();
        }
      })
    ));
    return el("div", { class: "modal-card stack-sm", role: "dialog", "aria-modal": "true" }, [
      el("h3", { class: "card-title", text: "🐙 Invadir pantalla" }),
      el("p", { class: "card-subtitle", text: "Elige un sticker o criatura pequeña para aparecer en la pantalla de tu pareja." }),
      grid,
      input,
      el("div", { class: "row-gap", style: { justifyContent: "flex-end" } }, [
        el("button", {
          type: "button",
          class: "btn btn-ghost",
          text: "Cerrar",
          onclick: () => { state.modal = null; renderModal(); }
        }),
        el("button", {
          type: "button",
          class: "btn btn-primary",
          text: `Enviar ${chosen[0]}`,
          onclick: async () => {
            state.modal = null;
            renderModal();
            await sendScreenInvasion(chosen[0], chosen[1], noteText, "invasion");
          }
        })
      ])
    ]);
  };
  state.modal = { type: "custom", content: build() };
  renderModal();
}

function renderScreenInvasionOverlay() {
  let root = document.getElementById("screen-invasion-root");
  if (!root) {
    root = document.createElement("div");
    root.id = "screen-invasion-root";
    root.className = "screen-invasion-root";
    document.body.appendChild(root);
  }
  if (document.hidden || state.modal) {
    root.replaceChildren();
    return;
  }
  const ev = getValidIncomingInvasion();
  if (!ev) {
    if (root.childNodes.length) root.replaceChildren();
    return;
  }
  if (lastNotifiedInvasionId !== ev.eventId) {
    lastNotifiedInvasionId = ev.eventId;
    playSound(ev.kind === "love_tap" ? "HEARTBEAT" : "CHIP_SELECT");
  }
  const isLove = ev.kind === "love_tap";
  const partnerName = state.profile?.girlfriendNickname || state.profile?.girlfriendName || "Tu pareja";
  const card = el("div", { class: `invasion-card ${isLove ? "is-love" : ""}`, role: "status", "aria-live": "polite" }, [
    el("div", { class: "invasion-head" }, [
      el("span", { class: "invasion-sticker", text: ev.sticker || "🐙" }),
      el("div", { class: "invasion-copy" }, [
        el("strong", { text: isLove ? `Cariño de ${partnerName}` : `¡Invasión de ${partnerName}!` }),
        el("div", { class: "small muted", text: ev.reaction || ev.label || "¡Hola!" })
      ]),
      el("button", {
        type: "button",
        class: "btn btn-ghost btn-sm invasion-close-btn",
        "aria-label": "Espantar invasión",
        text: "✕",
        onclick: () => {
          markInvasionSeen(ev.eventId);
          playSound("TAP");
          renderScreenInvasionOverlay();
        }
      })
    ]),
    el("div", { class: "invasion-actions" }, [
      el("button", {
        type: "button",
        class: "btn btn-ghost btn-sm",
        text: "Devolver",
        onclick: async () => {
          markInvasionSeen(ev.eventId);
          renderScreenInvasionOverlay();
          await sendScreenInvasion("🐙", "¡Te devolví la invasión!", "¡Ahí va de vuelta!", "invasion");
        }
      }),
      el("button", {
        type: "button",
        class: "btn btn-primary btn-sm",
        text: "💖 Cariño",
        onclick: async () => {
          markInvasionSeen(ev.eventId);
          renderScreenInvasionOverlay();
          await sendScreenInvasion("💖", "¡Cariño enviado!", "Te mandó un toque de cariño", "love_tap");
        }
      })
    ])
  ]);
  root.replaceChildren(card);
}

function loadChallengeHistoryState() {
  const doc = (state.memories || []).find((m) => m.id === "turngame_history");
  if (doc?.body) {
    try {
      const parsed = JSON.parse(doc.body);
      try { localStorage.setItem(HISTORY_CACHE_KEY, JSON.stringify(parsed)); } catch { /* ignore */ }
      return { entries: Array.isArray(parsed.entries) ? parsed.entries : [], streaks: parsed.streaks || {}, updatedAtMs: Number(parsed.updatedAtMs || 0) };
    } catch { /* ignore */ }
  }
  try {
    const raw = localStorage.getItem(HISTORY_CACHE_KEY);
    if (raw) {
      const parsed = JSON.parse(raw);
      return { entries: Array.isArray(parsed.entries) ? parsed.entries : [], streaks: parsed.streaks || {}, updatedAtMs: Number(parsed.updatedAtMs || 0) };
    }
  } catch { /* ignore */ }
  return { entries: [], streaks: {}, updatedAtMs: 0 };
}

function recordChallengeHistoryWeb(gameKey, jsonBody) {
  try {
    const obj = JSON.parse(jsonBody);
    const uId = myUid();
    const pUid = getActivePartnerUidForSocial();
    let entryId = "";
    let winnerUid = "";
    let actorUid = obj.actorUid || obj.lastActorUid || uId;
    let summary = "";
    if (gameKey === "ttt" || gameKey === "c4") {
      if (!obj.winnerUid) return;
      const r = Number(obj.round || 1);
      entryId = `${gameKey}_r${r}_${String(obj.winnerUid).slice(0, 6)}`;
      winnerUid = String(obj.winnerUid);
      summary = `Ronda ${r}`;
    } else if (gameKey === "rps") {
      if (!obj.revealed || !obj.lastRoundWinnerUid) return;
      const r = Number(obj.round || 1);
      entryId = `rps_r${r}_${String(obj.lastRoundWinnerUid).slice(0, 6)}`;
      winnerUid = String(obj.lastRoundWinnerUid);
      summary = `Ronda ${r}`;
    } else if (gameKey === "kiss") {
      const scores = obj.scores || {};
      const mySc = Number(scores[uId] || 0);
      const pSc = pUid ? Number(scores[pUid] || 0) : 0;
      const total = mySc + pSc;
      if (total <= 0 || total % 5 !== 0) return;
      winnerUid = mySc > pSc ? uId : (pSc > mySc ? (pUid || "DRAW") : "DRAW");
      actorUid = obj.senderUid || uId;
      entryId = `kiss_t${total}_r${Number(obj.round || 1)}`;
      summary = `${mySc}-${pSc} 💋`;
    } else {
      return;
    }
    const curr = loadChallengeHistoryState();
    if (curr.entries.some((e) => e.id === entryId)) return;
    const now = Date.now();
    const nextStreaks = { ...(curr.streaks || {}) };
    if (winnerUid && winnerUid !== "DRAW") {
      nextStreaks[winnerUid] = (Number(nextStreaks[winnerUid]) || 0) + 1;
      if (pUid && pUid !== winnerUid) nextStreaks[pUid] = 0;
      if (actorUid && actorUid !== winnerUid) nextStreaks[actorUid] = 0;
    }
    const nextState = {
      entries: [{ id: entryId, mode: gameKey, winnerUid, actorUid, ts: now, summary }, ...curr.entries].slice(0, 18),
      streaks: nextStreaks,
      updatedAtMs: now
    };
    try { localStorage.setItem(HISTORY_CACHE_KEY, JSON.stringify(nextState)); } catch { /* ignore */ }
    saveTurnGameStateToCloud("history", "Historial de retos", JSON.stringify(nextState).slice(0, 3900), "🏆");
  } catch {
    // ignore malformed payload
  }
}

function renderChallengeHistoryCard() {
  const hist = loadChallengeHistoryState();
  const uId = myUid();
  const partnerName = state.profile?.girlfriendNickname || state.profile?.girlfriendName || "Tu pareja";
  const myStreak = Number(hist.streaks?.[uId] || 0);
  const modeNames = { ttt: "3 en raya", c4: "Conecta 4", rps: "Piedra, papel o tijera", kiss: "Reto de besos" };
  return el("div", { class: "pairing-box stack-sm" }, [
    el("div", { class: "pairing-req-head" }, [
      el("strong", { text: "🏆 Historial de retos" }),
      el("button", {
        type: "button",
        class: "btn btn-ghost btn-sm",
        disabled: !isCoupleLinkedForSocial(),
        text: "🐙 Invadir",
        onclick: () => { playSound("TAP"); openSendInvasionDialog(); }
      })
    ]),
    myStreak > 0 ? el("div", { class: "small", style: { fontWeight: "800", color: "var(--primary)" }, text: `🔥 Tu racha actual: ${myStreak}` }) : null,
    hist.entries.length === 0
      ? el("div", { class: "pairing-status info", text: "Aún no hay partidas registradas. Juega Arena 3D o Reto de besos para llenar el historial." })
      : el("div", { class: "history-mini-list" }, hist.entries.slice(0, 5).map((entry) => {
          const outcome = entry.winnerUid === "DRAW" ? "Empate" : (entry.winnerUid === uId ? "Ganaste" : `Ganó ${partnerName}`);
          const d = entry.ts ? new Date(entry.ts).toLocaleString("es", { day: "2-digit", month: "short", hour: "2-digit", minute: "2-digit" }) : "";
          return el("div", { class: "history-mini-row" }, [
            el("div", {}, [
              el("div", { style: { fontWeight: "700", fontSize: "0.84rem" }, text: `${modeNames[entry.mode] || entry.mode} · ${outcome}` }),
              el("div", { class: "small muted", text: d })
            ]),
            entry.summary ? el("span", { class: "pairing-pill accepted", text: entry.summary }) : null
          ]);
        }))
  ]);
}

function applyAndSyncThemePrefs(nextPrefs, {
  syncCloud = false,
  playSfx = false,
  sfxKey = "CHIP_SELECT",
  persistSyncMs = null,
  useScheduledRender = false,
  preserveDarkPref = null
} = {}) {
  const resolvedInput = {
    themePreset: getThemePreset(nextPrefs?.themePreset || state.themePrefs.themePreset).key,
    colorAccentPreset: getColorAccent(nextPrefs?.colorAccentPreset || state.themePrefs.colorAccentPreset).key,
    quietModeEnabled: typeof nextPrefs?.quietModeEnabled === "boolean"
      ? nextPrefs.quietModeEnabled
      : Boolean(state.themePrefs.quietModeEnabled),
    fontPreset: getFontPreset(nextPrefs?.fontPreset || state.themePrefs.fontPreset).key
  };
  const syncMs = persistSyncMs ?? Date.now();
  state.lastAppliedThemeSyncMs = syncMs;
  state.themePrefs = resolvedInput;
  const resolvedTheme = saveThemePrefs(resolvedInput);
  try {
    localStorage.setItem("amor_diario_theme_sync_ms", String(syncMs));
    if (typeof preserveDarkPref === "boolean") {
      localStorage.setItem("is_dark_mode", String(preserveDarkPref));
    } else if (resolvedInput.themePreset === "fallout_vault3") {
      localStorage.setItem("is_dark_mode", "true");
    } else {
      localStorage.setItem("is_dark_mode", String(Boolean(resolvedTheme.isDark)));
    }
  } catch {
    // ignore storage quota / private mode errors
  }
  applyThemeToDocument(resolvedInput);
  syncAnimationDataset();
  ambientBg.update();
  if (playSfx) playSound(sfxKey);
  if (syncCloud) syncUserThemeConfigToCloud(resolvedInput);
  if (useScheduledRender) {
    scheduleRender();
  } else {
    render();
  }
}

async function syncUserThemeConfigToCloud(prefs) {
  if (!isCloudReady()) return;
  try {
    const { fsMod } = state.fb;
    const coupleId = resolveCoupleDocId(state.profile?.coupleId || "");
    if (!coupleId || coupleId.length < 4) return;
    const uid = myUid();
    const safeUid = uid.replace(/[^a-zA-Z0-9_-]/g, "_").slice(0, 80) || "user";
    const docId = `theme_cfg_${safeUid}`;
    const now = Date.now();
    state.lastAppliedThemeSyncMs = now;
    try { localStorage.setItem("amor_diario_theme_sync_ms", String(now)); } catch { /* ignore */ }
    const body = JSON.stringify({
      themePreset: prefs.themePreset,
      colorAccentPreset: prefs.colorAccentPreset,
      quietModeEnabled: Boolean(prefs.quietModeEnabled),
      fontPreset: prefs.fontPreset,
      updatedAtMs: now
    });
    const knownExists = state.memories.some((m) => m.id === docId);
    await upsertMemoryNoGetWeb(coupleId, docId, knownExists, {
      coupleId,
      authorUid: uid,
      memberUids: memberUids(),
      memoryType: "tastes",
      title: "Tema visual",
      body,
      category: THEME_CATEGORY,
      emoji: "🎨",
      eventTimestamp: now,
      createdAt: fsMod.serverTimestamp(),
      updatedAt: fsMod.serverTimestamp()
    }, {
      title: "Tema visual",
      body,
      category: THEME_CATEGORY,
      emoji: "🎨",
      eventTimestamp: now,
      updatedAt: fsMod.serverTimestamp()
    }, true);
    state.syncError = null;
    state.lastSyncAtMs = Date.now();
  } catch (err) {
    console.warn("syncUserThemeConfigToCloud error:", err);
    const linked = Boolean(typeof getPartnerMember === "function" && getPartnerMember());
    if (!(linked && err?.code === "permission-denied")) {
      state.syncError = describeFirebaseError(err, "memories");
      showToast(`${state.syncError.code}: ${state.syncError.message}`);
    } else {
      showToast(describeFirebaseError(err, "memories").message);
    }
    render();
  }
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
  const knownExists = state.memories.some((m) => m.id === docId);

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
      const { fsMod } = state.fb;
      const coupleId = resolveCoupleDocId(state.profile?.coupleId || "");
      if (!coupleId || coupleId.length < 4) {
        showToast(t(state.lang, "diagBannerNoCoupleTitle"));
        return;
      }
      await upsertMemoryNoGetWeb(coupleId, docId, knownExists, {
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
      }, {
        title: cleanMsg,
        body: cleanMsg,
        category: THINKING_CATEGORY,
        emoji,
        eventTimestamp: expiresAt,
        updatedAt: fsMod.serverTimestamp()
      });
      state.syncError = null;
    } catch (err) {
      console.warn(err);
      const friendly = describeFirebaseError(err, "memories");
      const linked = Boolean(typeof getPartnerMember === "function" && getPartnerMember());
      if (!(linked && err?.code === "permission-denied")) {
        state.syncError = friendly;
      }
      showToast(`[${friendly.code}] ${friendly.message}`);
      render();
      return;
    }
  }
  playSound("HEARTBEAT");
  triggerHeartPulse();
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
        await fsMod.setDoc(ref, {
          title: "Árbol de Navidad",
          body: encoded,
          category: TREE_CATEGORY,
          emoji: "🎄",
          eventTimestamp: now,
          updatedAt: fsMod.serverTimestamp()
        }, { merge: true });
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
      state.syncError = null;
    } catch (err) {
      console.warn(err);
      state.syncError = describeFirebaseError(err, "christmas_tree");
      showToast(`[${state.syncError.code}] ${state.syncError.message}`);
      render();
      return;
    }
  }
  playSound("SUCCESS");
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
      state.syncError = null;
    } catch (err) {
      console.warn(err);
      state.syncError = describeFirebaseError(err, "gift");
      showToast(`[${state.syncError.code}] ${state.syncError.message}`);
      render();
      return false;
    }
  }
  playSound("SUCCESS");
  triggerHeartPulse();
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
      await fsMod.setDoc(fsMod.doc(db, "couples", state.profile.coupleId, "memories", memoryId), {
        openedByUid: myUid(),
        openedAtMillis: now,
        updatedAt: fsMod.serverTimestamp()
      }, { merge: true });
      state.syncError = null;
    } catch (err) {
      console.warn(err);
      state.syncError = describeFirebaseError(err, "memories");
      showToast(`[${state.syncError.code}] ${state.syncError.message}`);
      render();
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
      state.syncError = null;
    } catch (err) {
      console.warn(err);
      state.syncError = describeFirebaseError(err, "capsule");
      showToast(`[${state.syncError.code}] ${state.syncError.message}`);
      render();
      return false;
    }
  }
  playSound("SUCCESS");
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
        await fsMod.setDoc(ref, {
          answerText: clean,
          authorName,
          updatedAt: fsMod.serverTimestamp()
        }, { merge: true });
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
      state.syncError = null;
    } catch (err) {
      console.warn(err);
      state.syncError = describeFirebaseError(err, "blindQuestions");
      showToast(`[${state.syncError.code}] ${state.syncError.message}`);
      render();
      return;
    }
  }
  playSound("SUCCESS");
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
      class: `light-bulb tree-light-dot delay-${idx % 4}`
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
  return [
    { id: "home", icon: "🏠", label: t(state.lang, "navHome") },
    { id: "moments", icon: "💌", label: t(state.lang, "navMoments"), short: t(state.lang, "navMomentsShort") },
    { id: "games", icon: "🎮", label: t(state.lang, "navGames") },
    { id: "couple", icon: "💞", label: t(state.lang, "navCouple") },
    { id: "chat", icon: "💬", label: t(state.lang, "navChat") },
    { id: "settings", icon: "⚙️", label: t(state.lang, "navSettings") }
  ];
}

const _tabTransition = { dir: "none", startedAt: 0, timerId: null };

function setTab(tabId) {
  const prevTab = state.tab;
  if (prevTab === "games" && tabId !== "games") {
    stopGamesRuntime();
    state.games.karaokePlaying = false;
    state.games.fitnessRunning = false;
    if (state.games.karaokeRecording) {
      voiceRecorder.stopSilently();
      state.games.karaokeRecording = false;
      state.games.karaokeRecSec = 0;
    }
  }
  if (prevTab === "chat" && tabId !== "chat") {
    setTypingActive(false);
    voicePlayer.stop();
    state.chat.playingMessageId = null;
    if (state.chat.isRecording) {
      voiceRecorder.stopSilently();
      state.chat.isRecording = false;
      state.chat.recordingSec = 0;
    }
    state.chat.showHeaderMenu = false;
    state.chat.activeReactionPickerId = null;
  }
  if (prevTab === "couple" && tabId !== "couple") {
    detachCoupleTabListeners();
  }
  if (prevTab !== tabId) {
    playTabSound(tabId);
    const navItems = (() => {
      try {
        if (typeof getNavItems === "function") return getNavItems();
        if (typeof visibleNavItems === "function") return visibleNavItems();
      } catch (_err) {
        // Fallback below if navigation list is not initialized yet.
      }
      return [
        { id: "home" },
        { id: "chat" },
        { id: "couple" },
        { id: "games" },
        { id: "moments" },
        { id: "settings" }
      ];
    })();
    const prevIdx = navItems.findIndex((i) => i.id === prevTab);
    const nextIdx = navItems.findIndex((i) => i.id === tabId);
    _tabTransition.dir = (prevIdx >= 0 && nextIdx >= 0 && prevIdx !== nextIdx)
      ? (nextIdx > prevIdx ? "forward" : "backward")
      : "fade";
    _tabTransition.startedAt = performance.now();
    if (_tabTransition.timerId) clearTimeout(_tabTransition.timerId);
    _tabTransition.timerId = setTimeout(() => {
      _tabTransition.dir = "none";
      _tabTransition.timerId = null;
      const cur = document.querySelector("#view-root > .view-stack.is-tab-entering");
      if (cur) {
        cur.classList.remove("is-tab-entering", "is-tab-fade", "is-tab-forward", "is-tab-backward");
        cur.style.animationDelay = "";
      }
    }, 280);
  }
  state.tab = tabId;
  if (tabId === "couple") {
    attachCoupleTabListeners();
  }
  ensureChatPresenceTimer();
  render();
  if (tabId === "chat") {
    state.chat.initialScrollDone = false;
    state.chat.unreadWhileScrolledUp = 0;
    scrollChatToBottom();
    markLatestPartnerMessagesRead();
    updateMyPresence({ onlineNow: true, lastActiveAtMillis: Date.now() });
  } else {
    window.scrollTo({ top: 0, behavior: "smooth" });
  }
}

function statusBadgeInfo() {
  const phase = getSyncPhase();
  if (phase === "synced") return { cls: "synced", text: t(state.lang, "statusSynced") };
  if (phase === "connecting") return { cls: "offline", text: state.lang === "en" ? "Connecting…" : "Conectando…" };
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
  if (phase === "synced" || phase === "connecting" || state.tab === "settings") {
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
    actionBtn = el("button", { type: "button", class: "btn btn-gold btn-sm", text: t(state.lang, "pairBannerCta"), onclick: openPairingSection });
  } else if (phase === "error") {
    isError = true;
    title = t(state.lang, "diagBannerErrorTitle");
    body = `${state.syncError?.code ? `[${state.syncError.code}] ` : ""}${state.syncError?.message || t(state.lang, "toastErrGeneric")}`;
    actionBtn = el("button", { type: "button", class: "btn btn-ghost btn-sm", text: t(state.lang, "diagRetryBtn"), onclick: retrySync });
  }

  let dismissBtn = null;
  if (phase === "error") {
    dismissBtn = el("button", {
      type: "button",
      class: "btn btn-ghost btn-sm",
      "aria-label": "Cerrar",
      text: "×",
      onclick: () => {
        state.syncError = null;
        renderSyncBanner();
      }
    });
  }

  root.replaceChildren(
    el("div", { class: `diag-banner ${isError ? "is-error" : ""}` }, [
      el("div", { class: "diag-banner-text" }, [
        el("div", { class: "diag-banner-title", text: title }),
        el("div", { class: "diag-banner-body", text: body })
      ]),
      el("div", { class: "diag-banner-actions", style: "display:flex;gap:6px;align-items:center;flex-wrap:wrap;" }, [
        actionBtn,
        dismissBtn
      ].filter(Boolean))
    ])
  );
}

const SIDEBAR_COLLAPSE_KEY = "amor_web_sidebar_collapsed_v1";
const _webNavState = {
  collapsed: (() => {
    try { return localStorage.getItem(SIDEBAR_COLLAPSE_KEY) === "true"; } catch (_e) { return false; }
  })(),
  drawerOpen: false
};

function navGroupLabel(groupId) {
  const en = state.lang === "en";
  if (groupId === "couple") return en ? "Couple" : "Pareja";
  if (groupId === "activities") return en ? "Activities" : "Actividades";
  if (groupId === "settings") return en ? "Settings" : "Ajustes";
  return groupId;
}

function groupedNavSections() {
  const all = visibleNavItems();
  const byId = new Map(all.map((it) => [it.id, it]));
  const pick = (ids) => ids.map((id) => byId.get(id)).filter(Boolean);
  return [
    { id: "couple", title: navGroupLabel("couple"), items: pick(["home", "couple", "chat"]) },
    { id: "activities", title: navGroupLabel("activities"), items: pick(["moments", "games"]) },
    { id: "settings", title: navGroupLabel("settings"), items: pick(["settings"]) }
  ].filter((section) => section.items.length > 0);
}

function navCoupleStatusSummary() {
  const badge = statusBadgeInfo();
  const hasCouple = Boolean(state.profile?.coupleId);
  const partner = getPartnerMember();
  const partnerLabel = (partner?.displayName || partner?.name || partner?.handle || "").trim();
  const en = state.lang === "en";

  if (hasCouple && partnerLabel) {
    return {
      cls: badge.cls === "offline" ? "offline" : "synced",
      headline: partnerLabel,
      sub: en ? "Connected" : "Pareja conectada"
    };
  }
  if (hasCouple && state.online) {
    return {
      cls: badge.cls,
      headline: state.lang === "en" ? "Couple space" : "Espacio en pareja",
      sub: badge.text
    };
  }
  return {
    cls: badge.cls,
    headline: badge.text,
    sub: hasCouple ? (en ? "Offline mode" : "Modo sin conexión") : (en ? "Not linked yet" : "Sin vínculo activo")
  };
}

function syncWebNavShellState() {
  const shell = document.querySelector(".app-shell");
  if (shell) shell.classList.toggle("is-sidebar-collapsed", _webNavState.collapsed);
  const drawer = document.getElementById("mobile-drawer");
  const backdrop = document.getElementById("drawer-backdrop");
  if (drawer) {
    drawer.classList.toggle("is-open", _webNavState.drawerOpen);
    drawer.setAttribute("aria-hidden", _webNavState.drawerOpen ? "false" : "true");
  }
  if (backdrop) {
    backdrop.classList.toggle("is-open", _webNavState.drawerOpen);
    backdrop.setAttribute("aria-hidden", _webNavState.drawerOpen ? "false" : "true");
  }
  document.body.classList.toggle("nav-drawer-open", _webNavState.drawerOpen);
}

function toggleSidebarCollapsed() {
  _webNavState.collapsed = !_webNavState.collapsed;
  try { localStorage.setItem(SIDEBAR_COLLAPSE_KEY, _webNavState.collapsed ? "true" : "false"); } catch (_e) {}
  syncWebNavShellState();
  renderSidebar();
}

function setMobileDrawerOpen(open) {
  _webNavState.drawerOpen = Boolean(open);
  syncWebNavShellState();
}

if (typeof window !== "undefined" && !window.__amorWebNavKeysBound) {
  window.__amorWebNavKeysBound = true;
  document.addEventListener("keydown", (ev) => {
    if (ev.key === "Escape" && _webNavState.drawerOpen) {
      setMobileDrawerOpen(false);
    }
  });
}

function buildNavGroupsDom(linkClass, isCollapsed, onNavigate) {
  const sections = groupedNavSections();
  return el("nav", { class: "rail-groups", "aria-label": state.lang === "en" ? "Primary navigation" : "Navegación principal" },
    sections.map((sec) =>
      el("div", { class: "rail-group" }, [
        el("div", { class: "rail-group-title", text: sec.title }),
        el("div", { class: "rail-group-items" }, sec.items.map((it) => {
          const active = state.tab === it.id;
          return el("button", {
            type: "button",
            class: `${linkClass} ${active ? "active" : ""}`,
            title: isCollapsed ? it.label : "",
            "aria-label": it.label,
            "aria-current": active ? "page" : undefined,
            onclick: () => {
              onNavigate(it.id);
            }
          }, [
            el("span", { class: "rail-link-indicator", "aria-hidden": "true" }),
            el("span", { class: "rail-link-icon", text: it.icon, "aria-hidden": "true" }),
            el("span", { class: "rail-link-label", text: it.label })
          ]);
        }))
      ])
    )
  );
}

function buildCoupleStatusFooterDom() {
  const status = navCoupleStatusSummary();
  return el("div", { class: "rail-footer" }, [
    el("div", { class: `rail-status-card is-${status.cls}` }, [
      el("span", { class: "rail-status-dot", "aria-hidden": "true" }),
      el("div", { class: "rail-status-copy" }, [
        el("strong", { text: status.headline }),
        el("span", { text: status.sub })
      ])
    ]),
    el("div", { class: "rail-version-meta", text: "Amor Diario · Web" })
  ]);
}

function renderSidebar() {
  const sb = document.getElementById("sidebar");
  if (!sb) return;
  const collapsed = _webNavState.collapsed;
  sb.classList.toggle("is-collapsed", collapsed);
  syncWebNavShellState();

  const toggleLabel = collapsed
    ? (state.lang === "en" ? "Expand sidebar" : "Expandir menú lateral")
    : (state.lang === "en" ? "Collapse sidebar" : "Contraer menú lateral");

  sb.replaceChildren(
    el("div", { class: "rail-head" }, [
      el("div", { class: "rail-brand" }, [
        el("img", { src: "./icons/icon-192.png?v=9.5.5-ios", alt: t(state.lang, "appName"), class: "rail-brand-logo" }),
        el("div", { class: "rail-brand-text" }, [
          el("h1", { text: t(state.lang, "appName") }),
          el("span", { text: t(state.lang, "edition") })
        ])
      ]),
      el("button", {
        type: "button",
        id: "sidebar-collapse-btn",
        class: "rail-collapse-btn",
        title: toggleLabel,
        "aria-label": toggleLabel,
        "aria-expanded": collapsed ? "false" : "true",
        text: collapsed ? "»" : "«",
        onclick: toggleSidebarCollapsed
      })
    ]),
    buildNavGroupsDom("rail-link", collapsed, (tabId) => setTab(tabId)),
    buildCoupleStatusFooterDom()
  );
}

function renderMobileDrawer() {
  const drawer = document.getElementById("mobile-drawer");
  const backdrop = document.getElementById("drawer-backdrop");
  if (backdrop && !backdrop.__boundClose) {
    backdrop.__boundClose = true;
    backdrop.addEventListener("click", () => setMobileDrawerOpen(false));
  }
  if (!drawer) return;

  drawer.replaceChildren(
    el("div", { class: "drawer-head" }, [
      el("div", { class: "rail-brand" }, [
        el("img", { src: "./icons/icon-192.png?v=9.5.5-ios", alt: t(state.lang, "appName"), class: "rail-brand-logo" }),
        el("div", { class: "rail-brand-text" }, [
          el("h1", { text: t(state.lang, "appName") }),
          el("span", { text: t(state.lang, "edition") })
        ])
      ]),
      el("button", {
        type: "button",
        class: "drawer-close-btn",
        "aria-label": state.lang === "en" ? "Close menu" : "Cerrar menú",
        text: "×",
        onclick: () => setMobileDrawerOpen(false)
      })
    ]),
    buildNavGroupsDom("drawer-link", false, (tabId) => {
      setMobileDrawerOpen(false);
      setTab(tabId);
    }),
    buildCoupleStatusFooterDom()
  );
  syncWebNavShellState();
}

function renderTopbar() {
  const tb = document.getElementById("topbar");
  if (!tb) return;
  const status = navCoupleStatusSummary();
  const sections = groupedNavSections();
  const activeSection = sections.find((sec) => sec.items.some((i) => i.id === state.tab));
  const activeNav = visibleNavItems().find((i) => i.id === state.tab);
  const titleText = activeNav ? activeNav.label : t(state.lang, "appName");
  const eyebrowText = activeSection ? activeSection.title : t(state.lang, "edition");

  tb.replaceChildren(
    el("div", { class: "topbar-left" }, [
      el("button", {
        type: "button",
        id: "mobile-menu-btn",
        class: "topbar-menu-btn",
        "aria-label": state.lang === "en" ? "Open navigation menu" : "Abrir menú de navegación",
        "aria-controls": "mobile-drawer",
        "aria-expanded": _webNavState.drawerOpen ? "true" : "false",
        onclick: () => setMobileDrawerOpen(!_webNavState.drawerOpen)
      }, [
        el("span", { class: "hamburger-lines", "aria-hidden": "true" }, [
          el("span"),
          el("span"),
          el("span")
        ])
      ]),
      el("div", { class: "topbar-title-wrap" }, [
        el("div", { class: "topbar-eyebrow", text: eyebrowText }),
        el("h2", { class: "topbar-title", text: titleText })
      ])
    ]),
    el("div", { class: "status-pills" }, [
      el("div", { class: `pill ${status.cls}` }, [
        el("span", { class: "pill-dot" }),
        el("span", { text: status.cls === "synced" ? status.headline : status.sub })
      ])
    ])
  );
}

function renderBottomNav() {
  const bn = document.getElementById("bottom-nav");
  if (bn) {
    bn.hidden = true;
    bn.replaceChildren();
  }
  renderMobileDrawer();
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
  const myThinkingDocId = `thinking_${myUid().replace(/[^a-zA-Z0-9_-]/g, "_").slice(0, 80) || "user"}`;
  const partnerThinking = getActiveThinking(true);
  const myThinking = state.memories.find((m) => m.id === myThinkingDocId && (m.eventTimestamp || 0) > effectiveNow()) || null;
  const normalizeThinking = (txt) => String(txt || "").trim().toLowerCase().replace(/\s+/g, " ");
  const activeThinkingTexts = new Set();
  if (myThinking?.title) activeThinkingTexts.add(normalizeThinking(myThinking.title));
  if (partnerThinking?.title) activeThinkingTexts.add(normalizeThinking(partnerThinking.title));
  const showPartnerThinking = Boolean(
    partnerThinking &&
    partnerThinking.id !== myThinking?.id &&
    (!myThinking || normalizeThinking(partnerThinking.title) !== normalizeThinking(myThinking.title))
  );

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

  const presetChips = THINKING_PRESETS
    .filter((p) => !activeThinkingTexts.has(normalizeThinking(t(state.lang, `thinkingPreset_${p.key}`))))
    .map((p) =>
      el("button", {
        type: "button",
        class: "chip thinking-preset-chip",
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
    renderIosA2hsHomeBanner(),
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

    renderVarkaWidgetCard(),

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

      el("section", { class: "card thinking-card" }, [
        el("div", { class: "card-header thinking-card-header" }, [
          el("div", { class: "thinking-card-heading" }, [
            el("h3", { class: "card-title", text: `💭 ${t(state.lang, "thinkingTitle")}` }),
            el("p", { class: "card-subtitle thinking-card-subtitle", text: t(state.lang, "thinkingSub") })
          ])
        ]),
        myThinking ? el("div", { class: "thinking-active-box" }, [
          el("div", { class: "thinking-active-text" }, [
            el("div", { class: "thinking-active-title", text: `${myThinking.emoji || "💭"} ${myThinking.title}` }),
            el("div", { class: "thinking-active-meta", text: `${t(state.lang, "weeklyMine")} · ${t(state.lang, "thinkingExpiresIn")} ${formatRemainingShort(myThinking.eventTimestamp - effectiveNow())}` })
          ]),
          el("button", { type: "button", class: "btn btn-ghost thinking-clear-btn", text: t(state.lang, "thinkingClear"), onclick: clearMyThinkingStatus })
        ]) : null,
        showPartnerThinking ? el("div", { class: "thinking-active-box is-partner" }, [
          el("div", { class: "thinking-active-text" }, [
            el("div", { class: "thinking-active-title", text: `${partnerThinking.emoji || "💭"} ${partnerThinking.title}` }),
            el("div", { class: "thinking-active-meta", text: `${t(state.lang, "weeklyPartner")} · ${t(state.lang, "thinkingExpiresIn")} ${formatRemainingShort(partnerThinking.eventTimestamp - effectiveNow())}` })
          ])
        ]) : null,
        el("div", { class: "stack-sm" }, [
          presetChips.length ? el("div", { class: "chip-row thinking-presets-row" }, presetChips) : null,
          thinkingInput,
          el("div", { class: "row-gap thinking-actions-row" }, [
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
        el("div", { style: { minWidth: "0", flex: "1 1 auto" } }, [
          el("div", { style: { fontSize: "0.76rem", color: "var(--text-muted)", fontWeight: "700" }, text: t(state.lang, "partnerMoodLabel") }),
          el("div", { style: { fontWeight: "800", fontSize: "0.96rem" }, text: partnerMember?.moodLabel || t(state.lang, "partnerMoodEmpty") }),
          partnerMember?.moodNote ? el("div", {
            style: { fontSize: "0.84rem", color: "var(--primary)", marginTop: "3px", wordBreak: "break-word" },
            text: `“${partnerMember.moodNote}”`
          }) : null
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
      })),
      (() => {
        const moodNoteInput = el("input", {
          id: "home-mood-note-input",
          type: "text",
          class: "input",
          maxlength: 160,
          value: state.moodNoteDirty ? state.moodNoteDraft : (myMember?.moodNote || ""),
          placeholder: "📝 Nota rápida diaria (máx. 160 caracteres)...",
          oninput: (e) => {
            state.moodNoteDraft = e.target.value;
            state.moodNoteDirty = true;
          }
        });
        return el("div", { class: "stack-sm", style: { marginTop: "10px" } }, [
          el("div", { style: { fontWeight: "700", fontSize: "0.88rem" }, text: "📝 Tu nota rápida diaria" }),
          el("div", { class: "row-gap" }, [
            el("div", { style: { flex: "1 1 200px", minWidth: "0" } }, [moodNoteInput]),
            el("button", {
              type: "button",
              class: "btn btn-primary btn-sm",
              text: "Guardar nota",
              onclick: () => saveMoodNote(moodNoteInput.value)
            }),
            myMember?.moodNote ? el("button", {
              type: "button",
              class: "btn btn-ghost btn-sm",
              text: "Borrar",
              onclick: () => saveMoodNote("")
            }) : null
          ])
        ]);
      })()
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

  const isReadyUnopened = unlocked && !gift.openedAtMillis;
  return el("div", { class: `gift-card gift-under-tree ${unlocked ? "unlocked" : ""} ${isReadyUnopened ? "ready" : ""}` }, [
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
  playSound("CARD_OPEN");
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
// View 4: Couple Chat (Full Android CoupleChatScreen.kt Parity)
// ---------------------------------------------------------------------------
function renderChatAvatar(name, avatarBase64, photoUrl, small = false) {
  const initial = (String(name || "💞").trim()[0] || "💞").toUpperCase();
  const safeB64 = avatarBase64 ? sanitizeBase64(avatarBase64) : "";
  const hasPhoto = !safeB64 && typeof photoUrl === "string" && /^https?:\/\//i.test(photoUrl);
  const img = safeB64
    ? el("img", { src: `data:image/jpeg;base64,${safeB64}`, alt: `Avatar de ${name || ""}`, onerror: (e) => { e.target.replaceWith(document.createTextNode(initial)); } })
    : hasPhoto
      ? el("img", { src: photoUrl, alt: `Avatar de ${name || ""}`, onerror: (e) => { e.target.replaceWith(document.createTextNode(initial)); } })
      : el("span", { text: initial });
  return el("div", { class: `chat-avatar${small ? " sm" : ""}` }, [img]);
}

function renderChatView() {
  const isEn = state.lang === "en";
  const phase = getSyncPhase();
  const uid = myUid();
  const selfStatus = getSelfMemberStatus();
  const partnerStatus = getPartnerMemberStatus();
  const unifiedPartnerAv = getUnifiedPartnerAvatar();
  const resolvedPartnerB64 = unifiedPartnerAv.avatarBase64;
  const resolvedPartnerUrl = unifiedPartnerAv.photoUrl;
  const chatEditsMap = getChatEditsMap();
  const partnerName = getChatPartnerName();
  const presence = getChatPresenceInfo();
  const canShowReadReceipt = Boolean(
    state.prefs.readReceiptsEnabled &&
    selfStatus?.readReceiptsEnabled !== false &&
    partnerStatus?.readReceiptsEnabled !== false
  );

  const hasDraft = state.chat.draft.trim().length > 0;
  const msgInput = el("input", {
    id: "chat-message-input",
    type: "text",
    class: "input",
    maxlength: 4000,
    value: state.chat.draft,
    placeholder: state.chat.isRecording
      ? (isEn ? "Recording voice note…" : "Grabando nota de voz…")
      : t(state.lang, "chatPlaceholder"),
    disabled: state.chat.isRecording,
    oninput: (e) => {
      const next = e.target.value;
      state.chat.draft = next;
      setTypingActive(next.trim().length > 0);
      const actionBtn = document.getElementById("chat-send-mic-btn");
      if (actionBtn && !state.chat.isRecording) {
        const draftNow = next.trim().length > 0;
        actionBtn.classList.toggle("is-send", draftNow);
        actionBtn.textContent = draftNow ? "➤" : "🎙️";
        actionBtn.setAttribute("aria-label", draftNow ? t(state.lang, "chatSend") : (isEn ? "Record voice note" : "Grabar nota de voz"));
      }
    },
    onfocus: () => {
      requestAnimationFrame(() => {
        syncVisualViewportForKeyboard();
        const list = document.querySelector(".chat-card-full .chat-messages");
        if (list) list.scrollTop = list.scrollHeight;
      });
    },
    onkeydown: async (e) => {
      if (e.key === "Enter" && !e.shiftKey) {
        e.preventDefault();
        const val = state.chat.draft;
        if (!val.trim()) return;
        state.chat.draft = "";
        msgInput.value = "";
        await sendChatMessage({ text: val });
      }
    }
  });

  const stickers = ["❤️", "🥰", "🫂", "💋", "✨", "🎉", "☕", "🌸"];
  const msgItems = [];

  if (state.messages.length === 0) {
    msgItems.push(el("div", { class: "chat-empty-card" }, [
      el("div", { style: { fontSize: "2rem" }, text: "💌" }),
      el("div", { style: { fontFamily: "var(--font-display)", fontWeight: "800", fontSize: "1.05rem" }, text: isEn ? "Your private real-time chat" : "Tu chat privado en tiempo real" }),
      el("div", { style: { fontSize: "0.82rem", color: "var(--text-muted)" }, text: isEn ? "Send voice notes, NoteIt drawings, hugs or letters from the menu." : "Envía notas de voz, dibujos NoteIt, abrazos o cartas desde el menú." })
    ]));
  } else {
    state.messages.forEach((m, index) => {
      const prev = state.messages[index - 1];
      if (index === 0 || !isSameCalendarDay(m.createdAtMs, prev?.createdAtMs)) {
        msgItems.push(el("div", { class: "chat-date-pill", text: formatChatDateHeader(m.createdAtMs, state.lang) }));
      }

      const msgKey = m.id || `${index}_${String(m.senderUid || m.actorUid || "anon")}`;
      const editDoc = chatEditsMap.get(m.id);
      const validEdit = editDoc && m.senderUid && editDoc.authorUid === m.senderUid && editDoc.body ? editDoc : null;
      const effectiveMessageText = validEdit ? validEdit.body : m.messageText;
      const editedTimeText = validEdit?.eventTimestamp
        ? new Date(validEdit.eventTimestamp).toLocaleTimeString(state.lang, { hour: "2-digit", minute: "2-digit" })
        : "";
      const authorMeta = resolveChatAuthorMeta(m, uid, partnerName, isEn, effectiveMessageText);
      const mine = authorMeta.mine;
      const isVarka = authorMeta.isVarka;
      const isSystem = authorMeta.isSystem;
      const roleClass = authorMeta.role;
      const isSpecialLetter = m.msgType === "letter" || String(effectiveMessageText || "").startsWith("[CARTA_ROMANTICA]:");
      const isQuizDuel = m.msgType === "quiz" || String(effectiveMessageText || "").startsWith("[DUELO_PREGUNTAS]:");
      const isVoice = m.msgType === "voice" && Boolean(m.audioBase64);
      const isNoteIt = Boolean(m.imageBase64);
      const isHug = m.msgType === "hug";
      const isVideoCall = m.msgType === "video_call";
      const isVoiceCall = m.msgType === "voice_call" || m.msgType === "call_invite";
      const isStickerOnly = m.msgType === "sticker" && Boolean(m.stickerEmoji);
      const canEditMsg = mine && !isVarka && !isVoice && !isNoteIt && !isStickerOnly && !isVideoCall && !isVoiceCall && Boolean(m.id);
      const canDeleteMsg = (mine || (isVarka && authorMeta.rawSenderUid === uid)) && Boolean(m.id);
      const isSpecialBubble = isSpecialLetter || isVarka || isQuizDuel || isVideoCall || isVoiceCall;
      const activeReaction = (m.reactionEmoji && String(m.reactionEmoji).trim()) || (m.heartReaction ? "❤️" : null);
      const showPicker = state.chat.activeReactionPickerId === msgKey;
      const isPlayingVoice = state.chat.playingMessageId === m.id;
      const isSeenByPartner = mine &&
        canShowReadReceipt &&
        Number(m.createdAtMs || 0) > 0 &&
        Number(partnerStatus?.lastReadChatMillis || 0) >= Number(m.createdAtMs || 0);
      const timeText = m.createdAtMs ? new Date(m.createdAtMs).toLocaleTimeString(state.lang, { hour: "2-digit", minute: "2-digit" }) : (isEn ? "Now" : "Ahora");

      const contentNodes = [];
      contentNodes.push(el("div", { class: `chat-sender-name${isVarka ? " is-varka" : ""}`, text: authorMeta.displayAuthor }));
      if (authorMeta.sharedByLabel) {
        contentNodes.push(el("div", { class: "chat-varka-shared-by", text: authorMeta.sharedByLabel }));
      }

      if (m.replyToPreview) {
        contentNodes.push(el("button", {
          type: "button",
          class: "chat-quote-v2",
          onclick: (e) => {
            e.stopPropagation();
            if (m.replyToId) jumpToMessageById(m.replyToId);
          }
        }, [
          el("span", { class: "chat-quote-bar" }),
          el("span", { class: "chat-quote-content" }, [
            el("div", { class: "chat-quote-sender", text: m.replyToSenderName || (isEn ? "Message" : "Mensaje") }),
            el("div", { class: "chat-quote-preview", text: m.replyToPreview })
          ])
        ]));
      }

      const pollPayload = parseChatPollMessage(effectiveMessageText);
      if (pollPayload) {
        contentNodes.push(renderChatPollCard(pollPayload, uid, partnerName, isEn));
      } else if (isStickerOnly) {
        contentNodes.push(el("div", { class: "chat-sticker-large", text: m.stickerEmoji }));
      } else if (isHug) {
        contentNodes.push(el("div", { class: "chat-hug-head" }, [
          el("span", { class: "chat-hug-emoji", text: "🫂" }),
          el("div", {}, [
            el("div", { class: "chat-hug-title", text: isEn ? "Virtual hug" : "Abrazo virtual" }),
            el("div", { class: "chat-body-text", text: effectiveMessageText || (isEn ? "I sent you a virtual hug and heartbeat!" : "¡Te mandé un abrazo virtual y latido de corazón!") })
          ])
        ]));
        if (!mine) {
          contentNodes.push(el("button", {
            type: "button",
            class: "btn btn-ghost btn-sm",
            style: { width: "100%", marginTop: "4px" },
            "data-testid": "chat_return_hug_button",
            text: `🫂 ${isEn ? "Return hug" : "Devolver abrazo"}`,
            onclick: (e) => {
              e.stopPropagation();
              sendVirtualHugWithReply();
            }
          }));
        }
      } else if (isNoteIt) {
        const safeImg = sanitizeBase64(m.imageBase64);
        contentNodes.push(el("div", { class: "chat-badge-label", text: isEn ? "Shared NoteIt Drawing" : "Dibujo NoteIt Compartido" }));
        if (safeImg) {
          contentNodes.push(el("img", {
            class: "chat-noteit-img",
            src: `data:image/jpeg;base64,${safeImg}`,
            alt: m.messageText || "Dibujo NoteIt"
          }));
        }
        if (m.messageText) {
          contentNodes.push(el("div", { class: "chat-body-text", text: m.messageText }));
        }
        contentNodes.push(el("button", {
          type: "button",
          class: "btn btn-ghost btn-sm",
          style: { width: "100%" },
          "data-testid": "chat_save_noteit_button",
          text: `🔖 ${isEn ? "Save to gallery" : "Guardar"}`,
          onclick: (e) => {
            e.stopPropagation();
            saveChatNoteItToGallery(m);
          }
        }));
      } else if (isVideoCall) {
        contentNodes.push(el("div", { class: "chat-badge-label", text: isEn ? "Video Call Invite" : "Invitación a Videollamada" }));
        contentNodes.push(el("div", { class: "chat-body-text", text: m.messageText || "" }));
      } else if (isVoiceCall) {
        contentNodes.push(el("div", { class: "chat-badge-label", text: isEn ? "Voice Call" : "Llamada de Voz" }));
        contentNodes.push(el("div", { class: "chat-body-text", text: m.messageText || "" }));
      } else if (isVoice) {
        const dur = Math.max(1, Number(m.audioDurationSec) || 1);
        contentNodes.push(el("div", { class: "chat-voice-row" }, [
          el("button", {
            type: "button",
            class: "chat-voice-play",
            "aria-label": isPlayingVoice ? (isEn ? "Stop audio" : "Detener audio") : (isEn ? "Play audio" : "Reproducir audio"),
            "data-testid": "chat_voice_play_button",
            text: isPlayingVoice ? "■" : "▶",
            onclick: (e) => {
              e.stopPropagation();
              handlePlayVoice(m);
            }
          }),
          el("div", { class: "chat-voice-info" }, [
            el("div", { class: "chat-voice-title", text: isPlayingVoice ? (isEn ? "Playing…" : "Reproduciendo…") : (isEn ? "Voice note" : "Nota de voz") }),
            el("div", { class: "chat-voice-dur", text: isEn ? `Duration: ${dur}s` : `Duración: ${dur} s` })
          ])
        ]));
      } else {
        const rawStripped = String(effectiveMessageText || "")
          .replace(/^\[CARTA_ROMANTICA\]:/, "")
          .replace(/^\[DUELO_PREGUNTAS\]:/, "")
          .replace(/^\[VARKA(?:_AI)?\]:?/i, "")
          .trim();
        const displayBody = (isSpecialLetter || isVarka)
          ? sanitizeLetterMarkdown(rawStripped)
          : rawStripped;
        if (isVarka && isSpecialLetter) {
          contentNodes.push(el("div", { class: "chat-badge-label", text: isEn ? "Varka special letter" : "Carta especial de Varka" }));
        } else if (isVarka) {
          contentNodes.push(el("div", { class: "chat-badge-label", text: isEn ? "Varka AI card" : "Tarjeta de Varka IA" }));
        } else if (isSpecialLetter) {
          contentNodes.push(el("div", { class: "chat-badge-label", text: isEn ? "Special letter" : "Carta especial" }));
        } else if (isQuizDuel) {
          contentNodes.push(el("div", { class: "chat-badge-label", text: isEn ? "Couple challenge" : "Reto de pareja" }));
        } else if (m.msgType === "karaoke") {
          contentNodes.push(el("div", { class: "chat-badge-label", text: isEn ? "Couple karaoke" : "Karaoke en pareja" }));
        } else if (m.msgType === "plan") {
          contentNodes.push(el("div", { class: "chat-badge-label", text: isEn ? "Date plan" : "Plan de cita" }));
        }
        contentNodes.push(el("div", { class: `chat-body-text${isSpecialLetter || isVarka ? " is-letter" : ""}`, text: displayBody }));
      }

      contentNodes.push(el("div", { class: "chat-bubble-footer" }, [
        el("div", { class: "chat-footer-left" }, [
          el("span", { text: timeText }),
          editedTimeText ? el("span", {
            class: "chat-edited-label",
            text: `${isEn ? "edited" : "editado"} · ${editedTimeText}`
          }) : null,
          mine ? el("span", {
            class: `chat-seen-tick${isSeenByPartner ? " is-seen" : ""}${m._localFailed ? " is-failed" : ""}`,
            "aria-label": m._localFailed
              ? (isEn ? "Failed to send" : "Error al enviar")
              : m._localPending
                ? (isEn ? "Sending" : "Enviando")
                : (isSeenByPartner ? (isEn ? "Seen" : "Visto") : (isEn ? "Sent" : "Enviado")),
            text: m._localFailed
              ? "!"
              : m._localPending
                ? "⏱"
                : (isSeenByPartner ? `✓✓ ${isEn ? "Seen" : "Visto"}` : "✓✓")
          }) : null,
          activeReaction ? el("button", {
            type: "button",
            class: "chat-reaction-chip",
            text: activeReaction,
            onclick: (e) => {
              e.stopPropagation();
              playSound("CARD_OPEN");
              state.chat.activeReactionPickerId = showPicker ? null : msgKey;
              render();
            }
          }) : null
        ]),
        (mine && (m._localFailed || m._localQueuedOffline)) ? el("div", { class: "chat-retry-bar" }, [
          el("button", {
            type: "button",
            class: "chat-retry-btn",
            "data-testid": "chat_retry_msg_btn",
            text: isEn ? "↻ Retry" : "↻ Reintentar",
            onclick: (e) => {
              e.stopPropagation();
              retryChatOutboxMessage(m.id);
            }
          }),
          el("button", {
            type: "button",
            class: "chat-discard-btn",
            "aria-label": isEn ? "Discard failed message" : "Descartar mensaje",
            text: "✕",
            onclick: (e) => {
              e.stopPropagation();
              discardChatOutboxMessage(m.id);
            }
          })
        ]) : null,
        el("div", { class: "chat-footer-actions", role: "toolbar", "aria-label": isEn ? "Message actions" : "Acciones del mensaje" }, [
          el("button", {
            type: "button",
            class: "chat-mini-act is-reply",
            "aria-label": isEn ? "Reply message" : "Responder mensaje",
            title: isEn ? "Reply" : "Responder",
            "data-tooltip": isEn ? "Reply" : "Responder",
            text: "↩",
            onclick: (e) => {
              e.stopPropagation();
              playSound("TAP");
              state.chat.activeReactionPickerId = null;
              state.chat.replyingTo = m;
              render();
              document.getElementById("chat-message-input")?.focus();
            }
          }),
          (isSpecialLetter || isQuizDuel) ? el("button", {
            type: "button",
            class: "chat-mini-act is-save",
            "aria-label": isEn ? "Save to jar" : "Guardar al frasco",
            title: isEn ? "Save to jar" : "Guardar al frasco",
            "data-tooltip": isEn ? "Save to jar" : "Guardar al frasco",
            text: "🔖",
            onclick: (e) => {
              e.stopPropagation();
              saveChatLetterToJar(m);
            }
          }) : null,
          canEditMsg ? el("button", {
            type: "button",
            class: "chat-mini-act is-edit",
            "aria-label": isEn ? "Edit message" : "Editar mensaje",
            title: isEn ? "Edit" : "Editar",
            "data-tooltip": isEn ? "Edit" : "Editar",
            "data-testid": "chat_edit_msg_btn",
            text: "✏️",
            onclick: (e) => {
              e.stopPropagation();
              playSound("TAP");
              state.chat.activeReactionPickerId = null;
              openModal("edit_chat_msg", { msg: m, initialText: effectiveMessageText });
            }
          }) : null,
          canDeleteMsg ? el("button", {
            type: "button",
            class: "chat-mini-act is-delete",
            "aria-label": isEn ? "Delete message" : "Eliminar mensaje",
            title: isEn ? "Delete" : "Eliminar",
            "data-tooltip": isEn ? "Delete" : "Eliminar",
            "data-testid": "chat_delete_msg_btn",
            text: "🗑️",
            onclick: (e) => {
              e.stopPropagation();
              playSound("TAP");
              state.chat.activeReactionPickerId = null;
              openModal("delete_chat_msg", { msg: m });
            }
          }) : null,
          el("button", {
            type: "button",
            class: "chat-mini-act is-react",
            "aria-label": isEn ? "Quick reactions" : "Reacciones rápidas",
            title: isEn ? "React" : "Reaccionar",
            "data-tooltip": isEn ? "React" : "Reaccionar",
            "data-testid": "chat_quick_react_btn",
            text: "😊",
            onclick: (e) => {
              e.stopPropagation();
              playSound("CARD_OPEN");
              state.chat.activeReactionPickerId = showPicker ? null : msgKey;
              render();
            }
          }),
          el("button", {
            type: "button",
            class: `chat-mini-act is-fav${activeReaction ? " is-active" : ""}`,
            "aria-label": activeReaction
              ? (isEn ? "Remove favorite" : "Quitar de favoritos")
              : (isEn ? "Mark as favorite" : "Marcar como favorito"),
            "aria-pressed": activeReaction ? "true" : "false",
            title: activeReaction
              ? (isEn ? "Remove favorite" : "Quitar de favoritos")
              : (isEn ? "Favorite" : "Favorito"),
            "data-tooltip": activeReaction
              ? (isEn ? "Remove favorite" : "Quitar favorito")
              : (isEn ? "Favorite" : "Favorito"),
            text: activeReaction ? "❤️" : "🤍",
            onclick: (e) => {
              e.stopPropagation();
              toggleChatHeart(m);
            }
          })
        ])
      ]));

      const reactionPicker = showPicker ? el("div", {
        class: "chat-reaction-picker",
        role: "toolbar",
        "aria-label": isEn ? "Quick reactions" : "Reacciones rápidas",
        onclick: (e) => e.stopPropagation()
      }, [
        ...REACTION_CHOICES.map((emoji) => el("button", {
          type: "button",
          class: `chat-rx-emoji${activeReaction === emoji ? " active" : ""}`,
          "aria-label": isEn ? `React with ${emoji}` : `Reaccionar con ${emoji}`,
          "aria-pressed": activeReaction === emoji ? "true" : "false",
          title: isEn ? `React with ${emoji}` : `Reaccionar con ${emoji}`,
          text: emoji,
          onclick: () => reactToChatMessage(m, emoji)
        })),
        el("button", {
          type: "button",
          class: "chat-rx-reply",
          "aria-label": isEn ? "Reply message" : "Responder mensaje",
          title: isEn ? "Reply" : "Responder",
          text: `↩ ${isEn ? "Reply" : "Responder"}`,
          onclick: () => {
            playSound("TAP");
            state.chat.activeReactionPickerId = null;
            state.chat.replyingTo = m;
            render();
            document.getElementById("chat-message-input")?.focus();
          }
        })
      ]) : null;

      const cachedSelfAvatar = loadCachedSelfAvatar();
      const unifiedSelfAv = getUnifiedSelfAvatar();
      const resolvedSelfB64 = unifiedSelfAv.avatarBase64;
      const resolvedSelfUrl = unifiedSelfAv.photoUrl;
      const enterStartPerf = state.chat.enteringMsgMap?.get(m.id);
      const enterElapsedMs = typeof enterStartPerf === "number" ? Math.max(0, performance.now() - enterStartPerf) : Infinity;
      const isEntering = isAnimationsEnabled() && (enterElapsedMs < 620 || Boolean(state.chat.enteringMsgIds && state.chat.enteringMsgIds.has(m.id) && enterElapsedMs === Infinity));
      const enterDelayStyle = isEntering && Number.isFinite(enterElapsedMs) && enterElapsedMs > 16
        ? { animationDelay: `-${Math.round(enterElapsedMs)}ms` }
        : undefined;
      msgItems.push(el("div", {
        id: `chat-msg-${m.id}`,
        class: `chat-msg-col ${roleClass}${isVarka ? " is-varka" : ""}${isSystem ? " is-system" : ""}${isEntering ? " is-entering" : ""}${isEntering && isStickerOnly ? " is-sticker-enter" : ""}${isEntering && isHug ? " is-hug-enter" : ""}${isEntering && isSpecialBubble ? " is-special-enter" : ""}${getOptimisticSendClass(m)}${state.chat.highlightMsgId === m.id ? " is-highlight" : ""}`,
        "data-sender-role": roleClass,
        "data-sender-uid": authorMeta.rawSenderUid || "",
        "data-actor-uid": authorMeta.rawActorUid || "",
        style: enterDelayStyle
      }, [
        reactionPicker,
        el("div", { class: `chat-msg-line ${roleClass}` }, [
          isVarka
            ? el("div", { class: "chat-avatar sm chat-varka-avatar", "aria-hidden": "true", text: "✨" })
            : null,
          (!mine && !isVarka && !isSystem && state.chat.showBubbleAvatars)
            ? renderChatAvatar(authorMeta.displayAuthor, resolvedPartnerB64, resolvedPartnerUrl, true)
            : null,
          el("div", {
            class: `chat-bubble-v2 ${roleClass}${isHug ? " is-hug" : ""}${isSpecialBubble ? " is-special" : ""}${isVarka ? " is-varka" : ""}`,
            onclick: () => {
              playSound("CARD_OPEN");
              state.chat.showHeaderMenu = false;
              state.chat.activeReactionPickerId = showPicker ? null : msgKey;
              render();
            }
          }, contentNodes),
          (mine && !isVarka && state.chat.showBubbleAvatars)
            ? renderChatAvatar(authorMeta.displayAuthor || "Tú", resolvedSelfB64, resolvedSelfUrl, true)
            : null
        ])
      ]));
    });
  }

  msgItems.push(el("div", {
    id: "chat-typing-bubble",
    class: `chat-typing-bubble${presence.isTyping ? " is-visible" : ""}`,
    role: "status",
    "aria-live": "polite",
    "data-sender": "partner"
  }, [
    el("div", { class: "chat-typing-dots", "aria-hidden": "true" }, [
      el("span"), el("span"), el("span")
    ]),
    el("span", { class: "chat-typing-label", text: isEn ? `${partnerName} is typing…` : `${partnerName} está escribiendo…` })
  ]));

  const messagesBox = el("div", {
    id: "chat-messages-box",
    class: "chat-messages",
    onscroll: (e) => {
      const box = e.currentTarget;
      state.chat.lastScrollTop = box.scrollTop;
      const distFromBottom = box.scrollHeight - box.scrollTop - box.clientHeight;
      const near = distFromBottom < 90;
      if (near !== state.chat.isNearBottom) {
        state.chat.isNearBottom = near;
        if (near) state.chat.unreadWhileScrolledUp = 0;
        const btn = document.getElementById("chat-scroll-bottom-btn");
        if (btn) btn.style.display = near ? "none" : "inline-flex";
      }
    }
  }, msgItems);

  requestAnimationFrame(() => {
    const box = document.getElementById("chat-messages-box");
    if (!box) return;
    if (!state.chat.initialScrollDone) {
      box.scrollTop = box.scrollHeight;
      state.chat.initialScrollDone = true;
      state.chat.isNearBottom = true;
    } else if (state.chat.isNearBottom) {
      box.scrollTop = box.scrollHeight;
    } else if (state.chat.lastScrollTop > 0) {
      box.scrollTop = state.chat.lastScrollTop;
    }
  });

  const needsLink = phase === "no_config" || phase === "need_login" || phase === "no_couple";

  const effectiveChatBg = getEffectiveChatBg();
  const hasChatBg = effectiveChatBg.preset !== "default";
  const chatBgFileInput = el("input", {
    id: "chat-bg-file-input",
    type: "file",
    accept: "image/*",
    style: { display: "none" },
    onchange: async (e) => {
      const file = e.target.files?.[0];
      e.target.value = "";
      if (!file) return;
      state.chat.bgUploading = true;
      state.chat.bgError = "";
      render();
      try {
        const b64 = await compressChatBgFile(file);
        await applyAndSyncChatBg({ preset: "custom", imageBase64: b64 });
      } catch (err) {
        state.chat.bgError = err?.message || (isEn ? "Could not upload image." : "No se pudo subir la imagen.");
        playSound("ERROR");
        showToast(state.chat.bgError);
      } finally {
        state.chat.bgUploading = false;
        render();
      }
    }
  });

  const chatBgPickerPanel = state.chat.showBgPicker ? el("div", { class: "chat-bg-picker", "data-testid": "chat_bg_picker_panel" }, [
    el("div", { class: "chat-bg-picker-head" }, [
      el("div", { class: "chat-bg-picker-title", text: isEn ? "Chat background" : "Fondo del chat" }),
      el("button", {
        type: "button",
        class: "chat-mini-act",
        "aria-label": isEn ? "Close" : "Cerrar",
        text: "✕",
        onclick: () => {
          playSound("TAP");
          state.chat.showBgPicker = false;
          render();
        }
      })
    ]),
    el("div", { class: "chat-bg-chips" }, [
      ...CHAT_BG_PRESETS.map((p) => {
        const active = effectiveChatBg.preset === p.id;
        return el("button", {
          type: "button",
          class: `chat-bg-chip preset-${p.id}${active ? " active" : ""}`,
          "data-testid": `chat_bg_preset_${p.id}`,
          disabled: state.chat.bgUploading,
          onclick: async () => {
            playSound("CHIP_SELECT");
            await applyAndSyncChatBg({ preset: p.id, imageBase64: null });
          }
        }, [
          el("span", { text: p.emoji }),
          el("span", { text: isEn ? p.labelEn : p.labelEs })
        ]);
      }),
      el("button", {
        type: "button",
        class: `chat-bg-upload-btn${effectiveChatBg.preset === "custom" ? " active" : ""}`,
        "data-testid": "chat_bg_upload_button",
        disabled: state.chat.bgUploading,
        text: state.chat.bgUploading
          ? (isEn ? "Compressing…" : "Comprimiendo…")
          : (isEn ? "Upload photo" : "Subir foto"),
        onclick: () => {
          playSound("CARD_OPEN");
          chatBgFileInput.click();
        }
      }),
      effectiveChatBg.preset !== "default" ? el("button", {
        type: "button",
        class: "chat-bg-reset-btn",
        "data-testid": "chat_bg_reset_button",
        disabled: state.chat.bgUploading,
        text: isEn ? "Reset" : "Quitar",
        onclick: async () => {
          playSound("TAP");
          await applyAndSyncChatBg({ preset: "default", imageBase64: null });
        }
      }) : null
    ]),
    state.chat.bgError ? el("div", { class: "chat-bg-error", text: state.chat.bgError }) : null,
    effectiveChatBg.updatedAtMs > 0 ? el("div", {
      class: "chat-bg-meta",
      text: effectiveChatBg.authorName
        ? (isEn ? `Synced by ${effectiveChatBg.authorName}` : `Sincronizado por ${effectiveChatBg.authorName}`)
        : (isEn ? "Synced with your partner" : "Sincronizado en la sala")
    }) : null
  ]) : null;

  const chatBgLayer = hasChatBg ? el("div", { class: `chat-bg-layer preset-${effectiveChatBg.preset}`, "aria-hidden": "true" }, [
    effectiveChatBg.preset === "custom" && effectiveChatBg.imageBase64
      ? el("img", {
          class: "chat-bg-img",
          alt: "",
          src: `data:${detectChatBgMime(effectiveChatBg.imageBase64)};base64,${effectiveChatBg.imageBase64}`,
          onerror: () => {
            state.chat.bgFailedKey = `${effectiveChatBg.updatedAtMs}_${effectiveChatBg.imageBase64.length}`;
            state.chat.bgError = isEn ? "Could not display background photo, using theme." : "No se pudo mostrar la foto; usando tema.";
            render();
          }
        })
      : null,
    el("div", { class: `chat-bg-scrim${effectiveChatBg.preset === "custom" ? " is-photo" : ""}` })
  ]) : null;

  return el("div", { class: "view-stack" }, [
    needsLink ? el("section", { class: "card", style: { borderColor: "var(--border-strong)" } }, [
      el("h3", { class: "card-title", text: `🔗 ${t(state.lang, "chatNeedLinkTitle")}` }),
      el("p", { class: "card-subtitle", style: { marginBottom: "12px" }, text: t(state.lang, "chatNeedLinkBody") }),
      el("div", { class: "row-gap" }, [
        el("button", { type: "button", class: "btn btn-gold btn-sm", text: t(state.lang, "pairBannerCta"), onclick: openPairingSection }),
        state.fb && !state.user
          ? el("button", { type: "button", class: "btn btn-primary btn-sm", text: t(state.lang, "settingsSignInGoogle"), onclick: signInWithGoogle })
          : null
      ])
    ]) : null,

    el("section", { class: "card chat-card-full" }, [
      chatBgFileInput,
      el("div", { class: "chat-header-android" }, [
        el("div", { class: "chat-header-left" }, [
          el("div", { class: "chat-avatar-wrap" }, [
            renderChatAvatar(partnerName, resolvedPartnerB64, resolvedPartnerUrl, false),
            el("span", {
              id: "chat-partner-online-dot",
              class: "chat-online-dot",
              style: { display: (presence.isOnline || presence.isTyping) ? "block" : "none" }
            })
          ]),
          el("div", { class: "chat-header-titles" }, [
            el("div", { class: "chat-header-name", text: partnerName }),
            el("div", {
              id: "chat-presence-text",
              class: `chat-header-presence${(presence.isTyping || presence.isOnline) ? " is-active" : ""}`,
              text: presence.text
            })
          ])
        ]),
        el("div", { class: "chat-header-actions" }, [
          el("button", {
            type: "button",
            class: `chat-icon-btn tonal${state.chat.showBgPicker ? " active" : ""}`,
            "aria-label": isEn ? "Chat background" : "Fondo del chat",
            title: isEn ? "Chat background" : "Fondo del chat",
            "data-testid": "chat_bg_toggle_button",
            onclick: () => {
              playSound("CARD_OPEN");
              state.chat.showHeaderMenu = false;
              state.chat.showEmojiPicker = false;
              state.chat.showBgPicker = !state.chat.showBgPicker;
              render();
            }
          }, [el("span", { text: "🖼️" })]),
          el("button", {
            type: "button",
            class: `chat-icon-btn tonal chat-varka-header-btn${state.modal?.type === "varka_widget" ? " active" : ""}`,
            "aria-label": isEn ? "Open Varka" : "Abrir Varka",
            title: "Varka",
            "data-testid": "chat_varka_button",
            onclick: () => {
              playSound("CARD_OPEN");
              state.chat.showHeaderMenu = false;
              state.chat.showBgPicker = false;
              state.chat.showEmojiPicker = false;
              openModal("varka_widget");
            }
          }, [el("span", { "aria-hidden": "true", text: "✨" })]),
          el("button", {
            type: "button",
            class: "chat-icon-btn tonal",
            "aria-label": t(state.lang, "chatRetry"),
            title: t(state.lang, "chatRetry"),
            onclick: () => {
              state.chat.showEmojiPicker = false;
              retrySync();
            }
          }, [el("span", { text: "↻" })]),
          el("button", {
            type: "button",
            class: "chat-icon-btn tonal",
            "aria-label": isEn ? "More options" : "Más opciones",
            "data-testid": "chat_more_menu_button",
            onclick: () => {
              playSound("CARD_OPEN");
              state.chat.showEmojiPicker = false;
              state.chat.showHeaderMenu = !state.chat.showHeaderMenu;
              render();
            }
          }, [el("span", { text: "⋮" })])
        ]),
        state.chat.showHeaderMenu ? el("div", { class: "chat-menu-popover" }, [
          el("button", {
            type: "button",
            class: "chat-menu-item",
            "data-testid": "chat_poll_open_button",
            text: `📊 ${isEn ? "Poll or mini challenge" : "Encuesta o mini reto"}`,
            onclick: () => {
              playSound("CARD_OPEN");
              state.chat.showHeaderMenu = false;
              openChatPollCreatorModal();
            }
          }),
          el("button", {
            type: "button",
            class: "chat-menu-item",
            text: `💌 ${isEn ? "Send letter" : "Enviar carta"}`,
            onclick: () => {
              playSound("CARD_OPEN");
              state.chat.showHeaderMenu = false;
              state.modal = { type: "letter_picker" };
              renderModal();
              render();
            }
          }),
          el("button", {
            type: "button",
            class: "chat-menu-item",
            text: `🫂 ${isEn ? "Send virtual hug" : "Enviar abrazo virtual"}`,
            onclick: async () => {
              state.chat.showHeaderMenu = false;
              render();
              await sendVirtualHugWithReply();
            }
          }),
          el("button", {
            type: "button",
            class: "chat-menu-item",
            text: `🖼️ ${isEn ? "Chat background" : "Fondo del chat"}`,
            onclick: () => {
              playSound("CARD_OPEN");
              state.chat.showHeaderMenu = false;
              state.chat.showBgPicker = true;
              render();
            }
          }),
          el("button", {
            type: "button",
            class: "chat-menu-item",
            text: `👤 ${state.chat.showBubbleAvatars ? (isEn ? "Hide avatars" : "Ocultar avatares") : (isEn ? "Show avatars" : "Mostrar avatares")}`,
            onclick: () => {
              playSound("SWITCH_TOGGLE");
              state.chat.showBubbleAvatars = !state.chat.showBubbleAvatars;
              state.chat.showHeaderMenu = false;
              render();
            }
          }),
          el("button", {
            type: "button",
            class: "chat-menu-item",
            text: `${state.prefs.readReceiptsEnabled ? "✓✓" : "○"} ${isEn ? "Read receipts" : "Confirmación de lectura"}: ${state.prefs.readReceiptsEnabled ? (isEn ? "On" : "Activa") : (isEn ? "Off" : "Oculta")}`,
            onclick: () => {
              state.chat.showHeaderMenu = false;
              setReadReceiptsEnabled(!state.prefs.readReceiptsEnabled);
            }
          })
        ]) : null
      ]),

      chatBgPickerPanel,

      !state.online ? el("div", {
        class: "chat-banner-strip offline",
        text: isEn ? "Offline · Messages will sync when back online" : "Sin conexión · Tus mensajes se enviarán al volver la red"
      }) : null,

      (() => {
        const queuedCount = getScopedOutboxItems().filter((m) => m._localFailed || m._localQueuedOffline).length;
        return queuedCount > 0 ? el("div", {
          class: "chat-banner-strip offline chat-outbox-strip",
          "data-testid": "chat_outbox_banner"
        }, [
          el("span", {
            text: isEn
              ? `${queuedCount} pending message(s) in queue`
              : `${queuedCount} mensaje(s) pendiente(s) en cola`
          }),
          el("button", {
            type: "button",
            class: "chat-retry-btn compact",
            "data-testid": "chat_flush_outbox_btn",
            disabled: !state.online,
            text: isEn ? "↻ Send all" : "↻ Enviar todo",
            onclick: () => flushChatOutboxQueue()
          })
        ]) : null;
      })(),

      state.chat.voiceError ? el("div", { class: "chat-banner-strip error" }, [
        el("span", { text: state.chat.voiceError }),
        el("button", {
          type: "button",
          class: "chat-mini-act",
          "aria-label": isEn ? "Dismiss" : "Cerrar",
          text: "✕",
          onclick: () => { state.chat.voiceError = ""; render(); }
        })
      ]) : null,

      el("div", { class: `chat-messages-wrap${hasChatBg ? " has-chat-bg" : ""}` }, [
        chatBgLayer,
        messagesBox,
        el("button", {
          id: "chat-scroll-bottom-btn",
          type: "button",
          class: "chat-scroll-bottom-btn",
          style: { display: (!state.chat.isNearBottom && state.messages.length > 0) ? "inline-flex" : "none" },
          "data-testid": "chat_scroll_to_bottom_button",
          onclick: () => {
            playSound("NAV_TAB");
            state.chat.unreadWhileScrolledUp = 0;
            scrollChatToBottom(true);
            const btn = document.getElementById("chat-scroll-bottom-btn");
            if (btn) btn.style.display = "none";
          }
        }, [
          el("span", { text: "↓" }),
          state.chat.unreadWhileScrolledUp > 0
            ? el("span", { class: "chat-unread-pill", text: state.chat.unreadWhileScrolledUp > 99 ? "99+" : String(state.chat.unreadWhileScrolledUp) })
            : el("span", { text: isEn ? "Latest" : "Nuevos" })
        ])
      ]),

      state.chat.replyingTo ? el("div", { class: "chat-reply-banner" }, [
        el("span", { style: { color: "var(--primary)", fontWeight: "800" }, text: "↩" }),
        el("div", { class: "chat-reply-banner-body" }, [
          el("div", { class: "chat-reply-banner-title", text: isEn ? `Replying to ${state.chat.replyingTo.senderName || ""}` : `Respondiendo a ${state.chat.replyingTo.senderName || ""}` }),
          el("div", { class: "chat-reply-banner-text", text: buildReplyPreview(state.chat.replyingTo, state.lang) })
        ]),
        el("button", {
          type: "button",
          class: "chat-mini-act",
          "aria-label": isEn ? "Cancel reply" : "Cancelar respuesta",
          text: "✕",
          onclick: () => {
            playSound("TAP");
            state.chat.replyingTo = null;
            render();
          }
        })
      ]) : null,

      el("div", { class: "chat-composer-anchor" }, [
        state.chat.showEmojiPicker ? el("div", {
          class: "chat-emoji-popover",
          role: "dialog",
          "aria-label": isEn ? "Emojis and stickers" : "Emojis y stickers",
          "data-testid": "chat_emoji_popover"
        }, [
          el("div", { class: "chat-emoji-popover-grid" }, stickers.map((stk) =>
            el("button", {
              type: "button",
              class: "chat-sticker-btn",
              "aria-label": stk,
              text: stk,
              onclick: () => {
                state.chat.showEmojiPicker = false;
                sendChatMessage({ text: "", stickerEmoji: stk, msgType: "sticker" });
              }
            })
          ))
        ]) : null,

        el("div", { class: "chat-composer-v2" }, [
          state.chat.isRecording
            ? el("button", {
                type: "button",
                class: "chat-icon-btn",
                "aria-label": isEn ? "Cancel recording" : "Cancelar grabación",
                onclick: handleVoiceCancelClick
              }, [el("span", { text: "✕" })])
            : el("button", {
                type: "button",
                class: "chat-icon-btn",
                "aria-label": "NoteIt",
                title: isEn ? "Draw NoteIt" : "Dibujar NoteIt",
                "data-testid": "chat_noteit_button",
                onclick: () => {
                  state.chat.showEmojiPicker = false;
                  if (!window.AmorDibujo?.open?.()) {
                    playSound("ERROR");
                    showToast(isEn ? "Sign in and link your partner first to draw NoteIt." : "Inicia sesión y vincula tu pareja primero para dibujar NoteIt.");
                  }
                }
              }, [el("span", { text: "🎨" })]),

          !state.chat.isRecording
            ? el("button", {
                type: "button",
                class: `chat-icon-btn chat-emoji-btn${state.chat.showEmojiPicker ? " active" : ""}`,
                "aria-label": isEn ? "Emojis and stickers" : "Emojis y stickers",
                "aria-expanded": state.chat.showEmojiPicker ? "true" : "false",
                title: isEn ? "Emojis" : "Emojis",
                "data-testid": "chat_emoji_toggle_button",
                onclick: () => {
                  playSound("CARD_OPEN");
                  state.chat.showHeaderMenu = false;
                  state.chat.showBgPicker = false;
                  state.chat.showEmojiPicker = !state.chat.showEmojiPicker;
                  render();
                }
              }, [el("span", { "aria-hidden": "true", text: "😊" })])
            : null,

          state.chat.isRecording
            ? el("div", { class: "chat-recording-bar" }, [
                el("span", { class: "chat-rec-dot" }),
                el("span", { id: "chat-rec-timer", text: `${isEn ? "Recording…" : "Grabando…"} ${state.chat.recordingSec}s / 15s` })
              ])
            : msgInput,

          el("button", {
            id: "chat-send-mic-btn",
            type: "button",
            class: `chat-fab-btn${state.chat.isRecording ? " is-rec" : (hasDraft ? " is-send" : "")}`,
            "aria-label": state.chat.isRecording
              ? (isEn ? "Stop and send voice note" : "Detener y enviar nota de voz")
              : hasDraft
                ? t(state.lang, "chatSend")
                : (isEn ? "Record voice note" : "Grabar nota de voz"),
            "data-testid": "chat_send_button",
            text: state.chat.isRecording ? "■" : (hasDraft ? "➤" : "🎙️"),
            onclick: async () => {
              state.chat.showEmojiPicker = false;
              if (state.chat.isRecording) {
                await handleVoiceToggleClick();
              } else if (state.chat.draft.trim().length > 0) {
                const val = state.chat.draft;
                state.chat.draft = "";
                await sendChatMessage({ text: val });
              } else {
                await handleVoiceToggleClick();
              }
            }
          })
        ])
      ])
    ])
  ]);
}

// ---------------------------------------------------------------------------
// Direct Pairing Card by @usuario or UID (inside Ajustes) — zero expiring codes
// ---------------------------------------------------------------------------
function computeNumericUid(rawUid, attempt = 0) {
  const clean = String(rawUid || "").trim();
  if (!clean) return "";
  const seed = attempt <= 0 ? clean : `${clean}#${attempt}`;
  const bytes = new TextEncoder().encode(seed);
  let hash = 0x811c9dc5;
  for (let i = 0; i < bytes.length; i += 1) {
    hash = Math.imul((hash ^ bytes[i]) >>> 0, 0x01000193) >>> 0;
  }
  const nineDigits = ((hash % 900000000) + 100000000) >>> 0;
  return String(nineDigits);
}

function normalizeNumericUid(raw) {
  const stripped = String(raw || "")
    .trim()
    .replace(/^[#@]+/, "")
    .replace(/[\s-]+/g, "");
  return /^[0-9]{9}$/.test(stripped) ? stripped : "";
}

function candidateNumericUids(rawUid, maxAttempts = 6) {
  const clean = String(rawUid || "").trim();
  if (!clean) return [];
  const out = [];
  for (let i = 0; i < maxAttempts; i += 1) {
    const c = computeNumericUid(clean, i);
    if (c && !out.includes(c)) out.push(c);
  }
  return out;
}

async function ensureNumericUidRegisteredWeb(user, displayName, profile = null) {
  if (!state.fb || !user?.uid) return "";
  const { db, fsMod } = state.fb;
  const uid = user.uid;
  const cleanDisplayName = String(displayName || profile?.boyfriendName || user.displayName || "Tú").trim().slice(0, 60) || "Tú";
  const authPhotoUrl = typeof user.photoURL === "string" && /^https?:\/\//i.test(user.photoURL)
    ? user.photoURL.trim().slice(0, 500)
    : "";
  if (authPhotoUrl && !profile?.photoUrl) {
    fsMod.setDoc(fsMod.doc(db, "users", uid), {
      photoUrl: authPhotoUrl,
      updatedAt: fsMod.serverTimestamp()
    }, { merge: true }).catch(() => { /* best effort */ });
    saveCachedSelfAvatar(profile?.avatarBase64 || null, authPhotoUrl);
  }
  const candidates = candidateNumericUids(uid);
  for (const numId of candidates) {
    const unameRef = fsMod.doc(db, "usernames", numId);
    const handleRef = fsMod.doc(db, "userHandles", numId);
    try {
      const ok = await fsMod.runTransaction(db, async (tx) => {
        const unameSnap = await tx.get(unameRef);
        const handleSnap = await tx.get(handleRef);
        const unameOwner = unameSnap.exists() ? unameSnap.data()?.uid : null;
        const handleOwner = handleSnap.exists() ? handleSnap.data()?.ownerUid : null;
        if ((unameSnap.exists() && unameOwner !== uid) || (handleSnap.exists() && handleOwner !== uid)) {
          return false;
        }
        if (!unameSnap.exists() || unameSnap.data()?.displayName !== cleanDisplayName) {
          tx.set(unameRef, {
            uid,
            username: numId,
            displayName: cleanDisplayName,
            updatedAt: fsMod.serverTimestamp()
          });
        }
        if (!handleSnap.exists()) {
          tx.set(handleRef, {
            ownerUid: uid,
            handle: numId,
            handleKey: numId,
            displayName: cleanDisplayName,
            createdAt: fsMod.serverTimestamp(),
            updatedAt: fsMod.serverTimestamp()
          });
        } else if (handleSnap.data()?.displayName !== cleanDisplayName) {
          tx.update(handleRef, {
            handle: numId,
            displayName: cleanDisplayName,
            updatedAt: fsMod.serverTimestamp()
          });
        }
        return true;
      });
      if (ok) {
        state.pairing.resolvedNumericUid = numId;
        return numId;
      }
    } catch {
      // Retry next fallback candidate on collision/contention
    }
  }
  return "";
}

async function ensureCleanProfileAndNumericUidWeb(user, myLoveId, displayName, authPhotoUrl) {
  const { db, fsMod } = state.fb;
  const uid = user.uid;
  const cleanDisplayName = String(displayName || "Tú").trim().slice(0, 60) || "Tú";
  const userRef = fsMod.doc(db, "users", uid);
  const candidates = candidateNumericUids(uid);

  for (const numId of candidates) {
    const unameRef = fsMod.doc(db, "usernames", numId);
    const handleRef = fsMod.doc(db, "userHandles", numId);
    try {
      const result = await fsMod.runTransaction(db, async (tx) => {
        const userSnap = await tx.get(userRef);
        const unameSnap = await tx.get(unameRef);
        const handleSnap = await tx.get(handleRef);
        const unameOwner = unameSnap.exists() ? unameSnap.data()?.uid : null;
        const handleOwner = handleSnap.exists() ? handleSnap.data()?.ownerUid : null;
        if ((unameSnap.exists() && unameOwner !== uid) || (handleSnap.exists() && handleOwner !== uid)) {
          return { collision: true };
        }
        if (!userSnap.exists()) {
          tx.set(userRef, {
            userId: uid,
            myLoveId,
            boyfriendName: cleanDisplayName,
            ...(authPhotoUrl ? { photoUrl: authPhotoUrl } : {}),
            createdAt: fsMod.serverTimestamp(),
            updatedAt: fsMod.serverTimestamp()
          });
        }
        if (!unameSnap.exists()) {
          tx.set(unameRef, {
            uid,
            username: numId,
            displayName: cleanDisplayName,
            updatedAt: fsMod.serverTimestamp()
          });
        }
        if (!handleSnap.exists()) {
          tx.set(handleRef, {
            ownerUid: uid,
            handle: numId,
            handleKey: numId,
            displayName: cleanDisplayName,
            createdAt: fsMod.serverTimestamp(),
            updatedAt: fsMod.serverTimestamp()
          });
        }
        return { collision: false, numId };
      });
      if (!result.collision) return result.numId;
    } catch (err) {
      console.warn("ensureCleanProfileAndNumericUidWeb attempt failed:", err);
      break;
    }
  }
  // Safe fallback matching firestore.rules if transaction retry exhausted
  await fsMod.setDoc(userRef, {
    userId: uid,
    myLoveId,
    boyfriendName: cleanDisplayName,
    ...(authPhotoUrl ? { photoUrl: authPhotoUrl } : {}),
    createdAt: fsMod.serverTimestamp(),
    updatedAt: fsMod.serverTimestamp()
  }, { merge: true });
  return computeNumericUid(uid);
}

function renderDirectUidShareBox() {
  const uid = String(state.user?.uid || "").trim();
  if (!uid) return null;
  const numericUid = state.pairing.resolvedNumericUid || computeNumericUid(uid);
  const selfAv = getUnifiedSelfAvatar();
  const myName = state.user?.displayName || state.profile?.boyfriendName || "Tú";
  const avatarNode = renderChatAvatar(myName, selfAv.avatarBase64, selfAv.photoUrl, true);
  avatarNode.setAttribute("data-testid", "direct_uid_avatar");
  avatarNode.style.flexShrink = "0";
  avatarNode.style.width = "36px";
  avatarNode.style.height = "36px";
  avatarNode.style.minWidth = "36px";
  avatarNode.style.minHeight = "36px";
  avatarNode.style.aspectRatio = "1 / 1";
  avatarNode.style.borderRadius = "50%";
  return el("div", { class: "pairing-box" }, [
    el("div", { class: "pairing-req-head" }, [
      el("strong", { text: "🆔 Tu UID directo" }),
      el("span", { class: "pairing-pill accepted", text: "Sin vencimiento" })
    ]),
    el("div", {
      style: { fontSize: "0.78rem", color: "#B5BACB" },
      text: "Comparte tu @usuario o tu ID numérico de 9 dígitos. Tu UID real de Auth sigue protegido en Firestore."
    }),
    el("div", { class: "uid-direct-row" }, [
      avatarNode,
      el("code", {
        class: "uid-direct-code",
        "data-testid": "direct_numeric_uid",
        text: numericUid
      }),
      el("button", {
        type: "button",
        class: "btn btn-ghost btn-sm uid-copy-btn",
        "data-testid": "copy_my_uid_button",
        text: "Copiar",
        onclick: async () => {
          try {
            await navigator.clipboard.writeText(numericUid);
            playSound("COPY_LINK");
            showToast(`UID copiado: ${numericUid}`);
          } catch {
            showToast("No se pudo copiar automáticamente; selecciónalo.");
          }
        }
      })
    ])
  ]);
}

function renderPairingCard() {
  const myHandle = getMyActiveHandle();
  const coupleId = (state.profile?.coupleId || "").trim();
  const partnerLabel = [state.profile?.girlfriendName, formatHandleDisplay(state.profile?.partnerHandle || "")].filter(Boolean).join(" · ");
  const statusLabelEs = (st) => ({
    pending: "Pendiente",
    accepted: "Aceptada",
    linked: "Vinculada",
    rejected: "Rechazada",
    cancelled: "Cancelada"
  }[st] || st);

  if (!state.fb || !state.user) {
    return el("section", { id: "pairing-card", class: "card stack-sm" }, [
      el("h3", { class: "card-title", text: "💞 Conectar Vínculo" }),
      el("p", { class: "card-subtitle", text: "Busca a tu pareja por @usuario o pega su UID directo para vincularse al instante." }),
      el("div", { class: "pairing-status info", text: "Inicia sesión con Google para crear tu @usuario y vincular tu pareja." }),
      state.fb
        ? el("button", { type: "button", class: "btn btn-primary", text: "Iniciar sesión con Google", onclick: signInWithGoogle })
        : null
    ]);
  }

  const displayNameInput = el("input", {
    id: "pair-displayname-input",
    type: "text",
    class: "input",
    maxlength: 60,
    value: state.pairing.displayNameInput,
    placeholder: "Ej. Jeff",
    oninput: (e) => {
      state.pairing.displayNameInput = e.target.value;
      state.pairing.displayNameDirty = true;
    }
  });

  const usernameInput = el("input", {
    id: "pair-username-input",
    type: "text",
    class: "input",
    maxlength: 20,
    autocapitalize: "none",
    autocorrect: "off",
    spellcheck: "false",
    value: state.pairing.usernameInput,
    placeholder: "tu_usuario",
    oninput: (e) => {
      const clean = sanitizeUsernameInput(e.target.value);
      if (e.target.value !== clean) e.target.value = clean;
      state.pairing.usernameInput = clean;
      state.pairing.usernameDirty = true;
    }
  });

  const searchInput = el("input", {
    id: "pair-search-input",
    type: "text",
    class: "input",
    maxlength: 128,
    autocapitalize: "none",
    autocorrect: "off",
    spellcheck: "false",
    value: state.pairing.searchInput,
    placeholder: "@usuario o UID de tu pareja",
    style: { flex: "1", minWidth: "0" },
    oninput: (e) => {
      const val = String(e.target.value || "").replace(/\s+/g, "");
      if (e.target.value !== val) e.target.value = val;
      state.pairing.searchInput = val;
    },
    onkeydown: (e) => {
      if (e.key === "Enter") {
        e.preventDefault();
        searchUserByHandle(state.pairing.searchInput);
      }
    }
  });

  const incoming = state.pairing.incomingRequests || [];
  const outgoing = state.pairing.outgoingRequests || [];
  const found = state.pairing.searchResult;
  const shortCoupleId = coupleId ? `••••${String(coupleId).slice(-4)}` : "Sin vincular";

  const shareInviteLink = async () => {
    const cleanHandle = myHandle || "@amordiario";
    const inviteUrl = `${window.location.origin}${window.location.pathname}`;
    const text = `✨ ¡Te invito a conectar tu mundo conmigo en Amor Diario!\n\nBúscame con mi @usuario: ${cleanHandle}\nEntra aquí: ${inviteUrl}`;
    if (navigator.share) {
      try {
        await navigator.share({ title: "Invitar a Amor Diario", text, url: inviteUrl });
        playSound("OPEN_LINK");
        return;
      } catch {
        // Fallback to clipboard copy if user cancels or share fails
      }
    }
    try {
      await navigator.clipboard.writeText(text);
      playSound("COPY_LINK");
      showToast("Enlace de invitación copiado.");
    } catch {
      showToast("No se pudo copiar el enlace automáticamente.");
    }
  };

  return el("section", { id: "pairing-card", class: "card stack-md" }, [
    el("div", { class: "row-gap", style: { justifyContent: "space-between", alignItems: "flex-start" } }, [
      el("div", { style: { minWidth: "0", flex: "1" } }, [
        el("h3", { class: "card-title", text: "💞 Conectar Vínculo" }),
        el("p", { class: "card-subtitle", text: "Busca a tu pareja por @usuario o pega su UID directo para vincularse al instante." })
      ]),
      el("button", {
        type: "button",
        class: "btn btn-soft btn-sm",
        "data-testid": "pair_reset_all_button",
        style: { flexShrink: "0", minHeight: "40px" },
        "aria-label": "Reiniciar caché local y vinculación",
        text: "Reiniciar",
        onclick: () => {
          playSound("TAP");
          openResetAllConfirmDialog();
        }
      })
    ]),

    // Notice when a stale/non-member coupleId was removed automatically
    (!coupleId && state.pairing.unlinkedNotice)
      ? el("div", { class: "pairing-status info", text: state.pairing.unlinkedNotice })
      : null,

    // Current linked/pending/unlinked status (only last 4 chars of coupleId shown)
    (() => {
      const uidNow = myUid();
      const memberUidsNow = Array.isArray(state.couple?.memberUids) ? state.couple.memberUids.filter(Boolean) : [];
      const hasPartnerMem = state.members.some((m) => m.userId && m.userId !== uidNow);
      const isPairConfirmed = Boolean(coupleId && state.coupleSyncConfirmed && memberUidsNow.length >= 2 && memberUidsNow.includes(uidNow) && hasPartnerMem);
      const hasAnyLinkPointer = Boolean(coupleId || state.profile?.partnerUid || state.profile?.partnerHandle);
      if (!hasAnyLinkPointer) {
        return el("div", { class: "row-gap", style: { alignItems: "center", justifyContent: "space-between" } }, [
          el("span", { class: "pairing-pill pending", "data-testid": "pair_status_pill", text: shortCoupleId })
        ]);
      }
      return el("div", { class: "pairing-linked-badge" }, [
        el("div", { style: { minWidth: "0", flex: "1" } }, [
          el("div", {
            style: { fontWeight: "800", color: isPairConfirmed ? "#86EFAC" : "#FDE68A" },
            text: isPairConfirmed ? "✅ Pareja vinculada" : "⏳ Esperando confirmación de tu pareja"
          }),
          el("div", {
            style: { fontSize: "0.8rem", wordBreak: "break-all", color: "#D5D9E6" },
            text: partnerLabel ? `Con: ${partnerLabel}` : `Sala: ${shortCoupleId}`
          })
        ]),
        el("div", { class: "row-gap", style: { alignItems: "center", flexShrink: "0" } }, [
          el("span", {
            class: `pairing-pill ${isPairConfirmed ? "linked" : "pending"}`,
            "data-testid": "pair_status_pill",
            text: shortCoupleId
          }),
          el("button", {
            type: "button",
            class: "btn btn-danger btn-sm",
            "data-testid": "pair_unlink_button",
            style: { minHeight: "44px" },
            disabled: state.pairing.unlinkBusy,
            "aria-label": "Desvincular pareja",
            text: state.pairing.unlinkBusy ? "Quitando…" : "Desvincular",
            onclick: () => {
              playSound("TAP");
              openUnlinkConfirmDialog(coupleId, partnerLabel);
            }
          })
        ])
      ]);
    })(),

    // Direct numeric UID + circular avatar (never truncated)
    renderDirectUidShareBox(),

    // Challenge history summary & bidirectional screen invasion trigger
    renderChallengeHistoryCard(),

    // Step 1: Create / update @usuario
    el("div", { class: "pairing-box" }, [
      el("div", { class: "pairing-req-head" }, [
        el("strong", { text: "1. Tu @usuario" }),
        el("span", {
          class: `pairing-pill ${myHandle ? "accepted" : "pending"}`,
          text: myHandle ? `Actual: ${myHandle}` : "Sin @usuario aún"
        })
      ]),
      el("div", { class: "field" }, [
        el("label", { text: "Tu nombre visible" }),
        displayNameInput
      ]),
      el("div", { class: "row-gap" }, [
        el("div", { class: "pairing-at-wrap" }, [
          el("span", { class: "at-prefix", text: "@" }),
          usernameInput
        ]),
        el("button", {
          type: "button",
          class: "btn btn-ghost btn-sm",
          disabled: state.pairing.busy,
          text: "Verificar",
          onclick: () => checkUsernameAvailability(state.pairing.usernameInput)
        }),
        el("button", {
          type: "button",
          class: "btn btn-primary btn-sm",
          disabled: state.pairing.busy,
          text: myHandle ? "Cambiar @usuario" : "Guardar @usuario",
          onclick: () => saveUsernameAtomically(state.pairing.usernameInput, state.pairing.displayNameInput)
        })
      ]),
      el("div", { style: { fontSize: "0.76rem", color: "#B5BACB" }, text: "De 3 a 20 caracteres: a-z, 0-9, punto (.) o guión bajo (_)." }),
      state.pairing.availability
        ? el("div", { class: `pairing-status ${state.pairing.availability.kind}`, text: state.pairing.availability.text })
        : null
    ]),

    // Step 2: Grouped search card ("Buscar por @usuario o UID" + input + button)
    el("div", { class: "pairing-box" }, [
      el("strong", { text: "2. Buscar por @usuario o UID" }),
      el("div", { class: "chip-row" }, [
        el("span", { style: { fontSize: "0.8rem", fontWeight: "700", color: "#B5BACB" }, text: "Modalidad:" }),
        ...["distance", "nearby"].map((mode) =>
          el("button", {
            type: "button",
            class: `chip ${state.pairing.relationshipMode === mode ? "active" : ""}`,
            text: mode === "nearby" ? "📍 Cercana" : "💌 A distancia",
            onclick: () => {
              state.pairing.relationshipMode = mode;
              render();
            }
          })
        )
      ]),
      el("div", { class: "row-gap", style: { alignItems: "center" } }, [
        searchInput,
        el("button", {
          type: "button",
          class: "btn btn-primary btn-sm",
          disabled: state.pairing.busy,
          style: { flexShrink: "0", minHeight: "42px" },
          text: "Buscar",
          onclick: () => searchUserByHandle(state.pairing.searchInput)
        })
      ]),
      state.pairing.searchStatus
        ? el("div", { class: `pairing-status ${state.pairing.searchStatus.kind}`, text: state.pairing.searchStatus.text })
        : null,
      found ? el("div", { class: "pairing-req-item" }, [
        el("div", { class: "pairing-req-head" }, [
          el("div", {}, [
            el("div", { class: "pairing-req-title", text: found.displayName }),
            el("div", { class: "pairing-req-handle", text: found.handle })
          ]),
          el("button", {
            type: "button",
            class: "btn btn-primary btn-sm",
            disabled: state.pairing.busy,
            text: "Enviar solicitud",
            onclick: () => sendFriendshipRequest(found)
          })
        ])
      ]) : null
    ]),

    // Step 3: Incoming requests
    el("div", { class: "pairing-box" }, [
      el("div", { class: "pairing-req-head" }, [
        el("strong", { text: "3. Solicitudes recibidas" }),
        el("span", { class: `pairing-pill ${incoming.length ? "pending" : ""}`, text: String(incoming.length) })
      ]),
      incoming.length === 0
        ? el("div", { style: { fontSize: "0.82rem", color: "#B5BACB" }, text: "No hay solicitudes pendientes." })
        : el("div", { class: "stack-sm" }, incoming.map((req) =>
            el("div", { class: "pairing-req-item" }, [
              el("div", { class: "pairing-req-head" }, [
                el("div", {}, [
                  el("div", { class: "pairing-req-title", text: req.fromName || req.fromHandle }),
                  el("div", {
                    class: "pairing-req-handle",
                    text: `${req.fromHandle} · ${req.relationshipMode === "nearby" ? "Cercana" : "A distancia"}`
                  })
                ]),
                el("span", { class: "pairing-pill pending", text: "Pendiente" })
              ]),
              el("div", { class: "row-gap" }, [
                el("button", {
                  type: "button",
                  class: "btn btn-primary btn-sm",
                  disabled: state.pairing.busy,
                  text: "✓ Aceptar",
                  onclick: () => respondToFriendshipRequest(req, true, req.relationshipMode || state.pairing.relationshipMode)
                }),
                el("button", {
                  type: "button",
                  class: "btn btn-ghost btn-sm",
                  disabled: state.pairing.busy,
                  text: "Rechazar",
                  onclick: () => respondToFriendshipRequest(req, false, req.relationshipMode)
                })
              ])
            ])
          ))
    ]),

    // Step 4: Outgoing requests
    el("div", { class: "pairing-box" }, [
      el("div", { class: "pairing-req-head" }, [
        el("strong", { text: "4. Solicitudes enviadas" }),
        el("span", { class: "pairing-pill", text: String(outgoing.length) })
      ]),
      outgoing.length === 0
        ? el("div", { style: { fontSize: "0.82rem", color: "#B5BACB" }, text: "Aún no has enviado solicitudes." })
        : el("div", { class: "stack-sm" }, outgoing.slice(0, 6).map((req) => {
            const st = req.status || "pending";
            return el("div", { class: "pairing-req-item" }, [
              el("div", { class: "pairing-req-head" }, [
                el("div", {}, [
                  el("div", { class: "pairing-req-title", text: req.toName || req.toHandle }),
                  el("div", { class: "pairing-req-handle", text: req.toHandle })
                ]),
                el("span", { class: `pairing-pill ${st}`, text: statusLabelEs(st) })
              ]),
              st === "pending" ? el("div", { class: "row-gap" }, [
                el("button", {
                  type: "button",
                  class: "btn btn-ghost btn-sm",
                  disabled: state.pairing.busy,
                  text: "Cancelar",
                  onclick: () => cancelOutgoingRequest(req.id)
                })
              ]) : null,
              st === "accepted" && req.coupleId ? el("div", { class: "row-gap" }, [
                el("button", {
                  type: "button",
                  class: "btn btn-primary btn-sm",
                  disabled: state.pairing.busy,
                  text: "Finalizar vinculación",
                  onclick: () => completeAcceptedFriendshipRequest(req)
                })
              ]) : null
            ]);
          }))
    ]),

    // Secondary bottom button: Invitar por enlace
    el("button", {
      type: "button",
      class: "btn btn-soft",
      "data-testid": "invite_external_link_button",
      style: { width: "100%", minHeight: "44px" },
      text: "🔗 Invitar por enlace",
      onclick: shareInviteLink
    })
  ]);
}

// ---------------------------------------------------------------------------
// View 5: Settings (Ajustes)
// ---------------------------------------------------------------------------
function renderSettingsView() {

  const soundToggle = el("input", {
    type: "checkbox",
    checked: isSoundEnabled(),
    "data-testid": "settings_game_sound_switch",
    onchange: (e) => {
      const enabled = e.target.checked;
      setSoundEnabled(enabled);
      if (!enabled) stopVarkaSpeech();
      if (enabled) playSound("SWITCH_TOGGLE");
      render();
    }
  });

  const volumePctLabel = el("span", {
    style: { fontWeight: "800", color: "var(--primary)", fontSize: "0.86rem" },
    text: `${Math.round(getSoundVolume() * 100)}%`
  });

  const volumeSlider = el("input", {
    type: "range",
    min: "0",
    max: "100",
    step: "5",
    value: String(Math.round(getSoundVolume() * 100)),
    disabled: !isSoundEnabled(),
    "data-testid": "settings_sound_volume_slider",
    style: { width: "100%", accentColor: "var(--primary)", minHeight: "36px" },
    oninput: (e) => {
      const pct = Number(e.target.value);
      setSoundVolume(pct / 100);
      volumePctLabel.textContent = `${pct}%`;
    }
  });

  const animationsToggle = el("input", {
    type: "checkbox",
    checked: isAnimationsEnabled(),
    "data-testid": "settings_bg_animations_switch",
    onchange: (e) => {
      setAnimationsEnabled(e.target.checked);
      playSound("SWITCH_TOGGLE");
      render();
    }
  });

  const currentTheme = getThemePreset(state.themePrefs.themePreset);
  const currentAccent = getColorAccent(state.themePrefs.colorAccentPreset);
  const currentFont = getFontPreset(state.themePrefs.fontPreset);
  const sortedThemes = getSortedThemes(state.themeFilter);

  const updateThemePrefs = (patch) => {
    applyAndSyncThemePrefs({ ...state.themePrefs, ...patch }, {
      syncCloud: true,
      playSfx: true,
      sfxKey: "CHIP_SELECT"
    });
  };

  const quietModeToggle = el("input", {
    type: "checkbox",
    checked: Boolean(state.themePrefs.quietModeEnabled),
    "data-testid": "settings_quiet_mode_switch",
    onchange: (e) => {
      updateThemePrefs({ quietModeEnabled: e.target.checked });
    }
  });

  const isCurrentDark = Boolean(resolveThemeState(state.themePrefs).isDark);
  const preservedDarkPresets = new Set(["fallout_vault3", "spider_verse_red", "symbiote_black"]);
  const isPreservedDarkPreset = preservedDarkPresets.has(state.themePrefs.themePreset);
  const darkModeToggle = el("input", {
    type: "checkbox",
    checked: isCurrentDark || isPreservedDarkPreset,
    "data-testid": "settings_dark_mode_switch",
    onchange: (e) => {
      const enabled = e.target.checked;
      if (enabled && (isCurrentDark || isPreservedDarkPreset)) {
        applyAndSyncThemePrefs(state.themePrefs, {
          syncCloud: true,
          playSfx: true,
          sfxKey: "SWITCH_TOGGLE",
          preserveDarkPref: true
        });
        return;
      }
      const nextPreset = enabled ? "starry_night" : "rose_classic";
      applyAndSyncThemePrefs({ ...state.themePrefs, themePreset: nextPreset }, {
        syncCloud: true,
        playSfx: true,
        sfxKey: "SWITCH_TOGGLE",
        preserveDarkPref: enabled
      });
    }
  });

  const selfStatusSettings = getSelfMemberStatus();
  const partnerStatusSettings = getPartnerMemberStatus();
  const unifiedSelfSettings = getUnifiedSelfAvatar();
  const myAvB64 = unifiedSelfSettings.avatarBase64;
  const myAvUrl = unifiedSelfSettings.photoUrl;
  const myNameForAv = state.user?.displayName || state.profile?.boyfriendName || "Tú";
  const avatarFileInput = el("input", {
    type: "file",
    accept: "image/*",
    style: { display: "none" },
    onchange: async (e) => {
      const file = e.target.files?.[0];
      e.target.value = "";
      if (!file) return;
      try {
        const b64 = await compressAvatarFile(file);
        await updateMyAvatarInCloud(b64, null);
      } catch (err) {
        playSound("ERROR");
        showToast(err?.message || "No se pudo procesar la imagen.");
      }
    }
  });
  const distKmWeb = computeDistanceKmWeb(
    selfStatusSettings?.latitude,
    selfStatusSettings?.longitude,
    partnerStatusSettings?.latitude,
    partnerStatusSettings?.longitude
  );

  const activeSection = state.settingsCategory || "perfil";
  const settingsSections = [
    { key: "perfil", label: "Perfil", icon: "👤" },
    { key: "estilo", label: "Estilo", icon: "🎨" },
    { key: "sonido", label: "Sonido", icon: "🔔" },
    { key: "conexion", label: "Conexión", icon: "🔗" },
    { key: "app", label: "App", icon: "⚙️" }
  ];

  const eyebrowRow = el("div", { class: "settings-eyebrow-row" }, [
    el("span", {
      class: "settings-eyebrow settings-easter-version",
      role: "button",
      tabindex: "0",
      "data-testid": "settings_version_eyebrow",
      text: "AMOR DIARIO · 9.5",
      onclick: () => registerEasterEggVersionTap(),
      onkeydown: (e) => {
        if (e.key === "Enter" || e.key === " ") {
          e.preventDefault();
          registerEasterEggVersionTap();
        }
      }
    }),
    (() => {
      let pressTimer = null;
      const clearPress = () => {
        if (pressTimer) {
          clearTimeout(pressTimer);
          pressTimer = null;
        }
      };
      const startPress = () => {
        clearPress();
        pressTimer = setTimeout(() => {
          pressTimer = null;
          openEasterEggSecretModal();
        }, 600);
      };
      return el("span", {
        class: "settings-easter-crystal",
        "aria-hidden": "true",
        "data-testid": "settings_crystal_icon",
        text: "✦",
        onpointerdown: startPress,
        onpointerup: clearPress,
        onpointerleave: clearPress,
        onpointercancel: clearPress,
        oncontextmenu: (e) => { e.preventDefault(); openEasterEggSecretModal(); }
      });
    })()
  ]);

  const headerBlock = el("section", { class: "stack-sm settings-header-block" }, [
    el("div", {}, [
      eyebrowRow,
      el("h2", { class: "card-title", style: { fontSize: "1.45rem", marginTop: "2px" }, text: t(state.lang, "settingsTitle") })
    ]),
    el("div", { class: "settings-summary-row" }, [
      el("span", { class: "settings-summary-pill", text: `${currentTheme.emoji} ${currentTheme.displayName}` }),
      el("span", { class: "settings-summary-pill", text: `🌐 ${String(state.lang || "es").toUpperCase()}` }),
      el("span", {
        class: `settings-summary-pill ${state.profile?.coupleId ? "is-linked" : ""}`,
        text: state.profile?.coupleId ? "💞 Vínculo conectado" : "Sin vincular"
      })
    ]),
    el("nav", { class: "settings-cat-bar", "aria-label": "Categorías de ajustes" }, settingsSections.map((sec) =>
      el("button", {
        type: "button",
        class: `settings-cat-pill ${activeSection === sec.key ? "active" : ""}`,
        "data-testid": `settings_section_${sec.key}`,
        onclick: () => {
          state.settingsCategory = sec.key;
          playSound("CHIP_SELECT");
          render();
        }
      }, [
        el("span", { "aria-hidden": "true", text: sec.icon }),
        el("span", { text: sec.label })
      ])
    ))
  ]);

  return el("div", { class: "view-stack settings-organized", "data-settings-active": activeSection }, [
    headerBlock,
    // Profile Photo card (instant preview, compression, fallback, synced with chat)
    el("section", { class: "card stack-sm", "data-settings-cat": "perfil" }, [
      el("div", { class: "row-between", style: { gap: "12px", alignItems: "center" } }, [
        renderChatAvatar(myNameForAv, myAvB64, myAvUrl, false),
        el("div", { style: { flex: "1 1 auto", minWidth: "0" } }, [
          el("div", { style: { fontWeight: "800", fontSize: "0.96rem" }, text: "📸 Mi foto de perfil" }),
          el("div", { style: { fontSize: "0.8rem", color: "var(--text-muted)" }, text: "Se comprime automáticamente y se sincroniza en perfil y chat." })
        ]),
        avatarFileInput
      ]),
      el("div", { class: "chip-row" }, [
        el("button", {
          type: "button",
          class: "btn btn-primary",
          "data-testid": "settings_pick_avatar_button",
          text: myAvB64 ? "Cambiar foto" : "Elegir foto",
          onclick: () => avatarFileInput.click()
        }),
        (myAvB64 || myAvUrl) ? el("button", {
          type: "button",
          class: "btn btn-ghost",
          "data-testid": "settings_restore_avatar_button",
          text: "Quitar foto",
          onclick: () => updateMyAvatarInCloud(null, null)
        }) : null
      ])
    ]),

    // GPS & Live Distance card (non-blocking geolocation with fallback)
    el("section", { class: "card stack-sm", "data-settings-cat": "conexion" }, [
      el("div", { class: "row-between", style: { gap: "10px", alignItems: "center" } }, [
        el("div", { style: { minWidth: "0", flex: "1 1 auto" } }, [
          el("div", { class: "card-title", text: "📍 Ubicación GPS y Distancia" }),
          el("div", {
            class: "card-subtitle",
            text: distKmWeb !== null
              ? `Distancia aproximada: ${Math.round(distKmWeb)} km`
              : selfStatusSettings?.latitude != null
                ? `Tu ubicación: ${selfStatusSettings.latitude.toFixed(3)}, ${selfStatusSettings.longitude.toFixed(3)}${state.gps.accuracy ? ` (±${state.gps.accuracy} m)` : ""}`
                : "Actualiza tu GPS para compartir distancia con tu pareja."
          })
        ]),
        el("button", {
          type: "button",
          class: "btn btn-primary",
          disabled: state.gps.loading,
          "data-testid": "settings_gps_refresh_btn",
          text: state.gps.loading ? "Buscando…" : "Actualizar GPS",
          onclick: captureAndSyncWebGps
        })
      ]),
      state.gps.error ? el("div", { class: "turn-blocked-banner", text: state.gps.error }) : null,
      (selfStatusSettings?.latitude != null && selfStatusSettings?.longitude != null)
        ? el("a", {
            class: "btn btn-ghost",
            href: `https://www.openstreetmap.org/?mlat=${encodeURIComponent(String(selfStatusSettings.latitude))}&mlon=${encodeURIComponent(String(selfStatusSettings.longitude))}#map=13/${encodeURIComponent(String(selfStatusSettings.latitude))}/${encodeURIComponent(String(selfStatusSettings.longitude))}`,
            target: "_blank",
            rel: "noopener noreferrer",
            text: "🗺️ Ver mi ubicación en el mapa"
          })
        : null
    ]),

    // Exact Android Themes & Visual Style card (SettingsScreen.kt)
    el("section", { class: "card stack-md", "data-settings-cat": "estilo" }, [
      el("div", {}, [
        el("h3", { class: "card-title", text: `${t(state.lang, "themesTitle") || "🎨 Temas y Estilo Visual"} (${THEME_PRESETS.length})` }),
        el("p", {
          class: "card-subtitle",
          style: { color: "var(--primary)", fontWeight: "600", marginTop: "3px" },
          text: `${t(state.lang, "themesCurrentLabel") || "Actual"}: ${currentTheme.emoji} ${currentTheme.displayName} · ${currentTheme.subtitle}`
        })
      ]),

      // Dedicated Dark Mode switch (>= 48px target, preserves special dark themes)
      el("div", { class: "toggle-row", style: { minHeight: "56px" } }, [
        el("div", { style: { minWidth: "0", flex: "1 1 auto" } }, [
          el("div", { style: { fontWeight: "700" }, text: isCurrentDark ? "🌙 Modo oscuro activo" : "☀️ Modo claro activo" }),
          el("div", {
            style: { fontSize: "0.8rem", color: "var(--text-muted)" },
            text: isPreservedDarkPreset
              ? `${currentTheme.displayName} conserva su estética oscura especial`
              : "Persistido en localStorage y sincronizado sin pisar temas especiales"
          })
        ]),
        el("label", { class: "switch", style: { minWidth: "52px", minHeight: "48px", display: "inline-flex", alignItems: "center" } }, [
          darkModeToggle,
          el("span", { class: "slider" })
        ])
      ]),

      // Quick 1-tap toggle across core & special Android visual modes
      el("div", { class: "theme-scroll-row" }, QUICK_THEME_CHIPS.map((q) =>
        el("button", {
          type: "button",
          class: `chip ${state.themePrefs.themePreset === q.key ? "active" : ""}`,
          "data-testid": `theme_quick_${q.key}`,
          text: q.label,
          onclick: () => updateThemePrefs({ themePreset: q.key })
        })
      )),

      // Category filter chips (Todos (25), Especiales, Pareja, Paisajes, Videojuegos, Animalitos)
      el("div", { class: "theme-scroll-row" }, [
        el("button", {
          type: "button",
          class: `chip ${state.themeFilter === null ? "active" : ""}`,
          text: `${t(state.lang, "themesAll") || "Todos"} (${THEME_PRESETS.length})`,
          onclick: () => {
            state.themeFilter = null;
            render();
          }
        }),
        ...THEME_CATEGORIES.map((cat) =>
          el("button", {
            type: "button",
            class: `chip ${state.themeFilter === cat.key ? "active" : ""}`,
            text: `${cat.emoji} ${t(state.lang, `themeCat_${cat.key}`) || cat.title}`,
            onclick: () => {
              state.themeFilter = state.themeFilter === cat.key ? null : cat.key;
              render();
            }
          })
        )
      ]),

      // 2-column symmetric sorted theme gallery
      el("div", { class: "theme-gallery-grid" }, sortedThemes.map((preset) => {
        const active = state.themePrefs.themePreset === preset.key;
        const cat = getCategoryMeta(preset.category);
        const toneTag = getToneTag(preset);
        const toneLabel = toneTag === "Especial"
          ? (t(state.lang, "themesToneSpecial") || toneTag)
          : toneTag === "Oscuro"
            ? (t(state.lang, "themesToneDark") || toneTag)
            : (t(state.lang, "themesToneLight") || toneTag);
        return el("button", {
          type: "button",
          class: `theme-card ${active ? "active" : ""}`,
          "data-testid": `theme_preset_${preset.key}`,
          onclick: () => updateThemePrefs({ themePreset: preset.key })
        }, [
          el("span", { class: "theme-swatch", style: { background: preset.swatch } }),
          el("div", { class: "theme-card-meta" }, [
            el("div", { class: "theme-card-name", text: `${preset.emoji} ${preset.displayName}` }),
            el("div", { class: "theme-card-tone", text: `${t(state.lang, `themeCat_${cat.key}`) || cat.title} · ${toneLabel}` })
          ])
        ]);
      })),

      // 6 Color Accent Presets
      el("div", { class: "stack-sm" }, [
        el("div", { style: { fontWeight: "700", fontSize: "0.95rem" }, text: "Acento de color" }),
        el("div", {
          style: { fontSize: "0.78rem", color: "var(--primary)", fontWeight: "600" },
          text: `Activo: ${currentAccent.emoji} ${currentAccent.displayName} · Modo Tranquilo mantiene contraste suave`
        }),
        el("div", { class: "theme-scroll-row" }, COLOR_ACCENTS.map((accent) =>
          el("button", {
            type: "button",
            class: `accent-chip ${state.themePrefs.colorAccentPreset === accent.key ? "active" : ""}`,
            "data-testid": `color_accent_${accent.key}`,
            onclick: () => updateThemePrefs({ colorAccentPreset: accent.key })
          }, [
            el("span", { class: "theme-swatch", style: { background: accent.swatch } }),
            el("span", { text: `${accent.emoji} ${accent.displayName}` })
          ])
        ))
      ]),

      // Quiet Mode switch
      el("div", { class: "quiet-mode-box" }, [
        el("div", { style: { minWidth: "0", flex: "1 1 auto" } }, [
          el("div", { style: { fontWeight: "700" }, text: "🌙 Modo Tranquilo (baja estímulos)" }),
          el("div", {
            class: "quiet-sub",
            text: state.themePrefs.quietModeEnabled
              ? "Suaviza animación, brillos y saturación para descansar mejor"
              : "Visualización estándar con colores vivos"
          })
        ]),
        el("label", { class: "switch" }, [quietModeToggle, el("span", { class: "slider" })])
      ])
    ]),

    // Exact Android Font Picker card (10 fonts)
    el("section", { class: "card stack-sm", "data-settings-cat": "estilo" }, [
      el("div", {}, [
        el("h3", { class: "card-title", text: `🔤 Tipografía (${FONT_PRESETS.length} fuentes)` }),
        el("p", {
          class: "card-subtitle",
          style: { color: "var(--primary)", fontWeight: "600", marginTop: "3px" },
          text: `Activa: ${currentFont.emoji} ${currentFont.displayName} · Textos cortos limpios y legibles`
        })
      ]),
      el("div", { class: "font-grid" }, FONT_PRESETS.map((preset) => {
        const active = state.themePrefs.fontPreset === preset.key;
        return el("button", {
          type: "button",
          class: `font-card ${active ? "active" : ""}`,
          "data-testid": `font_preset_${preset.key}`,
          onclick: () => updateThemePrefs({ fontPreset: preset.key })
        }, [
          el("div", {
            class: "font-card-name",
            style: { fontFamily: preset.previewFamily },
            text: `${preset.emoji} ${preset.displayName}`
          }),
          el("div", {
            class: "font-card-sample",
            style: { fontFamily: preset.previewFamily },
            text: "Amor Diario · Abc 123"
          }),
          el("div", { class: "font-card-sub", text: preset.subtitle })
        ]);
      }))
    ]),

    // Appearance, Audio, Notifications & Language
    el("section", { class: "card settings-mixed-card", "data-settings-cat": "estilo sonido app" }, [
      el("h3", { class: "card-title", style: { marginBottom: "8px" }, text: `⚙️ ${t(state.lang, "settingsTitle")}` }),

      el("div", { class: "toggle-row", "data-settings-row-cat": "sonido" }, [
        el("div", {}, [
          el("div", { style: { fontWeight: "700" }, text: isSoundEnabled() ? "🔊 Sonidos dentro de la App" : "🔇 Sonidos dentro de la App" }),
          el("div", {
            style: { fontSize: "0.8rem", color: "var(--text-muted)" },
            text: isSoundEnabled()
              ? "Efectos suaves unificados · En iPhone Safari se activan tras el primer toque"
              : "Silenciado por completo en botones, juegos y chat"
          })
        ]),
        el("label", { class: "switch" }, [soundToggle, el("span", { class: "slider" })])
      ]),

      el("div", { class: "toggle-row", "data-settings-row-cat": "sonido", style: { flexDirection: "column", alignItems: "stretch", gap: "6px" } }, [
        el("div", { style: { display: "flex", justifyContent: "space-between", alignItems: "center" } }, [
          el("span", { style: { fontWeight: "700" }, text: "🎚️ Volumen global" }),
          volumePctLabel
        ]),
        volumeSlider
      ]),

      el("div", { class: "toggle-row", "data-settings-row-cat": "estilo" }, [
        el("div", {}, [
          el("div", { style: { fontWeight: "700" }, text: "✨ Animaciones ambientales de fondo" }),
          el("div", {
            style: { fontSize: "0.8rem", color: "var(--text-muted)" },
            text: isAnimationsEnabled()
              ? "Activas · Destellos y movimiento suave acorde al tema"
              : "Pausadas · Fondo estático minimalista de máximo ahorro"
          })
        ]),
        el("label", { class: "switch" }, [animationsToggle, el("span", { class: "slider" })])
      ]),

      el("div", { class: "toggle-row", "data-settings-row-cat": "sonido" }, [
        el("div", {}, [
          el("div", { style: { fontWeight: "700" }, text: state.lang === "en" ? "Read receipts (Seen ✓✓)" : "Confirmación de lectura (Visto ✓✓)" }),
          el("div", {
            style: { fontSize: "0.8rem", color: "var(--text-muted)" },
            text: state.prefs.readReceiptsEnabled
              ? (state.lang === "en" ? "Active · Shows when both read messages" : "Activa · Muestra cuando ambos leen los mensajes")
              : (state.lang === "en" ? "Hidden · Read messages without sending seen receipts" : "Oculta · Navega y lee sin enviar marca de visto")
          })
        ]),
        el("label", { class: "switch" }, [
          el("input", {
            type: "checkbox",
            checked: state.prefs.readReceiptsEnabled,
            "data-testid": "settings_read_receipts_switch",
            onchange: (e) => setReadReceiptsEnabled(e.target.checked)
          }),
          el("span", { class: "slider" })
        ])
      ]),

      (() => {
        const perm = getWebNotificationPermission();
        const habitual = computeHabitualBedtimeWeb(Date.now(), state.sleepLogs, loadActivityHistoryWeb(), state.user?.uid || "");
        const bedLabel = fmtClockMinutes(habitual.bedtimeMinutes);
        const sourceLabel = habitual.source === "sleep_history"
          ? (state.lang === "en" ? "based on sleep logs" : "según tu sueño reciente")
          : habitual.source === "activity_history"
            ? (state.lang === "en" ? "based on recent activity" : "según tu actividad reciente")
            : (state.lang === "en" ? "based on local schedule" : "según tu horario local");
        return el("div", { class: "toggle-row", "data-settings-row-cat": "sonido", style: { flexDirection: "column", alignItems: "stretch", gap: "8px" } }, [
          el("div", { class: "row-between", style: { gap: "10px", alignItems: "center" } }, [
            el("div", { style: { minWidth: "0", flex: "1 1 auto" } }, [
              el("div", { style: { fontWeight: "700" }, text: state.lang === "en" ? "🌙 Automatic wind-down cue" : "🌙 Aviso «Hora de bajar el ritmo»" }),
              el("div", {
                style: { fontSize: "0.8rem", color: "var(--text-muted)" },
                text: state.prefs.nightReminderEnabled
                  ? `${state.lang === "en" ? "Target" : "Descanso habitual"}: ${bedLabel} (${sourceLabel})`
                  : (state.lang === "en" ? "Paused" : "En pausa")
              })
            ]),
            el("label", { class: "switch" }, [
              el("input", {
                type: "checkbox",
                checked: Boolean(state.prefs.nightReminderEnabled),
                "data-testid": "settings_wind_down_switch",
                onchange: async (e) => {
                  const enabled = e.target.checked;
                  state.prefs.nightReminderEnabled = enabled;
                  savePrefs(state.prefs);
                  if (enabled && getWebNotificationPermission() === "default" && typeof Notification !== "undefined") {
                    await Notification.requestPermission().catch(() => {});
                  }
                  scheduleNextWindDownCheckWeb();
                  render();
                }
              }),
              el("span", { class: "slider" })
            ])
          ]),
          state.prefs.nightReminderEnabled && perm === "default" ? el("button", {
            type: "button",
            class: "btn btn-soft",
            "data-testid": "settings_wind_down_perm_btn",
            text: state.lang === "en" ? "Enable browser notifications" : "Activar permiso de notificaciones",
            onclick: async () => {
              try {
                if (typeof Notification !== "undefined") {
                  await Notification.requestPermission();
                }
              } catch { /* ignore */ }
              scheduleNextWindDownCheckWeb();
              render();
            }
          }) : null
        ]);
      })(),

      (() => {
        const perm = getWebNotificationPermission();
        const iosNeedsA2hs = needsIosAddToHomeScreenForPush();
        const statusLabel = iosNeedsA2hs
          ? (state.lang === "en" ? "Requires «Add to Home Screen» on iPhone/iPad" : "Requiere «Agregar a Inicio» en iPhone/iPad")
          : perm === "granted"
            ? (state.lang === "en" ? "Allowed (foreground & background)" : "Permitidas (abierta y en segundo plano)")
            : perm === "denied"
              ? (state.lang === "en" ? "Blocked in browser settings" : "Bloqueadas en el navegador")
              : perm === "unsupported"
                ? (state.lang === "en" ? "Not supported in this browser" : "No compatible en este navegador")
                : (state.lang === "en" ? "Permission pending" : "Permiso pendiente");
        return el("div", { class: "toggle-row", "data-settings-row-cat": "sonido", style: { flexDirection: "column", alignItems: "stretch", gap: "8px" } }, [
          el("div", { class: "row-between", style: { gap: "10px", alignItems: "center" } }, [
            el("div", { style: { minWidth: "0", flex: "1 1 auto" } }, [
              el("div", { style: { fontWeight: "700" }, text: state.lang === "en" ? "🔔 Web alerts (messages, requests & room)" : "🔔 Notificaciones web (mensajes, solicitudes y sala)" }),
              el("div", { style: { fontSize: "0.8rem", color: "var(--text-muted)" }, text: statusLabel })
            ]),
            el("label", { class: "switch" }, [
              el("input", {
                type: "checkbox",
                checked: Boolean(state.prefs.webNotificationsEnabled),
                "data-testid": "settings_web_notif_switch",
                onchange: async (e) => {
                  const enabled = e.target.checked;
                  state.prefs.webNotificationsEnabled = enabled;
                  savePrefs(state.prefs);
                  if (enabled && iosNeedsA2hs) {
                    showToast(
                      state.lang === "en"
                        ? "On iPhone/iPad Safari, tap Share → Add to Home Screen to enable push notifications."
                        : "En iPhone/iPad (Safari), toca Compartir → «Agregar a Inicio» para activar las notificaciones push."
                    );
                  } else if (enabled && getWebNotificationPermission() === "default" && typeof Notification !== "undefined") {
                    await Notification.requestPermission().catch(() => {});
                  }
                  render();
                }
              }),
              el("span", { class: "slider" })
            ])
          ]),
          iosNeedsA2hs ? el("div", {
            class: "ios-push-notice",
            role: "note",
            "data-testid": "ios_push_a2hs_notice"
          }, [
            el("span", { "aria-hidden": "true", text: "📲" }),
            el("div", { class: "ios-a2hs-steps" }, [
              el("strong", {
                text: state.lang === "en"
                  ? "How to enable push notifications on iPhone/iPad (iOS 16.4+)"
                  : "Cómo activar notificaciones push en iPhone/iPad (iOS 16.4+)"
              }),
              el("div", { text: state.lang === "en" ? "1. Tap Share in Safari's toolbar." : "1. Toca el botón Compartir en Safari." }),
              el("div", { text: state.lang === "en" ? "2. Choose «Add to Home Screen»." : "2. Elige «Agregar a Inicio»." }),
              el("div", { text: state.lang === "en" ? "3. Open Amor Diario from that icon and allow alerts." : "3. Abre Amor Diario desde ese ícono y activa las alertas." })
            ])
          ]) : null,
          !iosNeedsA2hs && state.prefs.webNotificationsEnabled && perm === "default" ? el("button", {
            type: "button",
            class: "btn btn-soft",
            "data-testid": "settings_web_notif_perm_btn",
            text: state.lang === "en" ? "Allow browser notifications" : "Permitir notificaciones en el navegador",
            onclick: async () => {
              try {
                if (typeof Notification !== "undefined") {
                  await Notification.requestPermission();
                }
              } catch { /* ignore */ }
              render();
            }
          }) : null
        ]);
      })(),

      (() => {
        const cfg = loadCustomRemindersWeb();
        const annivInfo = computeAnniversaryCountdownWeb(state.profile?.anniversaryMillis || 0);
        const dailyTimeInput = el("input", {
          type: "time",
          class: "input",
          value: formatReminderClockWeb(cfg.dailyHour, cfg.dailyMinute),
          "data-testid": "custom_daily_time_input"
        });
        const dailyTitleInput = el("input", {
          type: "text",
          class: "input",
          maxlength: 80,
          value: cfg.dailyTitle,
          placeholder: "💌 Mensaje diario · Amor Diario",
          "data-testid": "custom_daily_title_input"
        });
        const dailyMsgInput = el("textarea", {
          class: "input",
          rows: 2,
          maxlength: 240,
          placeholder: "Buenos días, {nombre}. ¡Ya van {dias} días juntos! 💖",
          "data-testid": "custom_daily_message_input"
        });
        dailyMsgInput.value = cfg.dailyMessage;

        const annivTimeInput = el("input", {
          type: "time",
          class: "input",
          value: formatReminderClockWeb(cfg.anniversaryHour, cfg.anniversaryMinute),
          "data-testid": "custom_anniversary_time_input"
        });
        const annivMsgInput = el("textarea", {
          class: "input",
          rows: 2,
          maxlength: 240,
          placeholder: "En {faltan} días cumplimos {años} año(s) juntos, {nombre} 💖",
          "data-testid": "custom_anniversary_message_input"
        });
        annivMsgInput.value = cfg.anniversaryMessage;

        const parseTimeVal = (val, fallbackH, fallbackM) => {
          const [hh, mm] = String(val || "").split(":");
          const h = Number(hh);
          const m = Number(mm);
          return [
            Number.isFinite(h) ? Math.max(0, Math.min(23, h)) : fallbackH,
            Number.isFinite(m) ? Math.max(0, Math.min(59, m)) : fallbackM
          ];
        };

        const ensureWebNotifPerm = async () => {
          if (getWebNotificationPermission() === "default" && typeof Notification !== "undefined") {
            await Notification.requestPermission().catch(() => {});
          }
        };

        const leadOptions = [
          [0, "El mismo día"],
          [1, "1 día antes"],
          [3, "3 días antes"],
          [7, "7 días antes"],
          [14, "14 días antes"],
          [30, "30 días antes"]
        ];

        return el("div", { class: "stack-sm", "data-settings-row-cat": "sonido" }, [
          el("div", { class: "toggle-row", style: { flexDirection: "column", alignItems: "stretch", gap: "8px" } }, [
            el("div", { class: "row-between", style: { gap: "10px", alignItems: "center" } }, [
              el("div", { style: { minWidth: "0", flex: "1 1 auto" } }, [
                el("div", { style: { fontWeight: "700" }, text: "💌 Mensaje diario personalizado" }),
                el("div", {
                  style: { fontSize: "0.8rem", color: "var(--text-muted)" },
                  text: cfg.dailyEnabled
                    ? `Programado a las ${formatReminderClockWeb(cfg.dailyHour, cfg.dailyMinute)}`
                    : "Desactivado"
                })
              ]),
              el("label", { class: "switch" }, [
                el("input", {
                  type: "checkbox",
                  checked: cfg.dailyEnabled,
                  "data-testid": "custom_daily_switch",
                  onchange: async (e) => {
                    const next = loadCustomRemindersWeb();
                    next.dailyEnabled = e.target.checked;
                    if (next.dailyEnabled) await ensureWebNotifPerm();
                    saveCustomRemindersWeb(next);
                    scheduleCustomRemindersWeb();
                    render();
                  }
                }),
                el("span", { class: "slider" })
              ])
            ]),
            dailyTimeInput,
            dailyTitleInput,
            dailyMsgInput,
            el("div", {
              style: { fontSize: "0.75rem", color: "var(--text-muted)" },
              text: "Variables: {nombre}, {dias}."
            }),
            el("div", { class: "row-gap" }, [
              el("button", {
                type: "button",
                class: "btn btn-soft",
                "data-testid": "custom_daily_test_button",
                text: "Probar",
                onclick: async () => {
                  await ensureWebNotifPerm();
                  const [h, m] = parseTimeVal(dailyTimeInput.value, cfg.dailyHour, cfg.dailyMinute);
                  const draft = { ...loadCustomRemindersWeb(), dailyHour: h, dailyMinute: m, dailyTitle: dailyTitleInput.value, dailyMessage: dailyMsgInput.value };
                  const p = buildDailyReminderPayloadWeb(draft);
                  await showCustomReminderNotificationWeb({ ...p, tag: "amor-daily-preview" });
                }
              }),
              el("button", {
                type: "button",
                class: "btn btn-primary",
                "data-testid": "custom_daily_save_button",
                text: "Guardar",
                onclick: () => {
                  const [h, m] = parseTimeVal(dailyTimeInput.value, cfg.dailyHour, cfg.dailyMinute);
                  const next = { ...loadCustomRemindersWeb(), dailyHour: h, dailyMinute: m, dailyTitle: dailyTitleInput.value.trim(), dailyMessage: dailyMsgInput.value.trim() };
                  saveCustomRemindersWeb(next);
                  scheduleCustomRemindersWeb();
                  showToast("Mensaje diario guardado.");
                  render();
                }
              })
            ])
          ]),

          el("div", { class: "toggle-row", style: { flexDirection: "column", alignItems: "stretch", gap: "8px" } }, [
            el("div", { class: "row-between", style: { gap: "10px", alignItems: "center" } }, [
              el("div", { style: { minWidth: "0", flex: "1 1 auto" } }, [
                el("div", { style: { fontWeight: "700" }, text: "💍 Recordatorio de aniversario" }),
                el("div", {
                  style: { fontSize: "0.8rem", color: "var(--text-muted)" },
                  text: !cfg.anniversaryEnabled
                    ? "Desactivado"
                    : annivInfo?.isToday
                      ? `¡Hoy es su aniversario #${annivInfo.upcomingYearNumber}! 🎉`
                      : annivInfo
                        ? `Faltan ${annivInfo.daysRemaining} días · Aviso a las ${formatReminderClockWeb(cfg.anniversaryHour, cfg.anniversaryMinute)}`
                        : `Aviso a las ${formatReminderClockWeb(cfg.anniversaryHour, cfg.anniversaryMinute)}`
                })
              ]),
              el("label", { class: "switch" }, [
                el("input", {
                  type: "checkbox",
                  checked: cfg.anniversaryEnabled,
                  "data-testid": "custom_anniversary_switch",
                  onchange: async (e) => {
                    const next = loadCustomRemindersWeb();
                    next.anniversaryEnabled = e.target.checked;
                    if (next.anniversaryEnabled) await ensureWebNotifPerm();
                    saveCustomRemindersWeb(next);
                    scheduleCustomRemindersWeb();
                    render();
                  }
                }),
                el("span", { class: "slider" })
              ])
            ]),
            el("div", { class: "chip-row" }, leadOptions.map(([days, label]) =>
              el("button", {
                type: "button",
                class: `chip ${cfg.anniversaryDaysBefore === days ? "active" : ""}`,
                "data-testid": `anniv_days_chip_${days}`,
                text: label,
                onclick: () => {
                  const next = { ...loadCustomRemindersWeb(), anniversaryDaysBefore: days };
                  saveCustomRemindersWeb(next);
                  scheduleCustomRemindersWeb();
                  render();
                }
              })
            )),
            annivTimeInput,
            annivMsgInput,
            el("div", {
              style: { fontSize: "0.75rem", color: "var(--text-muted)" },
              text: "Variables: {nombre}, {dias}, {faltan}, {años}."
            }),
            el("div", { class: "row-gap" }, [
              el("button", {
                type: "button",
                class: "btn btn-soft",
                "data-testid": "custom_anniversary_test_button",
                text: "Probar",
                onclick: async () => {
                  await ensureWebNotifPerm();
                  const [h, m] = parseTimeVal(annivTimeInput.value, cfg.anniversaryHour, cfg.anniversaryMinute);
                  const draft = { ...loadCustomRemindersWeb(), anniversaryHour: h, anniversaryMinute: m, anniversaryMessage: annivMsgInput.value };
                  const p = buildAnniversaryReminderPayloadWeb(draft, Date.now(), true);
                  if (p) await showCustomReminderNotificationWeb({ ...p, tag: "amor-anniv-preview" });
                }
              }),
              el("button", {
                type: "button",
                class: "btn btn-primary",
                "data-testid": "custom_anniversary_save_button",
                text: "Guardar",
                onclick: () => {
                  const [h, m] = parseTimeVal(annivTimeInput.value, cfg.anniversaryHour, cfg.anniversaryMinute);
                  const next = { ...loadCustomRemindersWeb(), anniversaryHour: h, anniversaryMinute: m, anniversaryMessage: annivMsgInput.value.trim() };
                  saveCustomRemindersWeb(next);
                  scheduleCustomRemindersWeb();
                  showToast("Recordatorio de aniversario guardado.");
                  render();
                }
              })
            ])
          ])
        ]);
      })(),

      el("div", { class: "toggle-row", "data-settings-row-cat": "app", style: { flexDirection: "column", alignItems: "stretch" } }, [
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
    el("section", { class: "card", "data-settings-cat": "conexion" }, [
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

    // Task 1: @usuario Pairing (exact Android compatibility)
    el("div", { class: "settings-pairing-wrap", "data-settings-cat": "perfil" }, [renderPairingCard()]),

    // Firebase Web Connection
    el("section", { class: "card stack-md", "data-settings-cat": "app" }, [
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

      // Web Firebase config editor (apiKey, authDomain, projectId, appId) saved locally if not injected in build
      (() => {
        if (!state.firebaseCfgDraft) {
          const base = state.firebaseConfig || DEFAULT_FIREBASE_CONFIG;
          state.firebaseCfgDraft = {
            apiKey: base.apiKey || "",
            authDomain: base.authDomain || DEFAULT_FIREBASE_CONFIG.authDomain,
            projectId: base.projectId || DEFAULT_FIREBASE_CONFIG.projectId,
            appId: base.appId || ""
          };
        }
        const draft = state.firebaseCfgDraft;
        const makeField = (label, key, placeholder, type = "text") =>
          el("label", { class: "stack-xs", style: { display: "flex", flexDirection: "column", gap: "4px" } }, [
            el("span", { style: { fontSize: "0.78rem", fontWeight: "700", color: "var(--text-muted)" }, text: label }),
            el("input", {
              class: "input",
              type,
              autocomplete: "off",
              spellcheck: "false",
              placeholder,
              value: draft[key] || "",
              oninput: (e) => { draft[key] = e.target.value; }
            })
          ]);
        const isConfigured = state.firebaseSource !== "unconfigured" && state.firebaseSource !== "resolving";
        return el("details", {
          open: !isConfigured,
          style: { borderTop: "1px solid var(--border-soft, rgba(255,255,255,0.12))", paddingTop: "10px" }
        }, [
          el("summary", {
            style: { cursor: "pointer", fontWeight: "700", fontSize: "0.86rem", color: "var(--text-muted)" },
            text: state.lang === "en"
              ? "Configure Firebase Web keys (apiKey, authDomain, projectId, appId)"
              : "Configurar credenciales Firebase Web (apiKey, authDomain, projectId, appId)"
          }),
          el("div", { class: "stack-sm", style: { marginTop: "10px" } }, [
            makeField(t(state.lang, "settingsApiKey"), "apiKey", "AIzaSy..."),
            makeField("Auth Domain", "authDomain", "gen-lang-client-0587162846.firebaseapp.com"),
            makeField("Project ID", "projectId", "gen-lang-client-0587162846"),
            makeField(t(state.lang, "settingsAppId"), "appId", "1:276942397016:web:..."),
            el("div", { class: "row-gap", style: { flexWrap: "wrap" } }, [
              el("button", {
                type: "button",
                class: "btn btn-primary btn-sm",
                text: t(state.lang, "settingsSaveCfg"),
                onclick: async () => {
                  const candidate = {
                    ...DEFAULT_FIREBASE_CONFIG,
                    ...state.firebaseConfig,
                    apiKey: draft.apiKey,
                    authDomain: draft.authDomain,
                    projectId: draft.projectId,
                    appId: draft.appId
                  };
                  if (!isValidFirebaseConfig(candidate)) {
                    showToast(t(state.lang, "toastErrInvalidCfg"));
                    return;
                  }
                  try {
                    const saved = saveFirebaseOverride(candidate);
                    state.firebaseCfgDraft = {
                      apiKey: saved.apiKey,
                      authDomain: saved.authDomain,
                      projectId: saved.projectId,
                      appId: saved.appId
                    };
                    state.authResolved = false;
                    state.firebaseSource = "resolving";
                    render();
                    await initFirebaseIfConfigured();
                    showToast(t(state.lang, "toastSaved"));
                  } catch {
                    showToast(t(state.lang, "toastErrInvalidCfg"));
                  }
                }
              }),
              state.firebaseSource === "local_override" ? el("button", {
                type: "button",
                class: "btn btn-ghost btn-sm",
                text: t(state.lang, "settingsClearCfg"),
                onclick: async () => {
                  clearFirebaseOverride();
                  state.firebaseCfgDraft = null;
                  state.authResolved = false;
                  state.firebaseSource = "resolving";
                  render();
                  await initFirebaseIfConfigured();
                }
              }) : null
            ].filter(Boolean))
          ])
        ]);
      })(),

      // Diagnostic Status Panel
      (() => {
        const displayCoupleId = normalizeCoupleId(state.profile?.coupleId || "");
        const memberCount = Array.isArray(state.couple?.memberUids) ? state.couple.memberUids.length : 0;
        const roomStatusText = !displayCoupleId
          ? t(state.lang, "diagMissing")
          : state.coupleSyncConfirmed
            ? `Sincronizada (${memberCount}/2 miembros)`
            : state.syncError
              ? `Error (${state.syncError.code})`
              : "Sin confirmar";
        const lastSyncText = state.lastSyncAtMs
          ? new Date(state.lastSyncAtMs).toLocaleTimeString(state.lang, { hour: "2-digit", minute: "2-digit", second: "2-digit" })
          : "—";
        const lastErrText = state.syncError
          ? `${state.syncError.code}: ${state.syncError.message}`
          : state.coupleSyncConfirmed
            ? t(state.lang, "diagNone")
            : "Sin confirmar";
        return el("div", { class: "diag-list" }, [
          el("div", { style: { fontWeight: "800", color: "var(--gold-soft)", marginBottom: "2px" }, text: t(state.lang, "diagTitle") }),
          el("div", { class: "diag-item" }, [el("span", { class: "k", text: t(state.lang, "diagFirebaseCfg") }), el("strong", { text: state.firebaseSource === "unconfigured" ? t(state.lang, "diagMissing") : `${t(state.lang, "diagReady")} (${state.firebaseSource})` })]),
          el("div", { class: "diag-item" }, [el("span", { class: "k", text: t(state.lang, "diagAuthUser") }), el("strong", { text: state.user ? `${state.user.email || state.user.uid} (${state.user.uid.slice(0, 6)}…)` : t(state.lang, "diagNoSession") })]),
          el("div", { class: "diag-item" }, [el("span", { class: "k", text: t(state.lang, "diagCoupleId") }), el("strong", { text: displayCoupleId || t(state.lang, "diagMissing") })]),
          el("div", { class: "diag-item" }, [el("span", { class: "k", text: "Sala Firestore" }), el("strong", { text: roomStatusText })]),
          el("div", { class: "diag-item" }, [el("span", { class: "k", text: "Última sincronización" }), el("strong", { text: lastSyncText })]),
          el("div", { class: "diag-item" }, [el("span", { class: "k", text: t(state.lang, "diagLastError") }), el("strong", { style: state.syncError ? { color: "#b3264e" } : {}, text: lastErrText })])
        ]);
      })(),

      el("div", { class: "row-gap" }, [
        el("button", { type: "button", class: "btn btn-ghost btn-sm", text: t(state.lang, "diagRetryBtn"), onclick: retrySync }),
        el("button", {
          type: "button",
          class: "btn btn-ghost btn-sm",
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
    el("section", { class: "card", "data-settings-cat": "conexion", style: { borderColor: "rgba(169, 214, 229, 0.28)" } }, [
      el("h3", { class: "card-title", text: `⌚ ${t(state.lang, "settingsNativeOnlyTitle")}` }),
      el("p", { class: "card-subtitle", style: { marginTop: "6px" }, text: t(state.lang, "settingsNativeOnlyBody") })
    ])
  ]);
}

// ---------------------------------------------------------------------------
// Modals (Send Gift, Open Gift with Animation, New/View Capsule)
// ---------------------------------------------------------------------------
function openModal(type, payload = null) {
  state.modal = { type, payload };
  renderModal();
}

function closeModal() {
  if (state.modal?.type === "varka_widget") {
    stopVarkaSpeech();
  }
  state.modal = null;
  document.body.classList.remove("modal-open");
  document.getElementById("modal-root").replaceChildren();
}

function buildVarkaWidgetModal() {
  const isEn = state.lang === "en";
  return el("div", {
    class: "modal-panel varka-modal-panel",
    role: "dialog",
    "aria-modal": "true",
    "aria-label": isEn ? "Varka" : "Varka",
    "data-testid": "varka_modal_panel"
  }, [
    el("div", { class: "modal-header" }, [
      el("h2", { class: "modal-title", text: isEn ? "✨ Varka" : "✨ Varka" }),
      el("button", {
        type: "button",
        class: "icon-close",
        "aria-label": isEn ? "Close Varka" : "Cerrar Varka",
        "data-testid": "varka_modal_close_btn",
        text: "✕",
        onclick: closeModal
      })
    ]),
    renderVarkaWidgetCard({ inModal: true })
  ]);
}

function buildEditChatMsgModal(payload) {
  const isEn = state.lang === "en";
  let draft = String(payload?.initialText || "");
  const ta = el("textarea", {
    id: "edit-chat-msg-input",
    class: "input couple-textarea",
    maxlength: 4000,
    text: draft,
    oninput: (e) => { draft = e.target.value; }
  });
  return el("div", { class: "modal-panel card" }, [
    el("h3", { class: "card-title", text: isEn ? "Edit message" : "Editar mensaje" }),
    ta,
    el("div", { class: "row-gap", style: { justifyContent: "flex-end", marginTop: "12px" } }, [
      el("button", { type: "button", class: "btn btn-soft", text: isEn ? "Cancel" : "Cancelar", onclick: closeModal }),
      el("button", {
        type: "button",
        class: "btn btn-primary",
        "data-testid": "confirm_edit_chat_msg_btn",
        text: isEn ? "Save" : "Guardar",
        onclick: async () => {
          const next = draft.trim();
          if (!next) return;
          closeModal();
          await editChatMessage(payload.msg, next);
        }
      })
    ])
  ]);
}

function buildDeleteChatMsgModal(payload) {
  const isEn = state.lang === "en";
  return el("div", { class: "modal-panel card" }, [
    el("h3", { class: "card-title", text: isEn ? "Delete message" : "Borrar mensaje" }),
    el("p", {
      class: "card-subtitle",
      text: isEn
        ? "This message will be deleted for you and your partner. This cannot be undone."
        : "Este mensaje se eliminará para ti y tu pareja. Esta acción no se puede deshacer."
    }),
    el("div", { class: "row-gap", style: { justifyContent: "flex-end", marginTop: "12px" } }, [
      el("button", { type: "button", class: "btn btn-soft", text: isEn ? "Cancel" : "Cancelar", onclick: closeModal }),
      el("button", {
        type: "button",
        class: "btn btn-danger",
        "data-testid": "confirm_delete_chat_msg_btn",
        text: isEn ? "Delete" : "Borrar",
        onclick: async () => {
          closeModal();
          await deleteChatMessage(payload.msg);
        }
      })
    ])
  ]);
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
  else if (state.modal.type === "letter_picker") panel = buildLetterPickerModal();
  else if (state.modal.type === "varka_widget") panel = buildVarkaWidgetModal();
  else if (state.modal.type === "weekly_recap") {
    panel = buildWeeklyRecapModal({
      el,
      lang: state.lang,
      recap: state.modal.payload,
      myName: state.user?.displayName?.split(" ")[0] || state.profile?.boyfriendName || (state.lang === "en" ? "You" : "Tú"),
      partnerName: getChatPartnerName(),
      onOpenCapsules: () => setTab("moments"),
      onClose: closeModal,
      playSound
    });
  } else if (state.modal.type === "add_karaoke") {
    panel = buildAddKaraokeModal({
      el,
      lang: state.lang,
      onSave: async (title, playlist, body, mediaUrl) => {
        await saveGameMemory({ memoryType: "karaoke", title, body, category: playlist, emoji: "🎤", mediaUrl });
      },
      onClose: closeModal,
      playSound
    });
  } else if (state.modal.type === "add_fitness") {
    panel = buildAddFitnessModal({
      el,
      lang: state.lang,
      onSave: async (title, mins, desc) => {
        await saveGameMemory({ memoryType: "fitness", title, body: desc, category: "custom", emoji: "🏋️", eventTimestamp: mins });
        state.games.fitnessTotalSec = mins * 60;
        state.games.fitnessRemSec = mins * 60;
        state.games.fitnessRunning = false;
      },
      onClose: closeModal,
      playSound
    });
  } else if (state.modal.type === "edit_chat_msg") {
    panel = buildEditChatMsgModal(state.modal.payload);
  } else if (state.modal.type === "delete_chat_msg") {
    panel = buildDeleteChatMsgModal(state.modal.payload);
  } else if (state.modal.type === "easter_egg") {
    panel = buildEasterEggModal();
  } else if (state.modal.type === "custom" && typeof state.modal.render === "function") {
    panel = state.modal.render();
  }
  else return closeModal();

  const backdrop = el("div", {
    class: "modal-backdrop",
    onclick: (e) => { if (e.target === backdrop) closeModal(); }
  }, [panel]);

  root.replaceChildren(backdrop);
}

// ---------------------------------------------------------------------------
// Discreet Optional Easter Egg (v9.5 — local-only, zero Firebase impact)
// ---------------------------------------------------------------------------
const EASTER_EGG_STORAGE_KEY = "amordiario_easter_egg_v1";
const EASTER_EGG_DEFAULT_KEYWORD = "tiramisu";
const EASTER_EGG_COOLDOWN_MS = 8000;
const EASTER_EGG_SECRET_TAPS = 7;
const EASTER_EGG_TAP_RESET_MS = 2200;

let _easterEggTapCount = 0;
let _easterEggLastTapMs = 0;
let _easterEggLastEffectMs = 0;

function loadEasterEggPrefs() {
  try {
    const raw = localStorage.getItem(EASTER_EGG_STORAGE_KEY);
    if (!raw) return { enabled: false, keyword: EASTER_EGG_DEFAULT_KEYWORD };
    const parsed = JSON.parse(raw);
    const kw = String(parsed?.keyword || EASTER_EGG_DEFAULT_KEYWORD).trim().slice(0, 32) || EASTER_EGG_DEFAULT_KEYWORD;
    return { enabled: Boolean(parsed?.enabled), keyword: kw };
  } catch {
    return { enabled: false, keyword: EASTER_EGG_DEFAULT_KEYWORD };
  }
}

function saveEasterEggPrefs(prefs) {
  const safe = {
    enabled: Boolean(prefs?.enabled),
    keyword: String(prefs?.keyword || EASTER_EGG_DEFAULT_KEYWORD).trim().slice(0, 32) || EASTER_EGG_DEFAULT_KEYWORD
  };
  try {
    localStorage.setItem(EASTER_EGG_STORAGE_KEY, JSON.stringify(safe));
  } catch {
    // ignore storage quota errors
  }
  return safe;
}

function normalizeEasterEggText(raw) {
  return String(raw || "")
    .trim()
    .toLowerCase()
    .normalize("NFD")
    .replace(/[\u0300-\u036f]/g, "");
}

function isWebReducedMotion() {
  try {
    return Boolean(window.matchMedia && window.matchMedia("(prefers-reduced-motion: reduce)").matches);
  } catch {
    return false;
  }
}

function openEasterEggSecretModal() {
  playSound("CHIP_SELECT");
  showToast("Encontraste un rincón secreto ✨");
  openModal("easter_egg");
}

function registerEasterEggVersionTap() {
  const now = Date.now();
  _easterEggTapCount = (now - _easterEggLastTapMs > EASTER_EGG_TAP_RESET_MS) ? 1 : (_easterEggTapCount + 1);
  _easterEggLastTapMs = now;
  if (_easterEggTapCount >= EASTER_EGG_SECRET_TAPS) {
    _easterEggTapCount = 0;
    openEasterEggSecretModal();
  }
}

function maybeTriggerEasterEggChatEffect(messageText) {
  const prefs = loadEasterEggPrefs();
  if (!prefs.enabled) return;
  const kw = normalizeEasterEggText(prefs.keyword);
  if (kw.length < 2) return;
  if (!normalizeEasterEggText(messageText).includes(kw)) return;

  const now = Date.now();
  if (now - _easterEggLastEffectMs < EASTER_EGG_COOLDOWN_MS) return;
  _easterEggLastEffectMs = now;

  if (isWebReducedMotion() || !isAnimationsEnabled()) {
    showToast("✨ Un guiño secreto entre ustedes");
    return;
  }

  const layer = document.createElement("div");
  layer.className = "easter-egg-layer";
  layer.setAttribute("aria-hidden", "true");
  const count = 14;
  for (let i = 0; i < count; i++) {
    const dot = document.createElement("span");
    dot.className = `easter-egg-sparkle tone-${i % 3}`;
    dot.style.left = `${14 + Math.random() * 72}%`;
    dot.style.bottom = `${14 + Math.random() * 24}%`;
    dot.style.setProperty("--ee-drift", `${(Math.random() - 0.5) * 90}px`);
    dot.style.setProperty("--ee-rise", `${140 + Math.random() * 170}px`);
    dot.style.setProperty("--ee-delay", `${(i % 5) * 55}ms`);
    dot.style.setProperty("--ee-size", `${7 + Math.random() * 6}px`);
    dot.textContent = i % 3 === 0 ? "✦" : "·";
    layer.appendChild(dot);
  }
  document.body.appendChild(layer);
  setTimeout(() => { layer.remove(); }, 1650);
}

function buildEasterEggModal() {
  const current = loadEasterEggPrefs();
  let draftEnabled = current.enabled;
  const kwInput = el("input", {
    type: "text",
    class: "input",
    maxlength: 32,
    value: current.keyword,
    placeholder: EASTER_EGG_DEFAULT_KEYWORD,
    "data-testid": "easter_egg_keyword_input"
  });
  const toggleEl = el("input", {
    type: "checkbox",
    checked: draftEnabled,
    "data-testid": "easter_egg_toggle_switch",
    onchange: (e) => { draftEnabled = Boolean(e.target.checked); }
  });
  return el("div", {
    class: "modal-panel stack-md",
    role: "dialog",
    "aria-modal": "true",
    "aria-label": "Rincón secreto 9.5"
  }, [
    el("div", { class: "stack-xs" }, [
      el("h3", { class: "card-title", text: "✨ Rincón secreto · 9.5" }),
      el("p", {
        class: "card-subtitle",
        text: "“Las pequeñas chispas que solo ustedes entienden también iluminan este lugar.”"
      })
    ]),
    el("div", { class: "toggle-row" }, [
      el("div", {}, [
        el("div", { style: { fontWeight: "700" }, text: "Micro-animación secreta" }),
        el("div", { style: { fontSize: "0.8rem", color: "var(--text-muted)" }, text: "Se activa al enviar tu palabra clave en el chat." })
      ]),
      el("label", { class: "switch" }, [toggleEl, el("span", { class: "slider" })])
    ]),
    el("label", { class: "stack-xs", style: { display: "flex", flexDirection: "column", gap: "6px" } }, [
      el("span", { style: { fontSize: "0.8rem", fontWeight: "700", color: "var(--text-muted)" }, text: "Palabra clave del chat" }),
      kwInput
    ]),
    el("div", { style: { fontSize: "0.75rem", color: "var(--text-muted)" }, text: "Cooldown de 8 s · Respeta movimiento reducido." }),
    el("div", { class: "row-gap", style: { justifyContent: "flex-end" } }, [
      el("button", { type: "button", class: "btn btn-ghost btn-sm", "data-testid": "easter_egg_close_button", text: "Cerrar", onclick: closeModal }),
      el("button", {
        type: "button",
        class: "btn btn-primary btn-sm",
        "data-testid": "easter_egg_save_button",
        text: "Guardar",
        onclick: () => {
          saveEasterEggPrefs({ enabled: draftEnabled, keyword: kwInput.value });
          showToast(draftEnabled ? "Chispa secreta activada ✨" : "Chispa secreta guardada");
          closeModal();
        }
      })
    ])
  ]);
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
    ["-88px", "-64px", "✨"], ["86px", "-72px", "⭐"], ["-104px", "8px", "💞"],
    ["104px", "10px", "✨"], ["-48px", "-92px", "💛"], ["52px", "-90px", "💖"]
  ].map(([dx, dy, sym]) => el("span", { class: "sparkle", style: { "--dx": dx, "--dy": dy }, text: sym }));

  stage.appendChild(el("div", { class: "light-burst" }));
  sparkles.forEach((s) => stage.appendChild(s));
  stage.appendChild(boxEl);

  const triggerUnwrap = async () => {
    if (!unlocked || state.giftAnimPhase === "shaking") return;
    playSound("SPIN");
    state.giftAnimPhase = "shaking";
    renderModal();
    await new Promise((r) => setTimeout(r, isAnimationsEnabled() ? 620 : 120));
    state.giftAnimPhase = "revealed";
    playSound("SUCCESS");
    triggerHeartPulse();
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
          const rawVal = String(dateInput.value || "").trim();
          const dtMatch = /^(\d{4})-(\d{2})-(\d{2})T(\d{2}):(\d{2})/.exec(rawVal);
          const dMatch = /^(\d{4})-(\d{2})-(\d{2})$/.exec(rawVal);
          const ts = dtMatch
            ? new Date(Number(dtMatch[1]), Number(dtMatch[2]) - 1, Number(dtMatch[3]), Number(dtMatch[4]), Number(dtMatch[5]), 0, 0).getTime()
            : dMatch
              ? new Date(Number(dMatch[1]), Number(dMatch[2]) - 1, Number(dMatch[3]), 12, 0, 0, 0).getTime()
              : NaN;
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

function buildLetterPickerModal() {
  const isEn = state.lang === "en";
  const partnerName = getChatPartnerName();
  const myName = state.user?.displayName || state.profile?.boyfriendName || (isEn ? "You" : "Tú");
  return el("div", { class: "modal-panel stack-md", role: "dialog", "aria-modal": "true" }, [
    el("div", { class: "modal-header", style: { marginBottom: "0" } }, [
      el("h3", { class: "modal-title", text: isEn ? "Pick a Letter to Send 💌" : "Elige una Carta para Enviar 💌" }),
      el("button", { type: "button", class: "icon-close", "aria-label": isEn ? "Close" : "Cerrar", text: "✕", onclick: closeModal })
    ]),
    el("div", { class: "chat-letter-list" }, LOVE_LETTERS_CATALOG.map((item) => {
      const body = formatLoveText(item.text, partnerName, myName);
      return el("button", {
        type: "button",
        class: "chat-letter-item",
        onclick: async () => {
          closeModal();
          await sendChatMessage({
            text: `[CARTA_ROMANTICA]: ${item.emoji} ${item.title}\n\n${body}`,
            stickerEmoji: item.emoji,
            msgType: "letter"
          });
        }
      }, [
        el("div", { class: "chat-letter-item-title", text: `${item.emoji} ${item.title}` }),
        el("div", { class: "chat-letter-item-body", text: body })
      ]);
    }))
  ]);
}

// ---------------------------------------------------------------------------
// Main Render
// ---------------------------------------------------------------------------
function syncSnowState() {
  snowController.sync(false);
}

function syncSeasonalState() {
  seasonalController.sync(false);
}

let _renderRafId = 0;
function scheduleRender() {
  if (_renderRafId) return;
  _renderRafId = requestAnimationFrame(() => {
    _renderRafId = 0;
    render();
  });
}

function render() {
  const activeEl = document.activeElement;
  const preserveIds = new Set([
    "pair-username-input", "pair-displayname-input", "pair-search-input",
    "home-mood-note-input", "chat-message-input",
    "couple-pet-name-input", "couple-recipe-title", "couple-recipe-ingredients",
    "couple-recipe-notes", "couple-wish-title", "couple-wish-details",
    "couple-noteit-title", "couple-whisper-title", "couple-capsule-title",
    "couple-capsule-body", "couple-jar-title", "couple-jar-body",
    "couple-story-title", "couple-story-body", "couple-sleep-note"
  ]);
  const focusId = activeEl && preserveIds.has(activeEl.id) ? activeEl.id : null;
  const selStart = focusId && typeof activeEl.selectionStart === "number" ? activeEl.selectionStart : null;
  const selEnd = focusId && typeof activeEl.selectionEnd === "number" ? activeEl.selectionEnd : null;

  renderSidebar();
  renderTopbar();
  renderSyncBanner();
  renderBottomNav();

  const root = document.getElementById("view-root");
  if (state.tab === "tree") state.tab = "home";
  let view;
  if (state.tab === "moments") view = renderMomentsView();
  else if (state.tab === "games") view = renderGamesViewWrapper();
  else if (state.tab === "couple") view = renderCoupleViewWrapper();
  else if (state.tab === "chat") view = renderChatView();
  else if (state.tab === "settings") view = renderSettingsView();
  else view = renderHomeView();

  if (_tabTransition.dir !== "none" && isAnimationsEnabled() && view?.classList) {
    const elapsed = Math.max(0, performance.now() - _tabTransition.startedAt);
    if (elapsed < 260) {
      view.classList.add("is-tab-entering", `is-tab-${_tabTransition.dir}`);
      if (elapsed > 8) {
        view.style.animationDelay = `-${Math.round(elapsed)}ms`;
      }
    } else {
      _tabTransition.dir = "none";
    }
  }
  root.replaceChildren(view);
  if (focusId) {
    const nextEl = document.getElementById(focusId);
    if (nextEl) {
      nextEl.focus({ preventScroll: true });
      if (selStart !== null && selEnd !== null && nextEl.setSelectionRange) {
        try { nextEl.setSelectionRange(selStart, selEnd); } catch { /* ignore */ }
      }
    }
  }
  syncSnowState();
  syncSeasonalState();
  ensureChatPresenceTimer();
  renderScreenInvasionOverlay();
}

// ---------------------------------------------------------------------------
// Boot
// ---------------------------------------------------------------------------
document.documentElement.lang = state.lang;
applyThemeToDocument(state.themePrefs);
syncAnimationDataset();
installAudioUnlock();
window.addEventListener("pagehide", stopAllAudio);
ambientBg.start();
runEntrySplash(state.themePrefs.themePreset, "v9.5");
playSound("WELCOME");
render();

recordLocalActivityPingWeb(Date.now());
scheduleNextWindDownCheckWeb();
scheduleCustomRemindersWeb();

window.addEventListener("online", () => {
  state.online = true;
  recordLocalActivityPingWeb(Date.now());
  updateMyPresence({ onlineNow: true, lastActiveAtMillis: Date.now() });
  flushChatOutboxQueue();
  runWindDownCheckWeb().catch(() => scheduleNextWindDownCheckWeb());
  runCustomRemindersCheckWeb().catch(() => scheduleCustomRemindersWeb());
  render();
});
window.addEventListener("offline", () => { state.online = false; render(); });
window.addEventListener("focus", () => {
  recordLocalActivityPingWeb(Date.now());
  runWindDownCheckWeb().catch(() => scheduleNextWindDownCheckWeb());
  runCustomRemindersCheckWeb().catch(() => scheduleCustomRemindersWeb());
});
document.addEventListener("visibilitychange", () => {
  if (document.hidden) {
    recordLocalActivityPingWeb(Date.now());
    setTypingActive(false);
    stopVarkaSpeech();
    voicePlayer.stop();
    ambientBg.update();
    syncSeasonalState();
    renderScreenInvasionOverlay();
    updateMyPresence({ onlineNow: false, lastActiveAtMillis: Date.now(), typingUntilMillis: 0 });
  } else {
    recordLocalActivityPingWeb(Date.now());
    ambientBg.update();
    syncSeasonalState();
    renderScreenInvasionOverlay();
    updateMyPresence({ onlineNow: true, lastActiveAtMillis: Date.now() });
    runWindDownCheckWeb().catch(() => scheduleNextWindDownCheckWeb());
    runCustomRemindersCheckWeb().catch(() => scheduleCustomRemindersWeb());
    if (state.tab === "chat") markLatestPartnerMessagesRead();
  }
});
window.addEventListener("pagehide", () => {
  recordLocalActivityPingWeb(Date.now());
  setTypingActive(false);
  stopVarkaSpeech();
  voiceRecorder.stopSilently();
  voicePlayer.stop();
  updateMyPresence({ onlineNow: false, lastActiveAtMillis: Date.now(), typingUntilMillis: 0 });
});
window.addEventListener("beforeinstallprompt", (e) => {
  e.preventDefault();
  state.installPromptEvent = e;
  if (state.tab === "settings") render();
});

// Keep countdowns fresh every 30s without disrupting hidden tabs or focused inputs
setInterval(() => {
  if (document.hidden) return;
  const storedWd = loadWindDownStateWeb();
  if (state.prefs?.nightReminderEnabled && storedWd.scheduledForMillis > 0 && Date.now() >= storedWd.scheduledForMillis) {
    runWindDownCheckWeb().catch(() => scheduleNextWindDownCheckWeb());
  }
  if (!state.modal && (state.tab === "tree" || state.tab === "home") && !["INPUT", "TEXTAREA"].includes(document.activeElement?.tagName || "")) {
    render();
  }
}, 30000);

if ("serviceWorker" in navigator) {
  window.addEventListener("load", () => {
    navigator.serviceWorker.register("./sw.js", { updateViaCache: "none" })
      .then((reg) => reg.update().catch(() => {}))
      .catch(() => {});
  });
}

let _baseViewportHeight = window.innerHeight || 0;
let _lastOrientation = window.innerWidth > window.innerHeight ? "land" : "port";
function syncVisualViewportForKeyboard() {
  const vv = window.visualViewport;
  const h = vv ? Math.round(vv.height) : window.innerHeight;
  const offsetTop = vv ? Math.max(0, Math.round(vv.offsetTop)) : 0;
  const orientNow = window.innerWidth > window.innerHeight ? "land" : "port";
  if (orientNow !== _lastOrientation) {
    _lastOrientation = orientNow;
    _baseViewportHeight = h;
  }
  if (h > 0) {
    document.documentElement.style.setProperty("--vv-height", `${h}px`);
  }
  document.documentElement.style.setProperty("--vv-offset-top", `${offsetTop}px`);
  const active = document.activeElement;
  const isTextInputFocused = Boolean(active && (active.tagName === "INPUT" || active.tagName === "TEXTAREA"));
  if (!isTextInputFocused && h > _baseViewportHeight) {
    _baseViewportHeight = h;
  }
  const shrunk = (_baseViewportHeight - h) > 120;
  const kbOpen = Boolean(isTextInputFocused && (shrunk || (state.tab === "chat" && window.innerWidth < 920)));
  document.body.classList.toggle("keyboard-open", kbOpen);
  if (kbOpen && state.tab === "chat") {
    const list = document.querySelector(".chat-card-full .chat-messages");
    if (list) list.scrollTop = list.scrollHeight;
    if (active && typeof active.scrollIntoView === "function") {
      try {
        active.scrollIntoView({ block: "nearest", inline: "nearest" });
      } catch {}
    }
  }
}
let _vvRafId = 0;
function scheduleSyncVisualViewport() {
  if (_vvRafId) return;
  _vvRafId = requestAnimationFrame(() => {
    _vvRafId = 0;
    syncVisualViewportForKeyboard();
  });
}
if (window.visualViewport) {
  window.visualViewport.addEventListener("resize", scheduleSyncVisualViewport);
  window.visualViewport.addEventListener("scroll", scheduleSyncVisualViewport);
}
window.addEventListener("resize", syncVisualViewportForKeyboard);
window.addEventListener("orientationchange", () => setTimeout(syncVisualViewportForKeyboard, 180));
document.addEventListener("focusout", () => setTimeout(syncVisualViewportForKeyboard, 120));
syncVisualViewportForKeyboard();

initFirebaseIfConfigured();
