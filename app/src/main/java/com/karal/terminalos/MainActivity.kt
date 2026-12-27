package com.karal.terminalos

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.karal.terminalos.ui.components.BlinkingCursor
import com.karal.terminalos.ui.components.SectionHeader
import com.karal.terminalos.ui.components.TerminalButton
import com.karal.terminalos.ui.components.TerminalDivider
import com.karal.terminalos.ui.screens.AboutScreen
import com.karal.terminalos.ui.screens.AppRow
import com.karal.terminalos.ui.screens.AppsScreen
import com.karal.terminalos.ui.screens.DeviceInfoScreen
import com.karal.terminalos.ui.screens.HomeScreen
import com.karal.terminalos.ui.screens.NotificationsScreen
import com.karal.terminalos.ui.screens.SettingsScreen
import com.karal.terminalos.ui.theme.KaralTerminalTheme
import com.karal.terminalos.ui.theme.T
import com.karal.terminalos.vm.MainViewModel
import kotlinx.coroutines.delay

private enum class Screen(val route: String, val label: String) {
    HOME("home", "HOME"),
    APPS("apps", "APPS"),
    RECENTS("recents", "RECENT"),
    NOTIFICATIONS("notif", "NOTIF"),
    DEVICE("device", "SYS"),
    SETTINGS("settings", "CONF"),
    ABOUT("about", "ABOUT")
}

class MainActivity : ComponentActivity() {

    companion object {
        const val EXTRA_SCREEN = "karal_screen"
    }

    private var pendingRoute by mutableStateOf<String?>(null)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        pendingRoute = intent?.getStringExtra(EXTRA_SCREEN)
        enableEdgeToEdge()
        setContent {
            val vm: MainViewModel = viewModel()
            val ui by vm.uiState.collectAsState()
            val settings = ui.settings

            KaralTerminalTheme(theme = settings.theme, fontScale = settings.fontSize / 14f) {
                val showBoot = settings.animationsEnabled && !ui.bootDone
                if (showBoot) {
                    BootScreen(
                        greeting = settings.bootGreeting,
                        hostname = settings.hostname
                    )
                } else {
                    LauncherShell(
                        vm = vm,
                        initialRoute = pendingRoute,
                        onRouteConsumed = { pendingRoute = null }
                    )
                }
            }
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        pendingRoute = intent.getStringExtra(EXTRA_SCREEN)
    }
}

@Composable
private fun BootScreen(greeting: String, hostname: String) {
    val c = T.colors
    var lines by remember { mutableStateOf(listOf<String>()) }
    val bootLines = remember(greeting, hostname) {
        listOf(
            "KARAL TERMINAL OS v1.0.0",
            "--------------------------------",
            "boot: initializing kernel interface...",
            "boot: mounting user space...",
            "boot: loading application registry...",
            "boot: starting services [OK]",
            "boot: network manager [OK]",
            "boot: power monitor [OK]",
            "host: $hostname",
            "",
            greeting,
            "",
            "system ready_"
        )
    }

    LaunchedEffect(bootLines) {
        lines = emptyList()
        for (line in bootLines) {
            delay(110)
            lines = lines + line
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(c.bg)
            .padding(24.dp),
        contentAlignment = Alignment.CenterStart
    ) {
        Column {
            for (line in lines) {
                Text(
                    text = line,
                    color = when {
                        line.startsWith("KARAL") -> c.primary
                        line.startsWith("boot:") -> c.textDim
                        line.startsWith("host:") -> c.primaryDim
                        line.contains("ready") -> c.primary
                        line == greeting -> c.text
                        else -> c.textDim
                    },
                    fontFamily = FontFamily.Monospace,
                    fontSize = 13.sp,
                    lineHeight = 18.sp
                )
            }
            if (lines.size < bootLines.size) {
                Row { BlinkingCursor() }
            }
        }
    }
}

@Composable
private fun LauncherShell(
    vm: MainViewModel,
    initialRoute: String?,
    onRouteConsumed: () -> Unit
) {
    val c = T.colors
    val ui by vm.uiState.collectAsState()
    val notifications by vm.notifications.collectAsState()
    val notifConnected by vm.notificationListenerConnected.collectAsState()
    val snackbarHostState = remember { SnackbarHostState() }

    var currentScreen by rememberSaveable { mutableStateOf(Screen.HOME.route) }
    val screen = Screen.entries.find { it.route == currentScreen } ?: Screen.HOME

    LaunchedEffect(initialRoute) {
        if (initialRoute != null && Screen.entries.any { it.route == initialRoute }) {
            currentScreen = initialRoute
            onRouteConsumed()
        }
    }

    // Back goes to home; on home do nothing (launcher behavior)
    BackHandler(enabled = screen != Screen.HOME) {
        currentScreen = Screen.HOME.route
    }

    LaunchedEffect(ui.launchError) {
        val err = ui.launchError
        if (err != null) {
            snackbarHostState.showSnackbar(err)
            vm.clearLaunchError()
        }
    }

    Scaffold(
        containerColor = androidx.compose.ui.graphics.Color.Transparent,
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        snackbarHost = { SnackbarHost(snackbarHostState) },
        topBar = {
            TopStatusBar(
                hostname = ui.settings.hostname,
                screen = screen,
                notificationCount = notifications.size,
                onTitleClick = { currentScreen = Screen.HOME.route }
            )
        },
        bottomBar = {
            BottomNavBar(
                current = screen,
                notificationCount = notifications.size,
                onSelect = { currentScreen = it.route }
            )
        }
    ) { inner ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(inner)
                .background(c.bg.copy(alpha = ui.settings.wallpaperDim))
        ) {
            AnimatedContent(
                targetState = screen,
                transitionSpec = { fadeIn() togetherWith fadeOut() },
                label = "screen"
            ) { target ->
                when (target) {
                    Screen.HOME -> HomeScreen(
                        settings = ui.settings,
                        system = ui.system,
                        recentApps = if (ui.settings.showRecentApps) vm.recentApps(8) else emptyList(),
                        pinnedApps = emptyList(),
                        onOpenApps = { currentScreen = Screen.APPS.route },
                        onOpenSystem = { currentScreen = Screen.DEVICE.route },
                        onOpenSettings = { currentScreen = Screen.SETTINGS.route },
                        onLaunchApp = { vm.launchApp(it) },
                        onOpenNotifications = { currentScreen = Screen.NOTIFICATIONS.route },
                        notificationCount = notifications.size
                    )

                    Screen.APPS -> AppsScreen(
                        apps = vm.filteredApps(),
                        search = ui.appSearch,
                        sortMode = ui.settings.appSortMode,
                        isLoading = ui.isLoadingApps,
                        onSearchChange = vm::onSearchChange,
                        onSortChange = vm::setSortMode,
                        onLaunch = { vm.launchApp(it) },
                        onRefresh = vm::refreshApps
                    )

                    Screen.RECENTS -> RecentsScreen(
                        recents = vm.recentApps(30),
                        onLaunch = { vm.launchApp(it) },
                        onOpenApps = { currentScreen = Screen.APPS.route }
                    )

                    Screen.NOTIFICATIONS -> NotificationsScreen(
                        notifications = notifications,
                        listenerConnected = notifConnected,
                        onOpenListenerSettings = vm::openNotificationAccessSettings,
                        onOpenApp = { vm.launchPackage(it) }
                    )

                    Screen.DEVICE -> DeviceInfoScreen(
                        system = ui.system,
                        onRefresh = vm::refreshSystem,
                        onOpenAboutPhone = vm::openAboutPhone,
                        onOpenStorageSettings = vm::openStorageSettings,
                        onOpenBatterySettings = vm::openBatterySettings,
                        onOpenWifiSettings = vm::openWifiSettings
                    )

                    Screen.SETTINGS -> SettingsScreen(
                        settings = ui.settings,
                        onThemeChange = vm::setTheme,
                        onFontSizeChange = vm::setFontSize,
                        onAnimationsChange = vm::setAnimationsEnabled,
                        onGreetingChange = vm::setGreeting,
                        onClock24hChange = vm::setUse24HourClock,
                        onShowSystemInfoChange = vm::setShowSystemInfo,
                        onShowRecentAppsChange = vm::setShowRecentApps,
                        onSortModeChange = vm::setSortMode,
                        onHostnameChange = vm::setHostname,
                        onWallpaperDimChange = vm::setWallpaperDim,
                        onOpenHomeSettings = vm::openHomeSettings,
                        onOpenNotificationSettings = vm::openNotificationAccessSettings,
                        onOpenSystemSettings = vm::openSystemSettings,
                        onOpenWallpaperPicker = vm::openWallpaperPicker,
                        onOpenAbout = { currentScreen = Screen.ABOUT.route }
                    )

                    Screen.ABOUT -> AboutScreen()
                }
            }
        }
    }
}

@Composable
private fun TopStatusBar(
    hostname: String,
    screen: Screen,
    notificationCount: Int,
    onTitleClick: () -> Unit
) {
    val c = T.colors
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(c.bg)
            .statusBarsPadding()
            .padding(horizontal = 16.dp, vertical = 10.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "KARAL://$hostname",
                color = c.primary,
                fontFamily = FontFamily.Monospace,
                fontWeight = FontWeight.Bold,
                fontSize = 14.sp,
                modifier = Modifier
                    .weight(1f)
                    .clickable(onClick = onTitleClick)
            )
            Text(
                text = "[${screen.label}]",
                color = c.primaryDim,
                fontFamily = FontFamily.Monospace,
                fontSize = 12.sp
            )
            if (notificationCount > 0) {
                Spacer(Modifier.width(8.dp))
                Text(
                    text = "●$notificationCount",
                    color = c.primary,
                    fontFamily = FontFamily.Monospace,
                    fontSize = 12.sp
                )
            }
        }
        Spacer(modifier = Modifier.height(8.dp))
        Box(modifier = Modifier.fillMaxWidth().height(1.dp).background(c.border))
    }
}

@Composable
private fun BottomNavBar(
    current: Screen,
    notificationCount: Int,
    onSelect: (Screen) -> Unit
) {
    val c = T.colors
    val items = listOf(Screen.HOME, Screen.APPS, Screen.RECENTS, Screen.NOTIFICATIONS, Screen.DEVICE, Screen.SETTINGS)
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(c.bg)
            .navigationBarsPadding()
    ) {
        Box(modifier = Modifier.fillMaxWidth().height(1.dp).background(c.border))
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 6.dp, vertical = 8.dp),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            items.forEach { item ->
                val selected = current == item
                val label = when {
                    item == Screen.NOTIFICATIONS && notificationCount > 0 -> "NTF($notificationCount)"
                    else -> item.label
                }
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .clickable { onSelect(item) }
                        .padding(vertical = 6.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = if (selected) "[$label]" else label,
                        color = if (selected) c.primary else c.textDim,
                        fontFamily = FontFamily.Monospace,
                        fontSize = 9.sp,
                        fontWeight = if (selected) FontWeight.Bold else FontWeight.Normal,
                        textAlign = TextAlign.Center,
                        maxLines = 1
                    )
                }
            }
        }
    }
}

@Composable
private fun RecentsScreen(
    recents: List<com.karal.terminalos.data.AppEntry>,
    onLaunch: (com.karal.terminalos.data.AppEntry) -> Unit,
    onOpenApps: () -> Unit
) {
    val c = T.colors
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(c.bg)
            .padding(horizontal = 16.dp, vertical = 12.dp)
    ) {
        SectionHeader(title = "RECENT APPS", subtitle = "Apps launched from Karal Terminal OS")
        TerminalDivider()
        if (recents.isEmpty()) {
            Text(
                text = "No recent apps recorded in this session yet.",
                color = c.textDim,
                fontFamily = FontFamily.Monospace,
                fontSize = 13.sp,
                modifier = Modifier.padding(vertical = 8.dp)
            )
            Spacer(Modifier.height(8.dp))
            Text(
                text = "Note: Android restricts access to global recent tasks for third-party launchers. " +
                        "This screen shows apps you opened from Karal.",
                color = c.textDim,
                fontFamily = FontFamily.Monospace,
                fontSize = 11.sp,
                lineHeight = 16.sp
            )
            Spacer(Modifier.height(12.dp))
            TerminalButton(text = "OPEN APP LIST", onClick = onOpenApps, accent = true)
        } else {
            LazyColumn(modifier = Modifier.fillMaxSize()) {
                itemsIndexed(recents, key = { _, a -> a.packageName + ":" + (a.className ?: "") }) { index, app ->
                    AppRow(index = index + 1, app = app, onClick = { onLaunch(app) }, showPackage = true)
                }
                item { Spacer(Modifier.height(24.dp)) }
            }
        }
    }
}
