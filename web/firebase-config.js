// Configuración única de Firebase Web para Amor Diario (versión 9.4)
// Mismo proyecto de Firebase que la app Android (com.example.amordiario).
//
// Opciones para configurar (en orden de prioridad):
//   1. Ajustes → Conexión Firebase Web (se guarda en localStorage).
//   2. Variable global inyectada antes de cargar app.js:
//        window.__AMOR_DIARIO_FIREBASE_CONFIG__ = { apiKey, authDomain, projectId, appId };
//   3. Rellenando DEFAULT_FIREBASE_CONFIG directamente abajo desde:
//        Firebase Console -> Configuración del proyecto -> Tus apps -> Web (</>)
//   4. Autodetección /__/firebase/init.json (solo en dominios de Firebase Hosting).

const OVERRIDE_STORAGE_KEY = "amor_diario_web_firebase_cfg_v1";

export const DEFAULT_FIREBASE_CONFIG = {
  apiKey: "AIzaSyBFluaMhVWrOSZ6WZhf0pP7fIHdgfz-w4A",
  authDomain: "gen-lang-client-0587162846.firebaseapp.com",
  projectId: "gen-lang-client-0587162846",
  storageBucket: "gen-lang-client-0587162846.firebasestorage.app",
  messagingSenderId: "276942397016",
  appId: "1:276942397016:web:5e9b5afcdb204d7bfe742d"
};

function hasPlaceholder(val) {
  const s = String(val || "").trim().toUpperCase();
  return (
    !s ||
    s.includes("YOUR_") ||
    s.includes("REEMPLAZA_") ||
    s.includes("REPLACE_")
  );
}

function normalizeConfig(raw) {
  const projectId = String(raw?.projectId || DEFAULT_FIREBASE_CONFIG.projectId).trim();
  const authDomain = String(
    raw?.authDomain || (projectId ? `${projectId}.firebaseapp.com` : DEFAULT_FIREBASE_CONFIG.authDomain)
  ).trim();
  return {
    apiKey: String(raw?.apiKey || "").trim(),
    authDomain,
    projectId,
    storageBucket: String(
      raw?.storageBucket || (projectId ? `${projectId}.firebasestorage.app` : DEFAULT_FIREBASE_CONFIG.storageBucket)
    ).trim(),
    messagingSenderId: String(raw?.messagingSenderId || DEFAULT_FIREBASE_CONFIG.messagingSenderId).trim(),
    appId: String(raw?.appId || "").trim()
  };
}

export function isValidFirebaseConfig(cfg) {
  if (!cfg || typeof cfg !== "object") return false;
  const apiKey = String(cfg.apiKey || "").trim();
  const authDomain = String(cfg.authDomain || "").trim();
  const projectId = String(cfg.projectId || "").trim();
  const appId = String(cfg.appId || "").trim();

  return (
    apiKey.length > 10 &&
    !hasPlaceholder(apiKey) &&
    authDomain.length > 4 &&
    !hasPlaceholder(authDomain) &&
    projectId.length > 3 &&
    !hasPlaceholder(projectId) &&
    appId.length > 10 &&
    !hasPlaceholder(appId)
  );
}

export function loadSavedFirebaseOverride() {
  try {
    const raw = localStorage.getItem(OVERRIDE_STORAGE_KEY);
    if (!raw) return null;
    const parsed = normalizeConfig(JSON.parse(raw));
    return isValidFirebaseConfig(parsed) ? parsed : null;
  } catch {
    return null;
  }
}

export function loadRuntimeInjectedConfig() {
  try {
    const candidate = globalThis.__AMOR_DIARIO_FIREBASE_CONFIG__ || globalThis.__FIREBASE_CONFIG__ || null;
    if (!candidate || typeof candidate !== "object") return null;
    const normalized = normalizeConfig(candidate);
    return isValidFirebaseConfig(normalized) ? normalized : null;
  } catch {
    return null;
  }
}

export function saveFirebaseOverride(cfg) {
  const normalized = normalizeConfig(cfg);
  if (!isValidFirebaseConfig(normalized)) {
    throw new Error("invalid_firebase_config");
  }
  localStorage.setItem(OVERRIDE_STORAGE_KEY, JSON.stringify(normalized));
  return normalized;
}

export function clearFirebaseOverride() {
  try {
    localStorage.removeItem(OVERRIDE_STORAGE_KEY);
  } catch {
    // ignore storage errors
  }
}

function isFirebaseHostingHostname() {
  try {
    const host = String(globalThis.location?.hostname || "").toLowerCase();
    return host.endsWith(".web.app") || host.endsWith(".firebaseapp.com");
  } catch {
    return false;
  }
}

export async function resolveFirebaseConfig() {
  const override = loadSavedFirebaseOverride();
  if (override) return { config: override, source: "local_override" };

  const injected = loadRuntimeInjectedConfig();
  if (injected) return { config: injected, source: "runtime_global" };

  const fileCfg = normalizeConfig(DEFAULT_FIREBASE_CONFIG);
  if (isValidFirebaseConfig(fileCfg)) {
    return { config: fileCfg, source: "file" };
  }

  // Solo consultar /__/firebase/init.json en Firebase Hosting para evitar 404/HTML en Cloudflare
  if (isFirebaseHostingHostname()) {
    try {
      const res = await fetch("/__/firebase/init.json", { cache: "no-store" });
      const contentType = res.headers.get("content-type") || "";
      if (res.ok && contentType.includes("application/json")) {
        const hostingCfg = normalizeConfig(await res.json());
        if (isValidFirebaseConfig(hostingCfg)) {
          return { config: hostingCfg, source: "firebase_hosting" };
        }
      }
    } catch {
      // Offline or unavailable
    }
  }

  return { config: fileCfg, source: "unconfigured" };
}
