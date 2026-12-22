// 6-digit random pairing code system (5-minute TTL, single use)
// Mirrors Android com.example.amordiario.data.PairCodeLogic & LoveRepository

export const PAIR_CODE_LENGTH = 6;
export const PAIR_CODE_TTL_MS = 5 * 60 * 1000;
export const PAIR_CODE_EXPIRES_WRITE_MS = 298000; // 4m58s buffer for minor clock skew

const STORAGE_ACTIVE_KEY = "amor_diario_active_pair_code_v1";
const STORAGE_LAST_COUPLE_KEY = "amor_diario_last_paired_couple_id_v1";
const CODE_RE = /^[0-9]{6}$/;

export function generateRandomPairCode() {
  let value = 0;
  if (globalThis.crypto && typeof globalThis.crypto.getRandomValues === "function") {
    const buf = new Uint32Array(1);
    // Rejection sampling avoids modulo bias across [0, 999999]
    const limit = Math.floor(0xffffffff / 1000000) * 1000000;
    do {
      globalThis.crypto.getRandomValues(buf);
      value = buf[0];
    } while (value >= limit);
    value = value % 1000000;
  } else {
    value = Math.floor(Math.random() * 1000000);
  }
  return String(value).padStart(PAIR_CODE_LENGTH, "0");
}

export function sanitizePairCodeInput(raw) {
  return String(raw || "").replace(/[^0-9]/g, "").slice(0, PAIR_CODE_LENGTH);
}

export function isValidPairCode(code) {
  return CODE_RE.test(String(code || "").trim());
}

export function formatPairCodeDisplay(code) {
  const clean = sanitizePairCodeInput(code);
  if (clean.length === PAIR_CODE_LENGTH) {
    return `${clean.slice(0, 3)} ${clean.slice(3, 6)}`;
  }
  return clean;
}

export function remainingPairCodeMs(expiresAtMs, nowMs = Date.now()) {
  if (!expiresAtMs || expiresAtMs <= 0) return 0;
  return Math.max(0, expiresAtMs - nowMs);
}

export function formatPairCodeCountdown(remainingMs) {
  const totalSec = Math.max(0, Math.ceil(remainingMs / 1000));
  const mins = Math.floor(totalSec / 60);
  const secs = totalSec % 60;
  return `${String(mins).padStart(2, "0")}:${String(secs).padStart(2, "0")}`;
}

export function loadCachedPairCode() {
  try {
    const raw = localStorage.getItem(STORAGE_ACTIVE_KEY);
    if (!raw) return null;
    const parsed = JSON.parse(raw);
    if (!parsed || !isValidPairCode(parsed.code) || !parsed.expiresAtMs) return null;
    return {
      code: sanitizePairCodeInput(parsed.code),
      coupleId: String(parsed.coupleId || "").trim(),
      expiresAtMs: Number(parsed.expiresAtMs) || 0,
      used: Boolean(parsed.used)
    };
  } catch {
    return null;
  }
}

export function saveCachedPairCode({ code, coupleId, expiresAtMs }) {
  try {
    localStorage.setItem(STORAGE_ACTIVE_KEY, JSON.stringify({
      code: sanitizePairCodeInput(code),
      coupleId: String(coupleId || "").trim(),
      expiresAtMs: Number(expiresAtMs) || 0,
      used: false
    }));
  } catch {
    // Ignore storage quota / private mode issues
  }
}

export function clearCachedPairCode() {
  try {
    localStorage.removeItem(STORAGE_ACTIVE_KEY);
  } catch {
    // Ignore
  }
}

export function saveLastPairedCoupleId(coupleId) {
  try {
    localStorage.setItem(STORAGE_LAST_COUPLE_KEY, String(coupleId || "").trim());
  } catch {
    // Ignore
  }
}

export async function copyPairCodeText(text) {
  const clean = sanitizePairCodeInput(text);
  if (!clean) return false;
  if (navigator.clipboard && typeof navigator.clipboard.writeText === "function") {
    try {
      await navigator.clipboard.writeText(clean);
      return true;
    } catch {
      // Fallback below for iPhone Safari / restricted contexts
    }
  }
  try {
    const ta = document.createElement("textarea");
    ta.value = clean;
    ta.setAttribute("readonly", "");
    ta.style.position = "fixed";
    ta.style.left = "-9999px";
    document.body.appendChild(ta);
    ta.select();
    ta.setSelectionRange(0, clean.length);
    const ok = document.execCommand("copy");
    document.body.removeChild(ta);
    return ok;
  } catch {
    return false;
  }
}

function makeRoomId() {
  const chars = "ABCDEFGHJKLMNPQRSTUVWXYZ23456789";
  let out = "PAREJA-";
  if (globalThis.crypto && typeof globalThis.crypto.getRandomValues === "function") {
    const bytes = new Uint8Array(10);
    globalThis.crypto.getRandomValues(bytes);
    for (let i = 0; i < 10; i++) out += chars[bytes[i] % chars.length];
  } else {
    for (let i = 0; i < 10; i++) out += chars[Math.floor(Math.random() * chars.length)];
  }
  return out;
}

export async function generatePairCodeInFirestore({
  fsMod,
  db,
  uid,
  myHandle,
  myName,
  existingCoupleId,
  relationshipMode = "distance",
  previousCode = ""
}) {
  const { doc, getDoc, setDoc, updateDoc, deleteDoc, runTransaction, serverTimestamp, Timestamp } = fsMod;
  const safeMode = relationshipMode === "nearby" ? "nearby" : "distance";
  const cleanHandle = String(myHandle || "@amor").trim().slice(0, 40) || "@amor";
  const cleanName = String(myName || "Tú").trim().slice(0, 60) || "Tú";
  const nowMs = Date.now();

  // Reuse valid 1-member room owned by caller; otherwise create a new room.
  let targetCoupleId = String(existingCoupleId || "").trim();
  let reusable = false;
  if (targetCoupleId.length >= 4) {
    try {
      const roomSnap = await getDoc(doc(db, "couples", targetCoupleId));
      if (roomSnap.exists()) {
        const data = roomSnap.data() || {};
        const members = Array.isArray(data.memberUids) ? data.memberUids : [];
        reusable = data.ownerUid === uid && members.length === 1 && members.includes(uid);
      }
    } catch {
      reusable = false;
    }
  }

  if (!reusable) {
    targetCoupleId = makeRoomId();
    const coupleRef = doc(db, "couples", targetCoupleId);
    await setDoc(coupleRef, {
      ownerUid: uid,
      memberUids: [uid],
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
      createdAt: serverTimestamp(),
      updatedAt: serverTimestamp()
    });

    await setDoc(doc(db, "couples", targetCoupleId, "members", uid), {
      userId: uid,
      memberUids: [uid],
      displayName: cleanName,
      moodEmoji: "💌",
      moodLabel: "Esperando código",
      locationShared: false,
      createdAt: serverTimestamp(),
      updatedAt: serverTimestamp()
    });

    try {
      await updateDoc(doc(db, "users", uid), {
        coupleId: targetCoupleId,
        updatedAt: serverTimestamp()
      });
    } catch {
      // Profile sync will catch up via snapshot
    }
  }

  const prevClean = sanitizePairCodeInput(previousCode);
  if (isValidPairCode(prevClean)) {
    deleteDoc(doc(db, "pairCodes", prevClean)).catch(() => {});
  }

  let lastErr = null;
  for (let attempt = 0; attempt < 6; attempt++) {
    const candidate = generateRandomPairCode();
    const codeRef = doc(db, "pairCodes", candidate);
    const expiresAtMs = Date.now() + PAIR_CODE_EXPIRES_WRITE_MS;
    try {
      const created = await runTransaction(db, async (tx) => {
        const snap = await tx.get(codeRef);
        if (snap.exists()) return false;
        tx.set(codeRef, {
          code: candidate,
          ownerUid: uid,
          ownerHandle: cleanHandle,
          coupleId: targetCoupleId,
          createdAt: serverTimestamp(),
          expiresAt: Timestamp.fromMillis(expiresAtMs),
          used: false
        });
        return true;
      });
      if (created) {
        const record = { code: candidate, coupleId: targetCoupleId, expiresAtMs, used: false };
        saveCachedPairCode(record);
        return record;
      }
    } catch (err) {
      lastErr = err;
    }
  }
  throw lastErr || new Error("No se pudo generar un código único. Reintenta.");
}

export async function redeemPairCodeInFirestore({
  fsMod,
  db,
  uid,
  rawCode,
  myName
}) {
  const { doc, updateDoc, runTransaction, serverTimestamp, arrayUnion } = fsMod;
  const code = sanitizePairCodeInput(rawCode);
  if (!isValidPairCode(code)) {
    throw new Error("Ingresa un código válido de 6 dígitos.");
  }
  const cleanName = String(myName || "Tú").trim().slice(0, 60) || "Tú";
  const codeRef = doc(db, "pairCodes", code);

  let redeemed;
  try {
    redeemed = await runTransaction(db, async (tx) => {
      const snap = await tx.get(codeRef);
      if (!snap.exists()) {
        throw new Error("Código no encontrado. Verifica los 6 dígitos e intenta de nuevo.");
      }
      const data = snap.data() || {};
      if (!data.ownerUid || !data.coupleId) {
        throw new Error("Código incompleto o inválido.");
      }
      if (data.ownerUid === uid) {
        throw new Error("No puedes canjear tu propio código. Compártelo con tu pareja.");
      }
      if (data.used === true) {
        throw new Error("Este código ya fue utilizado. Pide uno nuevo.");
      }
      const expMs = typeof data.expiresAt?.toMillis === "function"
        ? data.expiresAt.toMillis()
        : 0;
      if (expMs <= Date.now()) {
        throw new Error("Este código venció (dura 5 minutos). Genera uno nuevo.");
      }

      tx.update(codeRef, {
        used: true,
        usedByUid: uid,
        usedAt: serverTimestamp()
      });

      const coupleRef = doc(db, "couples", data.coupleId);
      tx.update(coupleRef, {
        memberUids: arrayUnion(uid),
        updatedAt: serverTimestamp()
      });

      const memberRef = doc(db, "couples", data.coupleId, "members", uid);
      tx.set(memberRef, {
        userId: uid,
        memberUids: [data.ownerUid, uid],
        displayName: cleanName,
        moodEmoji: "💞",
        moodLabel: "¡Recién vinculados!",
        locationShared: false,
        createdAt: serverTimestamp(),
        updatedAt: serverTimestamp()
      }, { merge: true });

      return { coupleId: data.coupleId, ownerUid: data.ownerUid, ownerHandle: data.ownerHandle || "" };
    });
  } catch (err) {
    const codeName = String(err?.code || "").toLowerCase();
    if (codeName === "permission-denied") {
      throw new Error("El código venció, ya se usó o la sala ya está completa.");
    }
    if (codeName === "not-found") {
      throw new Error("Código o sala no encontrada. Genera un código nuevo.");
    }
    if (codeName === "unavailable") {
      throw new Error("Sin conexión. Verifica internet e intenta de nuevo.");
    }
    throw err;
  }

  await updateDoc(doc(db, "users", uid), {
    coupleId: redeemed.coupleId,
    partnerUid: redeemed.ownerUid,
    partnerHandle: redeemed.ownerHandle,
    partnerLoveId: redeemed.ownerHandle,
    updatedAt: serverTimestamp()
  });

  saveLastPairedCoupleId(redeemed.coupleId);
  clearCachedPairCode();
  return redeemed.coupleId;
}
