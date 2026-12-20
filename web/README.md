# Amor Diario Web (PWA — Edición Navideña 8.0)

Versión web progresiva (sin paso de compilación, HTML/CSS/JS modular) conectada al mismo proyecto de Firebase que la app Android `com.example.amordiario` (`gen-lang-client-0587162846`).

## Estructura

- `index.html` — Estructura principal responsive (PC y móvil).
- `styles.css` — Paleta festiva, diseño adaptable, animación de árbol y apertura de regalos.
- `app.js` — Estado, sincronización con Firebase Auth/Firestore, caché offline (`localStorage`), nieve en canvas, 12 preguntas de diciembre, cápsulas y regalos.
- `i18n.js` — Traducciones completas en **5 idiomas** (`es`, `en`, `ja`, `ko`, `hi`).
- `firebase-config.js` — Configuración del proyecto Firebase (`gen-lang-client-0587162846`).
- `manifest.json` y `sw.js` — Manifiesto e instalación PWA con soporte offline.
- `icons/` — Íconos navideños (`192`, `512`, `maskable`, `apple-touch-icon`).
- `firebase.json` y `vercel.json` — Listos para desplegar.

## Conectar con Firebase Web

1. Abre **Firebase Console** → proyecto `gen-lang-client-0587162846`.
2. Ve a **Configuración del proyecto → Tus apps → Agregar app Web (`</>`)**.
3. Copia los valores de `apiKey` y `appId`.
4. Pégalos en `web/firebase-config.js` (o introdúcelos directamente desde la pestaña **Ajustes → Firebase Web** en la propia app).
5. En **Authentication → Sign-in method**, asegúrate de tener **Google** habilitado y agrega tu dominio de despliegue en **Dominios autorizados** (`localhost`, `*.web.app`, `*.vercel.app`, etc.).

> Mientras no se completen `apiKey` y `appId`, la PWA funciona en **modo vista previa local** para probar el diseño, la nieve, el árbol, los regalos animados, las preguntas y las cápsulas.

## Desplegar en Firebase Hosting

```bash
cd web
firebase deploy --only hosting
```

*(En Firebase Hosting, `/__/firebase/init.json` se detecta automáticamente.)*

## Desplegar en Vercel

1. Importa el repositorio y define **`web`** como *Root Directory*.
2. Deja *Build Command* vacío y *Output Directory* en `.`.
3. Despliega y agrega el dominio `.vercel.app` en Firebase Authentication → Dominios autorizados.

## Nota sobre compatibilidad

Las funciones exclusivas de Android / Wear OS (**Health Connect** y **Carátula del reloj**) no están disponibles en navegadores web y quedan gestionadas desde las apps nativas.
