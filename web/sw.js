// Service Worker — Amor Diario Web 9.5
// Estrategia de bajo consumo de datos para despliegue estático (Cloudflare Pages / Workers):
// - Shell estático ligero precargado en install.
// - Cache-first para recursos estáticos (fonts/, icons/, sounds/, CSS, JS y tokens de temas).
// - Network-first con respaldo en caché para navegación HTML (evita quedarse pegado en versiones viejas).
// - Network-only (sin cachear) para Auth y sincronización en tiempo real.

const CACHE_VERSION = "9.5.5-ios";
const SHELL_CACHE = `amor-diario-shell-v${CACHE_VERSION}`;
const MEDIA_CACHE = `amor-diario-media-v${CACHE_VERSION}`;
const VALID_CACHES = new Set([SHELL_CACHE, MEDIA_CACHE]);

const APP_SHELL = [
  "./",
  "./index.html",
  "./manifest.json",
  "./styles.css?v=9.5.5-ios",
  "./tema.css?v=9.5.5-ios",
  "./styles.css",
  "./tema.css",
  "./themes.js",
  "./effects.js",
  "./chat-extras.js",
  "./games.js",
  "./couple.js",
  "./app.js?v=9.5.5-ios",
  "./app.js",
  "./i18n.js",
  "./firebase-config.js",
  "./dibujo.js?v=9.5.5-ios",
  "./dibujo.js",
  "./mascota.js?v=9.5.5-ios",
  "./mascota.js",
  "./icons/icon-192.png?v=9.5.5-ios",
  "./icons/icon-192.png",
  "./icons/icon-512.png",
  "./icons/icon-maskable-512.png",
  "./icons/apple-touch-icon.png?v=9.5.5-ios",
  "./icons/apple-touch-icon.png"
];

const STATIC_PREFIXES = ["/fonts/", "/icons/", "/sounds/"];
const STATIC_EXTENSIONS = /\.(?:css|js|mjs|json|ttf|otf|woff|woff2|png|jpg|jpeg|webp|svg|ico|mp3|wav|ogg)$/i;

function isAuthOrRealtimeEndpoint(url) {
  const host = url.hostname.toLowerCase();
  const path = url.pathname.toLowerCase();

  return (
    host.includes("firestore.googleapis.com") ||
    host.includes("identitytoolkit.googleapis.com") ||
    host.includes("securetoken.googleapis.com") ||
    host.includes("accounts.google.com") ||
    host.includes("apis.google.com") ||
    host.includes("oauth2.googleapis.com") ||
    host.includes("www.googleapis.com") ||
    host.includes("firebaseinstallations.googleapis.com") ||
    host.includes("firebaseremoteconfig.googleapis.com") ||
    host.includes("firebasestorage.googleapis.com") ||
    host.includes("firebaseio.com") ||
    host.includes("firebasedatabase.app") ||
    path.startsWith("/__/firebase/") ||
    path.startsWith("/__/auth/") ||
    path.startsWith("/cdn-cgi/")
  );
}

function isStaticMediaAsset(url) {
  return (
    STATIC_PREFIXES.some((prefix) => url.pathname.includes(prefix)) ||
    /\.(?:ttf|otf|woff|woff2|png|jpg|jpeg|webp|svg|ico|mp3|wav|ogg)$/i.test(url.pathname)
  );
}

function isSameOriginStaticAsset(url) {
  return (
    url.origin === self.location.origin &&
    (STATIC_PREFIXES.some((prefix) => url.pathname.includes(prefix)) ||
      STATIC_EXTENSIONS.test(url.pathname))
  );
}

self.addEventListener("install", (event) => {
  event.waitUntil(
    caches.open(SHELL_CACHE)
      .then((cache) =>
        Promise.allSettled(
          APP_SHELL.map((u) => cache.add(new Request(u, { cache: "reload" })))
        )
      )
      .then(() => self.skipWaiting())
  );
});

self.addEventListener("activate", (event) => {
  event.waitUntil(
    caches.keys()
      .then((keys) =>
        Promise.all(
          keys
            .filter((k) => !VALID_CACHES.has(k))
            .map((k) => caches.delete(k))
        )
      )
      .then(() => self.clients.claim())
  );
});

self.addEventListener("fetch", (event) => {
  const { request } = event;
  if (request.method !== "GET") return;

  const url = new URL(request.url);

  // Nunca cachear sw.js ni endpoints de Auth / Firestore / tiempo real
  if (url.pathname.endsWith("/sw.js") || isAuthOrRealtimeEndpoint(url)) {
    return;
  }

  // Navegación HTML: network-first para asegurar que 9.5 siempre reemplace versiones anteriores
  if (request.mode === "navigate") {
    event.respondWith(
      fetch(request, { cache: "no-cache" })
        .then((response) => {
          if (response && response.ok) {
            const clone = response.clone();
            caches.open(SHELL_CACHE).then((cache) => cache.put("./index.html", clone)).catch(() => {});
          }
          return response;
        })
        .catch(() => caches.match("./index.html"))
    );
    return;
  }

  // Recursos estáticos del mismo origen (fonts/, icons/, sounds/, CSS, JS, tokens): cache-first
  if (isSameOriginStaticAsset(url)) {
    const targetCache = isStaticMediaAsset(url) ? MEDIA_CACHE : SHELL_CACHE;
    event.respondWith(
      caches.open(targetCache).then(async (cache) => {
        const cached = await cache.match(request);
        if (cached) return cached;

        try {
          const response = await fetch(request);
          if (response && response.ok) {
            cache.put(request, response.clone()).catch(() => {});
          }
          return response;
        } catch (err) {
          // Respaldo sin query string si no hay conexión
          const fallback = await cache.match(url.pathname);
          if (fallback) return fallback;
          throw err;
        }
      })
    );
  }
});

self.addEventListener("push", (event) => {
  let payload = {};
  try {
    payload = event.data ? event.data.json() : {};
  } catch {
    const rawText = event.data ? String(event.data.text() || "") : "";
    payload = { body: rawText };
  }
  const notif = payload.notification || payload;
  const title = String(notif.title || "Amor Diario 💌").slice(0, 80);
  const body = String(notif.body || "Tienes una novedad de tu pareja.").slice(0, 220);
  const tab = String(payload.data?.tab || notif.data?.tab || "chat").slice(0, 24);
  const tag = String(payload.data?.tag || `amor-push-${tab}`).slice(0, 64);
  const silent = Boolean(payload.data?.silent === "true" || notif.silent);
  event.waitUntil(
    self.registration.showNotification(title, {
      body,
      tag,
      renotify: false,
      silent,
      icon: "./icons/icon-192.png",
      badge: "./icons/icon-192.png",
      data: { url: "./", tab }
    })
  );
});

self.addEventListener("notificationclick", (event) => {
  event.notification.close();
  const data = event.notification.data || {};
  const targetUrl = data.url || "./";
  const targetTab = typeof data.tab === "string" ? data.tab : "";
  event.waitUntil(
    clients.matchAll({ type: "window", includeUncontrolled: true }).then(async (windowClients) => {
      for (const client of windowClients) {
        if (client.url.startsWith(self.location.origin) && "focus" in client) {
          if (targetTab) {
            client.postMessage({ type: "AMOR_NAV_TAB", tab: targetTab });
          }
          return client.focus();
        }
      }
      if (clients.openWindow) {
        const nextUrl = targetTab ? `${targetUrl}#tab=${encodeURIComponent(targetTab)}` : targetUrl;
        return clients.openWindow(nextUrl);
      }
      return undefined;
    })
  );
});
