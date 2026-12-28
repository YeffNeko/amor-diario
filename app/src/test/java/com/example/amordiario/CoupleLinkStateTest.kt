package com.example.amordiario

import com.example.amordiario.ui.components.CoupleLinkStateResolver
import com.example.amordiario.ui.components.CoupleLinkUiStatus
import org.junit.Assert.assertEquals
import org.junit.Test

class CoupleLinkStateTest {

    @Test
    fun resolve_returnsConnectedWhenCoupleIdAndPartnerUidExistEvenBeforeRoomDocLoads() {
        val status = CoupleLinkStateResolver.resolve(
            confirmedCoupleId = "room_123",
            partnerUid = "uid_partner",
            roomMemberUids = emptyList(),
            hasOtherMemberDoc = false,
            isAccountLoading = true,
            accountErrorMessage = null,
            hasLoadedRoomDoc = false
        )
        assertEquals(CoupleLinkUiStatus.CONNECTED, status)
    }

    @Test
    fun resolve_returnsConnectedWhenRoomHasTwoMembersOrOtherMemberDoc() {
        val byMembers = CoupleLinkStateResolver.resolve(
            confirmedCoupleId = "room_abc",
            partnerUid = null,
            roomMemberUids = listOf("u1", "u2"),
            hasOtherMemberDoc = false,
            isAccountLoading = false,
            accountErrorMessage = null,
            hasLoadedRoomDoc = true
        )
        assertEquals(CoupleLinkUiStatus.CONNECTED, byMembers)

        val byOtherDoc = CoupleLinkStateResolver.resolve(
            confirmedCoupleId = "room_abc",
            partnerUid = "",
            roomMemberUids = listOf("u1"),
            hasOtherMemberDoc = true,
            isAccountLoading = false,
            accountErrorMessage = null,
            hasLoadedRoomDoc = true
        )
        assertEquals(CoupleLinkUiStatus.CONNECTED, byOtherDoc)
    }

    @Test
    fun resolve_returnsHydratingWhileLoadingOrWaitingForRoomDocWithoutError() {
        val whileLoading = CoupleLinkStateResolver.resolve(
            confirmedCoupleId = null,
            partnerUid = null,
            roomMemberUids = emptyList(),
            hasOtherMemberDoc = false,
            isAccountLoading = true,
            accountErrorMessage = null,
            hasLoadedRoomDoc = false
        )
        assertEquals(CoupleLinkUiStatus.HYDRATING, whileLoading)

        val waitingRoom = CoupleLinkStateResolver.resolve(
            confirmedCoupleId = "room_pending",
            partnerUid = null,
            roomMemberUids = emptyList(),
            hasOtherMemberDoc = false,
            isAccountLoading = false,
            accountErrorMessage = null,
            hasLoadedRoomDoc = false
        )
        assertEquals(CoupleLinkUiStatus.HYDRATING, waitingRoom)
    }

    @Test
    fun resolve_returnsUnlinkedWhenNoLinkConfirmedAndNotHydrating() {
        val noCouple = CoupleLinkStateResolver.resolve(
            confirmedCoupleId = null,
            partnerUid = null,
            roomMemberUids = emptyList(),
            hasOtherMemberDoc = false,
            isAccountLoading = false,
            accountErrorMessage = null,
            hasLoadedRoomDoc = true
        )
        assertEquals(CoupleLinkUiStatus.UNLINKED, noCouple)

        val roomLoadedSoloWithError = CoupleLinkStateResolver.resolve(
            confirmedCoupleId = "room_orphan",
            partnerUid = null,
            roomMemberUids = listOf("u1"),
            hasOtherMemberDoc = false,
            isAccountLoading = false,
            accountErrorMessage = "No se encontró pareja",
            hasLoadedRoomDoc = false
        )
        assertEquals(CoupleLinkUiStatus.UNLINKED, roomLoadedSoloWithError)
    }
}
