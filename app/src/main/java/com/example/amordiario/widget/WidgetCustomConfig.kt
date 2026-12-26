package com.example.amordiario.widget

enum class WidgetStylePreset(val key: String, val label: String, val emoji: String) {
    FOLLOW_APP("follow_app", "Tema app", "✨"),
    ROMANTIC_ROSE("romantic_rose", "Rosa", "💕"),
    SOFT_CREAM("soft_cream", "Crema", "🤍"),
    STARRY_NIGHT("starry_night", "Noche", "🌙"),
    OCEAN_GLASS("ocean_glass", "Cristal", "🌊"),
    POLAROID_WARM("polaroid_warm", "Polaroid", "📸");

    companion object {
        fun fromKey(key: String?): WidgetStylePreset =
            entries.firstOrNull { it.key == key } ?: FOLLOW_APP
    }
}

enum class WidgetPhotoLayout(val key: String, val label: String) {
    PHOTO_BACKGROUND("photo_bg", "Foto fondo"),
    POLAROID_CARD("polaroid", "Polaroid"),
    DUAL_AVATAR_COUNTER("dual_avatar", "Dúo + días");

    companion object {
        fun fromKey(key: String?): WidgetPhotoLayout =
            entries.firstOrNull { it.key == key } ?: PHOTO_BACKGROUND
    }
}

enum class WidgetCornerPreset(val key: String, val label: String, val radiusDp: Int) {
    CLASSIC("classic", "Clásico", 10),
    SOFT("soft", "Suave", 18),
    ROUNDED("rounded", "Redondeado", 26);

    companion object {
        fun fromKey(key: String?): WidgetCornerPreset =
            entries.firstOrNull { it.key == key } ?: ROUNDED
    }
}

data class WidgetPaletteTokens(
    val outerBgArgb: Long,
    val cardBgArgb: Long,
    val borderArgb: Long,
    val primaryArgb: Long,
    val onPrimaryArgb: Long,
    val titleArgb: Long,
    val bodyArgb: Long,
    val chipBgArgb: Long,
    val chipTextArgb: Long,
    val scrimArgb: Long,
    val polaroidFrameArgb: Long,
    val isDark: Boolean,
    val isGlass: Boolean
)

data class WidgetCustomConfig(
    val stylePreset: WidgetStylePreset = WidgetStylePreset.FOLLOW_APP,
    val photoLayout: WidgetPhotoLayout = WidgetPhotoLayout.PHOTO_BACKGROUND,
    val cornerPreset: WidgetCornerPreset = WidgetCornerPreset.ROUNDED,
    val customTitle: String = "",
    val customCaption: String = "",
    val showDaysCounter: Boolean = true,
    val showStartDate: Boolean = true,
    val showReunionCountdown: Boolean = true,
    val showHeartIcon: Boolean = true,
    val showPartnerMood: Boolean = true,
    val overlayAlpha: Float = DEFAULT_OVERLAY_ALPHA,
    val photoUpdatedAtMs: Long = 0L,
    val secondaryPhotoUpdatedAtMs: Long = 0L
) {
    companion object {
        const val MIN_OVERLAY_ALPHA = 0.15f
        const val MAX_OVERLAY_ALPHA = 0.72f
        const val DEFAULT_OVERLAY_ALPHA = 0.40f
        const val MAX_TITLE_LEN = 36
        const val MAX_CAPTION_LEN = 48

        fun clampOverlayAlpha(value: Float): Float {
            if (value.isNaN()) return DEFAULT_OVERLAY_ALPHA
            return value.coerceIn(MIN_OVERLAY_ALPHA, MAX_OVERLAY_ALPHA)
        }

        fun sanitizeText(value: String, maxLen: Int): String =
            value.replace('\n', ' ')
                .replace('\r', ' ')
                .replace('=', ' ')
                .trim()
                .take(maxLen)

        fun normalize(config: WidgetCustomConfig): WidgetCustomConfig = config.copy(
            customTitle = sanitizeText(config.customTitle, MAX_TITLE_LEN),
            customCaption = sanitizeText(config.customCaption, MAX_CAPTION_LEN),
            overlayAlpha = clampOverlayAlpha(config.overlayAlpha),
            photoUpdatedAtMs = config.photoUpdatedAtMs.coerceAtLeast(0L),
            secondaryPhotoUpdatedAtMs = config.secondaryPhotoUpdatedAtMs.coerceAtLeast(0L)
        )

        fun encode(config: WidgetCustomConfig): String {
            val clean = normalize(config)
            val lines = listOf(
                "style=${clean.stylePreset.key}",
                "layout=${clean.photoLayout.key}",
                "corner=${clean.cornerPreset.key}",
                "title=${clean.customTitle}",
                "caption=${clean.customCaption}",
                "showDays=${clean.showDaysCounter}",
                "showStart=${clean.showStartDate}",
                "showReunion=${clean.showReunionCountdown}",
                "showHeart=${clean.showHeartIcon}",
                "showMood=${clean.showPartnerMood}",
                "overlay=${clean.overlayAlpha}",
                "photoAt=${clean.photoUpdatedAtMs}",
                "photo2At=${clean.secondaryPhotoUpdatedAtMs}"
            )
            return lines.joinToString("\n")
        }

        fun decode(raw: String?): WidgetCustomConfig {
            if (raw.isNullOrBlank()) return WidgetCustomConfig()
            val map = mutableMapOf<String, String>()
            raw.lineSequence().forEach { line ->
                val idx = line.indexOf('=')
                if (idx > 0) {
                    val key = line.substring(0, idx).trim()
                    val value = line.substring(idx + 1)
                    map[key] = value
                }
            }
            return normalize(
                WidgetCustomConfig(
                    stylePreset = WidgetStylePreset.fromKey(map["style"]),
                    photoLayout = WidgetPhotoLayout.fromKey(map["layout"]),
                    cornerPreset = WidgetCornerPreset.fromKey(map["corner"]),
                    customTitle = map["title"].orEmpty(),
                    customCaption = map["caption"].orEmpty(),
                    showDaysCounter = map["showDays"]?.toBooleanStrictOrNull() ?: true,
                    showStartDate = map["showStart"]?.toBooleanStrictOrNull() ?: true,
                    showReunionCountdown = map["showReunion"]?.toBooleanStrictOrNull() ?: true,
                    showHeartIcon = map["showHeart"]?.toBooleanStrictOrNull() ?: true,
                    showPartnerMood = map["showMood"]?.toBooleanStrictOrNull() ?: true,
                    overlayAlpha = map["overlay"]?.toFloatOrNull() ?: DEFAULT_OVERLAY_ALPHA,
                    photoUpdatedAtMs = map["photoAt"]?.toLongOrNull() ?: 0L,
                    secondaryPhotoUpdatedAtMs = map["photo2At"]?.toLongOrNull() ?: 0L
                )
            )
        }

        fun effectiveTitle(
            config: WidgetCustomConfig,
            fallbackCoupleTitle: String,
            isLoggedIn: Boolean
        ): String {
            if (!isLoggedIn) return "Amor Diario"
            val custom = config.customTitle.trim()
            val base = if (custom.isNotEmpty()) custom else fallbackCoupleTitle.trim().ifBlank { "Amor Diario" }
            if (!config.showHeartIcon) {
                return base.replace("💖", "").replace("❤️", "").replace("💕", "").trim().ifBlank { "Amor Diario" }
            }
            return if (base.contains("💖") || base.contains("❤️") || base.contains("💕")) {
                base
            } else {
                "💖 $base"
            }
        }

        fun effectiveDaysNumber(
            exactDays: Long,
            isLoggedIn: Boolean,
            hasCouple: Boolean
        ): String = if (isLoggedIn && hasCouple) exactDays.coerceAtLeast(1L).toString() else "0"

        fun effectiveDaysUnit(
            exactDays: Long,
            isLoggedIn: Boolean,
            hasCouple: Boolean,
            bondMode: String,
            showHeart: Boolean
        ): String {
            val sparkle = if (showHeart) " ✨" else ""
            if (!isLoggedIn || !hasCouple) return "días por contar$sparkle"
            val days = exactDays.coerceAtLeast(1L)
            return if (bondMode == "friends") {
                if (days == 1L) "día conectados$sparkle" else "días conectados$sparkle"
            } else {
                if (days == 1L) "día juntos$sparkle" else "días juntos$sparkle"
            }
        }

        fun effectiveFooterLine(
            config: WidgetCustomConfig,
            sinceText: String,
            isLoggedIn: Boolean,
            hasCouple: Boolean
        ): String {
            if (!isLoggedIn) return "Toca para iniciar sesión"
            if (!hasCouple) return "Vincula a tu pareja en la app"
            val custom = config.customCaption.trim()
            if (custom.isNotEmpty()) return custom
            if (!config.showStartDate) return ""
            return sinceText.trim()
        }

        fun effectiveReunionBadge(
            config: WidgetCustomConfig,
            reunionBadge: String,
            isLoggedIn: Boolean,
            hasCouple: Boolean
        ): String {
            if (!config.showReunionCountdown) return ""
            if (!isLoggedIn || !hasCouple) return ""
            return reunionBadge.trim()
        }

        fun resolvePalette(preset: WidgetStylePreset, themeKey: String): WidgetPaletteTokens {
            return when (preset) {
                WidgetStylePreset.ROMANTIC_ROSE -> WidgetPaletteTokens(
                    outerBgArgb = 0xFFFFEEF4L,
                    cardBgArgb = 0xE6FFFFFFL,
                    borderArgb = 0xFFF48FB1L,
                    primaryArgb = 0xFFD81B60L,
                    onPrimaryArgb = 0xFFFFFFFFL,
                    titleArgb = 0xFF6B1037L,
                    bodyArgb = 0xFF7A445BL,
                    chipBgArgb = 0xFFFFD6E5L,
                    chipTextArgb = 0xFFAD1457L,
                    scrimArgb = 0xFF280B1AL,
                    polaroidFrameArgb = 0xFFFFFFFFL,
                    isDark = false,
                    isGlass = false
                )
                WidgetStylePreset.SOFT_CREAM -> WidgetPaletteTokens(
                    outerBgArgb = 0xFFFFF8EFL,
                    cardBgArgb = 0xF2FFFFFFL,
                    borderArgb = 0xFFE6CFC0L,
                    primaryArgb = 0xFFB85C69L,
                    onPrimaryArgb = 0xFFFFFFFFL,
                    titleArgb = 0xFF4A2E2EL,
                    bodyArgb = 0xFF7A5A58L,
                    chipBgArgb = 0xFFF7E5DAL,
                    chipTextArgb = 0xFF8C414CL,
                    scrimArgb = 0xFF241614L,
                    polaroidFrameArgb = 0xFFFFFCF7L,
                    isDark = false,
                    isGlass = false
                )
                WidgetStylePreset.STARRY_NIGHT -> WidgetPaletteTokens(
                    outerBgArgb = 0xFF14182BL,
                    cardBgArgb = 0xE0212744L,
                    borderArgb = 0x66A5B4FCL,
                    primaryArgb = 0xFFFF8FABL,
                    onPrimaryArgb = 0xFF1B1020L,
                    titleArgb = 0xFFF8FAFCL,
                    bodyArgb = 0xFFCBD5E1L,
                    chipBgArgb = 0xFF2B3258L,
                    chipTextArgb = 0xFFE0E7FFL,
                    scrimArgb = 0xFF0A0D1AL,
                    polaroidFrameArgb = 0xFF20253CL,
                    isDark = true,
                    isGlass = false
                )
                WidgetStylePreset.OCEAN_GLASS -> WidgetPaletteTokens(
                    outerBgArgb = 0xDCEAF6FFL,
                    cardBgArgb = 0xCCFFFFFFL,
                    borderArgb = 0xFAFFFFFFL,
                    primaryArgb = 0xFF0284C7L,
                    onPrimaryArgb = 0xFFFFFFFFL,
                    titleArgb = 0xFF0F2942L,
                    bodyArgb = 0xFF335573L,
                    chipBgArgb = 0xD8DDF2FFL,
                    chipTextArgb = 0xFF0369A1L,
                    scrimArgb = 0xFF082038L,
                    polaroidFrameArgb = 0xF2FFFFFFL,
                    isDark = false,
                    isGlass = true
                )
                WidgetStylePreset.POLAROID_WARM -> WidgetPaletteTokens(
                    outerBgArgb = 0xFFFFFCF6L,
                    cardBgArgb = 0xFFFFFFFFL,
                    borderArgb = 0xFFE0D4C8L,
                    primaryArgb = 0xFFC2185BL,
                    onPrimaryArgb = 0xFFFFFFFFL,
                    titleArgb = 0xFF2D2226L,
                    bodyArgb = 0xFF6B5B60L,
                    chipBgArgb = 0xFFFCE4ECL,
                    chipTextArgb = 0xFFAD1457L,
                    scrimArgb = 0xFF1C1317L,
                    polaroidFrameArgb = 0xFFFFFDF9L,
                    isDark = false,
                    isGlass = false
                )
                WidgetStylePreset.FOLLOW_APP -> resolveFromThemeKey(themeKey)
            }
        }

        private fun resolveFromThemeKey(themeKey: String): WidgetPaletteTokens {
            return when (themeKey) {
                "liquid_glass" -> resolvePalette(WidgetStylePreset.OCEAN_GLASS, themeKey)
                "starry_night", "aurora_borealis" -> resolvePalette(WidgetStylePreset.STARRY_NIGHT, themeKey)
                "fallout_vault3" -> WidgetPaletteTokens(
                    outerBgArgb = 0xFF0B170BL,
                    cardBgArgb = 0xE6132613L,
                    borderArgb = 0x884AF626L,
                    primaryArgb = 0xFF4AF626L,
                    onPrimaryArgb = 0xFF041D02L,
                    titleArgb = 0xFFD9FFD0L,
                    bodyArgb = 0xFF8BE878L,
                    chipBgArgb = 0xFF193C18L,
                    chipTextArgb = 0xFFAAFF8CL,
                    scrimArgb = 0xFF040D04L,
                    polaroidFrameArgb = 0xFF142814L,
                    isDark = true,
                    isGlass = false
                )
                "pokedex_trainer", "fallout_vault4", "minecraft_craft", "fortnite_pulse", "dark_obsidian", "velvet_noir" ->
                    resolvePalette(WidgetStylePreset.STARRY_NIGHT, themeKey)
                else -> resolvePalette(WidgetStylePreset.ROMANTIC_ROSE, themeKey)
            }
        }
    }
}
