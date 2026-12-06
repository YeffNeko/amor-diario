package com.example.amordiario.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp
import com.example.amordiario.data.AmorThemePreset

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

fun colorSchemeForPreset(preset: AmorThemePreset): ColorScheme = when (preset) {
    AmorThemePreset.ROSE_CLASSIC -> RoseLightColorScheme
    AmorThemePreset.STARRY_NIGHT -> StarryDarkColorScheme
    AmorThemePreset.LAVENDER -> LavenderColorScheme
    AmorThemePreset.SUNSET -> SunsetColorScheme
    AmorThemePreset.MINT -> MintColorScheme
}

val AmorDiarioShapes = Shapes(
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(20.dp),
    large = RoundedCornerShape(28.dp)
)

@Composable
fun AmorDiarioTheme(
    themePreset: AmorThemePreset = AmorThemePreset.ROSE_CLASSIC,
    darkTheme: Boolean = themePreset.isDark,
    content: @Composable () -> Unit
) {
    val activePreset = if (darkTheme && themePreset == AmorThemePreset.ROSE_CLASSIC) {
        AmorThemePreset.STARRY_NIGHT
    } else {
        themePreset
    }
    MaterialTheme(
        colorScheme = colorSchemeForPreset(activePreset),
        typography = AmorDiarioTypography,
        shapes = AmorDiarioShapes,
        content = content
    )
}
