const CACHE_NAME = "amor-diario-web-v8-0-9-chat";
const APP_SHELL = [
  "./",
  "./index.html",
  "./styles.css",
  "./tema.css",
  "./themes.js",
  "./effects.js",
  "./pair-code.js",
  "./chat-extras.js",
  "./games.js",
  "./couple.js",
  "./app.js",
  "./i18n.js",
  "./firebase-config.js",
  "./dibujo.js",
  "./mascota.js",
  "./manifest.json",
  "./icons/icon-192.png",
  "./icons/icon-512.png",
  "./icons/icon-maskable-512.png",
  "./icons/apple-touch-icon.png",
  "./sounds/sfx_ai_ready.wav",
  "./sounds/sfx_ai_start.wav",
  "./sounds/sfx_alert.wav",
  "./sounds/sfx_card.wav",
  "./sounds/sfx_chip.wav",
  "./sounds/sfx_copy_link.wav",
  "./sounds/sfx_error.wav",
  "./sounds/sfx_flip.wav",
  "./sounds/sfx_friend_accept.wav",
  "./sounds/sfx_friend_reject.wav",
  "./sounds/sfx_handle_saved.wav",
  "./sounds/sfx_heartbeat.wav",
  "./sounds/sfx_kiss.wav",
  "./sounds/sfx_msg_recv.wav",
  "./sounds/sfx_msg_sent.wav",
  "./sounds/sfx_nav.wav",
  "./sounds/sfx_open_link.wav",
  "./sounds/sfx_sleep_log.wav",
  "./sounds/sfx_spin.wav",
  "./sounds/sfx_success.wav",
  "./sounds/sfx_switch.wav",
  "./sounds/sfx_tap.wav",
  "./sounds/sfx_welcome.wav",
  "./sounds/sfx_whisper.wav",
  "./sounds/accion_alimentar.wav",
  "./sounds/accion_banar.wav",
  "./sounds/accion_dormir.wav",
  "./sounds/accion_jugar.wav",
  "./sounds/animal_aguila.mp3",
  "./sounds/animal_buho.mp3",
  "./sounds/animal_caballo.mp3",
  "./sounds/animal_cerdo.mp3",
  "./sounds/animal_delfin.mp3",
  "./sounds/animal_elefante.mp3",
  "./sounds/animal_gato.mp3",
  "./sounds/animal_grillo.mp3",
  "./sounds/animal_leon.mp3",
  "./sounds/animal_lobo.mp3",
  "./sounds/animal_mono.mp3",
  "./sounds/animal_oso.mp3",
  "./sounds/animal_oveja.mp3",
  "./sounds/animal_pajaro.mp3",
  "./sounds/animal_pato.mp3",
  "./sounds/animal_perro.mp3",
  "./sounds/animal_rana.mp3",
  "./sounds/animal_tigre.mp3",
  "./sounds/animal_vaca.mp3",
  "./sounds/animal_zorro.mp3",
  "./sounds/pet_seal.wav"
];

self.addEventListener("install", (event) => {
  event.waitUntil(
    caches.open(CACHE_NAME)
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
      .then((keys) => Promise.all(keys.filter((k) => k !== CACHE_NAME).map((k) => caches.delete(k))))
      .then(() => self.clients.claim())
  );
});

self.addEventListener("fetch", (event) => {
  const { request } = event;
  if (request.method !== "GET") return;

  const url = new URL(request.url);
  const isFirebaseOrAuth =
    url.hostname.includes("firestore.googleapis.com") ||
    url.hostname.includes("identitytoolkit.googleapis.com") ||
    url.hostname.includes("securetoken.googleapis.com") ||
    url.hostname.includes("accounts.google.com") ||
    url.hostname.includes("firebaseinstallations.googleapis.com") ||
    url.pathname.startsWith("/__/firebase/");

  if (isFirebaseOrAuth) return;

  if (request.mode === "navigate") {
    event.respondWith(
      fetch(request)
        .then((response) => {
          if (response && response.ok) {
            const clone = response.clone();
            caches.open(CACHE_NAME).then((cache) => cache.put("./index.html", clone)).catch(() => {});
          }
          return response;
        })
        .catch(() => caches.match("./index.html"))
    );
    return;
  }

  // Same-origin static assets: network first so iPhone Safari always receives fresh updates
  if (url.origin === self.location.origin) {
    event.respondWith(
      fetch(request, { cache: "no-cache" })
        .then((response) => {
          if (response && response.ok) {
            const clone = response.clone();
            caches.open(CACHE_NAME).then((cache) => cache.put(request, clone)).catch(() => {});
          }
          return response;
        })
        .catch(() => caches.match(request))
    );
  }
});

self.addEventListener("notificationclick", (event) => {
  event.notification.close();
  const targetUrl = (event.notification.data && event.notification.data.url) || "./";
  event.waitUntil(
    clients.matchAll({ type: "window", includeUncontrolled: true }).then((windowClients) => {
      for (const client of windowClients) {
        if (client.url.startsWith(self.location.origin) && "focus" in client) {
          return client.focus();
        }
      }
      if (clients.openWindow) {
        return clients.openWindow(targetUrl);
      }
      return undefined;
    })
  );
});
