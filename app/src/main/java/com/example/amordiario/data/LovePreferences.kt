package com.example.amordiario.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.loveDataStore: DataStore<Preferences> by preferencesDataStore(name = "amor_diario_prefs")

class LovePreferences(private val context: Context) {

    private object Keys {
        val IS_DARK_MODE = booleanPreferencesKey("is_dark_mode")
        val THEME_PRESET = stringPreferencesKey("theme_preset")
        val SOUND_MUTED = booleanPreferencesKey("sound_muted")
        val NOTIFICATIONS_ENABLED = booleanPreferencesKey("notifications_enabled")
        val NOTIF_HOUR = intPreferencesKey("notif_hour")
        val NOTIF_MINUTE = intPreferencesKey("notif_minute")
        val LAST_NOTIFIED_MSG_ID = stringPreferencesKey("last_notified_msg_id")
        val LAST_NOTIFIED_REQ_ID = stringPreferencesKey("last_notified_req_id")
        val BG_ANIMATIONS_ENABLED = booleanPreferencesKey("bg_animations_enabled")
        val READ_RECEIPTS_ENABLED = booleanPreferencesKey("read_receipts_enabled")
        val BOND_MODE = stringPreferencesKey("bond_mode")
        val FONT_PRESET = stringPreferencesKey("font_preset")
    }

    val themePresetFlow: Flow<AmorThemePreset> = context.loveDataStore.data.map { prefs ->
        val raw = prefs[Keys.THEME_PRESET]
        AmorThemePreset.fromKey(raw)
            ?: if (prefs[Keys.IS_DARK_MODE] == true) AmorThemePreset.STARRY_NIGHT else AmorThemePreset.ROSE_CLASSIC
    }

    val isDarkModeFlow: Flow<Boolean> = themePresetFlow.map { it.isDark }

    val soundMutedFlow: Flow<Boolean> = context.loveDataStore.data.map { prefs ->
        prefs[Keys.SOUND_MUTED] ?: false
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

    suspend fun setThemePreset(preset: AmorThemePreset) {
        context.loveDataStore.edit { prefs ->
            prefs[Keys.THEME_PRESET] = preset.key
            prefs[Keys.IS_DARK_MODE] = preset.isDark
        }
    }

    suspend fun setDarkMode(enabled: Boolean) {
        setThemePreset(if (enabled) AmorThemePreset.STARRY_NIGHT else AmorThemePreset.ROSE_CLASSIC)
    }

    suspend fun setSoundMuted(muted: Boolean) {
        context.loveDataStore.edit { it[Keys.SOUND_MUTED] = muted }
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
}
