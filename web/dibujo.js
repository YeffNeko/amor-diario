import { getApps } from "https://www.gstatic.com/firebasejs/11.1.0/firebase-app.js";
import { getAuth, onAuthStateChanged } from "https://www.gstatic.com/firebasejs/11.1.0/firebase-auth.js";
import { getFirestore, doc, collection, query, where, onSnapshot, getDoc, setDoc, serverTimestamp } from "https://www.gstatic.com/firebasejs/11.1.0/firebase-firestore.js";

const CACHE_KEY_PREFIX = "amor_diario_noteit_cache_v1_";
const MAX_CACHE_ITEMS = 12;
const MAX_UNDO_STEPS = 14;
const CANVAS_SIZE = 540;
const BRUSH_SIZES = [
  { key: "fine", label: "Fino", width: 5 },
  { key: "medium", label: "Medio", width: 10 },
  { key: "bold", label: "Grueso", width: 18 }
];

let db = null;
let me = null;
let activeCoupleId = "";
let stops = [];
let galleryMap = new Map();
let undoStack = [];
let brushWidth = 10;
let isSending = false;
let hasDraft = false;
let lastLoadedUid = "";

const prefersReducedMotion = () => {
  try {
    return Boolean(window.matchMedia?.("(prefers-reduced-motion: reduce)")?.matches) ||
      document.documentElement.dataset.animations === "off";
  } catch {
    return false;
  }
};

const sfx = (key) => {
  try {
    if (localStorage.getItem("amor_diario_muted") === "true" || localStorage.getItem("sound_muted") === "true") {
      return;
    }
  } catch {
    // ignore
  }
  window.AmorEffects?.playSound?.(key);
};

const pulse = () => {
  if (!prefersReducedMotion()) {
    window.AmorEffects?.triggerHeartPulse?.();
  }
};

const make = (tag, css = "", text = "", cls = "") => {
  const e = document.createElement(tag);
  if (cls) e.className = cls;
  if (css) e.style.cssText = css;
  if (text) e.textContent = text;
  return e;
};

const btn = (text, fn, variant = "", aria = "") => {
  const b = make("button", "", text, `amor-draw-btn${variant ? " " + variant : ""}`);
  b.type = "button";
  if (aria) b.setAttribute("aria-label", aria);
  b.onclick = fn;
  return b;
};

const openBtn = btn("🎨 Dibujar", () => openStudio(), "ghost", "Abrir estudio NoteIt");
openBtn.style.display = "none";

const panel = make("div", "", "", "amor-draw-panel");
panel.setAttribute("role", "dialog");
panel.setAttribute("aria-modal", "true");
panel.setAttribute("aria-label", "Estudio NoteIt");
panel.style.display = "none";

const card = make("div", "", "", "amor-draw-card");

const headerRow = make("div", "", "", "amor-draw-header");
const titleWrap = make("div", "", "", "amor-draw-title-wrap");
const heading = make("h3", "", "🎨 Estudio NoteIt", "amor-draw-title");
const subtitle = make("p", "", "Dibuja o deja una nota rápida para tu pareja.", "amor-draw-sub");
titleWrap.append(heading, subtitle);
const closeTopBtn = btn("✕", () => closeStudio(), "ghost amor-draw-icon-btn", "Cerrar NoteIt");
headerRow.append(titleWrap, closeTopBtn);

const statusBanner = make("div", "", "", "amor-draw-status");
statusBanner.setAttribute("role", "status");
statusBanner.setAttribute("aria-live", "polite");
statusBanner.style.display = "none";

let statusTimer = null;
function setStatus(message, tone = "info", autoHideMs = 0) {
  if (statusTimer) {
    clearTimeout(statusTimer);
    statusTimer = null;
  }
  if (!message) {
    statusBanner.style.display = "none";
    statusBanner.textContent = "";
    return;
  }
  statusBanner.textContent = message;
  statusBanner.dataset.tone = tone;
  statusBanner.style.display = "block";
  if (autoHideMs > 0) {
    statusTimer = setTimeout(() => {
      statusBanner.style.display = "none";
    }, autoHideMs);
  }
}

const canvasWrap = make("div", "", "", "amor-draw-canvas-wrap");
const canvas = make("canvas", "", "", "amor-draw-canvas");
canvas.width = CANVAS_SIZE;
canvas.height = CANVAS_SIZE;
canvas.setAttribute("aria-label", "Lienzo de dibujo NoteIt");
const captionPreview = make("div", "", "", "amor-draw-caption-preview");
captionPreview.style.display = "none";
canvasWrap.append(canvas, captionPreview);

const toolsRow = make("div", "", "", "amor-draw-row");
const color = make("input", "", "", "amor-draw-color");
color.type = "color";
color.value = "#d6204e";
color.setAttribute("aria-label", "Color del pincel");

const brushRow = make("div", "", "", "amor-draw-brush-row");
const brushButtons = BRUSH_SIZES.map((spec) => {
  const b = btn(spec.label, () => {
    sfx("CHIP_SELECT");
    brushWidth = spec.width;
    updateBrushButtons();
  }, "ghost amor-draw-chip", `Grosor ${spec.label}`);
  b.dataset.width = String(spec.width);
  return b;
});
function updateBrushButtons() {
  brushButtons.forEach((b) => {
    const active = Number(b.dataset.width) === brushWidth;
    b.classList.toggle("active", active);
    b.setAttribute("aria-pressed", active ? "true" : "false");
  });
}
brushRow.append(...brushButtons);
updateBrushButtons();

const captionInput = make("input", "", "", "amor-draw-input");
captionInput.type = "text";
captionInput.maxLength = 60;
captionInput.placeholder = "Nota corta opcional (máx. 60 caracteres)";
captionInput.setAttribute("aria-label", "Nota corta del dibujo");
captionInput.addEventListener("input", () => {
  const val = captionInput.value.trim();
  captionPreview.textContent = val;
  captionPreview.style.display = val ? "block" : "none";
  if (val) hasDraft = true;
});

const undoBtn = btn("↶ Deshacer", () => {
  if (!undoStack.length) {
    setStatus("No hay trazos para deshacer.", "info", 2200);
    return;
  }
  sfx("TAP");
  const prev = undoStack.pop();
  if (prev) g.putImageData(prev, 0, 0);
  updateUndoButton();
}, "ghost", "Deshacer último trazo");

const clearBtn = btn("Limpiar", () => {
  sfx("TAP");
  clearCanvas(true);
  setStatus("Lienzo limpio.", "info", 1800);
}, "ghost", "Limpiar lienzo");

const sendBtn = btn("Enviar", sendDrawing, "", "Enviar dibujo NoteIt");
const actionsRow = make("div", "", "", "amor-draw-actions");
actionsRow.append(undoBtn, clearBtn, sendBtn);

toolsRow.append(color, brushRow);

const galleryHeader = make("div", "", "", "amor-draw-gallery-head");
const galleryTitle = make("h4", "", "Dibujos recientes", "amor-draw-title");
const galleryMeta = make("span", "", "", "amor-draw-sub");
galleryHeader.append(galleryTitle, galleryMeta);

const gallery = make("div", "", "", "amor-draw-gallery");

const g = canvas.getContext("2d", { willReadFrequently: true });

function updateUndoButton() {
  undoBtn.disabled = undoStack.length === 0 || isSending;
}

function fillBlankCanvas() {
  g.fillStyle = "#ffffff";
  g.fillRect(0, 0, CANVAS_SIZE, CANVAS_SIZE);
}

function clearCanvas(resetCaption = false) {
  undoStack = [];
  fillBlankCanvas();
  hasDraft = false;
  if (resetCaption) {
    captionInput.value = "";
    captionPreview.textContent = "";
    captionPreview.style.display = "none";
  }
  updateUndoButton();
}

function pushUndoSnapshot() {
  try {
    const snap = g.getImageData(0, 0, CANVAS_SIZE, CANVAS_SIZE);
    undoStack.push(snap);
    if (undoStack.length > MAX_UNDO_STEPS) undoStack.shift();
    updateUndoButton();
  } catch {
    // ignore canvas snapshot issues
  }
}

fillBlankCanvas();
updateUndoButton();

let last = null;
const point = (e) => {
  const r = canvas.getBoundingClientRect();
  return [
    ((e.clientX - r.left) * CANVAS_SIZE) / Math.max(1, r.width),
    ((e.clientY - r.top) * CANVAS_SIZE) / Math.max(1, r.height)
  ];
};
const drawLine = (to) => {
  g.strokeStyle = color.value;
  g.lineWidth = brushWidth;
  g.lineCap = "round";
  g.lineJoin = "round";
  g.beginPath();
  g.moveTo(...last);
  g.lineTo(...to);
  g.stroke();
  last = to;
};

canvas.addEventListener("pointerdown", (e) => {
  if (isSending) return;
  canvas.setPointerCapture(e.pointerId);
  pushUndoSnapshot();
  hasDraft = true;
  last = point(e);
  drawLine(last);
});
canvas.addEventListener("pointermove", (e) => {
  if (!last || isSending) return;
  drawLine(point(e));
});
const stopDrawing = () => {
  last = null;
};
canvas.addEventListener("pointerup", stopDrawing);
canvas.addEventListener("pointercancel", stopDrawing);

function cacheKeyFor(uid) {
  return `${CACHE_KEY_PREFIX}${String(uid || "anon").replace(/[^a-zA-Z0-9_-]/g, "_").slice(0, 64)}`;
}

function normalizeDoc(id, raw) {
  if (!raw || typeof raw !== "object") return null;
  const img = typeof raw.imageBase64 === "string" ? raw.imageBase64.replace(/^data:image\/[^;]+;base64,/, "").trim() : "";
  if (!img) return null;
  const seconds = Number(raw.createdAt?.seconds || raw.updatedAt?.seconds || 0);
  const ms = Number(raw.createdAtMs || (seconds > 0 ? seconds * 1000 : 0) || Date.now());
  return {
    id: String(id || raw.id || `noteit_${ms}`),
    senderUid: String(raw.senderUid || ""),
    senderName: String(raw.senderName || "Pareja").slice(0, 40),
    messageText: String(raw.messageText || "🎨 Dibujo NoteIt").slice(0, 90),
    imageBase64: img.slice(0, 260000),
    heartReaction: Boolean(raw.heartReaction),
    deliveryState: raw.deliveryState === "pending" ? "pending" : "sent",
    createdAtMs: ms
  };
}

function loadGalleryCache(uid) {
  galleryMap.clear();
  try {
    const raw = localStorage.getItem(cacheKeyFor(uid));
    if (!raw) return;
    const parsed = JSON.parse(raw);
    if (!Array.isArray(parsed)) return;
    parsed.forEach((item) => {
      const clean = normalizeDoc(item?.id, item);
      if (clean) galleryMap.set(clean.id, clean);
    });
  } catch {
    // ignore corrupt cache
  }
  renderGallery("Caché local");
}

function persistGalleryCache(uid) {
  if (!uid) return;
  try {
    const items = Array.from(galleryMap.values())
      .sort((a, b) => (b.createdAtMs || 0) - (a.createdAtMs || 0))
      .slice(0, MAX_CACHE_ITEMS);
    localStorage.setItem(cacheKeyFor(uid), JSON.stringify(items));
  } catch {
    // ignore storage quota errors
  }
}

function formatShortTime(ms) {
  if (!ms) return "";
  try {
    return new Date(ms).toLocaleTimeString([], { hour: "2-digit", minute: "2-digit" });
  } catch {
    return "";
  }
}

function loadDrawingIntoCanvas(item) {
  if (!item?.imageBase64) return;
  const img = new Image();
  img.onload = () => {
    pushUndoSnapshot();
    fillBlankCanvas();
    const scale = Math.min(CANVAS_SIZE / img.width, CANVAS_SIZE / img.height);
    const dw = img.width * scale;
    const dh = img.height * scale;
    g.drawImage(img, (CANVAS_SIZE - dw) / 2, (CANVAS_SIZE - dh) / 2, dw, dh);
    const cleanText = item.messageText.replace(/^🎨\s*(Dibujo NoteIt|NoteIt):\s*/i, "").replace(/^🎨\s*Dibujo NoteIt$/i, "").trim();
    if (cleanText) {
      captionInput.value = cleanText.slice(0, 60);
      captionPreview.textContent = captionInput.value;
      captionPreview.style.display = "block";
    }
    hasDraft = true;
    sfx("TAP");
    setStatus("Dibujo cargado en el lienzo para editar.", "info", 2400);
  };
  img.onerror = () => {
    sfx("ERROR");
    setStatus("No se pudo cargar ese dibujo.", "error", 3000);
  };
  img.src = `data:image/jpeg;base64,${item.imageBase64}`;
}

function renderGallery(sourceLabel = "") {
  const items = Array.from(galleryMap.values())
    .sort((a, b) => (b.createdAtMs || 0) - (a.createdAtMs || 0))
    .slice(0, 8);

  galleryMeta.textContent = items.length
    ? `${items.length}${sourceLabel ? " · " + sourceLabel : ""}`
    : (!navigator.onLine ? "Sin conexión" : "Vacío");

  if (!items.length) {
    const empty = make("p", "", "Aún no hay dibujos guardados. ¡Envía el primero!", "amor-draw-empty");
    gallery.replaceChildren(empty);
    return;
  }

  const nodes = items.map((m) => {
    const tile = make("button", "", "", "amor-draw-tile");
    tile.type = "button";
    tile.title = "Toca para cargar este dibujo en el lienzo";
    tile.onclick = () => loadDrawingIntoCanvas(m);

    const img = make("img", "", "", "amor-draw-img");
    img.alt = `Dibujo de ${m.senderName}`;
    img.src = `data:image/jpeg;base64,${m.imageBase64}`;
    img.loading = "lazy";

    const meta = make("div", "", "", "amor-draw-tile-meta");
    const author = make("span", "", m.senderUid === me?.uid ? "Tú" : m.senderName, "amor-draw-tile-author");
    const badges = make(
      "span",
      "",
      `${m.heartReaction ? "💗 " : ""}${m.deliveryState === "pending" ? "⏳" : "✓✓"} ${formatShortTime(m.createdAtMs)}`.trim(),
      "amor-draw-tile-status"
    );
    meta.append(author, badges);

    tile.append(img, meta);
    if (m.messageText && m.messageText !== "🎨 Dibujo NoteIt") {
      const note = make("div", "", m.messageText.replace(/^🎨\s*(Dibujo NoteIt:\s*)?/i, ""), "amor-draw-tile-note");
      tile.append(note);
    }
    return tile;
  });

  gallery.replaceChildren(...nodes);
}

function syncThemeTokens() {
  // Forces inline theme-bound transitions cleanly without rebuilding canvas or losing strokes.
  const isReduced = prefersReducedMotion();
  panel.dataset.reducedMotion = isReduced ? "true" : "false";
}

window.addEventListener("amor-theme-change", syncThemeTokens);
window.addEventListener("online", () => {
  if (panel.style.display === "flex") {
    setStatus("Conexión restaurada. Sincronizando dibujos…", "info", 2200);
  }
  renderGallery();
});
window.addEventListener("offline", () => {
  if (panel.style.display === "flex") {
    setStatus("Sin conexión. Mostrando galería en caché local.", "warn", 0);
  }
  renderGallery("Sin conexión");
});

function setBusy(busy) {
  isSending = busy;
  sendBtn.disabled = busy;
  sendBtn.textContent = busy ? "Enviando…" : "Enviar";
  clearBtn.disabled = busy;
  updateUndoButton();
}

function composeExportBase64() {
  const text = captionInput.value.trim();
  if (!text) {
    return canvas.toDataURL("image/jpeg", 0.72).split(",")[1] || "";
  }
  const off = document.createElement("canvas");
  off.width = CANVAS_SIZE;
  off.height = CANVAS_SIZE;
  const ctx = off.getContext("2d");
  ctx.drawImage(canvas, 0, 0);
  ctx.fillStyle = "rgba(0, 0, 0, 0.56)";
  const barH = 54;
  ctx.beginPath();
  ctx.roundRect(18, CANVAS_SIZE - barH - 16, CANVAS_SIZE - 36, barH, 14);
  ctx.fill();
  ctx.fillStyle = "#ffffff";
  ctx.font = "700 22px system-ui, -apple-system, sans-serif";
  ctx.textAlign = "center";
  ctx.textBaseline = "middle";
  ctx.fillText(text.slice(0, 48), CANVAS_SIZE / 2, CANVAS_SIZE - barH / 2 - 16, CANVAS_SIZE - 64);
  return off.toDataURL("image/jpeg", 0.72).split(",")[1] || "";
}

async function sendDrawing() {
  if (isSending) return;
  if (!me?.uid || !db) {
    sfx("ERROR");
    setStatus("Inicia sesión primero para enviar un dibujo.", "error");
    return;
  }
  if (!navigator.onLine) {
    sfx("ERROR");
    setStatus("Sin conexión a internet. Tu borrador sigue guardado en el lienzo.", "warn");
    return;
  }
  if (!hasDraft && undoStack.length === 0 && !captionInput.value.trim()) {
    sfx("ERROR");
    setStatus("Dibuja algo o escribe una nota corta antes de enviar.", "warn", 3000);
    return;
  }

  setBusy(true);
  setStatus("Validando vínculo y enviando…", "info");
  try {
    const userSnap = await getDoc(doc(db, "users", me.uid));
    const coupleId = String(userSnap.data()?.coupleId || "").trim().toLowerCase();
    if (!coupleId) {
      sfx("ERROR");
      setStatus("Primero vincula tu pareja para enviar dibujos NoteIt.", "error");
      return;
    }
    const coupleSnap = await getDoc(doc(db, "couples", coupleId));
    const rawMembers = coupleSnap.exists() ? coupleSnap.data()?.memberUids : null;
    const members = Array.isArray(rawMembers) ? rawMembers.filter(Boolean).slice(0, 2) : [];
    if (!members.length) {
      sfx("ERROR");
      setStatus("La sala de pareja aún no existe o no tiene miembros vinculados.", "error");
      return;
    }
    if (!members.includes(me.uid)) {
      sfx("ERROR");
      setStatus("Tu sesión (UID) no coincide con los miembros de esta pareja.", "error");
      return;
    }

    const base64 = composeExportBase64();
    if (!base64 || base64.length > 260000) {
      sfx("ERROR");
      setStatus("El dibujo es demasiado pesado. Prueba con menos trazos.", "error");
      return;
    }

    const id = "msg_" + crypto.randomUUID().replaceAll("-", "").slice(0, 20);
    const caption = captionInput.value.trim();
    const messageText = caption ? `🎨 NoteIt: ${caption}` : "🎨 Dibujo NoteIt";
    const nowMs = Date.now();

    // Optimistic local gallery entry with deduplication by ID
    const optimistic = normalizeDoc(id, {
      id,
      senderUid: me.uid,
      senderName: (me.displayName || "Tú").slice(0, 60),
      messageText,
      imageBase64: base64,
      heartReaction: false,
      deliveryState: "pending",
      createdAtMs: nowMs
    });
    if (optimistic) {
      galleryMap.set(optimistic.id, optimistic);
      renderGallery("Enviando…");
    }

    await setDoc(doc(db, "couples", coupleId, "messages", id), {
      coupleId,
      senderUid: me.uid,
      senderName: (me.displayName || "Tú").slice(0, 60),
      memberUids: members,
      messageText,
      msgType: "noteit",
      imageBase64: base64,
      heartReaction: false,
      createdAt: serverTimestamp(),
      updatedAt: serverTimestamp()
    });

    if (optimistic) {
      galleryMap.set(optimistic.id, { ...optimistic, deliveryState: "sent" });
      persistGalleryCache(me.uid);
      renderGallery("Sincronizado");
    }

    clearCanvas(true);
    sfx("MSG_SENT");
    pulse();
    setStatus("Dibujo enviado 💗", "ok", 3200);
  } catch (e) {
    console.warn("[NoteIt] send error:", e);
    sfx("ERROR");
    const code = e?.code ? `[${e.code}] ` : "";
    const msg = e?.code === "permission-denied"
      ? "Permiso denegado: verifica que tu cuenta pertenezca a esta pareja."
      : `${code}${e?.message || "Error al enviar el dibujo."}`;
    setStatus(`No se pudo enviar: ${msg}`, "error");
  } finally {
    setBusy(false);
  }
}

function openStudio() {
  if (!me || !db) {
    sfx("ERROR");
    setStatus("Inicia sesión para usar NoteIt.", "error");
    return false;
  }
  syncThemeTokens();
  sfx("CARD_OPEN");
  panel.style.display = "flex";
  if (!navigator.onLine) {
    setStatus("Sin conexión: puedes dibujar y ver tu galería en caché.", "warn");
  } else {
    setStatus("", "info");
  }
  if (!galleryMap.size) loadGalleryCache(me.uid);
  return true;
}

function closeStudio() {
  sfx("TAP");
  panel.style.display = "none";
}

panel.addEventListener("click", (e) => {
  if (e.target === panel) closeStudio();
});

card.append(headerRow, statusBanner, canvasWrap, toolsRow, captionInput, actionsRow, galleryHeader, gallery);
panel.append(card);

const dockItems = document.getElementById("dock-items");
if (dockItems) dockItems.append(openBtn);
document.body.append(panel);

window.AmorDibujo = {
  isReady: () => Boolean(me && db),
  open: openStudio
};

let stopMessages = null;
function clearListeners() {
  stops.forEach((s) => { try { s(); } catch { /* ignore */ } });
  stops = [];
  if (stopMessages) {
    try { stopMessages(); } catch { /* ignore */ }
    stopMessages = null;
  }
}

function watchUser(user) {
  clearListeners();
  me = user;
  activeCoupleId = "";
  openBtn.style.display = "none";
  panel.style.display = "none";

  if (!user) {
    lastLoadedUid = "";
    galleryMap.clear();
    gallery.replaceChildren();
    clearCanvas(true);
    return;
  }

  if (lastLoadedUid !== user.uid) {
    lastLoadedUid = user.uid;
    loadGalleryCache(user.uid);
  }

  stops.push(onSnapshot(doc(db, "users", user.uid), (u) => {
    const id = String(u.data()?.coupleId || "").trim();
    if (!id) {
      activeCoupleId = "";
      openBtn.style.display = "none";
      if (stopMessages) {
        stopMessages();
        stopMessages = null;
      }
      return;
    }
    openBtn.style.display = "block";
    if (id === activeCoupleId && stopMessages) return;
    activeCoupleId = id;
    if (stopMessages) stopMessages();
    const q = query(
      collection(db, "couples", id, "messages"),
      where("memberUids", "array-contains", user.uid)
    );
    stopMessages = onSnapshot(q, (snap) => {
      const next = new Map();
      // Preserve any in-flight optimistic entries until server confirms
      galleryMap.forEach((v, k) => {
        if (v.deliveryState === "pending") next.set(k, v);
      });
      snap.docs.forEach((d) => {
        const data = d.data();
        if (!data?.imageBase64) return;
        const clean = normalizeDoc(d.id, data);
        if (clean) next.set(clean.id, { ...clean, deliveryState: "sent" });
      });
      galleryMap = next;
      persistGalleryCache(user.uid);
      renderGallery(navigator.onLine ? "Sincronizado" : "Caché");
    }, (err) => {
      console.warn("[NoteIt] snapshot error:", err);
      renderGallery("Caché local");
      if (panel.style.display === "flex") {
        setStatus("No se pudo actualizar la galería en vivo; mostrando caché local.", "warn");
      }
    });
  }, (err) => {
    console.warn("[NoteIt] user watch error:", err);
    if (panel.style.display === "flex") {
      setStatus("Sesión inválida o sin conexión al verificar tu vínculo.", "error");
    }
  }));
}

const wait = setInterval(() => {
  const app = getApps()[0];
  if (!app) return;
  clearInterval(wait);
  db = getFirestore(app, "ai-studio-android-amordiar-1a8c6604-314f-4792-bf00-a9ec158ac92f");
  onAuthStateChanged(getAuth(app), watchUser);
}, 400);
