package com.example.amordiario.data

/**
 * Separates app release version ("9.2") from activeThemeId and sanitizes any
 * legacy "7.4" / version-polluted values stored in DataStore or Firestore caches.
 */
object ReleaseMigrationHelper {
    const val CURRENT_RELEASE_VERSION = "9.2"
    const val CURRENT_MIGRATION_CODE = 92

    private val LEGACY_VERSION_MARKERS = listOf("7.4", "v7.4", "7_4")

    fun isLegacyVersionPolluted(raw: String?): Boolean {
        val value = raw?.trim()?.lowercase().orEmpty()
        if (value.isBlank()) return false
        return LEGACY_VERSION_MARKERS.any { value == it || value.contains(it) }
    }

    fun sanitizeThemeId(rawThemeId: String?, isDarkFallback: Boolean): String {
        val trimmed = rawThemeId?.trim().orEmpty()
        if (trimmed.isBlank() || isLegacyVersionPolluted(trimmed)) {
            return if (isDarkFallback) {
                AmorThemePreset.STARRY_NIGHT.key
            } else {
                AmorThemePreset.ROSE_CLASSIC.key
            }
        }
        return AmorThemePreset.fromKey(trimmed)?.key
            ?: if (isDarkFallback) {
                AmorThemePreset.STARRY_NIGHT.key
            } else {
                AmorThemePreset.ROSE_CLASSIC.key
            }
    }

    fun sanitizeAppVersion(rawVersion: String?, buildConfigVersion: String = CURRENT_RELEASE_VERSION): String {
        val trimmed = rawVersion?.trim().orEmpty()
        return if (trimmed.isBlank() || isLegacyVersionPolluted(trimmed) || trimmed != buildConfigVersion) {
            buildConfigVersion
        } else {
            trimmed
        }
    }
}
