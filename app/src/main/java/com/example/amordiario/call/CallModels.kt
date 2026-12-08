package com.example.amordiario.call

import androidx.annotation.Keep
import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.IgnoreExtraProperties
import com.google.firebase.firestore.ServerTimestamp

enum class CallType(val key: String, val label: String) {
    VOICE("voice", "Llamada de voz"),
    VIDEO("video", "Videollamada");

    companion object {
        fun fromKey(raw: String?): CallType =
            if (raw.equals("video", ignoreCase = true)) VIDEO else VOICE
    }
}

enum class CallStatus(val key: String, val isTerminal: Boolean) {
    IDLE("IDLE", false),
    RINGING("RINGING", false),
    CONNECTING("CONNECTING", false),
    CONNECTED("CONNECTED", false),
    ENDED("ENDED", true),
    DECLINED("DECLINED", true),
    MISSED("MISSED", true);

    companion object {
        fun fromKey(raw: String?): CallStatus =
            entries.firstOrNull { it.key.equals(raw?.trim(), ignoreCase = true) } ?: IDLE
    }
}

@Keep
@IgnoreExtraProperties
data class CoupleCallDoc(
    @DocumentId val id: String = "",
    val coupleId: String = "",
    val callerId: String = "",
    val callerName: String = "",
    val calleeId: String = "",
    val calleeName: String = "",
    val memberUids: List<String> = emptyList(),
    val callType: String = CallType.VOICE.key,
    val status: String = CallStatus.RINGING.key,
    val offerSdp: String? = null,
    val answerSdp: String? = null,
    val endedByUid: String? = null,
    val endedReason: String? = null,
    val createdAtMillis: Long = 0L,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
) {
    val parsedCallType: CallType get() = CallType.fromKey(callType)
    val parsedStatus: CallStatus get() = CallStatus.fromKey(status)
}

@Keep
@IgnoreExtraProperties
data class CallIceCandidateDoc(
    @DocumentId val id: String = "",
    val coupleId: String = "",
    val callId: String = "",
    val senderUid: String = "",
    val memberUids: List<String> = emptyList(),
    val sdpMid: String = "",
    val sdpMLineIndex: Int = 0,
    val sdpCandidate: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

data class CallSessionUiState(
    val callId: String = "",
    val coupleId: String = "",
    val callerId: String = "",
    val calleeId: String = "",
    val partnerUid: String = "",
    val partnerName: String = "Tu Vínculo",
    val partnerPhotoUrl: String? = null,
    val partnerAvatarBase64: String? = null,
    val callType: CallType = CallType.VOICE,
    val status: CallStatus = CallStatus.IDLE,
    val isOutgoing: Boolean = true,
    val isMuted: Boolean = false,
    val isSpeakerOn: Boolean = false,
    val isFrontCamera: Boolean = true,
    val isCameraEnabled: Boolean = true,
    val isMediaConnected: Boolean = false,
    val connectedAtMillis: Long = 0L,
    val statusDetail: String = ""
) {
    val isActive: Boolean
        get() = callId.isNotBlank() && status != CallStatus.IDLE && !status.isTerminal
}
