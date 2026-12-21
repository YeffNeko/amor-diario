package com.example.amordiario.ui.components

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.widget.Toast
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.Gavel
import androidx.compose.material.icons.filled.PrivacyTip
import androidx.compose.material.icons.filled.SupportAgent
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.amordiario.R
import com.example.amordiario.ui.theme.AmorDisplayLetterFont
import com.example.amordiario.ui.theme.AmorMetaSnasmFont
import com.example.amordiario.ui.theme.AmorReadableBodyFont
import com.example.amordiario.util.AppSoundEffect

const val CREATOR_DISCORD_HANDLE = "d4v1.xpl"
const val APP_VERSION_SHORT = "v8.0.8"
const val APP_VERSION_LABEL = "Amor Diario v8.0.8 (Build 10)"

@Composable
fun ContactSupportCard(modifier: Modifier = Modifier) {
    val context = LocalContext.current
    val playSound = rememberPlaySound()

    Card(
        modifier = modifier.fillMaxWidth(),
        shape = amorCardShape(),
        colors = amorCardColors(MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.45f)),
        border = amorCardBorder()
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.Default.SupportAgent,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = stringResource(R.string.legal_contact_title),
                    style = MaterialTheme.typography.titleSmall,
                    fontFamily = AmorDisplayLetterFont,
                    fontWeight = FontWeight.Bold
                )
            }
            Spacer(modifier = Modifier.height(8.dp))
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = MaterialTheme.colorScheme.surface,
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable {
                        playSound(AppSoundEffect.COPY_LINK)
                        val cm = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                        cm.setPrimaryClip(ClipData.newPlainText("Discord", CREATOR_DISCORD_HANDLE))
                        Toast.makeText(
                            context,
                            context.getString(R.string.legal_discord_copied_fmt, CREATOR_DISCORD_HANDLE),
                            Toast.LENGTH_SHORT
                        ).show()
                    }
                    .testTag("copy_discord_button")
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column {
                        Text(
                            text = stringResource(R.string.legal_discord_creator),
                            style = MaterialTheme.typography.labelSmall,
                            fontFamily = AmorMetaSnasmFont,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Text(
                            text = "@$CREATOR_DISCORD_HANDLE",
                            style = MaterialTheme.typography.bodyMedium,
                            fontFamily = AmorMetaSnasmFont,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                    Icon(
                        imageVector = Icons.Default.ContentCopy,
                        contentDescription = stringResource(R.string.legal_copy_discord_desc),
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = stringResource(R.string.legal_support_bullets_fmt, APP_VERSION_LABEL),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
fun PrivacyAndTermsDialog(
    initialTabIsTerms: Boolean = false,
    onDismiss: () -> Unit
) {
    val playSound = rememberPlaySound()
    AlertDialog(
        onDismissRequest = {
            playSound(AppSoundEffect.TAP)
            onDismiss()
        },
        icon = {
            Icon(
                imageVector = if (initialTabIsTerms) Icons.Default.Gavel else Icons.Default.PrivacyTip,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary
            )
        },
        title = {
            Text(
                text = stringResource(
                    if (initialTabIsTerms) R.string.legal_terms_title else R.string.legal_privacy_title
                ),
                fontFamily = AmorDisplayLetterFont,
                fontWeight = FontWeight.Bold
            )
        },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text(
                    text = if (initialTabIsTerms) {
                        stringResource(R.string.legal_terms_body_fmt, APP_VERSION_LABEL, CREATOR_DISCORD_HANDLE)
                    } else {
                        stringResource(R.string.legal_privacy_body_fmt, CREATOR_DISCORD_HANDLE)
                    },
                    style = MaterialTheme.typography.bodySmall,
                    fontFamily = AmorReadableBodyFont,
                    color = MaterialTheme.colorScheme.onSurface
                )
            }
        },
        confirmButton = {
            Button(onClick = {
                playSound(AppSoundEffect.TAP)
                onDismiss()
            }) {
                Text(stringResource(R.string.legal_understood_btn))
            }
        }
    )
}
