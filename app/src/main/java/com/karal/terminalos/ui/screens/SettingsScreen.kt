package com.karal.terminalos.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.karal.terminalos.data.AppSortMode
import com.karal.terminalos.data.LauncherSettings
import com.karal.terminalos.data.TerminalTheme
import com.karal.terminalos.ui.components.SectionHeader
import com.karal.terminalos.ui.components.SettingToggleRow
import com.karal.terminalos.ui.components.TerminalButton
import com.karal.terminalos.ui.components.TerminalChip
import com.karal.terminalos.ui.components.TerminalDivider
import com.karal.terminalos.ui.components.TerminalTextField
import com.karal.terminalos.ui.theme.T

@Composable
fun SettingsScreen(
    settings: LauncherSettings,
    onThemeChange: (TerminalTheme) -> Unit,
    onFontSizeChange: (Float) -> Unit,
    onAnimationsChange: (Boolean) -> Unit,
    onGreetingChange: (String) -> Unit,
    onClock24hChange: (Boolean) -> Unit,
    onShowSystemInfoChange: (Boolean) -> Unit,
    onShowRecentAppsChange: (Boolean) -> Unit,
    onSortModeChange: (AppSortMode) -> Unit,
    onHostnameChange: (String) -> Unit,
    onWallpaperDimChange: (Float) -> Unit,
    onOpenHomeSettings: () -> Unit,
    onOpenNotificationSettings: () -> Unit,
    onOpenSystemSettings: () -> Unit,
    onOpenWallpaperPicker: () -> Unit,
    onOpenAbout: () -> Unit
) {
    val c = T.colors
    var greetingDraft by remember(settings.bootGreeting) { mutableStateOf(settings.bootGreeting) }
    var hostnameDraft by remember(settings.hostname) { mutableStateOf(settings.hostname) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(c.bg)
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp, vertical = 12.dp)
    ) {
        SectionHeader(title = "SETTINGS", subtitle = "Configure Karal Terminal OS")
        TerminalDivider("THEME")

        Row(modifier = Modifier.fillMaxWidth()) {
            TerminalChip("GREEN", settings.theme == TerminalTheme.GREEN, { onThemeChange(TerminalTheme.GREEN) }, Modifier.weight(1f))
            Spacer(Modifier.width(6.dp))
            TerminalChip("AMBER", settings.theme == TerminalTheme.AMBER, { onThemeChange(TerminalTheme.AMBER) }, Modifier.weight(1f))
        }
        Spacer(Modifier.height(6.dp))
        Row(modifier = Modifier.fillMaxWidth()) {
            TerminalChip("WHITE", settings.theme == TerminalTheme.WHITE, { onThemeChange(TerminalTheme.WHITE) }, Modifier.weight(1f))
            Spacer(Modifier.width(6.dp))
            TerminalChip("BLUE", settings.theme == TerminalTheme.BLUE, { onThemeChange(TerminalTheme.BLUE) }, Modifier.weight(1f))
        }

        TerminalDivider("TYPOGRAPHY")
        Text("FONT SIZE: ${settings.fontSize.toInt()}sp", color = c.text, fontFamily = FontFamily.Monospace, fontSize = 13.sp)
        Slider(
            value = settings.fontSize,
            onValueChange = { onFontSizeChange(it) },
            valueRange = 11f..20f,
            steps = 8,
            colors = SliderDefaults.colors(
                thumbColor = c.primary,
                activeTrackColor = c.primary,
                inactiveTrackColor = c.border
            )
        )
        Text(
            text = "Preview: root@${settings.hostname}:~$ ls",
            color = c.primaryDim,
            fontFamily = FontFamily.Monospace,
            fontSize = settings.fontSize.sp
        )

        TerminalDivider("BEHAVIOR")
        SettingToggleRow(
            label = "Animations",
            description = "Boot sequence, cursor blink, transitions",
            checked = settings.animationsEnabled,
            onCheckedChange = onAnimationsChange
        )
        SettingToggleRow(
            label = "24-hour clock",
            description = "Toggle 24h / 12h time format",
            checked = settings.use24HourClock,
            onCheckedChange = onClock24hChange
        )
        SettingToggleRow(
            label = "Show system info on home",
            description = "Device stats block on home screen",
            checked = settings.showSystemInfo,
            onCheckedChange = onShowSystemInfoChange
        )
        SettingToggleRow(
            label = "Show recent apps on home",
            description = "Recent apps list on home screen",
            checked = settings.showRecentApps,
            onCheckedChange = onShowRecentAppsChange
        )

        TerminalDivider("APP LIST")
        Text("DEFAULT SORT", color = c.textDim, fontFamily = FontFamily.Monospace, fontSize = 12.sp)
        Spacer(Modifier.height(6.dp))
        Row {
            TerminalChip("A-Z", settings.appSortMode == AppSortMode.ALPHA, { onSortModeChange(AppSortMode.ALPHA) })
            Spacer(Modifier.width(8.dp))
            TerminalChip("RECENT", settings.appSortMode == AppSortMode.RECENT, { onSortModeChange(AppSortMode.RECENT) })
        }

        TerminalDivider("PERSONALIZATION")
        Text("HOSTNAME", color = c.textDim, fontFamily = FontFamily.Monospace, fontSize = 12.sp)
        Spacer(Modifier.height(6.dp))
        TerminalTextField(value = hostnameDraft, onValueChange = { hostnameDraft = it.take(24) }, placeholder = "karal-device")
        Spacer(Modifier.height(8.dp))
        TerminalButton(text = "SAVE HOSTNAME", onClick = {
            val clean = hostnameDraft.trim().ifBlank { "karal-device" }
            onHostnameChange(clean)
        })

        Spacer(Modifier.height(14.dp))
        Text("BOOT GREETING", color = c.textDim, fontFamily = FontFamily.Monospace, fontSize = 12.sp)
        Spacer(Modifier.height(6.dp))
        TerminalTextField(value = greetingDraft, onValueChange = { greetingDraft = it.take(80) }, placeholder = "Welcome to KARAL TERMINAL OS")
        Spacer(Modifier.height(8.dp))
        TerminalButton(text = "SAVE GREETING", onClick = { onGreetingChange(greetingDraft.trim().ifBlank { "Welcome to KARAL TERMINAL OS" }) })

        TerminalDivider("WALLPAPER")
        Text("BACKGROUND DIM: ${(settings.wallpaperDim * 100).toInt()}%", color = c.text, fontFamily = FontFamily.Monospace, fontSize = 13.sp)
        Slider(
            value = settings.wallpaperDim,
            onValueChange = { onWallpaperDimChange(it) },
            valueRange = 0.4f..1f,
            steps = 5,
            colors = SliderDefaults.colors(
                thumbColor = c.primary,
                activeTrackColor = c.primary,
                inactiveTrackColor = c.border
            )
        )
        Text(
            text = "Lower values let your system wallpaper show through dimmed behind the terminal.",
            color = c.textDim,
            fontFamily = FontFamily.Monospace,
            fontSize = 10.sp
        )
        Spacer(Modifier.height(8.dp))
        TerminalButton(text = "CHANGE WALLPAPER", onClick = onOpenWallpaperPicker)

        TerminalDivider("ANDROID INTEGRATION")
        Text(
            text = "Karal Terminal OS is a real launcher. For full experience, set it as your default Home app. " +
                    "Notification mirroring requires explicit Notification Access permission.",
            color = c.textDim,
            fontFamily = FontFamily.Monospace,
            fontSize = 11.sp,
            lineHeight = 16.sp
        )
        Spacer(Modifier.height(10.dp))
        TerminalButton(text = "SET AS DEFAULT HOME (SYSTEM)", onClick = onOpenHomeSettings, accent = true)
        Spacer(Modifier.height(8.dp))
        TerminalButton(text = "NOTIFICATION ACCESS SETTINGS", onClick = onOpenNotificationSettings)
        Spacer(Modifier.height(8.dp))
        TerminalButton(text = "OPEN ANDROID SETTINGS", onClick = onOpenSystemSettings)
        Spacer(Modifier.height(8.dp))
        TerminalButton(text = "ABOUT KARAL TERMINAL OS", onClick = onOpenAbout)

        Spacer(Modifier.height(24.dp))
    }
}
