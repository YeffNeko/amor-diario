package com.example.amordiario.wear

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class WearLinkNotificationHelperTest {

    @Test
    fun notifiesWhenTransitioningFromEmptyToTargetRoom() {
        assertTrue(
            WearLinkNotificationHelper.shouldNotifyRoomLink(
                previousCoupleId = "",
                lastNotifiedCoupleId = "",
                incomingCoupleId = "PAREJA-705E156323",
                hasCoupleIdKey = true
            )
        )
    }

    @Test
    fun doesNotDuplicateNotificationOnRepeatedSyncs() {
        assertFalse(
            WearLinkNotificationHelper.shouldNotifyRoomLink(
                previousCoupleId = "PAREJA-705E156323",
                lastNotifiedCoupleId = "PAREJA-705E156323",
                incomingCoupleId = "PAREJA-705E156323",
                hasCoupleIdKey = true
            )
        )
    }

    @Test
    fun doesNotSpamIfLastNotifiedAlreadyMatchesAfterColdWake() {
        assertFalse(
            WearLinkNotificationHelper.shouldNotifyRoomLink(
                previousCoupleId = "",
                lastNotifiedCoupleId = "PAREJA-705E156323",
                incomingCoupleId = "PAREJA-705E156323",
                hasCoupleIdKey = true
            )
        )
    }

    @Test
    fun notifiesWhenSwitchingToDifferentRoom() {
        assertTrue(
            WearLinkNotificationHelper.shouldNotifyRoomLink(
                previousCoupleId = "PAREJA-OLD123",
                lastNotifiedCoupleId = "PAREJA-OLD123",
                incomingCoupleId = "PAREJA-705E156323",
                hasCoupleIdKey = true
            )
        )
    }

    @Test
    fun ignoresMissingKeyOrBlankUnlinkPayload() {
        assertFalse(
            WearLinkNotificationHelper.shouldNotifyRoomLink(
                previousCoupleId = "",
                lastNotifiedCoupleId = "",
                incomingCoupleId = "PAREJA-705E156323",
                hasCoupleIdKey = false
            )
        )
        assertFalse(
            WearLinkNotificationHelper.shouldNotifyRoomLink(
                previousCoupleId = "PAREJA-705E156323",
                lastNotifiedCoupleId = "PAREJA-705E156323",
                incomingCoupleId = "   ",
                hasCoupleIdKey = true
            )
        )
    }

    @Test
    fun channelMetadataMatchesContract() {
        assertTrue(WearLinkNotificationHelper.CHANNEL_ID == "amor_wear_pair_link")
        assertTrue(WearLinkNotificationHelper.CHANNEL_NAME == "Vinculación de sala")
        assertTrue(WearLinkNotificationHelper.SECTION_LINK_STATUS == "LINK_STATUS")
    }
}
