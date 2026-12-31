package com.example.amordiario.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.floatPreferencesKey
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.core.stringSetPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map

private val Context.loveDataStore: DataStore<Preferences> by preferencesDataStore(name = "amor_diario_prefs")

data class NotificationAudioSnapshot(
    val notificationsEnabled: Boolean = true,
    val notificationSoundsEnabled: Boolean = true,
    val vibrationEnabled: Boolean = true,
    val quietModeEnabled: Boolean = false,
    val useSystemRingtone: Boolean = true,
    val soundMuted: Boolean = false
)

data class CustomRemindersConfig(
    val dailyEnabled: Boolean = false,
    val dailyHour: Int = 9,
    val dailyMinute: Int = 0,
    val dailyTitle: String = "",
    val dailyMessage: String = "",
    val dailyLastSentDayKey: String = "",
    val anniversaryEnabled: Boolean = true,
    val anniversaryDaysBefore: Int = 7,
    val anniversaryHour: Int = 9,
    val anniversaryMinute: Int = 0,
    val anniversaryMessage: String = "",
    val anniversaryLastSentKey: String = "",
    val anniversaryDateMillis: Long = 0L,
    val partnerDisplayName: String = ""
)

class LovePreferences(private val context: Context) {

    private object Keys {
        val IS_DARK_MODE = booleanPreferencesKey("is_dark_mode")
        val THEME_PRESET = stringPreferencesKey("theme_preset")
        val COLOR_ACCENT_PRESET = stringPreferencesKey("color_accent_preset")
        val QUIET_MODE_ENABLED = booleanPreferencesKey("quiet_mode_enabled")
        val SOUND_MUTED = booleanPreferencesKey("sound_muted")
        val SOUND_ENABLED = booleanPreferencesKey("sound_enabled")
        val SOUND_VOLUME = floatPreferencesKey("sound_volume")
        val CHRISTMAS_MUSIC_ENABLED = booleanPreferencesKey("christmas_music_enabled")
        val USE_SYSTEM_RINGTONE = booleanPreferencesKey("use_system_ringtone")
        val VIBRATION_ENABLED = booleanPreferencesKey("vibration_enabled")
        val NOTIFICATION_SOUNDS_ENABLED = booleanPreferencesKey("notification_sounds_enabled")
        val NOTIFICATIONS_ENABLED = booleanPreferencesKey("notifications_enabled")
        val NOTIF_HOUR = intPreferencesKey("notif_hour")
        val NOTIF_MINUTE = intPreferencesKey("notif_minute")
        val LAST_NOTIFIED_MSG_ID = stringPreferencesKey("last_notified_msg_id")
        val LAST_NOTIFIED_REQ_ID = stringPreferencesKey("last_notified_req_id")
        val BG_ANIMATIONS_ENABLED = booleanPreferencesKey("bg_animations_enabled")
        val READ_RECEIPTS_ENABLED = booleanPreferencesKey("read_receipts_enabled")
        val BOND_MODE = stringPreferencesKey("bond_mode")
        val FONT_PRESET = stringPreferencesKey("font_preset")
        val APP_LANGUAGE = stringPreferencesKey("app_language")
        val SPECIAL_DATE_LABEL = stringPreferencesKey("special_date_label")
        val SPECIAL_DATE_MILLIS = longPreferencesKey("special_date_millis")
        val GENTLE_STREAK_DAYS_CSV = stringPreferencesKey("gentle_streak_days_csv")
        val TUTORIAL_SEEN_UIDS = stringSetPreferencesKey("tutorial_seen_uids")
        val HOME_GUIDE_DISMISSED_UIDS = stringSetPreferencesKey("home_guide_dismissed_uids")
        val AUTO_SLEEP_ENABLED = booleanPreferencesKey("auto_sleep_enabled")
        val AUTO_SLEEP_WINDOW_START_MIN = intPreferencesKey("auto_sleep_window_start_min")
        val AUTO_SLEEP_WINDOW_END_MIN = intPreferencesKey("auto_sleep_window_end_min")
        val AUTO_SLEEP_CANDIDATE_BED_MS = longPreferencesKey("auto_sleep_candidate_bed_ms")
        val AUTO_SLEEP_PENDING_WAKE_MS = longPreferencesKey("auto_sleep_pending_wake_ms")
        val AUTO_SLEEP_LAST_ACTIVITY_MS = longPreferencesKey("auto_sleep_last_activity_ms")
        val AUTO_SLEEP_LAST_SYNCED_DAY_KEY = stringPreferencesKey("auto_sleep_last_synced_day_key")
        val AUTO_SLEEP_MANUAL_DAY_KEY = stringPreferencesKey("auto_sleep_manual_day_key")
        val AUTO_SLEEP_PENDING_SYNC_DAY_KEY = stringPreferencesKey("auto_sleep_pending_sync_day_key")
        val AUTO_SLEEP_PENDING_SYNC_BED_MIN = intPreferencesKey("auto_sleep_pending_sync_bed_min")
        val AUTO_SLEEP_PENDING_SYNC_WAKE_MIN = intPreferencesKey("auto_sleep_pending_sync_wake_min")
        val AUTO_SLEEP_PENDING_SYNC_NOTE = stringPreferencesKey("auto_sleep_pending_sync_note")
        val AUTO_SLEEP_LAST_SUMMARY = stringPreferencesKey("auto_sleep_last_summary")
        val GAME3D_WEEK_KEY = stringPreferencesKey("game3d_week_key")
        val GAME3D_MY_SCORE = intPreferencesKey("game3d_my_score")
        val GAME3D_PARTNER_SCORE = intPreferencesKey("game3d_partner_score")
        val NIGHT_REMINDER_ENABLED = booleanPreferencesKey("night_reminder_enabled")
        val NIGHT_REMINDER_LAST_DAY = stringPreferencesKey("night_reminder_last_day")
        val AUTO_SLEEP_WINDOW_CUSTOMIZED = booleanPreferencesKey("auto_sleep_window_customized")
        val AUTO_SLEEP_ACTIVITY_HISTORY_CSV = stringPreferencesKey("auto_sleep_activity_history_csv")
        val AUTO_SLEEP_BEDTIME_HISTORY_CSV = stringPreferencesKey("auto_sleep_bedtime_history_csv")
        val WIND_DOWN_SCHEDULED_FOR_MS = longPreferencesKey("wind_down_scheduled_for_ms")
        val WIND_DOWN_SCHEDULED_CYCLE_KEY = stringPreferencesKey("wind_down_scheduled_cycle_key")
        val SNOW_ENABLED = booleanPreferencesKey("snow_enabled")
        val SEASONAL_EFFECTS_ENABLED = booleanPreferencesKey("seasonal_effects_enabled")
        val CHRISTMAS_TREE_CONFIG_CACHE = stringPreferencesKey("christmas_tree_config_cache")
        val CHRISTMAS_GIFTS_CACHE = stringPreferencesKey("christmas_gifts_cache")
        val WEEKLY_GOAL_CACHE = stringPreferencesKey("weekly_goal_cache")
        val CAPSULES_CACHE = stringPreferencesKey("capsules_cache")
        val TREE_TAB_VISIBILITY = stringPreferencesKey("tree_tab_visibility")
        val LAST_PAIRED_COUPLE_ID = stringPreferencesKey("last_paired_couple_id")
        val WATCH_PAIRED = booleanPreferencesKey("watch_paired")
        val WATCH_PAIRED_UID = stringPreferencesKey("watch_paired_uid")
        val WATCH_PAIRED_COUPLE_ID = stringPreferencesKey("watch_paired_couple_id")
        val WATCH_LAST_SYNC_MS = longPreferencesKey("watch_last_sync_ms")
        val PARTNER_AVATAR_BASE64 = stringPreferencesKey("partner_avatar_base64")
        val PARTNER_PHOTO_URL = stringPreferencesKey("partner_photo_url")
        val SELF_AVATAR_BASE64 = stringPreferencesKey("self_avatar_base64")
        val SELF_PHOTO_URL = stringPreferencesKey("self_photo_url")
        val CHAT_BG_PATH = stringPreferencesKey("chat_bg_path")
        val CHAT_BG_PRESET = stringPreferencesKey("chat_bg_preset")
        val CHAT_BG_UPDATED_AT_MS = longPreferencesKey("chat_bg_updated_at_ms")
        val CHAT_BG_AUTHOR_NAME = stringPreferencesKey("chat_bg_author_name")
        val CHAT_OUTBOX_JSON = stringPreferencesKey("chat_outbox_json_v1")
        val VARKA_WINDOW_NUM = longPreferencesKey("varka_window_num_v1")
        val VARKA_OFFSET = intPreferencesKey("varka_offset_v1")
        val VARKA_LAST_SWITCH_MS = longPreferencesKey("varka_last_switch_ms_v1")
        val PET_PENDING_OPS_JSON = stringPreferencesKey("pet_pending_ops_json_v1")
        val APP_VERSION = stringPreferencesKey("app_version")
        val ACTIVE_THEME_ID = stringPreferencesKey("active_theme_id")
        val RELEASE_MIGRATION_CODE = intPreferencesKey("release_migration_code")
        val NAV_CAPSULE_CONFIG = stringPreferencesKey("nav_capsule_config_v1")
        val EASTER_EGG_ENABLED = booleanPreferencesKey("easter_egg_enabled_v1")
        val EASTER_EGG_KEYWORD = stringPreferencesKey("easter_egg_keyword_v1")
        val CUSTOM_DAILY_ENABLED = booleanPreferencesKey("custom_daily_enabled_v1")
        val CUSTOM_DAILY_HOUR = intPreferencesKey("custom_daily_hour_v1")
        val CUSTOM_DAILY_MINUTE = intPreferencesKey("custom_daily_minute_v1")
        val CUSTOM_DAILY_TITLE = stringPreferencesKey("custom_daily_title_v1")
        val CUSTOM_DAILY_MESSAGE = stringPreferencesKey("custom_daily_message_v1")
        val CUSTOM_DAILY_LAST_SENT_DAY = stringPreferencesKey("custom_daily_last_sent_day_v1")
        val CUSTOM_ANNIV_ENABLED = booleanPreferencesKey("custom_anniv_enabled_v1")
        val CUSTOM_ANNIV_DAYS_BEFORE = intPreferencesKey("custom_anniv_days_before_v1")
        val CUSTOM_ANNIV_HOUR = intPreferencesKey("custom_anniv_hour_v1")
        val CUSTOM_ANNIV_MINUTE = intPreferencesKey("custom_anniv_minute_v1")
        val CUSTOM_ANNIV_MESSAGE = stringPreferencesKey("custom_anniv_message_v1")
        val CUSTOM_ANNIV_LAST_SENT_KEY = stringPreferencesKey("custom_anniv_last_sent_key_v1")
        val CUSTOM_ANNIV_DATE_MILLIS = longPreferencesKey("custom_anniv_date_millis_v1")
        val CUSTOM_PARTNER_DISPLAY_NAME = stringPreferencesKey("custom_partner_display_name_v1")
    }

    val appVersionFlow: Flow<String> = context.loveDataStore.data.map { prefs ->
        ReleaseMigrationHelper.sanitizeAppVersion(prefs[Keys.APP_VERSION])
    }

    val activeThemeIdFlow: Flow<String> = context.loveDataStore.data.map { prefs ->
        val darkFallback = prefs[Keys.IS_DARK_MODE] == true
        val candidate = prefs[Keys.ACTIVE_THEME_ID] ?: prefs[Keys.THEME_PRESET]
        ReleaseMigrationHelper.sanitizeThemeId(candidate, darkFallback)
    }

    val themePresetFlow: Flow<AmorThemePreset> = context.loveDataStore.data.map { prefs ->
        val darkFallback = prefs[Keys.IS_DARK_MODE] == true
        val raw = prefs[Keys.ACTIVE_THEME_ID] ?: prefs[Keys.THEME_PRESET]
        val sanitized = ReleaseMigrationHelper.sanitizeThemeId(raw, darkFallback)
        AmorThemePreset.fromKey(sanitized)
            ?: if (darkFallback) AmorThemePreset.STARRY_NIGHT else AmorThemePreset.ROSE_CLASSIC
    }

    val isDarkModeFlow: Flow<Boolean> = themePresetFlow.map { it.isDark }

    val colorAccentPresetFlow: Flow<ColorAccentPreset> = context.loveDataStore.data.map { prefs ->
        ColorAccentPreset.fromKey(prefs[Keys.COLOR_ACCENT_PRESET])
    }

    val quietModeEnabledFlow: Flow<Boolean> = context.loveDataStore.data.map { prefs ->
        prefs[Keys.QUIET_MODE_ENABLED] ?: false
    }

    val soundEnabledFlow: Flow<Boolean> = context.loveDataStore.data.map { prefs ->
        prefs[Keys.SOUND_ENABLED] ?: !(prefs[Keys.SOUND_MUTED] ?: false)
    }

    val soundMutedFlow: Flow<Boolean> = soundEnabledFlow.map { !it }

    val soundVolumeFlow: Flow<Float> = context.loveDataStore.data.map { prefs ->
        (prefs[Keys.SOUND_VOLUME] ?: 0.75f).coerceIn(0f, 1f)
    }

    val christmasMusicEnabledFlow: Flow<Boolean> = context.loveDataStore.data.map { prefs ->
        prefs[Keys.CHRISTMAS_MUSIC_ENABLED] ?: false
    }

    val useSystemRingtoneFlow: Flow<Boolean> = context.loveDataStore.data.map { prefs ->
        prefs[Keys.USE_SYSTEM_RINGTONE] ?: true
    }

    val vibrationEnabledFlow: Flow<Boolean> = context.loveDataStore.data.map { prefs ->
        prefs[Keys.VIBRATION_ENABLED] ?: true
    }

    val notificationSoundsEnabledFlow: Flow<Boolean> = context.loveDataStore.data.map { prefs ->
        prefs[Keys.NOTIFICATION_SOUNDS_ENABLED] ?: true
    }

    val notificationsEnabledFlow: Flow<Boolean> = context.loveDataStore.data.map { prefs ->
        prefs[Keys.NOTIFICATIONS_ENABLED] ?: true
    }

    val notifHourFlow: Flow<Int> = context.loveDataStore.data.map { prefs ->
        prefs[Keys.NOTIF_HOUR] ?: 9
    }

    val notifMinuteFlow: Flow<Int> = context.loveDataStore.data.map { prefs ->
        prefs[Keys.NOTIF_MINUTE] ?: 0
    }

    val lastNotifiedMessageIdFlow: Flow<String> = context.loveDataStore.data.map { prefs ->
        prefs[Keys.LAST_NOTIFIED_MSG_ID] ?: ""
    }

    val lastNotifiedRequestIdFlow: Flow<String> = context.loveDataStore.data.map { prefs ->
        prefs[Keys.LAST_NOTIFIED_REQ_ID] ?: ""
    }

    val bgAnimationsEnabledFlow: Flow<Boolean> = context.loveDataStore.data.map { prefs ->
        prefs[Keys.BG_ANIMATIONS_ENABLED] ?: true
    }

    val readReceiptsEnabledFlow: Flow<Boolean> = context.loveDataStore.data.map { prefs ->
        prefs[Keys.READ_RECEIPTS_ENABLED] ?: true
    }

    val bondModeFlow: Flow<BondMode> = context.loveDataStore.data.map { prefs ->
        BondMode.fromKey(prefs[Keys.BOND_MODE])
    }

    val fontPresetFlow: Flow<AppFontPreset> = context.loveDataStore.data.map { prefs ->
        AppFontPreset.fromKey(prefs[Keys.FONT_PRESET])
    }

    val appLanguageFlow: Flow<AppLanguage> = context.loveDataStore.data.map { prefs ->
        AppLanguage.fromCode(prefs[Keys.APP_LANGUAGE])
    }

    val specialDateLabelFlow: Flow<String> = context.loveDataStore.data.map { prefs ->
        prefs[Keys.SPECIAL_DATE_LABEL] ?: "Cumpleaños especial"
    }

    val specialDateMillisFlow: Flow<Long> = context.loveDataStore.data.map { prefs ->
        prefs[Keys.SPECIAL_DATE_MILLIS] ?: 0L
    }

    val gentleStreakDaysFlow: Flow<Set<String>> = context.loveDataStore.data.map { prefs ->
        prefs[Keys.GENTLE_STREAK_DAYS_CSV].orEmpty()
            .split(",")
            .map { it.trim() }
            .filter { it.length == 10 }
            .toSet()
    }

    fun hasSeenTutorialFlow(uid: String): Flow<Boolean> = context.loveDataStore.data.map { prefs ->
        val cleanUid = uid.trim()
        cleanUid.isNotBlank() && (prefs[Keys.TUTORIAL_SEEN_UIDS]?.contains(cleanUid) == true)
    }

    fun homeGuideDismissedFlow(uid: String): Flow<Boolean> = context.loveDataStore.data.map { prefs ->
        val cleanUid = uid.trim()
        cleanUid.isNotBlank() && (prefs[Keys.HOME_GUIDE_DISMISSED_UIDS]?.contains(cleanUid) == true)
    }

    val autoSleepStateFlow: Flow<AutoSleepTrackerState> = context.loveDataStore.data.map { prefs ->
        mapAutoSleepState(prefs)
    }

    val nightReminderEnabledFlow: Flow<Boolean> = context.loveDataStore.data.map { prefs ->
        prefs[Keys.NIGHT_REMINDER_ENABLED] ?: true
    }

    val snowEnabledFlow: Flow<Boolean> = context.loveDataStore.data.map { prefs ->
        prefs[Keys.SNOW_ENABLED] ?: true
    }

    val seasonalEffectsEnabledFlow: Flow<Boolean> = context.loveDataStore.data.map { prefs ->
        prefs[Keys.SEASONAL_EFFECTS_ENABLED] ?: true
    }

    val treeTabVisibilityFlow: Flow<TreeTabVisibility> = context.loveDataStore.data.map { prefs ->
        TreeTabVisibility.fromKey(prefs[Keys.TREE_TAB_VISIBILITY])
    }

    val cachedChristmasTreeConfigFlow: Flow<ChristmasTreeConfig> = context.loveDataStore.data.map { prefs ->
        ChristmasTreeConfig.decode(prefs[Keys.CHRISTMAS_TREE_CONFIG_CACHE])
    }

    val cachedChristmasGiftsFlow: Flow<List<ChristmasGiftItem>> = context.loveDataStore.data.map { prefs ->
        ChristmasLogic.decodeGiftCacheList(prefs[Keys.CHRISTMAS_GIFTS_CACHE])
    }

    val cachedWeeklyGoalFlow: Flow<WeeklyGoalSummary?> = context.loveDataStore.data.map { prefs ->
        WeeklyGoalSummary.decodeCompact(prefs[Keys.WEEKLY_GOAL_CACHE])
    }

    val cachedCapsulesFlow: Flow<List<CoupleMemoryDoc>> = context.loveDataStore.data.map { prefs ->
        WeeklyRhythmLogic.decodeCapsulesCache(prefs[Keys.CAPSULES_CACHE])
    }

    private fun parseActivityHistory(csv: String?): List<Long> {
        if (csv.isNullOrBlank()) return emptyList()
        return csv.split(",")
            .mapNotNull { it.trim().toLongOrNull()?.takeIf { ts -> ts > 0L } }
            .sorted()
            .takeLast(40)
    }

    private fun mapAutoSleepState(prefs: Preferences): AutoSleepTrackerState {
        val customized = prefs[Keys.AUTO_SLEEP_WINDOW_CUSTOMIZED] ?: false
        val savedWindowStart = prefs[Keys.AUTO_SLEEP_WINDOW_START_MIN]
        val resolvedStart = if (customized && savedWindowStart != null) {
            savedWindowStart.coerceIn(0, 1439)
        } else {
            SleepDetectionLogic.localFallbackBedtimeMinutes()
        }
        return AutoSleepTrackerState(
            enabled = prefs[Keys.AUTO_SLEEP_ENABLED] ?: true,
            windowStartMinutes = resolvedStart,
            windowEndMinutes = (prefs[Keys.AUTO_SLEEP_WINDOW_END_MIN]
                ?: SleepDetectionLogic.DEFAULT_WINDOW_END_MIN).coerceIn(0, 1439),
            windowCustomized = customized,
            recentActivityMillis = parseActivityHistory(prefs[Keys.AUTO_SLEEP_ACTIVITY_HISTORY_CSV]),
            candidateBedMillis = (prefs[Keys.AUTO_SLEEP_CANDIDATE_BED_MS] ?: 0L).coerceAtLeast(0L),
            pendingWakeMillis = (prefs[Keys.AUTO_SLEEP_PENDING_WAKE_MS] ?: 0L).coerceAtLeast(0L),
            lastActivityMillis = (prefs[Keys.AUTO_SLEEP_LAST_ACTIVITY_MS] ?: 0L).coerceAtLeast(0L),
            lastSyncedDayKey = prefs[Keys.AUTO_SLEEP_LAST_SYNCED_DAY_KEY] ?: "",
            manualDayKey = prefs[Keys.AUTO_SLEEP_MANUAL_DAY_KEY] ?: "",
            pendingSyncDayKey = prefs[Keys.AUTO_SLEEP_PENDING_SYNC_DAY_KEY] ?: "",
            pendingSyncBedMinutes = prefs[Keys.AUTO_SLEEP_PENDING_SYNC_BED_MIN] ?: -1,
            pendingSyncWakeMinutes = prefs[Keys.AUTO_SLEEP_PENDING_SYNC_WAKE_MIN] ?: -1,
            pendingSyncNote = prefs[Keys.AUTO_SLEEP_PENDING_SYNC_NOTE] ?: "",
            lastDetectedSummary = prefs[Keys.AUTO_SLEEP_LAST_SUMMARY] ?: ""
        )
    }

    suspend fun readAutoSleepState(): AutoSleepTrackerState {
        return mapAutoSleepState(context.loveDataStore.data.first())
    }

    suspend fun readAudioSnapshot(): NotificationAudioSnapshot {
        val prefs = context.loveDataStore.data.first()
        return NotificationAudioSnapshot(
            notificationsEnabled = prefs[Keys.NOTIFICATIONS_ENABLED] ?: true,
            notificationSoundsEnabled = prefs[Keys.NOTIFICATION_SOUNDS_ENABLED] ?: true,
            vibrationEnabled = prefs[Keys.VIBRATION_ENABLED] ?: true,
            quietModeEnabled = prefs[Keys.QUIET_MODE_ENABLED] ?: false,
            useSystemRingtone = prefs[Keys.USE_SYSTEM_RINGTONE] ?: true,
            soundMuted = prefs[Keys.SOUND_MUTED] ?: false
        )
    }

    suspend fun setThemePreset(preset: AmorThemePreset) {
        context.loveDataStore.edit { prefs ->
            prefs[Keys.THEME_PRESET] = preset.key
            prefs[Keys.ACTIVE_THEME_ID] = preset.key
            prefs[Keys.IS_DARK_MODE] = preset.isDark
        }
    }

    suspend fun migrateToRelease92IfNeeded(buildConfigVersion: String = ReleaseMigrationHelper.CURRENT_RELEASE_VERSION) {
        var shouldClearStaleCache = false
        context.loveDataStore.edit { prefs ->
            val currentMigration = prefs[Keys.RELEASE_MIGRATION_CODE] ?: 0
            val storedVersion = prefs[Keys.APP_VERSION]
            val storedActiveTheme = prefs[Keys.ACTIVE_THEME_ID]
            val storedLegacyTheme = prefs[Keys.THEME_PRESET]
            val darkFallback = prefs[Keys.IS_DARK_MODE] == true

            val needsMigration = currentMigration < ReleaseMigrationHelper.CURRENT_MIGRATION_CODE ||
                storedVersion != buildConfigVersion ||
                ReleaseMigrationHelper.isLegacyVersionPolluted(storedActiveTheme) ||
                ReleaseMigrationHelper.isLegacyVersionPolluted(storedLegacyTheme) ||
                storedActiveTheme.isNullOrBlank()

            if (needsMigration) {
                val cleanThemeId = ReleaseMigrationHelper.sanitizeThemeId(
                    storedActiveTheme ?: storedLegacyTheme,
                    darkFallback
                )
                prefs[Keys.ACTIVE_THEME_ID] = cleanThemeId
                prefs[Keys.THEME_PRESET] = cleanThemeId
                prefs[Keys.APP_VERSION] = buildConfigVersion
                if (currentMigration < ReleaseMigrationHelper.CURRENT_MIGRATION_CODE) {
                    prefs[Keys.RELEASE_MIGRATION_CODE] = ReleaseMigrationHelper.CURRENT_MIGRATION_CODE
                    shouldClearStaleCache = true
                }
            }
        }
        if (shouldClearStaleCache) {
            runCatching {
                val soundsDir = java.io.File(context.cacheDir, "animal_sounds")
                soundsDir.listFiles()
                    ?.filter { it.isFile && it.extension == "tmp" }
                    ?.forEach { it.delete() }
                // Clean obsolete pre-9.2 theme/audio cache dirs if present
                listOf("theme_cache_v74", "legacy_audio_cache").forEach { dirName ->
                    val oldDir = java.io.File(context.cacheDir, dirName)
                    if (oldDir.exists()) oldDir.deleteRecursively()
                }
            }
        }
    }

    suspend fun setColorAccentPreset(accent: ColorAccentPreset) {
        context.loveDataStore.edit { it[Keys.COLOR_ACCENT_PRESET] = accent.key }
    }

    suspend fun setQuietModeEnabled(enabled: Boolean) {
        context.loveDataStore.edit { it[Keys.QUIET_MODE_ENABLED] = enabled }
    }

    suspend fun setDarkMode(enabled: Boolean) {
        context.loveDataStore.edit { prefs ->
            val currentKey = prefs[Keys.ACTIVE_THEME_ID] ?: prefs[Keys.THEME_PRESET]
            val sanitizedKey = ReleaseMigrationHelper.sanitizeThemeId(currentKey, prefs[Keys.IS_DARK_MODE] == true)
            val currentPreset = AmorThemePreset.fromKey(sanitizedKey) ?: AmorThemePreset.ROSE_CLASSIC
            prefs[Keys.IS_DARK_MODE] = enabled
            // Never overwrite special retro theme Fallout/Pip-Boy when confirming dark mode
            if (currentPreset == AmorThemePreset.FALLOUT_VAULT3 && enabled) {
                return@edit
            }
            if (currentPreset.isDark != enabled) {
                val next = if (enabled) AmorThemePreset.STARRY_NIGHT else AmorThemePreset.ROSE_CLASSIC
                prefs[Keys.THEME_PRESET] = next.key
                prefs[Keys.ACTIVE_THEME_ID] = next.key
            }
        }
    }

    suspend fun setSoundEnabled(enabled: Boolean) {
        context.loveDataStore.edit { prefs ->
            prefs[Keys.SOUND_ENABLED] = enabled
            prefs[Keys.SOUND_MUTED] = !enabled
        }
    }

    suspend fun setSoundMuted(muted: Boolean) {
        setSoundEnabled(!muted)
    }

    suspend fun setSoundVolume(volume: Float) {
        context.loveDataStore.edit { it[Keys.SOUND_VOLUME] = volume.coerceIn(0f, 1f) }
    }

    suspend fun setChristmasMusicEnabled(enabled: Boolean) {
        context.loveDataStore.edit { it[Keys.CHRISTMAS_MUSIC_ENABLED] = enabled }
    }

    suspend fun setUseSystemRingtone(enabled: Boolean) {
        context.loveDataStore.edit { it[Keys.USE_SYSTEM_RINGTONE] = enabled }
    }

    suspend fun setVibrationEnabled(enabled: Boolean) {
        context.loveDataStore.edit { it[Keys.VIBRATION_ENABLED] = enabled }
    }

    suspend fun setNotificationSoundsEnabled(enabled: Boolean) {
        context.loveDataStore.edit { it[Keys.NOTIFICATION_SOUNDS_ENABLED] = enabled }
    }

    suspend fun setNotificationSettings(enabled: Boolean, hour: Int, minute: Int) {
        context.loveDataStore.edit { prefs ->
            prefs[Keys.NOTIFICATIONS_ENABLED] = enabled
            prefs[Keys.NOTIF_HOUR] = hour
            prefs[Keys.NOTIF_MINUTE] = minute
        }
    }

    suspend fun setLastNotifiedMessageId(msgId: String) {
        context.loveDataStore.edit { it[Keys.LAST_NOTIFIED_MSG_ID] = msgId }
    }

    suspend fun setLastNotifiedRequestId(reqId: String) {
        context.loveDataStore.edit { it[Keys.LAST_NOTIFIED_REQ_ID] = reqId }
    }

    suspend fun setBgAnimationsEnabled(enabled: Boolean) {
        context.loveDataStore.edit { it[Keys.BG_ANIMATIONS_ENABLED] = enabled }
    }

    suspend fun setReadReceiptsEnabled(enabled: Boolean) {
        context.loveDataStore.edit { it[Keys.READ_RECEIPTS_ENABLED] = enabled }
    }

    suspend fun setBondMode(mode: BondMode) {
        context.loveDataStore.edit { it[Keys.BOND_MODE] = mode.key }
    }

    suspend fun setFontPreset(preset: AppFontPreset) {
        context.loveDataStore.edit { it[Keys.FONT_PRESET] = preset.key }
    }

    suspend fun setAppLanguage(language: AppLanguage) {
        context.loveDataStore.edit { it[Keys.APP_LANGUAGE] = language.code }
    }

    suspend fun setSpecialDate(label: String, millis: Long) {
        context.loveDataStore.edit { prefs ->
            prefs[Keys.SPECIAL_DATE_LABEL] = label.trim().take(40).ifBlank { "Fecha especial" }
            prefs[Keys.SPECIAL_DATE_MILLIS] = millis
        }
    }

    suspend fun recordGentleStreakDay(dayKey: String) {
        if (dayKey.length != 10) return
        context.loveDataStore.edit { prefs ->
            val current = prefs[Keys.GENTLE_STREAK_DAYS_CSV].orEmpty()
                .split(",")
                .map { it.trim() }
                .filter { it.length == 10 }
                .toMutableSet()
            current.add(dayKey)
            val trimmed = current.sorted().takeLast(90)
            prefs[Keys.GENTLE_STREAK_DAYS_CSV] = trimmed.joinToString(",")
        }
    }

    suspend fun markTutorialSeen(uid: String) {
        val cleanUid = uid.trim()
        if (cleanUid.isBlank()) return
        context.loveDataStore.edit { prefs ->
            val updated = (prefs[Keys.TUTORIAL_SEEN_UIDS] ?: emptySet()) + cleanUid
            prefs[Keys.TUTORIAL_SEEN_UIDS] = updated
        }
    }

    suspend fun dismissHomeGuide(uid: String) {
        val cleanUid = uid.trim()
        if (cleanUid.isBlank()) return
        context.loveDataStore.edit { prefs ->
            val updated = (prefs[Keys.HOME_GUIDE_DISMISSED_UIDS] ?: emptySet()) + cleanUid
            prefs[Keys.HOME_GUIDE_DISMISSED_UIDS] = updated
        }
    }

    suspend fun writeAutoSleepState(state: AutoSleepTrackerState) {
        context.loveDataStore.edit { prefs ->
            prefs[Keys.AUTO_SLEEP_ENABLED] = state.enabled
            prefs[Keys.AUTO_SLEEP_WINDOW_START_MIN] = state.windowStartMinutes.coerceIn(0, 1439)
            prefs[Keys.AUTO_SLEEP_WINDOW_END_MIN] = state.windowEndMinutes.coerceIn(0, 1439)
            prefs[Keys.AUTO_SLEEP_CANDIDATE_BED_MS] = state.candidateBedMillis.coerceAtLeast(0L)
            prefs[Keys.AUTO_SLEEP_PENDING_WAKE_MS] = state.pendingWakeMillis.coerceAtLeast(0L)
            prefs[Keys.AUTO_SLEEP_LAST_ACTIVITY_MS] = state.lastActivityMillis.coerceAtLeast(0L)
            prefs[Keys.AUTO_SLEEP_LAST_SYNCED_DAY_KEY] = state.lastSyncedDayKey
            prefs[Keys.AUTO_SLEEP_MANUAL_DAY_KEY] = state.manualDayKey
            prefs[Keys.AUTO_SLEEP_PENDING_SYNC_DAY_KEY] = state.pendingSyncDayKey
            prefs[Keys.AUTO_SLEEP_PENDING_SYNC_BED_MIN] = state.pendingSyncBedMinutes
            prefs[Keys.AUTO_SLEEP_PENDING_SYNC_WAKE_MIN] = state.pendingSyncWakeMinutes
            prefs[Keys.AUTO_SLEEP_PENDING_SYNC_NOTE] = state.pendingSyncNote
            prefs[Keys.AUTO_SLEEP_LAST_SUMMARY] = state.lastDetectedSummary
        }
    }

    suspend fun setAutoSleepEnabled(enabled: Boolean) {
        context.loveDataStore.edit { prefs ->
            prefs[Keys.AUTO_SLEEP_ENABLED] = enabled
            if (!enabled) {
                prefs[Keys.AUTO_SLEEP_CANDIDATE_BED_MS] = 0L
                prefs[Keys.AUTO_SLEEP_PENDING_WAKE_MS] = 0L
                prefs[Keys.AUTO_SLEEP_PENDING_SYNC_DAY_KEY] = ""
                prefs[Keys.AUTO_SLEEP_PENDING_SYNC_BED_MIN] = -1
                prefs[Keys.AUTO_SLEEP_PENDING_SYNC_WAKE_MIN] = -1
                prefs[Keys.AUTO_SLEEP_PENDING_SYNC_NOTE] = ""
            }
        }
    }

    suspend fun setAutoSleepWindow(startMinutes: Int, endMinutes: Int) {
        context.loveDataStore.edit { prefs ->
            prefs[Keys.AUTO_SLEEP_WINDOW_START_MIN] = ((startMinutes % 1440) + 1440) % 1440
            prefs[Keys.AUTO_SLEEP_WINDOW_END_MIN] = ((endMinutes % 1440) + 1440) % 1440
            prefs[Keys.AUTO_SLEEP_WINDOW_CUSTOMIZED] = true
        }
    }

    suspend fun markManualSleepDayKey(dayKey: String) {
        val clean = dayKey.trim()
        if (clean.isBlank()) return
        context.loveDataStore.edit { prefs ->
            prefs[Keys.AUTO_SLEEP_MANUAL_DAY_KEY] = clean
            if (prefs[Keys.AUTO_SLEEP_PENDING_SYNC_DAY_KEY] == clean) {
                prefs[Keys.AUTO_SLEEP_PENDING_SYNC_DAY_KEY] = ""
                prefs[Keys.AUTO_SLEEP_PENDING_SYNC_BED_MIN] = -1
                prefs[Keys.AUTO_SLEEP_PENDING_SYNC_WAKE_MIN] = -1
                prefs[Keys.AUTO_SLEEP_PENDING_SYNC_NOTE] = ""
            }
        }
    }

    suspend fun markAutoSleepSynced(dayKey: String, summary: String) {
        context.loveDataStore.edit { prefs ->
            prefs[Keys.AUTO_SLEEP_LAST_SYNCED_DAY_KEY] = dayKey
            if (summary.isNotBlank()) {
                prefs[Keys.AUTO_SLEEP_LAST_SUMMARY] = summary
            }
            if (prefs[Keys.AUTO_SLEEP_PENDING_SYNC_DAY_KEY] == dayKey) {
                prefs[Keys.AUTO_SLEEP_PENDING_SYNC_DAY_KEY] = ""
                prefs[Keys.AUTO_SLEEP_PENDING_SYNC_BED_MIN] = -1
                prefs[Keys.AUTO_SLEEP_PENDING_SYNC_WAKE_MIN] = -1
                prefs[Keys.AUTO_SLEEP_PENDING_SYNC_NOTE] = ""
            }
        }
    }

    fun game3dScoresFlow(activeWeekKey: String): Flow<Pair<Int, Int>> = context.loveDataStore.data.map { prefs ->
        val storedWeek = prefs[Keys.GAME3D_WEEK_KEY].orEmpty()
        if (storedWeek != activeWeekKey) {
            0 to 0
        } else {
            (prefs[Keys.GAME3D_MY_SCORE] ?: 0).coerceAtLeast(0) to
                (prefs[Keys.GAME3D_PARTNER_SCORE] ?: 0).coerceAtLeast(0)
        }
    }

    suspend fun addGame3dScore(weekKey: String, forMe: Boolean, delta: Int, floorMinScore: Int = 0): Pair<Int, Int> {
        var result = 0 to 0
        context.loveDataStore.edit { prefs ->
            val storedWeek = prefs[Keys.GAME3D_WEEK_KEY].orEmpty()
            val baseMine = if (storedWeek == weekKey) (prefs[Keys.GAME3D_MY_SCORE] ?: 0) else 0
            val basePartner = if (storedWeek == weekKey) (prefs[Keys.GAME3D_PARTNER_SCORE] ?: 0) else 0
            val nextMine = if (forMe) (maxOf(baseMine, floorMinScore) + delta).coerceAtLeast(0) else baseMine
            val nextPartner = if (!forMe) (maxOf(basePartner, floorMinScore) + delta).coerceAtLeast(0) else basePartner
            prefs[Keys.GAME3D_WEEK_KEY] = weekKey
            prefs[Keys.GAME3D_MY_SCORE] = nextMine
            prefs[Keys.GAME3D_PARTNER_SCORE] = nextPartner
            result = nextMine to nextPartner
        }
        return result
    }

    suspend fun setNightReminderEnabled(enabled: Boolean) {
        context.loveDataStore.edit { it[Keys.NIGHT_REMINDER_ENABLED] = enabled }
    }

    suspend fun isNightReminderEnabled(): Boolean {
        val prefs = context.loveDataStore.data.first()
        return prefs[Keys.NIGHT_REMINDER_ENABLED] ?: true
    }

    suspend fun tryMarkNightReminderSent(dayKey: String): Boolean {
        val clean = dayKey.trim()
        if (clean.isBlank()) return false
        var shouldSend = false
        context.loveDataStore.edit { prefs ->
            val last = prefs[Keys.NIGHT_REMINDER_LAST_DAY].orEmpty()
            if (last != clean) {
                prefs[Keys.NIGHT_REMINDER_LAST_DAY] = clean
                shouldSend = true
            }
        }
        return shouldSend
    }

    suspend fun getLastNightReminderCycleKey(): String {
        return context.loveDataStore.data.first()[Keys.NIGHT_REMINDER_LAST_DAY].orEmpty()
    }

    suspend fun recordLocalActivityTimestamp(timestampMillis: Long = System.currentTimeMillis()) {
        if (timestampMillis <= 0L) return
        context.loveDataStore.edit { prefs ->
            val existing = parseActivityHistory(prefs[Keys.AUTO_SLEEP_ACTIVITY_HISTORY_CSV]).toMutableList()
            val last = existing.lastOrNull() ?: 0L
            // Bucket pings by 5 minutes to stay compact and deduplicated
            if (timestampMillis - last >= 5 * 60_000L) {
                existing.add(timestampMillis)
                val cutoff = timestampMillis - 14L * 86_400_000L
                val pruned = existing.filter { it >= cutoff }.takeLast(40)
                prefs[Keys.AUTO_SLEEP_ACTIVITY_HISTORY_CSV] = pruned.joinToString(",")
            }
            prefs[Keys.AUTO_SLEEP_LAST_ACTIVITY_MS] = timestampMillis
        }
    }

    suspend fun recordSleepBedtimeHistory(
        dayKey: String,
        bedTimeMinutes: Int,
        loggedAtMillis: Long
    ) {
        val cleanDay = dayKey.trim()
        if (cleanDay.isBlank() || bedTimeMinutes !in 0..1439) return
        context.loveDataStore.edit { prefs ->
            val current = readSleepBedtimeHistoryInternal(prefs).toMutableList()
            current.removeAll { it.dayKey == cleanDay }
            current.add(
                SleepRecordDoc(
                    id = "hist_$cleanDay",
                    userId = "self",
                    dayKey = cleanDay,
                    bedTimeMinutes = bedTimeMinutes,
                    loggedAtMillis = loggedAtMillis.coerceAtLeast(0L)
                )
            )
            val kept = current.sortedBy { it.loggedAtMillis }.takeLast(14)
            prefs[Keys.AUTO_SLEEP_BEDTIME_HISTORY_CSV] = kept.joinToString(",") {
                "${it.dayKey}:${it.bedTimeMinutes}:${it.loggedAtMillis}"
            }
        }
    }

    private fun readSleepBedtimeHistoryInternal(prefs: Preferences): List<SleepRecordDoc> {
        val raw = prefs[Keys.AUTO_SLEEP_BEDTIME_HISTORY_CSV].orEmpty()
        if (raw.isBlank()) return emptyList()
        return raw.split(",").mapNotNull { entry ->
            val parts = entry.split(":")
            if (parts.size < 3) return@mapNotNull null
            val day = parts[0].trim().takeIf { it.isNotBlank() } ?: return@mapNotNull null
            val bed = parts[1].toIntOrNull()?.takeIf { it in 0..1439 } ?: return@mapNotNull null
            val ts = parts[2].toLongOrNull()?.coerceAtLeast(0L) ?: 0L
            SleepRecordDoc(
                id = "hist_$day",
                userId = "self",
                dayKey = day,
                bedTimeMinutes = bed,
                loggedAtMillis = ts
            )
        }
    }

    suspend fun readSleepBedtimeHistory(): List<SleepRecordDoc> {
        return readSleepBedtimeHistoryInternal(context.loveDataStore.data.first())
    }

    suspend fun saveWindDownSchedule(cycleKey: String, scheduledForMillis: Long) {
        context.loveDataStore.edit { prefs ->
            prefs[Keys.WIND_DOWN_SCHEDULED_CYCLE_KEY] = cycleKey.trim()
            prefs[Keys.WIND_DOWN_SCHEDULED_FOR_MS] = scheduledForMillis.coerceAtLeast(0L)
        }
    }

    suspend fun readWindDownSchedule(): Pair<String, Long> {
        val prefs = context.loveDataStore.data.first()
        return (prefs[Keys.WIND_DOWN_SCHEDULED_CYCLE_KEY].orEmpty()) to
            (prefs[Keys.WIND_DOWN_SCHEDULED_FOR_MS] ?: 0L)
    }

    suspend fun setSnowEnabled(enabled: Boolean) {
        context.loveDataStore.edit { it[Keys.SNOW_ENABLED] = enabled }
    }

    suspend fun setSeasonalEffectsEnabled(enabled: Boolean) {
        context.loveDataStore.edit { it[Keys.SEASONAL_EFFECTS_ENABLED] = enabled }
    }

    suspend fun setTreeTabVisibility(visibility: TreeTabVisibility) {
        context.loveDataStore.edit { it[Keys.TREE_TAB_VISIBILITY] = visibility.key }
    }

    suspend fun cacheChristmasTreeConfig(config: ChristmasTreeConfig) {
        context.loveDataStore.edit { it[Keys.CHRISTMAS_TREE_CONFIG_CACHE] = config.encode() }
    }

    suspend fun cacheChristmasGifts(gifts: List<ChristmasGiftItem>) {
        context.loveDataStore.edit {
            it[Keys.CHRISTMAS_GIFTS_CACHE] = ChristmasLogic.encodeGiftCacheList(gifts)
        }
    }

    suspend fun cacheWeeklyGoal(summary: WeeklyGoalSummary) {
        context.loveDataStore.edit {
            it[Keys.WEEKLY_GOAL_CACHE] = summary.encodeCompact()
        }
    }

    val lastPairedCoupleIdFlow: Flow<String> = context.loveDataStore.data.map { prefs ->
        prefs[Keys.LAST_PAIRED_COUPLE_ID].orEmpty()
    }

    val watchPairedFlow: Flow<Boolean> = context.loveDataStore.data.map { prefs ->
        prefs[Keys.WATCH_PAIRED] ?: false
    }

    val watchPairedUidFlow: Flow<String> = context.loveDataStore.data.map { prefs ->
        prefs[Keys.WATCH_PAIRED_UID].orEmpty()
    }

    val watchPairedCoupleIdFlow: Flow<String> = context.loveDataStore.data.map { prefs ->
        prefs[Keys.WATCH_PAIRED_COUPLE_ID].orEmpty()
    }

    val watchLastSyncMsFlow: Flow<Long> = context.loveDataStore.data.map { prefs ->
        prefs[Keys.WATCH_LAST_SYNC_MS] ?: 0L
    }

    suspend fun saveLastPairedCoupleId(coupleId: String) {
        context.loveDataStore.edit { prefs ->
            prefs[Keys.LAST_PAIRED_COUPLE_ID] = coupleId.trim()
        }
    }

    suspend fun saveWatchLinkState(
        paired: Boolean,
        ownerUid: String,
        coupleId: String,
        syncedAtMs: Long = System.currentTimeMillis()
    ) {
        context.loveDataStore.edit { prefs ->
            prefs[Keys.WATCH_PAIRED] = paired
            prefs[Keys.WATCH_PAIRED_UID] = ownerUid.trim()
            prefs[Keys.WATCH_PAIRED_COUPLE_ID] = coupleId.trim()
            prefs[Keys.WATCH_LAST_SYNC_MS] = syncedAtMs
        }
    }

    suspend fun saveWatchLastSyncMs(syncedAtMs: Long = System.currentTimeMillis()) {
        context.loveDataStore.edit { prefs ->
            prefs[Keys.WATCH_LAST_SYNC_MS] = syncedAtMs
        }
    }

    suspend fun clearWatchLinkState() {
        context.loveDataStore.edit { prefs ->
            prefs[Keys.WATCH_PAIRED] = false
            prefs.remove(Keys.WATCH_PAIRED_UID)
            prefs.remove(Keys.WATCH_PAIRED_COUPLE_ID)
            prefs.remove(Keys.WATCH_LAST_SYNC_MS)
        }
    }

    val cachedPartnerAvatarBase64Flow: Flow<String?> = context.loveDataStore.data.map { prefs ->
        prefs[Keys.PARTNER_AVATAR_BASE64]?.takeIf { it.isNotBlank() }
    }

    val cachedPartnerPhotoUrlFlow: Flow<String?> = context.loveDataStore.data.map { prefs ->
        prefs[Keys.PARTNER_PHOTO_URL]?.takeIf { it.isNotBlank() }
    }

    suspend fun cachePartnerAvatar(avatarBase64: String?, photoUrl: String?) {
        context.loveDataStore.edit { prefs ->
            val safeB64 = avatarBase64?.trim()?.takeIf { it.isNotBlank() && it.length <= 120_000 }
            val safeUrl = photoUrl?.trim()?.take(500)?.ifBlank { null }
            if (safeB64 != null) prefs[Keys.PARTNER_AVATAR_BASE64] = safeB64
            else prefs.remove(Keys.PARTNER_AVATAR_BASE64)
            if (safeUrl != null) prefs[Keys.PARTNER_PHOTO_URL] = safeUrl
            else prefs.remove(Keys.PARTNER_PHOTO_URL)
        }
    }

    val cachedSelfAvatarBase64Flow: Flow<String?> = context.loveDataStore.data.map { prefs ->
        prefs[Keys.SELF_AVATAR_BASE64]?.takeIf { it.isNotBlank() }
    }

    val cachedSelfPhotoUrlFlow: Flow<String?> = context.loveDataStore.data.map { prefs ->
        prefs[Keys.SELF_PHOTO_URL]?.takeIf { it.isNotBlank() }
    }

    suspend fun cacheSelfAvatar(avatarBase64: String?, photoUrl: String?) {
        context.loveDataStore.edit { prefs ->
            val safeB64 = avatarBase64?.trim()?.takeIf { it.isNotBlank() && it.length <= 120_000 }
            val safeUrl = photoUrl?.trim()?.take(500)?.ifBlank { null }
            if (safeB64 != null) prefs[Keys.SELF_AVATAR_BASE64] = safeB64
            else prefs.remove(Keys.SELF_AVATAR_BASE64)
            if (safeUrl != null) prefs[Keys.SELF_PHOTO_URL] = safeUrl
            else prefs.remove(Keys.SELF_PHOTO_URL)
        }
    }

    /**
     * Clears cached room/session artifacts on room switch or sign-out so stale avatars,
     * outbox items, or old pair codes never bleed into a new room or account.
     */
    suspend fun clearSessionAndRoomCaches(
        clearSelfAvatar: Boolean = false,
        clearPairState: Boolean = false
    ) {
        context.loveDataStore.edit { prefs ->
            prefs.remove(Keys.PARTNER_AVATAR_BASE64)
            prefs.remove(Keys.PARTNER_PHOTO_URL)
            prefs.remove(Keys.CHRISTMAS_TREE_CONFIG_CACHE)
            prefs.remove(Keys.CHRISTMAS_GIFTS_CACHE)
            prefs.remove(Keys.WEEKLY_GOAL_CACHE)
            prefs.remove(Keys.CAPSULES_CACHE)
            prefs.remove(Keys.CHAT_BG_PATH)
            prefs.remove(Keys.CHAT_BG_PRESET)
            prefs.remove(Keys.CHAT_BG_UPDATED_AT_MS)
            prefs.remove(Keys.CHAT_BG_AUTHOR_NAME)
            prefs.remove(Keys.CHAT_OUTBOX_JSON)
            prefs.remove(Keys.PET_PENDING_OPS_JSON)
            if (clearSelfAvatar) {
                prefs.remove(Keys.SELF_AVATAR_BASE64)
                prefs.remove(Keys.SELF_PHOTO_URL)
            }
            if (clearPairState) {
                prefs.remove(Keys.LAST_PAIRED_COUPLE_ID)
                prefs.remove(Keys.WATCH_PAIRED)
                prefs.remove(Keys.WATCH_PAIRED_UID)
                prefs.remove(Keys.WATCH_PAIRED_COUPLE_ID)
                prefs.remove(Keys.WATCH_LAST_SYNC_MS)
            }
        }
    }

    /**
     * Full local reset for starting a fresh couple pairing from scratch.
     * Clears DataStore keys, notification dedupe IDs, and local SharedPreferences
     * without forcing or preserving any previous coupleId.
     */
    suspend fun resetAllLocalStateForNewPairing() {
        context.loveDataStore.edit { prefs ->
            prefs.clear()
        }
        runCatching {
            val prefsDir = java.io.File(context.applicationInfo.dataDir, "shared_prefs")
            prefsDir.listFiles()?.forEach { file ->
                if (file.name.endsWith(".xml")) {
                    val name = file.name.removeSuffix(".xml")
                    // Do not touch Firebase Auth / GMS internal persistence files
                    if (!name.startsWith("com.google.firebase.") &&
                        !name.startsWith("com.google.android.gms.") &&
                        !name.startsWith("FirebaseAppHeartBeat") &&
                        name != "${context.packageName}_preferences"
                    ) {
                        context.getSharedPreferences(name, android.content.Context.MODE_PRIVATE)
                            .edit()
                            .clear()
                            .commit()
                    }
                }
            }
        }
    }

    val chatBackgroundPathFlow: Flow<String?> = context.loveDataStore.data.map { prefs ->
        prefs[Keys.CHAT_BG_PATH]?.takeIf { it.isNotBlank() }
    }

    suspend fun setChatBackgroundPath(path: String?) {
        context.loveDataStore.edit { prefs ->
            val clean = path?.trim()?.takeIf { it.isNotBlank() }
            if (clean != null) prefs[Keys.CHAT_BG_PATH] = clean
            else prefs.remove(Keys.CHAT_BG_PATH)
        }
    }

    val chatBackgroundPresetFlow: Flow<String> = context.loveDataStore.data.map { prefs ->
        val raw = prefs[Keys.CHAT_BG_PRESET]?.trim()?.lowercase().orEmpty()
        when (raw) {
            "night", "sunset", "mesh", "custom" -> raw
            else -> if (!prefs[Keys.CHAT_BG_PATH].isNullOrBlank()) "custom" else "default"
        }
    }

    val chatBackgroundUpdatedAtMsFlow: Flow<Long> = context.loveDataStore.data.map { prefs ->
        prefs[Keys.CHAT_BG_UPDATED_AT_MS] ?: 0L
    }

    val chatBackgroundAuthorNameFlow: Flow<String?> = context.loveDataStore.data.map { prefs ->
        prefs[Keys.CHAT_BG_AUTHOR_NAME]?.takeIf { it.isNotBlank() }
    }

    suspend fun setChatBackgroundConfig(
        preset: String,
        updatedAtMs: Long,
        authorName: String?,
        path: String?
    ) {
        context.loveDataStore.edit { prefs ->
            val safePreset = when (preset.trim().lowercase()) {
                "night", "sunset", "mesh", "custom" -> preset.trim().lowercase()
                else -> "default"
            }
            prefs[Keys.CHAT_BG_PRESET] = safePreset
            prefs[Keys.CHAT_BG_UPDATED_AT_MS] = updatedAtMs.coerceAtLeast(0L)
            val safeAuthor = authorName?.trim()?.take(60)?.ifBlank { null }
            if (safeAuthor != null) prefs[Keys.CHAT_BG_AUTHOR_NAME] = safeAuthor
            else prefs.remove(Keys.CHAT_BG_AUTHOR_NAME)
            val cleanPath = path?.trim()?.takeIf { it.isNotBlank() }
            if (safePreset == "custom" && cleanPath != null) prefs[Keys.CHAT_BG_PATH] = cleanPath
            else prefs.remove(Keys.CHAT_BG_PATH)
        }
    }

    suspend fun cacheCapsules(capsules: List<CoupleMemoryDoc>) {
        context.loveDataStore.edit {
            it[Keys.CAPSULES_CACHE] = WeeklyRhythmLogic.encodeCapsulesCache(capsules)
        }
    }

    suspend fun getChatOutboxJson(): String {
        val prefs = context.loveDataStore.data.first()
        return prefs[Keys.CHAT_OUTBOX_JSON].orEmpty()
    }

    suspend fun saveChatOutboxJson(json: String) {
        context.loveDataStore.edit { prefs ->
            val trimmed = json.take(450_000)
            if (trimmed.isBlank() || trimmed == "[]") {
                prefs.remove(Keys.CHAT_OUTBOX_JSON)
            } else {
                prefs[Keys.CHAT_OUTBOX_JSON] = trimmed
            }
        }
    }

    suspend fun readVarkaState(): Triple<Long, Int, Long> {
        val prefs = context.loveDataStore.data.first()
        return Triple(
            prefs[Keys.VARKA_WINDOW_NUM] ?: -1L,
            (prefs[Keys.VARKA_OFFSET] ?: 0).coerceAtLeast(0),
            (prefs[Keys.VARKA_LAST_SWITCH_MS] ?: 0L).coerceAtLeast(0L)
        )
    }

    suspend fun saveVarkaState(windowNum: Long, offset: Int, lastSwitchMs: Long) {
        context.loveDataStore.edit { prefs ->
            prefs[Keys.VARKA_WINDOW_NUM] = windowNum
            prefs[Keys.VARKA_OFFSET] = offset.coerceAtLeast(0)
            prefs[Keys.VARKA_LAST_SWITCH_MS] = lastSwitchMs.coerceAtLeast(0L)
        }
    }

    suspend fun getPendingPetOpsJson(): String {
        val prefs = context.loveDataStore.data.first()
        return prefs[Keys.PET_PENDING_OPS_JSON].orEmpty()
    }

    suspend fun savePendingPetOpsJson(json: String) {
        context.loveDataStore.edit { prefs ->
            val trimmed = json.take(12_000)
            if (trimmed.isBlank() || trimmed == "[]") {
                prefs.remove(Keys.PET_PENDING_OPS_JSON)
            } else {
                prefs[Keys.PET_PENDING_OPS_JSON] = trimmed
            }
        }
    }

    val navCapsuleConfigFlow: Flow<NavCapsuleConfig> = context.loveDataStore.data.map { prefs ->
        NavCapsuleConfig.decode(prefs[Keys.NAV_CAPSULE_CONFIG])
    }

    suspend fun setNavCapsuleConfig(config: NavCapsuleConfig) {
        context.loveDataStore.edit { prefs ->
            prefs[Keys.NAV_CAPSULE_CONFIG] = config.encode()
        }
    }

    val easterEggEnabledFlow: Flow<Boolean> = context.loveDataStore.data.map { prefs ->
        prefs[Keys.EASTER_EGG_ENABLED] ?: false
    }

    val easterEggKeywordFlow: Flow<String> = context.loveDataStore.data.map { prefs ->
        prefs[Keys.EASTER_EGG_KEYWORD]?.trim()?.take(32)?.ifBlank { "tiramisu" } ?: "tiramisu"
    }

    suspend fun setEasterEggEnabled(enabled: Boolean) {
        context.loveDataStore.edit { it[Keys.EASTER_EGG_ENABLED] = enabled }
    }

    suspend fun setEasterEggKeyword(keyword: String) {
        val clean = keyword.trim().take(32).ifBlank { "tiramisu" }
        context.loveDataStore.edit { it[Keys.EASTER_EGG_KEYWORD] = clean }
    }

    val customRemindersFlow: Flow<CustomRemindersConfig> = context.loveDataStore.data.map { prefs ->
        CustomRemindersConfig(
            dailyEnabled = prefs[Keys.CUSTOM_DAILY_ENABLED] ?: false,
            dailyHour = (prefs[Keys.CUSTOM_DAILY_HOUR] ?: 9).coerceIn(0, 23),
            dailyMinute = (prefs[Keys.CUSTOM_DAILY_MINUTE] ?: 0).coerceIn(0, 59),
            dailyTitle = prefs[Keys.CUSTOM_DAILY_TITLE].orEmpty(),
            dailyMessage = prefs[Keys.CUSTOM_DAILY_MESSAGE].orEmpty(),
            dailyLastSentDayKey = prefs[Keys.CUSTOM_DAILY_LAST_SENT_DAY].orEmpty(),
            anniversaryEnabled = prefs[Keys.CUSTOM_ANNIV_ENABLED] ?: true,
            anniversaryDaysBefore = prefs[Keys.CUSTOM_ANNIV_DAYS_BEFORE] ?: 7,
            anniversaryHour = (prefs[Keys.CUSTOM_ANNIV_HOUR] ?: 9).coerceIn(0, 23),
            anniversaryMinute = (prefs[Keys.CUSTOM_ANNIV_MINUTE] ?: 0).coerceIn(0, 59),
            anniversaryMessage = prefs[Keys.CUSTOM_ANNIV_MESSAGE].orEmpty(),
            anniversaryLastSentKey = prefs[Keys.CUSTOM_ANNIV_LAST_SENT_KEY].orEmpty(),
            anniversaryDateMillis = prefs[Keys.CUSTOM_ANNIV_DATE_MILLIS] ?: 0L,
            partnerDisplayName = prefs[Keys.CUSTOM_PARTNER_DISPLAY_NAME].orEmpty()
        )
    }

    suspend fun saveCustomReminders(config: CustomRemindersConfig) {
        context.loveDataStore.edit { prefs ->
            prefs[Keys.CUSTOM_DAILY_ENABLED] = config.dailyEnabled
            prefs[Keys.CUSTOM_DAILY_HOUR] = config.dailyHour.coerceIn(0, 23)
            prefs[Keys.CUSTOM_DAILY_MINUTE] = config.dailyMinute.coerceIn(0, 59)
            prefs[Keys.CUSTOM_DAILY_TITLE] = config.dailyTitle.trim().take(80)
            prefs[Keys.CUSTOM_DAILY_MESSAGE] = config.dailyMessage.trim().take(240)
            prefs[Keys.CUSTOM_ANNIV_ENABLED] = config.anniversaryEnabled
            prefs[Keys.CUSTOM_ANNIV_DAYS_BEFORE] = config.anniversaryDaysBefore.coerceIn(0, 30)
            prefs[Keys.CUSTOM_ANNIV_HOUR] = config.anniversaryHour.coerceIn(0, 23)
            prefs[Keys.CUSTOM_ANNIV_MINUTE] = config.anniversaryMinute.coerceIn(0, 59)
            prefs[Keys.CUSTOM_ANNIV_MESSAGE] = config.anniversaryMessage.trim().take(240)
            if (config.anniversaryDateMillis > 0L) {
                prefs[Keys.CUSTOM_ANNIV_DATE_MILLIS] = config.anniversaryDateMillis
            }
            if (config.partnerDisplayName.isNotBlank()) {
                prefs[Keys.CUSTOM_PARTNER_DISPLAY_NAME] = config.partnerDisplayName.trim().take(60)
            }
        }
    }

    suspend fun updateCustomReminderProfileCache(anniversaryMillis: Long, partnerName: String) {
        context.loveDataStore.edit { prefs ->
            if (anniversaryMillis > 0L) {
                prefs[Keys.CUSTOM_ANNIV_DATE_MILLIS] = anniversaryMillis
            }
            val cleanName = partnerName.trim().take(60)
            if (cleanName.isNotBlank()) {
                prefs[Keys.CUSTOM_PARTNER_DISPLAY_NAME] = cleanName
            }
        }
    }

    suspend fun markDailyReminderSent(dayKey: String) {
        context.loveDataStore.edit { it[Keys.CUSTOM_DAILY_LAST_SENT_DAY] = dayKey }
    }

    suspend fun markAnniversaryReminderSent(key: String) {
        context.loveDataStore.edit { it[Keys.CUSTOM_ANNIV_LAST_SENT_KEY] = key }
    }
}
