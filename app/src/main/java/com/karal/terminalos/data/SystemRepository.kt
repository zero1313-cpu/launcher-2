package com.karal.terminalos.data

import android.app.ActivityManager
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.content.pm.PackageManager
import android.net.ConnectivityManager
import android.net.NetworkCapabilities
import android.os.BatteryManager
import android.os.Build
import android.os.Environment
import android.os.StatFs
import android.os.SystemClock
import android.provider.Settings
import android.text.format.Formatter
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.util.Locale

class SystemRepository(private val context: Context) {

    fun systemSnapshotFlow(): Flow<SystemSnapshot> = flow {
        // Emit an initial snapshot; callers can refresh by recollecting/timer in VM
        emit(readSnapshot())
    }

    suspend fun readSnapshot(): SystemSnapshot = withContext(Dispatchers.IO) {
        val bm = context.getSystemService(Context.BATTERY_SERVICE) as BatteryManager
        val batteryPct = bm.getIntProperty(BatteryManager.BATTERY_PROPERTY_CAPACITY).coerceIn(0, 100)
        val statusIntent = context.registerReceiver(null, IntentFilter(Intent.ACTION_BATTERY_CHANGED))
        val status = statusIntent?.getIntExtra(BatteryManager.EXTRA_STATUS, -1) ?: -1
        val isCharging = status == BatteryManager.BATTERY_STATUS_CHARGING || status == BatteryManager.BATTERY_STATUS_FULL
        val batteryStatus = when (status) {
            BatteryManager.BATTERY_STATUS_CHARGING -> "Charging"
            BatteryManager.BATTERY_STATUS_FULL -> "Full"
            BatteryManager.BATTERY_STATUS_DISCHARGING -> "Discharging"
            BatteryManager.BATTERY_STATUS_NOT_CHARGING -> "Not charging"
            else -> "Unknown"
        }

        val (netStatus, ssid) = readNetwork()

        val stat = StatFs(Environment.getDataDirectory().path)
        val totalBytes = stat.blockSizeLong * stat.blockCountLong
        val freeBytes = stat.blockSizeLong * stat.availableBlocksLong
        val usedBytes = (totalBytes - freeBytes).coerceAtLeast(0)
        val usedPct = if (totalBytes > 0) ((usedBytes.toDouble() / totalBytes) * 100).toInt() else 0

        val am = context.getSystemService(Context.ACTIVITY_SERVICE) as ActivityManager
        val memInfo = ActivityManager.MemoryInfo()
        am.getMemoryInfo(memInfo)
        val ramTotal = memInfo.totalMem
        val ramAvail = memInfo.availMem
        val ramUsedPct = if (ramTotal > 0) (((ramTotal - ramAvail).toDouble() / ramTotal) * 100).toInt() else 0

        val dm = context.resources.displayMetrics
        val resolution = "${dm.widthPixels}x${dm.heightPixels}"

        val uptimeMillis = SystemClock.elapsedRealtime()
        val uptimeHours = uptimeMillis / 3600000
        val uptimeMins = (uptimeMillis % 3600000) / 60000
        val uptime = "${uptimeHours}h ${uptimeMins}m"

        val hostname = try {
            Settings.Global.getString(context.contentResolver, "device_name")
                ?: Build.MODEL.replace(" ", "-").lowercase(Locale.getDefault())
        } catch (_: Exception) {
            Build.MODEL.replace(" ", "-").lowercase(Locale.getDefault())
        }

        SystemSnapshot(
            deviceModel = Build.MODEL ?: "Unknown",
            manufacturer = Build.MANUFACTURER?.replaceFirstChar { if (it.isLowerCase()) it.titlecase(Locale.getDefault()) else it.toString() } ?: "Unknown",
            androidVersion = Build.VERSION.RELEASE ?: "Unknown",
            sdkInt = Build.VERSION.SDK_INT,
            cpuAbi = Build.SUPPORTED_ABIS?.firstOrNull() ?: Build.CPU_ABI ?: "Unknown",
            batteryPercent = batteryPct,
            isCharging = isCharging,
            batteryStatus = batteryStatus,
            networkStatus = netStatus,
            wifiSsid = ssid,
            storageTotal = Formatter.formatFileSize(context, totalBytes),
            storageFree = Formatter.formatFileSize(context, freeBytes),
            storageUsedPercent = usedPct,
            ramTotal = Formatter.formatFileSize(context, ramTotal),
            ramAvailable = Formatter.formatFileSize(context, ramAvail),
            ramUsedPercent = ramUsedPct,
            screenResolution = resolution,
            uptime = uptime,
            hostname = hostname
        )
    }

    private fun readNetwork(): Pair<String, String?> {
        return try {
            val cm = context.getSystemService(Context.CONNECTIVITY_SERVICE) as ConnectivityManager
            val network = cm.activeNetwork ?: return "Disconnected" to null
            val caps = cm.getNetworkCapabilities(network) ?: return "Disconnected" to null
            when {
                caps.hasTransport(NetworkCapabilities.TRANSPORT_WIFI) -> "Wi-Fi Connected" to null
                caps.hasTransport(NetworkCapabilities.TRANSPORT_CELLULAR) -> "Mobile Data" to null
                caps.hasTransport(NetworkCapabilities.TRANSPORT_ETHERNET) -> "Ethernet" to null
                else -> "Connected" to null
            }
        } catch (_: Exception) {
            "Unknown" to null
        }
    }

    fun batteryFlow(): Flow<Int> = callbackFlow {
        val receiver = object : BroadcastReceiver() {
            override fun onReceive(ctx: Context?, intent: Intent?) {
                val level = intent?.getIntExtra(BatteryManager.EXTRA_LEVEL, -1) ?: -1
                val scale = intent?.getIntExtra(BatteryManager.EXTRA_SCALE, -1) ?: -1
                val pct = if (level >= 0 && scale > 0) (level * 100 / scale) else -1
                trySend(pct)
            }
        }
        context.registerReceiver(receiver, IntentFilter(Intent.ACTION_BATTERY_CHANGED))
        awaitClose { runCatching { context.unregisterReceiver(receiver) } }
    }
}
