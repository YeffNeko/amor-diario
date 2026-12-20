// Configuración de Firebase Web para Amor Diario (Edición Navideña 8.0)
// Mismo proyecto de Firebase que usa la app de Android (com.example.amordiario).
// Completa apiKey y appId desde:
//   Firebase Console -> Configuración del proyecto -> Tus apps -> Web (</>)
// O déjalo vacío si despliegas en Firebase Hosting (se detecta /__/firebase/init.json automáticamente)
// o si deseas configurarlo desde la pestaña Ajustes de la PWA.

const OVERRIDE_STORAGE_KEY = "amor_diario_web_firebase_cfg_v1";

export const DEFAULT_FIREBASE_CONFIG = {
  apiKey: "",
  authDomain: "gen-lang-client-0587162846.firebaseapp.com",
  projectId: "gen-lang-client-0587162846",
  storageBucket: "gen-lang-client-0587162846.firebasestorage.app",
  messagingSenderId: "276942397016",
  appId: ""
};

export function isValidFirebaseConfig(cfg) {
  return Boolean(
    cfg &&
    typeof cfg.apiKey === "string" &&
    cfg.apiKey.trim().length > 10 &&
    !cfg.apiKey.includes("YOUR_") &&
    typeof cfg.projectId === "string" &&
    cfg.projectId.trim().length > 3 &&
    typeof cfg.appId === "string" &&
    cfg.appId.trim().length > 10 &&
    !cfg.appId.includes("YOUR_")
  );
}

export function loadSavedFirebaseOverride() {
  try {
    const raw = localStorage.getItem(OVERRIDE_STORAGE_KEY);
    if (!raw) return null;
    const parsed = JSON.parse(raw);
    if (isValidFirebaseConfig(parsed)) return parsed;
    return null;
  } catch {
    return null;
  }
}

export function saveFirebaseOverride(cfg) {
  if (!isValidFirebaseConfig(cfg)) {
    throw new Error("invalid_firebase_config");
  }
  localStorage.setItem(OVERRIDE_STORAGE_KEY, JSON.stringify({
    apiKey: cfg.apiKey.trim(),
    authDomain: (cfg.authDomain || DEFAULT_FIREBASE_CONFIG.authDomain).trim(),
    projectId: (cfg.projectId || DEFAULT_FIREBASE_CONFIG.projectId).trim(),
    storageBucket: (cfg.storageBucket || DEFAULT_FIREBASE_CONFIG.storageBucket).trim(),
    messagingSenderId: (cfg.messagingSenderId || DEFAULT_FIREBASE_CONFIG.messagingSenderId).trim(),
    appId: cfg.appId.trim()
  }));
}

export function clearFirebaseOverride() {
  localStorage.removeItem(OVERRIDE_STORAGE_KEY);
}

export async function resolveFirebaseConfig() {
  const override = loadSavedFirebaseOverride();
  if (override) return { config: override, source: "local_override" };

  if (isValidFirebaseConfig(DEFAULT_FIREBASE_CONFIG)) {
    return { config: DEFAULT_FIREBASE_CONFIG, source: "file" };
  }

  // Firebase Hosting reserved auto-config endpoint
  try {
    const res = await fetch("/__/firebase/init.json", { cache: "no-store" });
    if (res.ok) {
      const hostingCfg = await res.json();
      if (isValidFirebaseConfig(hostingCfg)) {
        return { config: hostingCfg, source: "firebase_hosting" };
      }
    }
  } catch {
    // Not on Firebase Hosting or offline
  }

  return { config: DEFAULT_FIREBASE_CONFIG, source: "unconfigured" };
}
