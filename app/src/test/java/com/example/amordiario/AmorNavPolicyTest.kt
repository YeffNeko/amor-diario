package com.example.amordiario

import com.example.amordiario.data.BondMode
import com.example.amordiario.data.NavCapsuleAccentPreset
import com.example.amordiario.data.NavCapsuleConfig
import com.example.amordiario.data.NavCapsuleStyle
import com.example.amordiario.ui.components.AmorNavPolicy
import com.example.amordiario.ui.components.CoupleLinkUiStatus
import com.example.amordiario.ui.components.NavDestination
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class AmorNavPolicyTest {

    @Test
    fun visibleDestinations_preservesAll7RoutesWhenTreeEnabledAnd6WhenHidden() {
        val all = AmorNavPolicy.visibleDestinations(showTree = true)
        assertEquals(7, all.size)
        assertEquals(
            listOf(
                NavDestination.HOME,
                NavDestination.DISTANCE,
                NavDestination.CHAT,
                NavDestination.TREE,
                NavDestination.GAMES,
                NavDestination.OUR_LOVE,
                NavDestination.SETTINGS
            ),
            all
        )

        val withoutTree = AmorNavPolicy.visibleDestinations(showTree = false)
        assertEquals(6, withoutTree.size)
        assertFalse(NavDestination.TREE in withoutTree)
    }

    @Test
    fun displayLabels_stayConciseAndAdaptToBondMode() {
        assertEquals("Inicio", NavDestination.HOME.fallbackSpanishLabel(BondMode.COUPLE))
        assertEquals("Mapa", NavDestination.DISTANCE.fallbackSpanishLabel(BondMode.COUPLE))
        assertEquals("Chat", NavDestination.CHAT.fallbackSpanishLabel(BondMode.COUPLE))
        assertEquals("Árbol", NavDestination.TREE.fallbackSpanishLabel(BondMode.COUPLE))
        assertEquals("Juegos", NavDestination.GAMES.fallbackSpanishLabel(BondMode.COUPLE))
        assertEquals("Pareja", NavDestination.OUR_LOVE.fallbackSpanishLabel(BondMode.COUPLE))
        assertEquals("Amigos", NavDestination.OUR_LOVE.fallbackSpanishLabel(BondMode.FRIENDS))
        assertEquals("Ajustes", NavDestination.SETTINGS.fallbackSpanishLabel(BondMode.COUPLE))
        assertTrue(NavDestination.entries.all { it.fallbackSpanishLabel(BondMode.COUPLE).length <= 8 })
        assertTrue(NavDestination.entries.all { it.pipBoyLabel(BondMode.COUPLE).length <= 4 })
    }

    @Test
    fun fromIntentTarget_mapsSpanishAndEnglishAliases() {
        assertEquals(NavDestination.HOME, AmorNavPolicy.fromIntentTarget("inicio"))
        assertEquals(NavDestination.DISTANCE, AmorNavPolicy.fromIntentTarget("map"))
        assertEquals(NavDestination.CHAT, AmorNavPolicy.fromIntentTarget("CHAT"))
        assertEquals(NavDestination.TREE, AmorNavPolicy.fromIntentTarget("árbol"))
        assertEquals(NavDestination.GAMES, AmorNavPolicy.fromIntentTarget("sounds"))
        assertEquals(NavDestination.OUR_LOVE, AmorNavPolicy.fromIntentTarget("pareja"))
        assertEquals(NavDestination.SETTINGS, AmorNavPolicy.fromIntentTarget("ajustes"))
        assertNull(AmorNavPolicy.fromIntentTarget("unknown_tab"))
    }

    @Test
    fun shouldUseScrollableCapsule_protectsAgainstTruncationOnNarrowOrLargeFontScreens() {
        assertFalse(AmorNavPolicy.shouldUseScrollableCapsule(availableWidthDp = 380f, itemCount = 7, fontScale = 1.0f))
        assertTrue(AmorNavPolicy.shouldUseScrollableCapsule(availableWidthDp = 310f, itemCount = 7, fontScale = 1.0f))
        assertTrue(AmorNavPolicy.shouldUseScrollableCapsule(availableWidthDp = 412f, itemCount = 6, fontScale = 1.3f))
    }

    @Test
    fun coupleLinkPolicy_hidesConnectPromptAndSyncPlaceholderWhenConnected() {
        assertFalse(AmorNavPolicy.shouldShowCoupleConnectPrompt(CoupleLinkUiStatus.CONNECTED))
        assertFalse(AmorNavPolicy.shouldShowCoupleConnectPrompt(CoupleLinkUiStatus.HYDRATING))
        assertTrue(AmorNavPolicy.shouldShowCoupleConnectPrompt(CoupleLinkUiStatus.UNLINKED))

        assertTrue(AmorNavPolicy.shouldHideSyncPlaceholder(CoupleLinkUiStatus.CONNECTED))
        assertFalse(AmorNavPolicy.shouldHideSyncPlaceholder(CoupleLinkUiStatus.UNLINKED))
    }

    @Test
    fun navCapsuleConfig_encodeDecodeRoundTripsAllFields() {
        val original = NavCapsuleConfig(
            style = NavCapsuleStyle.FLAT_GLASS,
            showLabels = false,
            accentPreset = NavCapsuleAccentPreset.LAVENDER,
            visibleRoutes = setOf("home", "chat", "games", "settings")
        )
        val decoded = NavCapsuleConfig.decode(original.encode())
        assertEquals(NavCapsuleStyle.FLAT_GLASS, decoded.style)
        assertFalse(decoded.showLabels)
        assertEquals(NavCapsuleAccentPreset.LAVENDER, decoded.accentPreset)
        assertEquals(setOf("home", "chat", "games", "settings"), decoded.visibleRoutes)
    }

    @Test
    fun navCapsuleConfig_emptyOrInvalidRoutesFallBackToAllAllowed() {
        val corrupted = NavCapsuleConfig.decode("unknown_style|maybe|unknown_accent|foo,bar")
        assertEquals(NavCapsuleStyle.CAPSULE_3D, corrupted.style)
        assertTrue(corrupted.showLabels)
        assertEquals(NavCapsuleAccentPreset.THEME, corrupted.accentPreset)
        assertTrue(corrupted.visibleRoutes.isEmpty())

        val visibleWithTree = AmorNavPolicy.visibleDestinations(showTree = true, config = corrupted)
        assertEquals(7, visibleWithTree.size)

        val onlyTreeConfig = NavCapsuleConfig(visibleRoutes = setOf("tree"))
        val visibleWithoutTree = AmorNavPolicy.visibleDestinations(showTree = false, config = onlyTreeConfig)
        assertEquals(6, visibleWithoutTree.size)
        assertFalse(NavDestination.TREE in visibleWithoutTree)
    }

    @Test
    fun navCapsuleConfig_toggleRouteNeverLeavesEmptySet() {
        val singleRoute = NavCapsuleConfig(visibleRoutes = setOf("home"))
        val afterToggleOff = singleRoute.toggleRoute("home")
        assertEquals(setOf("home"), afterToggleOff.visibleRoutes)

        val withChat = afterToggleOff.toggleRoute("chat")
        assertEquals(setOf("home", "chat"), withChat.visibleRoutes)

        val backToChat = withChat.toggleRoute("home")
        assertEquals(setOf("chat"), backToChat.visibleRoutes)
    }

    @Test
    fun shouldUseScrollableCapsule_relaxesWidthThresholdWhenLabelsHidden() {
        assertTrue(
            AmorNavPolicy.shouldUseScrollableCapsule(
                availableWidthDp = 315f,
                itemCount = 7,
                fontScale = 1.0f,
                showLabels = true
            )
        )
        assertFalse(
            AmorNavPolicy.shouldUseScrollableCapsule(
                availableWidthDp = 315f,
                itemCount = 7,
                fontScale = 1.0f,
                showLabels = false
            )
        )
        assertFalse(
            AmorNavPolicy.shouldUseScrollableCapsule(
                availableWidthDp = 380f,
                itemCount = 7,
                fontScale = 1.3f,
                showLabels = false
            )
        )
    }
}
