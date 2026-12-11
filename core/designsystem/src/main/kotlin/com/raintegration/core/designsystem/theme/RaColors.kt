package com.raintegration.core.designsystem.theme

import androidx.compose.material3.lightColorScheme
import androidx.compose.ui.graphics.Color

object RaColors {
    val Ink = Color(0xFF0F1B2D)
    val InkDeep = Color(0xFF0A1322)
    val TextSecondary = Color(0xFF566173)
    val TextTertiary = Color(0xFF8A94A3)
    val Background = Color(0xFFF5F7FA)
    val White = Color(0xFFFFFFFF)
    val SurfaceMuted = Color(0xFFEEF1F5)
    val Border = Color(0xFFE3E7ED)
    val BorderStrong = Color(0xFFCDD3DC)
    val Primary = Color(0xFF1F6FE5)
    val PrimaryDeep = Color(0xFF1655BD)
    val PrimaryMist = Color(0xFFEAF1FD)
    val Success = Color(0xFF1F8A57)
    val SuccessMist = Color(0xFFE6F4EC)
    val Warning = Color(0xFFA86400)
    val WarningMist = Color(0xFFFCF1DE)
    val Violet = Color(0xFF6447D1)
    val VioletMist = Color(0xFFEFEBFB)
    val TabInactive = Color(0xFF8A94A3)
    val FieldFill = Color(0xFFFFFFFF)
    val FieldBorder = Color(0xFFCDD3DC)
    val ErrorFill = Color(0xFFFDECEC)
    val ErrorBorder = Color(0xFFF5C2C0)
    val ErrorText = Color(0xFFB42318)
    val ErrorDeep = Color(0xFF8F1C13)
    val Stage = Color(0xFF130C1C)
    val StageDeep = Color(0xFF0A0710)
    val StageRaised = Color(0xFF1E1530)
    val StageHigh = Color(0xFF2A1F42)
    val StageLine = Color(0xFF3A2D57)
    val StageText = Color(0xFFF3EEFC)
    val StageMuted = Color(0xFFA197BA)
    val Tune = Color(0xFF34D399)
    val TuneGlow = Color(0x5534D399)
    val Near = Color(0xFFFBBF24)
    val Far = Color(0xFFF87171)
    val Accent = Color(0xFF9B5CF6)
    val AccentDeep = Color(0xFF6D3BE0)
    val AccentSoft = Color(0xFFC9A8FF)
    val AccentGlow = Color(0x669B5CF6)
    val Overlay = Color(0x0A, 0x13, 0x22, 0xC7)
    val ToyRed = Color(0xFFF2545B)
    val ToyOrange = Color(0xFFFF9F1C)
    val ToyYellow = Color(0xFFFFD23F)
    val ToyGreen = Color(0xFF3BCEAC)
    val ToyBlue = Color(0xFF3A86FF)
    val ToyViolet = Color(0xFF9B5DE5)
    val Toys = listOf(ToyRed, ToyOrange, ToyYellow, ToyGreen, ToyBlue, ToyViolet)
    val TrailMint = Color(0xFF4ADE80)
    val TrailOrange = Color(0xFFFF8A4C)
    val TrailSky = Color(0xFF38BDF8)
    val TrailPink = Color(0xFFFF5D8F)
    val TrailViolet = Color(0xFFA374FF)
    val TrailGold = Color(0xFFFFC23D)
    val TrailTeal = Color(0xFF2DD4BF)
    val TrailCoral = Color(0xFFFF6B6B)
    val TrailIndigo = Color(0xFF818CF8)
    val Trail = listOf(TrailMint, TrailOrange, TrailSky, TrailPink, TrailViolet, TrailGold, TrailTeal, TrailCoral, TrailIndigo)

    internal val LightScheme = lightColorScheme(
        primary = Primary,
        onPrimary = White,
        secondary = Ink,
        onSecondary = White,
        tertiary = Violet,
        background = Background,
        onBackground = Ink,
        surface = White,
        onSurface = Ink,
        onSurfaceVariant = TextSecondary,
        outline = Border,
        error = ErrorText,
    )
}
