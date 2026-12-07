package com.example.amordiario.ui.theme

import androidx.compose.material3.Typography
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import com.example.amordiario.R
import com.example.amordiario.data.AmorThemePreset
import com.example.amordiario.data.AppFontPreset
import com.example.amordiario.data.ThemeCategory

val PlayfairDisplayFamily = FontFamily(
    Font(R.font.playfair_display, FontWeight.Normal),
    Font(R.font.playfair_display, FontWeight.Bold)
)

val PlusJakartaSansFamily = FontFamily(
    Font(R.font.plus_jakarta_sans, FontWeight.Normal),
    Font(R.font.plus_jakarta_sans, FontWeight.Medium),
    Font(R.font.plus_jakarta_sans, FontWeight.SemiBold),
    Font(R.font.plus_jakarta_sans, FontWeight.Bold)
)

val InterFamily = FontFamily(
    Font(R.font.inter, FontWeight.Normal),
    Font(R.font.inter, FontWeight.Medium),
    Font(R.font.inter, FontWeight.SemiBold),
    Font(R.font.inter, FontWeight.Bold)
)

val JetBrainsMonoFamily = FontFamily(
    Font(R.font.jetbrains_mono, FontWeight.Normal),
    Font(R.font.jetbrains_mono, FontWeight.Medium),
    Font(R.font.jetbrains_mono, FontWeight.SemiBold),
    Font(R.font.jetbrains_mono, FontWeight.Bold)
)

val LazenbyComputerFamily = FontFamily(
    Font(R.font.lazenby_computer, FontWeight.Normal),
    Font(R.font.lazenby_computer, FontWeight.Medium),
    Font(R.font.lazenby_computer, FontWeight.SemiBold),
    Font(R.font.lazenby_computer, FontWeight.Bold)
)

val MillenniaFamily = FontFamily(
    Font(R.font.millennia, FontWeight.Normal),
    Font(R.font.millennia, FontWeight.Medium),
    Font(R.font.millennia, FontWeight.SemiBold),
    Font(R.font.millennia, FontWeight.Bold)
)

val PixeloidFamily = FontFamily(
    Font(R.font.pixeloid, FontWeight.Normal),
    Font(R.font.pixeloid, FontWeight.Medium),
    Font(R.font.pixeloid, FontWeight.SemiBold),
    Font(R.font.pixeloid, FontWeight.Bold)
)

val ZigFamily = FontFamily(
    Font(R.font.zig, FontWeight.Normal),
    Font(R.font.zig, FontWeight.Medium),
    Font(R.font.zig, FontWeight.SemiBold),
    Font(R.font.zig, FontWeight.Bold)
)

val HandmadeAlphabetFamily = FontFamily(
    Font(R.font.handmade_alphabet, FontWeight.Normal),
    Font(R.font.handmade_alphabet, FontWeight.Medium),
    Font(R.font.handmade_alphabet, FontWeight.SemiBold),
    Font(R.font.handmade_alphabet, FontWeight.Bold)
)

val SimonettaFamily = FontFamily(
    Font(R.font.simonetta, FontWeight.Normal),
    Font(R.font.simonetta, FontWeight.Medium),
    Font(R.font.simonetta, FontWeight.SemiBold),
    Font(R.font.simonetta, FontWeight.Bold)
)

val RomanticaFamily = FontFamily(
    Font(R.font.romantica, FontWeight.Normal),
    Font(R.font.romantica, FontWeight.Medium),
    Font(R.font.romantica, FontWeight.SemiBold),
    Font(R.font.romantica, FontWeight.Bold)
)

fun fontFamilyForPreset(
    fontPreset: AppFontPreset,
    fallback: FontFamily = PlusJakartaSansFamily
): FontFamily = when (fontPreset) {
    AppFontPreset.THEME_DEFAULT -> fallback
    AppFontPreset.LAZENBY_COMPUTER -> LazenbyComputerFamily
    AppFontPreset.MILLENNIA -> MillenniaFamily
    AppFontPreset.PIXELOID -> PixeloidFamily
    AppFontPreset.ZIG -> ZigFamily
    AppFontPreset.HANDMADE_ALPHABET -> HandmadeAlphabetFamily
    AppFontPreset.SIMONETTA -> SimonettaFamily
    AppFontPreset.ROMANTICA -> RomanticaFamily
}

private fun buildTypography(
    displayFont: FontFamily,
    bodyFont: FontFamily,
    displaySizeBoostSp: Float = 0f,
    bodySizeOffsetSp: Float = 0f,
    displayTrackingOffset: Float = 0f,
    bodyTrackingOffset: Float = 0f
): Typography = Typography(
    displayLarge = TextStyle(
        fontFamily = displayFont,
        fontWeight = FontWeight.Bold,
        fontSize = (44f + displaySizeBoostSp).sp,
        lineHeight = (50f + displaySizeBoostSp).sp,
        letterSpacing = (-0.5f + displayTrackingOffset).sp
    ),
    displayMedium = TextStyle(
        fontFamily = displayFont,
        fontWeight = FontWeight.Bold,
        fontSize = (36f + displaySizeBoostSp).sp,
        lineHeight = (42f + displaySizeBoostSp).sp,
        letterSpacing = (-0.3f + displayTrackingOffset).sp
    ),
    displaySmall = TextStyle(
        fontFamily = displayFont,
        fontWeight = FontWeight.Bold,
        fontSize = (30f + displaySizeBoostSp * 0.6f).sp,
        lineHeight = (36f + displaySizeBoostSp * 0.6f).sp,
        letterSpacing = (-0.25f + displayTrackingOffset).sp
    ),
    headlineLarge = TextStyle(
        fontFamily = displayFont,
        fontWeight = FontWeight.Bold,
        fontSize = (28f + displaySizeBoostSp * 0.5f).sp,
        lineHeight = (34f + displaySizeBoostSp * 0.5f).sp,
        letterSpacing = (-0.15f + displayTrackingOffset).sp
    ),
    headlineMedium = TextStyle(
        fontFamily = displayFont,
        fontWeight = FontWeight.Bold,
        fontSize = (24f + displaySizeBoostSp * 0.4f).sp,
        lineHeight = (30f + displaySizeBoostSp * 0.4f).sp,
        letterSpacing = (-0.1f + displayTrackingOffset).sp
    ),
    headlineSmall = TextStyle(
        fontFamily = displayFont,
        fontWeight = FontWeight.Bold,
        fontSize = (20f + displaySizeBoostSp * 0.25f).sp,
        lineHeight = (26f + displaySizeBoostSp * 0.25f).sp,
        letterSpacing = displayTrackingOffset.sp
    ),
    titleLarge = TextStyle(
        fontFamily = bodyFont,
        fontWeight = FontWeight.Bold,
        fontSize = (19f + bodySizeOffsetSp).sp,
        lineHeight = (25f + bodySizeOffsetSp).sp,
        letterSpacing = bodyTrackingOffset.sp
    ),
    titleMedium = TextStyle(
        fontFamily = bodyFont,
        fontWeight = FontWeight.SemiBold,
        fontSize = (16f + bodySizeOffsetSp).sp,
        lineHeight = (22f + bodySizeOffsetSp).sp,
        letterSpacing = bodyTrackingOffset.sp
    ),
    titleSmall = TextStyle(
        fontFamily = bodyFont,
        fontWeight = FontWeight.SemiBold,
        fontSize = (14f + bodySizeOffsetSp).sp,
        lineHeight = (20f + bodySizeOffsetSp).sp,
        letterSpacing = bodyTrackingOffset.sp
    ),
    bodyLarge = TextStyle(
        fontFamily = bodyFont,
        fontWeight = FontWeight.Normal,
        fontSize = (16f + bodySizeOffsetSp).sp,
        lineHeight = (24f + bodySizeOffsetSp).sp,
        letterSpacing = bodyTrackingOffset.sp
    ),
    bodyMedium = TextStyle(
        fontFamily = bodyFont,
        fontWeight = FontWeight.Normal,
        fontSize = (14f + bodySizeOffsetSp).sp,
        lineHeight = (20f + bodySizeOffsetSp).sp,
        letterSpacing = bodyTrackingOffset.sp
    ),
    bodySmall = TextStyle(
        fontFamily = bodyFont,
        fontWeight = FontWeight.Normal,
        fontSize = (12f + bodySizeOffsetSp * 0.5f).sp,
        lineHeight = (17f + bodySizeOffsetSp * 0.5f).sp,
        letterSpacing = bodyTrackingOffset.sp
    ),
    labelLarge = TextStyle(
        fontFamily = bodyFont,
        fontWeight = FontWeight.SemiBold,
        fontSize = (14f + bodySizeOffsetSp * 0.5f).sp,
        lineHeight = (19f + bodySizeOffsetSp * 0.5f).sp,
        letterSpacing = (0.1f + bodyTrackingOffset).sp
    ),
    labelMedium = TextStyle(
        fontFamily = bodyFont,
        fontWeight = FontWeight.SemiBold,
        fontSize = (12f + bodySizeOffsetSp * 0.4f).sp,
        lineHeight = (16f + bodySizeOffsetSp * 0.4f).sp,
        letterSpacing = (0.2f + bodyTrackingOffset).sp
    ),
    labelSmall = TextStyle(
        fontFamily = bodyFont,
        fontWeight = FontWeight.Medium,
        fontSize = (11f + bodySizeOffsetSp * 0.4f).sp,
        lineHeight = (14f + bodySizeOffsetSp * 0.4f).sp,
        letterSpacing = (0.25f + bodyTrackingOffset).sp
    )
)

// Tema Base / Pareja y estilos cálidos: editorial limpio y balanceado
val CoreCleanSansTypography = buildTypography(
    displayFont = PlusJakartaSansFamily,
    bodyFont = PlusJakartaSansFamily,
    displaySizeBoostSp = 2f,
    bodySizeOffsetSp = 0.5f,
    displayTrackingOffset = -0.35f
)

// Temas editoriales clásicos (Cartas Vintage / Champán Dorado)
val EditorialRomanticTypography = buildTypography(
    displayFont = PlayfairDisplayFamily,
    bodyFont = PlusJakartaSansFamily
)

// Liquid Glass (estilo iPhone): cristal limpio, trazos compactos y aire moderno
val LiquidGlassTypography = buildTypography(
    displayFont = InterFamily,
    bodyFont = InterFamily,
    displaySizeBoostSp = 1f,
    displayTrackingOffset = -0.65f,
    bodyTrackingOffset = -0.22f
)

// Pip-Boy / Terminal Fósforo: tipografía monoespaciada marcada en toda la app (sin personaje)
val PipBoyTerminalTypography = buildTypography(
    displayFont = JetBrainsMonoFamily,
    bodyFont = JetBrainsMonoFamily,
    displaySizeBoostSp = -4f,
    bodySizeOffsetSp = -1f,
    displayTrackingOffset = 1.15f,
    bodyTrackingOffset = 0.72f
)

// Gaming HUD themes
val GamingHudTypography = buildTypography(
    displayFont = InterFamily,
    bodyFont = PlusJakartaSansFamily
)

val AmorDiarioTypography = CoreCleanSansTypography

fun typographyForPreset(preset: AmorThemePreset): Typography =
    typographyFor(preset, AppFontPreset.THEME_DEFAULT)

fun typographyFor(
    themePreset: AmorThemePreset,
    fontPreset: AppFontPreset = AppFontPreset.THEME_DEFAULT
): Typography {
    if (fontPreset == AppFontPreset.THEME_DEFAULT) {
        return when (themePreset) {
            AmorThemePreset.LIQUID_GLASS -> LiquidGlassTypography
            AmorThemePreset.FALLOUT_VAULT3 -> PipBoyTerminalTypography
            AmorThemePreset.CHAMPAGNE_WEDDING,
            AmorThemePreset.VINTAGE_LETTERS -> EditorialRomanticTypography
            else -> if (themePreset.category == ThemeCategory.GAMING) GamingHudTypography else CoreCleanSansTypography
        }
    }

    val chosenFamily = fontFamilyForPreset(fontPreset)
    return when (fontPreset) {
        AppFontPreset.LAZENBY_COMPUTER -> buildTypography(
            displayFont = chosenFamily,
            bodyFont = chosenFamily,
            displaySizeBoostSp = -2f,
            bodySizeOffsetSp = -0.5f,
            displayTrackingOffset = 0.65f,
            bodyTrackingOffset = 0.35f
        )
        AppFontPreset.MILLENNIA -> buildTypography(
            displayFont = chosenFamily,
            bodyFont = chosenFamily,
            displaySizeBoostSp = -1f,
            bodySizeOffsetSp = 0f,
            displayTrackingOffset = 0.55f,
            bodyTrackingOffset = 0.25f
        )
        AppFontPreset.PIXELOID -> buildTypography(
            displayFont = chosenFamily,
            bodyFont = chosenFamily,
            displaySizeBoostSp = -4f,
            bodySizeOffsetSp = -1f,
            displayTrackingOffset = 0.45f,
            bodyTrackingOffset = 0.3f
        )
        AppFontPreset.ZIG -> buildTypography(
            displayFont = chosenFamily,
            bodyFont = chosenFamily,
            displaySizeBoostSp = -6f,
            bodySizeOffsetSp = -2f,
            displayTrackingOffset = 0.55f,
            bodyTrackingOffset = 0.35f
        )
        AppFontPreset.HANDMADE_ALPHABET -> buildTypography(
            displayFont = chosenFamily,
            bodyFont = chosenFamily,
            displaySizeBoostSp = 2f,
            bodySizeOffsetSp = 0.5f,
            displayTrackingOffset = 0.15f
        )
        AppFontPreset.SIMONETTA -> buildTypography(
            displayFont = chosenFamily,
            bodyFont = chosenFamily,
            displaySizeBoostSp = 2f,
            bodySizeOffsetSp = 0.5f
        )
        AppFontPreset.ROMANTICA -> buildTypography(
            displayFont = chosenFamily,
            bodyFont = chosenFamily,
            displaySizeBoostSp = 4f,
            bodySizeOffsetSp = 1.5f
        )
        AppFontPreset.THEME_DEFAULT -> CoreCleanSansTypography
    }
}
