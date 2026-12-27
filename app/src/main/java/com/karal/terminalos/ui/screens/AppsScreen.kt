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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.karal.terminalos.data.AppEntry
import com.karal.terminalos.data.AppSortMode
import com.karal.terminalos.ui.components.EmptyState
import com.karal.terminalos.ui.components.SectionHeader
import com.karal.terminalos.ui.components.TerminalButton
import com.karal.terminalos.ui.components.TerminalChip
import com.karal.terminalos.ui.components.TerminalDivider
import com.karal.terminalos.ui.components.TerminalTextField
import com.karal.terminalos.ui.theme.T

@Composable
fun AppsScreen(
    apps: List<AppEntry>,
    search: String,
    sortMode: AppSortMode,
    isLoading: Boolean,
    onSearchChange: (String) -> Unit,
    onSortChange: (AppSortMode) -> Unit,
    onLaunch: (AppEntry) -> Unit,
    onRefresh: () -> Unit
) {
    val c = T.colors
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(c.bg)
            .padding(horizontal = 16.dp, vertical = 12.dp)
    ) {
        SectionHeader(title = "APPLICATIONS", subtitle = "Installed launchable packages")
        TerminalDivider()
        TerminalTextField(
            value = search,
            onValueChange = onSearchChange,
            placeholder = "search applications..."
        )
        Spacer(modifier = Modifier.height(10.dp))
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text("SORT:", color = c.textDim, fontFamily = FontFamily.Monospace, fontSize = 12.sp)
            Spacer(modifier = Modifier.width(8.dp))
            TerminalChip(text = "A-Z", selected = sortMode == AppSortMode.ALPHA, onClick = { onSortChange(AppSortMode.ALPHA) })
            Spacer(modifier = Modifier.width(8.dp))
            TerminalChip(text = "RECENT", selected = sortMode == AppSortMode.RECENT, onClick = { onSortChange(AppSortMode.RECENT) })
            Spacer(modifier = Modifier.weight(1f))
            TerminalButton(text = "REFRESH", onClick = onRefresh)
        }
        Spacer(modifier = Modifier.height(6.dp))
        Text(
            text = "${apps.size} package(s) found",
            color = c.textDim,
            fontFamily = FontFamily.Monospace,
            fontSize = 11.sp
        )
        TerminalDivider()

        if (isLoading) {
            EmptyState("Scanning packages...")
        } else if (apps.isEmpty()) {
            EmptyState(if (search.isBlank()) "No launchable apps found" else "No match for \"$search\"")
        } else {
            LazyColumn(modifier = Modifier.fillMaxSize()) {
                itemsIndexed(apps, key = { _, a -> a.packageName + ":" + (a.className ?: "") }) { index, app ->
                    AppRow(
                        index = index + 1,
                        app = app,
                        onClick = { onLaunch(app) },
                        showPackage = true
                    )
                }
                item { Spacer(modifier = Modifier.height(24.dp)) }
            }
        }
    }
}
