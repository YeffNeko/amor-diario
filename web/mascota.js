import { getApps } from "https://www.gstatic.com/firebasejs/11.1.0/firebase-app.js";
import { getAuth, onAuthStateChanged } from "https://www.gstatic.com/firebasejs/11.1.0/firebase-auth.js";
import { getFirestore, doc, onSnapshot, updateDoc, serverTimestamp } from "https://www.gstatic.com/firebasejs/11.1.0/firebase-firestore.js";

const FIRESTORE_DB_ID = "ai-studio-android-amordiar-1a8c6604-314f-4792-bf00-a9ec158ac92f";
const RUNAWAY_HOURS = 48;
const DECEASED_HOURS = 96;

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
  { key: "dino", name: "Dinosaurio", emoji: "🦖" }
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

const clamp = (v, min, max) => Math.min(max, Math.max(min, Math.round(v)));

function parseUnlockedOutfits(rawCsv) {
  const set = new Set(
    String(rawCsv || "")
      .split(",")
      .map((s) => s.trim())
      .filter(Boolean)
  );
  set.add("crown");
  set.add("bow");
  return set;
}

// Exact mirror of PetLifecycleHelper.compute() in Android LoveModels.kt
function computePet(room, nowMs = Date.now()) {
  const safe = room || {};
  const species = SPECIES_MAP[safe.petSpecies] || SPECIES_MAP.chick;
  const outfit = OUTFIT_MAP[safe.petOutfit] || OUTFIT_MAP.crown;
  const lastFed =
    (typeof safe.petLastFedAtMillis === "number" && safe.petLastFedAtMillis > 0
      ? safe.petLastFedAtMillis
      : null) ??
    safe.updatedAt?.toMillis?.() ??
    nowMs;
  const elapsedHours = Math.floor(Math.max(0, nowMs - lastFed) / 3600000);
  const effectiveHunger = clamp((safe.petHunger ?? 80) - elapsedHours * 2, 0, 100);
  const effectiveHappiness = clamp((safe.petHappiness ?? 80) - Math.floor(elapsedHours * 1.2), 0, 100);
  const effectiveEnergy = clamp(safe.petEnergy ?? 80, 0, 100);

  let status = "active";
  if (safe.petStatus === "deceased" || elapsedHours >= DECEASED_HOURS) status = "deceased";
  else if (safe.petStatus === "runaway" || elapsedHours >= RUNAWAY_HOURS) status = "runaway";
  else if (effectiveHunger < 25 || elapsedHours >= 24) status = "hungry";

  return {
    species,
    outfit,
    petName: String(safe.petName || "").trim() || species.name,
    effectiveHunger,
    effectiveHappiness,
    effectiveEnergy,
    status,
    elapsedHours,
    hoursUntilRunaway: Math.max(0, RUNAWAY_HOURS - elapsedHours),
    hoursUntilDeceased: Math.max(0, DECEASED_HOURS - elapsedHours),
    unlockedOutfits: parseUnlockedOutfits(safe.petUnlockedOutfits)
  };
}

let db = null;
let stops = [];
let pet = null;
let ref = null;
let busy = false;
let notice = null; // { kind: "ok"|"err", text: string }
let adoptOpen = false;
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
  const b = make(
    "button",
    "padding:12px 16px;min-height:46px;font-weight:700;font-size:0.95rem",
    text,
    `amor-pet-btn ${variant}`
  );
  b.type = "button";
  b.onclick = fn;
  return b;
};

const sfx = (key) => window.AmorEffects?.playSound?.(key);
const pulse = () => window.AmorEffects?.triggerHeartPulse?.();
let hopTimer = 0;
function triggerHop() {
  const el = card.querySelector(".amor-pet-face");
  if (!el) return;
  el.classList.remove("is-hop");
  void el.offsetWidth;
  el.classList.add("is-hop");
  if (hopTimer) clearTimeout(hopTimer);
  hopTimer = setTimeout(() => el.classList.remove("is-hop"), 440);
}

const open = mkBtn("🐾 Mascota", () => {
  sfx("CARD_OPEN");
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
  "width:100%;max-width:460px;padding:22px 18px;display:flex;flex-direction:column;align-items:center;gap:14px;text-align:center;margin:auto 0;box-sizing:border-box",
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

async function care(changes, stamp, okMsg, effectKey = "SUCCESS") {
  if (!ref || busy || !pet) return;
  busy = true;
  renderPanel();
  try {
    await updateDoc(ref, {
      ...changes,
      [stamp]: Date.now(),
      updatedAt: serverTimestamp()
    });
    sfx(effectKey);
    pulse();
    if (okMsg) showNotice("ok", okMsg);
    requestAnimationFrame(triggerHop);
  } catch (e) {
    console.warn("No se pudo cuidar a la mascota:", e);
    sfx("ERROR");
    showNotice("err", `No se pudo cuidar a la mascota: ${e?.message || "Error de conexión."}`);
  } finally {
    busy = false;
    renderPanel();
  }
}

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
    // Exact payload matching Android LoveViewModel.updatePet(resetLifecycle = true)
    // and LoveRepository.updatePet() (firestore.rules compliant)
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
    adoptOpen = false;
    draftInitialized = false;
    sfx("SUCCESS");
    pulse();
    showNotice("ok", `¡Adoptaron de nuevo a ${cleanName} con todo su amor! 🥚💖`);
    requestAnimationFrame(triggerHop);
  } catch (e) {
    console.warn("No se pudo adoptar la mascota:", e);
    sfx("ERROR");
    showNotice("err", `No se pudo adoptar: ${e?.message || "Error de conexión."}`);
  } finally {
    busy = false;
    renderPanel();
  }
}

function renderAdoptForm(computed) {
  if (!draftInitialized) {
    draftSpecies = computed.species.key;
    draftOutfit = computed.unlockedOutfits.has(computed.outfit.key) ? computed.outfit.key : "crown";
    draftName = computed.petName;
    draftInitialized = true;
  }

  const wrap = make(
    "div",
    "width:100%;padding:14px;display:flex;flex-direction:column;gap:12px;text-align:left;box-sizing:border-box",
    "",
    "amor-pet-subcard"
  );

  const heading = make(
    "div",
    "font-weight:800;font-size:1rem;text-align:center",
    "Adoptar nuevo compañero 🥚",
    "amor-pet-title"
  );

  // Name input
  const nameLabel = make("label", "font-size:0.84rem;font-weight:700", "Nombre de la mascota", "amor-pet-sub");
  const nameInput = make(
    "input",
    "width:100%;box-sizing:border-box;padding:12px 14px;font-size:16px;outline:none",
    "",
    "amor-pet-input"
  );
  nameInput.type = "text";
  nameInput.maxLength = 40;
  nameInput.placeholder = (SPECIES_MAP[draftSpecies] || SPECIES_MAP.chick).name;
  nameInput.value = draftName;
  nameInput.oninput = (e) => {
    draftName = e.target.value;
  };

  // Species picker (all 14 Android species)
  const spLabel = make("div", "font-size:0.84rem;font-weight:700", "Elige especie", "amor-pet-sub");
  const spGrid = make("div", "display:grid;grid-template-columns:repeat(auto-fill,minmax(92px,1fr));gap:8px");
  for (const sp of SPECIES) {
    const active = draftSpecies === sp.key;
    const chip = make(
      "button",
      `padding:8px 6px;min-height:48px;font-size:0.8rem;font-weight:${active ? "800" : "600"};cursor:pointer;display:flex;flex-direction:column;align-items:center;justify-content:center;gap:2px`,
      "",
      `amor-pet-chip${active ? " active" : ""}`
    );
    chip.type = "button";
    chip.append(make("span", "font-size:1.35rem", sp.emoji), make("span", "", sp.name));
    chip.onclick = () => {
      sfx("CHIP_SELECT");
      draftSpecies = sp.key;
      renderPanel();
    };
    spGrid.append(chip);
  }

  // Unlocked outfits picker
  const unlockedList = OUTFITS.filter((o) => computed.unlockedOutfits.has(o.key));
  const outLabel = make("div", "font-size:0.84rem;font-weight:700", "Accesorio desbloqueado", "amor-pet-sub");
  const outRow = make("div", "display:flex;flex-wrap:wrap;gap:6px");
  for (const o of unlockedList) {
    const active = draftOutfit === o.key;
    const chip = make(
      "button",
      "padding:7px 12px;min-height:40px;font-size:0.8rem;font-weight:700;cursor:pointer",
      `${o.emoji} ${o.name}`,
      `amor-pet-chip${active ? " active" : ""}`
    );
    chip.type = "button";
    chip.onclick = () => {
      sfx("CHIP_SELECT");
      draftOutfit = o.key;
      renderPanel();
    };
    outRow.append(chip);
  }

  const actions = make("div", "display:flex;flex-wrap:wrap;gap:8px;justify-content:center;margin-top:4px");
  const confirmBtn = mkBtn(
    busy ? "Adoptando..." : "🥚 Adoptar ahora",
    () => adoptNewPet(draftSpecies, draftName, draftOutfit),
    "primary"
  );
  confirmBtn.disabled = busy;
  const cancelBtn = mkBtn("Cancelar", () => {
    adoptOpen = false;
    draftInitialized = false;
    renderPanel();
  }, "ghost");
  cancelBtn.disabled = busy;
  actions.append(confirmBtn, cancelBtn);

  wrap.append(heading, nameLabel, nameInput, spLabel, spGrid, outLabel, outRow, actions);
  return wrap;
}

function renderPanel() {
  if (!pet) return;
  const c = computePet(pet);
  const children = [];

  // Visual avatar
  const faceWrap = make("div", "position:relative;display:inline-flex;align-items:center;justify-content:center");
  const face = make(
    "div",
    "font-size:96px;line-height:1.15;cursor:pointer",
    c.species.emoji,
    `amor-pet-face${c.status === "deceased" ? " is-deceased" : ""}`
  );
  face.onclick = () => {
    if (c.status === "deceased") return;
    sfx("TAP");
    triggerHop();
  };
  const badge = make(
    "span",
    "position:absolute;top:-4px;right:-14px;font-size:1.85rem",
    c.status === "deceased" ? "🕊️" : c.outfit.emoji
  );
  faceWrap.append(face, badge);
  children.push(faceWrap);

  // Title & species subtitle
  const title = make("h2", "margin:0;font-size:1.55rem", c.petName, "amor-pet-title");
  const sub = make(
    "div",
    "font-size:0.86rem;font-weight:700",
    `${c.species.name} · ${c.outfit.emoji} ${c.outfit.name}`,
    "amor-pet-sub"
  );
  children.push(title, sub);

  // Inline feedback banner
  if (notice) {
    const isErr = notice.kind === "err";
    children.push(
      make(
        "div",
        "width:100%;box-sizing:border-box;padding:10px 14px;border-radius:var(--radius-md);font-size:0.86rem;font-weight:700",
        notice.text,
        `amor-pet-notice ${isErr ? "err" : "ok"}`
      )
    );
  }

  // Status-specific view matching Android CouplePetCard.kt
  if (c.status === "deceased") {
    const box = make(
      "div",
      "width:100%;box-sizing:border-box;padding:14px;display:flex;flex-direction:column;gap:8px",
      "",
      "amor-pet-subcard"
    );
    box.append(
      make("div", "font-weight:800;font-size:1rem", `🕊️ ${c.petName} cruzó el arcoíris`, "amor-pet-title"),
      make(
        "div",
        "font-size:0.86rem;line-height:1.45",
        "Pasaron más de 4 días sin alimento ni cuidados. Pueden adoptar un nuevo compañero para seguir cuidándolo juntos.",
        "amor-pet-sub"
      )
    );
    children.push(box);

    if (adoptOpen) {
      children.push(renderAdoptForm(c));
    } else {
      const btnAdopt = mkBtn("Adoptar Nuevo Compañero 🥚", () => {
        draftInitialized = false;
        adoptOpen = true;
        renderPanel();
      }, "primary");
      btnAdopt.style.width = "100%";
      const btnQuick = mkBtn(`Volver a adoptar a ${c.petName} 💖`, () => {
        adoptNewPet(c.species.key, c.petName, c.outfit.key);
      }, "soft");
      btnQuick.style.width = "100%";
      btnQuick.disabled = busy;
      children.push(btnAdopt, btnQuick);
    }
  } else {
    // Stats pills
    const statsWrap = make("div", "width:100%;display:grid;grid-template-columns:repeat(3,1fr);gap:8px");
    for (const [label, val] of [
      ["Felicidad", c.effectiveHappiness],
      ["Comida", c.effectiveHunger],
      ["Energía", c.effectiveEnergy]
    ]) {
      const pill = make(
        "div",
        "padding:10px 6px;display:flex;flex-direction:column;gap:2px",
        "",
        "amor-pet-stat"
      );
      pill.append(
        make("span", "font-size:0.74rem;font-weight:700", label, "amor-pet-sub"),
        make("strong", "font-size:1.05rem", `${val}%`)
      );
      statsWrap.append(pill);
    }
    children.push(statsWrap);

    if (c.status === "runaway") {
      const warn = make(
        "div",
        "width:100%;box-sizing:border-box;border-radius:var(--radius-md);padding:12px;font-size:0.84rem;line-height:1.4;font-weight:700",
        `🐾 ¡${c.petName} se escapó de casa! Lleva ${c.elapsedHours}h sin comer. Quedan ${c.hoursUntilDeceased}h para rescatarlo antes de que sea demasiado tarde.`,
        "amor-pet-notice err"
      );
      children.push(warn);
    } else if (c.status === "hungry") {
      children.push(
        make(
          "div",
          "width:100%;box-sizing:border-box;border-radius:var(--radius-md);padding:9px 12px;font-size:0.82rem;font-weight:700",
          `🍽️ ${c.petName} tiene hambre (${c.elapsedHours}h sin comer).`,
          "amor-pet-notice err"
        )
      );
    }

    const row = make("div", "display:flex;gap:8px;flex-wrap:wrap;justify-content:center;width:100%");
    const feedBtn = mkBtn(
      c.status === "runaway" ? "🍓 Rescatar y alimentar" : "🍓 Alimentar",
      () => care(
        {
          petHunger: clamp(c.effectiveHunger + 25, 45, 100),
          petHappiness: clamp(c.effectiveHappiness + 6, 5, 100),
          petStatus: "active"
        },
        "petLastFedAtMillis",
        c.status === "runaway" ? `¡Rescataron a ${c.petName}! 🐾💖` : `¡${c.petName} comió feliz! 🍓`,
        "SUCCESS"
      ),
      "primary"
    );
    const petBtn = mkBtn(
      "💗 Acariciar",
      () => care(
        {
          petHappiness: clamp(c.effectiveHappiness + 8, 5, 100),
          petStatus: c.status === "hungry" ? "hungry" : "active"
        },
        "petLastCaredAtMillis",
        `${c.petName} está feliz con tu cariño 💗`,
        "HEARTBEAT"
      ),
      "soft"
    );
    const playBtn = mkBtn(
      "🎾 Jugar",
      () => care(
        {
          petHappiness: clamp(c.effectiveHappiness + 12, 5, 100),
          petEnergy: clamp(c.effectiveEnergy - 8, 5, 100)
        },
        "petLastCaredAtMillis",
        `¡Jugaron juntos con ${c.petName}! 🎾`,
        "SPIN"
      ),
      "soft"
    );
    feedBtn.disabled = busy;
    petBtn.disabled = busy;
    playBtn.disabled = busy;
    row.append(feedBtn, petBtn, playBtn);
    children.push(row);
  }

  // Close button always available
  const closeBtn = mkBtn("Cerrar", () => {
    sfx("TAP");
    panel.style.display = "none";
    adoptOpen = false;
    notice = null;
  }, "ghost");
  closeBtn.style.marginTop = "4px";
  children.push(closeBtn);

  // Preserve input focus while typing name inside adopt form
  const prevFocusId = document.activeElement?.tagName === "INPUT" && card.contains(document.activeElement)
    ? true
    : false;
  const selStart = prevFocusId ? document.activeElement.selectionStart : null;
  const selEnd = prevFocusId ? document.activeElement.selectionEnd : null;

  card.replaceChildren(...children);

  if (prevFocusId) {
    const inp = card.querySelector("input");
    if (inp) {
      inp.focus({ preventScroll: true });
      if (selStart !== null && selEnd !== null && inp.setSelectionRange) {
        try { inp.setSelectionRange(selStart, selEnd); } catch { /* ignore */ }
      }
    }
  }
}

function watch(user) {
  stops.forEach((s) => { try { s(); } catch { /* ignore */ } });
  stops = [];
  open.style.display = "none";
  panel.style.display = "none";
  pet = null;
  ref = null;
  adoptOpen = false;
  draftInitialized = false;
  if (!user) return;

  let current = "";
  let stopPet = () => {};
  stops.push(
    onSnapshot(doc(db, "users", user.uid), (u) => {
      const id = (u.data()?.coupleId || "").trim();
      if (!id || id === current) return;
      current = id;
      stopPet();
      ref = doc(db, "couples", id);
      stopPet = onSnapshot(ref, (s) => {
        pet = s.data();
        if (!pet) return;
        const c = computePet(pet);
        open.style.display = "block";
        open.textContent = c.status === "deceased" ? "🕊️ Adoptar mascota" : `🐾 ${c.petName}`;
        if (panel.style.display === "flex") renderPanel();
      });
    }),
    () => stopPet()
  );
}

const wait = setInterval(() => {
  const app = getApps()[0];
  if (!app) return;
  clearInterval(wait);
  db = getFirestore(app, FIRESTORE_DB_ID);
  onAuthStateChanged(getAuth(app), watch);
}, 500);
