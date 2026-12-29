package com.example.amordiario.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ChatBubble
import androidx.compose.material.icons.filled.Explore
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Park
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.SportsEsports
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.amordiario.R
import com.example.amordiario.data.AmorThemePreset
import com.example.amordiario.data.BondMode
import com.example.amordiario.data.NavCapsuleAccentPreset
import com.example.amordiario.data.NavCapsuleConfig
import com.example.amordiario.data.NavCapsuleStyle
import com.example.amordiario.ui.theme.AmorMetaSnasmFont
import com.example.amordiario.ui.theme.AmorReadableBodyFont

/**
 * Canonical navigation destinations for Amor Diario 9.2 (Android).
 */
enum class NavDestination(val routeId: String, val icon: ImageVector) {
    HOME("home", Icons.Default.Home),
    DISTANCE("distance", Icons.Default.Explore),
    CHAT("chat", Icons.Default.ChatBubble),
    TREE("tree", Icons.Default.Park),
    GAMES("games", Icons.Default.SportsEsports),
    OUR_LOVE("our_love", Icons.Default.Favorite),
    SETTINGS("settings", Icons.Default.Settings);

    fun fallbackSpanishLabel(bondMode: BondMode): String = when (this) {
        HOME -> "Inicio"
        DISTANCE -> "Mapa"
        CHAT -> "Chat"
        TREE -> "Árbol"
        GAMES -> "Juegos"
        OUR_LOVE -> if (bondMode == BondMode.FRIENDS) "Amigos" else "Pareja"
        SETTINGS -> "Ajustes"
    }

    fun pipBoyLabel(bondMode: BondMode): String = when (this) {
        HOME -> "INI"
        DISTANCE -> "MAP"
        CHAT -> "MSG"
        TREE -> "Árb"
        GAMES -> "JUE"
        OUR_LOVE -> if (bondMode == BondMode.FRIENDS) "AMI" else "VNC"
        SETTINGS -> "CFG"
    }

    @Composable
    fun displayLabel(bondMode: BondMode): String = when (this) {
        HOME -> stringResource(R.string.nav_home)
        DISTANCE -> stringResource(R.string.nav_map)
        CHAT -> stringResource(R.string.nav_chat)
        TREE -> stringResource(R.string.nav_christmas_tree)
        GAMES -> stringResource(R.string.nav_games)
        OUR_LOVE -> stringResource(
            if (bondMode == BondMode.FRIENDS) R.string.nav_friends else R.string.nav_couple
        )
        SETTINGS -> stringResource(R.string.nav_settings)
    }
}

/**
 * Pure navigation rules shared between Compose UI and JVM unit tests.
 */
object AmorNavPolicy {
    fun visibleDestinations(showTree: Boolean): List<NavDestination> =
        NavDestination.entries.filter { it != NavDestination.TREE || showTree }

    fun visibleDestinations(showTree: Boolean, config: NavCapsuleConfig): List<NavDestination> {
        val allowed = visibleDestinations(showTree)
        val allowedIds = allowed.map { it.routeId }.toSet()
        val chosenIds = config.normalizedVisibleRoutes(allowedIds)
        val filtered = allowed.filter { it.routeId in chosenIds }
        return if (filtered.isEmpty()) allowed else filtered
    }

    fun fromIntentTarget(target: String?): NavDestination? = when (target?.trim()?.lowercase()) {
        "home", "inicio" -> NavDestination.HOME
        "distance", "map", "mapa" -> NavDestination.DISTANCE
        "chat", "mensajes" -> NavDestination.CHAT
        "tree", "arbol", "árbol" -> NavDestination.TREE
        "games", "sounds", "sonidos", "juegos" -> NavDestination.GAMES
        "our_love", "pareja", "amigos" -> NavDestination.OUR_LOVE
        "settings", "ajustes" -> NavDestination.SETTINGS
        else -> null
    }

    fun shouldUseScrollableCapsule(
        availableWidthDp: Float,
        itemCount: Int,
        fontScale: Float,
        showLabels: Boolean = true
    ): Boolean {
        if (itemCount <= 0) return false
        val minSlotDp = if (showLabels) 48f else 42f
        if (showLabels && fontScale > 1.18f) return true
        return (availableWidthDp / itemCount) < minSlotDp
    }

    fun shouldShowCoupleConnectPrompt(status: CoupleLinkUiStatus): Boolean =
        status == CoupleLinkUiStatus.UNLINKED

    fun shouldHideSyncPlaceholder(status: CoupleLinkUiStatus): Boolean =
        status == CoupleLinkUiStatus.CONNECTED
}

/**
 * Tactile 3D floating capsule bottom navigation bar for Amor Diario 9.2.
 * Features elevated drop shadow, bottom bevel lip, illuminated top rim,
 * bouncy spring selection pill, and non-truncated crisp labels.
 */
@Composable
fun AmorNavCapsule3D(
    destinations: List<NavDestination>,
    currentTab: NavDestination?,
    bondMode: BondMode,
    isDarkTheme: Boolean,
    isGlassTheme: Boolean,
    isPipBoyTheme: Boolean,
    isPokedexTheme: Boolean = false,
    config: NavCapsuleConfig = NavCapsuleConfig(),
    applyNavigationBarsPadding: Boolean = true,
    onSelectTab: (NavDestination) -> Unit,
    modifier: Modifier = Modifier
) {
    val currentPreset = LocalAmorThemePreset.current
    val isSpiderVerse = currentPreset == AmorThemePreset.SPIDER_VERSE_RED
    val isSymbiote = currentPreset == AmorThemePreset.SYMBIOTE_BLACK
    val style = config.style
    val isFlatGlass = style == NavCapsuleStyle.FLAT_GLASS
    val isCompact = style == NavCapsuleStyle.COMPACT
    val accentOverride = config.accentPreset.colorArgb?.let { Color(it) }
    val activeAccent = accentOverride ?: MaterialTheme.colorScheme.primary

    val capsuleShape: Shape = when {
        isPipBoyTheme -> RoundedCornerShape(8.dp)
        isPokedexTheme -> RoundedCornerShape(if (isCompact) 16.dp else 20.dp)
        isCompact -> RoundedCornerShape(22.dp)
        isFlatGlass -> RoundedCornerShape(26.dp)
        else -> RoundedCornerShape(30.dp)
    }

    val bevelLipColor = when {
        isFlatGlass -> Color.Transparent
        isPipBoyTheme -> activeAccent.copy(alpha = 0.55f)
        isPokedexTheme -> Color(0xFF0A1729).copy(alpha = 0.92f)
        isSpiderVerse -> Color(0xFF0B0306).copy(alpha = 0.92f)
        isSymbiote -> Color(0xFF000000).copy(alpha = 0.95f)
        isDarkTheme -> Color.Black.copy(alpha = if (isCompact) 0.42f else 0.62f)
        else -> lerp(
            activeAccent,
            MaterialTheme.colorScheme.onBackground,
            0.48f
        ).copy(alpha = if (isCompact) 0.14f else 0.22f)
    }

    val surfaceBrush = when {
        isPipBoyTheme -> Brush.verticalGradient(
            listOf(
                MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.96f),
                MaterialTheme.colorScheme.surface.copy(alpha = 0.98f)
            )
        )
        isPokedexTheme -> Brush.verticalGradient(
            listOf(
                Color(0xFF1A2942).copy(alpha = 0.96f),
                Color(0xFF0F1A2C).copy(alpha = 0.98f)
            )
        )
        isSpiderVerse -> Brush.verticalGradient(
            listOf(
                Color(0xFF23111B).copy(alpha = 0.97f),
                Color(0xFF14090F).copy(alpha = 0.98f)
            )
        )
        isSymbiote -> Brush.verticalGradient(
            listOf(
                Color(0xFF121218).copy(alpha = 0.98f),
                Color(0xFF08080B).copy(alpha = 0.99f)
            )
        )
        isFlatGlass -> Brush.verticalGradient(
            listOf(
                if (isDarkTheme) MaterialTheme.colorScheme.surface.copy(alpha = 0.70f)
                else Color.White.copy(alpha = 0.74f),
                if (isDarkTheme) MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.58f)
                else activeAccent.copy(alpha = 0.10f)
            )
        )
        isGlassTheme -> Brush.verticalGradient(
            listOf(
                Color.White.copy(alpha = 0.72f),
                MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.56f)
            )
        )
        isDarkTheme -> Brush.verticalGradient(
            listOf(
                MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.72f),
                MaterialTheme.colorScheme.surface.copy(alpha = 0.80f)
            )
        )
        else -> Brush.verticalGradient(
            listOf(
                Color.White.copy(alpha = 0.82f),
                lerp(Color.White, MaterialTheme.colorScheme.surfaceVariant, 0.35f)
                    .copy(alpha = 0.74f)
            )
        )
    }

    val rimBorder = BorderStroke(
        width = when {
            isSymbiote -> 1.dp
            isFlatGlass -> 1.dp
            else -> 1.4.dp
        },
        brush = Brush.linearGradient(
            colors = when {
                isPipBoyTheme -> listOf(
                    activeAccent.copy(alpha = 0.95f),
                    activeAccent.copy(alpha = 0.42f)
                )
                isPokedexTheme -> listOf(
                    Color(0xFF00E5FF).copy(alpha = 0.85f),
                    Color(0xFFFF3B4E).copy(alpha = 0.55f)
                )
                isSpiderVerse -> listOf(
                    Color(0xFFE62429).copy(alpha = 0.86f),
                    Color(0xFF2F6FE4).copy(alpha = 0.72f)
                )
                isSymbiote -> listOf(
                    Color(0xFFE8EDF2).copy(alpha = 0.42f),
                    Color(0xFF8B95A1).copy(alpha = 0.22f),
                    Color(0xFFE8EDF2).copy(alpha = 0.14f)
                )
                isFlatGlass -> listOf(
                    Color.White.copy(alpha = if (isDarkTheme) 0.28f else 0.88f),
                    activeAccent.copy(alpha = if (isDarkTheme) 0.26f else 0.20f)
                )
                isDarkTheme -> listOf(
                    Color.White.copy(alpha = 0.24f),
                    activeAccent.copy(alpha = 0.28f),
                    Color.White.copy(alpha = 0.08f)
                )
                else -> listOf(
                    Color.White.copy(alpha = 0.96f),
                    activeAccent.copy(alpha = 0.20f),
                    Color.White.copy(alpha = 0.56f)
                )
            }
        )
    )

    val topGlowBrush = Brush.horizontalGradient(
        colors = when {
            isFlatGlass -> listOf(Color.Transparent, Color.Transparent)
            isPipBoyTheme -> listOf(
                Color.Transparent,
                activeAccent.copy(alpha = 0.85f),
                Color.Transparent
            )
            isPokedexTheme -> listOf(
                Color.Transparent,
                Color(0xFF00E5FF).copy(alpha = 0.9f),
                Color.Transparent
            )
            isSpiderVerse -> listOf(
                Color.Transparent,
                Color(0xFFE62429).copy(alpha = 0.85f),
                Color(0xFF2F6FE4).copy(alpha = 0.82f),
                Color.Transparent
            )
            isSymbiote -> listOf(
                Color.Transparent,
                Color(0xFFE8EDF2).copy(alpha = 0.58f),
                Color.Transparent
            )
            else -> listOf(
                Color.Transparent,
                Color.White.copy(alpha = if (isDarkTheme) 0.28f else 0.92f),
                Color.Transparent
            )
        }
    )

    val shadowColor = when {
        isFlatGlass -> Color.Black.copy(alpha = if (isDarkTheme) 0.28f else 0.08f)
        isPokedexTheme -> Color(0xFF00E5FF).copy(alpha = 0.28f)
        isSpiderVerse -> Color(0xFFE62429).copy(alpha = 0.24f)
        isSymbiote -> Color.Black.copy(alpha = 0.85f)
        isPipBoyTheme -> activeAccent.copy(alpha = 0.30f)
        isDarkTheme -> Color.Black.copy(alpha = 0.65f)
        else -> activeAccent.copy(alpha = 0.26f)
    }

    val shadowElevation = when {
        isFlatGlass -> if (isDarkTheme) 4.dp else 3.dp
        isCompact -> if (isDarkTheme) 10.dp else 8.dp
        else -> if (isDarkTheme) 18.dp else 14.dp
    }

    val fontScale = LocalDensity.current.fontScale
    val outerModifier = modifier
        .fillMaxWidth()
        .then(if (applyNavigationBarsPadding) Modifier.navigationBarsPadding() else Modifier)
        .padding(
            horizontal = if (isCompact) 12.dp else 8.dp,
            vertical = if (isCompact) 5.dp else 8.dp
        )

    Box(modifier = outerModifier) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .shadow(
                    elevation = shadowElevation,
                    shape = capsuleShape,
                    ambientColor = shadowColor,
                    spotColor = shadowColor
                )
                .clip(capsuleShape)
                .background(bevelLipColor)
                .padding(bottom = if (isFlatGlass) 0.dp else if (isCompact) 2.dp else 3.5.dp)
                .clip(capsuleShape)
                .background(surfaceBrush)
                .border(rimBorder, capsuleShape)
        ) {
            if (!isFlatGlass) {
                Box(
                    modifier = Modifier
                        .align(Alignment.TopCenter)
                        .fillMaxWidth(0.76f)
                        .padding(top = 1.dp)
                        .height(1.5.dp)
                        .background(topGlowBrush)
                )
            }

            BoxWithConstraints(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(capsuleShape)
                    .padding(
                        horizontal = if (isCompact) 6.dp else 8.dp,
                        vertical = if (isCompact) 4.dp else 6.dp
                    )
            ) {
                val scrollable = AmorNavPolicy.shouldUseScrollableCapsule(
                    availableWidthDp = maxWidth.value,
                    itemCount = destinations.size,
                    fontScale = fontScale,
                    showLabels = config.showLabels
                )
                val labelFontSize = when {
                    scrollable -> 10.sp
                    isCompact -> 9.sp
                    destinations.size <= 6 -> 10.5.sp
                    else -> 9.sp
                }

                val rowModifier = if (scrollable) {
                    Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState())
                } else {
                    Modifier.fillMaxWidth()
                }

                Row(
                    modifier = rowModifier,
                    horizontalArrangement = Arrangement.spacedBy(if (scrollable) 4.dp else 2.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    destinations.forEach { dest ->
                        val itemModifier = if (scrollable) {
                            Modifier.widthIn(min = if (config.showLabels) 56.dp else 48.dp)
                        } else {
                            Modifier.weight(1f)
                        }
                        AmorNavCapsuleItem3D(
                            dest = dest,
                            selected = currentTab == dest,
                            label = if (isPipBoyTheme) dest.pipBoyLabel(bondMode) else dest.displayLabel(bondMode),
                            contentDesc = dest.displayLabel(bondMode),
                            labelFontSize = labelFontSize,
                            style = style,
                            showLabels = config.showLabels,
                            accentOverride = accentOverride,
                            isDarkTheme = isDarkTheme,
                            isGlassTheme = isGlassTheme,
                            isPipBoyTheme = isPipBoyTheme,
                            isPokedexTheme = isPokedexTheme,
                            onClick = { onSelectTab(dest) },
                            modifier = itemModifier.testTag("nav_${dest.name.lowercase()}")
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun AmorNavCapsuleItem3D(
    dest: NavDestination,
    selected: Boolean,
    label: String,
    contentDesc: String,
    labelFontSize: androidx.compose.ui.unit.TextUnit,
    style: NavCapsuleStyle = NavCapsuleStyle.CAPSULE_3D,
    showLabels: Boolean = true,
    accentOverride: Color? = null,
    isDarkTheme: Boolean,
    isGlassTheme: Boolean,
    isPipBoyTheme: Boolean,
    isPokedexTheme: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val currentPreset = LocalAmorThemePreset.current
    val isSpiderVerse = currentPreset == AmorThemePreset.SPIDER_VERSE_RED
    val isSymbiote = currentPreset == AmorThemePreset.SYMBIOTE_BLACK
    val interactionSource = remember { MutableInteractionSource() }
    val pressed by interactionSource.collectIsPressedAsState()
    val isFlatGlass = style == NavCapsuleStyle.FLAT_GLASS
    val isCompact = style == NavCapsuleStyle.COMPACT
    val activeAccent = accentOverride ?: MaterialTheme.colorScheme.primary

    val itemShape = when {
        isPipBoyTheme -> RoundedCornerShape(6.dp)
        isPokedexTheme -> RoundedCornerShape(14.dp)
        isCompact -> RoundedCornerShape(16.dp)
        else -> RoundedCornerShape(22.dp)
    }

    val scale by animateFloatAsState(
        targetValue = if (pressed) 0.94f else 1f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessMediumLow
        ),
        label = "nav_3d_scale"
    )

    val iconLiftDp by animateDpAsState(
        targetValue = if (selected && !isFlatGlass) (-1).dp else 0.dp,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessMedium
        ),
        label = "nav_3d_lift"
    )

    val iconScale by animateFloatAsState(
        targetValue = if (selected) 1.06f else 1f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessMedium
        ),
        label = "nav_3d_icon_scale"
    )

    val contentColor by animateColorAsState(
        targetValue = when {
            selected && isPipBoyTheme -> MaterialTheme.colorScheme.onPrimary
            selected && isPokedexTheme -> Color(0xFF00E5FF)
            selected && isSpiderVerse -> Color(0xFFF8F4F5)
            selected && isSymbiote -> Color(0xFFF5F7FA)
            selected && accentOverride != null -> accentOverride
            selected && isDarkTheme -> MaterialTheme.colorScheme.onPrimary
            selected -> MaterialTheme.colorScheme.primary
            isPipBoyTheme -> activeAccent.copy(alpha = 0.86f)
            isPokedexTheme -> Color(0xFFCDE0F7)
            isSpiderVerse -> Color(0xFFB8A3AA)
            isSymbiote -> Color(0xFF8D96A0)
            isDarkTheme -> MaterialTheme.colorScheme.onSurface.copy(alpha = 0.78f)
            else -> MaterialTheme.colorScheme.onSurface.copy(alpha = 0.70f)
        },
        animationSpec = tween(durationMillis = 180),
        label = "nav_3d_fg"
    )

    val activeBevelColor = when {
        isFlatGlass -> Color.Transparent
        isPipBoyTheme -> activeAccent.copy(alpha = 0.65f)
        isPokedexTheme -> Color(0xFF00E5FF).copy(alpha = 0.38f)
        isSpiderVerse -> Color(0xFFE62429).copy(alpha = 0.42f)
        isSymbiote -> Color(0xFF2B3038).copy(alpha = 0.65f)
        isDarkTheme -> Color.Black.copy(alpha = 0.55f)
        else -> activeAccent.copy(alpha = 0.28f)
    }

    val activeBgBrush = when {
        isPipBoyTheme -> Brush.verticalGradient(
            listOf(activeAccent, activeAccent.copy(alpha = 0.88f))
        )
        isPokedexTheme -> Brush.verticalGradient(
            listOf(
                Color(0xFFFF3B4E).copy(alpha = 0.42f),
                Color(0xFF00E5FF).copy(alpha = 0.20f)
            )
        )
        isSpiderVerse -> Brush.linearGradient(
            listOf(
                Color(0xFF8E1126).copy(alpha = 0.78f),
                Color(0xFF193568).copy(alpha = 0.46f)
            )
        )
        isSymbiote -> Brush.verticalGradient(
            listOf(
                Color(0xFF23252E).copy(alpha = 0.94f),
                Color(0xFF13141A).copy(alpha = 0.96f)
            )
        )
        isFlatGlass -> Brush.verticalGradient(
            listOf(
                activeAccent.copy(alpha = if (isDarkTheme) 0.26f else 0.16f),
                activeAccent.copy(alpha = if (isDarkTheme) 0.18f else 0.10f)
            )
        )
        isGlassTheme -> Brush.verticalGradient(
            listOf(
                Color.White.copy(alpha = 0.92f),
                activeAccent.copy(alpha = 0.18f)
            )
        )
        isDarkTheme -> Brush.verticalGradient(
            listOf(
                activeAccent.copy(alpha = 0.86f),
                lerp(activeAccent, MaterialTheme.colorScheme.background, 0.34f).copy(alpha = 0.88f)
            )
        )
        else -> Brush.verticalGradient(
            listOf(
                Color.White.copy(alpha = 0.92f),
                activeAccent.copy(alpha = 0.14f)
            )
        )
    }

    val activeBorder = BorderStroke(
        width = if (isSpiderVerse) 1.25.dp else 1.dp,
        brush = Brush.linearGradient(
            colors = when {
                isPokedexTheme -> listOf(
                    Color(0xFF00E5FF).copy(alpha = 0.9f),
                    activeAccent.copy(alpha = 0.45f)
                )
                isSpiderVerse -> listOf(
                    Color(0xFFE62429).copy(alpha = 0.95f),
                    Color(0xFF2F6FE4).copy(alpha = 0.85f)
                )
                isSymbiote -> listOf(
                    Color(0xFFE8EDF2).copy(alpha = 0.56f),
                    Color(0xFF8B95A1).copy(alpha = 0.28f)
                )
                isFlatGlass -> listOf(
                    activeAccent.copy(alpha = if (isDarkTheme) 0.55f else 0.36f),
                    activeAccent.copy(alpha = if (isDarkTheme) 0.45f else 0.34f)
                )
                else -> listOf(
                    if (isDarkTheme) activeAccent.copy(alpha = 0.52f) else Color.White,
                    activeAccent.copy(alpha = if (isDarkTheme) 0.28f else 0.34f)
                )
            }
        )
    )

    Box(
        contentAlignment = Alignment.Center,
        modifier = modifier
            .minimumInteractiveComponentSize()
            .heightIn(min = if (isCompact || !showLabels) 48.dp else 52.dp)
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
            }
            .then(
                if (selected) {
                    Modifier
                        .padding(horizontal = 1.dp, vertical = 1.dp)
                        .then(
                            if (isFlatGlass) {
                                Modifier
                            } else {
                                Modifier.shadow(
                                    elevation = if (isCompact) 1.5.dp else 3.dp,
                                    shape = itemShape,
                                    ambientColor = activeBevelColor,
                                    spotColor = activeBevelColor
                                )
                            }
                        )
                        .clip(itemShape)
                        .background(activeBevelColor)
                        .padding(bottom = if (isFlatGlass) 0.dp else if (pressed) 1.dp else 2.dp)
                        .clip(itemShape)
                        .background(activeBgBrush)
                        .border(activeBorder, itemShape)
                } else {
                    Modifier
                        .padding(horizontal = 1.dp, vertical = 1.dp)
                        .clip(itemShape)
                }
            )
            .clickable(
                interactionSource = interactionSource,
                indication = null,
                onClick = onClick
            )
            .padding(
                vertical = if (isCompact) 3.dp else 5.dp,
                horizontal = 3.dp
            )
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Icon(
                imageVector = dest.icon,
                contentDescription = contentDesc,
                tint = contentColor,
                modifier = Modifier
                    .size(
                        when {
                            !showLabels -> 22.dp
                            isPipBoyTheme -> 19.dp
                            isCompact -> 18.dp
                            else -> 20.dp
                        }
                    )
                    .graphicsLayer {
                        scaleX = iconScale
                        scaleY = iconScale
                        translationY = iconLiftDp.toPx()
                    }
            )
            if (showLabels) {
                Spacer(modifier = Modifier.height(if (isCompact) 1.dp else 2.dp))
                Text(
                    text = label,
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontFamily = if (isPipBoyTheme) AmorMetaSnasmFont else AmorReadableBodyFont,
                        fontSize = labelFontSize,
                        lineHeight = 11.sp,
                        letterSpacing = if (isPipBoyTheme) (-0.25).sp else 0.sp
                    ),
                    fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                    color = contentColor,
                    textAlign = TextAlign.Center,
                    maxLines = 1,
                    softWrap = false,
                    overflow = TextOverflow.Ellipsis
                )
            } else if (selected) {
                Spacer(modifier = Modifier.height(3.dp))
                Box(
                    modifier = Modifier
                        .size(width = 14.dp, height = 3.dp)
                        .clip(CircleShape)
                        .background(contentColor)
                )
            }
        }
    }
}

/**
 * Tactile 3D vertical capsule rail for wide/tablet screens matching the bottom capsule.
 */
@Composable
fun AmorNavRail3D(
    destinations: List<NavDestination>,
    currentTab: NavDestination?,
    bondMode: BondMode,
    isDarkTheme: Boolean,
    isGlassTheme: Boolean,
    isPipBoyTheme: Boolean,
    isPokedexTheme: Boolean,
    config: NavCapsuleConfig = NavCapsuleConfig(),
    onSelectTab: (NavDestination) -> Unit,
    modifier: Modifier = Modifier
) {
    val currentPreset = LocalAmorThemePreset.current
    val isSpiderVerse = currentPreset == AmorThemePreset.SPIDER_VERSE_RED
    val isSymbiote = currentPreset == AmorThemePreset.SYMBIOTE_BLACK
    val accentOverride = config.accentPreset.colorArgb?.let { Color(it) }
    val activeAccent = accentOverride ?: MaterialTheme.colorScheme.primary
    val isFlatGlass = config.style == NavCapsuleStyle.FLAT_GLASS
    val railShape = when {
        isPipBoyTheme -> RoundedCornerShape(6.dp)
        isPokedexTheme -> RoundedCornerShape(18.dp)
        config.style == NavCapsuleStyle.COMPACT -> RoundedCornerShape(20.dp)
        else -> RoundedCornerShape(28.dp)
    }

    val railSurface = when {
        isPipBoyTheme -> MaterialTheme.colorScheme.surface.copy(alpha = 0.96f)
        isPokedexTheme -> Color(0xFF132238).copy(alpha = 0.96f)
        isSpiderVerse -> Color(0xFF1A0C14).copy(alpha = 0.97f)
        isSymbiote -> Color(0xFF0B0B10).copy(alpha = 0.98f)
        isFlatGlass -> if (isDarkTheme) MaterialTheme.colorScheme.surface.copy(alpha = 0.72f) else Color.White.copy(alpha = 0.74f)
        isGlassTheme -> Color.White.copy(alpha = 0.62f)
        isDarkTheme -> MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.72f)
        else -> Color.White.copy(alpha = 0.78f)
    }

    val rimBorder = BorderStroke(
        width = if (isFlatGlass || isSymbiote) 1.dp else 1.3.dp,
        brush = Brush.linearGradient(
            when {
                isPokedexTheme -> listOf(
                    Color(0xFF00E5FF).copy(alpha = 0.85f),
                    activeAccent.copy(alpha = 0.25f)
                )
                isSpiderVerse -> listOf(
                    Color(0xFFE62429).copy(alpha = 0.86f),
                    Color(0xFF2F6FE4).copy(alpha = 0.72f)
                )
                isSymbiote -> listOf(
                    Color(0xFFE8EDF2).copy(alpha = 0.42f),
                    Color(0xFF8B95A1).copy(alpha = 0.20f)
                )
                else -> listOf(
                    Color.White.copy(alpha = if (isDarkTheme) 0.34f else 0.96f),
                    activeAccent.copy(alpha = 0.25f)
                )
            }
        )
    )

    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(6.dp, Alignment.CenterVertically),
        modifier = modifier
            .fillMaxHeight()
            .padding(start = 10.dp, top = 12.dp, bottom = 12.dp)
            .width(if (config.style == NavCapsuleStyle.COMPACT || !config.showLabels) 68.dp else 80.dp)
            .shadow(
                elevation = if (isFlatGlass) 4.dp else if (isDarkTheme) 14.dp else 10.dp,
                shape = railShape,
                ambientColor = activeAccent.copy(alpha = 0.22f),
                spotColor = Color.Black.copy(alpha = if (isDarkTheme) 0.55f else 0.16f)
            )
            .clip(railShape)
            .background(
                if (isFlatGlass) Color.Transparent
                else if (isDarkTheme) Color.Black.copy(alpha = 0.48f)
                else MaterialTheme.colorScheme.outline.copy(alpha = 0.18f)
            )
            .padding(bottom = if (isFlatGlass) 0.dp else 3.dp)
            .clip(railShape)
            .background(railSurface)
            .border(rimBorder, railShape)
            .padding(horizontal = 6.dp, vertical = 10.dp)
    ) {
        destinations.forEach { dest ->
            AmorNavCapsuleItem3D(
                dest = dest,
                selected = currentTab == dest,
                label = if (isPipBoyTheme) dest.pipBoyLabel(bondMode) else dest.displayLabel(bondMode),
                contentDesc = dest.displayLabel(bondMode),
                labelFontSize = 10.sp,
                style = config.style,
                showLabels = config.showLabels,
                accentOverride = accentOverride,
                isDarkTheme = isDarkTheme,
                isGlassTheme = isGlassTheme,
                isPipBoyTheme = isPipBoyTheme,
                isPokedexTheme = isPokedexTheme,
                onClick = { onSelectTab(dest) },
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("rail_${dest.name.lowercase()}")
            )
        }
    }
}
