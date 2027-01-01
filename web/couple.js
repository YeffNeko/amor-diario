import {
  LOVE_LETTERS_CATALOG,
  MAX_IMAGE_BASE64,
  MAX_VOICE_BASE64,
  WebVoicePlayer,
  WebVoiceRecorder,
  formatLoveText,
  sanitizeBase64
} from "./chat-extras.js";
import { playSound } from "./effects.js";

// ---------------------------------------------------------------------------
// Constants matching Android LoveModels.kt & WeeklyRhythmLogic.kt
// ---------------------------------------------------------------------------
export const TIMELOCK_PREFIX = "timelock|";
export const GIFT_PREFIX = "xmas_gift|";
export const THINKING_CATEGORY = "thinking_now";
export const TREE_CATEGORY = "xmas_tree_config";
export const THEME_CATEGORY = "user_theme_config";

export const BOND_PREFIX_COUPLE = "__bond:couple__|";
export const BOND_PREFIX_FRIENDS = "__bond:friends__|";

export const MAX_WHISPER_SECONDS = 15;
export const MAX_WHISPER_BASE64 = 350000;
export const MAX_NOTEIT_BASE64 = Math.min(280000, MAX_IMAGE_BASE64 || 280000);

export const PET_SPECIES = [
  // Clásicos
  { id: "chick", name: "Pollito", emoji: "🐥", hue: "#ffe082", family: "Clásicos", familyKey: "classic", familyEmoji: "💖", price: 0, line: "¡Pío pío! Te mando un piquito de amor" },
  { id: "kitty", name: "Gatito", emoji: "🐱", hue: "#ffd1dc", family: "Clásicos", familyKey: "classic", familyEmoji: "💖", price: 0, line: "Miau~ Ronroneando por ustedes" },
  { id: "puppy", name: "Perrito", emoji: "🐶", hue: "#f2c6a0", family: "Clásicos", familyKey: "classic", familyEmoji: "💖", price: 0, line: "¡Guau! Muevo la colita feliz por su amor" },
  { id: "bunny", name: "Conejito", emoji: "🐰", hue: "#f7dce8", family: "Clásicos", familyKey: "classic", familyEmoji: "💖", price: 40, line: "Saltando de emoción por su próximo abrazo" },
  // Bosque
  { id: "bear", name: "Osito", emoji: "🐻", hue: "#d7b49e", family: "Bosque", familyKey: "forest", familyEmoji: "🌲", price: 45, line: "Abrazote de oso cálido en camino" },
  { id: "fox", name: "Zorrito", emoji: "🦊", hue: "#ffb380", family: "Bosque", familyKey: "forest", familyEmoji: "🌲", price: 55, line: "¡Astuto y enamorado como ustedes!" },
  { id: "wolf", name: "Lobito", emoji: "🐺", hue: "#94a3b8", family: "Bosque", familyKey: "forest", familyEmoji: "🌲", price: 65, line: "¡Auuu! Siempre cuidando tu corazón bajo la luna" },
  { id: "owl", name: "Búho", emoji: "🦉", hue: "#d6c5b3", family: "Bosque", familyKey: "forest", familyEmoji: "🌲", price: 70, line: "Cuidando sus noches bajo las estrellas" },
  // Acuáticos
  { id: "frog", name: "Ranita", emoji: "🐸", hue: "#a7e8bd", family: "Acuáticos", familyKey: "aquatic", familyEmoji: "🌊", price: 55, line: "¡Croac croac! Saltando feliz hasta tu corazón" },
  { id: "penguin", name: "Pingüino", emoji: "🐧", hue: "#b3e5fc", family: "Acuáticos", familyKey: "aquatic", familyEmoji: "🌊", price: 60, line: "El pingüino solo elige una pareja para siempre" },
  { id: "otter", name: "Nutria", emoji: "🦦", hue: "#cbb29c", family: "Acuáticos", familyKey: "aquatic", familyEmoji: "🌊", price: 70, line: "Tomados de la mano para no separarse" },
  { id: "dolphin", name: "Delfín", emoji: "🐬", hue: "#93d5ff", family: "Acuáticos", familyKey: "aquatic", familyEmoji: "🌊", price: 80, line: "¡Iiik! Nadando junto a ti en cada ola" },
  { id: "seal", name: "Foca", emoji: "🦭", hue: "#bae6fd", family: "Acuáticos", familyKey: "aquatic", familyEmoji: "🌊", price: 85, line: "¡Arf arf! Te mando un aplauso de foca lleno de amor" },
  // Salvajes
  { id: "hamster", name: "Hámster", emoji: "🐹", hue: "#ffe3b3", family: "Salvajes", familyKey: "wild", familyEmoji: "✨", price: 50, line: "Cachetes llenos de besitos guardados" },
  { id: "koala", name: "Koala", emoji: "🐨", hue: "#cfd8dc", family: "Salvajes", familyKey: "wild", familyEmoji: "✨", price: 60, line: "Abrazadito como koala contigo" },
  { id: "panda", name: "Panda", emoji: "🐼", hue: "#e5e7eb", family: "Salvajes", familyKey: "wild", familyEmoji: "✨", price: 75, line: "Relajado esperando su cita especial" },
  { id: "lion", name: "Leoncito", emoji: "🦁", hue: "#ffcf70", family: "Salvajes", familyKey: "wild", familyEmoji: "✨", price: 90, line: "¡Rugiendo amor por toda la distancia!" },
  { id: "tiger", name: "Tigrito", emoji: "🐯", hue: "#ffb36b", family: "Salvajes", familyKey: "wild", familyEmoji: "✨", price: 95, line: "¡Grrr! Rayas llenas de fuerza y cariño" },
  { id: "elephant", name: "Elefantito", emoji: "🐘", hue: "#cbd5e1", family: "Salvajes", familyKey: "wild", familyEmoji: "✨", price: 100, line: "¡Prrruu! Nunca olvido cuánto te amo" },
  { id: "dino", name: "Dinosaurio", emoji: "🦖", hue: "#a7e8bd", family: "Salvajes", familyKey: "wild", familyEmoji: "✨", price: 110, line: "¡Te amo tamaño dinosaurio!" }
];

export const PET_FAMILIES = [
  { key: "all", label: "Todas" },
  { key: "classic", label: "💖 Clásicos" },
  { key: "forest", label: "🌲 Bosque" },
  { key: "aquatic", label: "🌊 Acuáticos" },
  { key: "wild", label: "✨ Salvajes" }
];

const STARTER_SPECIES_IDS = ["chick", "kitty", "puppy"];

function readUnlockedSpeciesSet(activeId) {
  const set = new Set(STARTER_SPECIES_IDS);
  try {
    const bridgeState = window.__amorPetBridge?.getState?.();
    if (Array.isArray(bridgeState?.unlockedPets)) {
      bridgeState.unlockedPets.forEach((k) => {
        if (PET_SPECIES.some((s) => s.id === k)) set.add(k);
      });
    } else {
      const raw = localStorage.getItem("amor_diario_pet91_state");
      const parsed = raw ? JSON.parse(raw) : null;
      if (Array.isArray(parsed?.unlockedPets)) {
        parsed.unlockedPets.forEach((k) => {
          if (PET_SPECIES.some((s) => s.id === k)) set.add(k);
        });
      }
    }
  } catch { /* ignore */ }
  if (activeId && PET_SPECIES.some((s) => s.id === activeId)) set.add(activeId);
  return set;
}

function playPetSpeciesAudio(speciesId) {
  try {
    if (window.__amorPetBridge?.sfx?.playSpecies) {
      window.__amorPetBridge.sfx.playSpecies(speciesId);
      return;
    }
  } catch { /* ignore */ }
  try { playSound("TAP"); } catch { /* ignore */ }
}

function playPetActionAudio(actionKind, speciesId) {
  try {
    if (window.__amorPetBridge?.sfx?.playActionThenSpecies) {
      window.__amorPetBridge.sfx.playActionThenSpecies(actionKind, speciesId);
      return;
    }
  } catch { /* ignore */ }
  try { playSound(actionKind === "play" ? "SPIN" : actionKind === "sleep" ? "WHISPER" : "SUCCESS"); } catch { /* ignore */ }
}

export const PET_CATEGORIES = [
  "Todos",
  "Gorros",
  "Trajes",
  "Lentes",
  "Bufandas",
  "Collares",
  "Coronas",
  "Accesorios"
];

export const PET_OUTFITS = [
  { id: "crown", name: "Corona Real", emoji: "👑", category: "Coronas", price: 0 },
  { id: "bow", name: "Moñito Rosa", emoji: "🎀", category: "Gorros", price: 0 },
  { id: "flower", name: "Flor Sakura", emoji: "🌸", category: "Gorros", price: 25 },
  { id: "star", name: "Collar Estrella", emoji: "⭐", category: "Collares", price: 30 },
  { id: "heart", name: "Collar Corazón", emoji: "💖", category: "Collares", price: 35 },
  { id: "scarf", name: "Bufanda Cálida", emoji: "🧣", category: "Bufandas", price: 40 },
  { id: "glasses", name: "Lentes Cool", emoji: "🕶️", category: "Lentes", price: 45 },
  { id: "butterfly", name: "Mariposa", emoji: "🦋", category: "Gorros", price: 50 },
  { id: "heart_glasses", name: "Lentes Corazón", emoji: "😍", category: "Lentes", price: 55 },
  { id: "tophat", name: "Sombrero", emoji: "🎩", category: "Gorros", price: 60 },
  { id: "chef_hat", name: "Gorro Chef", emoji: "👨‍🍳", category: "Gorros", price: 65 },
  { id: "headphones", name: "Audífonos", emoji: "🎧", category: "Accesorios", price: 65 },
  { id: "cozy_sweater", name: "Suéter Amor", emoji: "🧶", category: "Trajes", price: 70 },
  { id: "explorer_hat", name: "Sombrero Viajero", emoji: "🧭", category: "Gorros", price: 75 },
  { id: "hero_cape", name: "Capa Héroe", emoji: "🦸", category: "Trajes", price: 80 },
  { id: "angel_wings", name: "Alas Celestiales", emoji: "🪽", category: "Trajes", price: 95 },
  { id: "vault_suit", name: "Traje Refugio", emoji: "🛡️", category: "Trajes", price: 110 }
];

export const PET_STAGES = [
  { level: 1, key: "BABY", name: "Bebé Tierno", emoji: "🍼", minScore: 0 },
  { level: 2, key: "JUVENILE", name: "Cachorro Enamorado", emoji: "🌱", minScore: 30 },
  { level: 3, key: "COMPANION", name: "Compañero Fiel", emoji: "💞", minScore: 120 },
  { level: 4, key: "GUARDIAN", name: "Guardián del Amor", emoji: "👑", minScore: 365 }
];

export const TASTE_FOOD_OPTIONS = [
  "Tacos / Mexicana",
  "Pizza / Italiana",
  "Sushi / Asiática",
  "Café y Postres",
  "Picnic Casero",
  "Comida Saludable"
];

export const TASTE_VIBE_OPTIONS = [
  "Naturaleza y Paisajes",
  "Acogedor en Casa",
  "Ciudad Nocturna",
  "Playa o Lago",
  "Arte y Museos",
  "Aventura al Aire Libre"
];

export const TASTE_MUSIC_OPTIONS = [
  "Baladas Románticas",
  "Pop en Español",
  "Indie / Acústico",
  "Reggaetón / Baile",
  "Lo-fi Relajante",
  "Rock Clásico"
];

export const TASTE_BUDGET_OPTIONS = [
  "Gratis / Bajo",
  "Moderado",
  "Cita Especial"
];

export const HOME_DATE_AMBIENCES = [
  "🕯️ Velas cálidas y luces tenues",
  "🎶 Playlist acústica o lo-fi de fondo",
  "🍿 Manta gigante y cojines de cine",
  "✨ Picnic romántico en la sala",
  "🌙 Charla nocturna con té o chocolate caliente"
];

export const HOME_DATE_MOVIES = [
  "🎬 About Time (Cuestión de tiempo)",
  "🎥 La La Land",
  "🍿 Up: Una aventura de altura",
  "🎞️ Antes del amanecer (Before Sunrise)",
  "💖 Diario de una pasión",
  "🍿 Tu película o serie pendiente juntos"
];

export const HOME_DATE_RECIPES = [
  "🍝 Pasta cremosa con ajo y albahaca",
  "🌮 Noche de tacos caseros hechos en equipo",
  "🍕 Pizza artesanal con ingredientes favoritos",
  "🥞 Hotcakes con fresas y chocolate",
  "🍣 Bowls de arroz, aguacate y salmón/pollo"
];

export const WISH_CATEGORIES = ["Viajes", "Citas", "Hogar", "Regalos", "Sueños"];
export const RECIPE_EMOJIS = ["🍝", "🌮", "🍕", "🍣", "🥞", "🍰", "🥗", "🍜", "☕", "🍓"];
export const WISH_EMOJIS = ["✈️", "💖", "🏡", "🎁", "✨", "🌅", "🎬", "🏖️", "🎶", "🍽️"];
export const WHISPER_TAGS = ["Te extraño", "Buenas noches", "Buenos días", "Gracias", "Ánimo", "Secreto"];
export const CAPSULE_MOODS = [
  { id: "triste", label: "Si estás triste", emoji: "🥺" },
  { id: "extraño", label: "Cuando me extrañes", emoji: "💭" },
  { id: "estres", label: "Si tuviste mal día", emoji: "🫂" },
  { id: "feliz", label: "Para celebrar", emoji: "🎉" },
  { id: "dormir", label: "Antes de dormir", emoji: "🌙" }
];
export const LETTER_FILTERS = ["Todas", "Amor", "Distancia", "Ánimo", "Buenas noches", "Buenos días"];
export const NOTEIT_COLORS = ["#ff4d7d", "#6c4ee3", "#1d4ed8", "#10b981", "#f59e0b", "#111827", "#ffffff"];

export const SLEEP_PRESETS = [
  { id: "nap", label: "Siesta (30m)", bed: 14 * 60, wake: 14 * 60 + 30 },
  { id: "6h", label: "6 h", bed: 1 * 60, wake: 7 * 60 },
  { id: "7h", label: "7 h", bed: 0 * 60, wake: 7 * 60 },
  { id: "8h", label: "8 h", bed: 23 * 60, wake: 7 * 60 },
  { id: "9h", label: "9 h", bed: 22 * 60, wake: 7 * 60 }
];

// ---------------------------------------------------------------------------
// 5-Language UI Dictionary (es, en, ja, ko, hi)
// ---------------------------------------------------------------------------
const COUPLE_STRINGS = {
  es: {
    title: "Nuestro Rincón",
    subtitle: "Todo lo que comparten en tiempo real",
    dayTogether: "día juntos",
    daysTogether: "días juntos",
    dayFriends: "día de amistad",
    daysFriends: "días de amistad",
    modeCouple: "Modo Pareja",
    modeFriends: "Modo Amigos",
    pairStatusLinked: "Vinculados",
    pairStatusPending: "Pendiente",
    pairStatusSolo: "Sin vincular",
    managePairing: "Gestionar vínculo",
    unlinkAction: "Desvincular",
    unlinkingAction: "Quitando…",
    anniversaryLabel: "Aniversario / inicio",
    reunionLabel: "Próximo reencuentro",
    saveDates: "Guardar fechas",
    reunionIn: "Faltan {d} días para verse",
    reunionToday: "¡Hoy es el día de verse!",
    reunionUnset: "Elige una fecha especial",
    tabs: [
      "Cartas", "Mascota", "Recetas", "Deseos", "NoteIt",
      "Citas", "Susurros", "Cápsulas", "Frasco", "Historia", "Sueño"
    ],
    all: "Todas", pending: "Pendientes", completed: "Hechas",
    copy: "Copiar", share: "Compartir", saveJar: "Al frasco", sendChat: "Al chat",
    add: "Agregar", save: "Guardar", cancel: "Cancelar", delete: "Eliminar", open: "Abrir",
    close: "Cerrar", clear: "Limpiar",
    petTitle: "Mascota Compartida",
    petLove: "Amor", petEnergy: "Energía", petBelly: "Barriga",
    petFeed: "Alimentar", petPlay: "Jugar", petNap: "Descansar",
    petShop: "Tienda y Ropero", petCoins: "monedas", petLevel: "Nivel",
    petRescue: "Rescatar y cuidar", petAdoptNew: "Adoptar de nuevo",
    petStatusActive: "Feliz", petStatusHungry: "Con hambre",
    petStatusRunaway: "Se fue de paseo", petStatusDeceased: "En las estrellas",
    petEquip: "Usar", petEquipped: "Puesto", petBuy: "Comprar",
    petNamePlaceholder: "Nombre de la mascota",
    petTapHint: "Toca, haz doble toque o mantén presionado",
    noteItHonest: "Nota honesta: fijar NoteIt como widget en la pantalla de inicio es exclusivo de Android. Desde la web y iPhone Safari puedes dibujar, guardar en la galería y enviarlo al chat.",
    cupidoHonest: "Nota honesta: el generador con Cupido AI usa Firebase AI Logic / App Check en Android (no se guardan claves secretas de IA en la web). Aquí tienes el planificador completo con tus gustos guardados y sincronizados.",
    sleepHonest: "Nota honesta: Health Connect, sincronización con Wear OS y detección automática de sueño en segundo plano son exclusivos de Android y reloj. En web y iPhone Safari puedes registrar y comparar tu sueño manualmente.",
    whisperNote: "Máx. 15 s · En iPhone Safari el audio se activa tras tocar un botón.",
    whisperRec: "Grabar", whisperStop: "Detener", whisperSave: "Guardar susurro",
    whisperPlay: "Escuchar", whisperPlaying: "Detener audio",
    capsuleLocked: "Cápsula sellada", capsuleReady: "¡Lista para abrir!",
    capsuleAuthorPreview: "Vista previa (autor)",
    capsuleUnlockAt: "Se abre en:",
    capsuleTypeMood: "Por ánimo", capsuleTypeTimed: "Con candado de tiempo",
    storyProgress: "Logros desbloqueados",
    sleepLogBtn: "Registrar sueño", sleepMine: "Tu último", sleepPartner: "Pareja",
    sleepShort: "Poco", sleepLight: "Ligero", sleepFull: "Completo",
    emptyList: "Aún no hay elementos aquí. ¡Agrega el primero!",
    savedToast: "Guardado en tiempo real",
    copiedToast: "Copiado al portapapeles"
  },
  en: {
    title: "Our Space",
    subtitle: "Everything you share in real time",
    dayTogether: "day together",
    daysTogether: "days together",
    dayFriends: "day of friendship",
    daysFriends: "days of friendship",
    modeCouple: "Couple Mode",
    modeFriends: "Friends Mode",
    pairStatusLinked: "Linked",
    pairStatusPending: "Pending",
    pairStatusSolo: "Not linked",
    managePairing: "Manage link",
    unlinkAction: "Unlink",
    unlinkingAction: "Removing…",
    anniversaryLabel: "Anniversary / start",
    reunionLabel: "Next reunion",
    saveDates: "Save dates",
    reunionIn: "{d} days until you meet",
    reunionToday: "Today is reunion day!",
    reunionUnset: "Pick a special date",
    tabs: [
      "Letters", "Pet", "Recipes", "Wishes", "NoteIt",
      "Dates", "Whispers", "Capsules", "Jar", "Story", "Sleep"
    ],
    all: "All", pending: "Pending", completed: "Done",
    copy: "Copy", share: "Share", saveJar: "To Jar", sendChat: "To Chat",
    add: "Add", save: "Save", cancel: "Cancel", delete: "Delete", open: "Open",
    close: "Close", clear: "Clear",
    petTitle: "Shared Pet",
    petLove: "Love", petEnergy: "Energy", petBelly: "Belly",
    petFeed: "Feed", petPlay: "Play", petNap: "Nap",
    petShop: "Shop & Wardrobe", petCoins: "coins", petLevel: "Level",
    petRescue: "Rescue & care", petAdoptNew: "Adopt again",
    petStatusActive: "Happy", petStatusHungry: "Hungry",
    petStatusRunaway: "Went away", petStatusDeceased: "In the stars",
    petEquip: "Wear", petEquipped: "Equipped", petBuy: "Buy",
    petNamePlaceholder: "Pet name",
    petTapHint: "Tap, double-tap, or press and hold",
    noteItHonest: "Honest note: pinning NoteIt as a home-screen widget is Android-only. On web and iPhone Safari you can draw, save to gallery, and send to chat.",
    cupidoHonest: "Honest note: Cupido AI uses Firebase AI Logic / App Check on Android (no AI secret keys are placed in web code). You can still plan dates using your synced tastes.",
    sleepHonest: "Honest note: Health Connect, Wear OS watch sync, and automatic background sleep tracking are Android/Wear OS-only. On web and iPhone Safari you can log and compare sleep manually.",
    whisperNote: "Max 15s · On iPhone Safari audio unlocks after tapping a button.",
    whisperRec: "Record", whisperStop: "Stop", whisperSave: "Save whisper",
    whisperPlay: "Play", whisperPlaying: "Stop audio",
    capsuleLocked: "Sealed capsule", capsuleReady: "Ready to open!",
    capsuleAuthorPreview: "Author preview",
    capsuleUnlockAt: "Unlocks in:",
    capsuleTypeMood: "By mood", capsuleTypeTimed: "Time-locked",
    storyProgress: "Milestones unlocked",
    sleepLogBtn: "Log sleep", sleepMine: "Your latest", sleepPartner: "Partner",
    sleepShort: "Short", sleepLight: "Light", sleepFull: "Full",
    emptyList: "Nothing here yet. Add the first one!",
    savedToast: "Saved in real time",
    copiedToast: "Copied to clipboard"
  },
  ja: {
    title: "ふたりの空間",
    subtitle: "リアルタイムで共有する毎日",
    daysTogether: "日一緒に",
    daysFriends: "日間の友情",
    modeCouple: "カップル",
    modeFriends: "フレンド",
    pairStatusLinked: "連携済み",
    pairStatusSolo: "未連携",
    managePairing: "6桁コード / 連携",
    anniversaryLabel: "記念日",
    reunionLabel: "次に会う日",
    saveDates: "日付を保存",
    reunionIn: "再会まであと{d}日",
    reunionToday: "今日は会える日！",
    reunionUnset: "特別な日を選択",
    tabs: [
      "手紙", "ペット", "レシピ", "願い", "NoteIt",
      "デート", "ささやき", "カプセル", "小瓶", "記録", "睡眠"
    ],
    all: "すべて", pending: "未完了", completed: "完了",
    copy: "コピー", share: "共有", saveJar: "小瓶へ", sendChat: "チャットへ",
    add: "追加", save: "保存", cancel: "閉じる", delete: "削除", open: "開く",
    close: "閉じる", clear: "消去",
    petTitle: "共有ペット",
    petLove: "愛情", petEnergy: "元気", petBelly: "満腹",
    petFeed: "ごはん", petPlay: "遊ぶ", petNap: "休憩",
    petShop: "ショップと衣装", petCoins: "コイン", petLevel: "Lv",
    petRescue: "お迎えする", petAdoptNew: "もう一度育てる",
    petStatusActive: "ごきげん", petStatusHungry: "おなかペコペコ",
    petStatusRunaway: "お出かけ中", petStatusDeceased: "お星さまへ",
    petEquip: "着る", petEquipped: "着用中", petBuy: "購入",
    petNamePlaceholder: "ペットの名前",
    petTapHint: "タップ・ダブルタップ・長押し",
    noteItHonest: "注意：ホーム画面ウィジェット固定はAndroid専用です。Web/iPhoneでは描画・保存・チャット送信が可能です。",
    cupidoHonest: "注意：Cupido AIはAndroidのApp Check/Firebase AI Logic専用のため、Webには秘密鍵を含めていません。",
    sleepHonest: "注意：Health Connect・Wear OS連携・自動睡眠計測はAndroid/時計専用です。Webでは手動記録ができます。",
    whisperNote: "最大15秒 · iPhone Safariでは操作後に音声が有効になります。",
    whisperRec: "録音", whisperStop: "停止", whisperSave: "保存",
    whisperPlay: "再生", whisperPlaying: "停止",
    capsuleLocked: "封印カプセル", capsuleReady: "開封できます！",
    capsuleAuthorPreview: "作成者プレビュー",
    capsuleUnlockAt: "開封まで：",
    capsuleTypeMood: "気分別", capsuleTypeTimed: "時間ロック",
    storyProgress: "達成した記録",
    sleepLogBtn: "睡眠を記録", sleepMine: "自分", sleepPartner: "相手",
    sleepShort: "短い", sleepLight: "軽め", sleepFull: "十分",
    emptyList: "まだありません。最初の一つを追加しましょう。",
    savedToast: "保存しました",
    copiedToast: "コピーしました"
  },
  ko: {
    title: "우리 공간",
    subtitle: "실시간으로 함께 나누는 모든 것",
    daysTogether: "일 함께",
    daysFriends: "일 우정",
    modeCouple: "연인 모드",
    modeFriends: "친구 모드",
    pairStatusLinked: "연결됨",
    pairStatusSolo: "연결 안 됨",
    managePairing: "6자리 코드 / 연결",
    anniversaryLabel: "기념일",
    reunionLabel: "다음 만남",
    saveDates: "날짜 저장",
    reunionIn: "만남까지 {d}일",
    reunionToday: "오늘은 만나는 날!",
    reunionUnset: "특별한 날짜 선택",
    tabs: [
      "편지", "펫", "레시피", "소원", "NoteIt",
      "데이트", "음성", "캡슐", "유리병", "스토리", "수면"
    ],
    all: "전체", pending: "대기", completed: "완료",
    copy: "복사", share: "공유", saveJar: "유리병", sendChat: "채팅으로",
    add: "추가", save: "저장", cancel: "취소", delete: "삭제", open: "열기",
    close: "닫기", clear: "지우기",
    petTitle: "함께 키우는 펫",
    petLove: "사랑", petEnergy: "에너지", petBelly: "배부름",
    petFeed: "밥주기", petPlay: "놀기", petNap: "휴식",
    petShop: "상점 및 옷장", petCoins: "코인", petLevel: "Lv",
    petRescue: "돌보기", petAdoptNew: "다시 입양",
    petStatusActive: "행복", petStatusHungry: "배고픔",
    petStatusRunaway: "외출 중", petStatusDeceased: "별이 됨",
    petEquip: "착용", petEquipped: "착용 중", petBuy: "구매",
    petNamePlaceholder: "펫 이름",
    petTapHint: "탭, 더블탭, 길게 누르기",
    noteItHonest: "안내: 홈 화면 위젯 고정은 Android 전용입니다. 웹/iPhone에서는 그리기, 저장, 채팅 전송이 가능합니다.",
    cupidoHonest: "안내: Cupido AI는 Android App Check/Firebase AI Logic 전용이며 웹에는 AI 비밀 키가 포함되지 않습니다.",
    sleepHonest: "안내: Health Connect, Wear OS 연동, 자동 수면 측정은 Android/워치 전용입니다. 웹에서는 수동 기록을 지원합니다.",
    whisperNote: "최대 15초 · iPhone Safari는 버튼 탭 후 오디오가 활성화됩니다.",
    whisperRec: "녹음", whisperStop: "정지", whisperSave: "저장",
    whisperPlay: "듣기", whisperPlaying: "중지",
    capsuleLocked: "봉인된 캡슐", capsuleReady: "열 수 있어요!",
    capsuleAuthorPreview: "작성자 미리보기",
    capsuleUnlockAt: "열림까지:",
    capsuleTypeMood: "기분별", capsuleTypeTimed: "시간 잠금",
    storyProgress: "달성한 기록",
    sleepLogBtn: "수면 기록", sleepMine: "내 기록", sleepPartner: "상대",
    sleepShort: "부족", sleepLight: "보통", sleepFull: "충분",
    emptyList: "아직 항목이 없습니다. 첫 번째를 추가해 보세요!",
    savedToast: "실시간 저장됨",
    copiedToast: "복사됨"
  },
  hi: {
    title: "हमारा कोना",
    subtitle: "जो कुछ आप साथ साझा करते हैं",
    daysTogether: "दिन साथ",
    daysFriends: "दिन दोस्ती",
    modeCouple: "कपल मोड",
    modeFriends: "दोस्त मोड",
    pairStatusLinked: "जुड़े हुए",
    pairStatusSolo: "जुड़ा नहीं",
    managePairing: "6 अंकों का कोड / लिंक",
    anniversaryLabel: "सालगिरह",
    reunionLabel: "अगली मुलाकात",
    saveDates: "तिथियाँ सहेजें",
    reunionIn: "मिलने में {d} दिन",
    reunionToday: "आज मिलने का दिन है!",
    reunionUnset: "खास दिन चुनें",
    tabs: [
      "पत्र", "पालतू", "व्यंजन", "इच्छाएँ", "NoteIt",
      "डेट्स", "फुसफुसाहट", "कैप्सूल", "जार", "कहानी", "नींद"
    ],
    all: "सभी", pending: "बाकी", completed: "पूर्ण",
    copy: "कॉपी", share: "शेयर", saveJar: "जार में", sendChat: "चैट में",
    add: "जोड़ें", save: "सहेजें", cancel: "रद्द करें", delete: "हटाएँ", open: "खोलें",
    close: "बंद करें", clear: "साफ़ करें",
    petTitle: "साझा पालतू",
    petLove: "प्यार", petEnergy: "ऊर्जा", petBelly: "भूख",
    petFeed: "खिलाएँ", petPlay: "खेलें", petNap: "आराम",
    petShop: "दुकान और कपड़े", petCoins: "सिक्के", petLevel: "स्तर",
    petRescue: "देखभाल करें", petAdoptNew: "फिर से अपनाएँ",
    petStatusActive: "खुश", petStatusHungry: "भूखा",
    petStatusRunaway: "बाहर गया", petStatusDeceased: "सितारों में",
    petEquip: "पहनें", petEquipped: "पहना है", petBuy: "खरीदें",
    petNamePlaceholder: "पालतू का नाम",
    petTapHint: "टैप, डबल-टैप या दबाकर रखें",
    noteItHonest: "नोट: होम स्क्रीन विजेट केवल Android के लिए है। वेब/iPhone Safari में आप ड्रॉ, सेव और चैट भेज सकते हैं।",
    cupidoHonest: "नोट: Cupido AI Android के App Check/Firebase AI Logic पर चलता है; वेब कोड में कोई गुप्त AI कुंजी नहीं है।",
    sleepHonest: "नोट: Health Connect, Wear OS सिंक और ऑटो स्लीप ट्रैकिंग केवल Android/घड़ी के लिए हैं। वेब पर आप मैन्युअल लॉग कर सकते हैं।",
    whisperNote: "अधिकतम 15 सेकंड · iPhone Safari में टैप के बाद ऑडियो चालू होता है।",
    whisperRec: "रिकॉर्ड", whisperStop: "रोकें", whisperSave: "सहेजें",
    whisperPlay: "सुनें", whisperPlaying: "रोकें",
    capsuleLocked: "सीलबंद कैप्सूल", capsuleReady: "खोलने के लिए तैयार!",
    capsuleAuthorPreview: "लेखक पूर्वावलोकन",
    capsuleUnlockAt: "खुलने का समय:",
    capsuleTypeMood: "मूड अनुसार", capsuleTypeTimed: "समय लॉक",
    storyProgress: "पूरी हुई उपलब्धियाँ",
    sleepLogBtn: "नींद दर्ज करें", sleepMine: "मेरा", sleepPartner: "साथी",
    sleepShort: "कम", sleepLight: "हल्की", sleepFull: "पूरी",
    emptyList: "अभी कुछ नहीं है। पहला जोड़ें!",
    savedToast: "सहेजा गया",
    copiedToast: "कॉपी किया गया"
  }
};

function ct(lang, key) {
  const dict = COUPLE_STRINGS[lang] || COUPLE_STRINGS.es;
  return dict[key] ?? COUPLE_STRINGS.es[key] ?? key;
}

// ---------------------------------------------------------------------------
// Module Runtime (cleaned up on tab switch / sign out)
// ---------------------------------------------------------------------------
const whisperRecorder = new WebVoiceRecorder();
const whisperPlayer = new WebVoicePlayer();
let capsuleCountdownTimer = null;
let petBubbleTimer = null;
let whisperTickTimer = null;
let noteItSnapshotDataUrl = null;
let _lastTapAt = 0;
let _longPressTimer = null;

export function stopCoupleRuntime() {
  if (capsuleCountdownTimer) {
    clearInterval(capsuleCountdownTimer);
    capsuleCountdownTimer = null;
  }
  if (petBubbleTimer) {
    clearTimeout(petBubbleTimer);
    petBubbleTimer = null;
  }
  if (whisperTickTimer) {
    clearInterval(whisperTickTimer);
    whisperTickTimer = null;
  }
  if (_longPressTimer) {
    clearTimeout(_longPressTimer);
    _longPressTimer = null;
  }
  whisperRecorder.stopSilently();
  whisperPlayer.stop();
}

export function createInitialCoupleState() {
  return {
    subTab: 0,
    letterFilter: "Todas",
    petShopOpen: false,
    petShopCategory: "Todos",
    petBubble: "",
    petGesture: "idle",
    petNameDraft: "",
    petNameDirty: false,
    recipeFilter: "all",
    recipeTitle: "",
    recipeIngredients: "",
    recipeNotes: "",
    recipeEmoji: "🍝",
    recipeFormOpen: false,
    wishFilter: "all",
    wishTitle: "",
    wishDetails: "",
    wishCategory: "Viajes",
    wishEmoji: "✈️",
    wishFormOpen: false,
    noteItColor: "#ff4d7d",
    noteItBrush: 8,
    noteItTitle: "Para ti hoy",
    homeDateRecipe: HOME_DATE_RECIPES[0],
    homeDateMovie: HOME_DATE_MOVIES[0],
    homeDateAmbience: HOME_DATE_AMBIENCES[0],
    tasteFood: TASTE_FOOD_OPTIONS[0],
    tasteVibe: TASTE_VIBE_OPTIONS[0],
    tasteMusic: TASTE_MUSIC_OPTIONS[0],
    tasteBudget: TASTE_BUDGET_OPTIONS[1],
    whisperRecording: false,
    whisperSec: 0,
    whisperTag: "Te extraño",
    whisperTitle: "",
    whisperDraftBase64: null,
    whisperDraftSec: 0,
    whisperPlayingId: null,
    whisperError: "",
    capsuleMode: "mood", // "mood" | "timed"
    capsuleMood: "extraño",
    capsulePreset: "1h", // "1h" | "tomorrow" | "1w" | "1m" | "custom"
    capsuleCustomDate: "",
    capsuleTitle: "",
    capsuleBody: "",
    jarTitle: "",
    jarBody: "",
    jarFormOpen: false,
    storyTitle: "",
    storyBody: "",
    storyEmoji: "💞",
    storyDate: "",
    storyFormOpen: false,
    sleepBedMin: 23 * 60,
    sleepWakeMin: 7 * 60,
    sleepNote: "",
    anniversaryDraft: "",
    reunionDraft: "",
    datesDirty: false
  };
}

// ---------------------------------------------------------------------------
// Shared Pure Helpers (matching Android BondModeHelper, PetLifecycleHelper, SleepHelper)
// ---------------------------------------------------------------------------
export function extractBondMode(rawTastes) {
  const s = String(rawTastes || "");
  if (s.startsWith(BOND_PREFIX_FRIENDS)) return "friends";
  return "couple";
}

export function cleanTastes(rawTastes) {
  const s = String(rawTastes || "");
  if (s.startsWith(BOND_PREFIX_FRIENDS)) return s.slice(BOND_PREFIX_FRIENDS.length);
  if (s.startsWith(BOND_PREFIX_COUPLE)) return s.slice(BOND_PREFIX_COUPLE.length);
  return s;
}

export function encodeBondMode(mode, rawTastes) {
  const body = cleanTastes(rawTastes).trim();
  const prefix = mode === "friends" ? BOND_PREFIX_FRIENDS : BOND_PREFIX_COUPLE;
  return `${prefix}${body}`.slice(0, 1200);
}

export function parseUnlockedOutfits(rawCsv) {
  const base = new Set(["crown", "bow"]);
  String(rawCsv || "")
    .split(",")
    .map((x) => x.trim().toLowerCase())
    .filter(Boolean)
    .forEach((id) => base.add(id));
  return base;
}

export function computePetState(couple, daysTogether = 1, nowMs = Date.now()) {
  const c = couple || {};
  const speciesId = PET_SPECIES.some((s) => s.id === c.petSpecies) ? c.petSpecies : "kitty";
  const species = PET_SPECIES.find((s) => s.id === speciesId) || PET_SPECIES[1];
  const unlocked = parseUnlockedOutfits(c.petUnlockedOutfits);
  const outfitId = PET_OUTFITS.some((o) => o.id === c.petOutfit) ? c.petOutfit : "bow";
  const outfit = PET_OUTFITS.find((o) => o.id === outfitId) || PET_OUTFITS[1];

  const rawHappiness = Number.isFinite(Number(c.petHappiness)) ? Number(c.petHappiness) : 82;
  const rawEnergy = Number.isFinite(Number(c.petEnergy)) ? Number(c.petEnergy) : 78;
  const rawHunger = Number.isFinite(Number(c.petHunger)) ? Number(c.petHunger) : 76;
  const lastFedMs = Number(c.petLastFedAtMillis || 0);
  const lastCaredMs = Number(c.petLastCaredAtMillis || 0);
  const lastRefMs = Math.max(lastFedMs, lastCaredMs);
  const hoursIdle = lastRefMs > 0 ? Math.max(0, (nowMs - lastRefMs) / 3600000) : 0;

  // Match Android PetLifecycleHelper gentle decay
  const hungerDecay = lastFedMs > 0 ? Math.floor((nowMs - lastFedMs) / (3600000 * 3)) * 5 : 0;
  const energyDecay = lastCaredMs > 0 ? Math.floor((nowMs - lastCaredMs) / (3600000 * 6)) * 3 : 0;
  const loveDecay = lastCaredMs > 0 ? Math.floor((nowMs - lastCaredMs) / (3600000 * 8)) * 2 : 0;

  const hunger = Math.max(0, Math.min(100, Math.round(rawHunger - hungerDecay)));
  const energy = Math.max(0, Math.min(100, Math.round(rawEnergy - energyDecay)));
  const happiness = Math.max(0, Math.min(100, Math.round(rawHappiness - loveDecay)));

  let status = String(c.petStatus || "active");
  if (status !== "deceased" && status !== "runaway") {
    if (hoursIdle >= 24 * 14 && hunger === 0) status = "deceased";
    else if (hoursIdle >= 24 * 5 && hunger <= 10) status = "runaway";
    else if (hunger <= 25) status = "hungry";
    else status = "active";
  }

  const bonusXp = Math.max(0, Math.min(100000, Math.round(Number(c.petStageBonusXp || 0))));
  const growthScore = Math.max(1, daysTogether) + Math.floor(bonusXp / 5);
  const level = Math.max(1, Math.min(99, Math.floor(growthScore / 15) + 1));
  let stage = PET_STAGES[0];
  for (const st of PET_STAGES) {
    if (growthScore >= st.minScore) stage = st;
  }
  const coins = Math.max(0, Math.min(1000000, Math.round(Number(c.petCoins ?? 60))));
  const name = String(c.petName || species.name).trim().slice(0, 40) || species.name;
  const unlockedPets = readUnlockedSpeciesSet(speciesId);

  return {
    species, outfit, unlocked, unlockedPets, name, status,
    happiness, energy, hunger,
    bonusXp, growthScore, level, stage, coins,
    hoursIdle
  };
}

export function evaluateSleepQuality(durationMinutes) {
  if (durationMinutes >= 420) return { key: "full", emoji: "🌟" };
  if (durationMinutes >= 300) return { key: "light", emoji: "🌙" };
  return { key: "short", emoji: "😴" };
}

function calcSleepDuration(bedMin, wakeMin) {
  const b = ((Math.round(bedMin) % 1440) + 1440) % 1440;
  const w = ((Math.round(wakeMin) % 1440) + 1440) % 1440;
  const diff = w >= b ? w - b : (1440 - b) + w;
  return Math.max(15, Math.min(1440, diff || 30));
}

function fmtMinutes(min) {
  const m = ((Math.round(min) % 1440) + 1440) % 1440;
  return `${String(Math.floor(m / 60)).padStart(2, "0")}:${String(m % 60).padStart(2, "0")}`;
}

function fmtDuration(mins) {
  const h = Math.floor(mins / 60);
  const m = mins % 60;
  if (h === 0) return `${m}m`;
  if (m === 0) return `${h}h`;
  return `${h}h ${m}m`;
}

function extractCalendarYmd(ms) {
  const num = Number(ms);
  const d = new Date(num);
  if (num % 86400000 === 0) {
    return { y: d.getUTCFullYear(), m: d.getUTCMonth(), d: d.getUTCDate() };
  }
  return { y: d.getFullYear(), m: d.getMonth(), d: d.getDate() };
}

function daysBetweenLocalMidnights(fromMs, toMs) {
  const a = extractCalendarYmd(fromMs);
  const b = extractCalendarYmd(toMs);
  const fromUtcNoon = Date.UTC(a.y, a.m, a.d, 12, 0, 0, 0);
  const toUtcNoon = Date.UTC(b.y, b.m, b.d, 12, 0, 0, 0);
  return Math.round((toUtcNoon - fromUtcNoon) / 86400000);
}

function formatDateInput(ms) {
  if (!ms || !Number.isFinite(Number(ms))) return "";
  const { y, m, d } = extractCalendarYmd(ms);
  return `${y}-${String(m + 1).padStart(2, "0")}-${String(d).padStart(2, "0")}`;
}

function parseDateInputToMillis(str) {
  const s = String(str || "").trim();
  const match = /^(\d{4})-(\d{2})-(\d{2})$/.exec(s);
  if (!match) return null;
  const y = Number(match[1]);
  const m = Number(match[2]);
  const d = Number(match[3]);
  if (m < 1 || m > 12 || d < 1 || d > 31) return null;
  return new Date(y, m - 1, d, 12, 0, 0, 0).getTime();
}

function parseLocalDateTimeInput(str) {
  const s = String(str || "").trim();
  const dtMatch = /^(\d{4})-(\d{2})-(\d{2})T(\d{2}):(\d{2})/.exec(s);
  if (dtMatch) {
    return new Date(
      Number(dtMatch[1]),
      Number(dtMatch[2]) - 1,
      Number(dtMatch[3]),
      Number(dtMatch[4]),
      Number(dtMatch[5]),
      0,
      0
    ).getTime();
  }
  return parseDateInputToMillis(s);
}

function formatCountdownMs(ms) {
  const s = Math.max(0, Math.floor(ms / 1000));
  const d = Math.floor(s / 86400);
  const h = Math.floor((s % 86400) / 3600);
  const m = Math.floor((s % 3600) / 60);
  const sec = s % 60;
  if (d > 0) return `${d}d ${h}h ${m}m`;
  if (h > 0) return `${h}h ${String(m).padStart(2, "0")}m ${String(sec).padStart(2, "0")}s`;
  return `${String(m).padStart(2, "0")}:${String(sec).padStart(2, "0")}`;
}

function capsuleUnlockMs(preset, customDateStr, nowMs) {
  if (preset === "1h") return nowMs + 3600 * 1000;
  if (preset === "tomorrow") {
    const d = new Date(nowMs);
    d.setDate(d.getDate() + 1);
    d.setHours(9, 0, 0, 0);
    return d.getTime();
  }
  if (preset === "1w") return nowMs + 7 * 86400000;
  if (preset === "1m") return nowMs + 30 * 86400000;
  if (preset === "custom" && customDateStr) {
    const parsed = parseLocalDateTimeInput(customDateStr);
    if (Number.isFinite(parsed) && parsed > nowMs) return parsed;
  }
  return nowMs + 3600 * 1000;
}

function extractCapsuleLabel(rawCat) {
  const s = String(rawCat || "");
  if (s.startsWith(TIMELOCK_PREFIX)) return s.slice(TIMELOCK_PREFIX.length) || "Tiempo";
  return s || "Apoyo";
}

function parseSavedTastes(raw) {
  const clean = cleanTastes(raw);
  const out = {};
  for (const seg of clean.split("|")) {
    const idx = seg.indexOf(":");
    if (idx > 0) out[seg.slice(0, idx).trim().toLowerCase()] = seg.slice(idx + 1).trim();
  }
  return out;
}

function buildPlanSuggestion(food, vibe, music, budget) {
  return `Cita ideal (${budget}): disfrutar ${food} con ambiente de ${vibe}, playlist de ${music} y 20 minutos sin celulares para conversar.`;
}

function copyText(text, toastFn, lang) {
  if (navigator.clipboard?.writeText) {
    navigator.clipboard.writeText(text).then(() => toastFn(ct(lang, "copiedToast"))).catch(() => {});
    return;
  }
  const ta = document.createElement("textarea");
  ta.value = text;
  ta.style.position = "fixed";
  ta.style.opacity = "0";
  document.body.appendChild(ta);
  ta.select();
  try { document.execCommand("copy"); } catch { /* ignore */ }
  ta.remove();
  toastFn(ct(lang, "copiedToast"));
}

function honestBanner(el, text) {
  return el("div", { class: "couple-note-honest", role: "note" }, [
    el("span", { text: "ℹ️" }),
    el("span", { text })
  ]);
}

function emptyBox(el, emoji, text) {
  return el("div", { class: "couple-empty" }, [
    el("div", { class: "couple-empty-emoji", text: emoji }),
    el("div", { class: "muted", text })
  ]);
}

// ---------------------------------------------------------------------------
// Main View Renderer
// ---------------------------------------------------------------------------
export function renderCoupleView(ctx) {
  const {
    el, lang, cs, couple, profile, myUid, myName, partnerName, partnerHandle,
    myAvatarBase64 = null, myPhotoUrl = null,
    partnerAvatarBase64 = null, partnerPhotoUrl = null,
    isLinked, hasCouplePointer = false, hasPendingLink = false, unlinkBusy = false,
    daysTogether, anniversaryMillis, reunionMillis,
    memories, blindQuestions, recipes, wishlist, sleepLogs,
    nowMs, toast, rerender,
    onOpenPairing, onUnlink = null, onSetBondMode, onSaveDates,
    onUpdatePet, onPurchaseOrEquipOutfit,
    onAddRecipe, onToggleRecipe, onDeleteRecipe,
    onAddWishlist, onToggleWishlist, onDeleteWishlist,
    onSaveMemory, onDeleteMemory, onOpenCapsule,
    onSaveNoteItGallery, onSendNoteItToChat,
    onSaveTastes, onSaveWhisper, onSaveSleep, onDeleteSleep,
    onSendTextToChat
  } = ctx;

  const bondMode = extractBondMode(couple?.coupleTastes);
  const isFriends = bondMode === "friends";
  const tabLabels = ct(lang, "tabs");

  // Keep capsule countdown ticking only while viewing Capsules tab
  if (cs.subTab === 7) {
    if (!capsuleCountdownTimer) {
      capsuleCountdownTimer = setInterval(() => {
        if (cs.subTab === 7 && !["INPUT", "TEXTAREA", "SELECT"].includes(document.activeElement?.tagName || "")) {
          rerender();
        }
      }, 1000);
    }
  } else if (capsuleCountdownTimer) {
    clearInterval(capsuleCountdownTimer);
    capsuleCountdownTimer = null;
  }

  // Sync date drafts when not dirty
  if (!cs.datesDirty) {
    cs.anniversaryDraft = formatDateInput(anniversaryMillis);
    cs.reunionDraft = formatDateInput(reunionMillis);
  }

  // Sync tastes drafts lazily
  const savedTastes = parseSavedTastes(couple?.coupleTastes);
  if (!cs._tastesInitialized && couple?.coupleTastes) {
    if (savedTastes.comida) cs.tasteFood = savedTastes.comida;
    if (savedTastes.ambiente) cs.tasteVibe = savedTastes.ambiente;
    if (savedTastes.musica) cs.tasteMusic = savedTastes.musica;
    if (savedTastes.presupuesto) cs.tasteBudget = savedTastes.presupuesto;
    cs._tastesInitialized = true;
  }

  const root = el("section", { class: "couple-shell", "aria-label": ct(lang, "title") });

  // 1. Relationship / Pairing Summary Header — exact local calendar day diff
  const reunionDays = reunionMillis && Number(reunionMillis) > 0
    ? daysBetweenLocalMidnights(nowMs, Number(reunionMillis))
    : null;
  const reunionPastLabel = lang === "en"
    ? "Date passed ({d}d ago)"
    : lang === "ja"
      ? "経過（{d}日前）"
      : lang === "ko"
        ? "지난 날짜 ({d}일 전)"
        : lang === "hi"
          ? "तिथि बीत गई ({d} दिन पहले)"
          : "Fecha pasada (hace {d} días)";
  const reunionText = reunionDays === null
    ? ct(lang, "reunionUnset")
    : reunionDays < 0
      ? reunionPastLabel.replace("{d}", String(Math.abs(reunionDays)))
      : reunionDays === 0
        ? ct(lang, "reunionToday")
        : ct(lang, "reunionIn").replace("{d}", String(reunionDays));

  const makeHeroAvatar = (name, b64, url, testId, overlap = false) => {
    const initial = (String(name || "💞").trim()[0] || "💞").toUpperCase();
    const cleanB64 = typeof b64 === "string" ? b64.replace(/\s+/g, "").replace(/^data:image\/[^;]+;base64,/i, "") : "";
    const validUrl = !cleanB64 && typeof url === "string" && /^https?:\/\//i.test(url) ? url.trim() : "";
    const content = cleanB64
      ? el("img", { src: `data:image/jpeg;base64,${cleanB64}`, alt: `Avatar de ${name || ""}`, style: { width: "100%", height: "100%", objectFit: "cover", objectPosition: "center", borderRadius: "50%" }, onerror: (e) => { e.target.replaceWith(document.createTextNode(initial)); } })
      : validUrl
        ? el("img", { src: validUrl, alt: `Avatar de ${name || ""}`, style: { width: "100%", height: "100%", objectFit: "cover", objectPosition: "center", borderRadius: "50%" }, onerror: (e) => { e.target.replaceWith(document.createTextNode(initial)); } })
        : el("span", { text: initial });
    return el("div", {
      class: "chat-avatar sm",
      "data-testid": testId,
      style: {
        width: "36px",
        height: "36px",
        minWidth: "36px",
        minHeight: "36px",
        aspectRatio: "1 / 1",
        borderRadius: "50%",
        flexShrink: "0",
        marginLeft: overlap ? "-10px" : "0",
        border: "2px solid var(--surface)"
      }
    }, [content]);
  };

  const headerCard = el("div", { class: "card couple-hero" }, [
    el("div", { class: "couple-hero-top" }, [
      el("div", { style: { display: "flex", alignItems: "center", gap: "10px", minWidth: "0", flex: "1 1 auto" } }, [
        el("div", { style: { display: "flex", alignItems: "center", flexShrink: "0" } }, [
          makeHeroAvatar(myName, myAvatarBase64, myPhotoUrl, "couple_self_avatar", false),
          makeHeroAvatar(partnerName, partnerAvatarBase64, partnerPhotoUrl, "couple_partner_avatar", true)
        ]),
        el("div", { style: { minWidth: "0", flex: "1 1 auto" } }, [
          el("h2", { class: "couple-hero-title", text: `${isFriends ? "🤝" : "💞"} ${ct(lang, "title")}` }),
          el("div", { class: "muted", style: { overflowWrap: "anywhere" }, text: `${myName} & ${partnerName}${partnerHandle ? ` (${partnerHandle})` : ""}` })
        ])
      ]),
      el("div", { class: "couple-hero-badges" }, [
        el("span", {
          class: `couple-pill ${isLinked ? "ok" : "warn"}`,
          text: isLinked
            ? `● ${ct(lang, "pairStatusLinked")}`
            : hasPendingLink
              ? `◐ ${ct(lang, "pairStatusPending")}`
              : `○ ${ct(lang, "pairStatusSolo")}`
        }),
        el("span", {
          class: "couple-pill accent",
          text: (() => {
            const safeDays = Math.max(1, Number(daysTogether) || 1);
            const unitKey = isFriends
              ? (safeDays === 1 ? "dayFriends" : "daysFriends")
              : (safeDays === 1 ? "dayTogether" : "daysTogether");
            return `${safeDays} ${ct(lang, unitKey)}`;
          })()
        })
      ])
    ]),
    el("div", { class: "couple-hero-actions" }, [
      el("button", {
        type: "button",
        class: `chip-btn ${!isFriends ? "active" : ""}`,
        "data-testid": "couple_mode_btn",
        onclick: () => {
          playSound("SWITCH_TOGGLE");
          onSetBondMode("couple");
        }
      }, [el("span", { text: `💞 ${ct(lang, "modeCouple")}` })]),
      el("button", {
        type: "button",
        class: `chip-btn ${isFriends ? "active" : ""}`,
        "data-testid": "friends_mode_btn",
        onclick: () => {
          playSound("SWITCH_TOGGLE");
          onSetBondMode("friends");
        }
      }, [el("span", { text: `🤝 ${ct(lang, "modeFriends")}` })]),
      el("button", {
        type: "button",
        class: "btn btn-soft",
        "data-testid": "couple_manage_pair_btn",
        onclick: () => {
          playSound("TAP");
          onOpenPairing();
        }
      }, [el("span", { text: `🔗 ${ct(lang, "managePairing")}` })]),
      ((isLinked || hasCouplePointer) && typeof onUnlink === "function")
        ? el("button", {
            type: "button",
            class: "btn btn-danger btn-sm",
            "data-testid": "couple_unlink_btn",
            disabled: Boolean(unlinkBusy),
            style: { minHeight: "44px" },
            "aria-label": ct(lang, "unlinkAction"),
            onclick: () => {
              playSound("ALERT");
              onUnlink();
            }
          }, [el("span", { text: unlinkBusy ? ct(lang, "unlinkingAction") : ct(lang, "unlinkAction") })])
        : null
    ]),
    el("div", { class: "couple-dates-row" }, [
      el("label", { class: "couple-date-field" }, [
        el("span", { class: "couple-field-label", text: `📅 ${ct(lang, "anniversaryLabel")}` }),
        el("input", {
          id: "couple-anniv-input",
          type: "date",
          class: "input",
          value: cs.anniversaryDraft,
          oninput: (e) => { cs.anniversaryDraft = e.target.value; cs.datesDirty = true; }
        })
      ]),
      el("label", { class: "couple-date-field" }, [
        el("span", { class: "couple-field-label", text: `✈️ ${ct(lang, "reunionLabel")} · ${reunionText}` }),
        el("input", {
          id: "couple-reunion-input",
          type: "date",
          class: "input",
          value: cs.reunionDraft,
          oninput: (e) => { cs.reunionDraft = e.target.value; cs.datesDirty = true; }
        })
      ]),
      el("button", {
        type: "button",
        class: "btn btn-primary",
        "data-testid": "couple_save_dates_btn",
        onclick: async () => {
          const annivMs = parseDateInputToMillis(cs.anniversaryDraft);
          const reunMs = parseDateInputToMillis(cs.reunionDraft);
          const ok = await onSaveDates(annivMs, reunMs);
          if (ok) {
            cs.datesDirty = false;
            toast(ct(lang, "savedToast"));
          }
        }
      }, [el("span", { text: ct(lang, "saveDates") })])
    ])
  ]);
  root.appendChild(headerCard);

  // 2. Horizontal 11-tab selector matching Android hub_tab_0..10
  const tabIcons = ["💌", "🐣", "🍳", "🌟", "🎨", "🍽️", "🎙️", "⏳", "🫙", "📖", "😴"];
  const tabBar = el("div", { class: "couple-tabs", role: "tablist" },
    tabLabels.map((lbl, idx) =>
      el("button", {
        type: "button",
        role: "tab",
        "aria-selected": cs.subTab === idx ? "true" : "false",
        class: `couple-tab-chip ${cs.subTab === idx ? "active" : ""}`,
        "data-testid": `hub_tab_${idx}`,
        onclick: () => {
          if (cs.subTab === idx) return;
          if (cs.subTab === 6 && idx !== 6) {
            whisperPlayer.stop();
            cs.whisperPlayingId = null;
          }
          playSound("NAV_TAB");
          cs.subTab = idx;
          rerender();
        }
      }, [el("span", { text: `${tabIcons[idx]} ${lbl}` })])
    )
  );
  root.appendChild(tabBar);

  // 3. Active Tab Content
  const safeMemories = Array.isArray(memories) ? memories : [];
  let panel;
  switch (cs.subTab) {
    case 0: panel = renderLettersTab(ctx); break;
    case 1: panel = renderPetTab(ctx); break;
    case 2: panel = renderRecipesTab(ctx); break;
    case 3: panel = renderWishlistTab(ctx); break;
    case 4: panel = renderNoteItTab(ctx, safeMemories); break;
    case 5: panel = renderDatesTab(ctx, safeMemories, savedTastes); break;
    case 6: panel = renderWhispersTab(ctx, safeMemories); break;
    case 7: panel = renderCapsulesTab(ctx, safeMemories); break;
    case 8: panel = renderJarTab(ctx, safeMemories); break;
    case 9: panel = renderStoryTab(ctx, safeMemories); break;
    case 10: panel = renderSleepTab(ctx); break;
    default: panel = renderLettersTab(ctx);
  }
  root.appendChild(panel);

  return root;
}

// ---------------------------------------------------------------------------
// Tab 0 — Cartas / Notas
// ---------------------------------------------------------------------------
function renderLettersTab(ctx) {
  const { el, lang, cs, myName, partnerName, toast, rerender, onSaveMemory, onSendTextToChat } = ctx;
  const catalog = Array.isArray(LOVE_LETTERS_CATALOG) ? LOVE_LETTERS_CATALOG : [];
  const filtered = cs.letterFilter === "Todas"
    ? catalog
    : catalog.filter((l) => String(l.category || "").toLowerCase().includes(cs.letterFilter.toLowerCase()));

  return el("div", { class: "couple-section" }, [
    el("div", { class: "couple-chip-row" },
      LETTER_FILTERS.map((cat) =>
        el("button", {
          type: "button",
          class: `chip-btn ${cs.letterFilter === cat ? "active" : ""}`,
          onclick: () => { cs.letterFilter = cat; playSound("CHIP_SELECT"); rerender(); }
        }, [el("span", { text: cat })])
      )
    ),
    el("div", { class: "couple-grid-2" },
      filtered.map((item) => {
        const body = formatLoveText ? formatLoveText(item.body || item.text || "", partnerName, myName) : (item.body || "");
        return el("article", { class: "card couple-card" }, [
          el("div", { class: "couple-card-head" }, [
            el("span", { class: "couple-card-title", text: `${item.emoji || "💌"} ${item.title || "Carta"}` }),
            el("span", { class: "couple-tag", text: item.category || "Amor" })
          ]),
          el("p", { class: "couple-card-body", text: body }),
          el("div", { class: "couple-btn-row" }, [
            el("button", {
              type: "button",
              class: "btn btn-soft",
              onclick: () => { playSound("COPY_LINK"); copyText(body, toast, lang); }
            }, [el("span", { text: `📋 ${ct(lang, "copy")}` })]),
            el("button", {
              type: "button",
              class: "btn btn-soft",
              onclick: () => {
                if (navigator.share) navigator.share({ title: item.title, text: body }).catch(() => {});
                else copyText(body, toast, lang);
              }
            }, [el("span", { text: `↗️ ${ct(lang, "share")}` })]),
            el("button", {
              type: "button",
              class: "btn btn-soft",
              onclick: async () => {
                const ok = await onSaveMemory({ memoryType: "note", title: item.title || "Carta", body, emoji: item.emoji || "💌" });
                if (ok) toast(ct(lang, "savedToast"));
              }
            }, [el("span", { text: `🫙 ${ct(lang, "saveJar")}` })]),
            el("button", {
              type: "button",
              class: "btn btn-primary",
              onclick: async () => {
                playSound("MSG_SENT");
                await onSendTextToChat(body, "letter");
              }
            }, [el("span", { text: `💬 ${ct(lang, "sendChat")}` })])
          ])
        ]);
      })
    )
  ]);
}

// ---------------------------------------------------------------------------
// Tab 1 — Mascota Completa (16 species, 17 outfits, shop, gestures, lifecycle)
// ---------------------------------------------------------------------------
function triggerPetBubble(cs, text, gesture, rerender) {
  cs.petBubble = text;
  cs.petGesture = gesture;
  if (petBubbleTimer) clearTimeout(petBubbleTimer);
  rerender();
  petBubbleTimer = setTimeout(() => {
    cs.petGesture = "idle";
    cs.petBubble = "";
    petBubbleTimer = null;
    rerender();
  }, 2800);
}

function renderPetTab(ctx) {
  const { el, lang, cs, couple, daysTogether, nowMs, toast, rerender, onUpdatePet, onPurchaseOrEquipOutfit } = ctx;
  const pet = computePetState(couple, daysTogether, nowMs);
  if (!cs.petNameDirty) cs.petNameDraft = pet.name;

  const statusLabel = pet.status === "deceased"
    ? ct(lang, "petStatusDeceased")
    : pet.status === "runaway"
      ? ct(lang, "petStatusRunaway")
      : pet.status === "hungry"
        ? ct(lang, "petStatusHungry")
        : ct(lang, "petStatusActive");

  const nextStage = PET_STAGES.find((s) => s.minScore > pet.growthScore) || null;
  const xpPct = nextStage
    ? Math.max(8, Math.min(100, Math.round(((pet.growthScore - pet.stage.minScore) / Math.max(1, nextStage.minScore - pet.stage.minScore)) * 100)))
    : 100;

  const bar = (label, value, emoji) =>
    el("div", { class: "couple-pet-bar" }, [
      el("div", { class: "couple-pet-bar-head" }, [
        el("span", { text: `${emoji} ${label}` }),
        el("strong", { text: `${value}%` })
      ]),
      el("div", { class: "couple-meter" }, [
        el("div", { class: "couple-meter-fill", style: { width: `${value}%` } })
      ])
    ]);

  const avatarBtn = el("button", {
    type: "button",
    class: `couple-pet-avatar gesture-${cs.petGesture}`,
    style: { background: `radial-gradient(circle at 35% 30%, #ffffffaa, ${pet.species.hue})` },
    "aria-label": pet.name,
    onclick: () => {
      const t = Date.now();
      playPetSpeciesAudio(pet.species.id);
      if (t - _lastTapAt < 300) {
        triggerPetBubble(cs, `${pet.name} te manda besitos! 💖`, "love", rerender);
      } else {
        triggerPetBubble(cs, pet.species.line || `¡Hola! Me siento ${statusLabel.toLowerCase()} ✨`, "bounce", rerender);
      }
      _lastTapAt = t;
    },
    onpointerdown: () => {
      if (_longPressTimer) clearTimeout(_longPressTimer);
      _longPressTimer = setTimeout(() => {
        playPetSpeciesAudio(pet.species.id);
        triggerPetBubble(cs, "Mmm... ¡qué rico abrazo! 🫂", "cuddle", rerender);
      }, 650);
    },
    onpointerup: () => { if (_longPressTimer) { clearTimeout(_longPressTimer); _longPressTimer = null; } },
    onpointerleave: () => { if (_longPressTimer) { clearTimeout(_longPressTimer); _longPressTimer = null; } }
  }, [
    el("span", { class: "couple-pet-outfit", text: pet.outfit.emoji }),
    el("span", {
      class: "couple-pet-emoji",
      style: pet.species.filter ? { filter: pet.species.filter } : {},
      text: pet.status === "deceased" ? "🌟" : pet.species.emoji
    })
  ]);

  const syncAvatarSfxClasses = (playingKind) => {
    const k = String(playingKind || "").trim().toLowerCase();
    const isSeal = (k === "seal" || k === "foca") && pet.species.id === "seal";
    const isActiveSpecies = Boolean(
      k && (k === pet.species.id || isSeal)
    );
    avatarBtn.classList.toggle("is-sfx-playing", isActiveSpecies);
    avatarBtn.classList.toggle("is-seal-playing", isSeal);
  };
  try {
    if (typeof window.__amorCouplePetSfxUnsub === "function") {
      window.__amorCouplePetSfxUnsub();
      window.__amorCouplePetSfxUnsub = null;
    }
    const initialKind = window.__amorPetBridge?.sfx?.getPlayingKind?.() || null;
    syncAvatarSfxClasses(initialKind);
    const onSfxChange = (ev) => {
      if (!avatarBtn.isConnected && !document.body.contains(avatarBtn)) {
        if (window.__amorCouplePetSfxUnsub === cleanup) {
          cleanup();
        }
        return;
      }
      syncAvatarSfxClasses(ev?.detail?.kind || null);
    };
    const cleanup = () => {
      window.removeEventListener("amor-pet-sfx-change", onSfxChange);
      if (window.__amorCouplePetSfxUnsub === cleanup) window.__amorCouplePetSfxUnsub = null;
    };
    window.addEventListener("amor-pet-sfx-change", onSfxChange);
    window.__amorCouplePetSfxUnsub = cleanup;
  } catch { /* ignore */ }

  const mainCard = el("div", { class: "card couple-pet-stage" }, [
    el("div", { class: "couple-card-head" }, [
      el("div", {}, [
        el("h3", { class: "couple-card-title", text: `${pet.name} · ${pet.stage.emoji} ${pet.stage.name}` }),
        el("div", { class: "muted", text: `${ct(lang, "petLevel")} ${pet.level} · ${statusLabel}` })
      ]),
      el("span", { class: "couple-pill accent", text: `🪙 ${pet.coins} ${ct(lang, "petCoins")}` })
    ]),
    cs.petBubble ? el("div", { class: "couple-pet-bubble", text: cs.petBubble }) : el("div", { class: "couple-pet-hint muted", text: ct(lang, "petTapHint") }),
    el("div", { class: "couple-pet-center" }, [avatarBtn]),
    el("div", { class: "couple-meter xp" }, [
      el("div", { class: "couple-meter-fill", style: { width: `${xpPct}%` } })
    ]),
    el("div", { class: "couple-pet-bars" }, [
      bar(ct(lang, "petLove"), pet.happiness, "💖"),
      bar(ct(lang, "petEnergy"), pet.energy, "⚡"),
      bar(ct(lang, "petBelly"), pet.hunger, "🍓")
    ]),
    (pet.status === "runaway" || pet.status === "deceased")
      ? el("div", { class: "couple-btn-row" }, [
          el("button", {
            type: "button",
            class: "btn btn-primary",
            onclick: async () => {
              playSound("SUCCESS");
              await onUpdatePet({
                petSpecies: pet.species.id,
                petName: pet.name,
                petOutfit: pet.outfit.id,
                petHappiness: 85,
                petEnergy: 80,
                petHunger: 85,
                petLastFedAtMillis: Date.now(),
                petLastCaredAtMillis: Date.now(),
                petStageBonusXp: pet.bonusXp,
                petStatus: "active",
                petCoins: pet.coins
              });
              triggerPetBubble(cs, "¡Qué feliz de volver a casa! 💞", "love", rerender);
            }
          }, [el("span", { text: pet.status === "deceased" ? `🌈 ${ct(lang, "petAdoptNew")}` : `🛟 ${ct(lang, "petRescue")}` })])
        ])
      : el("div", { class: "couple-btn-row" }, [
          el("button", {
            type: "button",
            class: "btn btn-primary",
            "data-testid": "pet_feed_btn",
            onclick: async () => {
              playPetActionAudio("eat", pet.species.id);
              const nextCoins = Math.min(1000000, pet.coins + 8);
              await onUpdatePet({
                petHunger: Math.min(100, pet.hunger + 22),
                petHappiness: Math.min(100, pet.happiness + 8),
                petEnergy: Math.min(100, pet.energy + 5),
                petLastFedAtMillis: Date.now(),
                petLastCaredAtMillis: Date.now(),
                petStageBonusXp: Math.min(100000, pet.bonusXp + 2),
                petStatus: "active",
                petCoins: nextCoins
              });
              triggerPetBubble(cs, "¡Yummy! +8 🪙", "bounce", rerender);
            }
          }, [el("span", { text: `🍓 ${ct(lang, "petFeed")} (+8🪙)` })]),
          el("button", {
            type: "button",
            class: "btn btn-soft",
            "data-testid": "pet_play_btn",
            onclick: async () => {
              playPetActionAudio("play", pet.species.id);
              const nextCoins = Math.min(1000000, pet.coins + 8);
              await onUpdatePet({
                petHappiness: Math.min(100, pet.happiness + 18),
                petEnergy: Math.max(0, pet.energy - 10),
                petLastCaredAtMillis: Date.now(),
                petStageBonusXp: Math.min(100000, pet.bonusXp + 5),
                petStatus: "active",
                petCoins: nextCoins
              });
              triggerPetBubble(cs, "¡Qué divertido! +8 🪙", "love", rerender);
            }
          }, [el("span", { text: `🎾 ${ct(lang, "petPlay")} (+8🪙)` })]),
          el("button", {
            type: "button",
            class: "btn btn-soft",
            "data-testid": "pet_nap_btn",
            onclick: async () => {
              playPetActionAudio("sleep", pet.species.id);
              const nextCoins = Math.min(1000000, pet.coins + 5);
              await onUpdatePet({
                petEnergy: Math.min(100, pet.energy + 25),
                petHappiness: Math.min(100, pet.happiness + 6),
                petLastCaredAtMillis: Date.now(),
                petStageBonusXp: Math.min(100000, pet.bonusXp + 1),
                petStatus: "active",
                petCoins: nextCoins
              });
              triggerPetBubble(cs, "Zzz... ¡recargado! +5 🪙", "cuddle", rerender);
            }
          }, [el("span", { text: `😴 ${ct(lang, "petNap")} (+5🪙)` })]),
          el("button", {
            type: "button",
            class: "btn btn-soft",
            "data-testid": "pet_shop_btn",
            onclick: () => {
              playSound("CARD_OPEN");
              cs.petShopOpen = !cs.petShopOpen;
              rerender();
            }
          }, [el("span", { text: `🛍️ ${ct(lang, "petShop")}` })])
        ]),
    el("button", {
      type: "button",
      class: "btn btn-soft",
      "data-testid": "pet_open_full_panel_btn",
      style: { width: "100%", marginTop: "6px" },
      onclick: () => {
        const opened = window.__amorPetBridge?.openPanel?.();
        if (!opened) {
          playSound("ERROR");
          triggerPetBubble(cs, "Sincronizando mascota… intenta en un segundo 🐾", "bounce", rerender);
        } else {
          playSound("CARD_OPEN");
        }
      }
    }, [el("span", { text: pet.status === "deceased" ? "🕊️ Adoptar mascota (Vista completa)" : `🐾 Abrir ${pet.name} (Vista completa)` })])
  ]);

  const children = [mainCard];

  if (cs.petShopOpen) {
    const filteredOutfits = cs.petShopCategory === "Todos"
      ? PET_OUTFITS
      : PET_OUTFITS.filter((o) => o.category === cs.petShopCategory);

    children.push(el("div", { class: "card couple-pet-modal" }, [
      el("div", { class: "couple-card-head" }, [
        el("h4", { class: "couple-card-title", text: `🛍️ ${ct(lang, "petShop")}` }),
        el("button", {
          type: "button",
          class: "btn btn-soft",
          onclick: () => { cs.petShopOpen = false; rerender(); }
        }, [el("span", { text: ct(lang, "close") })])
      ]),
      el("div", { class: "couple-inline-form" }, [
        el("input", {
          id: "couple-pet-name-input",
          class: "input",
          maxlength: "40",
          placeholder: ct(lang, "petNamePlaceholder"),
          value: cs.petNameDraft,
          oninput: (e) => { cs.petNameDraft = e.target.value; cs.petNameDirty = true; }
        }),
        el("button", {
          type: "button",
          class: "btn btn-primary",
          onclick: async () => {
            const name = cs.petNameDraft.trim().slice(0, 40) || pet.species.name;
            await onUpdatePet({ petName: name });
            cs.petNameDirty = false;
            toast(ct(lang, "savedToast"));
          }
        }, [el("span", { text: ct(lang, "save") })])
      ]),
      (() => {
        if (!cs.petPreviewSpeciesId || !PET_SPECIES.some((s) => s.id === cs.petPreviewSpeciesId)) {
          cs.petPreviewSpeciesId = pet.species.id;
        }
        const selectedFam = cs.petFamilyFilter || "all";
        const visibleSpecies = selectedFam === "all"
          ? PET_SPECIES
          : PET_SPECIES.filter((s) => s.familyKey === selectedFam);
        const previewSp = PET_SPECIES.find((s) => s.id === cs.petPreviewSpeciesId) || pet.species;
        const previewUnlocked = pet.unlockedPets.has(previewSp.id) || previewSp.price <= 0;
        const previewActive = previewSp.id === pet.species.id;
        const canAffordPreview = pet.coins >= previewSp.price;
        const confirmLabel = previewActive
          ? "Guardar nombre"
          : previewUnlocked
            ? `Activar ${previewSp.emoji}`
            : canAffordPreview
              ? `Desbloquear · ${previewSp.price} 🪙`
              : `Faltan ${previewSp.price - pet.coins} 🪙`;

        return el("div", { class: "couple-group" }, [
          el("div", {
            class: "couple-field-label",
            text: `Especies (${PET_SPECIES.length}) · Desbloqueadas ${pet.unlockedPets.size}/${PET_SPECIES.length}`
          }),
          el("div", {
            class: "muted small",
            text: "Vista previa sin costo · se cobra solo al confirmar"
          }),
          el("div", { class: "couple-chip-row couple-filter-row" },
            PET_FAMILIES.map((fam) =>
              el("button", {
                type: "button",
                class: `chip-btn ${selectedFam === fam.key ? "active" : ""}`,
                onclick: () => {
                  cs.petFamilyFilter = fam.key;
                  playSound("CHIP_SELECT");
                  rerender();
                }
              }, [el("span", { text: fam.label })])
            )
          ),
          el("div", { class: "pet16-grid" },
            visibleSpecies.map((sp) => {
              const spActive = sp.id === pet.species.id;
              const spUnlocked = pet.unlockedPets.has(sp.id) || sp.price <= 0;
              const spPreview = previewSp.id === sp.id;
              const stCls = spActive ? "is-active" : spUnlocked ? "is-unlocked" : "is-locked";
              const stLabel = spActive ? "● Activa" : spUnlocked ? "✓ Desbloqueada" : `🔒 ${sp.price} 🪙`;
              return el("button", {
                type: "button",
                class: `pet16-card pet16-fam-${sp.familyKey} ${stCls}${spPreview ? " is-preview" : ""}`,
                "aria-pressed": String(spPreview),
                "data-testid": `pet_species_card_${sp.id}`,
                onclick: () => {
                  cs.petPreviewSpeciesId = sp.id;
                  playPetSpeciesAudio(sp.id);
                  rerender();
                }
              }, [
                el("div", { class: "pet16-card-top" }, [
                  el("span", {
                    text: sp.emoji,
                    style: sp.filter ? { fontSize: "1.55rem", lineHeight: "1", filter: sp.filter } : { fontSize: "1.55rem", lineHeight: "1" }
                  }),
                  el("span", { class: "pet16-family-tag", text: `${sp.familyEmoji} ${sp.family}` })
                ]),
                el("div", { class: "pet16-name", text: sp.name }),
                el("div", { class: "pet16-state", text: stLabel })
              ]);
            })
          ),
          el("div", { class: "couple-btn-row" }, [
            el("button", {
              type: "button",
              class: "btn btn-primary couple-nowrap-btn",
              "data-testid": "pet_confirm_species_btn",
              disabled: !previewActive && !previewUnlocked && !canAffordPreview,
              onclick: async () => {
                const desiredName = (cs.petNameDirty ? cs.petNameDraft.trim() : previewSp.name).slice(0, 40) || previewSp.name;
                if (previewActive) {
                  await onUpdatePet({ petName: desiredName });
                  cs.petNameDirty = false;
                  playPetSpeciesAudio(previewSp.id);
                  toast(ct(lang, "savedToast"));
                  rerender();
                  return;
                }
                const bridge = window.__amorPetBridge;
                if (bridge?.unlockOrSwitchPet && bridge.getState?.().ready) {
                  const res = await bridge.unlockOrSwitchPet(previewSp.id, desiredName, pet.outfit.id, {});
                  if (res?.ok) {
                    playPetSpeciesAudio(previewSp.id);
                    cs.petNameDirty = false;
                    toast(res.msg || `${previewSp.emoji} ${previewSp.name}`);
                  } else {
                    toast(res?.msg || "No se pudo guardar; se revirtió el cambio.");
                  }
                  rerender();
                  return;
                }
                // Safe offline/local fallback with balance validation & rollback
                const charge = previewUnlocked ? 0 : previewSp.price;
                if (!previewUnlocked && pet.coins < charge) {
                  toast(`Necesitas ${charge} monedas 🪙`);
                  return;
                }
                const nextUnlocked = new Set([...pet.unlockedPets, previewSp.id]);
                const ok = await onUpdatePet({
                  petSpecies: previewSp.id,
                  petName: desiredName,
                  ...(charge > 0 ? { petCoins: Math.max(0, pet.coins - charge) } : {})
                });
                if (ok !== false) {
                  try {
                    const prevRaw = localStorage.getItem("amor_diario_pet91_state");
                    const prevObj = prevRaw ? JSON.parse(prevRaw) : {};
                    localStorage.setItem("amor_diario_pet91_state", JSON.stringify({
                      ...prevObj,
                      activePetId: previewSp.id,
                      unlockedPets: [...nextUnlocked],
                      updatedAtMs: Date.now()
                    }));
                  } catch { /* ignore */ }
                  playPetSpeciesAudio(previewSp.id);
                  cs.petNameDirty = false;
                  toast(charge > 0 ? `Desbloqueaste a ${previewSp.name} ${previewSp.emoji} (-${charge} 🪙)` : `${previewSp.emoji} ${previewSp.name}`);
                } else {
                  toast("No se pudo guardar; se revirtió el cambio.");
                }
                rerender();
              }
            }, [el("span", { text: confirmLabel })])
          ])
        ]);
      })(),
      el("div", { class: "couple-field-label", text: "Atuendos (17)" }),
      el("div", { class: "couple-chip-row" },
        PET_CATEGORIES.map((cat) =>
          el("button", {
            type: "button",
            class: `chip-btn ${cs.petShopCategory === cat ? "active" : ""}`,
            onclick: () => { cs.petShopCategory = cat; playSound("CHIP_SELECT"); rerender(); }
          }, [el("span", { text: cat })])
        )
      ),
      el("div", { class: "couple-outfit-grid" },
        filteredOutfits.map((outfit) => {
          const unlocked = pet.unlocked.has(outfit.id) || outfit.price === 0;
          const equipped = pet.outfit.id === outfit.id;
          return el("div", { class: `couple-outfit-card ${equipped ? "equipped" : ""}` }, [
            el("div", { class: "couple-outfit-emoji", text: outfit.emoji }),
            el("div", { class: "couple-outfit-name", text: outfit.name }),
            el("div", { class: "muted small", text: unlocked ? outfit.category : `🪙 ${outfit.price}` }),
            el("button", {
              type: "button",
              class: equipped ? "btn btn-soft" : "btn btn-primary",
              disabled: equipped || (!unlocked && pet.coins < outfit.price),
              onclick: async () => {
                playSound(unlocked ? "SWITCH_TOGGLE" : "SUCCESS");
                const ok = await onPurchaseOrEquipOutfit(outfit, pet);
                if (ok) toast(equipped ? outfit.name : `${outfit.emoji} ${outfit.name}`);
              }
            }, [el("span", { text: equipped ? ct(lang, "petEquipped") : unlocked ? ct(lang, "petEquip") : ct(lang, "petBuy") })])
          ]);
        })
      )
    ]));
  }

  return el("div", { class: "couple-section" }, children);
}

// ---------------------------------------------------------------------------
// Tab 2 — Recetas
// ---------------------------------------------------------------------------
function renderRecipesTab(ctx) {
  const { el, lang, cs, recipes, toast, rerender, onAddRecipe, onToggleRecipe, onDeleteRecipe } = ctx;
  const list = Array.isArray(recipes) ? recipes : [];
  const filtered = cs.recipeFilter === "all" ? list : list.filter((r) => r.status === cs.recipeFilter);

  return el("div", { class: "couple-section" }, [
    el("div", { class: "couple-toolbar" }, [
      el("div", { class: "couple-chip-row couple-filter-row" }, [
        ["all", ct(lang, "all")],
        ["pending", ct(lang, "pending")],
        ["completed", ct(lang, "completed")]
      ].map(([val, lbl]) =>
        el("button", {
          type: "button",
          class: `chip-btn ${cs.recipeFilter === val ? "active" : ""}`,
          onclick: () => { cs.recipeFilter = val; playSound("CHIP_SELECT"); rerender(); }
        }, [el("span", { text: lbl })])
      )),
      el("button", {
        type: "button",
        class: "btn btn-primary couple-nowrap-btn",
        onclick: () => { cs.recipeFormOpen = !cs.recipeFormOpen; rerender(); }
      }, [el("span", { text: cs.recipeFormOpen ? ct(lang, "cancel") : `➕ ${ct(lang, "add")}` })])
    ]),
    cs.recipeFormOpen ? el("div", { class: "card couple-form-card" }, [
      el("div", { class: "couple-chip-row" }, RECIPE_EMOJIS.map((em) =>
        el("button", {
          type: "button",
          class: `chip-btn ${cs.recipeEmoji === em ? "active" : ""}`,
          onclick: () => { cs.recipeEmoji = em; rerender(); }
        }, [el("span", { text: em })])
      )),
      el("input", {
        id: "couple-recipe-title",
        class: "input",
        maxlength: "160",
        placeholder: "Nombre de la receta",
        value: cs.recipeTitle,
        oninput: (e) => { cs.recipeTitle = e.target.value; }
      }),
      el("textarea", {
        id: "couple-recipe-ingredients",
        class: "input couple-textarea",
        maxlength: "2000",
        placeholder: "Ingredientes",
        text: cs.recipeIngredients,
        oninput: (e) => { cs.recipeIngredients = e.target.value; }
      }),
      el("textarea", {
        id: "couple-recipe-notes",
        class: "input couple-textarea",
        maxlength: "2000",
        placeholder: "Pasos o notas (opcional)",
        text: cs.recipeNotes,
        oninput: (e) => { cs.recipeNotes = e.target.value; }
      }),
      el("button", {
        type: "button",
        class: "btn btn-primary",
        onclick: async () => {
          if (!cs.recipeTitle.trim()) return;
          const ok = await onAddRecipe({
            title: cs.recipeTitle.trim(),
            ingredients: cs.recipeIngredients.trim(),
            notes: cs.recipeNotes.trim(),
            emoji: cs.recipeEmoji
          });
          if (ok) {
            cs.recipeTitle = "";
            cs.recipeIngredients = "";
            cs.recipeNotes = "";
            cs.recipeFormOpen = false;
            toast(ct(lang, "savedToast"));
          }
        }
      }, [el("span", { text: ct(lang, "save") })])
    ]) : null,
    filtered.length === 0
      ? emptyBox(el, "🍳", ct(lang, "emptyList"))
      : el("div", { class: "couple-grid-2" }, filtered.map((r) =>
          el("article", { class: `card couple-card ${r.status === "completed" ? "done" : ""}` }, [
            el("div", { class: "couple-card-head" }, [
              el("span", { class: "couple-card-title", text: `${r.emoji || "🍳"} ${r.title}` }),
              el("span", { class: `couple-pill ${r.status === "completed" ? "ok" : ""}`, text: r.status === "completed" ? ct(lang, "completed") : ct(lang, "pending") })
            ]),
            r.ingredients ? el("p", { class: "couple-card-body", text: r.ingredients }) : null,
            r.notes ? el("p", { class: "muted small", text: r.notes }) : null,
            el("div", { class: "couple-btn-row" }, [
              el("button", {
                type: "button",
                class: "btn btn-soft",
                onclick: () => onToggleRecipe(r)
              }, [el("span", { text: r.status === "completed" ? "↩️ Pendiente" : "✅ Hecha" })]),
              el("button", {
                type: "button",
                class: "btn btn-soft",
                onclick: () => onDeleteRecipe(r.id)
              }, [el("span", { text: `🗑️ ${ct(lang, "delete")}` })])
            ])
          ])
        ))
  ].filter(Boolean));
}

// ---------------------------------------------------------------------------
// Tab 3 — Deseos / Metas
// ---------------------------------------------------------------------------
function renderWishlistTab(ctx) {
  const { el, lang, cs, wishlist, toast, rerender, onAddWishlist, onToggleWishlist, onDeleteWishlist } = ctx;
  const list = Array.isArray(wishlist) ? wishlist : [];
  const filtered = cs.wishFilter === "all" ? list : list.filter((w) => w.status === cs.wishFilter);

  return el("div", { class: "couple-section" }, [
    el("div", { class: "couple-toolbar" }, [
      el("div", { class: "couple-chip-row couple-filter-row" }, [
        ["all", ct(lang, "all")],
        ["pending", ct(lang, "pending")],
        ["completed", ct(lang, "completed")]
      ].map(([val, lbl]) =>
        el("button", {
          type: "button",
          class: `chip-btn ${cs.wishFilter === val ? "active" : ""}`,
          onclick: () => { cs.wishFilter = val; playSound("CHIP_SELECT"); rerender(); }
        }, [el("span", { text: lbl })])
      )),
      el("button", {
        type: "button",
        class: "btn btn-primary couple-nowrap-btn",
        onclick: () => { cs.wishFormOpen = !cs.wishFormOpen; rerender(); }
      }, [el("span", { text: cs.wishFormOpen ? ct(lang, "cancel") : `➕ ${ct(lang, "add")}` })])
    ]),
    cs.wishFormOpen ? el("div", { class: "card couple-form-card" }, [
      el("div", { class: "couple-chip-row" }, WISH_CATEGORIES.map((cat) =>
        el("button", {
          type: "button",
          class: `chip-btn ${cs.wishCategory === cat ? "active" : ""}`,
          onclick: () => { cs.wishCategory = cat; rerender(); }
        }, [el("span", { text: cat })])
      )),
      el("div", { class: "couple-chip-row" }, WISH_EMOJIS.map((em) =>
        el("button", {
          type: "button",
          class: `chip-btn ${cs.wishEmoji === em ? "active" : ""}`,
          onclick: () => { cs.wishEmoji = em; rerender(); }
        }, [el("span", { text: em })])
      )),
      el("input", {
        id: "couple-wish-title",
        class: "input",
        maxlength: "160",
        placeholder: "¿Qué sueñan hacer o lograr?",
        value: cs.wishTitle,
        oninput: (e) => { cs.wishTitle = e.target.value; }
      }),
      el("textarea", {
        id: "couple-wish-details",
        class: "input couple-textarea",
        maxlength: "1500",
        placeholder: "Detalles (opcional)",
        text: cs.wishDetails,
        oninput: (e) => { cs.wishDetails = e.target.value; }
      }),
      el("button", {
        type: "button",
        class: "btn btn-primary",
        onclick: async () => {
          if (!cs.wishTitle.trim()) return;
          const ok = await onAddWishlist({
            title: cs.wishTitle.trim(),
            details: cs.wishDetails.trim(),
            category: cs.wishCategory,
            emoji: cs.wishEmoji
          });
          if (ok) {
            cs.wishTitle = "";
            cs.wishDetails = "";
            cs.wishFormOpen = false;
            toast(ct(lang, "savedToast"));
          }
        }
      }, [el("span", { text: ct(lang, "save") })])
    ]) : null,
    filtered.length === 0
      ? emptyBox(el, "🌟", ct(lang, "emptyList"))
      : el("div", { class: "couple-grid-2" }, filtered.map((w) =>
          el("article", { class: `card couple-card ${w.status === "completed" ? "done" : ""}` }, [
            el("div", { class: "couple-card-head" }, [
              el("span", { class: "couple-card-title", text: `${w.emoji || "🌟"} ${w.title}` }),
              el("span", { class: "couple-tag", text: w.category || "Sueños" })
            ]),
            w.details ? el("p", { class: "couple-card-body", text: w.details }) : null,
            el("div", { class: "couple-btn-row" }, [
              el("button", {
                type: "button",
                class: "btn btn-soft",
                onclick: () => onToggleWishlist(w)
              }, [el("span", { text: w.status === "completed" ? "↩️ Pendiente" : "✅ Cumplido" })]),
              el("button", {
                type: "button",
                class: "btn btn-soft",
                onclick: () => onDeleteWishlist(w.id)
              }, [el("span", { text: `🗑️ ${ct(lang, "delete")}` })])
            ])
          ])
        ))
  ].filter(Boolean));
}

// ---------------------------------------------------------------------------
// Tab 4 — Dibujos NoteIt
// ---------------------------------------------------------------------------
function renderNoteItTab(ctx, memories) {
  const { el, lang, cs, toast, rerender, onSaveNoteItGallery, onSendNoteItToChat, onDeleteMemory } = ctx;
  const drawings = memories
    .filter((m) => m.memoryType === "noteit")
    .sort((a, b) => (b.createdAtMs || 0) - (a.createdAtMs || 0));

  const canvas = el("canvas", {
    width: "540",
    height: "540",
    class: "couple-noteit-canvas",
    "aria-label": "Lienzo NoteIt"
  });
  const ctx2d = canvas.getContext("2d");
  if (ctx2d) {
    ctx2d.fillStyle = "#fff8fb";
    ctx2d.fillRect(0, 0, canvas.width, canvas.height);
    if (noteItSnapshotDataUrl) {
      const img = new Image();
      img.onload = () => ctx2d.drawImage(img, 0, 0, canvas.width, canvas.height);
      img.src = noteItSnapshotDataUrl;
    }
    let drawing = false;
    const pos = (ev) => {
      const r = canvas.getBoundingClientRect();
      return {
        x: ((ev.clientX - r.left) / Math.max(1, r.width)) * canvas.width,
        y: ((ev.clientY - r.top) / Math.max(1, r.height)) * canvas.height
      };
    };
    canvas.addEventListener("pointerdown", (ev) => {
      drawing = true;
      canvas.setPointerCapture?.(ev.pointerId);
      const p = pos(ev);
      ctx2d.beginPath();
      ctx2d.moveTo(p.x, p.y);
      ctx2d.strokeStyle = cs.noteItColor;
      ctx2d.lineWidth = cs.noteItBrush;
      ctx2d.lineCap = "round";
      ctx2d.lineJoin = "round";
    });
    canvas.addEventListener("pointermove", (ev) => {
      if (!drawing) return;
      const p = pos(ev);
      ctx2d.lineTo(p.x, p.y);
      ctx2d.stroke();
    });
    const finish = () => {
      if (!drawing) return;
      drawing = false;
      try { noteItSnapshotDataUrl = canvas.toDataURL("image/jpeg", 0.72); } catch { /* ignore */ }
    };
    canvas.addEventListener("pointerup", finish);
    canvas.addEventListener("pointercancel", finish);
  }

  const exportBase64 = () => {
    try {
      let url = canvas.toDataURL("image/jpeg", 0.72);
      let b64 = sanitizeBase64 ? sanitizeBase64(url.split(",")[1] || "") : (url.split(",")[1] || "");
      if (b64.length > MAX_NOTEIT_BASE64) {
        url = canvas.toDataURL("image/jpeg", 0.48);
        b64 = sanitizeBase64 ? sanitizeBase64(url.split(",")[1] || "") : (url.split(",")[1] || "");
      }
      return b64.slice(0, MAX_NOTEIT_BASE64);
    } catch {
      return "";
    }
  };

  return el("div", { class: "couple-section" }, [
    honestBanner(el, ct(lang, "noteItHonest")),
    el("div", { class: "card couple-canvas-card" }, [
      el("input", {
        id: "couple-noteit-title",
        class: "input",
        maxlength: "160",
        placeholder: "Título del dibujo",
        value: cs.noteItTitle,
        oninput: (e) => { cs.noteItTitle = e.target.value; }
      }),
      el("div", { class: "couple-canvas-wrap" }, [canvas]),
      el("div", { class: "couple-toolbar" }, [
        el("div", { class: "couple-swatch-row" }, [
          ...NOTEIT_COLORS.map((c) =>
            el("button", {
              type: "button",
              class: `couple-swatch ${cs.noteItColor === c ? "active" : ""}`,
              style: { background: c },
              "aria-label": c,
              onclick: () => { cs.noteItColor = c; rerender(); }
            })
          ),
          el("input", {
            type: "color",
            value: cs.noteItColor,
            "aria-label": "Color personalizado",
            onchange: (e) => { cs.noteItColor = e.target.value; rerender(); }
          })
        ]),
        el("label", { class: "couple-brush-label" }, [
          el("span", { text: `🖌️ ${cs.noteItBrush}` }),
          el("input", {
            type: "range",
            min: "2",
            max: "24",
            value: String(cs.noteItBrush),
            oninput: (e) => { cs.noteItBrush = Number(e.target.value) || 8; }
          })
        ])
      ]),
      el("div", { class: "couple-btn-row" }, [
        el("button", {
          type: "button",
          class: "btn btn-soft",
          onclick: () => {
            noteItSnapshotDataUrl = null;
            if (ctx2d) {
              ctx2d.fillStyle = "#fff8fb";
              ctx2d.fillRect(0, 0, canvas.width, canvas.height);
            }
          }
        }, [el("span", { text: `🧽 ${ct(lang, "clear")}` })]),
        el("button", {
          type: "button",
          class: "btn btn-soft",
          onclick: async () => {
            const b64 = exportBase64();
            if (!b64) return;
            const ok = await onSaveNoteItGallery(cs.noteItTitle.trim() || "Dibujo NoteIt", b64);
            if (ok) toast(ct(lang, "savedToast"));
          }
        }, [el("span", { text: `💾 ${ct(lang, "save")}` })]),
        el("button", {
          type: "button",
          class: "btn btn-primary",
          onclick: async () => {
            const b64 = exportBase64();
            if (!b64) return;
            playSound("MSG_SENT");
            await onSendNoteItToChat(cs.noteItTitle.trim() || "🎨 Dibujo NoteIt", b64);
          }
        }, [el("span", { text: `💬 ${ct(lang, "sendChat")}` })])
      ])
    ]),
    drawings.length === 0
      ? emptyBox(el, "🎨", ct(lang, "emptyList"))
      : el("div", { class: "couple-grid-2" }, drawings.map((d) =>
          el("article", { class: "card couple-card" }, [
            d.imageBase64 ? el("img", {
              class: "couple-noteit-thumb",
              alt: d.title || "NoteIt",
              src: `data:image/jpeg;base64,${d.imageBase64}`
            }) : null,
            el("div", { class: "couple-card-head" }, [
              el("span", { class: "couple-card-title", text: `🎨 ${d.title || "Dibujo NoteIt"}` }),
              el("button", {
                type: "button",
                class: "btn btn-soft",
                onclick: () => onDeleteMemory(d.id)
              }, [el("span", { text: "🗑️" })])
            ])
          ].filter(Boolean))
        ))
  ]);
}

// ---------------------------------------------------------------------------
// Tab 5 — Citas en Casa + Planificador y Gustos
// ---------------------------------------------------------------------------
function renderDatesTab(ctx, memories) {
  const { el, lang, cs, toast, rerender, onSaveMemory, onDeleteMemory, onSaveTastes, onSendTextToChat } = ctx;
  const homeDates = memories.filter((m) => m.memoryType === "home_date").sort((a, b) => (b.createdAtMs || 0) - (a.createdAtMs || 0));
  const plans = memories.filter((m) => m.memoryType === "plan").sort((a, b) => (b.createdAtMs || 0) - (a.createdAtMs || 0));
  const preview = `🍳 ${cs.homeDateRecipe}\n🎬 ${cs.homeDateMovie}\n🕯️ ${cs.homeDateAmbience}`;
  const planPreview = buildPlanSuggestion(cs.tasteFood, cs.tasteVibe, cs.tasteMusic, cs.tasteBudget);

  const chipGroup = (title, opts, selected, onPick) =>
    el("div", { class: "couple-group" }, [
      el("div", { class: "couple-field-label", text: title }),
      el("div", { class: "couple-chip-row" }, opts.map((opt) =>
        el("button", {
          type: "button",
          class: `chip-btn ${selected === opt ? "active" : ""}`,
          onclick: () => { playSound("CHIP_SELECT"); onPick(opt); rerender(); }
        }, [el("span", { text: opt })])
      ))
    ]);

  return el("div", { class: "couple-section" }, [
    honestBanner(el, ct(lang, "cupidoHonest")),
    el("div", { class: "card couple-card" }, [
      el("h3", { class: "couple-card-title", text: "🏠 Cita en Casa" }),
      chipGroup("Receta sugerida", HOME_DATE_RECIPES, cs.homeDateRecipe, (v) => { cs.homeDateRecipe = v; }),
      chipGroup("Película", HOME_DATE_MOVIES, cs.homeDateMovie, (v) => { cs.homeDateMovie = v; }),
      chipGroup("Ambiente", HOME_DATE_AMBIENCES, cs.homeDateAmbience, (v) => { cs.homeDateAmbience = v; }),
      el("pre", { class: "couple-preview-box", text: preview }),
      el("div", { class: "couple-btn-row" }, [
        el("button", {
          type: "button",
          class: "btn btn-primary",
          onclick: async () => {
            const ok = await onSaveMemory({ memoryType: "home_date", title: "Cita en casa", body: preview, emoji: "🏠" });
            if (ok) toast(ct(lang, "savedToast"));
          }
        }, [el("span", { text: `💾 ${ct(lang, "save")}` })]),
        el("button", {
          type: "button",
          class: "btn btn-soft",
          onclick: () => onSendTextToChat(preview, "plan")
        }, [el("span", { text: `💬 ${ct(lang, "sendChat")}` })])
      ])
    ]),
    el("div", { class: "card couple-card" }, [
      el("h3", { class: "couple-card-title", text: "🎯 Planificador y Gustos" }),
      chipGroup("Comida favorita", TASTE_FOOD_OPTIONS, cs.tasteFood, (v) => { cs.tasteFood = v; }),
      chipGroup("Ambiente ideal", TASTE_VIBE_OPTIONS, cs.tasteVibe, (v) => { cs.tasteVibe = v; }),
      chipGroup("Música", TASTE_MUSIC_OPTIONS, cs.tasteMusic, (v) => { cs.tasteMusic = v; }),
      chipGroup("Presupuesto", TASTE_BUDGET_OPTIONS, cs.tasteBudget, (v) => { cs.tasteBudget = v; }),
      el("p", { class: "couple-preview-box", text: planPreview }),
      el("div", { class: "couple-btn-row" }, [
        el("button", {
          type: "button",
          class: "btn btn-soft",
          onclick: async () => {
            const encoded = `comida:${cs.tasteFood}|ambiente:${cs.tasteVibe}|musica:${cs.tasteMusic}|presupuesto:${cs.tasteBudget}`;
            const ok = await onSaveTastes(encoded);
            if (ok) toast(ct(lang, "savedToast"));
          }
        }, [el("span", { text: "❤️ Guardar gustos" })]),
        el("button", {
          type: "button",
          class: "btn btn-primary",
          onclick: async () => {
            const ok = await onSaveMemory({ memoryType: "plan", title: `Plan · ${cs.tasteVibe}`, body: planPreview, emoji: "🗓️" });
            if (ok) toast(ct(lang, "savedToast"));
          }
        }, [el("span", { text: `💾 ${ct(lang, "save")}` })]),
        el("button", {
          type: "button",
          class: "btn btn-soft",
          onclick: () => onSendTextToChat(planPreview, "plan")
        }, [el("span", { text: `💬 ${ct(lang, "sendChat")}` })])
      ])
    ]),
    (homeDates.length || plans.length)
      ? el("div", { class: "couple-grid-2" }, [...homeDates, ...plans].map((m) =>
          el("article", { class: "card couple-card" }, [
            el("div", { class: "couple-card-head" }, [
              el("span", { class: "couple-card-title", text: `${m.emoji || "🗓️"} ${m.title}` }),
              el("button", {
                type: "button",
                class: "btn btn-soft",
                onclick: () => onDeleteMemory(m.id)
              }, [el("span", { text: "🗑️" })])
            ]),
            el("p", { class: "couple-card-body pre", text: m.body || "" })
          ])
        ))
      : emptyBox(el, "🍽️", ct(lang, "emptyList"))
  ]);
}

// ---------------------------------------------------------------------------
// Tab 6 — Susurros de Voz
// ---------------------------------------------------------------------------
function renderWhispersTab(ctx, memories) {
  const { el, lang, cs, toast, rerender, onSaveWhisper, onDeleteMemory } = ctx;
  const whispers = memories
    .filter((m) => m.memoryType === "whisper")
    .sort((a, b) => (b.createdAtMs || 0) - (a.createdAtMs || 0));

  const startRec = async () => {
    cs.whisperError = "";
    try {
      await whisperRecorder.start();
      cs.whisperRecording = true;
      cs.whisperSec = 0;
      playSound("WHISPER");
      if (whisperTickTimer) clearInterval(whisperTickTimer);
      whisperTickTimer = setInterval(() => {
        cs.whisperSec++;
        if (cs.whisperSec >= MAX_WHISPER_SECONDS) stopRec();
        else rerender();
      }, 1000);
      rerender();
    } catch {
      cs.whisperError = "Permiso de micrófono denegado o no disponible.";
      playSound("ERROR");
      rerender();
    }
  };

  const stopRec = async () => {
    if (whisperTickTimer) { clearInterval(whisperTickTimer); whisperTickTimer = null; }
    cs.whisperRecording = false;
    try {
      const res = await whisperRecorder.stop();
      if (res?.error === "too_large") {
        cs.whisperError = "El audio supera el límite permitido para guardar en la nube.";
        playSound("ERROR");
      } else if (res?.base64) {
        cs.whisperDraftBase64 = res.base64.slice(0, MAX_WHISPER_BASE64);
        cs.whisperDraftSec = Math.max(1, Math.min(60, Math.round(res.durationSec || cs.whisperSec || 1)));
      }
    } catch {
      cs.whisperError = "No se pudo procesar el audio.";
    }
    rerender();
  };

  const togglePlay = (id, b64) => {
    if (cs.whisperPlayingId === id) {
      whisperPlayer.stop();
      cs.whisperPlayingId = null;
      rerender();
      return;
    }
    whisperPlayer.stop();
    cs.whisperPlayingId = id;
    whisperPlayer.playBase64(
      id,
      b64,
      () => {
        if (cs.whisperPlayingId === id) {
          cs.whisperPlayingId = null;
          rerender();
        }
      },
      () => {
        if (cs.whisperPlayingId === id) {
          cs.whisperPlayingId = null;
          cs.whisperError = "No se pudo reproducir el audio en este dispositivo.";
          rerender();
        }
      }
    );
    rerender();
  };

  return el("div", { class: "couple-section" }, [
    honestBanner(el, ct(lang, "whisperNote")),
    el("div", { class: "card couple-form-card" }, [
      el("div", { class: "couple-chip-row" }, WHISPER_TAGS.map((tag) =>
        el("button", {
          type: "button",
          class: `chip-btn ${cs.whisperTag === tag ? "active" : ""}`,
          onclick: () => { cs.whisperTag = tag; rerender(); }
        }, [el("span", { text: tag })])
      )),
      el("input", {
        id: "couple-whisper-title",
        class: "input",
        maxlength: "160",
        placeholder: "Título del susurro",
        value: cs.whisperTitle,
        oninput: (e) => { cs.whisperTitle = e.target.value; }
      }),
      cs.whisperError ? el("div", { class: "couple-err", text: cs.whisperError }) : null,
      el("div", { class: "couple-btn-row" }, [
        el("button", {
          type: "button",
          class: cs.whisperRecording ? "btn btn-danger" : "btn btn-primary",
          onclick: () => (cs.whisperRecording ? stopRec() : startRec())
        }, [el("span", { text: cs.whisperRecording ? `⏹ ${ct(lang, "whisperStop")} (${cs.whisperSec}s/${MAX_WHISPER_SECONDS}s)` : `🎙️ ${ct(lang, "whisperRec")}` })]),
        cs.whisperDraftBase64 ? el("button", {
          type: "button",
          class: "btn btn-soft",
          onclick: () => togglePlay("draft", cs.whisperDraftBase64)
        }, [el("span", { text: cs.whisperPlayingId === "draft" ? ct(lang, "whisperPlaying") : `▶️ ${ct(lang, "whisperPlay")} (${cs.whisperDraftSec}s)` })]) : null,
        cs.whisperDraftBase64 ? el("button", {
          type: "button",
          class: "btn btn-primary",
          onclick: async () => {
            const ok = await onSaveWhisper({
              title: cs.whisperTitle.trim() || `Susurro · ${cs.whisperTag}`,
              tag: cs.whisperTag,
              audioBase64: cs.whisperDraftBase64,
              audioDurationSec: cs.whisperDraftSec
            });
            if (ok) {
              cs.whisperDraftBase64 = null;
              cs.whisperDraftSec = 0;
              cs.whisperTitle = "";
              toast(ct(lang, "savedToast"));
            }
          }
        }, [el("span", { text: `💾 ${ct(lang, "whisperSave")}` })]) : null
      ])
    ].filter(Boolean)),
    whispers.length === 0
      ? emptyBox(el, "🎙️", ct(lang, "emptyList"))
      : el("div", { class: "couple-grid-2" }, whispers.map((w) =>
          el("article", { class: "card couple-card" }, [
            el("div", { class: "couple-card-head" }, [
              el("span", { class: "couple-card-title", text: `${w.emoji || "🎙️"} ${w.title}` }),
              el("span", { class: "couple-tag", text: `${w.audioDurationSec || 1}s · ${w.category || "Voz"}` })
            ]),
            el("div", { class: "couple-btn-row" }, [
              w.audioBase64 ? el("button", {
                type: "button",
                class: "btn btn-primary",
                onclick: () => togglePlay(w.id, w.audioBase64)
              }, [el("span", { text: cs.whisperPlayingId === w.id ? `⏹ ${ct(lang, "whisperPlaying")}` : `▶️ ${ct(lang, "whisperPlay")}` })]) : null,
              el("button", {
                type: "button",
                class: "btn btn-soft",
                onclick: () => onDeleteMemory(w.id)
              }, [el("span", { text: `🗑️ ${ct(lang, "delete")}` })])
            ].filter(Boolean))
          ])
        ))
  ]);
}

// ---------------------------------------------------------------------------
// Tab 7 — Cápsulas de Apoyo (excludes xmas_gift|)
// ---------------------------------------------------------------------------
function renderCapsulesTab(ctx, memories) {
  const { el, lang, cs, myUid, nowMs, toast, rerender, onSaveMemory, onOpenCapsule, onDeleteMemory } = ctx;
  const capsules = memories
    .filter((m) => m.memoryType === "capsule" && !String(m.category || "").startsWith(GIFT_PREFIX))
    .sort((a, b) => (b.createdAtMs || 0) - (a.createdAtMs || 0));

  return el("div", { class: "couple-section" }, [
    el("div", { class: "card couple-form-card" }, [
      el("div", { class: "couple-chip-row" }, [
        el("button", {
          type: "button",
          class: `chip-btn ${cs.capsuleMode === "mood" ? "active" : ""}`,
          onclick: () => { cs.capsuleMode = "mood"; rerender(); }
        }, [el("span", { text: `🫂 ${ct(lang, "capsuleTypeMood")}` })]),
        el("button", {
          type: "button",
          class: `chip-btn ${cs.capsuleMode === "timed" ? "active" : ""}`,
          onclick: () => { cs.capsuleMode = "timed"; rerender(); }
        }, [el("span", { text: `⏳ ${ct(lang, "capsuleTypeTimed")}` })])
      ]),
      cs.capsuleMode === "mood"
        ? el("div", { class: "couple-chip-row" }, CAPSULE_MOODS.map((m) =>
            el("button", {
              type: "button",
              class: `chip-btn ${cs.capsuleMood === m.id ? "active" : ""}`,
              onclick: () => { cs.capsuleMood = m.id; rerender(); }
            }, [el("span", { text: `${m.emoji} ${m.label}` })])
          ))
        : el("div", { class: "couple-chip-row" }, [
            ["1h", "1 hora"], ["tomorrow", "Mañana"], ["1w", "1 semana"], ["1m", "1 mes"], ["custom", "Personalizado"]
          ].map(([val, lbl]) =>
            el("button", {
              type: "button",
              class: `chip-btn ${cs.capsulePreset === val ? "active" : ""}`,
              onclick: () => { cs.capsulePreset = val; rerender(); }
            }, [el("span", { text: lbl })])
          )),
      (cs.capsuleMode === "timed" && cs.capsulePreset === "custom") ? el("input", {
        id: "couple-capsule-custom-dt",
        type: "datetime-local",
        class: "input",
        value: cs.capsuleCustomDate,
        oninput: (e) => { cs.capsuleCustomDate = e.target.value; }
      }) : null,
      el("input", {
        id: "couple-capsule-title",
        class: "input",
        maxlength: "160",
        placeholder: "Título de la cápsula",
        value: cs.capsuleTitle,
        oninput: (e) => { cs.capsuleTitle = e.target.value; }
      }),
      el("textarea", {
        id: "couple-capsule-body",
        class: "input couple-textarea",
        maxlength: "4000",
        placeholder: "Escribe un mensaje de apoyo o una carta para el futuro...",
        text: cs.capsuleBody,
        oninput: (e) => { cs.capsuleBody = e.target.value; }
      }),
      el("button", {
        type: "button",
        class: "btn btn-primary",
        onclick: async () => {
          if (!cs.capsuleTitle.trim() || !cs.capsuleBody.trim()) return;
          const isTimed = cs.capsuleMode === "timed";
          const unlockAt = isTimed ? capsuleUnlockMs(cs.capsulePreset, cs.capsuleCustomDate, nowMs) : null;
          const category = isTimed
            ? `${TIMELOCK_PREFIX}${cs.capsulePreset}`
            : (CAPSULE_MOODS.find((x) => x.id === cs.capsuleMood)?.label || "Apoyo");
          const ok = await onSaveMemory({
            memoryType: "capsule",
            title: cs.capsuleTitle.trim(),
            body: cs.capsuleBody.trim(),
            category: category.slice(0, 60),
            emoji: isTimed ? "⏳" : "💊",
            eventTimestamp: unlockAt
          });
          if (ok) {
            cs.capsuleTitle = "";
            cs.capsuleBody = "";
            toast(ct(lang, "savedToast"));
          }
        }
      }, [el("span", { text: `💾 ${ct(lang, "save")}` })])
    ].filter(Boolean)),
    capsules.length === 0
      ? emptyBox(el, "⏳", ct(lang, "emptyList"))
      : el("div", { class: "couple-grid-2" }, capsules.map((c) => {
          const isAuthor = c.authorUid === myUid;
          const isTimed = String(c.category || "").startsWith(TIMELOCK_PREFIX);
          const unlockAt = Number(c.eventTimestamp || 0);
          const remaining = isTimed && unlockAt > nowMs ? unlockAt - nowMs : 0;
          const opened = Boolean(c.openedAtMillis);
          const canRead = isAuthor || opened || remaining === 0;

          return el("article", { class: "card couple-card" }, [
            el("div", { class: "couple-card-head" }, [
              el("span", { class: "couple-card-title", text: `${c.emoji || "⏳"} ${c.title}` }),
              el("span", { class: "couple-tag", text: extractCapsuleLabel(c.category) })
            ]),
            isAuthor && !opened && remaining > 0
              ? el("div", { class: "couple-pill accent", text: `${ct(lang, "capsuleAuthorPreview")} · ${ct(lang, "capsuleUnlockAt")} ${formatCountdownMs(remaining)}` })
              : null,
            canRead
              ? el("p", { class: "couple-card-body pre", text: c.body || "" })
              : el("div", { class: "couple-locked-box", text: `🔒 ${ct(lang, "capsuleLocked")} · ${ct(lang, "capsuleUnlockAt")} ${formatCountdownMs(remaining)}` }),
            el("div", { class: "couple-btn-row" }, [
              (!opened && !isAuthor && remaining === 0) ? el("button", {
                type: "button",
                class: "btn btn-primary",
                onclick: () => { playSound("OPEN_LINK"); onOpenCapsule(c.id); }
              }, [el("span", { text: `💌 ${ct(lang, "open")}` })]) : null,
              isAuthor ? el("button", {
                type: "button",
                class: "btn btn-soft",
                onclick: () => onDeleteMemory(c.id)
              }, [el("span", { text: `🗑️ ${ct(lang, "delete")}` })]) : null
            ].filter(Boolean))
          ].filter(Boolean));
        }))
  ]);
}

// ---------------------------------------------------------------------------
// Tab 8 — Frasco de Recuerdos
// ---------------------------------------------------------------------------
function renderJarTab(ctx, memories) {
  const { el, lang, cs, toast, rerender, onSaveMemory, onDeleteMemory } = ctx;
  const notes = memories
    .filter((m) => ["note", "quiz", "milestone"].includes(m.memoryType))
    .sort((a, b) => (b.createdAtMs || 0) - (a.createdAtMs || 0));

  return el("div", { class: "couple-section" }, [
    el("div", { class: "couple-toolbar" }, [
      el("span", { class: "couple-pill accent", text: `🫙 ${notes.length}` }),
      el("button", {
        type: "button",
        class: "btn btn-primary",
        onclick: () => { cs.jarFormOpen = !cs.jarFormOpen; rerender(); }
      }, [el("span", { text: cs.jarFormOpen ? ct(lang, "cancel") : `➕ ${ct(lang, "add")}` })])
    ]),
    cs.jarFormOpen ? el("div", { class: "card couple-form-card" }, [
      el("input", {
        id: "couple-jar-title",
        class: "input",
        maxlength: "160",
        placeholder: "Título del recuerdo",
        value: cs.jarTitle,
        oninput: (e) => { cs.jarTitle = e.target.value; }
      }),
      el("textarea", {
        id: "couple-jar-body",
        class: "input couple-textarea",
        maxlength: "4000",
        placeholder: "Escribe una nota bonita para el frasco...",
        text: cs.jarBody,
        oninput: (e) => { cs.jarBody = e.target.value; }
      }),
      el("button", {
        type: "button",
        class: "btn btn-primary",
        onclick: async () => {
          if (!cs.jarTitle.trim() || !cs.jarBody.trim()) return;
          const ok = await onSaveMemory({ memoryType: "note", title: cs.jarTitle.trim(), body: cs.jarBody.trim(), emoji: "🫙" });
          if (ok) {
            cs.jarTitle = "";
            cs.jarBody = "";
            cs.jarFormOpen = false;
            toast(ct(lang, "savedToast"));
          }
        }
      }, [el("span", { text: ct(lang, "save") })])
    ]) : null,
    notes.length === 0
      ? emptyBox(el, "🫙", ct(lang, "emptyList"))
      : el("div", { class: "couple-grid-2" }, notes.map((n) =>
          el("article", { class: "card couple-card" }, [
            el("div", { class: "couple-card-head" }, [
              el("span", { class: "couple-card-title", text: `${n.emoji || "🫙"} ${n.title}` }),
              el("button", {
                type: "button",
                class: "btn btn-soft",
                onclick: () => onDeleteMemory(n.id)
              }, [el("span", { text: "🗑️" })])
            ]),
            el("p", { class: "couple-card-body pre", text: n.body || "" })
          ])
        ))
  ].filter(Boolean));
}

// ---------------------------------------------------------------------------
// Tab 9 — Nuestra Historia (13 Milestones matching Android MilestonesTimelineSection.kt)
// ---------------------------------------------------------------------------
function renderStoryTab(ctx, memories) {
  const { el, lang, cs, isLinked, daysTogether, blindQuestions, recipes, wishlist, toast, rerender, onSaveMemory, onDeleteMemory } = ctx;
  const stories = memories
    .filter((m) => m.memoryType === "story")
    .sort((a, b) => (b.eventTimestamp || b.createdAtMs || 0) - (a.eventTimestamp || a.createdAtMs || 0));

  const nonGiftCapsules = memories.filter((m) => m.memoryType === "capsule" && !String(m.category || "").startsWith(GIFT_PREFIX));
  const achievements = [
    { id: "a_linked", emoji: "💞", title: "Vinculados", done: Boolean(isLinked) },
    { id: "a_7d", emoji: "🌱", title: "7 días juntos", done: daysTogether >= 7 },
    { id: "a_30d", emoji: "🌙", title: "1 mes juntos", done: daysTogether >= 30 },
    { id: "a_100d", emoji: "💯", title: "100 días", done: daysTogether >= 100 },
    { id: "a_365d", emoji: "👑", title: "1 año juntos", done: daysTogether >= 365 },
    { id: "a_pet", emoji: "🐣", title: "Mascota cuidada", done: Boolean(ctx.couple?.petLastCaredAtMillis) },
    { id: "a_date", emoji: "🍽️", title: "Primera cita/plan", done: memories.some((m) => m.memoryType === "plan" || m.memoryType === "home_date") },
    { id: "a_blind", emoji: "🤫", title: "Pregunta ciega", done: (blindQuestions?.length || 0) > 0 },
    { id: "a_recipe", emoji: "🍳", title: "Primera receta", done: (recipes?.length || 0) > 0 },
    { id: "a_wish", emoji: "🌟", title: "Primer deseo", done: (wishlist?.length || 0) > 0 },
    { id: "a_voice", emoji: "🎙️", title: "Susurro de voz", done: memories.some((m) => m.memoryType === "whisper") },
    { id: "a_capsule", emoji: "⏳", title: "Cápsula creada", done: nonGiftCapsules.length > 0 },
    { id: "a_noteit", emoji: "🎨", title: "Dibujo NoteIt", done: memories.some((m) => m.memoryType === "noteit") }
  ];
  const unlockedCount = achievements.filter((a) => a.done).length;
  const pct = Math.round((unlockedCount / achievements.length) * 100);

  return el("div", { class: "couple-section" }, [
    el("div", { class: "card couple-card" }, [
      el("div", { class: "couple-card-head" }, [
        el("h3", { class: "couple-card-title", text: `🏆 ${ct(lang, "storyProgress")}` }),
        el("span", { class: "couple-pill accent", text: `${unlockedCount}/${achievements.length} (${pct}%)` })
      ]),
      el("div", { class: "couple-meter" }, [
        el("div", { class: "couple-meter-fill", style: { width: `${pct}%` } })
      ]),
      el("div", { class: "couple-ach-strip" }, achievements.map((a) =>
        el("div", { class: `couple-ach-chip ${a.done ? "done" : ""}` }, [
          el("span", { text: a.emoji }),
          el("span", { text: a.title })
        ])
      ))
    ]),
    el("div", { class: "couple-toolbar" }, [
      el("span", { class: "couple-field-label", text: `📖 Capítulos (${stories.length})` }),
      el("button", {
        type: "button",
        class: "btn btn-primary",
        onclick: () => { cs.storyFormOpen = !cs.storyFormOpen; rerender(); }
      }, [el("span", { text: cs.storyFormOpen ? ct(lang, "cancel") : `➕ ${ct(lang, "add")}` })])
    ]),
    cs.storyFormOpen ? el("div", { class: "card couple-form-card" }, [
      el("input", {
        id: "couple-story-title",
        class: "input",
        maxlength: "160",
        placeholder: "Título del capítulo",
        value: cs.storyTitle,
        oninput: (e) => { cs.storyTitle = e.target.value; }
      }),
      el("input", {
        id: "couple-story-date",
        type: "date",
        class: "input",
        value: cs.storyDate,
        oninput: (e) => { cs.storyDate = e.target.value; }
      }),
      el("textarea", {
        id: "couple-story-body",
        class: "input couple-textarea",
        maxlength: "4000",
        placeholder: "Cuenta qué pasó ese día...",
        text: cs.storyBody,
        oninput: (e) => { cs.storyBody = e.target.value; }
      }),
      el("button", {
        type: "button",
        class: "btn btn-primary",
        onclick: async () => {
          if (!cs.storyTitle.trim()) return;
          const ok = await onSaveMemory({
            memoryType: "story",
            title: cs.storyTitle.trim(),
            body: cs.storyBody.trim(),
            emoji: cs.storyEmoji || "💞",
            eventTimestamp: parseDateInputToMillis(cs.storyDate) || Date.now()
          });
          if (ok) {
            cs.storyTitle = "";
            cs.storyBody = "";
            cs.storyDate = "";
            cs.storyFormOpen = false;
            toast(ct(lang, "savedToast"));
          }
        }
      }, [el("span", { text: ct(lang, "save") })])
    ]) : null,
    stories.length === 0
      ? emptyBox(el, "📖", ct(lang, "emptyList"))
      : el("div", { class: "couple-grid-2" }, stories.map((st) =>
          el("article", { class: "card couple-card" }, [
            el("div", { class: "couple-card-head" }, [
              el("span", { class: "couple-card-title", text: `${st.emoji || "💞"} ${st.title}` }),
              el("button", {
                type: "button",
                class: "btn btn-soft",
                onclick: () => onDeleteMemory(st.id)
              }, [el("span", { text: "🗑️" })])
            ]),
            st.eventTimestamp ? el("div", { class: "muted small", text: new Date(st.eventTimestamp).toLocaleDateString() }) : null,
            el("p", { class: "couple-card-body pre", text: st.body || "" })
          ].filter(Boolean))
        ))
  ].filter(Boolean));
}

// ---------------------------------------------------------------------------
// Tab 10 — Sueño (Manual Sleep Log CRUD + Honest Android/Wear OS Note)
// ---------------------------------------------------------------------------
function renderSleepTab(ctx) {
  const { el, lang, cs, myUid, sleepLogs, toast, rerender, onSaveSleep, onDeleteSleep } = ctx;
  const list = [...(Array.isArray(sleepLogs) ? sleepLogs : [])].sort((a, b) => (b.loggedAtMillis || 0) - (a.loggedAtMillis || 0));
  const myLatest = list.find((l) => l.userId === myUid) || null;
  const partnerLatest = list.find((l) => l.userId && l.userId !== myUid) || null;

  const duration = calcSleepDuration(cs.sleepBedMin, cs.sleepWakeMin);
  const quality = evaluateSleepQuality(duration);
  const qualityLbl = quality.key === "full" ? ct(lang, "sleepFull") : quality.key === "light" ? ct(lang, "sleepLight") : ct(lang, "sleepShort");

  return el("div", { class: "couple-section" }, [
    honestBanner(el, ct(lang, "sleepHonest")),
    el("div", { class: "couple-sleep-compare" }, [
      el("div", { class: "card couple-card" }, [
        el("div", { class: "couple-field-label", text: `😴 ${ct(lang, "sleepMine")}` }),
        el("div", { class: "couple-sleep-val", text: myLatest ? `${fmtDuration(myLatest.durationMinutes)} · ${fmtMinutes(myLatest.bedTimeMinutes)} → ${fmtMinutes(myLatest.wakeTimeMinutes)}` : "—" })
      ]),
      el("div", { class: "card couple-card" }, [
        el("div", { class: "couple-field-label", text: `💞 ${ct(lang, "sleepPartner")}` }),
        el("div", { class: "couple-sleep-val", text: partnerLatest ? `${fmtDuration(partnerLatest.durationMinutes)} · ${fmtMinutes(partnerLatest.bedTimeMinutes)} → ${fmtMinutes(partnerLatest.wakeTimeMinutes)}` : "—" })
      ])
    ]),
    el("div", { class: "card couple-form-card" }, [
      el("div", { class: "couple-chip-row" }, SLEEP_PRESETS.map((p) =>
        el("button", {
          type: "button",
          class: "chip-btn",
          onclick: () => { cs.sleepBedMin = p.bed; cs.sleepWakeMin = p.wake; playSound("CHIP_SELECT"); rerender(); }
        }, [el("span", { text: p.label })])
      )),
      el("div", { class: "couple-sleep-steppers" }, [
        el("div", { class: "couple-stepper" }, [
          el("span", { class: "couple-field-label", text: "Dormí" }),
          el("div", { class: "couple-btn-row" }, [
            el("button", { type: "button", class: "btn btn-soft", onclick: () => { cs.sleepBedMin = (cs.sleepBedMin + 1410) % 1440; rerender(); } }, [el("span", { text: "−30m" })]),
            el("strong", { text: fmtMinutes(cs.sleepBedMin) }),
            el("button", { type: "button", class: "btn btn-soft", onclick: () => { cs.sleepBedMin = (cs.sleepBedMin + 30) % 1440; rerender(); } }, [el("span", { text: "+30m" })])
          ])
        ]),
        el("div", { class: "couple-stepper" }, [
          el("span", { class: "couple-field-label", text: "Desperté" }),
          el("div", { class: "couple-btn-row" }, [
            el("button", { type: "button", class: "btn btn-soft", onclick: () => { cs.sleepWakeMin = (cs.sleepWakeMin + 1410) % 1440; rerender(); } }, [el("span", { text: "−30m" })]),
            el("strong", { text: fmtMinutes(cs.sleepWakeMin) }),
            el("button", { type: "button", class: "btn btn-soft", onclick: () => { cs.sleepWakeMin = (cs.sleepWakeMin + 30) % 1440; rerender(); } }, [el("span", { text: "+30m" })])
          ])
        ])
      ]),
      el("div", { class: "couple-pill accent", text: `${quality.emoji} ${fmtDuration(duration)} · ${qualityLbl}` }),
      el("input", {
        id: "couple-sleep-note",
        class: "input",
        maxlength: "240",
        placeholder: "Nota breve (opcional)",
        value: cs.sleepNote,
        oninput: (e) => { cs.sleepNote = e.target.value; }
      }),
      el("button", {
        type: "button",
        class: "btn btn-primary",
        onclick: async () => {
          playSound("SLEEP_LOG");
          const ok = await onSaveSleep({
            bedTimeMinutes: ((Math.round(cs.sleepBedMin) % 1440) + 1440) % 1440,
            wakeTimeMinutes: ((Math.round(cs.sleepWakeMin) % 1440) + 1440) % 1440,
            durationMinutes: duration,
            qualityKey: quality.key,
            note: cs.sleepNote.trim().slice(0, 240)
          });
          if (ok) {
            cs.sleepNote = "";
            toast(ct(lang, "savedToast"));
          }
        }
      }, [el("span", { text: `😴 ${ct(lang, "sleepLogBtn")}` })])
    ]),
    list.length === 0
      ? emptyBox(el, "😴", ct(lang, "emptyList"))
      : el("div", { class: "couple-grid-2" }, list.slice(0, 20).map((s) =>
          el("article", { class: "card couple-card" }, [
            el("div", { class: "couple-card-head" }, [
              el("span", { class: "couple-card-title", text: `${s.authorName || "Alguien"} · ${fmtDuration(s.durationMinutes)}` }),
              el("span", { class: "couple-tag", text: `${fmtMinutes(s.bedTimeMinutes)} → ${fmtMinutes(s.wakeTimeMinutes)}` })
            ]),
            s.note ? el("p", { class: "couple-card-body", text: s.note }) : null,
            s.userId === myUid ? el("button", {
              type: "button",
              class: "btn btn-soft",
              onclick: () => onDeleteSleep(s.id)
            }, [el("span", { text: `🗑️ ${ct(lang, "delete")}` })]) : null
          ].filter(Boolean))
        ))
  ]);
}
