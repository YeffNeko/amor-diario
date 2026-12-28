package com.example.amordiario.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material3.Card
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.amordiario.data.BondMode
import com.example.amordiario.data.NavCapsuleAccentPreset
import com.example.amordiario.data.NavCapsuleConfig
import com.example.amordiario.data.NavCapsuleStyle
import com.example.amordiario.ui.theme.AmorMetaSnasmFont

/**
 * Interactive settings card with live preview for customizing `AmorNavCapsule3D`.
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun NavCapsuleCustomizerCard(
    config: NavCapsuleConfig,
    showTreeInNav: Boolean,
    bondMode: BondMode,
    isDarkTheme: Boolean,
    isGlassTheme: Boolean,
    isPipBoyTheme: Boolean,
    isPokedexTheme: Boolean,
    onUpdateConfig: (NavCapsuleConfig) -> Unit,
    modifier: Modifier = Modifier
) {
    val allowedDestinations = remember(showTreeInNav) {
        AmorNavPolicy.visibleDestinations(showTreeInNav)
    }
    val allowedIds = remember(allowedDestinations) {
        allowedDestinations.map { it.routeId }.toSet()
    }
    val activeRoutes = remember(config.visibleRoutes, allowedIds) {
        config.normalizedVisibleRoutes(allowedIds)
    }
    val previewDestinations = remember(showTreeInNav, config) {
        AmorNavPolicy.visibleDestinations(showTreeInNav, config)
    }
    var previewSelectedTab by remember(previewDestinations) {
        mutableStateOf(previewDestinations.firstOrNull() ?: NavDestination.HOME)
    }
    var minRouteWarning by remember { mutableStateOf(false) }

    Card(
        shape = amorSubcardShape(),
        colors = amorCardColors(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f)),
        border = amorCardBorder(),
        modifier = modifier
            .fillMaxWidth()
            .testTag("settings_nav_capsule_card")
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 14.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    Icon(
                        imageVector = Icons.Default.Tune,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary
                    )
                    Column {
                        Text(
                            text = "Barra de navegación",
                            fontWeight = FontWeight.SemiBold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = "Personaliza estilo, etiquetas, acento y accesos visibles",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
                TextButton(
                    onClick = {
                        minRouteWarning = false
                        onUpdateConfig(NavCapsuleConfig())
                    },
                    modifier = Modifier
                        .heightIn(min = 48.dp)
                        .testTag("nav_capsule_reset_button")
                ) {
                    Icon(Icons.Default.Refresh, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Restablecer", maxLines = 1, softWrap = false)
                }
            }

            // Live interactive preview
            Surface(
                shape = RoundedCornerShape(20.dp),
                color = MaterialTheme.colorScheme.surface.copy(alpha = 0.65f),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.18f)),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("nav_capsule_live_preview")
            ) {
                Column(
                    modifier = Modifier.padding(vertical = 8.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Text(
                        text = "Vista previa",
                        style = MaterialTheme.typography.labelSmall,
                        fontFamily = AmorMetaSnasmFont,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(horizontal = 12.dp)
                    )
                    AmorNavCapsule3D(
                        destinations = previewDestinations,
                        currentTab = previewSelectedTab.takeIf { it in previewDestinations }
                            ?: previewDestinations.firstOrNull(),
                        bondMode = bondMode,
                        isDarkTheme = isDarkTheme,
                        isGlassTheme = isGlassTheme,
                        isPipBoyTheme = isPipBoyTheme,
                        isPokedexTheme = isPokedexTheme,
                        config = config,
                        applyNavigationBarsPadding = false,
                        onSelectTab = { previewSelectedTab = it }
                    )
                }
            }

            // Style selector
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text(
                    text = "Estilo",
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    NavCapsuleStyle.entries.forEach { style ->
                        val selected = config.style == style
                        Surface(
                            onClick = { onUpdateConfig(config.copy(style = style)) },
                            shape = amorControlShape(),
                            color = if (selected) MaterialTheme.colorScheme.primaryContainer
                            else MaterialTheme.colorScheme.surface,
                            border = BorderStroke(
                                width = if (selected) 1.5.dp else 1.dp,
                                color = if (selected) MaterialTheme.colorScheme.primary
                                else MaterialTheme.colorScheme.outline.copy(alpha = 0.4f)
                            ),
                            modifier = Modifier
                                .weight(1f)
                                .heightIn(min = 48.dp)
                                .testTag("nav_style_${style.key}")
                        ) {
                            Box(
                                contentAlignment = Alignment.Center,
                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 6.dp)
                            ) {
                                Text(
                                    text = style.label,
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                                    color = if (selected) MaterialTheme.colorScheme.primary
                                    else MaterialTheme.colorScheme.onSurface,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                    }
                }
            }

            // Labels toggle
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 48.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Mostrar etiquetas",
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = "Oculta los nombres para un aspecto más minimalista",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Switch(
                    checked = config.showLabels,
                    onCheckedChange = { onUpdateConfig(config.copy(showLabels = it)) },
                    modifier = Modifier.testTag("nav_show_labels_switch")
                )
            }

            // Accent color presets
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text(
                    text = "Acento de selección",
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface
                )
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    NavCapsuleAccentPreset.entries.forEach { preset ->
                        val selected = config.accentPreset == preset
                        val swatchColor = preset.colorArgb?.let { Color(it) } ?: MaterialTheme.colorScheme.primary
                        FilterChip(
                            selected = selected,
                            onClick = { onUpdateConfig(config.copy(accentPreset = preset)) },
                            leadingIcon = {
                                Box(
                                    modifier = Modifier
                                        .size(12.dp)
                                        .clip(CircleShape)
                                        .background(swatchColor)
                                        .border(1.dp, Color.White.copy(alpha = 0.7f), CircleShape)
                                )
                            },
                            label = { Text(preset.label, maxLines = 1, softWrap = false) },
                            modifier = Modifier
                                .heightIn(min = 48.dp)
                                .testTag("nav_accent_${preset.key}")
                        )
                    }
                }
            }

            // Visible routes selector with safe non-empty fallback
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text(
                    text = "Secciones visibles",
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface
                )
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    allowedDestinations.forEach { dest ->
                        val selected = dest.routeId in activeRoutes
                        FilterChip(
                            selected = selected,
                            onClick = {
                                val next = config.toggleRoute(dest.routeId, allowedIds)
                                minRouteWarning = (selected && activeRoutes.size <= 1)
                                onUpdateConfig(next)
                            },
                            leadingIcon = {
                                Icon(
                                    imageVector = dest.icon,
                                    contentDescription = null,
                                    modifier = Modifier.size(16.dp)
                                )
                            },
                            label = {
                                Text(
                                    text = dest.displayLabel(bondMode),
                                    maxLines = 1,
                                    softWrap = false
                                )
                            },
                            modifier = Modifier
                                .heightIn(min = 48.dp)
                                .testTag("nav_route_toggle_${dest.routeId}")
                        )
                    }
                }
                if (minRouteWarning) {
                    Text(
                        text = "Debe quedar al menos una sección visible en la barra.",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.error
                    )
                }
            }
        }
    }
}
