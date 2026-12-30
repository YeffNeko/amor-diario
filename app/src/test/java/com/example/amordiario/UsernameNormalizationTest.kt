package com.example.amordiario

import com.example.amordiario.data.HandleHelper
import com.example.amordiario.data.UserProfileDoc
import com.example.amordiario.data.UsernameHelper
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class UsernameNormalizationTest {

    @Test
    fun normalize_stripsSpacesMultipleAtAccentsAndLowercases() {
        assertEquals("jeff.test", UsernameHelper.normalize("  @@Jeff.Test  "))
        assertEquals("lenna_26", UsernameHelper.normalize("  @Lenna _ 26 "))
        assertEquals("jose.amor", UsernameHelper.normalize("@José.Amór"))
        assertEquals("", UsernameHelper.normalize("  @@@   "))
    }

    @Test
    fun validationError_acceptsValidAndRejectsInvalidHandles() {
        assertNull(UsernameHelper.validationError("  @@Jeff.26_ok "))
        assertNull(UsernameHelper.validationError("lenna"))
        assertNotNull(UsernameHelper.validationError(""))
        assertNotNull(UsernameHelper.validationError("ab"))
        assertNotNull(UsernameHelper.validationError("."))
        assertNotNull(UsernameHelper.validationError(".."))
        assertNotNull(UsernameHelper.validationError("jeff!amor"))
        assertNotNull(UsernameHelper.validationError("a".repeat(21)))
    }

    @Test
    fun sanitizeFallback_removesInvalidCharsTrimsDotsAndCapsLength() {
        assertEquals("jeff26_ok", UsernameHelper.sanitizeFallback("  @..Jeff!26_ok.. "))
        assertEquals("a".repeat(20), UsernameHelper.sanitizeFallback("@" + "A".repeat(30)))
    }

    @Test
    fun isValidFormat_matchesFirestoreRules() {
        assertTrue(UsernameHelper.isValidFormat("jeff.26_ok"))
        assertTrue(UsernameHelper.isValidFormat("abc"))
        assertFalse(UsernameHelper.isValidFormat("ab"))
        assertFalse(UsernameHelper.isValidFormat("@jeff"))
        assertFalse(UsernameHelper.isValidFormat("Jeff"))
        assertFalse(UsernameHelper.isValidFormat(".."))
        assertFalse(UsernameHelper.isValidFormat("."))
        assertFalse(UsernameHelper.isValidFormat("a".repeat(21)))
    }

    @Test
    fun handleHelper_formatsCleanLowercaseDisplayWithoutDoubleAt() {
        assertEquals("@jeff.test", HandleHelper.formatHandleDisplay("  @@Jeff.Test  "))
        assertEquals("@lenna_26", HandleHelper.formatHandleDisplay("lenna_26"))
        assertEquals("uid:atDTyPEu", HandleHelper.formatHandleDisplay("uid:atDTyPEu"))
        assertEquals("", HandleHelper.formatHandleDisplay("   "))
        assertEquals("jefftest", HandleHelper.normalizeHandleKey("  @@Jéff.Test  "))
        assertTrue(HandleHelper.buildDefaultHandleCandidate("José María", "uid12345").all { it.isLowerCase() || it.isDigit() })
    }

    @Test
    fun userProfileDoc_readsFromUsernameUsernameLowerHandleOrHandleKey() {
        val fromUsernameLower = UserProfileDoc(username = "", usernameLower = "@Lenna.26", handle = "")
        assertEquals("lenna.26", fromUsernameLower.effectiveNormalizedUsername())
        assertEquals("@lenna.26", fromUsernameLower.effectiveHandleDisplay())

        val fromDirtyHandle = UserProfileDoc(username = "", usernameLower = "", handle = "  @@JEFF.Test ")
        assertEquals("jeff.test", fromDirtyHandle.effectiveNormalizedUsername())
        assertEquals("@jeff.test", fromDirtyHandle.effectiveHandleDisplay())

        val fromLegacyKey = UserProfileDoc(username = "", usernameLower = "", handle = "@", handleKey = "Amor_26")
        assertEquals("amor_26", fromLegacyKey.effectiveNormalizedUsername())
        assertEquals("@amor_26", fromLegacyKey.effectiveHandleDisplay())

        val empty = UserProfileDoc(username = "", usernameLower = "", handle = "   ", handleKey = "")
        assertEquals("", empty.effectiveNormalizedUsername())
        assertEquals("", empty.effectiveHandleDisplay())
    }
}
