package com.karal.terminalos

import com.karal.terminalos.data.AppSortMode
import com.karal.terminalos.data.TerminalTheme
import org.junit.Assert.assertEquals
import org.junit.Test

class ModelTest {
    @Test
    fun themeFromId_defaultsToGreen() {
        assertEquals(TerminalTheme.GREEN, TerminalTheme.fromId("unknown"))
        assertEquals(TerminalTheme.AMBER, TerminalTheme.fromId("amber"))
        assertEquals(TerminalTheme.BLUE, TerminalTheme.fromId("blue"))
        assertEquals(TerminalTheme.WHITE, TerminalTheme.fromId("white"))
    }

    @Test
    fun sortModeFromId_defaultsToAlpha() {
        assertEquals(AppSortMode.ALPHA, AppSortMode.fromId("nope"))
        assertEquals(AppSortMode.RECENT, AppSortMode.fromId("recent"))
    }
}
