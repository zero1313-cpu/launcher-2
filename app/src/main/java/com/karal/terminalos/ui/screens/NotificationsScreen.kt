package com.karal.terminalos.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.karal.terminalos.data.NotificationItem
import com.karal.terminalos.ui.components.EmptyState
import com.karal.terminalos.ui.components.SectionHeader
import com.karal.terminalos.ui.components.TerminalButton
import com.karal.terminalos.ui.components.TerminalDivider
import com.karal.terminalos.ui.theme.T
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun NotificationsScreen(
    notifications: List<NotificationItem>,
    listenerConnected: Boolean,
    onOpenListenerSettings: () -> Unit,
    onOpenApp: (String) -> Unit
) {
    val c = T.colors
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(c.bg)
            .padding(horizontal = 16.dp, vertical = 12.dp)
    ) {
        SectionHeader(
            title = "NOTIFICATIONS",
            subtitle = "Mirrored from system notification listener"
        )
        TerminalDivider()

        if (!listenerConnected) {
            Text(
                text = "Notification access is not enabled for Karal Terminal OS.",
                color = c.text,
                fontFamily = FontFamily.Monospace,
                fontSize = 13.sp
            )
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = "Android requires you to explicitly grant Notification Access in system settings. " +
                        "This launcher does not replace the system notification shade or lock screen.",
                color = c.textDim,
                fontFamily = FontFamily.Monospace,
                fontSize = 11.sp,
                lineHeight = 16.sp
            )
            Spacer(modifier = Modifier.height(12.dp))
            TerminalButton(
                text = "OPEN NOTIFICATION ACCESS SETTINGS",
                onClick = onOpenListenerSettings,
                accent = true
            )
            TerminalDivider()
        } else {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = "LISTENER: CONNECTED",
                    color = c.primary,
                    fontFamily = FontFamily.Monospace,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold
                )
                Spacer(modifier = Modifier.weight(1f))
                TerminalButton(text = "PERMISSIONS", onClick = onOpenListenerSettings)
            }
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = "Note: This is a mirrored list. The real Android notification shade remains the system one.",
                color = c.textDim,
                fontFamily = FontFamily.Monospace,
                fontSize = 10.sp
            )
            TerminalDivider()
        }

        if (notifications.isEmpty()) {
            EmptyState(if (listenerConnected) "No active notifications" else "Enable access to view notifications")
        } else {
            LazyColumn(modifier = Modifier.fillMaxSize()) {
                items(notifications, key = { it.key }) { n ->
                    NotificationRow(item = n, onOpenApp = { onOpenApp(n.packageName) })
                }
                item { Spacer(modifier = Modifier.height(24.dp)) }
            }
        }
    }
}

@Composable
private fun NotificationRow(item: NotificationItem, onOpenApp: () -> Unit) {
    val c = T.colors
    val time = SimpleDateFormat("HH:mm", Locale.getDefault()).format(Date(item.postTime))
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 6.dp)
            .border(1.dp, c.border, RoundedCornerShape(4.dp))
            .background(c.bgAlt, RoundedCornerShape(4.dp))
            .clickable(onClick = onOpenApp)
            .padding(10.dp)
    ) {
        Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            Text(
                text = item.appName,
                color = c.primary,
                fontFamily = FontFamily.Monospace,
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.weight(1f)
            )
            Text(text = time, color = c.textDim, fontFamily = FontFamily.Monospace, fontSize = 10.sp)
        }
        if (!item.title.isNullOrBlank()) {
            Spacer(modifier = Modifier.height(4.dp))
            Text(text = item.title, color = c.text, fontFamily = FontFamily.Monospace, fontSize = 13.sp)
        }
        if (!item.text.isNullOrBlank()) {
            Spacer(modifier = Modifier.height(2.dp))
            Text(text = item.text, color = c.textDim, fontFamily = FontFamily.Monospace, fontSize = 12.sp)
        }
        Spacer(modifier = Modifier.height(4.dp))
        Text(text = "pkg: ${item.packageName}", color = c.textDim, fontFamily = FontFamily.Monospace, fontSize = 9.sp)
    }
}
