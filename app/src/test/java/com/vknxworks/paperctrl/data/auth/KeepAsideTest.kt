package com.vknxworks.paperctrl.data.auth

import androidx.datastore.preferences.core.mutablePreferencesOf
import androidx.datastore.preferences.core.stringPreferencesKey
import org.junit.Assert.assertEquals
import org.junit.Test

class KeepAsideTest {
    @Test
    fun theSameListIsKeptOnceAndAnotherOneBesideIt() {
        val list = stringPreferencesKey("list")
        val p = mutablePreferencesOf(list to "damaged")
        for (start in 1L..3L) p.keepAside("aside_", "damaged", start)
        p.keepAside("aside_", "damaged too", 4)
        assertEquals(mapOf("list" to "damaged", "aside_1" to "damaged", "aside_4" to "damaged too"), p.asMap().mapKeys { it.key.name })
    }

    /** Signed out of the last one: nothing that could hold a sign-in stays, and the rest does. */
    @Test
    fun whatWasSetAsideGoes() {
        val p = mutablePreferencesOf(stringPreferencesKey("list") to "[]", stringPreferencesKey("theme") to "DARK")
        for (n in 1L..2L) p.keepAside("aside_", "damaged $n", n)
        p.dropAsides("aside_")
        assertEquals(setOf("list", "theme"), p.asMap().keys.map { it.name }.toSet())
    }
}
