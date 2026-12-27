package com.xmusic.app.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val XBlack = Color(0xFF000000)
private val XSurface = Color(0xFF111114)
private val XAccent = Color(0xFFC7F36B)
private val XMuted = Color(0xFF8D8D98)

@Composable
fun XMusicTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = darkColorScheme(
            primary = XAccent,
            onPrimary = XBlack,
            background = XBlack,
            onBackground = Color.White,
            surface = XSurface,
            onSurface = Color.White,
            secondary = XMuted
        ),
        content = content
    )
}
