package com.karal.terminalos.data

import android.content.Context
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.floatPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.dataStore by preferencesDataStore(name = "karal_settings")

data class LauncherSettings(
    val theme: TerminalTheme = TerminalTheme.GREEN,
    val fontSize: Float = 14f,
    val animationsEnabled: Boolean = true,
    val bootGreeting: String = "Welcome to KARAL TERMINAL OS",
    val use24HourClock: Boolean = true,
    val showSystemInfo: Boolean = true,
    val showRecentApps: Boolean = true,
    val wallpaperDim: Float = 0.85f,
    val appSortMode: AppSortMode = AppSortMode.ALPHA,
    val hostname: String = "karal-device"
)

class SettingsRepository(private val context: Context) {

    private object Keys {
        val THEME = stringPreferencesKey("theme")
        val FONT_SIZE = floatPreferencesKey("font_size")
        val ANIMATIONS = booleanPreferencesKey("animations_enabled")
        val GREETING = stringPreferencesKey("boot_greeting")
        val CLOCK_24H = booleanPreferencesKey("clock_24h")
        val SHOW_SYSINFO = booleanPreferencesKey("show_sysinfo")
        val SHOW_RECENTS = booleanPreferencesKey("show_recents")
        val WALLPAPER_DIM = floatPreferencesKey("wallpaper_dim")
        val SORT_MODE = stringPreferencesKey("sort_mode")
        val HOSTNAME = stringPreferencesKey("hostname")
    }

    val settings: Flow<LauncherSettings> = context.dataStore.data.map { p ->
        LauncherSettings(
            theme = TerminalTheme.fromId(p[Keys.THEME] ?: TerminalTheme.GREEN.id),
            fontSize = p[Keys.FONT_SIZE] ?: 14f,
            animationsEnabled = p[Keys.ANIMATIONS] ?: true,
            bootGreeting = p[Keys.GREETING] ?: "Welcome to KARAL TERMINAL OS",
            use24HourClock = p[Keys.CLOCK_24H] ?: true,
            showSystemInfo = p[Keys.SHOW_SYSINFO] ?: true,
            showRecentApps = p[Keys.SHOW_RECENTS] ?: true,
            wallpaperDim = p[Keys.WALLPAPER_DIM] ?: 0.85f,
            appSortMode = AppSortMode.fromId(p[Keys.SORT_MODE] ?: AppSortMode.ALPHA.id),
            hostname = p[Keys.HOSTNAME] ?: "karal-device"
        )
    }

    suspend fun setTheme(theme: TerminalTheme) = context.dataStore.edit { it[Keys.THEME] = theme.id }
    suspend fun setFontSize(size: Float) = context.dataStore.edit { it[Keys.FONT_SIZE] = size }
    suspend fun setAnimationsEnabled(enabled: Boolean) = context.dataStore.edit { it[Keys.ANIMATIONS] = enabled }
    suspend fun setGreeting(greeting: String) = context.dataStore.edit { it[Keys.GREETING] = greeting }
    suspend fun setUse24HourClock(enabled: Boolean) = context.dataStore.edit { it[Keys.CLOCK_24H] = enabled }
    suspend fun setShowSystemInfo(enabled: Boolean) = context.dataStore.edit { it[Keys.SHOW_SYSINFO] = enabled }
    suspend fun setShowRecentApps(enabled: Boolean) = context.dataStore.edit { it[Keys.SHOW_RECENTS] = enabled }
    suspend fun setWallpaperDim(value: Float) = context.dataStore.edit { it[Keys.WALLPAPER_DIM] = value }
    suspend fun setSortMode(mode: AppSortMode) = context.dataStore.edit { it[Keys.SORT_MODE] = mode.id }
    suspend fun setHostname(name: String) = context.dataStore.edit { it[Keys.HOSTNAME] = name }
}
