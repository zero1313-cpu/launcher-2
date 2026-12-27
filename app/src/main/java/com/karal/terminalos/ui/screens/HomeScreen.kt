package com.karal.terminalos.ui.screens

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.graphics.drawable.toBitmap
import com.karal.terminalos.data.AppEntry
import com.karal.terminalos.data.LauncherSettings
import com.karal.terminalos.data.SystemSnapshot
import com.karal.terminalos.ui.components.BlinkingCursor
import com.karal.terminalos.ui.components.InfoRow
import com.karal.terminalos.ui.components.ProgressBarLine
import com.karal.terminalos.ui.components.SectionHeader
import com.karal.terminalos.ui.components.TerminalDivider
import com.karal.terminalos.ui.theme.T
import kotlinx.coroutines.delay
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun HomeScreen(
    settings: LauncherSettings,
    system: SystemSnapshot,
    recentApps: List<AppEntry>,
    pinnedApps: List<AppEntry>,
    onOpenApps: () -> Unit,
    onOpenSystem: () -> Unit,
    onOpenSettings: () -> Unit,
    onLaunchApp: (AppEntry) -> Unit,
    onOpenNotifications: () -> Unit,
    notificationCount: Int
) {
    val c = T.colors
    var now by remember { mutableStateOf(Date()) }
    LaunchedEffect(Unit) {
        while (true) {
            now = Date()
            delay(1000)
        }
    }
    val timePattern = if (settings.use24HourClock) "HH:mm:ss" else "hh:mm:ss a"
    val timeStr = SimpleDateFormat(timePattern, Locale.getDefault()).format(now)
    val dateStr = SimpleDateFormat("EEE, dd MMM yyyy", Locale.getDefault()).format(now)

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(c.bg)
            .padding(horizontal = 16.dp, vertical = 12.dp)
    ) {
        item {
            Text(
                text = "root@${settings.hostname}",
                color = c.primary,
                fontFamily = FontFamily.Monospace,
                fontWeight = FontWeight.Bold,
                fontSize = 18.sp
            )
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = "~$ ",
                    color = c.primaryDim,
                    fontFamily = FontFamily.Monospace,
                    fontSize = 14.sp
                )
                Text(
                    text = "status --live",
                    color = c.textDim,
                    fontFamily = FontFamily.Monospace,
                    fontSize = 14.sp
                )
                Spacer(modifier = Modifier.width(4.dp))
                BlinkingCursor()
            }
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = settings.bootGreeting,
                color = c.text,
                fontFamily = FontFamily.Monospace,
                fontSize = 13.sp
            )
            TerminalDivider("SYSTEM")
        }

        if (settings.showSystemInfo) {
            item {
                InfoRow("DATE", dateStr)
                InfoRow("TIME", timeStr)
                InfoRow("DEVICE", "${system.manufacturer} ${system.deviceModel}")
                InfoRow("OS", "Android ${system.androidVersion} (API ${system.sdkInt})")
                InfoRow("BATTERY", "${if (system.batteryPercent >= 0) "${system.batteryPercent}%" else "Unknown"} ${if (system.isCharging) "[CHARGING]" else ""}".trim())
                InfoRow("NETWORK", system.networkStatus)
                InfoRow("STORAGE", "${system.storageFree} free / ${system.storageTotal}")
                InfoRow("RAM", "${system.ramAvailable} free / ${system.ramTotal}")
                InfoRow("CPU", system.cpuAbi)
                Spacer(modifier = Modifier.height(6.dp))
                ProgressBarLine(label = "STORAGE USED", percent = system.storageUsedPercent)
                ProgressBarLine(label = "RAM USED", percent = system.ramUsedPercent)
                if (system.batteryPercent >= 0) {
                    ProgressBarLine(label = "BATTERY", percent = system.batteryPercent)
                }
                TerminalDivider("QUICK ACCESS")
            }
        } else {
            item {
                InfoRow("DATE", dateStr)
                InfoRow("TIME", timeStr)
                TerminalDivider("QUICK ACCESS")
            }
        }

        item {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                QuickAction(label = "[ APPS ]", modifier = Modifier.weight(1f), onClick = onOpenApps)
                QuickAction(label = "[ SYS ]", modifier = Modifier.weight(1f), onClick = onOpenSystem)
            }
            Spacer(modifier = Modifier.height(8.dp))
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                QuickAction(
                    label = if (notificationCount > 0) "[ NOTIF ($notificationCount) ]" else "[ NOTIF ]",
                    modifier = Modifier.weight(1f),
                    onClick = onOpenNotifications
                )
                QuickAction(label = "[ CONFIG ]", modifier = Modifier.weight(1f), onClick = onOpenSettings)
            }
            TerminalDivider("APPLICATIONS")
        }

        val list = if (pinnedApps.isNotEmpty()) pinnedApps else recentApps.take(8)
        if (list.isEmpty()) {
            item {
                Text(
                    text = "  No recent apps yet. Open [ APPS ] to browse installed applications.",
                    color = c.textDim,
                    fontFamily = FontFamily.Monospace,
                    fontSize = 12.sp,
                    modifier = Modifier.padding(vertical = 8.dp)
                )
            }
        } else {
            itemsIndexed(list.take(10)) { index, app ->
                AppRow(
                    index = index + 1,
                    app = app,
                    onClick = { onLaunchApp(app) }
                )
            }
        }

        item {
            Spacer(modifier = Modifier.height(8.dp))
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable(onClick = onOpenApps)
                    .padding(vertical = 8.dp),
                horizontalArrangement = Arrangement.Center
            ) {
                Text(
                    text = ">> view all applications <<",
                    color = c.primaryDim,
                    fontFamily = FontFamily.Monospace,
                    fontSize = 12.sp
                )
            }
            Spacer(modifier = Modifier.height(24.dp))
        }
    }
}

@Composable
private fun QuickAction(label: String, modifier: Modifier = Modifier, onClick: () -> Unit) {
    val c = T.colors
    Box(
        modifier = modifier
            .border(1.dp, c.border, RoundedCornerShape(4.dp))
            .background(c.bgAlt, RoundedCornerShape(4.dp))
            .clickable(onClick = onClick)
            .padding(vertical = 14.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = label,
            color = c.primary,
            fontFamily = FontFamily.Monospace,
            fontWeight = FontWeight.Bold,
            fontSize = 13.sp
        )
    }
}

@Composable
fun AppRow(index: Int, app: AppEntry, onClick: () -> Unit, showPackage: Boolean = false) {
    val c = T.colors
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = "[${index.toString().padStart(2, '0')}]",
            color = c.primaryDim,
            fontFamily = FontFamily.Monospace,
            fontSize = 13.sp
        )
        Spacer(modifier = Modifier.width(10.dp))
        val icon = app.icon
        if (icon != null) {
            val bmp = remember(icon) { icon.toBitmap(64, 64).asImageBitmap() }
            Image(
                bitmap = bmp,
                contentDescription = app.label,
                modifier = Modifier.size(22.dp).clip(RoundedCornerShape(4.dp))
            )
            Spacer(modifier = Modifier.width(10.dp))
        } else {
            Text(
                text = ">_",
                color = c.primaryDim,
                fontFamily = FontFamily.Monospace,
                fontSize = 12.sp,
                modifier = Modifier.width(22.dp)
            )
            Spacer(modifier = Modifier.width(10.dp))
        }
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = app.label,
                color = c.text,
                fontFamily = FontFamily.Monospace,
                fontSize = 14.sp,
                maxLines = 1
            )
            if (showPackage) {
                Text(
                    text = app.packageName,
                    color = c.textDim,
                    fontFamily = FontFamily.Monospace,
                    fontSize = 10.sp,
                    maxLines = 1
                )
            }
        }
    }
}
