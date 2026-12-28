package com.example.amordiario.data

/**
 * Visual style presets for the customizable Android bottom navigation capsule.
 */
enum class NavCapsuleStyle(val key: String, val label: String) {
    CAPSULE_3D("capsule_3d", "Cápsula 3D"),
    FLAT_GLASS("flat_glass", "Cristal plano"),
    COMPACT("compact", "Compacto");

    companion object {
        fun fromKey(raw: String?): NavCapsuleStyle =
            entries.firstOrNull { it.key.equals(raw?.trim(), ignoreCase = true) } ?: CAPSULE_3D
    }
}

/**
 * Accent color overrides for the active pill inside `AmorNavCapsule3D`.
 */
enum class NavCapsuleAccentPreset(val key: String, val label: String, val colorArgb: Long?) {
    THEME("theme", "Tema", null),
    ROSE("rose", "Rosa", 0xFFE91E63L),
    LAVENDER("lavender", "Lavanda", 0xFF8B5CF6L),
    OCEAN("ocean", "Océano", 0xFF0EA5E9L),
    MINT("mint", "Menta", 0xFF10B981L),
    GOLD("gold", "Dorado", 0xFFF59E0BL);

    companion object {
        fun fromKey(raw: String?): NavCapsuleAccentPreset =
            entries.firstOrNull { it.key.equals(raw?.trim(), ignoreCase = true) } ?: THEME
    }
}

/**
 * DataStore-persisted customization config for `AmorNavCapsule3D`.
 * Uses pure Kotlin string encoding so JVM unit tests run without Android stubs.
 */
data class NavCapsuleConfig(
    val style: NavCapsuleStyle = NavCapsuleStyle.CAPSULE_3D,
    val showLabels: Boolean = true,
    val accentPreset: NavCapsuleAccentPreset = NavCapsuleAccentPreset.THEME,
    val visibleRoutes: Set<String> = emptySet()
) {
    fun normalizedVisibleRoutes(allowedRoutes: Set<String> = ALL_ROUTE_IDS): Set<String> {
        val safeAllowed = if (allowedRoutes.isEmpty()) ALL_ROUTE_IDS else allowedRoutes
        val filtered = visibleRoutes
            .map { it.trim().lowercase() }
            .filter { it in safeAllowed }
            .toSet()
        return if (filtered.isEmpty()) safeAllowed else filtered
    }

    fun toggleRoute(routeId: String, allowedRoutes: Set<String> = ALL_ROUTE_IDS): NavCapsuleConfig {
        val key = routeId.trim().lowercase()
        val current = normalizedVisibleRoutes(allowedRoutes)
        val updated = if (key in current) {
            val removed = current - key
            // Never persist an empty visibleRoutes set
            if (removed.isEmpty()) current else removed
        } else {
            current + key
        }
        return copy(visibleRoutes = updated)
    }

    fun encode(): String {
        val routesCsv = visibleRoutes
            .map { it.trim().lowercase() }
            .filter { it.isNotBlank() && it in ALL_ROUTE_IDS }
            .distinct()
            .sorted()
            .joinToString(",")
        return "${style.key}|${if (showLabels) "1" else "0"}|${accentPreset.key}|$routesCsv"
    }

    companion object {
        val ALL_ROUTE_IDS: Set<String> = setOf(
            "home",
            "distance",
            "chat",
            "tree",
            "games",
            "our_love",
            "settings"
        )

        fun decode(raw: String?): NavCapsuleConfig {
            if (raw.isNullOrBlank()) return NavCapsuleConfig()
            val parts = raw.split("|", limit = 4)
            val style = NavCapsuleStyle.fromKey(parts.getOrNull(0))
            val showLabels = when (parts.getOrNull(1)?.trim()) {
                "0", "false" -> false
                else -> true
            }
            val accent = NavCapsuleAccentPreset.fromKey(parts.getOrNull(2))
            val routesRaw = parts.getOrNull(3).orEmpty()
            val parsedRoutes = routesRaw
                .split(",")
                .map { it.trim().lowercase() }
                .filter { it in ALL_ROUTE_IDS }
                .toSet()
            return NavCapsuleConfig(
                style = style,
                showLabels = showLabels,
                accentPreset = accent,
                visibleRoutes = parsedRoutes
            )
        }
    }
}
