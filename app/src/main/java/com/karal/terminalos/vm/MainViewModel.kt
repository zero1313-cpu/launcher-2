package com.karal.terminalos.vm

import android.app.Application
import android.content.Intent
import android.provider.Settings
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.karal.terminalos.data.AppEntry
import com.karal.terminalos.data.AppSortMode
import com.karal.terminalos.data.AppsRepository
import com.karal.terminalos.data.KaralNotificationListener
import com.karal.terminalos.data.LauncherSettings
import com.karal.terminalos.data.NotificationItem
import com.karal.terminalos.data.SettingsRepository
import com.karal.terminalos.data.SystemRepository
import com.karal.terminalos.data.SystemSnapshot
import com.karal.terminalos.data.TerminalTheme
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class UiState(
    val settings: LauncherSettings = LauncherSettings(),
    val system: SystemSnapshot = SystemSnapshot(),
    val apps: List<AppEntry> = emptyList(),
    val recentPackages: List<String> = emptyList(),
    val appSearch: String = "",
    val isLoadingApps: Boolean = true,
    val bootDone: Boolean = false,
    val launchError: String? = null
)

class MainViewModel(application: Application) : AndroidViewModel(application) {

    private val appContext = application.applicationContext
    private val settingsRepo = SettingsRepository(appContext)
    private val appsRepo = AppsRepository(appContext)
    private val systemRepo = SystemRepository(appContext)

    private val _apps = MutableStateFlow<List<AppEntry>>(emptyList())
    private val _system = MutableStateFlow(SystemSnapshot())
    private val _recentPackages = MutableStateFlow<List<String>>(emptyList())
    private val _appSearch = MutableStateFlow("")
    private val _isLoadingApps = MutableStateFlow(true)
    private val _bootDone = MutableStateFlow(false)
    private val _launchError = MutableStateFlow<String?>(null)

    val settings: StateFlow<LauncherSettings> = settingsRepo.settings.stateIn(
        viewModelScope, SharingStarted.Eagerly, LauncherSettings()
    )

    val notifications: StateFlow<List<NotificationItem>> = KaralNotificationListener.notifications
    val notificationListenerConnected: StateFlow<Boolean> = KaralNotificationListener.connected

    private data class Core(
        val settings: LauncherSettings,
        val system: SystemSnapshot,
        val apps: List<AppEntry>,
        val recent: List<String>,
        val search: String
    )

    private val coreFlow = combine(
        settings,
        _system,
        _apps,
        _recentPackages,
        _appSearch
    ) { s, sys, apps, recent, search ->
        Core(s, sys, apps, recent, search)
    }

    val uiState: StateFlow<UiState> = combine(
        coreFlow,
        _isLoadingApps,
        _bootDone,
        _launchError
    ) { core, loading, boot, err ->
        UiState(
            settings = core.settings,
            system = core.system,
            apps = core.apps,
            recentPackages = core.recent,
            appSearch = core.search,
            isLoadingApps = loading,
            bootDone = boot,
            launchError = err
        )
    }.stateIn(viewModelScope, SharingStarted.Eagerly, UiState())

    init {
        refreshApps()
        startSystemRefresh()
        // Boot animation timer
        viewModelScope.launch {
            delay(1800)
            _bootDone.value = true
        }
    }

    fun refreshApps() {
        viewModelScope.launch {
            _isLoadingApps.value = true
            _apps.value = appsRepo.loadLaunchableApps()
            _isLoadingApps.value = false
        }
    }

    private fun startSystemRefresh() {
        viewModelScope.launch {
            while (true) {
                _system.value = systemRepo.readSnapshot()
                delay(5000)
            }
        }
    }

    fun onSearchChange(value: String) {
        _appSearch.value = value
    }

    fun filteredApps(): List<AppEntry> {
        val s = uiState.value
        val q = s.appSearch.trim().lowercase()
        val base = if (q.isEmpty()) s.apps else s.apps.filter { it.label.lowercase().contains(q) || it.packageName.lowercase().contains(q) }
        return when (s.settings.appSortMode) {
            AppSortMode.ALPHA -> base.sortedBy { it.label.lowercase() }
            AppSortMode.RECENT -> {
                val recentIndex = s.recentPackages.withIndex().associate { it.value to it.index }
                base.sortedWith(compareBy({ recentIndex[it.packageName] ?: Int.MAX_VALUE }, { it.label.lowercase() }))
            }
        }
    }

    fun recentApps(limit: Int = 8): List<AppEntry> {
        val s = uiState.value
        val byPkg = s.apps.associateBy { it.packageName }
        return s.recentPackages.mapNotNull { byPkg[it] }.take(limit)
    }

    fun launchApp(entry: AppEntry) {
        val ok = appsRepo.launchApp(entry)
        if (ok) {
            recordRecent(entry.packageName)
            _launchError.value = null
        } else {
            _launchError.value = "Cannot launch ${entry.label}"
        }
    }

    fun launchPackage(packageName: String) {
        val ok = appsRepo.launchPackage(packageName)
        if (ok) recordRecent(packageName)
    }

    fun openAppInfo(packageName: String) = appsRepo.openAppInfo(packageName)

    private fun recordRecent(packageName: String) {
        val current = _recentPackages.value.toMutableList()
        current.remove(packageName)
        current.add(0, packageName)
        _recentPackages.value = current.take(20)
    }

    fun clearLaunchError() { _launchError.value = null }

    // Settings actions
    fun setTheme(theme: TerminalTheme) = viewModelScope.launch { settingsRepo.setTheme(theme) }
    fun setFontSize(size: Float) = viewModelScope.launch { settingsRepo.setFontSize(size) }
    fun setAnimationsEnabled(enabled: Boolean) = viewModelScope.launch { settingsRepo.setAnimationsEnabled(enabled) }
    fun setGreeting(greeting: String) = viewModelScope.launch { settingsRepo.setGreeting(greeting) }
    fun setUse24HourClock(enabled: Boolean) = viewModelScope.launch { settingsRepo.setUse24HourClock(enabled) }
    fun setShowSystemInfo(enabled: Boolean) = viewModelScope.launch { settingsRepo.setShowSystemInfo(enabled) }
    fun setShowRecentApps(enabled: Boolean) = viewModelScope.launch { settingsRepo.setShowRecentApps(enabled) }
    fun setWallpaperDim(value: Float) = viewModelScope.launch { settingsRepo.setWallpaperDim(value) }
    fun setSortMode(mode: AppSortMode) = viewModelScope.launch { settingsRepo.setSortMode(mode) }
    fun setHostname(name: String) = viewModelScope.launch { settingsRepo.setHostname(name) }

    fun openNotificationAccessSettings() {
        try {
            val intent = Intent(Settings.ACTION_NOTIFICATION_LISTENER_SETTINGS).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            appContext.startActivity(intent)
        } catch (_: Exception) {
            try {
                val intent = Intent(Settings.ACTION_SETTINGS).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                appContext.startActivity(intent)
            } catch (_: Exception) { }
        }
    }

    fun openSystemSettings() {
        try {
            appContext.startActivity(Intent(Settings.ACTION_SETTINGS).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
        } catch (_: Exception) { }
    }

    fun openHomeSettings() {
        try {
            appContext.startActivity(Intent(Settings.ACTION_HOME_SETTINGS).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
        } catch (_: Exception) {
            openSystemSettings()
        }
    }

    fun openDateSettings() {
        try { appContext.startActivity(Intent(Settings.ACTION_DATE_SETTINGS).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)) } catch (_: Exception) { }
    }

    fun openWifiSettings() {
        try { appContext.startActivity(Intent(Settings.ACTION_WIFI_SETTINGS).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)) } catch (_: Exception) { }
    }

    fun openBatterySettings() {
        try { appContext.startActivity(Intent(Intent.ACTION_POWER_USAGE_SUMMARY).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)) } catch (_: Exception) { openSystemSettings() }
    }

    fun openStorageSettings() {
        try { appContext.startActivity(Intent(Settings.ACTION_INTERNAL_STORAGE_SETTINGS).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)) } catch (_: Exception) { openSystemSettings() }
    }

    fun openAboutPhone() {
        try { appContext.startActivity(Intent(Settings.ACTION_DEVICE_INFO_SETTINGS).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)) } catch (_: Exception) { openSystemSettings() }
    }

    fun openWallpaperPicker() {
        try {
            val intent = Intent(Intent.ACTION_SET_WALLPAPER).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            appContext.startActivity(Intent.createChooser(intent, "Select Wallpaper").addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
        } catch (_: Exception) {
            // Fallback: open display settings
            try { appContext.startActivity(Intent(Settings.ACTION_DISPLAY_SETTINGS).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)) } catch (_: Exception) { openSystemSettings() }
        }
    }

    fun refreshSystem() {
        viewModelScope.launch { _system.value = systemRepo.readSnapshot() }
    }
}
