package com.example.amordiario.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.PersonAdd
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.amordiario.R
import com.example.amordiario.data.BondMode
import com.example.amordiario.data.FriendshipRequestDoc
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
 * Release 9.2 couple link banner: shows the "Conectar Pareja" card strictly when
 * no confirmed coupleId/partnerUid exists and state is not hydrating, or when
 * incoming requests are waiting. Otherwise shows a compact connected badge.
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
    when {
        incomingRequests.isNotEmpty() || status == CoupleLinkUiStatus.UNLINKED -> {
            AmorGlassCard(
                shape = amorCardShape(),
                containerColor = if (incomingRequests.isNotEmpty()) {
                    MaterialTheme.colorScheme.tertiaryContainer
                } else {
                    MaterialTheme.colorScheme.surface
                },
                modifier = modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(18.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        if (!isPipBoy) {
                            Text(if (incomingRequests.isNotEmpty()) "💌" else bondMode.emoji, fontSize = 24.sp)
                        }
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = when {
                                    incomingRequests.isNotEmpty() ->
                                        stringResource(R.string.home_requests_banner_fmt, incomingRequests.size)
                                    isFriends -> stringResource(R.string.home_invite_friend_title)
                                    else -> stringResource(R.string.home_invite_couple_title)
                                },
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = if (incomingRequests.isNotEmpty()) {
                                    stringResource(
                                        R.string.home_request_from_fmt,
                                        incomingRequests.first().fromName,
                                        incomingRequests.first().fromHandle
                                    )
                                } else {
                                    stringResource(R.string.home_share_id_fmt, myHandle)
                                },
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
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
                        Icon(Icons.Default.PersonAdd, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = when {
                                incomingRequests.isNotEmpty() -> stringResource(R.string.home_btn_view_requests)
                                isFriends -> stringResource(R.string.home_btn_connect_friend)
                                else -> stringResource(R.string.home_btn_connect_couple)
                            },
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }
        status == CoupleLinkUiStatus.CONNECTED -> {
            Surface(
                shape = RoundedCornerShape(999.dp),
                color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.72f),
                border = amorCardBorder(),
                modifier = modifier
                    .fillMaxWidth()
                    .testTag("home_couple_connected_badge")
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 9.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(if (isFriends) "🤝" else "💞", fontSize = 15.sp)
                    Text(
                        text = stringResource(R.string.connect_linked_with_fmt, partnerName),
                        style = MaterialTheme.typography.labelLarge,
                        fontFamily = AmorMetaSnasmFont,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.onSecondaryContainer,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f)
                    )
                    Text(
                        text = "● Conectado",
                        style = MaterialTheme.typography.labelSmall,
                        fontFamily = AmorMetaSnasmFont,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary
                    )
                }
            }
        }
    }
}
