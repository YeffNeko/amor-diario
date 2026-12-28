package com.example.amordiario.widget

import androidx.annotation.StringRes
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Brush
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.Celebration
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Explore
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material.icons.filled.Mood
import androidx.compose.material.icons.filled.Pets
import androidx.compose.material.icons.filled.PhotoLibrary
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material.icons.filled.Widgets
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import com.example.amordiario.R
import com.example.amordiario.ui.components.amorCardBorder
import com.example.amordiario.ui.components.amorCardColors
import com.example.amordiario.ui.components.rememberPlaySound
import com.example.amordiario.ui.theme.AmorDisplayLetterFont
import com.example.amordiario.ui.theme.AmorMetaSnasmFont
import com.example.amordiario.util.AppSoundEffect

enum class AmorWidgetOption(
    @param:StringRes val titleRes: Int,
    @param:StringRes val subtitleRes: Int,
    val sizeBadge: String
) {
    PHOTO_LOVE_COUNTER(
        titleRes = R.string.widget_opt_photo_title,
        subtitleRes = R.string.widget_opt_photo_desc,
        sizeBadge = "2x2+"
    ),
    GLANCE_COUPLE_DAYS(
        titleRes = R.string.widget_opt_glance_couple_title,
        subtitleRes = R.string.widget_opt_glance_couple_desc,
        sizeBadge = "3x2"
    ),
    GLANCE_ANNIVERSARY_COUNTDOWN(
        titleRes = R.string.widget_opt_glance_anniv_title,
        subtitleRes = R.string.widget_opt_glance_anniv_desc,
        sizeBadge = "3x2"
    ),
    GLANCE_LATEST_MOOD(
        titleRes = R.string.widget_opt_glance_mood_title,
        subtitleRes = R.string.widget_opt_glance_mood_desc,
        sizeBadge = "3x2"
    ),
    GLANCE_DISTANCE_MSG(
        titleRes = R.string.widget_opt_glance_dist_title,
        subtitleRes = R.string.widget_opt_glance_dist_desc,
        sizeBadge = "4x2"
    ),
    GLANCE_HEARTBEAT(
        titleRes = R.string.widget_opt_glance_heart_title,
        subtitleRes = R.string.widget_opt_glance_heart_desc,
        sizeBadge = "2x1"
    ),
    GLANCE_ANIMAL_SOUNDS(
        titleRes = R.string.widget_opt_glance_sounds_title,
        subtitleRes = R.string.widget_opt_glance_sounds_desc,
        sizeBadge = "3x1"
    ),
    DAYS_TOGETHER(
        titleRes = R.string.widget_opt_days_title,
        subtitleRes = R.string.widget_opt_days_desc,
        sizeBadge = "2x2"
    ),
    CLASSIC(
        titleRes = R.string.widget_opt_classic_title,
        subtitleRes = R.string.widget_opt_classic_desc,
        sizeBadge = "4x2"
    ),
    NOTEIT_FRAME(
        titleRes = R.string.widget_opt_noteit_title,
        subtitleRes = R.string.widget_opt_noteit_desc,
        sizeBadge = "2x2"
    ),
    PET_AND_MOOD(
        titleRes = R.string.widget_opt_pet_mood_title,
        subtitleRes = R.string.widget_opt_pet_mood_desc,
        sizeBadge = "4x2"
    )
}

@Composable
fun WidgetCenterDialog(
    onPinWidget: (AmorWidgetOption) -> Unit,
    onDismiss: () -> Unit,
    previewData: WidgetPreviewData = WidgetPreviewData(),
    initialTab: Int = 0
) {
    val playSound = rememberPlaySound()
    var selectedTab by remember { mutableIntStateOf(initialTab.coerceIn(0, 1)) }

    Dialog(onDismissRequest = {
        playSound(AppSoundEffect.TAP)
        onDismiss()
    }) {
        Surface(
            shape = RoundedCornerShape(28.dp),
            color = MaterialTheme.colorScheme.surface,
            tonalElevation = 6.dp,
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier
                    .padding(20.dp)
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.weight(1f)
                    ) {
                        Icon(Icons.Default.Widgets, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = stringResource(R.string.widgets_center_title),
                            style = MaterialTheme.typography.titleLarge,
                            fontFamily = AmorDisplayLetterFont,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    IconButton(onClick = {
                        playSound(AppSoundEffect.TAP)
                        onDismiss()
                    }) {
                        Icon(Icons.Default.Close, contentDescription = stringResource(R.string.widgets_close_desc))
                    }
                }

                // Segmented switcher: catalog vs customizer
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    FilterChip(
                        selected = selectedTab == 0,
                        onClick = {
                            playSound(AppSoundEffect.TAP)
                            selectedTab = 0
                        },
                        leadingIcon = {
                            Icon(Icons.Default.Widgets, contentDescription = null, modifier = Modifier.size(16.dp))
                        },
                        label = { Text("Widgets", maxLines = 1, softWrap = false) },
                        modifier = Modifier
                            .weight(1f)
                            .heightIn(min = 48.dp)
                            .testTag("widget_tab_catalog")
                    )
                    FilterChip(
                        selected = selectedTab == 1,
                        onClick = {
                            playSound(AppSoundEffect.TAP)
                            selectedTab = 1
                        },
                        leadingIcon = {
                            Icon(Icons.Default.Tune, contentDescription = null, modifier = Modifier.size(16.dp))
                        },
                        label = { Text("Personalizar", maxLines = 1, softWrap = false) },
                        modifier = Modifier
                            .weight(1f)
                            .heightIn(min = 48.dp)
                            .testTag("widget_tab_customize")
                    )
                }

                if (selectedTab == 1) {
                    WidgetCustomizerSection(
                        previewData = previewData,
                        onPinCustomWidget = { onPinWidget(AmorWidgetOption.PHOTO_LOVE_COUNTER) }
                    )
                } else {
                    Text(
                        text = stringResource(R.string.widgets_center_subtitle),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )

                    WidgetOptionCard(
                        option = AmorWidgetOption.PHOTO_LOVE_COUNTER,
                        icon = Icons.Default.PhotoLibrary,
                        testTag = "pin_widget_photo_love_counter",
                        onPin = { onPinWidget(AmorWidgetOption.PHOTO_LOVE_COUNTER) },
                        onCustomize = {
                            playSound(AppSoundEffect.TAP)
                            selectedTab = 1
                        }
                    )
                    WidgetOptionCard(
                        option = AmorWidgetOption.GLANCE_COUPLE_DAYS,
                        icon = Icons.Default.Favorite,
                        testTag = "pin_widget_glance_couple",
                        onPin = { onPinWidget(AmorWidgetOption.GLANCE_COUPLE_DAYS) }
                    )
                    WidgetOptionCard(
                        option = AmorWidgetOption.GLANCE_ANNIVERSARY_COUNTDOWN,
                        icon = Icons.Default.Celebration,
                        testTag = "pin_widget_glance_anniversary",
                        onPin = { onPinWidget(AmorWidgetOption.GLANCE_ANNIVERSARY_COUNTDOWN) }
                    )
                    WidgetOptionCard(
                        option = AmorWidgetOption.GLANCE_LATEST_MOOD,
                        icon = Icons.Default.Mood,
                        testTag = "pin_widget_glance_latest_mood",
                        onPin = { onPinWidget(AmorWidgetOption.GLANCE_LATEST_MOOD) }
                    )
                    WidgetOptionCard(
                        option = AmorWidgetOption.GLANCE_DISTANCE_MSG,
                        icon = Icons.Default.Explore,
                        testTag = "pin_widget_glance_distance",
                        onPin = { onPinWidget(AmorWidgetOption.GLANCE_DISTANCE_MSG) }
                    )
                    WidgetOptionCard(
                        option = AmorWidgetOption.GLANCE_HEARTBEAT,
                        icon = Icons.Default.FavoriteBorder,
                        testTag = "pin_widget_glance_heartbeat",
                        onPin = { onPinWidget(AmorWidgetOption.GLANCE_HEARTBEAT) }
                    )
                    WidgetOptionCard(
                        option = AmorWidgetOption.GLANCE_ANIMAL_SOUNDS,
                        icon = Icons.Default.Pets,
                        testTag = "pin_widget_glance_animal_sounds",
                        onPin = { onPinWidget(AmorWidgetOption.GLANCE_ANIMAL_SOUNDS) }
                    )
                    WidgetOptionCard(
                        option = AmorWidgetOption.DAYS_TOGETHER,
                        icon = Icons.Default.CalendarMonth,
                        testTag = "pin_widget_days_together",
                        onPin = { onPinWidget(AmorWidgetOption.DAYS_TOGETHER) }
                    )
                    WidgetOptionCard(
                        option = AmorWidgetOption.CLASSIC,
                        icon = Icons.Default.Favorite,
                        testTag = "pin_widget_classic",
                        onPin = { onPinWidget(AmorWidgetOption.CLASSIC) }
                    )
                    WidgetOptionCard(
                        option = AmorWidgetOption.NOTEIT_FRAME,
                        icon = Icons.Default.Brush,
                        testTag = "pin_widget_noteit",
                        onPin = { onPinWidget(AmorWidgetOption.NOTEIT_FRAME) }
                    )
                    WidgetOptionCard(
                        option = AmorWidgetOption.PET_AND_MOOD,
                        icon = Icons.Default.Pets,
                        testTag = "pin_widget_pet_mood",
                        onPin = { onPinWidget(AmorWidgetOption.PET_AND_MOOD) }
                    )
                }
            }
        }
    }
}

@Composable
private fun WidgetOptionCard(
    option: AmorWidgetOption,
    icon: ImageVector,
    testTag: String,
    onPin: () -> Unit,
    onCustomize: (() -> Unit)? = null
) {
    val playSound = rememberPlaySound()
    Card(
        shape = RoundedCornerShape(20.dp),
        colors = amorCardColors(MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.42f)),
        border = amorCardBorder(),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    Icon(icon, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(20.dp))
                    Text(
                        stringResource(option.titleRes),
                        style = MaterialTheme.typography.titleSmall,
                        fontFamily = AmorDisplayLetterFont,
                        fontWeight = FontWeight.Bold
                    )
                }
                Surface(
                    shape = RoundedCornerShape(999.dp),
                    color = MaterialTheme.colorScheme.primary
                ) {
                    Text(
                        text = option.sizeBadge,
                        style = MaterialTheme.typography.labelSmall,
                        fontFamily = AmorMetaSnasmFont,
                        color = MaterialTheme.colorScheme.onPrimary,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                    )
                }
            }
            Text(
                text = stringResource(option.subtitleRes),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            if (onCustomize != null) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedButton(
                        onClick = onCustomize,
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .weight(1f)
                            .heightIn(min = 48.dp)
                            .testTag("customize_widget_shortcut_btn")
                    ) {
                        Text("Personalizar", maxLines = 1, softWrap = false, overflow = TextOverflow.Ellipsis)
                    }
                    Button(
                        onClick = {
                            playSound(AppSoundEffect.SUCCESS)
                            onPin()
                        },
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .weight(1f)
                            .heightIn(min = 48.dp)
                            .testTag(testTag)
                    ) {
                        Text("Fijar", maxLines = 1, softWrap = false, overflow = TextOverflow.Ellipsis)
                    }
                }
            } else {
                Button(
                    onClick = {
                        playSound(AppSoundEffect.SUCCESS)
                        onPin()
                    },
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 48.dp)
                        .testTag(testTag)
                ) {
                    Text(stringResource(R.string.widgets_add_home_btn))
                }
            }
        }
    }
}
