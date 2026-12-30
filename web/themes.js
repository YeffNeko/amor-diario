// Exact mirror of Android com.example.amordiario ui/theme/ (Color.kt, Theme.kt, Type.kt)
// plus LoveModels.kt (ThemeCategory, AmorThemePreset, ColorAccentPreset, AppFontPreset)
// and LovePreferences.kt persistence keys.

export const THEME_PREF_KEYS = {
  themePreset: "theme_preset",
  isDarkMode: "is_dark_mode",
  colorAccentPreset: "color_accent_preset",
  quietModeEnabled: "quiet_mode_enabled",
  fontPreset: "font_preset"
};

// Exact ThemeCategory order & titles from LoveModels.kt
export const THEME_CATEGORIES = [
  { key: "special", ordinal: 0, title: "Especiales", emoji: "🕷️" },
  { key: "couple", ordinal: 1, title: "Pareja", emoji: "💞" },
  { key: "scenic", ordinal: 2, title: "Paisajes", emoji: "🏞️" },
  { key: "gaming", ordinal: 3, title: "Videojuegos", emoji: "🎮" },
  { key: "animals", ordinal: 4, title: "Animalitos", emoji: "🐾" }
];

const CATEGORY_MAP = Object.fromEntries(THEME_CATEGORIES.map((c) => [c.key, c]));

// Exact 25 AmorThemePreset entries & M3 palettes from LoveModels.kt / Color.kt / Theme.kt
export const THEME_PRESETS = [
  {
    key: "spider_verse_red",
    displayName: "Spider-Verse Rojo",
    emoji: "🕷️",
    subtitle: "Telaraña carmesí y azul urbano",
    isDark: true,
    category: "special",
    swatch: "#E62429",
    shapes: { sm: 12, md: 18, lg: 22 },
    palette: {
      primary: "#E62429", onPrimary: "#F8F4F5", primaryContainer: "#8E1126", onPrimaryContainer: "#F8F4F5",
      secondary: "#2F6FE4", onSecondary: "#F8F4F5", secondaryContainer: "#15284D", onSecondaryContainer: "#DCE8FF",
      tertiary: "#4F8BFF", onTertiary: "#061633", tertiaryContainer: "#19243A", onTertiaryContainer: "#E6EEFF",
      background: "#12060A", onBackground: "#F8F4F5", surface: "#1E131B", onSurface: "#F8F4F5",
      surfaceVariant: "#261621", onSurfaceVariant: "#CBB5BC", outline: "#5E3947"
    }
  },
  {
    key: "symbiote_black",
    displayName: "Symbiote Negro",
    emoji: "🖤",
    subtitle: "Venas oscuras y borde plateado OLED",
    isDark: true,
    category: "special",
    swatch: "#E8EDF2",
    shapes: { sm: 12, md: 18, lg: 22 },
    palette: {
      primary: "#E8EDF2", onPrimary: "#090A0E", primaryContainer: "#15151B", onPrimaryContainer: "#F5F7FA",
      secondary: "#8B95A1", onSecondary: "#0B0D11", secondaryContainer: "#1A1C24", onSecondaryContainer: "#E4E9EE",
      tertiary: "#CBD4DF", onTertiary: "#0A0C10", tertiaryContainer: "#181A22", onTertiaryContainer: "#F0F4F8",
      background: "#050507", onBackground: "#F5F7FA", surface: "#101016", onSurface: "#F5F7FA",
      surfaceVariant: "#16161F", onSurfaceVariant: "#A4AEB9", outline: "#404854"
    }
  },
  {
    key: "rose_classic",
    displayName: "Rosa Clásico",
    emoji: "🌹",
    subtitle: "Romántico luminoso",
    isDark: false,
    category: "couple",
    swatch: "#E11D48",
    shapes: { sm: 14, md: 20, lg: 24 },
    palette: {
      primary: "#E11D48", onPrimary: "#FFFFFF", primaryContainer: "#FFE4EA", onPrimaryContainer: "#4C0519",
      secondary: "#BE4B65", onSecondary: "#FFFFFF", secondaryContainer: "#FCEBF0", onSecondaryContainer: "#3E0A17",
      tertiary: "#B45309", onTertiary: "#FFFFFF", tertiaryContainer: "#FEF3C7", onTertiaryContainer: "#451A03",
      background: "#FFFFFF", onBackground: "#171215", surface: "#FFFFFF", onSurface: "#171215",
      surfaceVariant: "#F4EFF2", onSurfaceVariant: "#5D5055", outline: "#DAD0D5"
    }
  },
  {
    key: "starry_night",
    displayName: "Noche Estrellada",
    emoji: "🌌",
    subtitle: "Oscuro con estrellas",
    isDark: true,
    category: "scenic",
    swatch: "#2C1550",
    shapes: { sm: 16, md: 22, lg: 26 },
    palette: {
      primary: "#AD245E", onPrimary: "#FFECF2", primaryContainer: "#6E193E", onPrimaryContainer: "#FFE6EE",
      secondary: "#A78BFA", onSecondary: "#1D1040", secondaryContainer: "#32245E", onSecondaryContainer: "#E8E0FF",
      tertiary: "#F0B7D0", onTertiary: "#441026", tertiaryContainer: "#5B1E38", onTertiaryContainer: "#FFE4EF",
      background: "#0B0A14", onBackground: "#F6F4FA", surface: "#141122", onSurface: "#F6F4FA",
      surfaceVariant: "#211C35", onSurfaceVariant: "#C4BDD1", outline: "#726B88"
    }
  },
  {
    key: "lavender",
    displayName: "Lavanda",
    emoji: "💜",
    subtitle: "Suave floral violeta",
    isDark: false,
    category: "couple",
    swatch: "#7B43B8",
    shapes: { sm: 14, md: 20, lg: 24 },
    palette: {
      primary: "#7B43B8", onPrimary: "#FFFFFF", primaryContainer: "#EFDBFF", onPrimaryContainer: "#2A0054",
      secondary: "#8F497B", onSecondary: "#FFFFFF", secondaryContainer: "#FFD8EE", onSecondaryContainer: "#39072E",
      tertiary: "#575992", onTertiary: "#FFFFFF", tertiaryContainer: "#E0E0FF", onTertiaryContainer: "#11144B",
      background: "#FBF7FF", onBackground: "#1D1A22", surface: "#FBF7FF", onSurface: "#1D1A22",
      surfaceVariant: "#E8DFF0", onSurfaceVariant: "#4A4453", outline: "#7B7484"
    }
  },
  {
    key: "sunset",
    displayName: "Atardecer",
    emoji: "🌅",
    subtitle: "Cálido coral dorado",
    isDark: false,
    category: "scenic",
    swatch: "#C84B31",
    shapes: { sm: 14, md: 20, lg: 24 },
    palette: {
      primary: "#C84B31", onPrimary: "#FFFFFF", primaryContainer: "#FFDAD2", onPrimaryContainer: "#3D0900",
      secondary: "#9B4B6B", onSecondary: "#FFFFFF", secondaryContainer: "#FFD9E6", onSecondaryContainer: "#3E0922",
      tertiary: "#8C5A00", onTertiary: "#FFFFFF", tertiaryContainer: "#FFDEA8", onTertiaryContainer: "#2C1900",
      background: "#FFF8F5", onBackground: "#231917", surface: "#FFF8F5", onSurface: "#231917",
      surfaceVariant: "#F5DDD8", onSurfaceVariant: "#53433F", outline: "#85736F"
    }
  },
  {
    key: "mint",
    displayName: "Menta",
    emoji: "🌿",
    subtitle: "Fresco esmeralda",
    isDark: false,
    category: "couple",
    swatch: "#007B66",
    shapes: { sm: 14, md: 20, lg: 24 },
    palette: {
      primary: "#007B66", onPrimary: "#FFFFFF", primaryContainer: "#A9F2DF", onPrimaryContainer: "#00201A",
      secondary: "#49645C", onSecondary: "#FFFFFF", secondaryContainer: "#CBEADF", onSecondaryContainer: "#052019",
      tertiary: "#8C4A60", onTertiary: "#FFFFFF", tertiaryContainer: "#FFD9E2", onTertiaryContainer: "#3A071D",
      background: "#F4FBF8", onBackground: "#171D1B", surface: "#F4FBF8", onSurface: "#171D1B",
      surfaceVariant: "#DAE5E0", onSurfaceVariant: "#3F4945", outline: "#6F7975"
    }
  },
  {
    key: "fallout_vault3",
    displayName: "Terminal Fósforo",
    emoji: "☢️",
    subtitle: "Estilo Pip-Boy verde retro",
    isDark: true,
    category: "gaming",
    swatch: "#2EE86C",
    shapes: { sm: 2, md: 3, lg: 4 },
    palette: {
      primary: "#39FF14", onPrimary: "#021A03", primaryContainer: "#0E3814", onPrimaryContainer: "#C5FFBA",
      secondary: "#8CFF66", onSecondary: "#0D2405", secondaryContainer: "#153314", onSecondaryContainer: "#D6FFCC",
      tertiary: "#FFB000", onTertiary: "#261800", tertiaryContainer: "#3D2A00", onTertiaryContainer: "#FFE099",
      background: "#030A05", onBackground: "#D2FFD0", surface: "#07130A", onSurface: "#D2FFD0",
      surfaceVariant: "#0F2114", onSurfaceVariant: "#8AE688", outline: "#39FF14"
    }
  },
  {
    key: "pokedex_trainer",
    displayName: "Pokédex",
    emoji: "🔴",
    subtitle: "Visor carmesí y azul cian",
    isDark: true,
    category: "gaming",
    swatch: "#FF3B4E",
    shapes: { sm: 8, md: 12, lg: 16 },
    palette: {
      primary: "#FF3B4E", onPrimary: "#FFFFFF", primaryContainer: "#6B0F1B", onPrimaryContainer: "#FFDCE0",
      secondary: "#00E5FF", onSecondary: "#00242B", secondaryContainer: "#004856", onSecondaryContainer: "#BFF8FF",
      tertiary: "#FFD447", onTertiary: "#332700", tertiaryContainer: "#524000", onTertiaryContainer: "#FFF0BA",
      background: "#0B0F17", onBackground: "#F3F7FF", surface: "#131A26", onSurface: "#F3F7FF",
      surfaceVariant: "#1D273A", onSurfaceVariant: "#A9C3DE", outline: "#00C2FF"
    }
  },
  {
    key: "fallout_vault4",
    displayName: "Refugio Azul",
    emoji: "💙",
    subtitle: "Azul bóveda y amarillo cálido",
    isDark: true,
    category: "gaming",
    swatch: "#2979FF",
    shapes: { sm: 14, md: 20, lg: 24 },
    palette: {
      primary: "#5DAEFF", onPrimary: "#002247", primaryContainer: "#164A88", onPrimaryContainer: "#D7E9FF",
      secondary: "#F6C945", onSecondary: "#332600", secondaryContainer: "#4E3D0C", onSecondaryContainer: "#FFEAA6",
      tertiary: "#66DFD8", onTertiary: "#002B29", tertiaryContainer: "#124947", onTertiaryContainer: "#B9F6F2",
      background: "#0F1722", onBackground: "#E5EDF8", surface: "#141E2D", onSurface: "#E5EDF8",
      surfaceVariant: "#223045", onSurfaceVariant: "#B4C3D8", outline: "#6B819E"
    }
  },
  {
    key: "minecraft_craft",
    displayName: "Mundo Bloque",
    emoji: "⛏️",
    subtitle: "Césped verde, tierra y diamante",
    isDark: false,
    category: "gaming",
    swatch: "#4CAF50",
    shapes: { sm: 6, md: 10, lg: 14 },
    palette: {
      primary: "#3B8B2D", onPrimary: "#FFFFFF", primaryContainer: "#CDEFC2", onPrimaryContainer: "#0A2E04",
      secondary: "#7B502F", onSecondary: "#FFFFFF", secondaryContainer: "#F0D8C3", onSecondaryContainer: "#301A08",
      tertiary: "#008BA3", onTertiary: "#FFFFFF", tertiaryContainer: "#BDF1FB", onTertiaryContainer: "#00252C",
      background: "#F3F9EE", onBackground: "#1B2318", surface: "#F7FBF3", onSurface: "#1B2318",
      surfaceVariant: "#E0EAD7", onSurfaceVariant: "#45513E", outline: "#75826D"
    }
  },
  {
    key: "fortnite_pulse",
    displayName: "Pulso Neón",
    emoji: "⚡",
    subtitle: "Morado vibrante y turquesa neón",
    isDark: true,
    category: "gaming",
    swatch: "#9D4EDD",
    shapes: { sm: 14, md: 20, lg: 24 },
    palette: {
      primary: "#B975FF", onPrimary: "#280054", primaryContainer: "#56189A", onPrimaryContainer: "#F0DBFF",
      secondary: "#00E5FF", onSecondary: "#002B33", secondaryContainer: "#004D5A", onSecondaryContainer: "#B3F7FF",
      tertiary: "#FF4D9E", onTertiary: "#450020", tertiaryContainer: "#750B42", onTertiaryContainer: "#FFD8E7",
      background: "#120A26", onBackground: "#F2EBFF", surface: "#191033", onSurface: "#F2EBFF",
      surfaceVariant: "#291D4D", onSurfaceVariant: "#C8BBE8", outline: "#7F6EA8"
    }
  },
  {
    key: "champagne_wedding",
    displayName: "Champán Dorado",
    emoji: "🥂",
    subtitle: "Marfil elegante y oro rosado",
    isDark: false,
    category: "couple",
    swatch: "#C59B5F",
    shapes: { sm: 14, md: 20, lg: 24 },
    palette: {
      primary: "#9F7236", onPrimary: "#FFFFFF", primaryContainer: "#F7E4C7", onPrimaryContainer: "#332004",
      secondary: "#B35D74", onSecondary: "#FFFFFF", secondaryContainer: "#FFDCE5", onSecondaryContainer: "#3E101E",
      tertiary: "#7D6B5D", onTertiary: "#FFFFFF", tertiaryContainer: "#EDE2DA", onTertiaryContainer: "#2B211A",
      background: "#FFFBF4", onBackground: "#241E17", surface: "#FFFBF6", onSurface: "#241E17",
      surfaceVariant: "#F2E7DA", onSurfaceVariant: "#52473B", outline: "#86786A"
    }
  },
  {
    key: "vintage_letters",
    displayName: "Cartas Vintage",
    emoji: "📜",
    subtitle: "Pergamino cálido y borgoña",
    isDark: false,
    category: "couple",
    swatch: "#8E3B46",
    shapes: { sm: 14, md: 20, lg: 24 },
    palette: {
      primary: "#8E2941", onPrimary: "#FFFFFF", primaryContainer: "#FAD8DF", onPrimaryContainer: "#3C0615",
      secondary: "#7A5638", onSecondary: "#FFFFFF", secondaryContainer: "#F2DFCD", onSecondaryContainer: "#2E1B0B",
      tertiary: "#4F6652", onTertiary: "#FFFFFF", tertiaryContainer: "#D6E8D8", onTertiaryContainer: "#112314",
      background: "#FCF5EC", onBackground: "#271D18", surface: "#FDF8F0", onSurface: "#271D18",
      surfaceVariant: "#EDE0D3", onSurfaceVariant: "#534439", outline: "#837163"
    }
  },
  {
    key: "pastel_kitties",
    displayName: "Gatitos Pastel",
    emoji: "🐱",
    subtitle: "Durazno suave y crema dulce",
    isDark: false,
    category: "animals",
    swatch: "#E87A90",
    shapes: { sm: 14, md: 20, lg: 24 },
    palette: {
      primary: "#E0577E", onPrimary: "#FFFFFF", primaryContainer: "#FFDCE5", onPrimaryContainer: "#3E0017",
      secondary: "#D47B46", onSecondary: "#FFFFFF", secondaryContainer: "#FFE2CF", onSecondaryContainer: "#3A1802",
      tertiary: "#9C699A", onTertiary: "#FFFFFF", tertiaryContainer: "#F5DDF4", onTertiaryContainer: "#341033",
      background: "#FFF7F4", onBackground: "#251A1C", surface: "#FFFAF8", onSurface: "#251A1C",
      surfaceVariant: "#F7E2DE", onSurfaceVariant: "#564245", outline: "#897074"
    }
  },
  {
    key: "cotton_bunnies",
    displayName: "Conejitos Algodón",
    emoji: "🐰",
    subtitle: "Nube azulada y rosa algodón",
    isDark: false,
    category: "animals",
    swatch: "#5C89D6",
    shapes: { sm: 14, md: 20, lg: 24 },
    palette: {
      primary: "#4A72C6", onPrimary: "#FFFFFF", primaryContainer: "#D9E5FF", onPrimaryContainer: "#0A2151",
      secondary: "#D85B8E", onSecondary: "#FFFFFF", secondaryContainer: "#FFDAE7", onSecondaryContainer: "#3E0520",
      tertiary: "#6B65AD", onTertiary: "#FFFFFF", tertiaryContainer: "#E6E3FF", onTertiaryContainer: "#181447",
      background: "#F6F9FF", onBackground: "#1A1E29", surface: "#FAFCFF", onSurface: "#1A1E29",
      surfaceVariant: "#E2E8F5", onSurfaceVariant: "#454C5C", outline: "#747C8E"
    }
  },
  {
    key: "honey_bears",
    displayName: "Ositos Miel",
    emoji: "🐻",
    subtitle: "Miel dorada y cacao cálido",
    isDark: false,
    category: "animals",
    swatch: "#B56E27",
    shapes: { sm: 14, md: 20, lg: 24 },
    palette: {
      primary: "#A65E1E", onPrimary: "#FFFFFF", primaryContainer: "#FFDFC0", onPrimaryContainer: "#361900",
      secondary: "#7D5836", onSecondary: "#FFFFFF", secondaryContainer: "#F5E0CC", onSecondaryContainer: "#2E1A07",
      tertiary: "#B5495B", onTertiary: "#FFFFFF", tertiaryContainer: "#FFD9DF", onTertiaryContainer: "#3D0613",
      background: "#FFF8EE", onBackground: "#241B12", surface: "#FFFBF4", onSurface: "#241B12",
      surfaceVariant: "#F2E3D0", onSurfaceVariant: "#524334", outline: "#84725F"
    }
  },
  {
    key: "beach_sunset",
    displayName: "Playa Tropical",
    emoji: "🏖️",
    subtitle: "Arena cálida y mar turquesa",
    isDark: false,
    category: "scenic",
    swatch: "#0097A7",
    shapes: { sm: 14, md: 20, lg: 24 },
    palette: {
      primary: "#008394", onPrimary: "#FFFFFF", primaryContainer: "#B8F0F8", onPrimaryContainer: "#00242A",
      secondary: "#D9653B", onSecondary: "#FFFFFF", secondaryContainer: "#FFDDD1", onSecondaryContainer: "#3B1100",
      tertiary: "#946E14", onTertiary: "#FFFFFF", tertiaryContainer: "#FFE5AE", onTertiaryContainer: "#2B1E00",
      background: "#F3FBFD", onBackground: "#142024", surface: "#F7FCFD", onSurface: "#142024",
      surfaceVariant: "#D9ECEF", onSurfaceVariant: "#3E5054", outline: "#6B8085"
    }
  },
  {
    key: "aurora_borealis",
    displayName: "Aurora Boreal",
    emoji: "🏔️",
    subtitle: "Noche ártica con luces esmeralda",
    isDark: true,
    category: "scenic",
    swatch: "#2EE59D",
    shapes: { sm: 14, md: 20, lg: 24 },
    palette: {
      primary: "#38F2B0", onPrimary: "#002B1C", primaryContainer: "#0B523B", onPrimaryContainer: "#B6FFE2",
      secondary: "#7B9DFF", onSecondary: "#051A52", secondaryContainer: "#1B3375", onSecondaryContainer: "#DCE5FF",
      tertiary: "#C27DFF", onTertiary: "#2C0052", tertiaryContainer: "#4F1D7D", onTertiaryContainer: "#F1DAFF",
      background: "#081421", onBackground: "#E0F4F5", surface: "#0E1D2E", onSurface: "#E0F4F5",
      surfaceVariant: "#192E45", onSurfaceVariant: "#A2C2CF", outline: "#567D91"
    }
  },
  {
    key: "cherry_garden",
    displayName: "Jardín Sakura",
    emoji: "🌸",
    subtitle: "Pétalos de cerezo y cielo claro",
    isDark: false,
    category: "scenic",
    swatch: "#EC407A",
    shapes: { sm: 14, md: 20, lg: 24 },
    palette: {
      primary: "#D13A75", onPrimary: "#FFFFFF", primaryContainer: "#FFD8E6", onPrimaryContainer: "#3F001C",
      secondary: "#517C5E", onSecondary: "#FFFFFF", secondaryContainer: "#D3EEDB", onSecondaryContainer: "#0E2917",
      tertiary: "#8C5A72", onTertiary: "#FFFFFF", tertiaryContainer: "#FADCE9", onTertiaryContainer: "#371124",
      background: "#FFF7FA", onBackground: "#22191D", surface: "#FFFAFC", onSurface: "#22191D",
      surfaceVariant: "#F4DFE7", onSurfaceVariant: "#524249", outline: "#857179"
    }
  },
  {
    key: "mountain_cabin",
    displayName: "Cabaña Nocturna",
    emoji: "🪵",
    subtitle: "Bosque nocturno y luz de fogata",
    isDark: true,
    category: "scenic",
    swatch: "#E07A38",
    shapes: { sm: 14, md: 20, lg: 24 },
    palette: {
      primary: "#FF984F", onPrimary: "#3D1700", primaryContainer: "#6B320B", onPrimaryContainer: "#FFDFCB",
      secondary: "#7FD19C", onSecondary: "#032C15", secondaryContainer: "#184C2C", onSecondaryContainer: "#C7F6D7",
      tertiary: "#F0C46B", onTertiary: "#332200", tertiaryContainer: "#573E0B", onTertiaryContainer: "#FFEAB9",
      background: "#14110F", onBackground: "#F4ECE5", surface: "#1E1915", onSurface: "#F4ECE5",
      surfaceVariant: "#302821", onSurfaceVariant: "#D0C2B5", outline: "#8F7D6E"
    }
  },
  {
    key: "liquid_glass",
    displayName: "Liquid Glass",
    emoji: "💧",
    subtitle: "Cristal líquido translúcido y reflejos iris",
    isDark: false,
    category: "scenic",
    swatch: "#38BDF8",
    shapes: { sm: 16, md: 22, lg: 26 },
    palette: {
      primary: "#2563EB", onPrimary: "#FFFFFF", primaryContainer: "#DBEAFE", onPrimaryContainer: "#1E3A8A",
      secondary: "#7C3AED", onSecondary: "#FFFFFF", secondaryContainer: "#EDE9FE", onSecondaryContainer: "#3B0764",
      tertiary: "#BE185D", onTertiary: "#FFFFFF", tertiaryContainer: "#FCE7F3", onTertiaryContainer: "#500724",
      background: "#E3EDFC", onBackground: "#0F172A", surface: "#FFFFFF", onSurface: "#0F172A",
      surfaceVariant: "#EFF4FC", onSurfaceVariant: "#475569", outline: "#94A3B8"
    }
  },
  {
    key: "rainy_night",
    displayName: "Noche de Lluvia",
    emoji: "🌧️",
    subtitle: "Azul sereno y acento turquesa",
    isDark: true,
    category: "scenic",
    swatch: "#4FD1C5",
    shapes: { sm: 14, md: 20, lg: 24 },
    palette: {
      primary: "#4FD1C5", onPrimary: "#042220", primaryContainer: "#163042", onPrimaryContainer: "#E6F4F8",
      secondary: "#63B3ED", onSecondary: "#061E33", secondaryContainer: "#162B40", onSecondaryContainer: "#D9EEFF",
      tertiary: "#81E6D9", onTertiary: "#062624", tertiaryContainer: "#123035", onTertiaryContainer: "#D5F9F5",
      background: "#0B1018", onBackground: "#EDF2F7", surface: "#141C27", onSurface: "#EDF2F7",
      surfaceVariant: "#1B2635", onSurfaceVariant: "#9FB0C4", outline: "#35475E"
    }
  },
  {
    key: "warm_sunset_dark",
    displayName: "Atardecer Cálido",
    emoji: "🌇",
    subtitle: "Terracota íntima y carbón suave",
    isDark: true,
    category: "scenic",
    swatch: "#E07A5F",
    shapes: { sm: 14, md: 20, lg: 24 },
    palette: {
      primary: "#E07A5F", onPrimary: "#280C05", primaryContainer: "#3B1E17", onPrimaryContainer: "#FBF0EC",
      secondary: "#F2CC8F", onSecondary: "#2C1E05", secondaryContainer: "#3A2918", onSecondaryContainer: "#FFEBD0",
      tertiary: "#D98A73", onTertiary: "#2A0F08", tertiaryContainer: "#321E1A", onTertiaryContainer: "#F8E5DF",
      background: "#120E0D", onBackground: "#F7EFEC", surface: "#1F1715", onSurface: "#F7EFEC",
      surfaceVariant: "#291E1B", onSurfaceVariant: "#C7AFA8", outline: "#57423C"
    }
  },
  {
    key: "night_forest",
    displayName: "Bosque Nocturno",
    emoji: "🌲",
    subtitle: "Pino profundo y salvia luminosa",
    isDark: true,
    category: "scenic",
    swatch: "#52B788",
    shapes: { sm: 14, md: 20, lg: 24 },
    palette: {
      primary: "#52B788", onPrimary: "#052116", primaryContainer: "#19382C", onPrimaryContainer: "#E6F6EE",
      secondary: "#74C69D", onSecondary: "#082417", secondaryContainer: "#173327", onSecondaryContainer: "#D6F2E4",
      tertiary: "#95D5B2", onTertiary: "#0A2418", tertiaryContainer: "#162D23", onTertiaryContainer: "#DCF6E8",
      background: "#0A120F", onBackground: "#ECF4F0", surface: "#13201B", onSurface: "#ECF4F0",
      surfaceVariant: "#1A2B24", onSurfaceVariant: "#9AB5A8", outline: "#2F4A3E"
    }
  }
];

export const THEME_PRESET_MAP = Object.fromEntries(THEME_PRESETS.map((t) => [t.key, t]));

// Exact 6 ColorAccentPreset entries from LoveModels.kt / Theme.kt
export const COLOR_ACCENTS = [
  { key: "theme_default", displayName: "Original del tema", emoji: "✨", subtitle: "Colores propios del tema activo", swatch: "#E11D48" },
  { key: "warm_rose", displayName: "Rosa Cálido", emoji: "🌹", subtitle: "Acentos rosa y coral luminoso", swatch: "#E11D48" },
  { key: "lavender", displayName: "Lavanda", emoji: "💜", subtitle: "Violeta floral y lila sereno", swatch: "#7B43B8" },
  { key: "serene_blue", displayName: "Azul Sereno", emoji: "🌊", subtitle: "Cielo tranquilo y azul cobalto", swatch: "#0284C7" },
  { key: "sunset", displayName: "Atardecer", emoji: "🌅", subtitle: "Terracota cálida y ámbar dorado", swatch: "#C84B31" },
  { key: "night_tranquil", displayName: "Modo Noche / Tranquilo", emoji: "🌙", subtitle: "Tonos nocturnos suaves de bajo estímulo", swatch: "#5C6BC0" }
];

const ACCENT_MAP = Object.fromEntries(COLOR_ACCENTS.map((a) => [a.key, a]));

// Exact 10 AppFontPreset entries from LoveModels.kt / Type.kt
export const FONT_PRESETS = [
  {
    key: "theme_default",
    displayName: "Según el tema",
    subtitle: "Midnight Letters + Snasm + base legible",
    emoji: "✨",
    previewFamily: '"MidnightLetters", "PlusJakartaSans", system-ui, sans-serif'
  },
  {
    key: "midnight_letters",
    displayName: "Midnight Letters",
    subtitle: "Títulos y dedicatorias expresivas",
    emoji: "🌙",
    previewFamily: '"MidnightLetters", "PlusJakartaSans", system-ui, sans-serif'
  },
  {
    key: "snasm",
    displayName: "Snasm",
    subtitle: "Etiquetas, @usuario, botones y contadores",
    emoji: "💠",
    previewFamily: '"Snasm", "PlusJakartaSans", system-ui, sans-serif'
  },
  {
    key: "lazenby_computer",
    displayName: "Lazenby Computer",
    subtitle: "Ordenador retro estilizado",
    emoji: "🖥️",
    previewFamily: '"LazenbyComputer", "PlusJakartaSans", monospace'
  },
  {
    key: "millennia",
    displayName: "Millennia",
    subtitle: "Geométrica moderna futurista",
    emoji: "🛸",
    previewFamily: '"Millennia", "PlusJakartaSans", system-ui, sans-serif'
  },
  {
    key: "pixeloid",
    displayName: "Pixeloid",
    subtitle: "Pixel art nítido y legible",
    emoji: "👾",
    previewFamily: '"Pixeloid", "PlusJakartaSans", monospace'
  },
  {
    key: "zig",
    displayName: "Zig",
    subtitle: "Arcade clásico de 8 bits",
    emoji: "🕹️",
    previewFamily: '"Zig", "PlusJakartaSans", monospace'
  },
  {
    key: "handmade_alphabet",
    displayName: "Handmade Alphabet",
    subtitle: "Trazo artesanal hecho a mano",
    emoji: "✍️",
    previewFamily: '"HandmadeAlphabet", "PlusJakartaSans", cursive, sans-serif'
  },
  {
    key: "simonetta",
    displayName: "Simonetta",
    subtitle: "Editorial elegante y suave",
    emoji: "📖",
    previewFamily: '"Simonetta", "PlusJakartaSans", serif'
  },
  {
    key: "romantica",
    displayName: "Romántica",
    subtitle: "Cursiva caligráfica suave",
    emoji: "💌",
    previewFamily: '"Romantica", "PlusJakartaSans", cursive, sans-serif'
  }
];

const FONT_MAP = Object.fromEntries(FONT_PRESETS.map((f) => [f.key, f]));

export const QUICK_THEME_CHIPS = [
  { key: "spider_verse_red", label: "🕷️ Spider-Verse" },
  { key: "symbiote_black", label: "🖤 Symbiote" },
  { key: "rose_classic", label: "💗 Base" },
  { key: "liquid_glass", label: "💧 Liquid Glass" },
  { key: "fallout_vault3", label: "☢️ Pip-Boy" },
  { key: "pokedex_trainer", label: "🔴 Pokédex" }
];

export function getThemePreset(key) {
  return THEME_PRESET_MAP[key] || THEME_PRESET_MAP.rose_classic;
}

export function getColorAccent(key) {
  return ACCENT_MAP[key] || ACCENT_MAP.theme_default;
}

export function getFontPreset(key) {
  return FONT_MAP[key] || FONT_MAP.theme_default;
}

export function getCategoryMeta(key) {
  return CATEGORY_MAP[key] || THEME_CATEGORIES[0];
}

// Exact match with SettingsScreen.kt toneTag
export function getToneTag(preset) {
  if (preset.key === "spider_verse_red" || preset.key === "symbiote_black") return "Especial";
  if (preset.key === "liquid_glass") return "Cristal iOS";
  if (preset.key === "pokedex_trainer") return "Pokédex HUD";
  return preset.isDark ? "Oscuro" : "Luminoso";
}

// Exact match with SettingsScreen.kt sort order: category.ordinal, isDark, displayName
export function getSortedThemes(categoryKey = null) {
  const list = categoryKey ? THEME_PRESETS.filter((p) => p.category === categoryKey) : [...THEME_PRESETS];
  return list.sort((a, b) => {
    const ca = getCategoryMeta(a.category).ordinal;
    const cb = getCategoryMeta(b.category).ordinal;
    if (ca !== cb) return ca - cb;
    if (a.isDark !== b.isDark) return a.isDark ? 1 : -1;
    return a.displayName.localeCompare(b.displayName, "es");
  });
}

// Exact ColorAccentPreset overrides from Theme.kt lines 496–611
function applyColorAccent(basePalette, isDark, accentKey) {
  if (accentKey === "theme_default") return { palette: { ...basePalette }, isDark };
  if (accentKey === "night_tranquil") {
    return {
      isDark: true,
      palette: {
        primary: "#8FA8FF", onPrimary: "#0F1D4A", primaryContainer: "#233261", onPrimaryContainer: "#DDE5FF",
        secondary: "#85C7C0", onSecondary: "#062D2A", secondaryContainer: "#1A423F", onSecondaryContainer: "#C8F0EC",
        tertiary: "#D4B5FF", onTertiary: "#2B144A", tertiaryContainer: "#402863", onTertiaryContainer: "#EFDBFF",
        background: "#0E131F", onBackground: "#E6EAF5", surface: "#151C2C", onSurface: "#E6EAF5",
        surfaceVariant: "#20293D", onSurfaceVariant: "#B0BACF", outline: "#5D6B8A"
      }
    };
  }
  const p = { ...basePalette };
  if (accentKey === "warm_rose") {
    if (isDark) {
      Object.assign(p, {
        primary: "#AD245E", onPrimary: "#FFECF2", primaryContainer: "#7A1236", onPrimaryContainer: "#FFD9E2",
        secondary: "#E293AA", secondaryContainer: "#5A1D2C", onSecondaryContainer: "#FFDCE6", outline: "#9C6978"
      });
    } else {
      Object.assign(p, {
        primary: "#E11D48", onPrimary: "#FFFFFF", primaryContainer: "#FFE4EA", onPrimaryContainer: "#4C0519",
        secondary: "#BE4B65", secondaryContainer: "#FCEBF0", onSecondaryContainer: "#3E0A17", outline: "#D49BA8"
      });
    }
  } else if (accentKey === "lavender") {
    if (isDark) {
      Object.assign(p, {
        primary: "#D0A8FF", onPrimary: "#320066", primaryContainer: "#4F2487", onPrimaryContainer: "#EFDBFF",
        secondary: "#F2B3DC", secondaryContainer: "#632B51", onSecondaryContainer: "#FFD8EE", outline: "#9C84BD"
      });
    } else {
      Object.assign(p, {
        primary: "#7B43B8", onPrimary: "#FFFFFF", primaryContainer: "#EFDBFF", onPrimaryContainer: "#2A0054",
        secondary: "#8F497B", secondaryContainer: "#FFD8EE", onSecondaryContainer: "#39072E", outline: "#B199CC"
      });
    }
  } else if (accentKey === "serene_blue") {
    if (isDark) {
      Object.assign(p, {
        primary: "#7DD3FC", onPrimary: "#002B42", primaryContainer: "#0A4D73", onPrimaryContainer: "#D6F1FF",
        secondary: "#93C5FD", secondaryContainer: "#1D3E6E", onSecondaryContainer: "#DBEAFE", outline: "#6A94B8"
      });
    } else {
      Object.assign(p, {
        primary: "#0284C7", onPrimary: "#FFFFFF", primaryContainer: "#D6F1FF", onPrimaryContainer: "#06253E",
        secondary: "#3B6FD4", secondaryContainer: "#DFE9FF", onSecondaryContainer: "#0A2151", outline: "#8AB5D4"
      });
    }
  } else if (accentKey === "sunset") {
    if (isDark) {
      Object.assign(p, {
        primary: "#FFAD87", onPrimary: "#4F1800", primaryContainer: "#782C0B", onPrimaryContainer: "#FFDAD2",
        secondary: "#FFCE78", secondaryContainer: "#5E4108", onSecondaryContainer: "#FFE8BE", outline: "#B38672"
      });
    } else {
      Object.assign(p, {
        primary: "#C84B31", onPrimary: "#FFFFFF", primaryContainer: "#FFDAD2", onPrimaryContainer: "#3D0900",
        secondary: "#9B4B6B", secondaryContainer: "#FFD9E6", onSecondaryContainer: "#3E0922", outline: "#CCA399"
      });
    }
  }
  return { palette: p, isDark };
}

// Exact Quiet Mode override from Theme.kt lines 613–635
function applyQuietMode(palette, isDark, quietModeEnabled) {
  if (!quietModeEnabled) return palette;
  const p = { ...palette };
  if (isDark) {
    Object.assign(p, {
      background: "#0F141E", surface: "#171E2B", surfaceVariant: "#212A3A",
      onBackground: "#E4E9F2", onSurface: "#E4E9F2", onSurfaceVariant: "#AAB4C7", outline: "#56637A"
    });
  } else {
    Object.assign(p, {
      background: "#F3F4F7", surface: "#F8F9FB", surfaceVariant: "#E7E9F0",
      onBackground: "#1E2430", onSurface: "#1E2430", onSurfaceVariant: "#515A6B", outline: "#9CA5B8"
    });
  }
  return p;
}

// Exact typography mapping from Type.kt
function resolveTypography(themePreset, fontKey) {
  const baseFallback = '"PlusJakartaSans", "Inter", system-ui, -apple-system, sans-serif';
  const midnight = `"MidnightLetters", ${baseFallback}`;
  const snasm = `"Snasm", ${baseFallback}`;
  const jetbrains = '"JetBrainsMono", ui-monospace, monospace';

  if (fontKey === "theme_default") {
    if (themePreset.key === "fallout_vault3") {
      return { display: jetbrains, body: jetbrains, label: jetbrains, letterBody: "0.02em", letterDisplay: "0.04em" };
    }
    return { display: baseFallback, body: baseFallback, label: baseFallback, letterBody: "normal", letterDisplay: "-0.015em" };
  }
  if (fontKey === "midnight_letters") {
    return { display: midnight, body: baseFallback, label: snasm, letterBody: "normal", letterDisplay: "0.01em" };
  }
  if (fontKey === "snasm") {
    return { display: snasm, body: baseFallback, label: snasm, letterBody: "normal", letterDisplay: "0.02em" };
  }
  if (fontKey === "lazenby_computer") {
    const f = `"LazenbyComputer", ${baseFallback}`;
    return { display: f, body: f, label: f, letterBody: "0.02em", letterDisplay: "0.03em" };
  }
  if (fontKey === "millennia") {
    const f = `"Millennia", ${baseFallback}`;
    return { display: f, body: f, label: f, letterBody: "0.01em", letterDisplay: "0.025em" };
  }
  if (fontKey === "pixeloid") {
    const f = `"Pixeloid", ${baseFallback}`;
    return { display: f, body: f, label: f, letterBody: "0.015em", letterDisplay: "0.025em" };
  }
  if (fontKey === "zig") {
    const f = `"Zig", ${baseFallback}`;
    return { display: f, body: f, label: f, letterBody: "0.02em", letterDisplay: "0.03em" };
  }
  if (fontKey === "handmade_alphabet") {
    const f = `"HandmadeAlphabet", ${baseFallback}`;
    return { display: f, body: f, label: f, letterBody: "0.01em", letterDisplay: "0.01em" };
  }
  if (fontKey === "simonetta") {
    const f = `"Simonetta", Georgia, serif`;
    return { display: f, body: f, label: f, letterBody: "normal", letterDisplay: "normal" };
  }
  if (fontKey === "romantica") {
    const f = `"Romantica", Georgia, cursive, serif`;
    return { display: f, body: f, label: f, letterBody: "normal", letterDisplay: "normal" };
  }
  return { display: baseFallback, body: baseFallback, label: baseFallback, letterBody: "normal", letterDisplay: "-0.015em" };
}

function hexToRgba(hex, alpha) {
  const clean = String(hex || "#000000").replace("#", "");
  if (clean.length !== 6) return `rgba(0,0,0,${alpha})`;
  const r = parseInt(clean.slice(0, 2), 16);
  const g = parseInt(clean.slice(2, 4), 16);
  const b = parseInt(clean.slice(4, 6), 16);
  return `rgba(${r}, ${g}, ${b}, ${alpha})`;
}

function mixHex(hexA, hexB, ratio = 0.5) {
  const a = String(hexA || "#000000").replace("#", "");
  const b = String(hexB || "#000000").replace("#", "");
  if (a.length !== 6 || b.length !== 6) return hexA || hexB || "#000000";
  const t = Math.max(0, Math.min(1, ratio));
  const r = Math.round(parseInt(a.slice(0, 2), 16) * (1 - t) + parseInt(b.slice(0, 2), 16) * t);
  const g = Math.round(parseInt(a.slice(2, 4), 16) * (1 - t) + parseInt(b.slice(2, 4), 16) * t);
  const bl = Math.round(parseInt(a.slice(4, 6), 16) * (1 - t) + parseInt(b.slice(4, 6), 16) * t);
  return `#${[r, g, bl].map((v) => v.toString(16).padStart(2, "0")).join("")}`;
}

export function loadThemePrefs() {
  try {
    const presetKey = localStorage.getItem(THEME_PREF_KEYS.themePreset) || "rose_classic";
    const accentKey = localStorage.getItem(THEME_PREF_KEYS.colorAccentPreset) || "theme_default";
    const fontKey = localStorage.getItem(THEME_PREF_KEYS.fontPreset) || "theme_default";
    const quietRaw = localStorage.getItem(THEME_PREF_KEYS.quietModeEnabled);
    const isDarkRaw = localStorage.getItem(THEME_PREF_KEYS.isDarkMode);
    const resolvedPreset = getThemePreset(presetKey).key;
    const finalPreset = (resolvedPreset === "rose_classic" && isDarkRaw === "true" && accentKey !== "night_tranquil")
      ? "starry_night"
      : resolvedPreset;
    return {
      themePreset: finalPreset,
      colorAccentPreset: getColorAccent(accentKey).key,
      quietModeEnabled: quietRaw === "true",
      fontPreset: getFontPreset(fontKey).key
    };
  } catch {
    return {
      themePreset: "rose_classic",
      colorAccentPreset: "theme_default",
      quietModeEnabled: false,
      fontPreset: "theme_default"
    };
  }
}

export function resolveThemeState(prefs) {
  const preset = getThemePreset(prefs?.themePreset);
  const accent = getColorAccent(prefs?.colorAccentPreset);
  const font = getFontPreset(prefs?.fontPreset);
  const quietModeEnabled = Boolean(prefs?.quietModeEnabled);

  const accented = applyColorAccent(preset.palette, preset.isDark, accent.key);
  const palette = applyQuietMode(accented.palette, accented.isDark, quietModeEnabled);
  const isDark = accented.isDark;
  const retroExcluded = new Set([
    "fallout_vault3",
    "pokedex_trainer",
    "minecraft_craft",
    "spider_verse_red",
    "symbiote_black"
  ]);
  const isGlass = preset.key === "liquid_glass" && accent.key !== "night_tranquil" && !quietModeEnabled;
  const isUniversalGlass = !retroExcluded.has(preset.key);
  const typography = resolveTypography(preset, font.key);

  return { preset, accent, font, quietModeEnabled, isDark, isGlass, isUniversalGlass, palette, shapes: preset.shapes, typography };
}

export function saveThemePrefs(prefs) {
  const resolved = resolveThemeState(prefs);
  try {
    localStorage.setItem(THEME_PREF_KEYS.themePreset, resolved.preset.key);
    localStorage.setItem(THEME_PREF_KEYS.isDarkMode, String(resolved.isDark));
    localStorage.setItem(THEME_PREF_KEYS.colorAccentPreset, resolved.accent.key);
    localStorage.setItem(THEME_PREF_KEYS.quietModeEnabled, String(resolved.quietModeEnabled));
    localStorage.setItem(THEME_PREF_KEYS.fontPreset, resolved.font.key);
  } catch {
    // ignore storage quota / private mode errors
  }
  return resolved;
}

export function applyThemeToDocument(prefs) {
  const resolved = resolveThemeState(prefs);
  const { preset, isDark, isGlass, isUniversalGlass, quietModeEnabled, palette, shapes, typography, font } = resolved;
  const root = document.documentElement;

  root.dataset.theme = preset.key;
  root.dataset.themePreset = preset.key;
  root.dataset.themeDark = isDark ? "true" : "false";
  root.dataset.mode = isDark ? "dark" : "light";
  root.dataset.themeGlass = isGlass ? "true" : "false";
  root.dataset.universalGlass = isUniversalGlass ? "true" : "false";
  root.dataset.quietMode = quietModeEnabled ? "true" : "false";
  root.dataset.themeQuiet = quietModeEnabled ? "true" : "false";
  root.dataset.font = font.key;
  root.style.colorScheme = isDark ? "dark" : "light";

  const surfaceColor = isUniversalGlass
    ? isDark
      ? hexToRgba(palette.surface, 0.62)
      : isGlass
        ? "rgba(255, 255, 255, 0.70)"
        : hexToRgba(palette.surface, 0.72)
    : palette.surface;
  const surfaceStrong = isUniversalGlass
    ? isDark
      ? hexToRgba(palette.surfaceVariant, 0.72)
      : isGlass
        ? "rgba(255, 255, 255, 0.84)"
        : hexToRgba(palette.surface, 0.84)
    : palette.surface;
  const surfaceSoft = isUniversalGlass
    ? isDark
      ? hexToRgba(palette.surfaceVariant, 0.50)
      : hexToRgba(palette.surfaceVariant, 0.64)
    : isDark
      ? palette.surfaceVariant
      : hexToRgba(palette.primaryContainer, 0.45);
  const isSpiderVerse = preset.key === "spider_verse_red";
  const isSymbiote = preset.key === "symbiote_black";
  const borderColor = isUniversalGlass
    ? isDark
      ? "rgba(255, 255, 255, 0.14)"
      : "rgba(255, 255, 255, 0.82)"
    : isSymbiote
      ? "rgba(232, 237, 242, 0.24)"
      : isSpiderVerse
        ? "rgba(230, 36, 41, 0.34)"
        : hexToRgba(palette.outline, isDark ? 0.55 : 0.45);
  const borderStrong = isUniversalGlass
    ? isDark
      ? hexToRgba(palette.primary, 0.48)
      : hexToRgba(palette.primary, 0.34)
    : isSymbiote
      ? "rgba(232, 237, 242, 0.46)"
      : isSpiderVerse
        ? "rgba(230, 36, 41, 0.68)"
        : preset.key === "fallout_vault3" || preset.key === "pokedex_trainer"
          ? palette.outline
          : hexToRgba(palette.primary, isDark ? 0.7 : 0.45);
  const cardShadow = isUniversalGlass
    ? isDark
      ? "0 12px 32px rgba(4, 3, 12, 0.44), inset 0 1px 0 rgba(255, 255, 255, 0.16)"
      : "0 10px 30px rgba(30, 41, 59, 0.08), inset 0 1px 0 rgba(255, 255, 255, 0.92)"
    : isSymbiote
      ? "0 10px 26px rgba(0, 0, 0, 0.72), inset 0 1px 0 rgba(232, 237, 242, 0.08)"
      : isSpiderVerse
        ? "0 10px 28px rgba(0, 0, 0, 0.58), 0 0 0 1px rgba(47, 111, 228, 0.18)"
        : isDark
          ? preset.key === "fallout_vault3"
            ? `0 0 18px ${hexToRgba(palette.primary, 0.16)}`
            : "0 10px 28px rgba(0, 0, 0, 0.45)"
          : `0 6px 20px ${hexToRgba(palette.onSurface, 0.08)}`;
  const glowShadow = preset.key === "fallout_vault3"
    ? `0 0 14px ${hexToRgba(palette.primary, 0.35)}`
    : isSpiderVerse
      ? "0 0 18px rgba(230, 36, 41, 0.28)"
      : isSymbiote
        ? "0 0 14px rgba(232, 237, 242, 0.14)"
        : isDark
          ? `0 0 22px ${hexToRgba(palette.primary, 0.20)}`
          : "none";

  const onBgMain = palette.onBackground;
  const bubbleBg = isUniversalGlass
    ? isDark
      ? hexToRgba(palette.surfaceVariant, 0.74)
      : hexToRgba(palette.surface, 0.80)
    : palette.primaryContainer;
  const bubbleFg = isUniversalGlass ? palette.onSurface : palette.onPrimaryContainer;
  const bubbleBorder = isUniversalGlass
    ? isDark
      ? "rgba(255, 255, 255, 0.14)"
      : "rgba(255, 255, 255, 0.84)"
    : hexToRgba(palette.primary, isDark ? 0.45 : 0.28);

  const vars = {
    // Material 3 tokens (exact Android scheme)
    "--md-primary": palette.primary,
    "--md-on-primary": palette.onPrimary,
    "--md-primary-container": palette.primaryContainer,
    "--md-on-primary-container": palette.onPrimaryContainer,
    "--md-secondary": palette.secondary,
    "--md-on-secondary": palette.onSecondary,
    "--md-secondary-container": palette.secondaryContainer,
    "--md-on-secondary-container": palette.onSecondaryContainer,
    "--md-tertiary": palette.tertiary,
    "--md-on-tertiary": palette.onTertiary,
    "--md-tertiary-container": palette.tertiaryContainer,
    "--md-on-tertiary-container": palette.onTertiaryContainer,
    "--md-background": palette.background,
    "--md-on-background": palette.onBackground,
    "--md-surface": palette.surface,
    "--md-on-surface": palette.onSurface,
    "--md-surface-variant": palette.surfaceVariant,
    "--md-on-surface-variant": palette.onSurfaceVariant,
    "--md-outline": palette.outline,

    // Semantic aliases consumed by styles.css, tema.css, dibujo.js, mascota.js, call.js
    "--primary": palette.primary,
    "--on-primary": palette.onPrimary,
    "--primary-container": palette.primaryContainer,
    "--on-primary-container": palette.onPrimaryContainer,
    "--secondary": palette.secondary,
    "--on-secondary": palette.onSecondary,
    "--secondary-container": palette.secondaryContainer,
    "--on-secondary-container": palette.onSecondaryContainer,
    "--tertiary": palette.tertiary,
    "--tertiary-container": palette.tertiaryContainer,
    "--on-tertiary-container": palette.onTertiaryContainer,
    "--outline": palette.outline,

    "--bg-deep": palette.background,
    "--bg-mid": isGlass ? "#ECE6FB" : palette.background,
    "--bg-glow": hexToRgba(palette.primary, isDark ? 0.18 : 0.12),
    "--surface": surfaceColor,
    "--surface-strong": surfaceStrong,
    "--surface-soft": surfaceSoft,
    "--surface-variant": isUniversalGlass
      ? isDark ? hexToRgba(palette.surfaceVariant, 0.56) : hexToRgba(palette.surfaceVariant, 0.68)
      : palette.surfaceVariant,
    "--border": borderColor,
    "--border-subtle": isUniversalGlass
      ? isDark ? "rgba(255, 255, 255, 0.09)" : "rgba(255, 255, 255, 0.60)"
      : hexToRgba(palette.outline, isDark ? 0.34 : 0.28),
    "--border-strong": borderStrong,

    "--text-main": palette.onSurface,
    "--text-on-bg": onBgMain,
    "--text-muted": palette.onSurfaceVariant,
    "--text-dim": hexToRgba(palette.onSurfaceVariant, 0.8),

    "--gold": isDark ? palette.tertiary : palette.primary,
    "--gold-soft": isDark ? palette.tertiary : palette.primary,
    "--crimson": palette.primary,
    "--rose": palette.secondary,
    "--emerald": isDark ? palette.secondary : "#167A5B",
    "--ice": palette.tertiary,
    "--snow": palette.onSurface,

    "--chat-bubble-bg": bubbleBg,
    "--chat-bubble-fg": bubbleFg,
    "--chat-bubble-border": bubbleBorder,
    "--dock-bg": isUniversalGlass
      ? isDark ? hexToRgba(palette.surfaceVariant, 0.72) : "rgba(255, 255, 255, 0.82)"
      : palette.primaryContainer,
    "--dock-fg": isUniversalGlass ? palette.onSurface : palette.onPrimaryContainer,
    "--dock-border": borderColor,
    "--dock-shadow": isDark
      ? "0 8px 24px rgba(0, 0, 0, 0.45)"
      : `0 8px 22px ${hexToRgba(palette.onSurface, 0.10)}`,

    // Bottom navigation dock tokens (transparent edge-to-edge scrim + high-contrast active pill)
    "--bnav-bg": isDark
      ? `linear-gradient(to top, ${hexToRgba(palette.background, 0.68)}, transparent)`
      : `linear-gradient(to top, ${hexToRgba(palette.background, 0.56)}, transparent)`,
    "--bnav-border": "transparent",
    "--bnav-active-bg": preset.key === "fallout_vault3"
      ? palette.primary
      : isSpiderVerse
        ? "rgba(230, 36, 41, 0.34)"
        : isSymbiote
          ? "#1B1D26"
          : preset.key === "pokedex_trainer"
            ? hexToRgba(palette.primary, 0.28)
            : isGlass
              ? hexToRgba(palette.primaryContainer, 0.86)
              : hexToRgba(palette.primaryContainer, isDark ? 0.88 : 0.90),
    "--bnav-active-fg": preset.key === "fallout_vault3"
      ? palette.onPrimary
      : isSpiderVerse
        ? "#F8F4F5"
        : isSymbiote
          ? "#F5F7FA"
          : preset.key === "pokedex_trainer"
            ? palette.secondary
            : isDark
              ? palette.onPrimaryContainer
              : palette.primary,
    "--bnav-active-border": preset.key === "fallout_vault3"
      ? palette.primary
      : isSpiderVerse
        ? "rgba(230, 36, 41, 0.72)"
        : isSymbiote
          ? "rgba(232, 237, 242, 0.44)"
          : preset.key === "pokedex_trainer"
            ? hexToRgba(palette.secondary, 0.90)
            : hexToRgba(palette.primary, isDark ? 0.45 : 0.30),
    "--bnav-inactive-fg": preset.key === "fallout_vault3"
      ? hexToRgba(palette.primary, 0.88)
      : isSpiderVerse
        ? "#CCB9BF"
        : isSymbiote
          ? "#A4AEB9"
          : preset.key === "pokedex_trainer"
            ? "#D0E0F5"
            : hexToRgba(palette.onBackground, isDark ? 0.88 : 0.78),

    "--radius-sm": `${shapes.sm}px`,
    "--radius-md": `${shapes.md}px`,
    "--radius-lg": `${shapes.lg}px`,
    "--shadow-card": cardShadow,
    "--shadow-glow": glowShadow,

    "--font-display": typography.display,
    "--font-body": typography.body,
    "--font-label": typography.label,
    "--font-sans": typography.body,
    "--font-mono": '"JetBrainsMono", ui-monospace, monospace',
    "--letter-body": typography.letterBody,
    "--letter-display": typography.letterDisplay
  };

  for (const [k, v] of Object.entries(vars)) {
    root.style.setProperty(k, v);
  }

  // Update browser / iOS status bar theme-color dynamically
  const metaTheme = document.querySelector('meta[name="theme-color"]');
  if (metaTheme) metaTheme.setAttribute("content", isGlass ? "#E3EDFC" : palette.background);
  const metaApple = document.querySelector('meta[name="apple-mobile-web-app-status-bar-style"]');
  if (metaApple) metaApple.setAttribute("content", isDark ? "black-translucent" : "default");

  try {
    window.dispatchEvent(new CustomEvent("amor-theme-change", { detail: resolved }));
  } catch {
    // ignore
  }

  return resolved;
}
