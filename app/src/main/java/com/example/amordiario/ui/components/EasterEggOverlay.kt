package com.example.amordiario.ui.components

import android.content.Context
import android.provider.Settings
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.LinearOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import java.text.Normalizer
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin
import kotlin.random.Random

const val EASTER_EGG_DEFAULT_KEYWORD = "tiramisu"
const val EASTER_EGG_COOLDOWN_MS = 8_000L
const val EASTER_EGG_SECRET_TAP_COUNT = 7
const val EASTER_EGG_TAP_RESET_MS = 2_200L

private val COMBINING_MARKS_REGEX = Regex("\\p{InCombiningDiacriticalMarks}+")

/** Lowercase, accent-stripped normalization so "Tiramisú" matches "tiramisu". */
fun normalizeEasterEggText(raw: String): String {
    val decomposed = Normalizer.normalize(raw.trim().lowercase(), Normalizer.Form.NFD)
    return COMBINING_MARKS_REGEX.replace(decomposed, "")
}

fun sanitizeEasterEggKeyword(raw: String): String {
    return raw.trim().take(32).ifBlank { EASTER_EGG_DEFAULT_KEYWORD }
}

fun matchesEasterEggKeyword(messageText: String, keyword: String): Boolean {
    val normalizedKeyword = normalizeEasterEggText(keyword)
    if (normalizedKeyword.length < 2) return false
    val normalizedMsg = normalizeEasterEggText(messageText)
    return normalizedMsg.contains(normalizedKeyword)
}

fun isSystemReduceMotionEnabled(context: Context): Boolean {
    return runCatching {
        Settings.Global.getFloat(
            context.contentResolver,
            Settings.Global.ANIMATOR_DURATION_SCALE,
            1f
        ) == 0f
    }.getOrDefault(false)
}

private data class SecretSparkleParticle(
    val startXFraction: Float,
    val startYFraction: Float,
    val driftXFraction: Float,
    val riseFraction: Float,
    val sizeDp: Float,
    val delayFraction: Float,
    val colorIndex: Int
)

/**
 * Lightweight, non-blocking sparkle overlay triggered by the optional Easter Egg keyword.
 * Does not intercept touch events, scrolling, or keyboard IME, and keeps the dark background intact.
 */
@Composable
fun EasterEggSparkleOverlay(
    trigger: Int,
    modifier: Modifier = Modifier
) {
    if (trigger <= 0) return

    val progress = remember(trigger) { Animatable(0f) }
    val particles = remember(trigger) {
        val rng = Random(trigger * 7919)
        List(14) { i ->
            SecretSparkleParticle(
                startXFraction = 0.14f + rng.nextFloat() * 0.72f,
                startYFraction = 0.56f + rng.nextFloat() * 0.28f,
                driftXFraction = (rng.nextFloat() - 0.5f) * 0.18f,
                riseFraction = 0.28f + rng.nextFloat() * 0.34f,
                sizeDp = 5f + rng.nextFloat() * 5.5f,
                delayFraction = (i % 5) * 0.045f,
                colorIndex = i % 3
            )
        }
    }

    LaunchedEffect(trigger) {
        progress.snapTo(0f)
        progress.animateTo(
            targetValue = 1f,
            animationSpec = tween(durationMillis = 1450, easing = LinearOutSlowInEasing)
        )
    }

    val value = progress.value
    if (value >= 0.999f) return

    val primary = MaterialTheme.colorScheme.primary
    val tertiary = MaterialTheme.colorScheme.tertiary
    val palette = remember(primary, tertiary) {
        listOf(
            Color(0xFFFFD88A),
            primary.copy(alpha = 0.95f),
            tertiary.copy(alpha = 0.92f)
        )
    }

    Canvas(modifier = modifier) {
        val path = Path()
        particles.forEach { p ->
            val localT = ((value - p.delayFraction) / (1f - p.delayFraction)).coerceIn(0f, 1f)
            if (localT <= 0f || localT >= 1f) return@forEach

            val alpha = when {
                localT < 0.18f -> localT / 0.18f
                localT > 0.72f -> (1f - localT) / 0.28f
                else -> 1f
            }.coerceIn(0f, 1f)

            val cx = (p.startXFraction + p.driftXFraction * localT) * size.width
            val sway = sin(localT * PI.toFloat() * 2f) * 8.dp.toPx() * (1f - localT)
            val cy = (p.startYFraction - p.riseFraction * localT) * size.height
            val scale = 0.55f + 0.65f * sin(localT * PI.toFloat()).coerceAtLeast(0f)
            val r = p.sizeDp.dp.toPx() * scale
            val inner = r * 0.36f
            val color = palette[p.colorIndex].copy(alpha = alpha * 0.88f)

            path.reset()
            for (k in 0 until 8) {
                val angle = (k * PI / 4.0) - (PI / 2.0)
                val rad = if (k % 2 == 0) r else inner
                val px = cx + sway + (cos(angle) * rad).toFloat()
                val py = cy + (sin(angle) * rad).toFloat()
                if (k == 0) path.moveTo(px, py) else path.lineTo(px, py)
            }
            path.close()
            drawPath(path = path, color = color)
            drawCircle(
                color = Color.White.copy(alpha = alpha * 0.55f),
                radius = r * 0.18f,
                center = Offset(cx + sway, cy)
            )
        }
    }
}

@Composable
fun EasterEggSecretDialog(
    enabled: Boolean,
    keyword: String,
    onToggleEnabled: (Boolean) -> Unit,
    onSaveKeyword: (String) -> Unit,
    onDismiss: () -> Unit
) {
    var draftKeyword by remember(keyword) { mutableStateOf(keyword) }

    AlertDialog(
        onDismissRequest = onDismiss,
        icon = {
            Icon(
                imageVector = Icons.Default.AutoAwesome,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary
            )
        },
        title = {
            Text(
                text = "Rincón secreto · 9.4",
                fontWeight = FontWeight.Bold
            )
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text(
                    text = "“Las pequeñas chispas que solo ustedes entienden también iluminan este lugar.”",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Micro-animación secreta",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.SemiBold
                        )
                        Text(
                            text = if (enabled) "Activa al enviar tu palabra clave" else "Desactivada",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                    Switch(
                        checked = enabled,
                        onCheckedChange = onToggleEnabled,
                        modifier = Modifier.testTag("easter_egg_toggle_switch")
                    )
                }
                OutlinedTextField(
                    value = draftKeyword,
                    onValueChange = { draftKeyword = it.take(32) },
                    label = { Text("Palabra clave del chat") },
                    placeholder = { Text(EASTER_EGG_DEFAULT_KEYWORD) },
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("easter_egg_keyword_input")
                )
                Text(
                    text = "Cooldown de 8 s · Respeta movimiento reducido.",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(modifier = Modifier.height(2.dp))
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    onSaveKeyword(sanitizeEasterEggKeyword(draftKeyword))
                    onDismiss()
                },
                modifier = Modifier
                    .heightIn(min = 48.dp)
                    .testTag("easter_egg_save_button")
            ) {
                Text("Guardar")
            }
        },
        dismissButton = {
            TextButton(
                onClick = onDismiss,
                modifier = Modifier
                    .heightIn(min = 48.dp)
                    .testTag("easter_egg_close_button")
            ) {
                Text("Cerrar")
            }
        }
    )
}
