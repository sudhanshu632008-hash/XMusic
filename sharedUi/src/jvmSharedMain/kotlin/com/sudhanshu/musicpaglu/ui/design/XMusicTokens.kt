package com.sudhanshu.musicpaglu.ui.design

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Immutable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

/**
 * Restrained visual tokens for X Music.
 *
 * AMOLED-first surfaces, crisp typography, and purposeful elevation.
 * Motion and component styling should remain subtle and functional.
 */
@Immutable
object XMusicColors {
    // Dark palette: true-black AMOLED foundation with distinct lifted surfaces.
    val DarkBackground = Color(0xFF000000)
    val DarkSurface = Color(0xFF090909)
    val DarkSurfaceElevated = Color(0xFF141414)
    val DarkOutline = Color(0xFF262626)
    val DarkOnSurface = Color(0xFFF7F7F7)
    val DarkOnSurfaceMuted = Color(0xFF969696)

    // Light palette: neutral paper with readable contrast.
    val LightBackground = Color(0xFFF4F5F7)
    val LightSurface = Color(0xFFFFFFFF)
    val LightSurfaceElevated = Color(0xFFE8EBF0)
    val LightOutline = Color(0xFFDCDFE6)
    val LightOnSurface = Color(0xFF0F1218)
    val LightOnSurfaceMuted = Color(0xFF5C6575)

    // X Music accent: restrained electric lime for active states and focus.
    val Accent = Color(0xFFC6F36B)
    val AccentMuted = Color(0x26C6F36B)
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
