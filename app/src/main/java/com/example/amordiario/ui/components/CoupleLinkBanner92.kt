package com.example.amordiario.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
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
import androidx.compose.material.icons.filled.AlternateEmail
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material.icons.filled.MailOutline
import androidx.compose.material.icons.filled.PersonAdd
import androidx.compose.material3.Button
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.amordiario.R
import com.example.amordiario.data.BondMode
import com.example.amordiario.data.FriendshipRequestDoc
import com.example.amordiario.ui.theme.AmorDisplayLetterFont
import com.example.amordiario.ui.theme.AmorMetaSnasmFont

enum class CoupleLinkUiStatus {
    CONNECTED,
    HYDRATING,
    UNLINKED
}

object CoupleLinkStateResolver {
    fun resolve(
        confirmedCoupleId: String?,
        partnerUid: String?,
        roomMemberUids: List<String>,
        hasOtherMemberDoc: Boolean,
        isAccountLoading: Boolean,
        accountErrorMessage: String?,
        hasLoadedRoomDoc: Boolean
    ): CoupleLinkUiStatus {
        val hasCoupleId = !confirmedCoupleId.isNullOrBlank()
        val hasPartner = !partnerUid.isNullOrBlank() ||
            hasOtherMemberDoc ||
            roomMemberUids.count { it.isNotBlank() } >= 2
        if (hasCoupleId && hasPartner) return CoupleLinkUiStatus.CONNECTED
        if (isAccountLoading || (hasCoupleId && !hasLoadedRoomDoc && accountErrorMessage.isNullOrBlank())) {
            return CoupleLinkUiStatus.HYDRATING
        }
        return CoupleLinkUiStatus.UNLINKED
    }
}

/**
 * Editorial warm minimalist couple link banner: presents a calm, airy invitation
 * state with clear identity handle when unlinked or requests are waiting, and a
 * restrained status pill when connected.
 */
@Composable
fun CoupleLinkBanner92(
    status: CoupleLinkUiStatus,
    bondMode: BondMode,
    isPipBoy: Boolean,
    partnerName: String,
    myHandle: String,
    incomingRequests: List<FriendshipRequestDoc>,
    onOpenFriendRequests: () -> Unit,
    modifier: Modifier = Modifier
) {
    val isFriends = bondMode == BondMode.FRIENDS
    val hasIncoming = incomingRequests.isNotEmpty()
    when {
        hasIncoming || status == CoupleLinkUiStatus.UNLINKED -> {
            AmorGlassCard(
                shape = amorCardShape(),
                containerColor = if (hasIncoming) {
                    MaterialTheme.colorScheme.tertiaryContainer.copy(alpha = 0.72f)
                } else {
                    MaterialTheme.colorScheme.surface
                },
                modifier = modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(horizontal = 22.dp, vertical = 22.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        Box(
                            contentAlignment = Alignment.Center,
                            modifier = Modifier
                                .size(48.dp)
                                .clip(CircleShape)
                                .background(
                                    if (hasIncoming) {
                                        MaterialTheme.colorScheme.tertiary.copy(alpha = 0.16f)
                                    } else {
                                        MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.75f)
                                    }
                                )
                        ) {
                            Icon(
                                imageVector = if (hasIncoming) Icons.Default.MailOutline else Icons.Default.FavoriteBorder,
                                contentDescription = null,
                                tint = if (hasIncoming) {
                                    MaterialTheme.colorScheme.tertiary
                                } else {
                                    MaterialTheme.colorScheme.primary
                                },
                                modifier = Modifier.size(22.dp)
                            )
                        }
                        Column(
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(3.dp)
                        ) {
                            Text(
                                text = when {
                                    hasIncoming ->
                                        stringResource(R.string.home_requests_banner_fmt, incomingRequests.size)
                                    isFriends -> stringResource(R.string.home_invite_friend_title)
                                    else -> stringResource(R.string.home_invite_couple_title)
                                },
                                style = MaterialTheme.typography.titleMedium.copy(
                                    fontFamily = AmorDisplayLetterFont,
                                    letterSpacing = (-0.2).sp
                                ),
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = if (hasIncoming) {
                                    stringResource(
                                        R.string.home_request_from_fmt,
                                        incomingRequests.first().fromName,
                                        incomingRequests.first().fromHandle
                                    )
                                } else {
                                    stringResource(R.string.home_unlinked_editorial_hint)
                                },
                                style = MaterialTheme.typography.bodySmall.copy(lineHeight = 18.sp),
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }

                    if (!hasIncoming) {
                        HorizontalDivider(
                            color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.45f)
                        )
                        Surface(
                            shape = amorSubcardShape(),
                            color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.42f),
                            border = BorderStroke(
                                0.75.dp,
                                MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.55f)
                            ),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.AlternateEmail,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(16.dp)
                                )
                                Text(
                                    text = stringResource(R.string.home_share_id_fmt, myHandle),
                                    style = MaterialTheme.typography.labelLarge.copy(fontFamily = AmorMetaSnasmFont),
                                    color = MaterialTheme.colorScheme.onSurface,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    modifier = Modifier.weight(1f)
                                )
                                if (!isPipBoy) {
                                    Text(
                                        text = bondMode.emoji,
                                        fontSize = 14.sp
                                    )
                                }
                            }
                        }
                    }

                    Button(
                        onClick = onOpenFriendRequests,
                        shape = amorControlShape(),
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 48.dp)
                            .testTag("home_search_invite_partner_button")
                    ) {
                        Icon(
                            Icons.Default.PersonAdd,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = when {
                                hasIncoming -> stringResource(R.string.home_btn_view_requests)
                                isFriends -> stringResource(R.string.home_btn_connect_friend)
                                else -> stringResource(R.string.home_btn_connect_couple)
                            },
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }
            }
        }
        status == CoupleLinkUiStatus.CONNECTED -> {
            Surface(
                shape = RoundedCornerShape(999.dp),
                color = MaterialTheme.colorScheme.surface.copy(alpha = 0.85f),
                border = BorderStroke(0.75.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.6f)),
                modifier = modifier
                    .fillMaxWidth()
                    .testTag("home_couple_connected_badge")
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(7.dp)
                            .clip(CircleShape)
                            .background(MaterialTheme.colorScheme.primary)
                    )
                    Text(
                        text = stringResource(R.string.connect_linked_with_fmt, partnerName),
                        style = MaterialTheme.typography.labelLarge.copy(fontFamily = AmorMetaSnasmFont),
                        fontWeight = FontWeight.Medium,
                        color = MaterialTheme.colorScheme.onSurface,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f)
                    )
                    Text(
                        text = stringResource(R.string.home_connected_status_short),
                        style = MaterialTheme.typography.labelSmall.copy(fontFamily = AmorMetaSnasmFont),
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.primary
                    )
                }
            }
        }
    }
}
