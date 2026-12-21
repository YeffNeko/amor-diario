import { getApps } from "https://www.gstatic.com/firebasejs/11.1.0/firebase-app.js";
import { getAuth, onAuthStateChanged } from "https://www.gstatic.com/firebasejs/11.1.0/firebase-auth.js";
import { getFirestore, doc, collection, query, where, onSnapshot, getDoc, setDoc, serverTimestamp } from "https://www.gstatic.com/firebasejs/11.1.0/firebase-firestore.js";

let db, me, stops = [], arts = [];
const make = (tag, css = "", text = "", cls = "") => {
  const e = document.createElement(tag);
  if (cls) e.className = cls;
  if (css) e.style.cssText = css;
  if (text) e.textContent = text;
  return e;
};
const btn = (text, fn, variant = "") => {
  const b = make(
    "button",
    "padding:12px 16px;min-height:44px;font-weight:700;cursor:pointer",
    text,
    `amor-draw-btn${variant ? " " + variant : ""}`
  );
  b.type = "button";
  b.onclick = fn;
  return b;
};

const sfx = (key) => window.AmorEffects?.playSound?.(key);
const pulse = () => window.AmorEffects?.triggerHeartPulse?.();
const open = btn("🎨 Dibujar", () => { sfx("CARD_OPEN"); panel.style.display = "flex"; clear(); }, "ghost");
open.style.display = "none";
const panel = make(
  "div",
  "position:fixed;inset:0;z-index:998;display:none;flex-direction:column;align-items:center;gap:12px;padding:calc(16px + env(safe-area-inset-top)) 16px calc(30px + env(safe-area-inset-bottom));overflow:auto",
  "",
  "amor-draw-panel"
);
const card = make(
  "div",
  "width:min(100%,460px);padding:18px 16px;display:flex;flex-direction:column;align-items:center;gap:12px;box-sizing:border-box",
  "",
  "amor-draw-card"
);
const heading = make("h3", "margin:0;font-size:1.25rem", "🎨 Dibujo NoteIt", "amor-draw-title");
const canvas = make("canvas", "width:min(100%,420px);aspect-ratio:1;flex:none;touch-action:none", "", "amor-draw-canvas");
canvas.width = canvas.height = 540;
const color = make("input", "width:56px;height:44px;border-radius:12px;cursor:pointer;border:1.5px solid var(--border-strong);background:var(--surface)");
color.type = "color"; color.value = "#d6204e";
const row = make("div", "display:flex;gap:8px;flex-wrap:wrap;justify-content:center;align-items:center");
const galleryTitle = make("h3", "margin:6px 0 0;font-size:1.05rem", "Dibujos recientes", "amor-draw-title");
const gallery = make("div", "display:flex;gap:8px;flex-wrap:wrap;justify-content:center");
const g = canvas.getContext("2d");
const clear = () => { g.fillStyle = "#fff"; g.fillRect(0, 0, 540, 540); };

let last = null;
const point = (e) => { const r = canvas.getBoundingClientRect(); return [(e.clientX - r.left) * 540 / r.width, (e.clientY - r.top) * 540 / r.height]; };
const line = (to) => { g.strokeStyle = color.value; g.lineWidth = 8; g.lineCap = "round"; g.beginPath(); g.moveTo(...last); g.lineTo(...to); g.stroke(); last = to; };
canvas.onpointerdown = (e) => { canvas.setPointerCapture(e.pointerId); last = point(e); line(last); };
canvas.onpointermove = (e) => { if (last) line(point(e)); };
canvas.onpointerup = canvas.onpointercancel = () => { last = null; };

async function send() {
  if (!me || !db) {
    alert("Inicia sesión primero para enviar un dibujo.");
    return;
  }
  try {
    const userSnap = await getDoc(doc(db, "users", me.uid));
    const coupleId = (userSnap.data()?.coupleId || "").trim().toLowerCase();
    if (!coupleId) {
      alert("Primero vincula tu pareja para poder enviar dibujos.");
      return;
    }
    const coupleSnap = await getDoc(doc(db, "couples", coupleId));
    const rawMembers = coupleSnap.exists() ? coupleSnap.data()?.memberUids : null;
    const members = Array.isArray(rawMembers) ? rawMembers.filter(Boolean).slice(0, 2) : [];
    if (members.length === 0) {
      alert("La sala de pareja aún no existe o no tiene miembros vinculados.");
      return;
    }
    const id = "msg_" + crypto.randomUUID().replaceAll("-", "").slice(0, 20);
    await setDoc(doc(db, "couples", coupleId, "messages", id), {
      coupleId, senderUid: me.uid, senderName: (me.displayName || "Tú").slice(0, 60), memberUids: members,
      messageText: "🎨 Dibujo NoteIt", msgType: "noteit", imageBase64: canvas.toDataURL("image/jpeg", 0.7).split(",")[1],
      heartReaction: false, createdAt: serverTimestamp(), updatedAt: serverTimestamp()
    });
    clear();
    sfx("MSG_SENT");
    pulse();
    alert("Dibujo enviado 💗");
  } catch (e) { console.warn(e); sfx("ERROR"); alert("No se pudo enviar: " + (e?.code ? `[${e.code}] ` : "") + (e?.message || e)); }
}

row.append(color, btn("Borrar", () => { sfx("TAP"); clear(); }, "ghost"), btn("Enviar", send), btn("Cerrar", () => { sfx("TAP"); panel.style.display = "none"; }, "ghost"));
card.append(heading, canvas, row, galleryTitle, gallery);
panel.append(card);
const dockItems = document.getElementById("dock-items");
if (dockItems) dockItems.append(open);
document.body.append(panel);

window.AmorDibujo = {
  isReady: () => Boolean(me && db),
  open: () => {
    if (!me || !db) return false;
    sfx("CARD_OPEN");
    panel.style.display = "flex";
    clear();
    return true;
  }
};

async function watch(user) {
  stops.forEach((s) => s()); stops = []; me = user; open.style.display = panel.style.display = "none"; gallery.replaceChildren();
  if (!user) return;
  stops.push(onSnapshot(doc(db, "users", user.uid), (u) => {
    const id = (u.data()?.coupleId || "").trim();
    if (!id || open.style.display === "block") return;
    open.style.display = "block";
    stops.push(onSnapshot(query(collection(db, "couples", id, "messages"), where("memberUids", "array-contains", user.uid)), (snap) => {
      arts = snap.docs.map((d) => d.data()).filter((m) => m.imageBase64)
        .sort((a, b) => (b.createdAt?.seconds || Infinity) - (a.createdAt?.seconds || Infinity)).slice(0, 8);
      gallery.replaceChildren(...arts.map((m) => { const i = make("img", "width:136px", "", "amor-draw-img"); i.alt = "Dibujo de " + m.senderName; i.src = "data:image/jpeg;base64," + m.imageBase64; return i; }));
    }));
  }));
}

const wait = setInterval(() => {
  const app = getApps()[0];
  if (!app) return;
  clearInterval(wait);
  db = getFirestore(app, "ai-studio-android-amordiar-1a8c6604-314f-4792-bf00-a9ec158ac92f");
  onAuthStateChanged(getAuth(app), watch);
}, 500);
