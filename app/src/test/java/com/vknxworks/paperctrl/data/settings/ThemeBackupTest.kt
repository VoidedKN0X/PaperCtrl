package com.vknxworks.paperctrl.data.settings

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class ThemeBackupTest {
    @Test
    fun `the theme travels in a settings file`() {
        val file = SettingsBackup.encode(AppSettings(theme = ThemeChoice.LIGHT))
        val read = SettingsBackup.decode(file)!!
        assertEquals(ThemeChoice.LIGHT, read.applyTo(AppSettings()).theme)
    }

    @Test
    fun `a file without a theme or with an unknown one keeps the current choice`() {
        val current = AppSettings(theme = ThemeChoice.DARK)
        assertEquals(ThemeChoice.DARK, SettingsBackup().applyTo(current).theme)
        assertEquals(ThemeChoice.DARK, SettingsBackup(theme = "SEPIA").applyTo(current).theme)
        // "Pure black" is no longer a choice of its own.
        assertEquals(ThemeChoice.DARK, SettingsBackup(theme = "BLACK").applyTo(current).theme)
    }

    @Test
    fun `an import that changes the theme says so`() {
        val changes = settingChanges(AppSettings(), AppSettings(theme = ThemeChoice.DARK))
        assertTrue(changes.any { it.fromLabel == ThemeChoice.SYSTEM.label && it.toLabel == ThemeChoice.DARK.label })
    }

    @Test
    fun `each choice maps to Android's night mode`() {
        assertEquals(listOf(0, 2, 1, 2), ThemeChoice.entries.map { it.nightMode })
    }
}
