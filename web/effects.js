// Exact mirror of Android com.example.amordiario sounds & animations:
// - util/SoundManager.kt (all 24 real res/raw/sfx_*.wav files + default volumes + queueing)
// - ui/components/RomanticBackground.kt (12s drifting orbs + theme-specific canvas art)
// - ui/components/FloatingHeartsEffect.kt (3 staggered expanding radial pulse waves)
// - ui/components/AmorEntrySplashOverlay.kt (animated entry splash overlay)
// - data/LovePreferences.kt keys: sound_enabled, sound_muted, bg_animations_enabled

import { getThemePreset } from "./themes.js";

export const EFFECT_PREF_KEYS = {
  soundEnabled: "sound_enabled",
  soundMuted: "sound_muted",
  soundVolume: "sound_volume",
  christmasMusicEnabled: "christmas_music_enabled",
  bgAnimationsEnabled: "bg_animations_enabled"
};

// Unified, soft AppSoundEffect levels matching Android SoundManager.kt
export const SOUND_EFFECTS = {
  WELCOME: { src: "./sounds/sfx_welcome.wav", volume: 0.72 },
  TAP: { src: "./sounds/sfx_tap.wav", volume: 0.46 },
  NAV_TAB: { src: "./sounds/sfx_nav.wav", volume: 0.48 },
  SWITCH_TOGGLE: { src: "./sounds/sfx_switch.wav", volume: 0.50 },
  CHIP_SELECT: { src: "./sounds/sfx_chip.wav", volume: 0.46 },
  CARD_OPEN: { src: "./sounds/sfx_card.wav", volume: 0.48 },
  FLIP: { src: "./sounds/sfx_flip.wav", volume: 0.56 },
  SPIN: { src: "./sounds/sfx_spin.wav", volume: 0.56 },
  SUCCESS: { src: "./sounds/sfx_success.wav", volume: 0.66 },
  ERROR: { src: "./sounds/sfx_error.wav", volume: 0.60 },
  ALERT: { src: "./sounds/sfx_alert.wav", volume: 0.64 },
  KISS: { src: "./sounds/sfx_kiss.wav", volume: 0.62 },
  MSG_SENT: { src: "./sounds/sfx_msg_sent.wav", volume: 0.54 },
  MSG_RECEIVED: { src: "./sounds/sfx_msg_recv.wav", volume: 0.62 },
  WHISPER: { src: "./sounds/sfx_whisper.wav", volume: 0.52 },
  HEARTBEAT: { src: "./sounds/sfx_heartbeat.wav", volume: 0.68 },
  HANDLE_SAVED: { src: "./sounds/sfx_handle_saved.wav", volume: 0.66 },
  COPY_LINK: { src: "./sounds/sfx_copy_link.wav", volume: 0.56 },
  OPEN_LINK: { src: "./sounds/sfx_open_link.wav", volume: 0.64 },
  FRIEND_ACCEPT: { src: "./sounds/sfx_friend_accept.wav", volume: 0.66 },
  FRIEND_REJECT: { src: "./sounds/sfx_friend_reject.wav", volume: 0.54 },
  AI_START: { src: "./sounds/sfx_ai_start.wav", volume: 0.54 },
  AI_READY: { src: "./sounds/sfx_ai_ready.wav", volume: 0.66 },
  SLEEP_LOG: { src: "./sounds/sfx_sleep_log.wav", volume: 0.62 },
  CHAT_REACTION: { src: "./sounds/sfx_chip.wav", volume: 0.50 },
  LETTER_SENT: { src: "./sounds/sfx_open_link.wav", volume: 0.62 },
  LETTER_RECEIVED: { src: "./sounds/sfx_ai_ready.wav", volume: 0.66 }
};

function readBoolPref(key, fallback) {
  try {
    const raw = localStorage.getItem(key);
    if (raw === "true") return true;
    if (raw === "false") return false;
  } catch {
    // ignore storage restrictions
  }
  return fallback;
}

function writeBoolPref(key, value) {
  try {
    localStorage.setItem(key, value ? "true" : "false");
  } catch {
    // ignore storage restrictions
  }
}

let soundEnabled = (() => {
  const explicit = readBoolPref(EFFECT_PREF_KEYS.soundEnabled, null);
  if (explicit !== null) return explicit;
  return !readBoolPref(EFFECT_PREF_KEYS.soundMuted, false);
})();

let soundVolume = (() => {
  try {
    const raw = Number(localStorage.getItem(EFFECT_PREF_KEYS.soundVolume));
    if (Number.isFinite(raw)) return Math.min(1, Math.max(0, raw));
  } catch {
    // ignore
  }
  return 0.75;
})();

let christmasMusicEnabled = readBoolPref(EFFECT_PREF_KEYS.christmasMusicEnabled, false);

let animationsEnabled = readBoolPref(EFFECT_PREF_KEYS.bgAnimationsEnabled, true);

export function isSoundEnabled() {
  return soundEnabled;
}

export function setSoundEnabled(enabled) {
  soundEnabled = Boolean(enabled);
  writeBoolPref(EFFECT_PREF_KEYS.soundEnabled, soundEnabled);
  writeBoolPref(EFFECT_PREF_KEYS.soundMuted, !soundEnabled);
  if (!soundEnabled) {
    stopAllActiveSfx();
    pendingPlays.length = 0;
  }
  syncChristmasMusicState();
}

export function getSoundVolume() {
  return soundVolume;
}

export function setSoundVolume(vol) {
  const num = Number(vol);
  soundVolume = Number.isFinite(num) ? Math.min(1, Math.max(0, num)) : 0.75;
  try {
    localStorage.setItem(EFFECT_PREF_KEYS.soundVolume, String(soundVolume));
  } catch {
    // ignore
  }
  if (soundVolume <= 0.01) {
    stopAllActiveSfx();
    pendingPlays.length = 0;
  }
  if (musicGainNode && audioCtx) {
    try {
      musicGainNode.gain.setTargetAtTime(soundVolume * CHRISTMAS_MUSIC_GAIN, audioCtx.currentTime, 0.06);
    } catch {
      // ignore
    }
  }
  syncChristmasMusicState();
}

export function isChristmasMusicEnabled() {
  return christmasMusicEnabled;
}

export function setChristmasMusicEnabled(enabled) {
  christmasMusicEnabled = Boolean(enabled);
  writeBoolPref(EFFECT_PREF_KEYS.christmasMusicEnabled, christmasMusicEnabled);
  if (christmasMusicEnabled) {
    unlockAudioOnGesture();
  }
  syncChristmasMusicState();
}

export function isAnimationsEnabled() {
  return animationsEnabled;
}

export function setAnimationsEnabled(enabled) {
  animationsEnabled = Boolean(enabled);
  writeBoolPref(EFFECT_PREF_KEYS.bgAnimationsEnabled, animationsEnabled);
  syncAnimationDataset();
  ambientBg.update();
}

export function syncAnimationDataset() {
  const root = document.documentElement;
  const quiet = root.dataset.themeQuiet === "true";
  const active = animationsEnabled && !quiet;
  root.dataset.animations = animationsEnabled ? "on" : "off";
  root.dataset.ambientAnimations = active ? "on" : "off";
}

// ---------------------------------------------------------------------------
// SoundManager (Web Audio API + iPhone Safari first-gesture unlock + queueing)
// ---------------------------------------------------------------------------
let audioCtx = null;
let audioUnlocked = false;
let preloadStarted = false;
const decodedBuffers = new Map();
const loadingPromises = new Map();
const failedSoundKeys = new Set();
const pendingPlays = [];
const activeSources = new Set();
const lastPlayAtMs = new Map();
const variantCounters = new Map();
const PENDING_TTL_MS = 4500;
const PENDING_MAX = 16;
const SFX_CACHE_VER = "9.4.0";

function prefersReducedMotion() {
  try {
    return Boolean(window.matchMedia && window.matchMedia("(prefers-reduced-motion: reduce)").matches);
  } catch {
    return false;
  }
}

function playFallbackTone(effectKey, volumeMultiplier = 1, modulation = null) {
  if (!soundEnabled || soundVolume <= 0.01) return false;
  const ctx = getAudioContext();
  if (!ctx || ctx.state !== "running") return false;
  const spec = SOUND_EFFECTS[effectKey];
  if (!spec) return false;
  try {
    const baseFreqs = {
      NAV_TAB: 460, TAP: 420, CHIP_SELECT: 560, MSG_SENT: 620, MSG_RECEIVED: 520,
      HEARTBEAT: 190, KISS: 660, SUCCESS: 740, ERROR: 240, ALERT: 330,
      WELCOME: 587, CHAT_REACTION: 680, LETTER_SENT: 540, LETTER_RECEIVED: 600
    };
    const rate = modulation && Number.isFinite(modulation.rate) ? modulation.rate : 1;
    const freq = (baseFreqs[effectKey] || 480) * rate;
    const now = ctx.currentTime;
    const osc = ctx.createOscillator();
    const gain = ctx.createGain();
    osc.type = effectKey === "ERROR" || effectKey === "ALERT" ? "triangle" : "sine";
    osc.frequency.setValueAtTime(freq, now);
    const vol = Math.min(0.32, Math.max(0.02, spec.volume * volumeMultiplier * soundVolume * 0.45));
    gain.gain.setValueAtTime(0.0001, now);
    gain.gain.linearRampToValueAtTime(vol, now + 0.012);
    gain.gain.exponentialRampToValueAtTime(0.0001, now + 0.14);
    osc.connect(gain);
    gain.connect(ctx.destination);
    osc.start(now);
    osc.stop(now + 0.16);
    return true;
  } catch {
    return false;
  }
}

const TAB_SOUND_PROFILES = {
  home: { rate: 0.96, filterHz: 3400 },
  chat: { rate: 1.06, filterHz: 4600 },
  couple: { rate: 1.02, filterHz: 3900 },
  tree: { rate: 1.11, filterHz: 4900 },
  games: { rate: 1.15, filterHz: 5400 },
  map: { rate: 0.93, filterHz: 3200 },
  settings: { rate: 0.89, filterHz: 2900 }
};

const EFFECT_VARIATIONS = {
  NAV_TAB: { cooldownMs: 95, rates: [0.95, 1.02, 1.09], filters: [3200, 4000, 4800] },
  MSG_SENT: { cooldownMs: 75, rates: [0.97, 1.04, 1.10], filters: [3800, 4600, 5400] },
  MSG_RECEIVED: { cooldownMs: 90, rates: [0.95, 1.01, 1.08], filters: [3600, 4400, 5200] },
  CHAT_REACTION: { cooldownMs: 65, rates: [0.96, 1.06, 1.15], filters: [4200, 5200, 6200] },
  HEARTBEAT: { cooldownMs: 120, rates: [0.96, 1.03], filters: [2200, 2700] },
  LETTER_SENT: { cooldownMs: 120, rates: [0.96, 1.02], filters: [4000, 4800] },
  LETTER_RECEIVED: { cooldownMs: 140, rates: [0.95, 1.01], filters: [4200, 5000] },
  WHISPER: { cooldownMs: 110, rates: [0.96, 1.02, 1.07], filters: [2600, 3100, 3600] },
  CHIP_SELECT: { cooldownMs: 55, rates: [0.97, 1.03, 1.09], filters: [4000, 4800, 5600] }
};

function resolveSoundModulation(effectKey, options = null) {
  const profile = EFFECT_VARIATIONS[effectKey];
  const explicitTab = options && typeof options.tabId === "string"
    ? TAB_SOUND_PROFILES[options.tabId.toLowerCase()]
    : null;
  if (explicitTab) {
    const step = (variantCounters.get(`tab_${options.tabId}`) || 0) % 3;
    variantCounters.set(`tab_${options.tabId}`, step + 1);
    const micro = step === 0 ? -0.015 : step === 1 ? 0 : 0.018;
    return {
      rate: Math.min(1.24, Math.max(0.84, explicitTab.rate + micro)),
      filterHz: explicitTab.filterHz,
      cooldownMs: profile?.cooldownMs || 95
    };
  }
  if (!profile) {
    return { rate: 1.0, filterHz: 0, cooldownMs: 0 };
  }
  const idx = (variantCounters.get(effectKey) || 0) % profile.rates.length;
  variantCounters.set(effectKey, idx + 1);
  return {
    rate: options?.rate || profile.rates[idx],
    filterHz: options?.filterHz || profile.filters[idx] || 0,
    cooldownMs: profile.cooldownMs || 0
  };
}

function stopAllActiveSfx() {
  for (const src of activeSources) {
    try {
      src.stop(0);
    } catch {
      // already ended
    }
    try {
      src.disconnect();
    } catch {
      // ignore
    }
  }
  activeSources.clear();
}

function getAudioContext() {
  if (audioCtx) return audioCtx;
  const Ctor = window.AudioContext || window.webkitAudioContext;
  if (!Ctor) return null;
  try {
    audioCtx = new Ctor();
  } catch {
    audioCtx = null;
  }
  return audioCtx;
}

function loadBuffer(effectKey) {
  if (decodedBuffers.has(effectKey)) {
    return Promise.resolve(decodedBuffers.get(effectKey));
  }
  if (failedSoundKeys.has(effectKey)) {
    return Promise.resolve(null);
  }
  if (loadingPromises.has(effectKey)) {
    return loadingPromises.get(effectKey);
  }
  const spec = SOUND_EFFECTS[effectKey];
  const ctx = getAudioContext();
  if (!spec || !ctx) return Promise.resolve(null);

  const sep = spec.src.includes("?") ? "&" : "?";
  const url = `${spec.src}${sep}v=${SFX_CACHE_VER}`;
  const p = fetch(url, { cache: "no-cache" })
    .then((res) => {
      if (!res.ok) throw new Error(`HTTP ${res.status}`);
      return res.arrayBuffer();
    })
    .then((buf) => new Promise((resolve, reject) => {
      // Callback signature supports older iOS Safari WebKit cleanly
      const maybePromise = ctx.decodeAudioData(buf, resolve, reject);
      if (maybePromise && typeof maybePromise.then === "function") {
        maybePromise.then(resolve).catch(reject);
      }
    }))
    .then((audioBuffer) => {
      decodedBuffers.set(effectKey, audioBuffer);
      drainPending(effectKey);
      return audioBuffer;
    })
    .catch(() => {
      failedSoundKeys.add(effectKey);
      return null;
    })
    .finally(() => {
      loadingPromises.delete(effectKey);
    });

  loadingPromises.set(effectKey, p);
  return p;
}

function preloadAllBuffers() {
  if (preloadStarted) return;
  preloadStarted = true;
  Object.keys(SOUND_EFFECTS).forEach((key) => {
    loadBuffer(key);
  });
}

function playDecoded(effectKey, buffer, volumeMultiplier = 1, modulation = null) {
  const ctx = getAudioContext();
  const spec = SOUND_EFFECTS[effectKey];
  if (!ctx || !spec || !buffer || ctx.state !== "running" || soundVolume <= 0.01) return false;
  try {
    const src = ctx.createBufferSource();
    const gain = ctx.createGain();
    src.buffer = buffer;
    if (modulation && Number.isFinite(modulation.rate)) {
      src.playbackRate.value = Math.min(1.3, Math.max(0.75, modulation.rate));
    }
    gain.gain.value = Math.min(0.92, Math.max(0.02, spec.volume * volumeMultiplier * soundVolume));
    if (modulation && modulation.filterHz > 0 && typeof ctx.createBiquadFilter === "function") {
      const filter = ctx.createBiquadFilter();
      filter.type = "lowpass";
      filter.frequency.value = modulation.filterHz;
      filter.Q.value = 0.7;
      src.connect(filter);
      filter.connect(gain);
    } else {
      src.connect(gain);
    }
    gain.connect(ctx.destination);
    activeSources.add(src);
    src.onended = () => {
      activeSources.delete(src);
    };
    src.start(0);
    return true;
  } catch {
    return false;
  }
}

function drainPending(onlyKey = null) {
  if (!soundEnabled || !audioUnlocked) return;
  const ctx = getAudioContext();
  if (!ctx || ctx.state !== "running") return;

  const now = Date.now();
  for (let i = pendingPlays.length - 1; i >= 0; i--) {
    const item = pendingPlays[i];
    if (now - item.at > PENDING_TTL_MS) {
      pendingPlays.splice(i, 1);
      continue;
    }
    if (onlyKey && item.effectKey !== onlyKey) continue;
    const buf = decodedBuffers.get(item.effectKey);
    if (buf) {
      pendingPlays.splice(i, 1);
      playDecoded(item.effectKey, buf, item.volumeMultiplier, item.modulation);
    }
  }
}

function enqueuePending(effectKey, volumeMultiplier, modulation = null) {
  if (pendingPlays.length >= PENDING_MAX) pendingPlays.shift();
  pendingPlays.push({ effectKey, volumeMultiplier, modulation, at: Date.now() });
}

function unlockAudioOnGesture() {
  const ctx = getAudioContext();
  if (!ctx) return;

  const finishUnlock = () => {
    audioUnlocked = true;
    preloadAllBuffers();
    // Play a 1-sample silent buffer to unlock iPhone Safari hardware audio output
    try {
      const silent = ctx.createBuffer(1, 1, 22050);
      const src = ctx.createBufferSource();
      src.buffer = silent;
      src.connect(ctx.destination);
      src.start(0);
    } catch {
      // ignore
    }
    drainPending();
    syncChristmasMusicState();
  };

  if (ctx.state === "running") {
    if (!audioUnlocked) finishUnlock();
    return;
  }

  try {
    const res = ctx.resume();
    if (res && typeof res.then === "function") {
      res.then(finishUnlock).catch(() => {});
    } else {
      finishUnlock();
    }
  } catch {
    // ignore
  }
}

let gestureInstalled = false;
export function installAudioUnlock() {
  if (gestureInstalled) return;
  gestureInstalled = true;
  const events = ["touchstart", "pointerdown", "click", "keydown"];
  const handler = () => {
    unlockAudioOnGesture();
    if (audioUnlocked && audioCtx?.state === "running") {
      events.forEach((ev) => document.removeEventListener(ev, handler, true));
    }
  };
  events.forEach((ev) => {
    document.addEventListener(ev, handler, { capture: true, passive: true });
  });
}

export function playSound(effectKey, volumeMultiplier = 1.0, options = null) {
  if (!soundEnabled || soundVolume <= 0.01) return;
  if (!SOUND_EFFECTS[effectKey]) return;
  const ctx = getAudioContext();
  if (!ctx) return;

  const modulation = resolveSoundModulation(effectKey, options);
  if (modulation.cooldownMs > 0) {
    const now = Date.now();
    const prev = lastPlayAtMs.get(effectKey) || 0;
    if (now - prev < modulation.cooldownMs) return;
    lastPlayAtMs.set(effectKey, now);
  }

  if (!audioUnlocked || ctx.state !== "running") {
    enqueuePending(effectKey, volumeMultiplier, modulation);
    unlockAudioOnGesture();
    return;
  }

  const buffer = decodedBuffers.get(effectKey);
  if (buffer) {
    if (!playDecoded(effectKey, buffer, volumeMultiplier, modulation)) {
      playFallbackTone(effectKey, volumeMultiplier, modulation);
    }
    return;
  }

  if (failedSoundKeys.has(effectKey)) {
    playFallbackTone(effectKey, volumeMultiplier, modulation);
    return;
  }

  enqueuePending(effectKey, volumeMultiplier, modulation);
  loadBuffer(effectKey).then((loaded) => {
    if (!loaded) playFallbackTone(effectKey, volumeMultiplier, modulation);
  });
}

export function playTabSound(tabId) {
  playSound("NAV_TAB", 1.0, { tabId: String(tabId || "home") });
}

// ---------------------------------------------------------------------------
// Local Looping Christmas Music-Box Melody (Zero External URLs)
// ---------------------------------------------------------------------------
const CHRISTMAS_MUSIC_GAIN = 0.22;
const XMAS_NOTES = [
  [349.23, 1.5], [392.00, 0.5], [349.23, 1.0], [293.66, 3.0],
  [349.23, 1.5], [392.00, 0.5], [349.23, 1.0], [293.66, 3.0],
  [523.25, 2.0], [523.25, 1.0], [440.00, 3.0],
  [466.16, 2.0], [466.16, 1.0], [349.23, 3.0],
  [392.00, 2.0], [392.00, 1.0], [466.16, 1.5], [440.00, 0.5], [392.00, 1.0],
  [349.23, 1.5], [392.00, 0.5], [349.23, 1.0], [293.66, 3.0],
  [392.00, 2.0], [392.00, 1.0], [466.16, 1.5], [440.00, 0.5], [392.00, 1.0],
  [349.23, 1.5], [392.00, 0.5], [349.23, 1.0], [293.66, 3.0],
  [523.25, 2.0], [523.25, 1.0], [622.25, 1.5], [523.25, 0.5], [440.00, 1.0],
  [466.16, 3.0], [587.33, 3.0],
  [466.16, 1.5], [349.23, 0.5], [293.66, 1.0], [349.23, 1.5], [329.63, 0.5], [261.63, 1.0],
  [233.08, 4.5], [0, 1.5]
];
const XMAS_BEAT_SEC = 0.44;
let musicTimerId = 0;
let musicNoteIndex = 0;
let musicGainNode = null;
let musicVisibilityBound = false;

function ensureMusicGain(ctx) {
  if (!musicGainNode) {
    musicGainNode = ctx.createGain();
    musicGainNode.gain.value = soundVolume * CHRISTMAS_MUSIC_GAIN;
    musicGainNode.connect(ctx.destination);
  }
  return musicGainNode;
}

function stopChristmasLoop() {
  if (musicTimerId) {
    clearTimeout(musicTimerId);
    musicTimerId = 0;
  }
}

function scheduleNextChristmasNote() {
  stopChristmasLoop();
  if (!christmasMusicEnabled || !soundEnabled || soundVolume <= 0.01 || document.hidden) return;
  const ctx = getAudioContext();
  if (!ctx || !audioUnlocked || ctx.state !== "running") return;

  const [freq, beats] = XMAS_NOTES[musicNoteIndex % XMAS_NOTES.length];
  musicNoteIndex = (musicNoteIndex + 1) % XMAS_NOTES.length;
  const durSec = beats * XMAS_BEAT_SEC;

  if (freq > 0) {
    try {
      const now = ctx.currentTime;
      const outGain = ensureMusicGain(ctx);
      outGain.gain.setTargetAtTime(soundVolume * CHRISTMAS_MUSIC_GAIN, now, 0.04);

      const env = ctx.createGain();
      env.gain.setValueAtTime(0.0001, now);
      env.gain.linearRampToValueAtTime(0.32, now + 0.025);
      env.gain.exponentialRampToValueAtTime(0.0008, now + Math.max(0.18, durSec * 0.96));
      env.connect(outGain);

      const osc1 = ctx.createOscillator();
      osc1.type = "sine";
      osc1.frequency.setValueAtTime(freq, now);
      osc1.connect(env);
      osc1.start(now);
      osc1.stop(now + durSec);

      const overtoneGain = ctx.createGain();
      overtoneGain.gain.setValueAtTime(0.22, now);
      overtoneGain.connect(env);
      const osc2 = ctx.createOscillator();
      osc2.type = "triangle";
      osc2.frequency.setValueAtTime(freq * 2, now);
      osc2.connect(overtoneGain);
      osc2.start(now);
      osc2.stop(now + Math.min(durSec, 0.45));
    } catch {
      // ignore scheduling error
    }
  }

  musicTimerId = setTimeout(scheduleNextChristmasNote, Math.max(120, Math.round(durSec * 1000)));
}

export function syncChristmasMusicState() {
  if (!musicVisibilityBound && typeof document !== "undefined") {
    musicVisibilityBound = true;
    document.addEventListener("visibilitychange", () => {
      if (document.hidden) {
        stopChristmasLoop();
      } else {
        syncChristmasMusicState();
      }
    });
  }
  const shouldPlay = christmasMusicEnabled && soundEnabled && soundVolume > 0.01 && !document.hidden;
  if (!shouldPlay) {
    stopChristmasLoop();
    return;
  }
  if (!musicTimerId) {
    scheduleNextChristmasNote();
  }
}

export function stopAllAudio() {
  stopChristmasLoop();
  stopAllActiveSfx();
  pendingPlays.length = 0;
  if (musicGainNode && audioCtx) {
    try {
      musicGainNode.gain.setValueAtTime(0, audioCtx.currentTime);
    } catch {
      // ignore
    }
  }
}

// ---------------------------------------------------------------------------
// RomanticBackground.kt — Exact Android orb colors, drift math & theme canvas art
// ---------------------------------------------------------------------------
const ORB_COLORS = {
  starry_night: ["rgba(173,36,94,0.20)", "rgba(124,58,237,0.18)"],
  lavender: ["rgba(156,77,204,0.15)", "rgba(244,143,177,0.14)"],
  sunset: ["rgba(255,112,67,0.16)", "rgba(255,183,77,0.16)"],
  mint: ["rgba(0,191,165,0.15)", "rgba(255,128,171,0.12)"],
  rose_classic: ["rgba(225,29,72,0.055)", "rgba(251,113,133,0.045)"],
  fallout_vault3: ["rgba(57,255,20,0.06)", "rgba(255,176,0,0.04)"],
  pokedex_trainer: ["rgba(255,59,78,0.16)", "rgba(0,229,255,0.14)"],
  fallout_vault4: ["rgba(58,139,255,0.16)", "rgba(246,201,69,0.12)"],
  minecraft_craft: ["rgba(86,194,66,0.14)", "rgba(60,224,208,0.13)"],
  fortnite_pulse: ["rgba(0,229,255,0.16)", "rgba(255,46,147,0.15)"],
  champagne_wedding: ["rgba(224,184,115,0.18)", "rgba(242,156,174,0.14)"],
  vintage_letters: ["rgba(181,93,109,0.14)", "rgba(166,124,82,0.14)"],
  pastel_kitties: ["rgba(255,133,162,0.16)", "rgba(255,193,158,0.16)"],
  cotton_bunnies: ["rgba(127,168,255,0.15)", "rgba(255,158,199,0.16)"],
  honey_bears: ["rgba(224,159,62,0.16)", "rgba(194,121,72,0.14)"],
  beach_sunset: ["rgba(38,198,218,0.16)", "rgba(255,171,112,0.16)"],
  aurora_borealis: ["rgba(46,229,157,0.18)", "rgba(156,124,255,0.16)"],
  cherry_garden: ["rgba(255,128,171,0.16)", "rgba(129,199,132,0.14)"],
  mountain_cabin: ["rgba(255,143,63,0.15)", "rgba(102,187,138,0.12)"],
  liquid_glass: ["rgba(96,165,250,0.34)", "rgba(167,139,250,0.30)"],
  spider_verse_red: ["rgba(230,36,41,0.18)", "rgba(47,111,228,0.16)"],
  symbiote_black: ["rgba(232,237,242,0.06)", "rgba(139,149,161,0.05)"],
  rainy_night: ["rgba(79,209,197,0.14)", "rgba(139,180,255,0.12)"],
  warm_sunset_dark: ["rgba(244,162,140,0.16)", "rgba(255,193,143,0.12)"],
  night_forest: ["rgba(116,198,157,0.14)", "rgba(233,196,106,0.10)"]
};

function starRgbForTheme(key) {
  if (key === "aurora_borealis") return "144,255,226";
  if (key === "fortnite_pulse") return "0,229,255";
  if (key === "fallout_vault4") return "246,201,69";
  if (key === "spider_verse_red") return "79,139,255";
  if (key === "rainy_night") return "79,209,197";
  if (key === "warm_sunset_dark") return "255,193,143";
  if (key === "night_forest") return "116,198,157";
  return "255,229,127";
}

function createAmbientBackground() {
  let canvas = null;
  let ctx = null;
  let rafId = 0;
  let startTs = 0;
  let width = 0;
  let height = 0;

  let resizeBound = false;
  let visBound = false;

  function ensureCanvas() {
    if (canvas && canvas.isConnected) return canvas;
    canvas = document.getElementById("ambient-bg-canvas");
    if (!canvas) {
      canvas = document.createElement("canvas");
      canvas.id = "ambient-bg-canvas";
      canvas.setAttribute("aria-hidden", "true");
      document.body.prepend(canvas);
    }
    ctx = canvas.getContext("2d");
    resize();
    if (!resizeBound) {
      resizeBound = true;
      window.addEventListener("resize", () => {
        resize();
        drawFrame(currentDrift());
      }, { passive: true });
    }
    if (!visBound) {
      visBound = true;
      document.addEventListener("visibilitychange", () => {
        update();
      });
    }
    return canvas;
  }

  function resize() {
    if (!canvas || !ctx) return;
    const dpr = Math.min(window.devicePixelRatio || 1, 2);
    width = window.innerWidth;
    height = window.innerHeight;
    canvas.width = Math.max(1, Math.floor(width * dpr));
    canvas.height = Math.max(1, Math.floor(height * dpr));
    canvas.style.width = `${width}px`;
    canvas.style.height = `${height}px`;
    ctx.setTransform(dpr, 0, 0, dpr, 0, 0);
  }

  function isLive() {
    const ds = document.documentElement.dataset;
    const quiet = ds.quietMode === "true" || ds.themeQuiet === "true";
    return animationsEnabled && !quiet && !document.hidden && !prefersReducedMotion();
  }

  function currentDrift(nowTs = performance.now()) {
    if (!isLive()) return 0.75; // exact Android static fallback drift
    if (!startTs) startTs = nowTs;
    const elapsed = (nowTs - startTs) % 12000;
    return (elapsed / 12000) * Math.PI * 2;
  }

  function drawFrame(drift) {
    if (!ctx || width <= 1 || height <= 1) return;
    const ds = document.documentElement.dataset;
    const themeKey = ds.theme || ds.themePreset || "rose_classic";
    const preset = getThemePreset(themeKey);
    const [orbPrimary, orbSecondary] = ORB_COLORS[preset.key] || ORB_COLORS.rose_classic;
    const w = width;
    const h = height;

    ctx.clearRect(0, 0, w, h);

    // Silky diffused radial aurora glows (zero hard-edged circle silhouettes)
    const c1x = w * 0.14 + Math.sin(drift) * 28;
    const c1y = h * 0.16;
    const r1 = w * 0.78;
    const grad1 = ctx.createRadialGradient(c1x, c1y, 0, c1x, c1y, r1);
    grad1.addColorStop(0, orbPrimary);
    grad1.addColorStop(1, "rgba(0,0,0,0)");
    ctx.fillStyle = grad1;
    ctx.fillRect(0, 0, w, h);

    const c2x = w * 0.88 - Math.sin(drift) * 24;
    const c2y = h * 0.72;
    const r2 = w * 0.74;
    const grad2 = ctx.createRadialGradient(c2x, c2y, 0, c2x, c2y, r2);
    grad2.addColorStop(0, orbSecondary);
    grad2.addColorStop(1, "rgba(0,0,0,0)");
    ctx.fillStyle = grad2;
    ctx.fillRect(0, 0, w, h);

    if (preset.isDark && preset.key !== "fallout_vault3" && preset.key !== "symbiote_black") {
      const c3x = w * 0.52 + Math.cos(drift) * 18;
      const c3y = h * 0.46;
      const r3 = w * 0.62;
      const grad3 = ctx.createRadialGradient(c3x, c3y, 0, c3x, c3y, r3);
      grad3.addColorStop(0, "rgba(56,189,248,0.055)");
      grad3.addColorStop(1, "rgba(56,189,248,0)");
      ctx.fillStyle = grad3;
      ctx.fillRect(0, 0, w, h);
    }

    if (preset.key === "fallout_vault3") {
      // Subtle CRT scanlines + vertical grid + calibration radar rings
      ctx.strokeStyle = "rgba(57,255,20,0.085)";
      ctx.lineWidth = 1;
      ctx.beginPath();
      for (let y = 0; y < h; y += 18) {
        ctx.moveTo(0, y);
        ctx.lineTo(w, y);
      }
      ctx.stroke();

      ctx.strokeStyle = "rgba(57,255,20,0.05)";
      ctx.beginPath();
      const vStep = Math.max(32, w / 6);
      for (let x = vStep; x < w; x += vStep) {
        ctx.moveTo(x, 0);
        ctx.lineTo(x, h);
      }
      ctx.stroke();

      const cx = w * 0.5;
      const cy = h * 0.34;
      ctx.strokeStyle = "rgba(57,255,20,0.09)";
      ctx.lineWidth = 1.4;
      ctx.beginPath();
      ctx.arc(cx, cy, w * 0.36, 0, Math.PI * 2);
      ctx.stroke();

      ctx.strokeStyle = "rgba(57,255,20,0.06)";
      ctx.lineWidth = 1.1;
      ctx.beginPath();
      ctx.arc(cx, cy, w * 0.20, 0, Math.PI * 2);
      ctx.stroke();
    } else if (preset.key === "pokedex_trainer") {
      const cx = w * 0.78;
      const cy = h * 0.18;
      ctx.strokeStyle = "rgba(0,229,255,0.13)";
      ctx.lineWidth = 3;
      ctx.beginPath();
      ctx.arc(cx, cy, w * 0.24, 0, Math.PI * 2);
      ctx.stroke();

      ctx.strokeStyle = "rgba(255,59,78,0.14)";
      ctx.lineWidth = 1.8;
      ctx.beginPath();
      ctx.arc(cx, cy, w * 0.15, 0, Math.PI * 2);
      ctx.stroke();

      ctx.lineWidth = 2.5;
      ctx.strokeStyle = "rgba(255,59,78,0.15)";
      ctx.beginPath();
      ctx.moveTo(0, h * 0.14);
      ctx.lineTo(w * 0.48, h * 0.14);
      ctx.stroke();

      ctx.strokeStyle = "rgba(0,229,255,0.12)";
      ctx.beginPath();
      ctx.moveTo(w * 0.48, h * 0.14);
      ctx.lineTo(w * 0.56, h * 0.18);
      ctx.lineTo(w, h * 0.18);
      ctx.stroke();

      ctx.fillStyle = "rgba(255,59,78,0.28)";
      ctx.beginPath(); ctx.arc(w * 0.12, h * 0.115, 7, 0, Math.PI * 2); ctx.fill();
      ctx.fillStyle = "rgba(255,212,71,0.26)";
      ctx.beginPath(); ctx.arc(w * 0.17, h * 0.115, 6, 0, Math.PI * 2); ctx.fill();
      ctx.fillStyle = "rgba(0,229,255,0.28)";
      ctx.beginPath(); ctx.arc(w * 0.22, h * 0.115, 6, 0, Math.PI * 2); ctx.fill();
    } else if (preset.key === "minecraft_craft") {
      for (let i = 0; i <= 8; i++) {
        const bx = ((i * 89 + 19) % 100) / 100 * w;
        const by = ((i * 53 + 11) % 100) / 100 * h + Math.sin(drift + i) * 5;
        const s = 14 + (i % 3) * 6;
        ctx.fillStyle = i % 3 === 0 ? "rgba(76,175,80,0.09)" : "rgba(60,224,208,0.09)";
        ctx.fillRect(bx, by, s, s);
      }
    } else if (preset.key === "cherry_garden") {
      ctx.fillStyle = "rgba(255,133,179,0.20)";
      for (let i = 0; i <= 10; i++) {
        const px = ((i * 79 + 17) % 100) / 100 * w + Math.sin(drift + i) * 12;
        const py = ((i * 61 + 23) % 100) / 100 * h;
        ctx.beginPath();
        ctx.ellipse(px + 6, py + 3.5, 6, 3.5, 0, 0, Math.PI * 2);
        ctx.fill();
      }
    } else if (preset.key === "liquid_glass") {
      const rg1x = w * 0.78 + Math.cos(drift) * 18;
      const rg1y = h * 0.28;
      const rg1 = ctx.createRadialGradient(rg1x, rg1y, 0, rg1x, rg1y, w * 0.62);
      rg1.addColorStop(0, "rgba(244,114,182,0.22)");
      rg1.addColorStop(1, "rgba(244,114,182,0)");
      ctx.fillStyle = rg1;
      ctx.fillRect(0, 0, w, h);

      const rg2x = w * 0.24 - Math.cos(drift) * 14;
      const rg2y = h * 0.82;
      const rg2 = ctx.createRadialGradient(rg2x, rg2y, 0, rg2x, rg2y, w * 0.56);
      rg2.addColorStop(0, "rgba(103,232,249,0.20)");
      rg2.addColorStop(1, "rgba(103,232,249,0)");
      ctx.fillStyle = rg2;
      ctx.fillRect(0, 0, w, h);
    } else if (preset.key === "spider_verse_red") {
      // Subtle Spider-Verse corner web arcs (crimson + urban blue, low opacity)
      const ox = w;
      const oy = 0;
      const maxR = Math.min(w, h) * 0.56;
      ctx.lineWidth = 1;
      for (let i = 1; i <= 5; i++) {
        ctx.strokeStyle = i % 2 === 0 ? "rgba(47,111,228,0.065)" : "rgba(230,36,41,0.07)";
        ctx.beginPath();
        ctx.arc(ox, oy, (maxR / 5) * i, Math.PI * 0.5, Math.PI);
        ctx.stroke();
      }
      ctx.strokeStyle = "rgba(230,36,41,0.055)";
      ctx.beginPath();
      for (let a = 0; a <= 4; a++) {
        const ang = Math.PI * 0.5 + (Math.PI * 0.5 * a) / 4;
        ctx.moveTo(ox, oy);
        ctx.lineTo(ox + Math.cos(ang) * maxR, oy + Math.sin(ang) * maxR);
      }
      ctx.stroke();
      // Subtle bottom-left blue web echo
      const bx = 0;
      const by = h;
      const bMaxR = Math.min(w, h) * 0.36;
      ctx.strokeStyle = "rgba(47,111,228,0.055)";
      ctx.beginPath();
      for (let i = 1; i <= 3; i++) {
        ctx.arc(bx, by, (bMaxR / 3) * i, Math.PI * 1.5, Math.PI * 2);
      }
      ctx.stroke();
    } else if (preset.key === "symbiote_black") {
      // Subtle OLED silver vein strands (4-6% opacity)
      const drawVein = (sx, sy, cp1x, cp1y, cp2x, cp2y, ex, ey, alpha) => {
        ctx.strokeStyle = `rgba(226,232,240,${alpha})`;
        ctx.lineWidth = 1.2;
        ctx.beginPath();
        ctx.moveTo(sx, sy);
        ctx.bezierCurveTo(cp1x, cp1y, cp2x, cp2y, ex, ey);
        ctx.stroke();
      };
      drawVein(0, h * 0.14, w * 0.22, h * 0.24, w * 0.18, h * 0.42, w * 0.38, h * 0.48, 0.055);
      drawVein(w, h * 0.18, w * 0.78, h * 0.30, w * 0.84, h * 0.52, w * 0.64, h * 0.58, 0.045);
      drawVein(w * 0.08, h * 0.86, w * 0.28, h * 0.72, w * 0.36, h * 0.82, w * 0.52, h * 0.66, 0.04);
      drawVein(w * 0.94, h * 0.82, w * 0.76, h * 0.74, w * 0.70, h * 0.62, w * 0.58, h * 0.70, 0.045);
    } else if (preset.isDark) {
      const rgb = starRgbForTheme(preset.key);
      for (let i = 0; i <= 20; i++) {
        const sx = ((i * 73 + 29) % 100) / 100 * w;
        const sy = ((i * 47 + 13) % 100) / 100 * h;
        const alpha = 0.25 + 0.45 * ((Math.sin(drift + i) + 1) / 2);
        ctx.fillStyle = `rgba(${rgb},${alpha.toFixed(3)})`;
        ctx.beginPath();
        ctx.arc(sx, sy, 2 + (i % 3), 0, Math.PI * 2);
        ctx.fill();
      }
    }
  }

  function loop(ts) {
    if (!isLive()) {
      rafId = 0;
      drawFrame(0.75);
      return;
    }
    drawFrame(currentDrift(ts));
    rafId = requestAnimationFrame(loop);
  }

  function update() {
    ensureCanvas();
    if (isLive()) {
      if (!rafId) rafId = requestAnimationFrame(loop);
    } else {
      if (rafId) {
        cancelAnimationFrame(rafId);
        rafId = 0;
      }
      drawFrame(0.75);
    }
  }

  return { update, start: update };
}

export const ambientBg = createAmbientBackground();

// ---------------------------------------------------------------------------
// FloatingHeartsEffect.kt — 3 staggered expanding radial pulse waves
// ---------------------------------------------------------------------------
let pulseRoot = null;
function ensurePulseRoot() {
  if (pulseRoot && pulseRoot.isConnected) return pulseRoot;
  pulseRoot = document.createElement("div");
  pulseRoot.id = "pulse-wave-root";
  pulseRoot.setAttribute("aria-hidden", "true");
  document.body.appendChild(pulseRoot);
  return pulseRoot;
}

export function triggerHeartPulse() {
  if (!animationsEnabled) return;
  const root = ensurePulseRoot();
  for (let i = 0; i < 3; i++) {
    setTimeout(() => {
      if (!animationsEnabled) return;
      const wave = document.createElement("div");
      wave.className = `amor-pulse-wave ${i % 2 === 0 ? "primary" : "secondary"}`;
      root.appendChild(wave);
      setTimeout(() => wave.remove(), 860);
    }, i * 110);
  }
}

// ---------------------------------------------------------------------------
// AmorEntrySplashOverlay.kt — Exact animated entry splash
// ---------------------------------------------------------------------------
export function runEntrySplash(themeKey = "rose_classic", versionLabel = "v9.5") {
  if (!animationsEnabled || prefersReducedMotion()) return;
  if (document.getElementById("amor-entry-splash")) return;

  const preset = getThemePreset(themeKey);
  const isPipBoy = preset.key === "fallout_vault3";
  const isPokedex = preset.key === "pokedex_trainer";
  const isGlass = preset.key === "liquid_glass";
  const isSpiderVerse = preset.key === "spider_verse_red";
  const isSymbiote = preset.key === "symbiote_black";

  const title = isPipBoy
    ? "AMOR_DIARIO_OS"
    : isPokedex
      ? "AMOR DIARIO · DEX"
      : isSpiderVerse
        ? "Amor Diario · Spider-Verse"
        : isSymbiote
          ? "Amor Diario · Symbiote"
          : "Amor Diario";

  const overlay = document.createElement("div");
  overlay.id = "amor-entry-splash";
  overlay.className = `amor-splash${isGlass ? " is-glass" : ""}${isPipBoy ? " is-pipboy" : ""}${isPokedex ? " is-pokedex" : ""}${isSpiderVerse ? " is-spiderverse" : ""}${isSymbiote ? " is-symbiote" : ""}`;
  overlay.setAttribute("aria-hidden", "true");

  const glow = document.createElement("div");
  glow.className = "amor-splash-glow";

  const inner = document.createElement("div");
  inner.className = "amor-splash-inner";

  const emblem = document.createElement("div");
  emblem.className = "amor-splash-emblem";

  const logo = document.createElement("img");
  logo.src = "./icons/icon-192.png";
  logo.alt = "Amor Diario";
  logo.className = "amor-splash-logo";
  emblem.appendChild(logo);

  const heading = document.createElement("div");
  heading.className = "amor-splash-title";
  heading.textContent = title;

  const badge = document.createElement("div");
  badge.className = "amor-splash-badge";
  badge.textContent = `${preset.emoji} ${preset.displayName} · ${versionLabel}`;

  inner.append(emblem, heading, badge);
  overlay.append(glow, inner);
  document.body.appendChild(overlay);

  setTimeout(() => {
    overlay.classList.add("is-exiting");
    setTimeout(() => overlay.remove(), 220);
  }, 420);
}

// Expose cleanly for standalone modules (mascota.js, dibujo.js) without bundling
window.AmorEffects = {
  playSound,
  triggerHeartPulse,
  isSoundEnabled,
  getSoundVolume,
  setSoundVolume,
  isChristmasMusicEnabled,
  setChristmasMusicEnabled,
  isAnimationsEnabled,
  stopAllAudio
};
