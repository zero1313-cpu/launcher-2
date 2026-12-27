package com.karal.terminalos.data

import android.app.Notification
import android.service.notification.NotificationListenerService
import android.service.notification.StatusBarNotification
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

/**
 * Notification listener service. The user must explicitly enable it in:
 * Settings > Notifications > Notification access.
 *
 * This app does NOT replace the system notification shade. It only mirrors
 * notifications that Android exposes to a properly enabled listener.
 */
class KaralNotificationListener : NotificationListenerService() {

    companion object {
        private val _notifications = MutableStateFlow<List<NotificationItem>>(emptyList())
        val notifications: StateFlow<List<NotificationItem>> = _notifications.asStateFlow()

        private val _connected = MutableStateFlow(false)
        val connected: StateFlow<Boolean> = _connected.asStateFlow()

        fun clear() {
            _notifications.value = emptyList()
        }
    }

    override fun onListenerConnected() {
        _connected.value = true
        refresh()
    }

    override fun onListenerDisconnected() {
        _connected.value = false
        _notifications.value = emptyList()
    }

    override fun onNotificationPosted(sbn: StatusBarNotification?) {
        refresh()
    }

    override fun onNotificationRemoved(sbn: StatusBarNotification?) {
        refresh()
    }

    private fun refresh() {
        val list = try {
            activeNotifications?.mapNotNull { sbn -> sbn.toItem() } ?: emptyList()
        } catch (_: Exception) {
            emptyList()
        }
        _notifications.value = list.sortedByDescending { it.postTime }
    }

    private fun StatusBarNotification.toItem(): NotificationItem? {
        val extras = notification?.extras ?: return null
        val title = extras.getCharSequence(Notification.EXTRA_TITLE)?.toString()
        val text = extras.getCharSequence(Notification.EXTRA_TEXT)?.toString()
            ?: extras.getCharSequence(Notification.EXTRA_BIG_TEXT)?.toString()
        val appName = try {
            val pm = applicationContext.packageManager
            val ai = if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.TIRAMISU) {
                pm.getApplicationInfo(packageName, android.content.pm.PackageManager.ApplicationInfoFlags.of(0))
            } else {
                @Suppress("DEPRECATION")
                pm.getApplicationInfo(packageName, 0)
            }
            pm.getApplicationLabel(ai).toString()
        } catch (_: Exception) {
            packageName
        }
        // Skip group summaries with no content
        if (title.isNullOrBlank() && text.isNullOrBlank()) return null
        return NotificationItem(
            key = key ?: "${packageName}_${postTime}",
            packageName = packageName,
            appName = appName,
            title = title,
            text = text,
            postTime = postTime,
            isClearable = isClearable
        )
    }
}
