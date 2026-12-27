package com.sudhanshu.musicpaglu.ui.design

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Immutable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

/**
 * Restrained visual tokens for X Music.
 *
 * Designed around clear typographic hierarchy, high-contrast surfaces,
 * and purposeful elevation rather than uniform pill-rounding or heavy glass.
 */
@Immutable
object XMusicColors {
    // Dark palette (obsidian slate, avoiding harsh pure #000000 crush)
    val DarkBackground = Color(0xFF0B0D12)
    val DarkSurface = Color(0xFF12151E)
    val DarkSurfaceElevated = Color(0xFF1A1E29)
    val DarkOutline = Color(0xFF252A38)
    val DarkOnSurface = Color(0xFFF5F7FA)
    val DarkOnSurfaceMuted = Color(0xFF8B95A7)

    // Light palette (soft neutral paper, avoiding stark glare)
    val LightBackground = Color(0xFFF4F5F7)
    val LightSurface = Color(0xFFFFFFFF)
    val LightSurfaceElevated = Color(0xFFE8EBF0)
    val LightOutline = Color(0xFFDCDFE6)
    val LightOnSurface = Color(0xFF0F1218)
    val LightOnSurfaceMuted = Color(0xFF5C6575)

    // Brand accent (acoustic teal; used sparingly for active indicators & focus)
    val Accent = Color(0xFF14B8A6)
    val AccentMuted = Color(0x2614B8A6)
    val Favorite = Color(0xFFFA2D48)
}

@Immutable
object XMusicSpacing {
    val xs: Dp = 4.dp
    val sm: Dp = 8.dp
    val md: Dp = 12.dp
    val lg: Dp = 16.dp
    val xl: Dp = 24.dp
    val xxl: Dp = 32.dp
    val minTouchTarget: Dp = 48.dp
}

@Immutable
object XMusicShapes {
    val Thumbnail = RoundedCornerShape(8.dp)
    val Card = RoundedCornerShape(12.dp)
    val Sheet = RoundedCornerShape(topStart = 20.dp, topEnd = 20.dp)
    val ArtworkStage = RoundedCornerShape(16.dp)
    val Pill = RoundedCornerShape(999.dp)
}
