package com.example.amordiario.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.example.amordiario.data.AmorThemePreset
import com.example.amordiario.data.AppFontPreset
import com.example.amordiario.data.ColorAccentPreset
import com.example.amordiario.ui.components.LocalAmorThemePreset

private val RoseLightColorScheme = lightColorScheme(
    primary = RosePrimaryLight,
    onPrimary = OnRoseLight,
    primaryContainer = RoseContainerLight,
    onPrimaryContainer = OnRoseContainerLight,
    secondary = CoralSecondaryLight,
    onSecondary = OnCoralLight,
    secondaryContainer = CoralContainerLight,
    onSecondaryContainer = OnCoralContainerLight,
    tertiary = GoldTertiaryLight,
    onTertiary = OnGoldLight,
    tertiaryContainer = GoldContainerLight,
    onTertiaryContainer = OnGoldContainerLight,
    background = SurfaceLight,
    onBackground = OnSurfaceLight,
    surface = SurfaceLight,
    onSurface = OnSurfaceLight,
    surfaceVariant = SurfaceVariantLight,
    onSurfaceVariant = OnSurfaceVariantLight,
    outline = OutlineLight
)

private val StarryDarkColorScheme = darkColorScheme(
    primary = RosePrimaryDark,
    onPrimary = OnRoseDark,
    primaryContainer = RoseContainerDark,
    onPrimaryContainer = OnRoseContainerDark,
    secondary = CoralSecondaryDark,
    onSecondary = OnCoralDark,
    secondaryContainer = CoralContainerDark,
    onSecondaryContainer = OnCoralContainerDark,
    tertiary = GoldTertiaryDark,
    onTertiary = OnGoldDark,
    tertiaryContainer = GoldContainerDark,
    onTertiaryContainer = OnGoldContainerDark,
    background = SurfaceDark,
    onBackground = OnSurfaceDark,
    surface = SurfaceDark,
    onSurface = OnSurfaceDark,
    surfaceVariant = SurfaceVariantDark,
    onSurfaceVariant = OnSurfaceVariantDark,
    outline = OutlineDark
)

private val LavenderColorScheme = lightColorScheme(
    primary = LavenderPrimary,
    onPrimary = LavenderOnPrimary,
    primaryContainer = LavenderPrimaryContainer,
    onPrimaryContainer = LavenderOnPrimaryContainer,
    secondary = LavenderSecondary,
    onSecondary = LavenderOnPrimary,
    secondaryContainer = LavenderSecondaryContainer,
    onSecondaryContainer = LavenderOnSecondaryContainer,
    tertiary = LavenderTertiary,
    onTertiary = LavenderOnPrimary,
    tertiaryContainer = LavenderTertiaryContainer,
    onTertiaryContainer = LavenderOnTertiaryContainer,
    background = LavenderSurface,
    onBackground = LavenderOnSurface,
    surface = LavenderSurface,
    onSurface = LavenderOnSurface,
    surfaceVariant = LavenderSurfaceVariant,
    onSurfaceVariant = LavenderOnSurfaceVariant,
    outline = LavenderOutline
)

private val SunsetColorScheme = lightColorScheme(
    primary = SunsetPrimary,
    onPrimary = SunsetOnPrimary,
    primaryContainer = SunsetPrimaryContainer,
    onPrimaryContainer = SunsetOnPrimaryContainer,
    secondary = SunsetSecondary,
    onSecondary = SunsetOnPrimary,
    secondaryContainer = SunsetSecondaryContainer,
    onSecondaryContainer = SunsetOnSecondaryContainer,
    tertiary = SunsetTertiary,
    onTertiary = SunsetOnPrimary,
    tertiaryContainer = SunsetTertiaryContainer,
    onTertiaryContainer = SunsetOnTertiaryContainer,
    background = SunsetSurface,
    onBackground = SunsetOnSurface,
    surface = SunsetSurface,
    onSurface = SunsetOnSurface,
    surfaceVariant = SunsetSurfaceVariant,
    onSurfaceVariant = SunsetOnSurfaceVariant,
    outline = SunsetOutline
)

private val MintColorScheme = lightColorScheme(
    primary = MintPrimary,
    onPrimary = MintOnPrimary,
    primaryContainer = MintPrimaryContainer,
    onPrimaryContainer = MintOnPrimaryContainer,
    secondary = MintSecondary,
    onSecondary = MintOnPrimary,
    secondaryContainer = MintSecondaryContainer,
    onSecondaryContainer = MintOnSecondaryContainer,
    tertiary = MintTertiary,
    onTertiary = MintOnPrimary,
    tertiaryContainer = MintTertiaryContainer,
    onTertiaryContainer = MintOnTertiaryContainer,
    background = MintSurface,
    onBackground = MintOnSurface,
    surface = MintSurface,
    onSurface = MintOnSurface,
    surfaceVariant = MintSurfaceVariant,
    onSurfaceVariant = MintOnSurfaceVariant,
    outline = MintOutline
)

// 1) Fallout 3 Inspired (Phosphor Pip Terminal Dark — HUD without character art)
private val FalloutVault3ColorScheme = darkColorScheme(
    primary = Color(0xFF39FF14),
    onPrimary = Color(0xFF021A03),
    primaryContainer = Color(0xFF0E3814),
    onPrimaryContainer = Color(0xFFC5FFBA),
    secondary = Color(0xFF8CFF66),
    onSecondary = Color(0xFF0D2405),
    secondaryContainer = Color(0xFF153314),
    onSecondaryContainer = Color(0xFFD6FFCC),
    tertiary = Color(0xFFFFB000),
    onTertiary = Color(0xFF261800),
    tertiaryContainer = Color(0xFF3D2A00),
    onTertiaryContainer = Color(0xFFFFE099),
    background = Color(0xFF030A05),
    onBackground = Color(0xFFD2FFD0),
    surface = Color(0xFF07130A),
    onSurface = Color(0xFFD2FFD0),
    surfaceVariant = Color(0xFF0F2114),
    onSurfaceVariant = Color(0xFF8AE688),
    outline = Color(0xFF39FF14)
)

// 1b) Pokédex Visor Inspired (Crimson Red, Electric Cyan & High-Contrast Slate HUD)
private val PokedexTrainerColorScheme = darkColorScheme(
    primary = Color(0xFFFF3B4E),
    onPrimary = Color(0xFFFFFFFF),
    primaryContainer = Color(0xFF6B0F1B),
    onPrimaryContainer = Color(0xFFFFDCE0),
    secondary = Color(0xFF00E5FF),
    onSecondary = Color(0xFF00242B),
    secondaryContainer = Color(0xFF004856),
    onSecondaryContainer = Color(0xFFBFF8FF),
    tertiary = Color(0xFFFFD447),
    onTertiary = Color(0xFF332700),
    tertiaryContainer = Color(0xFF524000),
    onTertiaryContainer = Color(0xFFFFF0BA),
    background = Color(0xFF0B0F17),
    onBackground = Color(0xFFF3F7FF),
    surface = Color(0xFF131A26),
    onSurface = Color(0xFFF3F7FF),
    surfaceVariant = Color(0xFF1D273A),
    onSurfaceVariant = Color(0xFFA9C3DE),
    outline = Color(0xFF00C2FF)
)

// 2) Fallout 4 Inspired (Vault Cobalt & Warm Amber Steel)
private val FalloutVault4ColorScheme = darkColorScheme(
    primary = Color(0xFF5DAEFF),
    onPrimary = Color(0xFF002247),
    primaryContainer = Color(0xFF164A88),
    onPrimaryContainer = Color(0xFFD7E9FF),
    secondary = Color(0xFFF6C945),
    onSecondary = Color(0xFF332600),
    secondaryContainer = Color(0xFF4E3D0C),
    onSecondaryContainer = Color(0xFFFFEAA6),
    tertiary = Color(0xFF66DFD8),
    onTertiary = Color(0xFF002B29),
    tertiaryContainer = Color(0xFF124947),
    onTertiaryContainer = Color(0xFFB9F6F2),
    background = Color(0xFF0F1722),
    onBackground = Color(0xFFE5EDF8),
    surface = Color(0xFF141E2D),
    onSurface = Color(0xFFE5EDF8),
    surfaceVariant = Color(0xFF223045),
    onSurfaceVariant = Color(0xFFB4C3D8),
    outline = Color(0xFF6B819E)
)

// 3) Minecraft Inspired (Grass Green, Earth Brown, Diamond Blue)
private val MinecraftCraftColorScheme = lightColorScheme(
    primary = Color(0xFF3B8B2D),
    onPrimary = Color(0xFFFFFFFF),
    primaryContainer = Color(0xFFCDEFC2),
    onPrimaryContainer = Color(0xFF0A2E04),
    secondary = Color(0xFF7B502F),
    onSecondary = Color(0xFFFFFFFF),
    secondaryContainer = Color(0xFFF0D8C3),
    onSecondaryContainer = Color(0xFF301A08),
    tertiary = Color(0xFF008BA3),
    onTertiary = Color(0xFFFFFFFF),
    tertiaryContainer = Color(0xFFBDF1FB),
    onTertiaryContainer = Color(0xFF00252C),
    background = Color(0xFFF3F9EE),
    onBackground = Color(0xFF1B2318),
    surface = Color(0xFFF7FBF3),
    onSurface = Color(0xFF1B2318),
    surfaceVariant = Color(0xFFE0EAD7),
    onSurfaceVariant = Color(0xFF45513E),
    outline = Color(0xFF75826D)
)

// 4) Fortnite Inspired (Vibrant Purple, Electric Turquoise, Neon Fuchsia)
private val FortnitePulseColorScheme = darkColorScheme(
    primary = Color(0xFFB975FF),
    onPrimary = Color(0xFF280054),
    primaryContainer = Color(0xFF56189A),
    onPrimaryContainer = Color(0xFFF0DBFF),
    secondary = Color(0xFF00E5FF),
    onSecondary = Color(0xFF002B33),
    secondaryContainer = Color(0xFF004D5A),
    onSecondaryContainer = Color(0xFFB3F7FF),
    tertiary = Color(0xFFFF4D9E),
    onTertiary = Color(0xFF450020),
    tertiaryContainer = Color(0xFF750B42),
    onTertiaryContainer = Color(0xFFFFD8E7),
    background = Color(0xFF120A26),
    onBackground = Color(0xFFF2EBFF),
    surface = Color(0xFF191033),
    onSurface = Color(0xFFF2EBFF),
    surfaceVariant = Color(0xFF291D4D),
    onSurfaceVariant = Color(0xFFC8BBE8),
    outline = Color(0xFF7F6EA8)
)

// Romantic Couple Additions
private val ChampagneWeddingColorScheme = lightColorScheme(
    primary = Color(0xFF9F7236),
    onPrimary = Color(0xFFFFFFFF),
    primaryContainer = Color(0xFFF7E4C7),
    onPrimaryContainer = Color(0xFF332004),
    secondary = Color(0xFFB35D74),
    onSecondary = Color(0xFFFFFFFF),
    secondaryContainer = Color(0xFFFFDCE5),
    onSecondaryContainer = Color(0xFF3E101E),
    tertiary = Color(0xFF7D6B5D),
    onTertiary = Color(0xFFFFFFFF),
    tertiaryContainer = Color(0xFFEDE2DA),
    onTertiaryContainer = Color(0xFF2B211A),
    background = Color(0xFFFFFBF4),
    onBackground = Color(0xFF241E17),
    surface = Color(0xFFFFFBF6),
    onSurface = Color(0xFF241E17),
    surfaceVariant = Color(0xFFF2E7DA),
    onSurfaceVariant = Color(0xFF52473B),
    outline = Color(0xFF86786A)
)

private val VintageLettersColorScheme = lightColorScheme(
    primary = Color(0xFF8E2941),
    onPrimary = Color(0xFFFFFFFF),
    primaryContainer = Color(0xFFFAD8DF),
    onPrimaryContainer = Color(0xFF3C0615),
    secondary = Color(0xFF7A5638),
    onSecondary = Color(0xFFFFFFFF),
    secondaryContainer = Color(0xFFF2DFCD),
    onSecondaryContainer = Color(0xFF2E1B0B),
    tertiary = Color(0xFF4F6652),
    onTertiary = Color(0xFFFFFFFF),
    tertiaryContainer = Color(0xFFD6E8D8),
    onTertiaryContainer = Color(0xFF112314),
    background = Color(0xFFFCF5EC),
    onBackground = Color(0xFF271D18),
    surface = Color(0xFFFDF8F0),
    onSurface = Color(0xFF271D18),
    surfaceVariant = Color(0xFFEDE0D3),
    onSurfaceVariant = Color(0xFF534439),
    outline = Color(0xFF837163)
)

// Cute Animals Additions
private val PastelKittiesColorScheme = lightColorScheme(
    primary = Color(0xFFE0577E),
    onPrimary = Color(0xFFFFFFFF),
    primaryContainer = Color(0xFFFFDCE5),
    onPrimaryContainer = Color(0xFF3E0017),
    secondary = Color(0xFFD47B46),
    onSecondary = Color(0xFFFFFFFF),
    secondaryContainer = Color(0xFFFFE2CF),
    onSecondaryContainer = Color(0xFF3A1802),
    tertiary = Color(0xFF9C699A),
    onTertiary = Color(0xFFFFFFFF),
    tertiaryContainer = Color(0xFFF5DDF4),
    onTertiaryContainer = Color(0xFF341033),
    background = Color(0xFFFFF7F4),
    onBackground = Color(0xFF251A1C),
    surface = Color(0xFFFFFAF8),
    onSurface = Color(0xFF251A1C),
    surfaceVariant = Color(0xFFF7E2DE),
    onSurfaceVariant = Color(0xFF564245),
    outline = Color(0xFF897074)
)

private val CottonBunniesColorScheme = lightColorScheme(
    primary = Color(0xFF4A72C6),
    onPrimary = Color(0xFFFFFFFF),
    primaryContainer = Color(0xFFD9E5FF),
    onPrimaryContainer = Color(0xFF0A2151),
    secondary = Color(0xFFD85B8E),
    onSecondary = Color(0xFFFFFFFF),
    secondaryContainer = Color(0xFFFFDAE7),
    onSecondaryContainer = Color(0xFF3E0520),
    tertiary = Color(0xFF6B65AD),
    onTertiary = Color(0xFFFFFFFF),
    tertiaryContainer = Color(0xFFE6E3FF),
    onTertiaryContainer = Color(0xFF181447),
    background = Color(0xFFF6F9FF),
    onBackground = Color(0xFF1A1E29),
    surface = Color(0xFFFAFCFF),
    onSurface = Color(0xFF1A1E29),
    surfaceVariant = Color(0xFFE2E8F5),
    onSurfaceVariant = Color(0xFF454C5C),
    outline = Color(0xFF747C8E)
)

private val HoneyBearsColorScheme = lightColorScheme(
    primary = Color(0xFFA65E1E),
    onPrimary = Color(0xFFFFFFFF),
    primaryContainer = Color(0xFFFFDFC0),
    onPrimaryContainer = Color(0xFF361900),
    secondary = Color(0xFF7D5836),
    onSecondary = Color(0xFFFFFFFF),
    secondaryContainer = Color(0xFFF5E0CC),
    onSecondaryContainer = Color(0xFF2E1A07),
    tertiary = Color(0xFFB5495B),
    onTertiary = Color(0xFFFFFFFF),
    tertiaryContainer = Color(0xFFFFD9DF),
    onTertiaryContainer = Color(0xFF3D0613),
    background = Color(0xFFFFF8EE),
    onBackground = Color(0xFF241B12),
    surface = Color(0xFFFFFBF4),
    onSurface = Color(0xFF241B12),
    surfaceVariant = Color(0xFFF2E3D0),
    onSurfaceVariant = Color(0xFF524334),
    outline = Color(0xFF84725F)
)

// Scenic Places Additions
private val BeachSunsetColorScheme = lightColorScheme(
    primary = Color(0xFF008394),
    onPrimary = Color(0xFFFFFFFF),
    primaryContainer = Color(0xFFB8F0F8),
    onPrimaryContainer = Color(0xFF00242A),
    secondary = Color(0xFFD9653B),
    onSecondary = Color(0xFFFFFFFF),
    secondaryContainer = Color(0xFFFFDDD1),
    onSecondaryContainer = Color(0xFF3B1100),
    tertiary = Color(0xFF946E14),
    onTertiary = Color(0xFFFFFFFF),
    tertiaryContainer = Color(0xFFFFE5AE),
    onTertiaryContainer = Color(0xFF2B1E00),
    background = Color(0xFFF3FBFD),
    onBackground = Color(0xFF142024),
    surface = Color(0xFFF7FCFD),
    onSurface = Color(0xFF142024),
    surfaceVariant = Color(0xFFD9ECEF),
    onSurfaceVariant = Color(0xFF3E5054),
    outline = Color(0xFF6B8085)
)

private val AuroraBorealisColorScheme = darkColorScheme(
    primary = Color(0xFF38F2B0),
    onPrimary = Color(0xFF002B1C),
    primaryContainer = Color(0xFF0B523B),
    onPrimaryContainer = Color(0xFFB6FFE2),
    secondary = Color(0xFF7B9DFF),
    onSecondary = Color(0xFF051A52),
    secondaryContainer = Color(0xFF1B3375),
    onSecondaryContainer = Color(0xFFDCE5FF),
    tertiary = Color(0xFFC27DFF),
    onTertiary = Color(0xFF2C0052),
    tertiaryContainer = Color(0xFF4F1D7D),
    onTertiaryContainer = Color(0xFFF1DAFF),
    background = Color(0xFF081421),
    onBackground = Color(0xFFE0F4F5),
    surface = Color(0xFF0E1D2E),
    onSurface = Color(0xFFE0F4F5),
    surfaceVariant = Color(0xFF192E45),
    onSurfaceVariant = Color(0xFFA2C2CF),
    outline = Color(0xFF567D91)
)

private val CherryGardenColorScheme = lightColorScheme(
    primary = Color(0xFFD13A75),
    onPrimary = Color(0xFFFFFFFF),
    primaryContainer = Color(0xFFFFD8E6),
    onPrimaryContainer = Color(0xFF3F001C),
    secondary = Color(0xFF517C5E),
    onSecondary = Color(0xFFFFFFFF),
    secondaryContainer = Color(0xFFD3EEDB),
    onSecondaryContainer = Color(0xFF0E2917),
    tertiary = Color(0xFF8C5A72),
    onTertiary = Color(0xFFFFFFFF),
    tertiaryContainer = Color(0xFFFADCE9),
    onTertiaryContainer = Color(0xFF371124),
    background = Color(0xFFFFF7FA),
    onBackground = Color(0xFF22191D),
    surface = Color(0xFFFFFAFC),
    onSurface = Color(0xFF22191D),
    surfaceVariant = Color(0xFFF4DFE7),
    onSurfaceVariant = Color(0xFF524249),
    outline = Color(0xFF857179)
)

private val MountainCabinColorScheme = darkColorScheme(
    primary = Color(0xFFFF984F),
    onPrimary = Color(0xFF3D1700),
    primaryContainer = Color(0xFF6B320B),
    onPrimaryContainer = Color(0xFFFFDFCB),
    secondary = Color(0xFF7FD19C),
    onSecondary = Color(0xFF032C15),
    secondaryContainer = Color(0xFF184C2C),
    onSecondaryContainer = Color(0xFFC7F6D7),
    tertiary = Color(0xFFF0C46B),
    onTertiary = Color(0xFF332200),
    tertiaryContainer = Color(0xFF573E0B),
    onTertiaryContainer = Color(0xFFFFEAB9),
    background = Color(0xFF14110F),
    onBackground = Color(0xFFF4ECE5),
    surface = Color(0xFF1E1915),
    onSurface = Color(0xFFF4ECE5),
    surfaceVariant = Color(0xFF302821),
    onSurfaceVariant = Color(0xFFD0C2B5),
    outline = Color(0xFF8F7D6E)
)

// Liquid Glass (Translucent Crystal Aqua & Deep Aurora Backdrop)
private val LiquidGlassColorScheme = lightColorScheme(
    primary = Color(0xFF2563EB),
    onPrimary = Color(0xFFFFFFFF),
    primaryContainer = Color(0xFFDCEBFF),
    onPrimaryContainer = Color(0xFF102A5E),
    secondary = Color(0xFF7C3AED),
    onSecondary = Color(0xFFFFFFFF),
    secondaryContainer = Color(0xFFEDE9FE),
    onSecondaryContainer = Color(0xFF2E1065),
    tertiary = Color(0xFFBE185D),
    onTertiary = Color(0xFFFFFFFF),
    tertiaryContainer = Color(0xFFFCE7F3),
    onTertiaryContainer = Color(0xFF500724),
    background = Color(0xFFEAF0FA),
    onBackground = Color(0xFF0F172A),
    surface = Color(0xFFFFFFFF),
    onSurface = Color(0xFF0F172A),
    surfaceVariant = Color(0xFFEFF4FC),
    onSurfaceVariant = Color(0xFF475569),
    outline = Color(0xFF94A3B8)
)

// Spider-Verse Rojo (Especial)
private val SpiderVerseRedColorScheme = darkColorScheme(
    primary = Color(0xFFE62429),
    onPrimary = Color(0xFFF8F4F5),
    primaryContainer = Color(0xFF8E1126),
    onPrimaryContainer = Color(0xFFF8F4F5),
    secondary = Color(0xFF2F6FE4),
    onSecondary = Color(0xFFF8F4F5),
    secondaryContainer = Color(0xFF15284D),
    onSecondaryContainer = Color(0xFFDCE8FF),
    tertiary = Color(0xFF4F8BFF),
    onTertiary = Color(0xFF061633),
    tertiaryContainer = Color(0xFF19243A),
    onTertiaryContainer = Color(0xFFE6EEFF),
    background = Color(0xFF12060A),
    onBackground = Color(0xFFF8F4F5),
    surface = Color(0xFF1E131B),
    onSurface = Color(0xFFF8F4F5),
    surfaceVariant = Color(0xFF1E131B),
    onSurfaceVariant = Color(0xFFB8A3AA),
    outline = Color(0xFF5E3947)
)

// Symbiote Negro (Especial — Alto contraste OLED)
private val SymbioteBlackColorScheme = darkColorScheme(
    primary = Color(0xFFE8EDF2),
    onPrimary = Color(0xFF090A0E),
    primaryContainer = Color(0xFF15151B),
    onPrimaryContainer = Color(0xFFF5F7FA),
    secondary = Color(0xFF8B95A1),
    onSecondary = Color(0xFF0B0D11),
    secondaryContainer = Color(0xFF1A1C24),
    onSecondaryContainer = Color(0xFFE4E9EE),
    tertiary = Color(0xFFCBD4DF),
    onTertiary = Color(0xFF0A0C10),
    tertiaryContainer = Color(0xFF181A22),
    onTertiaryContainer = Color(0xFFF0F4F8),
    background = Color(0xFF050507),
    onBackground = Color(0xFFF5F7FA),
    surface = Color(0xFF101016),
    onSurface = Color(0xFFF5F7FA),
    surfaceVariant = Color(0xFF0E0E13),
    onSurfaceVariant = Color(0xFF8D96A0),
    outline = Color(0xFF404854)
)

// Noche de Lluvia
private val RainyNightColorScheme = darkColorScheme(
    primary = Color(0xFF4FD1C5),
    onPrimary = Color(0xFF042220),
    primaryContainer = Color(0xFF163042),
    onPrimaryContainer = Color(0xFFE6F4F8),
    secondary = Color(0xFF63B3ED),
    onSecondary = Color(0xFF061E33),
    secondaryContainer = Color(0xFF162B40),
    onSecondaryContainer = Color(0xFFD9EEFF),
    tertiary = Color(0xFF81E6D9),
    onTertiary = Color(0xFF062624),
    tertiaryContainer = Color(0xFF123035),
    onTertiaryContainer = Color(0xFFD5F9F5),
    background = Color(0xFF0B1018),
    onBackground = Color(0xFFEDF2F7),
    surface = Color(0xFF141C27),
    onSurface = Color(0xFFEDF2F7),
    surfaceVariant = Color(0xFF141C27),
    onSurfaceVariant = Color(0xFF9FB0C4),
    outline = Color(0xFF35475E)
)

// Atardecer Cálido
private val WarmSunsetDarkColorScheme = darkColorScheme(
    primary = Color(0xFFE07A5F),
    onPrimary = Color(0xFF280C05),
    primaryContainer = Color(0xFF3B1E17),
    onPrimaryContainer = Color(0xFFFBF0EC),
    secondary = Color(0xFFF2CC8F),
    onSecondary = Color(0xFF2C1E05),
    secondaryContainer = Color(0xFF3A2918),
    onSecondaryContainer = Color(0xFFFFEBD0),
    tertiary = Color(0xFFD98A73),
    onTertiary = Color(0xFF2A0F08),
    tertiaryContainer = Color(0xFF321E1A),
    onTertiaryContainer = Color(0xFFF8E5DF),
    background = Color(0xFF120E0D),
    onBackground = Color(0xFFF7EFEC),
    surface = Color(0xFF1F1715),
    onSurface = Color(0xFFF7EFEC),
    surfaceVariant = Color(0xFF1F1715),
    onSurfaceVariant = Color(0xFFBBA39C),
    outline = Color(0xFF57423C)
)

// Bosque Nocturno
private val NightForestColorScheme = darkColorScheme(
    primary = Color(0xFF52B788),
    onPrimary = Color(0xFF052116),
    primaryContainer = Color(0xFF19382C),
    onPrimaryContainer = Color(0xFFE6F6EE),
    secondary = Color(0xFF74C69D),
    onSecondary = Color(0xFF082417),
    secondaryContainer = Color(0xFF173327),
    onSecondaryContainer = Color(0xFFD6F2E4),
    tertiary = Color(0xFF95D5B2),
    onTertiary = Color(0xFF0A2418),
    tertiaryContainer = Color(0xFF162D23),
    onTertiaryContainer = Color(0xFFDCF6E8),
    background = Color(0xFF0A120F),
    onBackground = Color(0xFFECF4F0),
    surface = Color(0xFF13201B),
    onSurface = Color(0xFFECF4F0),
    surfaceVariant = Color(0xFF13201B),
    onSurfaceVariant = Color(0xFF9AB5A8),
    outline = Color(0xFF2F4A3E)
)

fun colorSchemeForPreset(preset: AmorThemePreset): ColorScheme = when (preset) {
    AmorThemePreset.SPIDER_VERSE_RED -> SpiderVerseRedColorScheme
    AmorThemePreset.SYMBIOTE_BLACK -> SymbioteBlackColorScheme
    AmorThemePreset.ROSE_CLASSIC -> RoseLightColorScheme
    AmorThemePreset.STARRY_NIGHT -> StarryDarkColorScheme
    AmorThemePreset.LAVENDER -> LavenderColorScheme
    AmorThemePreset.SUNSET -> SunsetColorScheme
    AmorThemePreset.MINT -> MintColorScheme
    AmorThemePreset.FALLOUT_VAULT3 -> FalloutVault3ColorScheme
    AmorThemePreset.POKEDEX_TRAINER -> PokedexTrainerColorScheme
    AmorThemePreset.FALLOUT_VAULT4 -> FalloutVault4ColorScheme
    AmorThemePreset.MINECRAFT_CRAFT -> MinecraftCraftColorScheme
    AmorThemePreset.FORTNITE_PULSE -> FortnitePulseColorScheme
    AmorThemePreset.CHAMPAGNE_WEDDING -> ChampagneWeddingColorScheme
    AmorThemePreset.VINTAGE_LETTERS -> VintageLettersColorScheme
    AmorThemePreset.PASTEL_KITTIES -> PastelKittiesColorScheme
    AmorThemePreset.COTTON_BUNNIES -> CottonBunniesColorScheme
    AmorThemePreset.HONEY_BEARS -> HoneyBearsColorScheme
    AmorThemePreset.BEACH_SUNSET -> BeachSunsetColorScheme
    AmorThemePreset.AURORA_BOREALIS -> AuroraBorealisColorScheme
    AmorThemePreset.CHERRY_GARDEN -> CherryGardenColorScheme
    AmorThemePreset.MOUNTAIN_CABIN -> MountainCabinColorScheme
    AmorThemePreset.LIQUID_GLASS -> LiquidGlassColorScheme
    AmorThemePreset.RAINY_NIGHT -> RainyNightColorScheme
    AmorThemePreset.WARM_SUNSET_DARK -> WarmSunsetDarkColorScheme
    AmorThemePreset.NIGHT_FOREST -> NightForestColorScheme
}

fun applyAccentAndQuietMode(
    base: ColorScheme,
    isDark: Boolean,
    accent: ColorAccentPreset,
    quietMode: Boolean
): ColorScheme {
    val withAccent = when (accent) {
        ColorAccentPreset.THEME_DEFAULT -> base
        ColorAccentPreset.WARM_ROSE -> if (isDark) {
            base.copy(
                primary = Color(0xFFAD245E),
                onPrimary = Color(0xFFFFECF2),
                primaryContainer = Color(0xFF7A1236),
                onPrimaryContainer = Color(0xFFFFD9E2),
                secondary = Color(0xFFE293AA),
                secondaryContainer = Color(0xFF5A1D2C),
                onSecondaryContainer = Color(0xFFFFDCE6),
                outline = Color(0xFF9C6978)
            )
        } else {
            base.copy(
                primary = Color(0xFFE11D48),
                onPrimary = Color.White,
                primaryContainer = Color(0xFFFFE4EA),
                onPrimaryContainer = Color(0xFF4C0519),
                secondary = Color(0xFFBE4B65),
                secondaryContainer = Color(0xFFFCEBF0),
                onSecondaryContainer = Color(0xFF3E0A17),
                outline = Color(0xFFD49BA8)
            )
        }
        ColorAccentPreset.LAVENDER -> if (isDark) {
            base.copy(
                primary = Color(0xFFD0A8FF),
                onPrimary = Color(0xFF320066),
                primaryContainer = Color(0xFF4F2487),
                onPrimaryContainer = Color(0xFFEFDBFF),
                secondary = Color(0xFFF2B3DC),
                secondaryContainer = Color(0xFF632B51),
                onSecondaryContainer = Color(0xFFFFD8EE),
                outline = Color(0xFF9C84BD)
            )
        } else {
            base.copy(
                primary = Color(0xFF7B43B8),
                onPrimary = Color.White,
                primaryContainer = Color(0xFFEFDBFF),
                onPrimaryContainer = Color(0xFF2A0054),
                secondary = Color(0xFF8F497B),
                secondaryContainer = Color(0xFFFFD8EE),
                onSecondaryContainer = Color(0xFF39072E),
                outline = Color(0xFFB199CC)
            )
        }
        ColorAccentPreset.SERENE_BLUE -> if (isDark) {
            base.copy(
                primary = Color(0xFF7DD3FC),
                onPrimary = Color(0xFF002B42),
                primaryContainer = Color(0xFF0A4D73),
                onPrimaryContainer = Color(0xFFD6F1FF),
                secondary = Color(0xFF93C5FD),
                secondaryContainer = Color(0xFF1D3E6E),
                onSecondaryContainer = Color(0xFFDBEAFE),
                outline = Color(0xFF6A94B8)
            )
        } else {
            base.copy(
                primary = Color(0xFF0284C7),
                onPrimary = Color.White,
                primaryContainer = Color(0xFFD6F1FF),
                onPrimaryContainer = Color(0xFF06253E),
                secondary = Color(0xFF3B6FD4),
                secondaryContainer = Color(0xFFDFE9FF),
                onSecondaryContainer = Color(0xFF0A2151),
                outline = Color(0xFF8AB5D4)
            )
        }
        ColorAccentPreset.SUNSET -> if (isDark) {
            base.copy(
                primary = Color(0xFFFFAD87),
                onPrimary = Color(0xFF4F1800),
                primaryContainer = Color(0xFF782C0B),
                onPrimaryContainer = Color(0xFFFFDAD2),
                secondary = Color(0xFFFFCE78),
                secondaryContainer = Color(0xFF5E4108),
                onSecondaryContainer = Color(0xFFFFE8BE),
                outline = Color(0xFFB38672)
            )
        } else {
            base.copy(
                primary = Color(0xFFC84B31),
                onPrimary = Color.White,
                primaryContainer = Color(0xFFFFDAD2),
                onPrimaryContainer = Color(0xFF3D0900),
                secondary = Color(0xFF9B4B6B),
                secondaryContainer = Color(0xFFFFD9E6),
                onSecondaryContainer = Color(0xFF3E0922),
                outline = Color(0xFFCCA399)
            )
        }
        ColorAccentPreset.NIGHT_TRANQUIL -> darkColorScheme(
            primary = Color(0xFF8FA8FF),
            onPrimary = Color(0xFF0F1D4A),
            primaryContainer = Color(0xFF233261),
            onPrimaryContainer = Color(0xFFDDE5FF),
            secondary = Color(0xFF85C7C0),
            onSecondary = Color(0xFF062D2A),
            secondaryContainer = Color(0xFF1A423F),
            onSecondaryContainer = Color(0xFFC8F0EC),
            tertiary = Color(0xFFD4B5FF),
            onTertiary = Color(0xFF2B144A),
            tertiaryContainer = Color(0xFF402863),
            onTertiaryContainer = Color(0xFFEFDBFF),
            background = Color(0xFF0E131F),
            onBackground = Color(0xFFE6EAF5),
            surface = Color(0xFF151C2C),
            onSurface = Color(0xFFE6EAF5),
            surfaceVariant = Color(0xFF20293D),
            onSurfaceVariant = Color(0xFFB0BACF),
            outline = Color(0xFF5D6B8A)
        )
    }

    if (!quietMode) return withAccent
    val quietIsDark = isDark || accent == ColorAccentPreset.NIGHT_TRANQUIL
    return if (quietIsDark) {
        withAccent.copy(
            background = Color(0xFF0F141E),
            surface = Color(0xFF171E2B),
            surfaceVariant = Color(0xFF212A3A),
            onBackground = Color(0xFFE4E9F2),
            onSurface = Color(0xFFE4E9F2),
            onSurfaceVariant = Color(0xFFAAB4C7),
            outline = Color(0xFF56637A)
        )
    } else {
        withAccent.copy(
            background = Color(0xFFF3F4F7),
            surface = Color(0xFFF8F9FB),
            surfaceVariant = Color(0xFFE7E9F0),
            onBackground = Color(0xFF1E2430),
            onSurface = Color(0xFF1E2430),
            onSurfaceVariant = Color(0xFF515A6B),
            outline = Color(0xFF9CA5B8)
        )
    }
}

val AmorDiarioShapes = Shapes(
    small = RoundedCornerShape(16.dp),
    medium = RoundedCornerShape(22.dp),
    large = RoundedCornerShape(26.dp)
)

private val PipBoyShapes = Shapes(
    small = RoundedCornerShape(2.dp),
    medium = RoundedCornerShape(3.dp),
    large = RoundedCornerShape(4.dp)
)

private val PokedexShapes = Shapes(
    small = RoundedCornerShape(8.dp),
    medium = RoundedCornerShape(12.dp),
    large = RoundedCornerShape(16.dp)
)

private val BlockCraftShapes = Shapes(
    small = RoundedCornerShape(6.dp),
    medium = RoundedCornerShape(10.dp),
    large = RoundedCornerShape(14.dp)
)

private val LiquidGlassShapes = Shapes(
    small = RoundedCornerShape(18.dp),
    medium = RoundedCornerShape(24.dp),
    large = RoundedCornerShape(28.dp)
)

fun shapesForPreset(preset: AmorThemePreset): Shapes = when (preset) {
    AmorThemePreset.FALLOUT_VAULT3 -> PipBoyShapes
    AmorThemePreset.POKEDEX_TRAINER -> PokedexShapes
    AmorThemePreset.MINECRAFT_CRAFT -> BlockCraftShapes
    AmorThemePreset.LIQUID_GLASS -> LiquidGlassShapes
    else -> AmorDiarioShapes
}

@Composable
fun AmorDiarioTheme(
    themePreset: AmorThemePreset = AmorThemePreset.ROSE_CLASSIC,
    fontPreset: AppFontPreset = AppFontPreset.THEME_DEFAULT,
    colorAccent: ColorAccentPreset = ColorAccentPreset.THEME_DEFAULT,
    quietMode: Boolean = false,
    darkTheme: Boolean = themePreset.isDark,
    content: @Composable () -> Unit
) {
    val activePreset = if (darkTheme && themePreset == AmorThemePreset.ROSE_CLASSIC) {
        AmorThemePreset.STARRY_NIGHT
    } else {
        themePreset
    }
    val baseScheme = colorSchemeForPreset(activePreset)
    val effectiveScheme = applyAccentAndQuietMode(
        base = baseScheme,
        isDark = activePreset.isDark,
        accent = colorAccent,
        quietMode = quietMode
    )
    CompositionLocalProvider(LocalAmorThemePreset provides activePreset) {
        MaterialTheme(
            colorScheme = effectiveScheme,
            typography = typographyFor(activePreset, fontPreset),
            shapes = shapesForPreset(activePreset),
            content = content
        )
    }
}
