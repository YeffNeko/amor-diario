package com.example.amordiario.widget

import android.graphics.Bitmap
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AddPhotoAlternate
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.PushPin
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.amordiario.ui.components.amorCardBorder
import com.example.amordiario.ui.components.amorCardColors
import com.example.amordiario.ui.components.rememberPlaySound
import com.example.amordiario.ui.theme.AmorDisplayLetterFont
import com.example.amordiario.ui.theme.AmorMetaSnasmFont
import com.example.amordiario.util.AppSoundEffect
import com.example.amordiario.util.ImageAndDrawingCodec

data class WidgetPreviewData(
    val isLoggedIn: Boolean = true,
    val hasCouple: Boolean = true,
    val coupleTitle: String = "Tú & Mi Amor",
    val exactDays: Long = 1L,
    val sinceText: String = "Desde nuestro inicio",
    val reunionBadge: String = "✈️ —",
    val partnerMood: String = "🥰 Pensando en ti",
    val myInitials: String = "TÚ",
    val partnerInitials: String = "❤️",
    val selfAvatarBase64: String? = null,
    val partnerAvatarBase64: String? = null,
    val themeKey: String = "rose_classic",
    val bondMode: String = "couple"
)

@Composable
fun WidgetCustomizerSection(
    previewData: WidgetPreviewData,
    onPinCustomWidget: () -> Unit
) {
    val context = LocalContext.current
    val playSound = rememberPlaySound()

    var config by remember { mutableStateOf(WidgetCustomStorage.load(context)) }
    var mainPhoto by remember { mutableStateOf(WidgetCustomStorage.loadCouplePhoto(context, secondary = false, maxDim = 600)) }
    var secondaryPhoto by remember { mutableStateOf(WidgetCustomStorage.loadCouplePhoto(context, secondary = true, maxDim = 400)) }
    var mainPhotoDirty by remember { mutableStateOf(false) }
    var mainPhotoCleared by remember { mutableStateOf(false) }
    var secondaryPhotoDirty by remember { mutableStateOf(false) }
    var secondaryPhotoCleared by remember { mutableStateOf(false) }

    val fallbackPartnerAvatar = remember(previewData.partnerAvatarBase64) {
        ImageAndDrawingCodec.decodeBase64ToBitmap(previewData.partnerAvatarBase64)
    }
    val fallbackSelfAvatar = remember(previewData.selfAvatarBase64) {
        ImageAndDrawingCodec.decodeBase64ToBitmap(previewData.selfAvatarBase64)
    }

    val mainPhotoPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            val bmp = ImageAndDrawingCodec.decodeSampledBitmapFromUri(context, uri, maxDim = 680)
            if (bmp != null) {
                mainPhoto = bmp
                mainPhotoDirty = true
                mainPhotoCleared = false
                playSound(AppSoundEffect.SUCCESS)
            } else {
                Toast.makeText(context, "No se pudo cargar la foto", Toast.LENGTH_SHORT).show()
            }
        }
    }

    val secondaryPhotoPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            val bmp = ImageAndDrawingCodec.decodeSampledBitmapFromUri(context, uri, maxDim = 520)
            if (bmp != null) {
                secondaryPhoto = bmp
                secondaryPhotoDirty = true
                secondaryPhotoCleared = false
                playSound(AppSoundEffect.SUCCESS)
            }
        }
    }

    fun persistAndRefresh(): WidgetCustomConfig {
        var nextConfig = config
        if (mainPhotoCleared) {
            WidgetCustomStorage.deleteCouplePhoto(context, secondary = false)
            nextConfig = nextConfig.copy(photoUpdatedAtMs = 0L)
        } else if (mainPhotoDirty && mainPhoto != null) {
            val ts = WidgetCustomStorage.saveCouplePhoto(context, mainPhoto!!, secondary = false)
            nextConfig = nextConfig.copy(photoUpdatedAtMs = ts)
        }
        if (secondaryPhotoCleared) {
            WidgetCustomStorage.deleteCouplePhoto(context, secondary = true)
            nextConfig = nextConfig.copy(secondaryPhotoUpdatedAtMs = 0L)
        } else if (secondaryPhotoDirty && secondaryPhoto != null) {
            val ts = WidgetCustomStorage.saveCouplePhoto(context, secondaryPhoto!!, secondary = true)
            nextConfig = nextConfig.copy(secondaryPhotoUpdatedAtMs = ts)
        }
        val saved = WidgetCustomStorage.save(context, nextConfig)
        config = saved
        mainPhotoDirty = false
        mainPhotoCleared = false
        secondaryPhotoDirty = false
        secondaryPhotoCleared = false
        WidgetCustomStorage.refreshAllCustomizableWidgets(context)
        return saved
    }

    val effectiveMainPhoto = mainPhoto ?: fallbackPartnerAvatar
    val effectiveSecondaryPhoto = secondaryPhoto ?: fallbackSelfAvatar

    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        // Live preview card
        Text(
            text = "Vista previa en vivo",
            style = MaterialTheme.typography.labelLarge,
            fontFamily = AmorMetaSnasmFont,
            color = MaterialTheme.colorScheme.primary
        )

        LiveWidgetPreview(
            config = config,
            data = previewData,
            mainPhoto = effectiveMainPhoto,
            secondaryPhoto = effectiveSecondaryPhoto,
            modifier = Modifier
                .fillMaxWidth()
                .testTag("widget_live_preview")
        )

        // Photo pickers (zero-permission Android Photo Picker)
        Card(
            shape = RoundedCornerShape(18.dp),
            colors = amorCardColors(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f)),
            border = amorCardBorder(),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier.padding(12.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text(
                    text = "Fotos de la pareja",
                    style = MaterialTheme.typography.titleSmall,
                    fontFamily = AmorDisplayLetterFont,
                    fontWeight = FontWeight.Bold
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedButton(
                        onClick = {
                            playSound(AppSoundEffect.TAP)
                            mainPhotoPicker.launch(
                                PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                            )
                        },
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .weight(1f)
                            .heightIn(min = 48.dp)
                            .testTag("widget_pick_main_photo_btn")
                    ) {
                        Icon(
                            imageVector = Icons.Default.AddPhotoAlternate,
                            contentDescription = "Elegir foto principal",
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = if (mainPhoto != null) "Cambiar foto" else "Elegir foto",
                            maxLines = 1,
                            softWrap = false,
                            overflow = TextOverflow.Ellipsis
                        )
                    }

                    if (mainPhoto != null) {
                        OutlinedButton(
                            onClick = {
                                playSound(AppSoundEffect.TAP)
                                mainPhoto = null
                                mainPhotoDirty = false
                                mainPhotoCleared = true
                            },
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier
                                .heightIn(min = 48.dp)
                                .testTag("widget_remove_main_photo_btn")
                        ) {
                            Icon(
                                imageVector = Icons.Default.DeleteOutline,
                                contentDescription = "Quitar foto principal",
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }
                }

                if (config.photoLayout == WidgetPhotoLayout.DUAL_AVATAR_COUNTER) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        OutlinedButton(
                            onClick = {
                                playSound(AppSoundEffect.TAP)
                                secondaryPhotoPicker.launch(
                                    PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                                )
                            },
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier
                                .weight(1f)
                                .heightIn(min = 48.dp)
                                .testTag("widget_pick_secondary_photo_btn")
                        ) {
                            Icon(
                                imageVector = Icons.Default.Person,
                                contentDescription = "Elegir tu foto para el dúo",
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = if (secondaryPhoto != null) "Cambiar tu foto" else "Tu foto (dúo)",
                                maxLines = 1,
                                softWrap = false,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        if (secondaryPhoto != null) {
                            OutlinedButton(
                                onClick = {
                                    playSound(AppSoundEffect.TAP)
                                    secondaryPhoto = null
                                    secondaryPhotoDirty = false
                                    secondaryPhotoCleared = true
                                },
                                shape = RoundedCornerShape(14.dp),
                                modifier = Modifier
                                    .heightIn(min = 48.dp)
                                    .testTag("widget_remove_secondary_photo_btn")
                            ) {
                                Icon(
                                    imageVector = Icons.Default.DeleteOutline,
                                    contentDescription = "Quitar tu foto",
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        }
                    }
                }

                if (fallbackPartnerAvatar != null && mainPhoto == null) {
                    Text(
                        text = "Usando la foto de perfil de tu pareja como respaldo hasta que elijas una.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }

        // Layout selector
        Text(
            text = "Diseño",
            style = MaterialTheme.typography.labelLarge,
            fontFamily = AmorMetaSnasmFont
        )
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            WidgetPhotoLayout.entries.forEach { layout ->
                FilterChip(
                    selected = config.photoLayout == layout,
                    onClick = {
                        playSound(AppSoundEffect.TAP)
                        config = config.copy(photoLayout = layout)
                    },
                    label = {
                        Text(
                            text = layout.label,
                            maxLines = 1,
                            softWrap = false
                        )
                    },
                    modifier = Modifier
                        .heightIn(min = 48.dp)
                        .testTag("widget_layout_${layout.key}")
                )
            }
        }

        // Style presets
        Text(
            text = "Estilo visual",
            style = MaterialTheme.typography.labelLarge,
            fontFamily = AmorMetaSnasmFont
        )
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            WidgetStylePreset.entries.forEach { preset ->
                FilterChip(
                    selected = config.stylePreset == preset,
                    onClick = {
                        playSound(AppSoundEffect.TAP)
                        config = config.copy(stylePreset = preset)
                    },
                    label = {
                        Text(
                            text = "${preset.emoji} ${preset.label}",
                            maxLines = 1,
                            softWrap = false
                        )
                    },
                    modifier = Modifier
                        .heightIn(min = 48.dp)
                        .testTag("widget_style_${preset.key}")
                )
            }
        }

        // Corner radius
        Text(
            text = "Bordes",
            style = MaterialTheme.typography.labelLarge,
            fontFamily = AmorMetaSnasmFont
        )
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            WidgetCornerPreset.entries.forEach { corner ->
                FilterChip(
                    selected = config.cornerPreset == corner,
                    onClick = {
                        playSound(AppSoundEffect.TAP)
                        config = config.copy(cornerPreset = corner)
                    },
                    label = {
                        Text(
                            text = corner.label,
                            maxLines = 1,
                            softWrap = false
                        )
                    },
                    modifier = Modifier
                        .heightIn(min = 48.dp)
                        .testTag("widget_corner_${corner.key}")
                )
            }
        }

        // Photo overlay readability slider
        if (effectiveMainPhoto != null && config.photoLayout == WidgetPhotoLayout.PHOTO_BACKGROUND) {
            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(
                    text = "Oscuridad sobre la foto (${(config.overlayAlpha * 100).toInt()}%)",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Slider(
                    value = config.overlayAlpha,
                    onValueChange = {
                        config = config.copy(overlayAlpha = WidgetCustomConfig.clampOverlayAlpha(it))
                    },
                    valueRange = WidgetCustomConfig.MIN_OVERLAY_ALPHA..WidgetCustomConfig.MAX_OVERLAY_ALPHA,
                    modifier = Modifier.testTag("widget_overlay_slider")
                )
            }
        }

        // Custom text inputs
        OutlinedTextField(
            value = config.customTitle,
            onValueChange = {
                config = config.copy(customTitle = it.take(WidgetCustomConfig.MAX_TITLE_LEN))
            },
            label = { Text("Título personalizado (opcional)") },
            placeholder = { Text(previewData.coupleTitle) },
            singleLine = true,
            shape = RoundedCornerShape(14.dp),
            modifier = Modifier
                .fillMaxWidth()
                .testTag("widget_custom_title_input")
        )

        OutlinedTextField(
            value = config.customCaption,
            onValueChange = {
                config = config.copy(customCaption = it.take(WidgetCustomConfig.MAX_CAPTION_LEN))
            },
            label = { Text("Frase o nota corta (opcional)") },
            placeholder = { Text(previewData.sinceText) },
            singleLine = true,
            shape = RoundedCornerShape(14.dp),
            modifier = Modifier
                .fillMaxWidth()
                .testTag("widget_custom_caption_input")
        )

        // Visibility toggles
        Card(
            shape = RoundedCornerShape(18.dp),
            colors = amorCardColors(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.35f)),
            border = amorCardBorder(),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                verticalArrangement = Arrangement.spacedBy(2.dp)
            ) {
                WidgetToggleRow(
                    label = "Mostrar contador de amor",
                    checked = config.showDaysCounter,
                    testTag = "widget_toggle_days",
                    onCheckedChange = { config = config.copy(showDaysCounter = it) }
                )
                WidgetToggleRow(
                    label = "Mostrar fecha de inicio",
                    checked = config.showStartDate,
                    testTag = "widget_toggle_start_date",
                    onCheckedChange = { config = config.copy(showStartDate = it) }
                )
                WidgetToggleRow(
                    label = "Mostrar cuenta regresiva",
                    checked = config.showReunionCountdown,
                    testTag = "widget_toggle_reunion",
                    onCheckedChange = { config = config.copy(showReunionCountdown = it) }
                )
                WidgetToggleRow(
                    label = "Mostrar corazón y brillos",
                    checked = config.showHeartIcon,
                    testTag = "widget_toggle_heart",
                    onCheckedChange = { config = config.copy(showHeartIcon = it) }
                )
                WidgetToggleRow(
                    label = "Mostrar ánimo de tu pareja",
                    checked = config.showPartnerMood,
                    testTag = "widget_toggle_mood",
                    onCheckedChange = { config = config.copy(showPartnerMood = it) }
                )
            }
        }

        // Actions
        Button(
            onClick = {
                persistAndRefresh()
                playSound(AppSoundEffect.SUCCESS)
                Toast.makeText(
                    context,
                    "Widgets actualizados con tu estilo 💕",
                    Toast.LENGTH_SHORT
                ).show()
            },
            shape = RoundedCornerShape(14.dp),
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 48.dp)
                .testTag("widget_save_apply_btn")
        ) {
            Icon(Icons.Default.Check, contentDescription = null, modifier = Modifier.size(18.dp))
            Spacer(modifier = Modifier.width(6.dp))
            Text("Guardar y actualizar widgets", maxLines = 1, softWrap = false, overflow = TextOverflow.Ellipsis)
        }

        OutlinedButton(
            onClick = {
                persistAndRefresh()
                playSound(AppSoundEffect.SUCCESS)
                onPinCustomWidget()
            },
            shape = RoundedCornerShape(14.dp),
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 48.dp)
                .testTag("widget_pin_custom_btn")
        ) {
            Icon(Icons.Default.PushPin, contentDescription = null, modifier = Modifier.size(18.dp))
            Spacer(modifier = Modifier.width(6.dp))
            Text("Fijar Foto y Contador en inicio", maxLines = 1, softWrap = false, overflow = TextOverflow.Ellipsis)
        }
    }
}

@Composable
private fun WidgetToggleRow(
    label: String,
    checked: Boolean,
    testTag: String,
    onCheckedChange: (Boolean) -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 48.dp)
            .clickable { onCheckedChange(!checked) }
            .padding(vertical = 2.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodyMedium,
            modifier = Modifier.weight(1f)
        )
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            modifier = Modifier.testTag(testTag)
        )
    }
}

@Composable
private fun LiveWidgetPreview(
    config: WidgetCustomConfig,
    data: WidgetPreviewData,
    mainPhoto: Bitmap?,
    secondaryPhoto: Bitmap?,
    modifier: Modifier = Modifier
) {
    val palette = WidgetCustomConfig.resolvePalette(config.stylePreset, data.themeKey)
    val radius = config.cornerPreset.radiusDp.dp
    val title = WidgetCustomConfig.effectiveTitle(config, data.coupleTitle, data.isLoggedIn)
    val daysNum = WidgetCustomConfig.effectiveDaysNumber(data.exactDays, data.isLoggedIn, data.hasCouple)
    val daysUnit = WidgetCustomConfig.effectiveDaysUnit(
        data.exactDays,
        data.isLoggedIn,
        data.hasCouple,
        data.bondMode,
        config.showHeartIcon
    )
    val footer = WidgetCustomConfig.effectiveFooterLine(config, data.sinceText, data.isLoggedIn, data.hasCouple)
    val reunion = WidgetCustomConfig.effectiveReunionBadge(config, data.reunionBadge, data.isLoggedIn, data.hasCouple)

    val outerBg = Color(palette.outerBgArgb)
    val borderColor = Color(palette.borderArgb)
    val primaryColor = Color(palette.primaryArgb)
    val onPrimaryColor = Color(palette.onPrimaryArgb)
    val titleColor = Color(palette.titleArgb)
    val bodyColor = Color(palette.bodyArgb)
    val scrimBase = Color(palette.scrimArgb)
    val polaroidBg = Color(palette.polaroidFrameArgb)

    Box(
        modifier = modifier
            .height(186.dp)
            .clip(RoundedCornerShape(radius))
            .background(if (config.photoLayout == WidgetPhotoLayout.POLAROID_CARD) polaroidBg else outerBg)
            .border(BorderStroke(1.5.dp, borderColor), RoundedCornerShape(radius))
    ) {
        when (config.photoLayout) {
            WidgetPhotoLayout.PHOTO_BACKGROUND -> {
                if (mainPhoto != null) {
                    Image(
                        bitmap = mainPhoto.asImageBitmap(),
                        contentDescription = "Vista previa foto de pareja",
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize()
                    )
                    val a = WidgetCustomConfig.clampOverlayAlpha(config.overlayAlpha)
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(
                                Brush.verticalGradient(
                                    0f to scrimBase.copy(alpha = a * 0.55f),
                                    0.45f to scrimBase.copy(alpha = a * 0.25f),
                                    1f to scrimBase.copy(alpha = (a * 1.35f).coerceAtMost(0.86f))
                                )
                            )
                    )
                }
                val fgTitle = if (mainPhoto != null) Color.White else titleColor
                val fgSub = if (mainPhoto != null) Color(0xFFF5E8F0) else bodyColor
                val fgNum = if (mainPhoto != null) Color.White else primaryColor

                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(14.dp),
                    verticalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = title,
                            color = fgTitle,
                            fontFamily = AmorDisplayLetterFont,
                            fontWeight = FontWeight.Bold,
                            fontSize = 14.sp,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f)
                        )
                        if (reunion.isNotBlank()) {
                            Surface(
                                shape = RoundedCornerShape(999.dp),
                                color = if (mainPhoto != null) Color(0x66000000) else Color(palette.chipBgArgb)
                            ) {
                                Text(
                                    text = reunion,
                                    color = if (mainPhoto != null) Color.White else Color(palette.chipTextArgb),
                                    fontFamily = AmorMetaSnasmFont,
                                    fontSize = 11.sp,
                                    maxLines = 1,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                                )
                            }
                        }
                    }

                    Column {
                        if (config.showDaysCounter) {
                            Row(verticalAlignment = Alignment.Bottom) {
                                Text(
                                    text = daysNum,
                                    color = fgNum,
                                    fontFamily = AmorDisplayLetterFont,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 36.sp,
                                    lineHeight = 36.sp
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = daysUnit,
                                    color = fgTitle,
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    maxLines = 1,
                                    modifier = Modifier.padding(bottom = 4.dp)
                                )
                            }
                        }
                        if (footer.isNotBlank()) {
                            Text(
                                text = footer,
                                color = fgSub,
                                fontSize = 11.sp,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        if (data.isLoggedIn && data.hasCouple && config.showPartnerMood && data.partnerMood.isNotBlank()) {
                            Text(
                                text = data.partnerMood,
                                color = fgSub,
                                fontSize = 11.sp,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }
            }

            WidgetPhotoLayout.POLAROID_CARD -> {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(10.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .weight(1f)
                            .clip(RoundedCornerShape((config.cornerPreset.radiusDp * 0.55f).coerceAtLeast(8f).dp))
                            .background(Color(palette.chipBgArgb)),
                        contentAlignment = Alignment.Center
                    ) {
                        if (mainPhoto != null) {
                            Image(
                                bitmap = mainPhoto.asImageBitmap(),
                                contentDescription = "Vista previa foto Polaroid",
                                contentScale = ContentScale.Crop,
                                modifier = Modifier.fillMaxSize()
                            )
                        } else {
                            Text("📸 Elige una foto", color = Color(palette.chipTextArgb), fontSize = 13.sp)
                        }
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = title,
                                color = titleColor,
                                fontFamily = AmorDisplayLetterFont,
                                fontWeight = FontWeight.Bold,
                                fontSize = 13.sp,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            val sub = footer.ifBlank { if (config.showPartnerMood) data.partnerMood else "" }
                            if (sub.isNotBlank()) {
                                Text(
                                    text = sub,
                                    color = bodyColor,
                                    fontSize = 11.sp,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                        if (config.showDaysCounter) {
                            val badge = if (config.showHeartIcon) "${daysNum}d 💕" else "${daysNum}d"
                            Surface(
                                shape = RoundedCornerShape(999.dp),
                                color = Color(palette.chipBgArgb)
                            ) {
                                Text(
                                    text = badge,
                                    color = primaryColor,
                                    fontFamily = AmorMetaSnasmFont,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 12.sp,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                )
                            }
                        }
                    }
                }
            }

            WidgetPhotoLayout.DUAL_AVATAR_COUNTER -> {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(14.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        PreviewAvatarCircle(
                            bitmap = secondaryPhoto,
                            initials = data.myInitials,
                            bgColor = primaryColor,
                            fgColor = onPrimaryColor
                        )
                        if (config.showHeartIcon) {
                            Text("💕", fontSize = 20.sp)
                        }
                        PreviewAvatarCircle(
                            bitmap = mainPhoto,
                            initials = data.partnerInitials,
                            bgColor = primaryColor,
                            fgColor = onPrimaryColor
                        )
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = title,
                        color = titleColor,
                        fontFamily = AmorDisplayLetterFont,
                        fontWeight = FontWeight.Bold,
                        fontSize = 13.sp,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        textAlign = TextAlign.Center
                    )
                    if (config.showDaysCounter) {
                        Text(
                            text = "$daysNum $daysUnit",
                            color = primaryColor,
                            fontFamily = AmorDisplayLetterFont,
                            fontWeight = FontWeight.Bold,
                            fontSize = 18.sp,
                            maxLines = 1
                        )
                    }
                    val dualFooter = listOfNotNull(
                        footer.takeIf { it.isNotBlank() },
                        reunion.takeIf { it.isNotBlank() }
                    ).joinToString(" · ")
                    if (dualFooter.isNotBlank()) {
                        Text(
                            text = dualFooter,
                            color = bodyColor,
                            fontSize = 11.sp,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            textAlign = TextAlign.Center
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun PreviewAvatarCircle(
    bitmap: Bitmap?,
    initials: String,
    bgColor: Color,
    fgColor: Color
) {
    Box(
        modifier = Modifier
            .size(56.dp)
            .clip(CircleShape)
            .background(bgColor)
            .border(2.5.dp, bgColor, CircleShape),
        contentAlignment = Alignment.Center
    ) {
        if (bitmap != null) {
            Image(
                bitmap = bitmap.asImageBitmap(),
                contentDescription = "Foto de avatar",
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )
        } else {
            Text(
                text = initials.take(2).ifBlank { "❤️" },
                color = fgColor,
                fontWeight = FontWeight.Bold,
                fontSize = 15.sp
            )
        }
    }
}
