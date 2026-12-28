package com.example.amordiario

import com.example.amordiario.ui.components.ChatBubble92Policy
import com.example.amordiario.ui.components.ChatDeliveryState
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class ChatBubble92PolicyTest {

    @Test
    fun resolveDeliveryState_handlesOutboxAndReceiptStatesInPriorityOrder() {
        assertEquals(
            ChatDeliveryState.FAILED,
            ChatBubble92Policy.resolveDeliveryState(
                isPendingOutbox = true,
                isFailedOutbox = true,
                isLocalId = true,
                hasServerTimestamp = false,
                isSeenByPartner = true
            )
        )
        assertEquals(
            ChatDeliveryState.SENDING,
            ChatBubble92Policy.resolveDeliveryState(
                isPendingOutbox = true,
                isFailedOutbox = false,
                isLocalId = false,
                hasServerTimestamp = false,
                isSeenByPartner = false
            )
        )
        assertEquals(
            ChatDeliveryState.SENDING,
            ChatBubble92Policy.resolveDeliveryState(
                isPendingOutbox = false,
                isFailedOutbox = false,
                isLocalId = true,
                hasServerTimestamp = true,
                isSeenByPartner = false
            )
        )
        assertEquals(
            ChatDeliveryState.SEEN,
            ChatBubble92Policy.resolveDeliveryState(
                isPendingOutbox = false,
                isFailedOutbox = false,
                isLocalId = false,
                hasServerTimestamp = true,
                isSeenByPartner = true
            )
        )
        assertEquals(
            ChatDeliveryState.DELIVERED,
            ChatBubble92Policy.resolveDeliveryState(
                isPendingOutbox = false,
                isFailedOutbox = false,
                isLocalId = false,
                hasServerTimestamp = true,
                isSeenByPartner = false
            )
        )
        assertEquals(
            ChatDeliveryState.SENT,
            ChatBubble92Policy.resolveDeliveryState(
                isPendingOutbox = false,
                isFailedOutbox = false,
                isLocalId = false,
                hasServerTimestamp = false,
                isSeenByPartner = false
            )
        )
    }

    @Test
    fun groupingRules_controlTailAndSenderHeaderCleanly() {
        assertTrue(ChatBubble92Policy.shouldShowTail(isGroupedWithPrev = false, isVarka = false))
        assertFalse(ChatBubble92Policy.shouldShowTail(isGroupedWithPrev = true, isVarka = false))
        assertFalse(ChatBubble92Policy.shouldShowTail(isGroupedWithPrev = false, isVarka = true))

        assertFalse(ChatBubble92Policy.shouldShowSenderHeader(isMine = true, isVarka = false, isGroupedWithPrev = false))
        assertTrue(ChatBubble92Policy.shouldShowSenderHeader(isMine = false, isVarka = false, isGroupedWithPrev = false))
        assertFalse(ChatBubble92Policy.shouldShowSenderHeader(isMine = false, isVarka = false, isGroupedWithPrev = true))
        assertTrue(ChatBubble92Policy.shouldShowSenderHeader(isMine = true, isVarka = true, isGroupedWithPrev = true))
    }

    @Test
    fun audioFormatting_formatsSecondsAndAnimalDurationsCleanly() {
        assertEquals("0:00", ChatBubble92Policy.formatAudioDuration(0L))
        assertEquals("0:03", ChatBubble92Policy.formatAudioDuration(3L))
        assertEquals("1:05", ChatBubble92Policy.formatAudioDuration(65L))
        assertEquals("0:00", ChatBubble92Policy.formatAudioDuration(null))

        val dur = ChatBubble92Policy.estimatedAnimalSoundDurationSec("lobo")
        assertTrue(dur in 2L..4L)
    }

    @Test
    fun resolvePartnerSubtitle_prioritizesPresenceAndAvoidsSyncPlaceholder() {
        assertEquals(
            "Escribiendo…",
            ChatBubble92Policy.resolvePartnerSubtitle(
                isPartnerTyping = true,
                isPartnerOnline = true,
                onlineLabel = "En línea",
                typingLabel = "Escribiendo…",
                lastSeenLabel = "Últ. vez hoy",
                isCoupleConfirmed = true,
                roomFallbackLabel = "Chat en pareja"
            )
        )
        assertEquals(
            "En línea",
            ChatBubble92Policy.resolvePartnerSubtitle(
                isPartnerTyping = false,
                isPartnerOnline = true,
                onlineLabel = "En línea",
                typingLabel = "Escribiendo…",
                lastSeenLabel = "Últ. vez hoy",
                isCoupleConfirmed = true,
                roomFallbackLabel = "Chat en pareja"
            )
        )
        val fallback = ChatBubble92Policy.resolvePartnerSubtitle(
            isPartnerTyping = false,
            isPartnerOnline = false,
            onlineLabel = "En línea",
            typingLabel = "Escribiendo…",
            lastSeenLabel = null,
            isCoupleConfirmed = true,
            roomFallbackLabel = "Chat en pareja"
        )
        assertEquals("Chat en pareja", fallback)
        assertFalse(fallback.contains("Sincronizando", ignoreCase = true))
        assertFalse(fallback.contains("Conectar Pareja", ignoreCase = true))
    }
}
