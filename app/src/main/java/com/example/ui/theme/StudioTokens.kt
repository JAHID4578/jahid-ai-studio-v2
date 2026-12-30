package com.example.ui.theme

import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

/**
 * Centralized spacing scale following the 8.dp grid across every screen.
 */
object StudioSpacing {
    val Xxs = 4.dp
    val Xs = 8.dp
    val Sm = 12.dp
    val Md = 16.dp
    val Lg = 20.dp
    val Xl = 24.dp
    val Xxl = 32.dp
    val ScreenHorizontal = 16.dp
    val SectionGap = 24.dp
    val BottomNavSafeSpace = 96.dp
}

/**
 * Centralized extended visual tokens (gradients, glows, scrims) synced with theme mode.
 */
@Immutable
data class StudioExtendedColors(
    val isDark: Boolean,
    val primaryGradientStart: Color,
    val primaryGradientMid: Color,
    val primaryGradientEnd: Color,
    val primaryButtonContent: Color,
    val glowPrimary: Color,
    val glowSecondary: Color,
    val cardBorderStart: Color,
    val cardBorderEnd: Color,
    val heroScrimStart: Color,
    val heroScrimEnd: Color,
    val ambientTopGlow: Color,
    val ambientCornerGlow: Color,
    val success: Color,
    val heroOverlayText: Color,
    val heroOverlayMuted: Color,
) {
    val primaryGradientBrush: Brush
        get() = Brush.linearGradient(
            colors = listOf(primaryGradientStart, primaryGradientMid, primaryGradientEnd),
        )

    val subtleBorderBrush: Brush
        get() = Brush.linearGradient(
            colors = listOf(cardBorderStart, cardBorderEnd),
        )

    val heroScrimBrush: Brush
        get() = Brush.horizontalGradient(
            colors = listOf(heroScrimStart, heroScrimEnd),
        )

    val heroVerticalScrimBrush: Brush
        get() = Brush.verticalGradient(
            colors = listOf(Color.Transparent, heroScrimStart),
        )
}

val NightExtendedColors = StudioExtendedColors(
    isDark = true,
    primaryGradientStart = NightGradientStart,
    primaryGradientMid = NightGradientMid,
    primaryGradientEnd = NightGradientEnd,
    primaryButtonContent = NightButtonContent,
    glowPrimary = NightGlowPrimary,
    glowSecondary = NightGlowSecondary,
    cardBorderStart = NightCardBorderStart,
    cardBorderEnd = NightCardBorderEnd,
    heroScrimStart = NightHeroScrimStart,
    heroScrimEnd = NightHeroScrimEnd,
    ambientTopGlow = NightAmbientTopGlow,
    ambientCornerGlow = NightAmbientCornerGlow,
    success = NightSuccess,
    heroOverlayText = WhitePure,
    heroOverlayMuted = NightOnPrimaryContainer,
)

val DayExtendedColors = StudioExtendedColors(
    isDark = false,
    primaryGradientStart = DayGradientStart,
    primaryGradientMid = DayGradientMid,
    primaryGradientEnd = DayGradientEnd,
    primaryButtonContent = DayButtonContent,
    glowPrimary = DayGlowPrimary,
    glowSecondary = DayGlowSecondary,
    cardBorderStart = DayCardBorderStart,
    cardBorderEnd = DayCardBorderEnd,
    heroScrimStart = DayHeroScrimStart,
    heroScrimEnd = DayHeroScrimEnd,
    ambientTopGlow = DayAmbientTopGlow,
    ambientCornerGlow = DayAmbientCornerGlow,
    success = DaySuccess,
    heroOverlayText = WhitePure,
    heroOverlayMuted = DayPrimaryContainer,
)

val LocalStudioColors = staticCompositionLocalOf { NightExtendedColors }
