// Chat helpers, real MediaRecorder voice notes (iPhone Safari + Chrome compatible),
// cross-platform audio playback, and exact Android letter catalog (LoveModels.kt).

export const REACTION_CHOICES = ["❤️", "🥰", "😂", "🫂", "🔥", "✨"];
export const MAX_VOICE_DURATION_SEC = 15;
export const MAX_VOICE_BYTES = 240000;
export const MAX_VOICE_BASE64 = 350000;
export const MAX_IMAGE_BASE64 = 280000;

// Exact catalog from app/src/main/java/com/example/amordiario/data/LoveModels.kt (CoupleContentRepository.allMessages)
export const LOVE_LETTERS_CATALOG = [
  {
    id: "m1",
    title: "Mi primer pensamiento",
    text: "Despertar sabiendo que existes en mi vida convierte cada mañana en mi momento favorito del día, {nickname}. No importa la hora ni el lugar, mi corazón siempre empieza el día buscándote.",
    signOff: "Con todo mi amor, {sender}",
    emoji: "☀️",
    category: "GOOD_MORNING"
  },
  {
    id: "m2",
    title: "Kilómetros que no nos vencen",
    text: "Aunque hoy un mapa marque distancia entre nosotros, cada kilómetro se hace pequeño frente a todo lo que siento por ti, {nickname}. Miramos la misma luna mientras contamos los días para volver a abrazarnos.",
    signOff: "Tuyo a cualquier distancia, {sender}",
    emoji: "🌍",
    category: "DISTANCE"
  },
  {
    id: "m3",
    title: "Gracias por elegirme",
    text: "A veces me detengo a pensar en lo afortunado que soy de compartir mis días, mis risas y mis sueños contigo, {nickname}. Gracias por tu ternura, tu paciencia y por hacer de nuestro amor mi lugar seguro.",
    signOff: "Siempre tuyo, {sender}",
    emoji: "💌",
    category: "LOVE_NOTES"
  },
  {
    id: "m4",
    title: "Bajo las mismas estrellas",
    text: "Cierra los ojos tranquila esta noche, {nickname}. Si sientes una brisa suave, es el abrazo que te mando antes de dormir. Que sueñes tan bonito como iluminas mi vida.",
    signOff: "Buenas noches, mi vida — {sender}",
    emoji: "🌙",
    category: "GOOD_NIGHT"
  },
  {
    id: "m5",
    title: "Nuestro próximo abrazo",
    text: "Cada día que pasa es un día menos para volver a tomar tu mano y no soltarla, {nickname}. Guardo cada abrazo pendiente con intereses infinitos para el momento de nuestro reencuentro.",
    signOff: "Contando los segundos, {sender}",
    emoji: "✈️",
    category: "DISTANCE"
  },
  {
    id: "m6",
    title: "Eres mi hogar",
    text: "Aprendí que el hogar no es una dirección en el mapa, sino el sonido de tu risa y la paz que siento cuando hablo contigo, {nickname}. Contigo todo tiene sentido.",
    signOff: "Con amor eterno, {sender}",
    emoji: "🏡",
    category: "LOVE_NOTES"
  },
  {
    id: "m7",
    title: "Café y pensamientos de ti",
    text: "Buenos días, {nickname}. Que hoy te pasen cosas tan bonitas como la sonrisa que me provocas cada vez que llega un mensaje tuyo.",
    signOff: "Tu fan número uno, {sender}",
    emoji: "☕",
    category: "GOOD_MORNING"
  },
  {
    id: "m8",
    title: "Dulces sueños juntos",
    text: "Incluso en la distancia, siempre me voy a dormir agradeciendo por tenerte en mi vida, {nickname}. Descansa mucho, mañana seguimos escribiendo nuestra historia.",
    signOff: "Te amo infinito, {sender}",
    emoji: "✨",
    category: "GOOD_NIGHT"
  }
];

export function formatLoveText(template, nickname, sender) {
  return String(template || "")
    .replaceAll("{nickname}", nickname || "mi amor")
    .replaceAll("{sender}", sender || "Tú");
}

export const VARKA_ROTATION_WINDOW_MS = 5 * 60 * 60 * 1000;
export const VARKA_MANUAL_COOLDOWN_MS = 8000;

export const VARKA_SPEECH_LINES = [
  {
    es: "Guardé esta carta para ustedes: las palabras suaves también acortan la distancia.",
    en: "I saved this letter for you two: gentle words shrink any distance."
  },
  {
    es: "Cada cinco horas abro una página nueva para recordar por qué se eligen.",
    en: "Every five hours I open a fresh page to remind you why you choose each other."
  },
  {
    es: "Si hoy el día va rápido, respiren juntos y lean despacio este mensaje.",
    en: "If today moves fast, breathe together and read this message slowly."
  },
  {
    es: "Un detalle pequeño dicho a tiempo vale más que mil promesas lejanas.",
    en: "A small detail spoken in time matters more than a thousand distant promises."
  },
  {
    es: "Varka vigila el cielo por ustedes; esta nota llega con calma y cariño.",
    en: "Varka watches the sky for you both; this note arrives with calm and care."
  },
  {
    es: "No hace falta una fecha especial para decir: gracias por quedarte.",
    en: "You don't need a special date to say: thank you for staying."
  },
  {
    es: "Cuando se extrañen, manden esta carta y dejen que el corazón descanse ahí.",
    en: "Whenever you miss each other, send this letter and let your heart rest there."
  },
  {
    es: "La ternura diaria es la magia silenciosa que hace crecer su historia.",
    en: "Everyday tenderness is the quiet magic that helps your story grow."
  }
];

export function sanitizeVarkaMarkdown(raw) {
  if (!raw) return "";
  let cleaned = String(raw).replace(/\r\n/g, "\n");
  cleaned = cleaned.replace(/^(\s*)[*-]\s+/gm, "$1• ");
  cleaned = cleaned.replace(/^\s*#{1,6}\s+/gm, "");
  cleaned = cleaned.replace(/^\s*\*{2,}\s*$/gm, "");
  cleaned = cleaned.replace(/^\s*[-_]{3,}\s*$/gm, "");
  cleaned = cleaned.replace(/\*{2,}/g, "");
  cleaned = cleaned.replace(/_{2,}/g, "");
  cleaned = cleaned.replace(/`+/g, "");
  cleaned = cleaned.replace(/(^|[\s(\[¿¡])\*([^\s*][^\n*]*?)\*(?=[\s.,!?;:)\]]|$)/g, "$1$2");
  cleaned = cleaned.replace(/\*/g, "");
  cleaned = cleaned
    .split("\n")
    .map((line) => line.replace(/[ \t]{2,}/g, " ").trimEnd())
    .join("\n")
    .replace(/\n{3,}/g, "\n\n");
  return cleaned.trim();
}

export function getVarkaWindowNumber(nowMs = Date.now()) {
  const safeNow = Math.max(0, Number(nowMs) || Date.now());
  return Math.floor(safeNow / VARKA_ROTATION_WINDOW_MS);
}

export function getVarkaWindowIndex(nowMs = Date.now(), length = LOVE_LETTERS_CATALOG.length) {
  const safeLen = Math.max(1, Number(length) || 1);
  return getVarkaWindowNumber(nowMs) % safeLen;
}

export function getRemainingVarkaWindowMs(nowMs = Date.now()) {
  const safeNow = Math.max(0, Number(nowMs) || Date.now());
  return VARKA_ROTATION_WINDOW_MS - (safeNow % VARKA_ROTATION_WINDOW_MS);
}

export function formatVarkaCountdown(remainingMs, lang = "es") {
  const totalSec = Math.max(0, Math.ceil((Number(remainingMs) || 0) / 1000));
  const hours = Math.floor(totalSec / 3600);
  const mins = Math.floor((totalSec % 3600) / 60);
  const isEn = String(lang).startsWith("en");
  if (hours > 0) return `${hours}h ${String(mins).padStart(2, "0")}m`;
  if (mins > 0) return `${mins}m`;
  return isEn ? "<1m" : "<1m";
}

export function getOptimisticSendClass(msg) {
  if (!msg) return "";
  if (msg._localQueuedOffline) return " is-send-failed is-queued-offline";
  if (msg._localFailed) return " is-send-failed";
  if (msg._localPending) return " is-optimistic-sending";
  return "";
}

export function buildReplyPreview(msg, lang = "es") {
  if (!msg) return "";
  const isEn = String(lang).startsWith("en");
  if (msg.msgType === "voice") {
    const sec = Math.max(1, Number(msg.audioDurationSec) || 1);
    return isEn ? `🎙️ Voice note (${sec}s)` : `🎙️ Nota de voz (${sec}s)`;
  }
  if (msg.imageBase64) {
    return `🎨 NoteIt: ${String(msg.messageText || "").slice(0, 50)}`;
  }
  if (msg.msgType === "sticker" && msg.stickerEmoji) {
    return `${msg.stickerEmoji} Sticker`;
  }
  const cleaned = String(msg.messageText || "")
    .replace(/^\[CARTA_ROMANTICA\]:/, "")
    .replace(/^\[DUELO_PREGUNTAS\]:/, "")
    .replace(/^\[VARKA(?:_AI)?\]:?/i, "")
    .replace(/\*{2,}|_{2,}|`+/g, "")
    .replace(/\*/g, "")
    .replace(/^\s*#{1,6}\s+/gm, "")
    .trim();
  return cleaned.slice(0, 80) || (isEn ? "Message" : "Mensaje");
}

export function isSameCalendarDay(aMs, bMs) {
  if (!aMs && !bMs) return true;
  if (!aMs || !bMs) return false;
  const a = new Date(aMs);
  const b = new Date(bMs);
  return a.getFullYear() === b.getFullYear() &&
    a.getMonth() === b.getMonth() &&
    a.getDate() === b.getDate();
}

export function formatChatDateHeader(ms, lang = "es") {
  const isEn = String(lang).startsWith("en");
  if (!ms) return isEn ? "Today" : "Hoy";
  const now = Date.now();
  if (isSameCalendarDay(ms, now)) return isEn ? "Today" : "Hoy";
  const yesterday = now - 86400000;
  if (isSameCalendarDay(ms, yesterday)) return isEn ? "Yesterday" : "Ayer";
  try {
    return new Date(ms).toLocaleDateString(lang || "es", {
      day: "2-digit",
      month: "short",
      year: "numeric"
    });
  } catch {
    return new Date(ms).toLocaleDateString("es-ES");
  }
}

export function formatLastSeen(lastActiveAtMillis, lang = "es") {
  const isEn = String(lang).startsWith("en");
  const diffMs = Math.max(0, Date.now() - Number(lastActiveAtMillis || 0));
  const mins = Math.floor(diffMs / 60000);
  if (mins < 1) return isEn ? "just now" : "hace un momento";
  if (mins < 60) return isEn ? `${mins} min ago` : `hace ${mins} min`;
  try {
    if (mins < 1440) {
      return new Date(lastActiveAtMillis).toLocaleTimeString(lang || "es", {
        hour: "2-digit",
        minute: "2-digit"
      });
    }
    return new Date(lastActiveAtMillis).toLocaleDateString(lang || "es", {
      day: "2-digit",
      month: "short"
    });
  } catch {
    return "";
  }
}

export function sanitizeBase64(raw) {
  if (typeof raw !== "string") return "";
  return raw.replace(/\s+/g, "").replace(/[^A-Za-z0-9+/=]/g, "");
}

export function base64ToUint8Array(base64) {
  const clean = sanitizeBase64(base64);
  if (!clean) return new Uint8Array(0);
  const bin = atob(clean);
  const bytes = new Uint8Array(bin.length);
  for (let i = 0; i < bin.length; i++) bytes[i] = bin.charCodeAt(i);
  return bytes;
}

export function detectAudioMime(bytes) {
  if (!bytes || bytes.length < 4) return "audio/mp4";
  // MP4 / M4A: bytes 4..7 == "ftyp"
  if (bytes.length >= 8 &&
    bytes[4] === 0x66 && bytes[5] === 0x74 && bytes[6] === 0x79 && bytes[7] === 0x70) {
    return "audio/mp4";
  }
  // WebM / Matroska EBML header: 1A 45 DF A3
  if (bytes[0] === 0x1a && bytes[1] === 0x45 && bytes[2] === 0xdf && bytes[3] === 0xa3) {
    return "audio/webm";
  }
  // Ogg: "OggS"
  if (bytes[0] === 0x4f && bytes[1] === 0x67 && bytes[2] === 0x67 && bytes[3] === 0x53) {
    return "audio/ogg";
  }
  // WAV: "RIFF"
  if (bytes[0] === 0x52 && bytes[1] === 0x49 && bytes[2] === 0x46 && bytes[3] === 0x46) {
    return "audio/wav";
  }
  // MP3: "ID3" or frame sync FF Fx
  if ((bytes[0] === 0x49 && bytes[1] === 0x44 && bytes[2] === 0x33) ||
    (bytes[0] === 0xff && (bytes[1] & 0xe0) === 0xe0)) {
    return "audio/mpeg";
  }
  return "audio/mp4";
}

function arrayBufferToBase64(buffer) {
  const bytes = new Uint8Array(buffer);
  const chunkSize = 0x8000;
  let binary = "";
  for (let i = 0; i < bytes.length; i += chunkSize) {
    binary += String.fromCharCode(...bytes.subarray(i, i + chunkSize));
  }
  return btoa(binary);
}

export function pickRecorderMimeType() {
  if (typeof MediaRecorder === "undefined") return "";
  const candidates = [
    "audio/mp4;codecs=mp4a.40.2",
    "audio/mp4",
    "audio/aac",
    "audio/webm;codecs=opus",
    "audio/webm"
  ];
  if (typeof MediaRecorder.isTypeSupported !== "function") return "";
  for (const mime of candidates) {
    try {
      if (MediaRecorder.isTypeSupported(mime)) return mime;
    } catch {
      // ignore
    }
  }
  return "";
}

export class WebVoiceRecorder {
  constructor() {
    this.mediaRecorder = null;
    this.stream = null;
    this.chunks = [];
    this.mimeType = "";
    this.startMs = 0;
    this.timerId = null;
    this.maxTimerId = null;
    this.onTick = null;
    this.onAutoStop = null;
    this.stopping = false;
  }

  get isRecording() {
    return Boolean(this.mediaRecorder && this.mediaRecorder.state === "recording");
  }

  isSupported() {
    return Boolean(
      typeof navigator !== "undefined" &&
      navigator.mediaDevices &&
      typeof navigator.mediaDevices.getUserMedia === "function" &&
      typeof MediaRecorder !== "undefined"
    );
  }

  async start({ onTick, onAutoStop } = {}) {
    this.stopSilently();
    if (!this.isSupported()) {
      return { ok: false, reason: "unsupported" };
    }
    this.onTick = onTick || null;
    this.onAutoStop = onAutoStop || null;
    try {
      const stream = await navigator.mediaDevices.getUserMedia({
        audio: {
          echoCancellation: true,
          noiseSuppression: true
        }
      });
      this.stream = stream;
      const mimeType = pickRecorderMimeType();
      const opts = { audioBitsPerSecond: 32000 };
      if (mimeType) opts.mimeType = mimeType;

      let recorder;
      try {
        recorder = new MediaRecorder(stream, opts);
      } catch {
        recorder = new MediaRecorder(stream);
      }

      this.mediaRecorder = recorder;
      this.mimeType = recorder.mimeType || mimeType || "audio/mp4";
      this.chunks = [];
      this.startMs = Date.now();
      this.stopping = false;

      recorder.ondataavailable = (ev) => {
        if (ev.data && ev.data.size > 0) this.chunks.push(ev.data);
      };

      recorder.start(250);

      this.timerId = setInterval(() => {
        const sec = Math.min(MAX_VOICE_DURATION_SEC, Math.floor((Date.now() - this.startMs) / 1000));
        if (this.onTick) this.onTick(sec);
      }, 250);

      this.maxTimerId = setTimeout(() => {
        if (this.isRecording && this.onAutoStop) {
          this.onAutoStop();
        }
      }, MAX_VOICE_DURATION_SEC * 1000);

      return { ok: true, mimeType: this.mimeType };
    } catch (err) {
      this.stopSilently();
      const name = err?.name || "";
      if (name === "NotAllowedError" || name === "PermissionDeniedError") {
        return { ok: false, reason: "permission" };
      }
      return { ok: false, reason: "open_error", error: err };
    }
  }

  stopAndEncode() {
    if (!this.mediaRecorder || this.stopping) return Promise.resolve(null);
    this.stopping = true;
    const recorder = this.mediaRecorder;
    const durationSec = Math.min(
      MAX_VOICE_DURATION_SEC,
      Math.max(1, Math.round((Date.now() - this.startMs) / 1000))
    );
    const mimeType = this.mimeType || recorder.mimeType || "audio/mp4";
    this._clearTimers();

    return new Promise((resolve) => {
      const finish = async () => {
        try {
          const blob = new Blob(this.chunks, { type: mimeType });
          this._cleanupStream();
          this.mediaRecorder = null;
          this.chunks = [];
          this.stopping = false;
          if (!blob.size) return resolve(null);
          const buffer = await blob.arrayBuffer();
          if (!buffer.byteLength || buffer.byteLength > MAX_VOICE_BYTES) {
            return resolve({ error: "too_large", byteLength: buffer.byteLength });
          }
          const base64 = arrayBufferToBase64(buffer);
          if (base64.length > MAX_VOICE_BASE64) {
            return resolve({ error: "too_large", byteLength: buffer.byteLength });
          }
          resolve({
            base64,
            durationSec,
            mimeType: blob.type || mimeType,
            isWebmFallback: /webm/i.test(blob.type || mimeType)
          });
        } catch {
          this._cleanupStream();
          this.mediaRecorder = null;
          this.chunks = [];
          this.stopping = false;
          resolve(null);
        }
      };

      if (recorder.state === "inactive") {
        finish();
        return;
      }
      recorder.onstop = finish;
      try {
        recorder.stop();
      } catch {
        finish();
      }
    });
  }

  stopSilently() {
    this._clearTimers();
    this.onTick = null;
    this.onAutoStop = null;
    const recorder = this.mediaRecorder;
    this.mediaRecorder = null;
    this.chunks = [];
    this.stopping = false;
    if (recorder && recorder.state !== "inactive") {
      try {
        recorder.onstop = null;
        recorder.ondataavailable = null;
        recorder.stop();
      } catch {
        // ignore
      }
    }
    this._cleanupStream();
  }

  _clearTimers() {
    if (this.timerId) {
      clearInterval(this.timerId);
      this.timerId = null;
    }
    if (this.maxTimerId) {
      clearTimeout(this.maxTimerId);
      this.maxTimerId = null;
    }
  }

  _cleanupStream() {
    if (this.stream) {
      try {
        this.stream.getTracks().forEach((t) => t.stop());
      } catch {
        // ignore
      }
      this.stream = null;
    }
  }
}

export class WebVoicePlayer {
  constructor() {
    this.audio = null;
    this.blobUrl = null;
    this.currentId = null;
  }

  playBase64(messageId, base64Audio, onEnded, onError) {
    this.stop();
    try {
      const bytes = base64ToUint8Array(base64Audio);
      if (!bytes.length) throw new Error("empty_audio");
      const mime = detectAudioMime(bytes);
      const blob = new Blob([bytes], { type: mime });
      const url = URL.createObjectURL(blob);
      const audio = new Audio(url);
      audio.playsInline = true;
      this.audio = audio;
      this.blobUrl = url;
      this.currentId = messageId;

      audio.onended = () => {
        if (this.currentId === messageId) {
          this.stop();
          if (onEnded) onEnded();
        }
      };
      audio.onerror = () => {
        if (this.currentId === messageId) {
          this.stop();
          if (onError) onError("playback_error");
        }
      };
      const playPromise = audio.play();
      if (playPromise && typeof playPromise.catch === "function") {
        playPromise.catch(() => {
          if (this.currentId === messageId) {
            this.stop();
            if (onError) onError("autoplay_or_codec");
          }
        });
      }
      return true;
    } catch {
      this.stop();
      if (onError) onError("decode_error");
      return false;
    }
  }

  stop() {
    const a = this.audio;
    this.audio = null;
    this.currentId = null;
    if (a) {
      try {
        a.onended = null;
        a.onerror = null;
        a.pause();
        a.src = "";
      } catch {
        // ignore
      }
    }
    if (this.blobUrl) {
      try {
        URL.revokeObjectURL(this.blobUrl);
      } catch {
        // ignore
      }
      this.blobUrl = null;
    }
  }
}
