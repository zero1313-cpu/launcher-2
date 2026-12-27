package com.karal.terminalos.data

import android.graphics.drawable.Drawable

data class AppEntry(
    val label: String,
    val packageName: String,
    val className: String? = null,
    val icon: Drawable? = null,
    val isSystem: Boolean = false
)

data class SystemSnapshot(
    val deviceModel: String = "Unknown",
    val manufacturer: String = "Unknown",
    val androidVersion: String = "Unknown",
    val sdkInt: Int = 0,
    val cpuAbi: String = "Unknown",
    val batteryPercent: Int = -1,
    val isCharging: Boolean = false,
    val batteryStatus: String = "Unknown",
    val networkStatus: String = "Unknown",
    val wifiSsid: String? = null,
    val storageTotal: String = "Unknown",
    val storageFree: String = "Unknown",
    val storageUsedPercent: Int = 0,
    val ramTotal: String = "Unknown",
    val ramAvailable: String = "Unknown",
    val ramUsedPercent: Int = 0,
    val screenResolution: String = "Unknown",
    val uptime: String = "Unknown",
    val hostname: String = "karal-device"
)

data class NotificationItem(
    val key: String,
    val packageName: String,
    val appName: String,
    val title: String?,
    val text: String?,
    val postTime: Long,
    val isClearable: Boolean
)

enum class TerminalTheme(val id: String, val label: String) {
    GREEN("green", "Green Terminal"),
    AMBER("amber", "Amber Terminal"),
    WHITE("white", "Mono White"),
    BLUE("blue", "Kali Blue");

    companion object {
        fun fromId(id: String): TerminalTheme = entries.find { it.id == id } ?: GREEN
    }
}

enum class AppSortMode(val id: String, val label: String) {
    ALPHA("alpha", "A-Z"),
    RECENT("recent", "Recent");

    companion object {
        fun fromId(id: String): AppSortMode = entries.find { it.id == id } ?: ALPHA
    }
}
