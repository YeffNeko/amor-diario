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
  bgAnimationsEnabled: "bg_animations_enabled"
};

// Exact AppSoundEffect enum from SoundManager.kt
export const SOUND_EFFECTS = {
  WELCOME: { src: "./sounds/sfx_welcome.wav", volume: 0.92 },
  TAP: { src: "./sounds/sfx_tap.wav", volume: 0.72 },
  NAV_TAB: { src: "./sounds/sfx_nav.wav", volume: 0.76 },
  SWITCH_TOGGLE: { src: "./sounds/sfx_switch.wav", volume: 0.76 },
  CHIP_SELECT: { src: "./sounds/sfx_chip.wav", volume: 0.74 },
  CARD_OPEN: { src: "./sounds/sfx_card.wav", volume: 0.74 },
  FLIP: { src: "./sounds/sfx_flip.wav", volume: 0.80 },
  SPIN: { src: "./sounds/sfx_spin.wav", volume: 0.80 },
  SUCCESS: { src: "./sounds/sfx_success.wav", volume: 0.88 },
  ERROR: { src: "./sounds/sfx_error.wav", volume: 0.84 },
  ALERT: { src: "./sounds/sfx_alert.wav", volume: 0.86 },
  KISS: { src: "./sounds/sfx_kiss.wav", volume: 0.84 },
  MSG_SENT: { src: "./sounds/sfx_msg_sent.wav", volume: 0.78 },
  MSG_RECEIVED: { src: "./sounds/sfx_msg_recv.wav", volume: 0.84 },
  WHISPER: { src: "./sounds/sfx_whisper.wav", volume: 0.78 },
  HEARTBEAT: { src: "./sounds/sfx_heartbeat.wav", volume: 0.88 },
  HANDLE_SAVED: { src: "./sounds/sfx_handle_saved.wav", volume: 0.88 },
  COPY_LINK: { src: "./sounds/sfx_copy_link.wav", volume: 0.80 },
  OPEN_LINK: { src: "./sounds/sfx_open_link.wav", volume: 0.88 },
  FRIEND_ACCEPT: { src: "./sounds/sfx_friend_accept.wav", volume: 0.88 },
  FRIEND_REJECT: { src: "./sounds/sfx_friend_reject.wav", volume: 0.76 },
  AI_START: { src: "./sounds/sfx_ai_start.wav", volume: 0.80 },
  AI_READY: { src: "./sounds/sfx_ai_ready.wav", volume: 0.88 },
  SLEEP_LOG: { src: "./sounds/sfx_sleep_log.wav", volume: 0.86 }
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

let animationsEnabled = readBoolPref(EFFECT_PREF_KEYS.bgAnimationsEnabled, true);

export function isSoundEnabled() {
  return soundEnabled;
}

export function setSoundEnabled(enabled) {
  soundEnabled = Boolean(enabled);
  writeBoolPref(EFFECT_PREF_KEYS.soundEnabled, soundEnabled);
  writeBoolPref(EFFECT_PREF_KEYS.soundMuted, !soundEnabled);
  if (!soundEnabled) {
    pendingPlays.length = 0;
  }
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
const pendingPlays = [];
const PENDING_TTL_MS = 4500;
const PENDING_MAX = 16;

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
  if (loadingPromises.has(effectKey)) {
    return loadingPromises.get(effectKey);
  }
  const spec = SOUND_EFFECTS[effectKey];
  const ctx = getAudioContext();
  if (!spec || !ctx) return Promise.resolve(null);

  const p = fetch(spec.src)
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
    .catch(() => null)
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

function playDecoded(effectKey, buffer, volumeMultiplier = 1) {
  const ctx = getAudioContext();
  const spec = SOUND_EFFECTS[effectKey];
  if (!ctx || !spec || !buffer || ctx.state !== "running") return false;
  try {
    const src = ctx.createBufferSource();
    const gain = ctx.createGain();
    src.buffer = buffer;
    gain.gain.value = Math.min(1, Math.max(0.05, spec.volume * volumeMultiplier));
    src.connect(gain);
    gain.connect(ctx.destination);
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
      playDecoded(item.effectKey, buf, item.volumeMultiplier);
    }
  }
}

function enqueuePending(effectKey, volumeMultiplier) {
  if (pendingPlays.length >= PENDING_MAX) pendingPlays.shift();
  pendingPlays.push({ effectKey, volumeMultiplier, at: Date.now() });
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

export function playSound(effectKey, volumeMultiplier = 1.0) {
  if (!soundEnabled) return;
  if (!SOUND_EFFECTS[effectKey]) return;
  const ctx = getAudioContext();
  if (!ctx) return;

  if (!audioUnlocked || ctx.state !== "running") {
    enqueuePending(effectKey, volumeMultiplier);
    unlockAudioOnGesture();
    return;
  }

  const buffer = decodedBuffers.get(effectKey);
  if (buffer) {
    playDecoded(effectKey, buffer, volumeMultiplier);
    return;
  }

  enqueuePending(effectKey, volumeMultiplier);
  loadBuffer(effectKey);
}

// ---------------------------------------------------------------------------
// RomanticBackground.kt — Exact Android orb colors, drift math & theme canvas art
// ---------------------------------------------------------------------------
const ORB_COLORS = {
  starry_night: ["rgba(255,64,129,0.14)", "rgba(255,213,79,0.12)"],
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
  liquid_glass: ["rgba(56,189,248,0.48)", "rgba(192,132,252,0.42)"]
};

function starRgbForTheme(key) {
  if (key === "aurora_borealis") return "144,255,226";
  if (key === "fortnite_pulse") return "0,229,255";
  if (key === "fallout_vault4") return "246,201,69";
  return "255,229,127";
}

function createAmbientBackground() {
  let canvas = null;
  let ctx = null;
  let rafId = 0;
  let startTs = 0;
  let width = 0;
  let height = 0;

  function ensureCanvas() {
    if (canvas) return canvas;
    canvas = document.getElementById("ambient-bg-canvas");
    if (!canvas) {
      canvas = document.createElement("canvas");
      canvas.id = "ambient-bg-canvas";
      canvas.setAttribute("aria-hidden", "true");
      document.body.prepend(canvas);
    }
    ctx = canvas.getContext("2d");
    resize();
    window.addEventListener("resize", () => {
      resize();
      drawFrame(currentDrift());
    }, { passive: true });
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
    const quiet = document.documentElement.dataset.themeQuiet === "true";
    return animationsEnabled && !quiet;
  }

  function currentDrift(nowTs = performance.now()) {
    if (!isLive()) return 0.75; // exact Android static fallback drift
    if (!startTs) startTs = nowTs;
    const elapsed = (nowTs - startTs) % 12000;
    return (elapsed / 12000) * Math.PI * 2;
  }

  function drawFrame(drift) {
    if (!ctx || width <= 1 || height <= 1) return;
    const themeKey = document.documentElement.dataset.themePreset || "rose_classic";
    const preset = getThemePreset(themeKey);
    const [orbPrimary, orbSecondary] = ORB_COLORS[preset.key] || ORB_COLORS.rose_classic;
    const w = width;
    const h = height;

    ctx.clearRect(0, 0, w, h);

    // Primary & secondary drifting orbs (exact RomanticBackground.kt math)
    ctx.fillStyle = orbPrimary;
    ctx.beginPath();
    ctx.arc(w * 0.15 + Math.sin(drift) * 28, h * 0.2, w * 0.45, 0, Math.PI * 2);
    ctx.fill();

    ctx.fillStyle = orbSecondary;
    ctx.beginPath();
    ctx.arc(w * 0.85 - Math.sin(drift) * 24, h * 0.72, w * 0.4, 0, Math.PI * 2);
    ctx.fill();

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
      ctx.fillStyle = "rgba(244,114,182,0.34)";
      ctx.beginPath();
      ctx.arc(w * 0.80 + Math.cos(drift) * 18, h * 0.28, w * 0.36, 0, Math.PI * 2);
      ctx.fill();

      ctx.fillStyle = "rgba(103,232,249,0.28)";
      ctx.beginPath();
      ctx.arc(w * 0.24 - Math.cos(drift) * 14, h * 0.84, w * 0.30, 0, Math.PI * 2);
      ctx.fill();

      ctx.strokeStyle = "rgba(255,255,255,0.22)";
      ctx.lineWidth = w * 0.14;
      ctx.beginPath();
      ctx.moveTo(w * 0.08 + Math.sin(drift) * 14, -40);
      ctx.lineTo(w * 0.78 + Math.sin(drift) * 14, h * 0.58);
      ctx.stroke();

      ctx.strokeStyle = "rgba(224,242,254,0.20)";
      ctx.lineWidth = w * 0.10;
      ctx.beginPath();
      ctx.moveTo(w * 0.32 - Math.cos(drift) * 12, h * 0.38);
      ctx.lineTo(w * 1.08 - Math.cos(drift) * 12, h + 40);
      ctx.stroke();

      for (let i = 0; i <= 5; i++) {
        const gx = ((i * 73 + 18) % 86 + 7) / 100 * w + Math.sin(drift + i * 0.9) * 12;
        const gy = ((i * 61 + 14) % 84 + 8) / 100 * h + Math.cos(drift + i * 0.7) * 10;
        const r = 26 + (i % 3) * 16;
        ctx.fillStyle = i % 2 === 0 ? "rgba(125,211,252,0.24)" : "rgba(255,255,255,0.22)";
        ctx.beginPath(); ctx.arc(gx, gy, r, 0, Math.PI * 2); ctx.fill();
        ctx.strokeStyle = "rgba(255,255,255,0.72)";
        ctx.lineWidth = 2;
        ctx.beginPath(); ctx.arc(gx, gy, r, 0, Math.PI * 2); ctx.stroke();
      }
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
export function runEntrySplash(themeKey = "rose_classic", versionLabel = "v8.0.8") {
  if (!animationsEnabled) return;
  if (document.getElementById("amor-entry-splash")) return;

  const preset = getThemePreset(themeKey);
  const isPipBoy = preset.key === "fallout_vault3";
  const isPokedex = preset.key === "pokedex_trainer";
  const isGlass = preset.key === "liquid_glass";

  const title = isPipBoy ? "AMOR_DIARIO_OS" : isPokedex ? "AMOR DIARIO · DEX" : "Amor Diario";

  const overlay = document.createElement("div");
  overlay.id = "amor-entry-splash";
  overlay.className = `amor-splash${isGlass ? " is-glass" : ""}${isPipBoy ? " is-pipboy" : ""}${isPokedex ? " is-pokedex" : ""}`;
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
  isAnimationsEnabled
};
