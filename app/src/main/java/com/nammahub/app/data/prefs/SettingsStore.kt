package com.nammahub.app.data.prefs

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "namma_hub_settings")

data class AppSettings(
    val activeUserId: Long = 0L,
    val language: String = "en",
    val themeMode: String = "system",
    val notificationsEnabled: Boolean = true,
    val adsConsent: String = "unknown",
    val openAdLastShown: Long = 0L,
    val interstitialLastShown: Long = 0L,
    val toolOpenCount: Int = 0,
    val rewardedLastShown: Long = 0L,
    val lastProfileTaskClaim: Long = 0L,
    val quizStreak: Int = 0
)

class SettingsStore(private val context: Context) {
    private object Keys {
        val activeUser = longPreferencesKey("active_user")
        val language = stringPreferencesKey("language")
        val theme = stringPreferencesKey("theme")
        val notifications = booleanPreferencesKey("notifications")
        val adsConsent = stringPreferencesKey("ads_consent")
        val openAdLast = longPreferencesKey("open_ad_last")
        val interstitialLast = longPreferencesKey("interstitial_last")
        val toolOpenCount = intPreferencesKey("tool_open_count")
        val rewardedLast = longPreferencesKey("rewarded_last")
    }

    val flow: Flow<AppSettings> = context.dataStore.data.map { p ->
        AppSettings(
            activeUserId = p[Keys.activeUser] ?: 0L,
            language = p[Keys.language] ?: "en",
            themeMode = p[Keys.theme] ?: "system",
            notificationsEnabled = p[Keys.notifications] ?: true,
            adsConsent = p[Keys.adsConsent] ?: "unknown",
            openAdLastShown = p[Keys.openAdLast] ?: 0L,
            interstitialLastShown = p[Keys.interstitialLast] ?: 0L,
            toolOpenCount = p[Keys.toolOpenCount] ?: 0,
            rewardedLastShown = p[Keys.rewardedLast] ?: 0L
        )
    }

    suspend fun snapshot(): AppSettings = flow.first()

    suspend fun setLanguage(code: String) = context.dataStore.edit { it[Keys.language] = code }
    suspend fun setTheme(mode: String) = context.dataStore.edit { it[Keys.theme] = mode }
    suspend fun setNotifications(enabled: Boolean) = context.dataStore.edit { it[Keys.notifications] = enabled }
    suspend fun setActiveUser(id: Long) = context.dataStore.edit { it[Keys.activeUser] = id }
    suspend fun setAdsConsent(value: String) = context.dataStore.edit { it[Keys.adsConsent] = value }
    suspend fun setOpenAdLast(value: Long) = context.dataStore.edit { it[Keys.openAdLast] = value }
    suspend fun setInterstitialLast(value: Long) = context.dataStore.edit { it[Keys.interstitialLast] = value }
    suspend fun setRewardedLast(value: Long) = context.dataStore.edit { it[Keys.rewardedLast] = value }
    suspend fun bumpToolOpenCount(): Int {
        var count = 0
        context.dataStore.edit {
            count = (it[Keys.toolOpenCount] ?: 0) + 1
            it[Keys.toolOpenCount] = count
        }
        return count
    }

    suspend fun clearSession() = context.dataStore.edit { it[Keys.activeUser] = 0L }

    suspend fun clearAll() = context.dataStore.edit { it.clear() }
}
