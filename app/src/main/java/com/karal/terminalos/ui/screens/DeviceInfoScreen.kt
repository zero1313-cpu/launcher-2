package com.karal.terminalos.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.karal.terminalos.data.SystemSnapshot
import com.karal.terminalos.ui.components.InfoRow
import com.karal.terminalos.ui.components.ProgressBarLine
import com.karal.terminalos.ui.components.SectionHeader
import com.karal.terminalos.ui.components.TerminalButton
import com.karal.terminalos.ui.components.TerminalDivider
import com.karal.terminalos.ui.theme.T

@Composable
fun DeviceInfoScreen(
    system: SystemSnapshot,
    onRefresh: () -> Unit,
    onOpenAboutPhone: () -> Unit,
    onOpenStorageSettings: () -> Unit,
    onOpenBatterySettings: () -> Unit,
    onOpenWifiSettings: () -> Unit
) {
    val c = T.colors
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(c.bg)
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp, vertical = 12.dp)
    ) {
        SectionHeader(title = "DEVICE INFORMATION", subtitle = "Live system snapshot (read-only)")
        TerminalDivider()

        InfoRow("HOSTNAME", system.hostname)
        InfoRow("MANUFACTURER", system.manufacturer)
        InfoRow("MODEL", system.deviceModel)
        InfoRow("ANDROID", system.androidVersion)
        InfoRow("API LEVEL", system.sdkInt.toString())
        InfoRow("CPU ABI", system.cpuAbi)
        InfoRow("RESOLUTION", system.screenResolution)
        InfoRow("UPTIME", system.uptime)

        TerminalDivider("POWER")
        InfoRow("BATTERY", if (system.batteryPercent >= 0) "${system.batteryPercent}%" else "Unknown")
        InfoRow("STATUS", system.batteryStatus)
        if (system.batteryPercent >= 0) {
            ProgressBarLine(label = "BATTERY LEVEL", percent = system.batteryPercent)
        }

        TerminalDivider("NETWORK")
        InfoRow("CONNECTIVITY", system.networkStatus)
        InfoRow("WIFI SSID", system.wifiSsid ?: "(unavailable without location permission)")

        TerminalDivider("STORAGE")
        InfoRow("TOTAL", system.storageTotal)
        InfoRow("FREE", system.storageFree)
        ProgressBarLine(label = "STORAGE USED", percent = system.storageUsedPercent)

        TerminalDivider("MEMORY")
        InfoRow("RAM TOTAL", system.ramTotal)
        InfoRow("RAM AVAILABLE", system.ramAvailable)
        ProgressBarLine(label = "RAM USED", percent = system.ramUsedPercent)

        Spacer(modifier = Modifier.height(12.dp))
        TerminalButton(text = "REFRESH SNAPSHOT", onClick = onRefresh, accent = true)
        Spacer(modifier = Modifier.height(8.dp))
        TerminalButton(text = "OPEN ANDROID ABOUT PHONE", onClick = onOpenAboutPhone)
        Spacer(modifier = Modifier.height(8.dp))
        TerminalButton(text = "OPEN STORAGE SETTINGS", onClick = onOpenStorageSettings)
        Spacer(modifier = Modifier.height(8.dp))
        TerminalButton(text = "OPEN BATTERY SETTINGS", onClick = onOpenBatterySettings)
        Spacer(modifier = Modifier.height(8.dp))
        TerminalButton(text = "OPEN WIFI SETTINGS", onClick = onOpenWifiSettings)

        Spacer(modifier = Modifier.height(16.dp))
        Text(
            text = "Note: Some data (Wi-Fi SSID, exact memory details) is restricted by Android for privacy. " +
                    "This app uses only legitimate Android APIs and does not request root access.",
            color = c.textDim,
            fontFamily = FontFamily.Monospace,
            fontSize = 10.sp,
            lineHeight = 15.sp
        )
        Spacer(modifier = Modifier.height(24.dp))
    }
}
