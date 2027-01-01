package com.vknxworks.paperctrl.ui.components

import org.junit.Assert.assertEquals
import org.junit.Test

class ScrollPullTest {
    @Test
    fun `a page held near an end pulls the list that way`() {
        assertEquals(0f, scrollPull(300f, 600f), 0f)
        assertEquals(0f, scrollPull(80f, 600f), 0f)
        assertEquals(-0.5f, scrollPull(40f, 600f), 0.001f)
        assertEquals(-1f, scrollPull(-20f, 600f), 0f)
        assertEquals(0.5f, scrollPull(560f, 600f), 0.001f)
        assertEquals(1f, scrollPull(700f, 600f), 0f)
    }

    @Test
    fun `a low list keeps room between its ends`() {
        assertEquals(0f, scrollPull(60f, 120f), 0f)
        assertEquals(-1f, scrollPull(0f, 0f), 0f)
    }
}
