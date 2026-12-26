package com.example.amordiario.ui.components

import android.graphics.Bitmap
import android.graphics.Color as AndroidColor
import android.provider.Settings
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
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
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Redo
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.automirrored.filled.Undo
import androidx.compose.material.icons.filled.AddPhotoAlternate
import androidx.compose.material.icons.filled.BookmarkAdd
import androidx.compose.material.icons.filled.Brush
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.DeleteSweep
import androidx.compose.material.icons.filled.EmojiEmotions
import androidx.compose.material.icons.filled.Highlight
import androidx.compose.material.icons.filled.PhotoFilter
import androidx.compose.material.icons.filled.RotateRight
import androidx.compose.material.icons.filled.Title
import androidx.compose.material.icons.filled.Widgets
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.ColorMatrix
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.example.amordiario.R
import com.example.amordiario.data.CoupleMemoryDoc
import com.example.amordiario.ui.theme.AmorDisplayLetterFont
import com.example.amordiario.ui.theme.AmorMetaSnasmFont
import com.example.amordiario.util.AppSoundEffect
import com.example.amordiario.util.CanvasPaperStyle
import com.example.amordiario.util.DrawingStroke
import com.example.amordiario.util.ImageAndDrawingCodec
import com.example.amordiario.util.NormPoint
import com.example.amordiario.util.PhotoFilterPreset
import com.example.amordiario.util.PlacedSticker

private enum class StudioTool(val label: String, val emoji: String) {
    BRUSH("Pincel", "🖌️"),
    NEON("Resaltador", "✨"),
    ERASER("Borrador", "🧽"),
    STICKER("Stickers", "😍"),
    TEXT("Texto", "✍️")
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun NoteItDrawingStudio(
    savedDrawings: List<CoupleMemoryDoc>,
    initialPhotoBase64: String? = null,
    onSendNoteItToChat: (title: String, imageBase64: String) -> Unit,
    onSaveNoteItToGallery: (title: String, caption: String, imageBase64: String) -> Unit,
    onDeleteDrawing: (String) -> Unit,
    onPinWidgetWithImage: (String) -> Unit,
    showGallery: Boolean = true,
    onDismiss: (() -> Unit)? = null
) {
    val context = LocalContext.current
    val playSound = rememberPlaySound()

    var loadedPhoto by remember(initialPhotoBase64) {
        mutableStateOf(ImageAndDrawingCodec.decodeBase64ToBitmap(initialPhotoBase64))
    }
    var paperStyle by remember { mutableStateOf(CanvasPaperStyle.CREAM) }
    var photoFilter by remember { mutableStateOf(PhotoFilterPreset.ORIGINAL) }
    var rotationDegrees by remember { mutableIntStateOf(0) }
    var brightness by remember { mutableFloatStateOf(0f) }
    var contrast by remember { mutableFloatStateOf(1f) }

    var activeTool by remember { mutableStateOf(StudioTool.BRUSH) }
    var selectedColorInt by remember { mutableIntStateOf(AndroidColor.parseColor("#E91E63")) }
    var brushWidthNorm by remember { mutableFloatStateOf(0.016f) }
    var selectedSticker by remember { mutableStateOf("❤️") }
    var captionText by remember { mutableStateOf("") }
    var artworkTitle by remember { mutableStateOf("") }
    var canvasSize by remember { mutableStateOf(IntSize(1, 1)) }
    var inlineStatus by remember { mutableStateOf<Pair<String, Boolean>?>(null) }

    val reducedMotion = remember(context) {
        runCatching {
            Settings.Global.getFloat(context.contentResolver, Settings.Global.ANIMATOR_DURATION_SCALE, 1f) == 0f
        }.getOrDefault(false)
    }

    val dedupedDrawings = remember(savedDrawings) {
        val byId = LinkedHashMap<String, CoupleMemoryDoc>()
        savedDrawings
            .filter { !it.imageBase64.isNullOrBlank() }
            .sortedByDescending { it.eventTimestamp ?: it.updatedAt?.toDate()?.time ?: it.createdAt?.toDate()?.time ?: 0L }
            .forEach { doc -> byId.putIfAbsent(doc.id, doc) }
        byId.values.toList()
    }

    val cardShape = amorCardShape()
    val subcardShape = amorSubcardShape()
    val controlShape = amorControlShape()
    val cardBorder = amorCardBorder()

    val strokes = remember { mutableStateListOf<DrawingStroke>() }
    val undoneStrokes = remember { mutableStateListOf<DrawingStroke>() }
    val activeStrokePoints = remember { mutableStateListOf<NormPoint>() }
    val placedStickers = remember { mutableStateListOf<PlacedSticker>() }

    val photoPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            val bmp = ImageAndDrawingCodec.decodeSampledBitmapFromUri(context, uri)
            if (bmp != null) {
                loadedPhoto = bmp
                rotationDegrees = 0
                photoFilter = PhotoFilterPreset.ORIGINAL
                brightness = 0f
                contrast = 1f
            } else {
                Toast.makeText(context, "No se pudo abrir esa imagen.", Toast.LENGTH_SHORT).show()
            }
        }
    }

    val paletteColors = remember {
        listOf(
            AndroidColor.parseColor("#E91E63"),
            AndroidColor.parseColor("#FF5722"),
            AndroidColor.parseColor("#FFC107"),
            AndroidColor.parseColor("#4CAF50"),
            AndroidColor.parseColor("#03A9F4"),
            AndroidColor.parseColor("#9C27B0"),
            AndroidColor.parseColor("#FF80AB"),
            AndroidColor.parseColor("#212121"),
            AndroidColor.parseColor("#FFFFFF")
        )
    }

    val stickers = remember { listOf("❤️", "😘", "🐥", "🌸", "✨", "🔥", "👑", "🦋", "💍", "🌈") }

    fun exportBase64(): String? {
        val rendered = ImageAndDrawingCodec.renderNoteItArtworkBitmap(
            photoBitmap = loadedPhoto,
            paperStyle = paperStyle,
            photoFilter = photoFilter,
            rotationDegrees = rotationDegrees,
            brightness = brightness,
            contrast = contrast,
            strokes = strokes.toList(),
            stickers = placedStickers.toList(),
            captionText = captionText,
            captionColorInt = AndroidColor.WHITE
        )
        return ImageAndDrawingCodec.encodeBitmapToBase64(rendered)
    }

    val colorMatrixFilter = remember(photoFilter, brightness, contrast) {
        ColorFilter.colorMatrix(
            ColorMatrix(ImageAndDrawingCodec.buildColorMatrixValues(photoFilter, brightness, contrast))
        )
    }

    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = stringResource(R.string.noteit_title),
                    style = MaterialTheme.typography.titleLarge,
                    fontFamily = AmorDisplayLetterFont,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = stringResource(R.string.noteit_subtitle),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            if (onDismiss != null) {
                IconButton(onClick = {
                    playSound(AppSoundEffect.TAP)
                    onDismiss()
                }) {
                    Icon(Icons.Default.Close, contentDescription = stringResource(R.string.noteit_close_desc))
                }
            }
        }

        AnimatedVisibility(
            visible = inlineStatus != null,
            enter = if (reducedMotion) fadeIn(androidx.compose.animation.core.snap()) else fadeIn(),
            exit = if (reducedMotion) fadeOut(androidx.compose.animation.core.snap()) else fadeOut()
        ) {
            inlineStatus?.let { (message, isError) ->
                Surface(
                    shape = controlShape,
                    color = if (isError) {
                        MaterialTheme.colorScheme.errorContainer
                    } else {
                        MaterialTheme.colorScheme.primaryContainer
                    },
                    border = cardBorder,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("noteit_status_banner")
                ) {
                    Text(
                        text = message,
                        color = if (isError) {
                            MaterialTheme.colorScheme.onErrorContainer
                        } else {
                            MaterialTheme.colorScheme.onPrimaryContainer
                        },
                        style = MaterialTheme.typography.labelLarge,
                        fontFamily = AmorMetaSnasmFont,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp)
                    )
                }
            }
        }

        // Photo import & paper styles row
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Button(
                onClick = {
                    playSound(AppSoundEffect.CARD_OPEN)
                    photoPickerLauncher.launch(
                        PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                    )
                },
                shape = controlShape,
                modifier = Modifier
                    .heightIn(min = 48.dp)
                    .testTag("noteit_pick_photo_button")
            ) {
                Icon(Icons.Default.AddPhotoAlternate, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    stringResource(R.string.noteit_upload_photo),
                    maxLines = 1,
                    softWrap = false,
                    overflow = TextOverflow.Ellipsis
                )
            }

            if (loadedPhoto != null) {
                OutlinedButton(
                    onClick = {
                        playSound(AppSoundEffect.TAP)
                        rotationDegrees = (rotationDegrees + 90) % 360
                    },
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.heightIn(min = 48.dp)
                ) {
                    Icon(Icons.Default.RotateRight, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        stringResource(R.string.noteit_rotate),
                        fontFamily = AmorMetaSnasmFont,
                        maxLines = 1,
                        softWrap = false,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                OutlinedButton(
                    onClick = {
                        playSound(AppSoundEffect.TAP)
                        loadedPhoto = null
                    },
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.heightIn(min = 48.dp)
                ) {
                    Text(
                        stringResource(R.string.noteit_remove_photo),
                        fontFamily = AmorMetaSnasmFont,
                        maxLines = 1,
                        softWrap = false,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            } else {
                CanvasPaperStyle.entries.forEach { style ->
                    FilterChip(
                        selected = paperStyle == style,
                        onClick = {
                            playSound(AppSoundEffect.CHIP_SELECT)
                            paperStyle = style
                        },
                        label = {
                            Text(
                                style.label,
                                fontFamily = AmorMetaSnasmFont,
                                maxLines = 1,
                                softWrap = false,
                                overflow = TextOverflow.Ellipsis
                            )
                        },
                        modifier = Modifier.heightIn(min = 48.dp)
                    )
                }
            }
        }

        // Photo Editor Filters & Adjustments (visible when photo loaded)
        if (loadedPhoto != null) {
            Card(
                shape = subcardShape,
                border = cardBorder,
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.45f)
                ),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(12.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.PhotoFilter, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(stringResource(R.string.noteit_photo_editor), style = MaterialTheme.typography.labelLarge, fontFamily = AmorMetaSnasmFont, fontWeight = FontWeight.Bold)
                    }
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        PhotoFilterPreset.entries.forEach { preset ->
                            FilterChip(
                                selected = photoFilter == preset,
                                onClick = {
                                    playSound(AppSoundEffect.CHIP_SELECT)
                                    photoFilter = preset
                                },
                                label = { Text("${preset.emoji} ${preset.label}", fontFamily = AmorMetaSnasmFont) }
                            )
                        }
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(stringResource(R.string.noteit_brightness), style = MaterialTheme.typography.labelSmall, fontFamily = AmorMetaSnasmFont)
                            Slider(
                                value = brightness,
                                onValueChange = { brightness = it },
                                valueRange = -0.25f..0.25f
                            )
                        }
                        Column(modifier = Modifier.weight(1f)) {
                            Text(stringResource(R.string.noteit_contrast), style = MaterialTheme.typography.labelSmall, fontFamily = AmorMetaSnasmFont)
                            Slider(
                                value = contrast,
                                onValueChange = { contrast = it },
                                valueRange = 0.7f..1.45f
                            )
                        }
                    }
                }
            }
        }

        // Interactive Square NoteIt Canvas
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .aspectRatio(1f)
                .clip(cardShape)
                .background(Color(paperStyle.colorInt))
                .border(2.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.45f), cardShape)
                .onSizeChanged { canvasSize = it }
                .pointerInput(activeTool, selectedSticker, strokes.size) {
                    if (activeTool == StudioTool.STICKER) {
                        detectTapGestures { offset ->
                            val nx = (offset.x / canvasSize.width.coerceAtLeast(1)).coerceIn(0.05f, 0.95f)
                            val ny = (offset.y / canvasSize.height.coerceAtLeast(1)).coerceIn(0.05f, 0.95f)
                            placedStickers.add(PlacedSticker(emoji = selectedSticker, x = nx, y = ny))
                        }
                    }
                }
                .pointerInput(activeTool, selectedColorInt, brushWidthNorm, paperStyle) {
                    if (activeTool == StudioTool.BRUSH || activeTool == StudioTool.NEON || activeTool == StudioTool.ERASER) {
                        detectDragGestures(
                            onDragStart = { startOffset ->
                                undoneStrokes.clear()
                                activeStrokePoints.clear()
                                val nx = (startOffset.x / canvasSize.width.coerceAtLeast(1)).coerceIn(0f, 1f)
                                val ny = (startOffset.y / canvasSize.height.coerceAtLeast(1)).coerceIn(0f, 1f)
                                activeStrokePoints.add(NormPoint(nx, ny))
                            },
                            onDrag = { change, _ ->
                                change.consume()
                                val nx = (change.position.x / canvasSize.width.coerceAtLeast(1)).coerceIn(0f, 1f)
                                val ny = (change.position.y / canvasSize.height.coerceAtLeast(1)).coerceIn(0f, 1f)
                                activeStrokePoints.add(NormPoint(nx, ny))
                            },
                            onDragEnd = {
                                if (activeStrokePoints.isNotEmpty()) {
                                    strokes.add(
                                        DrawingStroke(
                                            points = activeStrokePoints.toList(),
                                            colorInt = selectedColorInt,
                                            widthNorm = if (activeTool == StudioTool.NEON) brushWidthNorm * 1.55f else brushWidthNorm,
                                            isHighlighter = activeTool == StudioTool.NEON,
                                            isEraser = activeTool == StudioTool.ERASER
                                        )
                                    )
                                    activeStrokePoints.clear()
                                }
                            },
                            onDragCancel = {
                                activeStrokePoints.clear()
                            }
                        )
                    }
                }
                .testTag("noteit_drawing_canvas")
        ) {
            if (loadedPhoto != null) {
                Image(
                    bitmap = loadedPhoto!!.asImageBitmap(),
                    contentDescription = "Foto editada en NoteIt",
                    contentScale = ContentScale.Crop,
                    colorFilter = colorMatrixFilter,
                    modifier = Modifier
                        .fillMaxSize()
                        .graphicsLayer { rotationZ = rotationDegrees.toFloat() }
                )
            }

            // Freehand Canvas Layer
            Canvas(modifier = Modifier.fillMaxSize()) {
                val w = size.width
                val h = size.height
                if (paperStyle.hasGrid && loadedPhoto == null) {
                    val step = w / 16f
                    var pos = step
                    while (pos < w) {
                        drawLine(Color(0xFFE3D9CC), Offset(pos, 0f), Offset(pos, h), strokeWidth = 2f)
                        drawLine(Color(0xFFE3D9CC), Offset(0f, pos), Offset(w, pos), strokeWidth = 2f)
                        pos += step
                    }
                }

                fun drawOneStroke(s: DrawingStroke) {
                    if (s.points.isEmpty()) return
                    val baseCol = Color(if (s.isEraser) paperStyle.colorInt else s.colorInt)
                    val finalCol = if (s.isHighlighter) baseCol.copy(alpha = 0.45f) else baseCol
                    val strokePx = (s.widthNorm * minOf(w, h)).coerceAtLeast(4f)
                    if (s.points.size == 1) {
                        drawCircle(
                            color = finalCol,
                            radius = strokePx / 2f,
                            center = Offset(s.points[0].x * w, s.points[0].y * h)
                        )
                    } else {
                        val path = Path().apply {
                            moveTo(s.points.first().x * w, s.points.first().y * h)
                            for (i in 1 until s.points.size) {
                                lineTo(s.points[i].x * w, s.points[i].y * h)
                            }
                        }
                        drawPath(
                            path = path,
                            color = finalCol,
                            style = Stroke(width = strokePx, cap = StrokeCap.Round, join = StrokeJoin.Round)
                        )
                    }
                }

                strokes.forEach { drawOneStroke(it) }
                if (activeStrokePoints.isNotEmpty()) {
                    drawOneStroke(
                        DrawingStroke(
                            points = activeStrokePoints.toList(),
                            colorInt = selectedColorInt,
                            widthNorm = if (activeTool == StudioTool.NEON) brushWidthNorm * 1.55f else brushWidthNorm,
                            isHighlighter = activeTool == StudioTool.NEON,
                            isEraser = activeTool == StudioTool.ERASER
                        )
                    )
                }
            }

            // Placed Stickers preview
            placedStickers.forEach { sticker ->
                val xDp = (sticker.x * canvasSize.width).toInt()
                val yDp = (sticker.y * canvasSize.height).toInt()
                Text(
                    text = sticker.emoji,
                    fontSize = 30.sp,
                    modifier = Modifier.graphicsLayer {
                        translationX = xDp - 32f
                        translationY = yDp - 32f
                    }
                )
            }

            // Caption Banner preview
            if (captionText.isNotBlank()) {
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = Color.Black.copy(alpha = 0.55f),
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .padding(14.dp)
                        .fillMaxWidth()
                ) {
                    Text(
                        text = captionText.trim().take(42),
                        color = Color.White,
                        fontWeight = FontWeight.Bold,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
                    )
                }
            }
        }

        // Drawing Toolbar & Undo/Redo
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                StudioTool.entries.forEach { tool ->
                    FilterChip(
                        selected = activeTool == tool,
                        onClick = {
                            playSound(AppSoundEffect.CHIP_SELECT)
                            activeTool = tool
                        },
                        label = { Text(tool.emoji) },
                        modifier = Modifier.testTag("studio_tool_${tool.name.lowercase()}")
                    )
                }
            }
            Row {
                IconButton(
                    onClick = {
                        playSound(AppSoundEffect.TAP)
                        if (strokes.isNotEmpty()) {
                            undoneStrokes.add(strokes.removeAt(strokes.lastIndex))
                        } else if (placedStickers.isNotEmpty()) {
                            placedStickers.removeAt(placedStickers.lastIndex)
                        }
                    }
                ) {
                    Icon(Icons.AutoMirrored.Filled.Undo, contentDescription = "Deshacer")
                }
                IconButton(
                    onClick = {
                        playSound(AppSoundEffect.TAP)
                        if (undoneStrokes.isNotEmpty()) {
                            strokes.add(undoneStrokes.removeAt(undoneStrokes.lastIndex))
                        }
                    }
                ) {
                    Icon(Icons.AutoMirrored.Filled.Redo, contentDescription = "Rehacer")
                }
                IconButton(
                    onClick = {
                        playSound(AppSoundEffect.TAP)
                        strokes.clear()
                        undoneStrokes.clear()
                        placedStickers.clear()
                        captionText = ""
                    }
                ) {
                    Icon(Icons.Default.DeleteSweep, contentDescription = "Limpiar lienzo")
                }
            }
        }

        // Color & Size / Sticker / Text Contextual Panel
        when (activeTool) {
            StudioTool.BRUSH, StudioTool.NEON, StudioTool.ERASER -> {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    paletteColors.forEach { col ->
                        val isSel = selectedColorInt == col
                        Box(
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .size(if (isSel) 34.dp else 28.dp)
                                .clip(CircleShape)
                                .background(Color(col))
                                .border(
                                    width = if (isSel) 3.dp else 1.dp,
                                    color = if (isSel) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline,
                                    shape = CircleShape
                                )
                                .clickable {
                                    playSound(AppSoundEffect.CHIP_SELECT)
                                    selectedColorInt = col
                                }
                        )
                    }
                }
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    listOf(
                        "Fino" to 0.008f,
                        "Medio" to 0.016f,
                        "Grueso" to 0.030f,
                        "Extra" to 0.048f
                    ).forEach { (label, wNorm) ->
                        FilterChip(
                            selected = brushWidthNorm == wNorm,
                            onClick = {
                                playSound(AppSoundEffect.CHIP_SELECT)
                                brushWidthNorm = wNorm
                            },
                            label = {
                                Text(
                                    text = label,
                                    fontFamily = AmorMetaSnasmFont,
                                    maxLines = 1,
                                    softWrap = false,
                                    overflow = TextOverflow.Ellipsis
                                )
                            },
                            modifier = Modifier.heightIn(min = 48.dp)
                        )
                    }
                }
            }

            StudioTool.STICKER -> {
                Text(
                    "Toca un sticker y luego toca el lienzo para pegarlo:",
                    style = MaterialTheme.typography.bodySmall
                )
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    stickers.forEach { em ->
                        FilterChip(
                            selected = selectedSticker == em,
                            onClick = {
                                playSound(AppSoundEffect.CHIP_SELECT)
                                selectedSticker = em
                            },
                            label = { Text(em, fontSize = 18.sp, maxLines = 1, softWrap = false) },
                            modifier = Modifier.heightIn(min = 48.dp)
                        )
                    }
                }
            }

            StudioTool.TEXT -> {
                OutlinedTextField(
                    value = captionText,
                    onValueChange = { captionText = it },
                    label = { Text(stringResource(R.string.noteit_caption_label)) },
                    placeholder = { Text(stringResource(R.string.noteit_caption_placeholder)) },
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }

        OutlinedTextField(
            value = artworkTitle,
            onValueChange = { artworkTitle = it },
            label = { Text(stringResource(R.string.noteit_artwork_title_label)) },
            singleLine = true,
            shape = RoundedCornerShape(14.dp),
            modifier = Modifier.fillMaxWidth()
        )

        // Export & Send / Save / Pin Widget
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Button(
                onClick = {
                    val hasContent = loadedPhoto != null || strokes.isNotEmpty() || placedStickers.isNotEmpty() || captionText.isNotBlank()
                    if (!hasContent) {
                        playSound(AppSoundEffect.ERROR)
                        inlineStatus = "Dibuja algo o escribe una nota antes de enviar." to true
                        return@Button
                    }
                    val b64 = exportBase64()
                    if (b64 != null) {
                        playSound(AppSoundEffect.MSG_SENT)
                        val finalTitle = artworkTitle.trim().ifBlank {
                            captionText.trim().ifBlank { "Dibujo NoteIt" }
                        }
                        onSendNoteItToChat(finalTitle, b64)
                        inlineStatus = "Dibujo enviado al chat 💗" to false
                        onDismiss?.invoke()
                    } else {
                        playSound(AppSoundEffect.ERROR)
                        val errMsg = context.getString(R.string.noteit_too_large)
                        inlineStatus = errMsg to true
                        Toast.makeText(context, errMsg, Toast.LENGTH_SHORT).show()
                    }
                },
                shape = controlShape,
                contentPadding = PaddingValues(horizontal = 10.dp, vertical = 10.dp),
                modifier = Modifier
                    .weight(1f)
                    .heightIn(min = 48.dp)
                    .testTag("noteit_send_chat_button")
            ) {
                Icon(Icons.AutoMirrored.Filled.Send, contentDescription = null, modifier = Modifier.size(16.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = stringResource(R.string.noteit_send_btn),
                    maxLines = 1,
                    softWrap = false,
                    overflow = TextOverflow.Ellipsis
                )
            }
            OutlinedButton(
                onClick = {
                    val hasContent = loadedPhoto != null || strokes.isNotEmpty() || placedStickers.isNotEmpty() || captionText.isNotBlank()
                    if (!hasContent) {
                        playSound(AppSoundEffect.ERROR)
                        inlineStatus = "Añade trazos o una nota antes de guardar." to true
                        return@OutlinedButton
                    }
                    val b64 = exportBase64()
                    if (b64 != null) {
                        playSound(AppSoundEffect.SUCCESS)
                        val finalTitle = artworkTitle.trim().ifBlank {
                            captionText.trim().ifBlank { "Obra de Amor 🎨" }
                        }
                        onSaveNoteItToGallery(finalTitle, captionText.ifBlank { "Creado en Estudio NoteIt" }, b64)
                        inlineStatus = "Guardado en tu galería NoteIt ✓" to false
                    } else {
                        playSound(AppSoundEffect.ERROR)
                        inlineStatus = context.getString(R.string.noteit_too_large) to true
                    }
                },
                shape = controlShape,
                contentPadding = PaddingValues(horizontal = 10.dp, vertical = 10.dp),
                modifier = Modifier
                    .weight(1f)
                    .heightIn(min = 48.dp)
                    .testTag("noteit_save_gallery_button")
            ) {
                Icon(Icons.Default.BookmarkAdd, contentDescription = null, modifier = Modifier.size(16.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = stringResource(R.string.noteit_save_widget_btn),
                    fontFamily = AmorMetaSnasmFont,
                    maxLines = 1,
                    softWrap = false,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }

        // Gallery of Couple NoteIt Drawings & Edited Photos
        if (showGallery && dedupedDrawings.isNotEmpty()) {
            Text(
                text = stringResource(R.string.noteit_gallery_fmt, dedupedDrawings.size),
                style = MaterialTheme.typography.titleMedium,
                fontFamily = AmorDisplayLetterFont,
                fontWeight = FontWeight.Bold
            )
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                dedupedDrawings.forEach { art ->
                    val bmp = remember(art.id, art.imageBase64) {
                        ImageAndDrawingCodec.decodeBase64ToBitmap(art.imageBase64)
                    }
                    Card(
                        shape = subcardShape,
                        border = cardBorder,
                        colors = CardDefaults.cardColors(
                            containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.65f)
                        ),
                        modifier = Modifier.fillMaxWidth(0.48f)
                    ) {
                        Column(
                            modifier = Modifier.padding(10.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            if (bmp != null) {
                                Image(
                                    bitmap = bmp.asImageBitmap(),
                                    contentDescription = art.title,
                                    contentScale = ContentScale.Crop,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .aspectRatio(1f)
                                        .clip(controlShape)
                                        .clickable {
                                            playSound(AppSoundEffect.TAP)
                                            loadedPhoto = bmp
                                            strokes.clear()
                                            placedStickers.clear()
                                            artworkTitle = art.title
                                            inlineStatus = "Cargado en el editor para editar" to false
                                        }
                                )
                            }
                            Text(
                                text = art.title,
                                style = MaterialTheme.typography.labelLarge,
                                fontFamily = AmorMetaSnasmFont,
                                fontWeight = FontWeight.Bold,
                                maxLines = 1
                            )
                            if (art.body.isNotBlank()) {
                                Text(
                                    text = art.body,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    maxLines = 1
                                )
                            }
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceEvenly
                            ) {
                                IconButton(
                                    onClick = {
                                        playSound(AppSoundEffect.SUCCESS)
                                        art.imageBase64?.let { onPinWidgetWithImage(it) }
                                        inlineStatus = "Enviado al widget ✓" to false
                                    }
                                ) {
                                    Icon(Icons.Default.Widgets, contentDescription = "Poner en Widget", modifier = Modifier.size(18.dp))
                                }
                                IconButton(
                                    onClick = {
                                        playSound(AppSoundEffect.MSG_SENT)
                                        art.imageBase64?.let { onSendNoteItToChat(art.title, it) }
                                        inlineStatus = "Reenviado al chat 💗" to false
                                    }
                                ) {
                                    Icon(Icons.AutoMirrored.Filled.Send, contentDescription = "Enviar al chat", modifier = Modifier.size(18.dp))
                                }
                                IconButton(
                                    onClick = {
                                        playSound(AppSoundEffect.TAP)
                                        onDeleteDrawing(art.id)
                                    }
                                ) {
                                    Icon(Icons.Default.Delete, contentDescription = "Eliminar", modifier = Modifier.size(18.dp))
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun NoteItStudioDialog(
    savedDrawings: List<CoupleMemoryDoc>,
    onSendNoteItToChat: (title: String, imageBase64: String) -> Unit,
    onSaveNoteItToGallery: (title: String, caption: String, imageBase64: String) -> Unit,
    onDeleteDrawing: (String) -> Unit,
    onPinWidgetWithImage: (String) -> Unit,
    onDismiss: () -> Unit
) {
    Dialog(onDismissRequest = onDismiss) {
        Surface(
            shape = amorCardShape(),
            border = amorCardBorder(),
            color = MaterialTheme.colorScheme.surface,
            tonalElevation = 6.dp,
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(max = 700.dp)
        ) {
            Column(
                modifier = Modifier
                    .padding(start = 16.dp, end = 16.dp, top = 16.dp, bottom = 28.dp)
                    .verticalScroll(rememberScrollState())
            ) {
                NoteItDrawingStudio(
                    savedDrawings = savedDrawings,
                    onSendNoteItToChat = onSendNoteItToChat,
                    onSaveNoteItToGallery = onSaveNoteItToGallery,
                    onDeleteDrawing = onDeleteDrawing,
                    onPinWidgetWithImage = onPinWidgetWithImage,
                    showGallery = false,
                    onDismiss = onDismiss
                )
            }
        }
    }
}
