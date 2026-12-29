package com.example.amordiario.ui.theme

import androidx.compose.material3.Typography
import androidx.compose.ui.text.ExperimentalTextApi
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.DeviceFontFamilyName
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import com.example.amordiario.R
import com.example.amordiario.data.AmorThemePreset
import com.example.amordiario.data.AppFontPreset
import com.example.amordiario.data.ThemeCategory

@OptIn(ExperimentalTextApi::class)
val MultilingualFallbackSans = FontFamily(
    Font(R.font.plus_jakarta_sans, FontWeight.Normal),
    Font(R.font.plus_jakarta_sans, FontWeight.Medium),
    Font(R.font.plus_jakarta_sans, FontWeight.SemiBold),
    Font(R.font.plus_jakarta_sans, FontWeight.Bold),
    Font(DeviceFontFamilyName("sans-serif"), FontWeight.Normal),
    Font(DeviceFontFamilyName("sans-serif"), FontWeight.Medium),
    Font(DeviceFontFamilyName("sans-serif"), FontWeight.SemiBold),
    Font(DeviceFontFamilyName("sans-serif"), FontWeight.Bold)
)

@OptIn(ExperimentalTextApi::class)
val MidnightLettersFontFamily = FontFamily(
    Font(R.font.midnight_letters, FontWeight.Normal),
    Font(R.font.midnight_letters, FontWeight.Medium),
    Font(R.font.midnight_letters, FontWeight.SemiBold),
    Font(R.font.midnight_letters, FontWeight.Bold),
    Font(R.font.midnight_letters_italic, FontWeight.Normal, FontStyle.Italic),
    Font(R.font.midnight_letters_italic, FontWeight.Bold, FontStyle.Italic),
    Font(R.font.plus_jakarta_sans, FontWeight.Normal),
    Font(R.font.plus_jakarta_sans, FontWeight.Bold),
    Font(DeviceFontFamilyName("sans-serif"), FontWeight.Normal),
    Font(DeviceFontFamilyName("sans-serif"), FontWeight.Bold)
)

@OptIn(ExperimentalTextApi::class)
val SnasmFontFamily = FontFamily(
    Font(R.font.snasm, FontWeight.Normal),
    Font(R.font.snasm, FontWeight.Medium),
    Font(R.font.snasm, FontWeight.SemiBold),
    Font(R.font.snasm, FontWeight.Bold),
    Font(R.font.snasm_italic, FontWeight.Normal, FontStyle.Italic),
    Font(R.font.snasm_italic, FontWeight.Bold, FontStyle.Italic),
    Font(R.font.plus_jakarta_sans, FontWeight.Normal),
    Font(R.font.plus_jakarta_sans, FontWeight.SemiBold),
    Font(DeviceFontFamilyName("sans-serif"), FontWeight.Normal),
    Font(DeviceFontFamilyName("sans-serif"), FontWeight.SemiBold)
)

// Semantic typography role aliases — clean modern sans for Cristal Moderno (Glass)
val AmorDisplayLetterFont: FontFamily = MultilingualFallbackSans
val AmorMetaSnasmFont: FontFamily = MultilingualFallbackSans
val AmorReadableBodyFont: FontFamily = MultilingualFallbackSans

@OptIn(ExperimentalTextApi::class)
val PlayfairDisplayFamily = FontFamily(
    Font(R.font.playfair_display, FontWeight.Normal),
    Font(R.font.playfair_display, FontWeight.Bold),
    Font(DeviceFontFamilyName("sans-serif"), FontWeight.Normal),
    Font(DeviceFontFamilyName("sans-serif"), FontWeight.Bold)
)

val PlusJakartaSansFamily = MultilingualFallbackSans

@OptIn(ExperimentalTextApi::class)
val InterFamily = FontFamily(
    Font(R.font.inter, FontWeight.Normal),
    Font(R.font.inter, FontWeight.Medium),
    Font(R.font.inter, FontWeight.SemiBold),
    Font(R.font.inter, FontWeight.Bold),
    Font(DeviceFontFamilyName("sans-serif"), FontWeight.Normal),
    Font(DeviceFontFamilyName("sans-serif"), FontWeight.Bold)
)

@OptIn(ExperimentalTextApi::class)
val JetBrainsMonoFamily = FontFamily(
    Font(R.font.jetbrains_mono, FontWeight.Normal),
    Font(R.font.jetbrains_mono, FontWeight.Medium),
    Font(R.font.jetbrains_mono, FontWeight.SemiBold),
    Font(R.font.jetbrains_mono, FontWeight.Bold),
    Font(DeviceFontFamilyName("sans-serif"), FontWeight.Normal),
    Font(DeviceFontFamilyName("sans-serif"), FontWeight.Bold)
)

@OptIn(ExperimentalTextApi::class)
val LazenbyComputerFamily = FontFamily(
    Font(R.font.lazenby_computer, FontWeight.Normal),
    Font(R.font.lazenby_computer, FontWeight.Medium),
    Font(R.font.lazenby_computer, FontWeight.SemiBold),
    Font(R.font.lazenby_computer, FontWeight.Bold),
    Font(DeviceFontFamilyName("sans-serif"), FontWeight.Normal),
    Font(DeviceFontFamilyName("sans-serif"), FontWeight.Bold)
)

@OptIn(ExperimentalTextApi::class)
val MillenniaFamily = FontFamily(
    Font(R.font.millennia, FontWeight.Normal),
    Font(R.font.millennia, FontWeight.Medium),
    Font(R.font.millennia, FontWeight.SemiBold),
    Font(R.font.millennia, FontWeight.Bold),
    Font(DeviceFontFamilyName("sans-serif"), FontWeight.Normal),
    Font(DeviceFontFamilyName("sans-serif"), FontWeight.Bold)
)

@OptIn(ExperimentalTextApi::class)
val PixeloidFamily = FontFamily(
    Font(R.font.pixeloid, FontWeight.Normal),
    Font(R.font.pixeloid, FontWeight.Medium),
    Font(R.font.pixeloid, FontWeight.SemiBold),
    Font(R.font.pixeloid, FontWeight.Bold),
    Font(DeviceFontFamilyName("sans-serif"), FontWeight.Normal),
    Font(DeviceFontFamilyName("sans-serif"), FontWeight.Bold)
)

@OptIn(ExperimentalTextApi::class)
val ZigFamily = FontFamily(
    Font(R.font.zig, FontWeight.Normal),
    Font(R.font.zig, FontWeight.Medium),
    Font(R.font.zig, FontWeight.SemiBold),
    Font(R.font.zig, FontWeight.Bold),
    Font(DeviceFontFamilyName("sans-serif"), FontWeight.Normal),
    Font(DeviceFontFamilyName("sans-serif"), FontWeight.Bold)
)

@OptIn(ExperimentalTextApi::class)
val HandmadeAlphabetFamily = FontFamily(
    Font(R.font.handmade_alphabet, FontWeight.Normal),
    Font(R.font.handmade_alphabet, FontWeight.Medium),
    Font(R.font.handmade_alphabet, FontWeight.SemiBold),
    Font(R.font.handmade_alphabet, FontWeight.Bold),
    Font(DeviceFontFamilyName("sans-serif"), FontWeight.Normal),
    Font(DeviceFontFamilyName("sans-serif"), FontWeight.Bold)
)

@OptIn(ExperimentalTextApi::class)
val SimonettaFamily = FontFamily(
    Font(R.font.simonetta, FontWeight.Normal),
    Font(R.font.simonetta, FontWeight.Medium),
    Font(R.font.simonetta, FontWeight.SemiBold),
    Font(R.font.simonetta, FontWeight.Bold),
    Font(DeviceFontFamilyName("sans-serif"), FontWeight.Normal),
    Font(DeviceFontFamilyName("sans-serif"), FontWeight.Bold)
)

@OptIn(ExperimentalTextApi::class)
val RomanticaFamily = FontFamily(
    Font(R.font.romantica, FontWeight.Normal),
    Font(R.font.romantica, FontWeight.Medium),
    Font(R.font.romantica, FontWeight.SemiBold),
    Font(R.font.romantica, FontWeight.Bold),
    Font(DeviceFontFamilyName("sans-serif"), FontWeight.Normal),
    Font(DeviceFontFamilyName("sans-serif"), FontWeight.Bold)
)

fun fontFamilyForPreset(
    fontPreset: AppFontPreset,
    fallback: FontFamily = MultilingualFallbackSans
): FontFamily = when (fontPreset) {
    AppFontPreset.THEME_DEFAULT -> fallback
    AppFontPreset.MIDNIGHT_LETTERS -> MidnightLettersFontFamily
    AppFontPreset.SNASM -> SnasmFontFamily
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
    labelFont: FontFamily = SnasmFontFamily,
    titleFont: FontFamily = bodyFont,
    displaySizeBoostSp: Float = 0f,
    bodySizeOffsetSp: Float = 0f,
    labelSizeOffsetSp: Float = 0f,
    displayTrackingOffset: Float = 0f,
    bodyTrackingOffset: Float = 0f,
    labelTrackingOffset: Float = 0.15f
): Typography = Typography(
    displayLarge = TextStyle(
        fontFamily = displayFont,
        fontWeight = FontWeight.Bold,
        fontSize = (42f + displaySizeBoostSp).sp,
        lineHeight = (48f + displaySizeBoostSp).sp,
        letterSpacing = (-0.2f + displayTrackingOffset).sp
    ),
    displayMedium = TextStyle(
        fontFamily = displayFont,
        fontWeight = FontWeight.Bold,
        fontSize = (34f + displaySizeBoostSp).sp,
        lineHeight = (40f + displaySizeBoostSp).sp,
        letterSpacing = (-0.1f + displayTrackingOffset).sp
    ),
    displaySmall = TextStyle(
        fontFamily = displayFont,
        fontWeight = FontWeight.Bold,
        fontSize = (29f + displaySizeBoostSp * 0.6f).sp,
        lineHeight = (35f + displaySizeBoostSp * 0.6f).sp,
        letterSpacing = (-0.05f + displayTrackingOffset).sp
    ),
    headlineLarge = TextStyle(
        fontFamily = displayFont,
        fontWeight = FontWeight.Bold,
        fontSize = (27f + displaySizeBoostSp * 0.5f).sp,
        lineHeight = (33f + displaySizeBoostSp * 0.5f).sp,
        letterSpacing = displayTrackingOffset.sp
    ),
    headlineMedium = TextStyle(
        fontFamily = displayFont,
        fontWeight = FontWeight.Bold,
        fontSize = (23f + displaySizeBoostSp * 0.4f).sp,
        lineHeight = (29f + displaySizeBoostSp * 0.4f).sp,
        letterSpacing = displayTrackingOffset.sp
    ),
    headlineSmall = TextStyle(
        fontFamily = displayFont,
        fontWeight = FontWeight.Bold,
        fontSize = (20f + displaySizeBoostSp * 0.25f).sp,
        lineHeight = (26f + displaySizeBoostSp * 0.25f).sp,
        letterSpacing = displayTrackingOffset.sp
    ),
    titleLarge = TextStyle(
        fontFamily = titleFont,
        fontWeight = FontWeight.Bold,
        fontSize = (19f + bodySizeOffsetSp).sp,
        lineHeight = (25f + bodySizeOffsetSp).sp,
        letterSpacing = bodyTrackingOffset.sp
    ),
    titleMedium = TextStyle(
        fontFamily = titleFont,
        fontWeight = FontWeight.SemiBold,
        fontSize = (16f + bodySizeOffsetSp).sp,
        lineHeight = (22f + bodySizeOffsetSp).sp,
        letterSpacing = bodyTrackingOffset.sp
    ),
    titleSmall = TextStyle(
        fontFamily = titleFont,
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
        lineHeight = (21f + bodySizeOffsetSp).sp,
        letterSpacing = bodyTrackingOffset.sp
    ),
    bodySmall = TextStyle(
        fontFamily = bodyFont,
        fontWeight = FontWeight.Normal,
        fontSize = (12.5f + bodySizeOffsetSp * 0.5f).sp,
        lineHeight = (18f + bodySizeOffsetSp * 0.5f).sp,
        letterSpacing = bodyTrackingOffset.sp
    ),
    labelLarge = TextStyle(
        fontFamily = labelFont,
        fontWeight = FontWeight.SemiBold,
        fontSize = (13f + labelSizeOffsetSp).sp,
        lineHeight = (18f + labelSizeOffsetSp).sp,
        letterSpacing = (0.15f + labelTrackingOffset).sp
    ),
    labelMedium = TextStyle(
        fontFamily = labelFont,
        fontWeight = FontWeight.SemiBold,
        fontSize = (11.5f + labelSizeOffsetSp * 0.8f).sp,
        lineHeight = (15.5f + labelSizeOffsetSp * 0.8f).sp,
        letterSpacing = (0.20f + labelTrackingOffset).sp
    ),
    labelSmall = TextStyle(
        fontFamily = labelFont,
        fontWeight = FontWeight.Medium,
        fontSize = (10.5f + labelSizeOffsetSp * 0.7f).sp,
        lineHeight = (14f + labelSizeOffsetSp * 0.7f).sp,
        letterSpacing = (0.25f + labelTrackingOffset).sp
    )
)

// Cristal Moderno (Glass) — tipografía moderna limpia con Plus Jakarta Sans + fallback multilingüe
val CoreCleanSansTypography = buildTypography(
    displayFont = MultilingualFallbackSans,
    bodyFont = MultilingualFallbackSans,
    labelFont = MultilingualFallbackSans,
    displaySizeBoostSp = -2f,
    bodySizeOffsetSp = 0f,
    labelSizeOffsetSp = 0f,
    displayTrackingOffset = -0.3f,
    bodyTrackingOffset = -0.1f,
    labelTrackingOffset = 0.05f
)

// Temas editoriales clásicos (Cartas Vintage / Champán Dorado)
val EditorialRomanticTypography = buildTypography(
    displayFont = MidnightLettersFontFamily,
    bodyFont = MultilingualFallbackSans,
    labelFont = MultilingualFallbackSans,
    displaySizeBoostSp = 1.5f,
    displayTrackingOffset = 0.1f,
    labelTrackingOffset = 0.08f
)

// Liquid Glass (estilo iOS): cristal limpio, trazos compactos y aire moderno
val LiquidGlassTypography = buildTypography(
    displayFont = MultilingualFallbackSans,
    bodyFont = MultilingualFallbackSans,
    labelFont = MultilingualFallbackSans,
    displaySizeBoostSp = -2f,
    bodySizeOffsetSp = 0f,
    labelSizeOffsetSp = 0f,
    displayTrackingOffset = -0.35f,
    bodyTrackingOffset = -0.12f,
    labelTrackingOffset = 0.05f
)

// Pip-Boy / Terminal Fósforo: tipografía monoespaciada marcada en toda la app (sin personaje)
val PipBoyTerminalTypography = buildTypography(
    displayFont = JetBrainsMonoFamily,
    bodyFont = JetBrainsMonoFamily,
    labelFont = JetBrainsMonoFamily,
    displaySizeBoostSp = -4f,
    bodySizeOffsetSp = -1f,
    labelSizeOffsetSp = -0.5f,
    displayTrackingOffset = 1.15f,
    bodyTrackingOffset = 0.72f,
    labelTrackingOffset = 0.55f
)

// Pokédex Visor HUD: Midnight Letters + Snasm + Multilingual Sans fallback
val PokedexHudTypography = buildTypography(
    displayFont = MidnightLettersFontFamily,
    bodyFont = MultilingualFallbackSans,
    labelFont = SnasmFontFamily,
    displaySizeBoostSp = 1.5f,
    bodySizeOffsetSp = 0.2f,
    displayTrackingOffset = 0.25f,
    labelTrackingOffset = 0.28f
)

// Gaming HUD themes
val GamingHudTypography = buildTypography(
    displayFont = MidnightLettersFontFamily,
    bodyFont = MultilingualFallbackSans,
    labelFont = SnasmFontFamily,
    displaySizeBoostSp = 1f,
    labelTrackingOffset = 0.2f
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
            AmorThemePreset.POKEDEX_TRAINER -> PokedexHudTypography
            AmorThemePreset.CHAMPAGNE_WEDDING,
            AmorThemePreset.VINTAGE_LETTERS -> EditorialRomanticTypography
            else -> if (themePreset.category == ThemeCategory.GAMING) GamingHudTypography else CoreCleanSansTypography
        }
    }

    val chosenFamily = fontFamilyForPreset(fontPreset)
    return when (fontPreset) {
        AppFontPreset.MIDNIGHT_LETTERS -> buildTypography(
            displayFont = MidnightLettersFontFamily,
            bodyFont = MultilingualFallbackSans,
            labelFont = SnasmFontFamily,
            titleFont = MidnightLettersFontFamily,
            displaySizeBoostSp = 2.5f,
            bodySizeOffsetSp = 0.25f,
            displayTrackingOffset = 0.15f,
            labelTrackingOffset = 0.2f
        )
        AppFontPreset.SNASM -> buildTypography(
            displayFont = SnasmFontFamily,
            bodyFont = MultilingualFallbackSans,
            labelFont = SnasmFontFamily,
            titleFont = SnasmFontFamily,
            displaySizeBoostSp = -3f,
            bodySizeOffsetSp = 0f,
            labelSizeOffsetSp = 0f,
            displayTrackingOffset = 0.35f,
            labelTrackingOffset = 0.25f
        )
        AppFontPreset.LAZENBY_COMPUTER -> buildTypography(
            displayFont = chosenFamily,
            bodyFont = chosenFamily,
            labelFont = chosenFamily,
            displaySizeBoostSp = -2f,
            bodySizeOffsetSp = -0.5f,
            displayTrackingOffset = 0.65f,
            bodyTrackingOffset = 0.35f
        )
        AppFontPreset.MILLENNIA -> buildTypography(
            displayFont = chosenFamily,
            bodyFont = chosenFamily,
            labelFont = chosenFamily,
            displaySizeBoostSp = -1f,
            bodySizeOffsetSp = 0f,
            displayTrackingOffset = 0.55f,
            bodyTrackingOffset = 0.25f
        )
        AppFontPreset.PIXELOID -> buildTypography(
            displayFont = chosenFamily,
            bodyFont = chosenFamily,
            labelFont = chosenFamily,
            displaySizeBoostSp = -4f,
            bodySizeOffsetSp = -1f,
            displayTrackingOffset = 0.45f,
            bodyTrackingOffset = 0.3f
        )
        AppFontPreset.ZIG -> buildTypography(
            displayFont = chosenFamily,
            bodyFont = chosenFamily,
            labelFont = chosenFamily,
            displaySizeBoostSp = -6f,
            bodySizeOffsetSp = -2f,
            displayTrackingOffset = 0.55f,
            bodyTrackingOffset = 0.35f
        )
        AppFontPreset.HANDMADE_ALPHABET -> buildTypography(
            displayFont = chosenFamily,
            bodyFont = chosenFamily,
            labelFont = chosenFamily,
            displaySizeBoostSp = 2f,
            bodySizeOffsetSp = 0.5f,
            displayTrackingOffset = 0.15f
        )
        AppFontPreset.SIMONETTA -> buildTypography(
            displayFont = chosenFamily,
            bodyFont = chosenFamily,
            labelFont = chosenFamily,
            displaySizeBoostSp = 2f,
            bodySizeOffsetSp = 0.5f
        )
        AppFontPreset.ROMANTICA -> buildTypography(
            displayFont = chosenFamily,
            bodyFont = chosenFamily,
            labelFont = chosenFamily,
            displaySizeBoostSp = 4f,
            bodySizeOffsetSp = 1.5f
        )
        AppFontPreset.THEME_DEFAULT -> CoreCleanSansTypography
    }
}
