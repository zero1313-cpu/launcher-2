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
import com.karal.terminalos.BuildConfig
import com.karal.terminalos.ui.components.InfoRow
import com.karal.terminalos.ui.components.SectionHeader
import com.karal.terminalos.ui.components.TerminalDivider
import com.karal.terminalos.ui.theme.T

@Composable
fun AboutScreen() {
    val c = T.colors
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(c.bg)
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp, vertical = 12.dp)
    ) {
        SectionHeader(title = "ABOUT", subtitle = "Karal Terminal OS")
        TerminalDivider()

        Text(
            text = "KARAL TERMINAL OS",
            color = c.primary,
            fontFamily = FontFamily.Monospace,
            fontSize = 20.sp
        )
        Text(
            text = "Terminal-style Android Launcher",
            color = c.textDim,
            fontFamily = FontFamily.Monospace,
            fontSize = 12.sp
        )
        Spacer(Modifier.height(12.dp))

        InfoRow("VERSION", BuildConfig.VERSION_NAME)
        InfoRow("BUILD TYPE", BuildConfig.BUILD_TYPE)
        InfoRow("PACKAGE", "com.karal.terminalos")
        InfoRow("PLATFORM", "Android (Jetpack Compose)")

        TerminalDivider("WHAT IT IS")
        Text(
            text = "Karal Terminal OS is a real Android HOME launcher with a Linux terminal-inspired visual interface. " +
                    "It is designed for touch interaction (taps, scrolls, gestures). It is not a shell and does not execute terminal commands.",
            color = c.text,
            fontFamily = FontFamily.Monospace,
            fontSize = 12.sp,
            lineHeight = 18.sp
        )

        TerminalDivider("ANDROID LIMITS (HONEST)")
        Text(
            text = "• This app can be set as the default launcher (HOME).\n" +
                    "• It cannot replace the system status bar or the system notification shade.\n" +
                    "• It cannot replace the lock screen.\n" +
                    "• Notification mirroring works only after you manually grant Notification Access.\n" +
                    "• Wi-Fi SSID and some system details are restricted by Android privacy rules.\n" +
                    "• Wallpaper is managed by Android; the app provides a shortcut to the system wallpaper picker.\n" +
                    "• No root access is used or required.",
            color = c.textDim,
            fontFamily = FontFamily.Monospace,
            fontSize = 11.sp,
            lineHeight = 17.sp
        )

        TerminalDivider("PRIVACY")
        Text(
            text = "• Works fully offline.\n" +
                    "• No accounts, no analytics, no ads, no backend.\n" +
                    "• Settings are stored locally on device (DataStore).\n" +
                    "• Only necessary permissions are requested.",
            color = c.textDim,
            fontFamily = FontFamily.Monospace,
            fontSize = 11.sp,
            lineHeight = 17.sp
        )

        Spacer(Modifier.height(24.dp))
        Text(
            text = "root@karal-device:~$ echo \"built with Kotlin + Jetpack Compose\"",
            color = c.primaryDim,
            fontFamily = FontFamily.Monospace,
            fontSize = 11.sp
        )
        Spacer(Modifier.height(24.dp))
    }
}
