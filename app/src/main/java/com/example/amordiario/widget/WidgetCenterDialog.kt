package com.example.amordiario.widget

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
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Pets
import androidx.compose.material.icons.filled.Widgets
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog

enum class AmorWidgetOption(
    val title: String,
    val subtitle: String,
    val sizeBadge: String
) {
    DAYS_TOGETHER(
        title = "Contador Estético: Días Juntos 💕",
        subtitle = "Muestra en grande sus días exactos juntos, la fecha de inicio y días para verse.",
        sizeBadge = "2x2"
    ),
    CLASSIC(
        title = "Widget Completo de Pareja 💖",
        subtitle = "Muestra días juntos, ánimo de tu pareja, clima real, mascota y dibujo NoteIt.",
        sizeBadge = "4x2"
    ),
    NOTEIT_FRAME(
        title = "Marco de Dibujo / Foto NoteIt 🎨",
        subtitle = "Muestra en grande el último dibujo o foto con filtros que se enviaron.",
        sizeBadge = "2x2"
    ),
    PET_AND_MOOD(
        title = "Mascota, Ánimo del Día y Reencuentro 🐾",
        subtitle = "Vigila pancita y etapa de su mascota, su estado durante el día y días para verse.",
        sizeBadge = "4x2"
    )
}

@Composable
fun WidgetCenterDialog(
    onPinWidget: (AmorWidgetOption) -> Unit,
    onDismiss: () -> Unit
) {
    Dialog(onDismissRequest = onDismiss) {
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
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.Widgets, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "Widgets de Inicio 📲",
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    IconButton(onClick = onDismiss) {
                        Icon(Icons.Default.Close, contentDescription = "Cerrar selector de widgets")
                    }
                }

                Text(
                    text = "Elige qué widgets quieres poner en la pantalla de inicio de tu celular:",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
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

@Composable
private fun WidgetOptionCard(
    option: AmorWidgetOption,
    icon: ImageVector,
    testTag: String,
    onPin: () -> Unit
) {
    Card(
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.42f)
        ),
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
                    Text(option.title, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                }
                Surface(
                    shape = RoundedCornerShape(999.dp),
                    color = MaterialTheme.colorScheme.primary
                ) {
                    Text(
                        text = option.sizeBadge,
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onPrimary,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                    )
                }
            }
            Text(
                text = option.subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Button(
                onClick = onPin,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 48.dp)
                    .testTag(testTag)
            ) {
                Text("Agregar a Pantalla de Inicio 📲")
            }
        }
    }
}
