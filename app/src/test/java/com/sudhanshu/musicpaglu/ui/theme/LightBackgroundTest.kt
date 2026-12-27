package com.sudhanshu.musicpaglu.ui.theme

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

/** The Light theme's page is #F4F5F7, and its cards and sheets stay lighter than it. */
class LightBackgroundTest {
    @Test
    fun theLightPageIsASoftGreyUnderLighterSurfaces() {
        assertEquals(Color(0xFFF4F5F7), LightBackground)
        // The surfaces the Light theme lays on it (see Theme.kt's LightColors).
        assertTrue(Color(0xFFFFFFFF).luminance() > LightBackground.luminance())
    }
}
