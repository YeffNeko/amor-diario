# Amor Diario Web (PWA — Versión 9.4)

Sitio estático modular (sin paso de compilación) listo para desplegar en **Cloudflare Pages / Workers Assets**, conectado al mismo proyecto de Firebase que la app Android `com.example.amordiario` (`gen-lang-client-0587162846`).

## Contenido limpio del paquete de subida

- `index.html` — Estructura principal con rutas relativas limpias (`?v=9.4.0`).
- `manifest.json` — Manifiesto PWA (9.4) e íconos relativos.
- `firebase-config.js` — Configuración única de Firebase Web (`apiKey`, `authDomain`, `projectId`, `appId`) con soporte para guardado desde **Ajustes** o inyección global (`window.__AMOR_DIARIO_FIREBASE_CONFIG__`).
- `sw.js` — Service Worker `v9.4.0` con estrategia *cache-first* para recursos estáticos (`fonts/`, `icons/`, `sounds/`, CSS, JS y tokens de temas) y *network-only* para Auth y sincronización en tiempo real.
- `styles.css`, `tema.css`, `themes.js`, `app.js`, `i18n.js`, `effects.js`, `couple.js`, `games.js`, `chat-extras.js`, `pair-code.js`, `dibujo.js`, `mascota.js`.
- `fonts/`, `icons/`, `sounds/` (incluyendo los 20 sonidos `animal_*`).

*(Sin archivos duplicados `-1`, sin `.firebase/` ni `firebase.json`.)*

## Desplegar en Cloudflare Pages / Workers

1. Sube el contenido de esta carpeta `web/` como activos estáticos (Build command vacío, Output directory `.` si conectas el repo con root `web`).
2. En **Firebase Console → Configuración del proyecto → Tus apps → Web (`</>`)**, copia `apiKey`, `authDomain`, `projectId` y `appId`.
3. Colócalos en `firebase-config.js` o ingrésalos directamente desde **Ajustes → Conexión Firebase Web**.
4. En **Firebase Console → Authentication → Settings → Authorized domains**, agrega tu dominio de Cloudflare (ej. `tu-app.pages.dev`, `tu-app.workers.dev` o dominio propio).
5. Asegúrate de tener **Google** habilitado en **Authentication → Sign-in method**.

## Inicio de sesión con Google

- Usa `signInWithPopup` en escritorio/móviles estándar con *fallback* automático a `signInWithRedirect` cuando el navegador bloquea ventanas emergentes (o en PWA de iPhone).
- Si falta autorizar el dominio, la app muestra el dominio exacto que debes añadir en Firebase Console.
