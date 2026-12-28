package com.galyaminsky.zachetenot.ui.theme

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.shadow.Shadow
import androidx.compose.ui.unit.DpOffset
import androidx.compose.ui.unit.dp

object Dimens {
    val Space4 = 4.dp
    val Space8 = 8.dp
    val Space12 = 12.dp
    val Space16 = 16.dp
    val Space18 = 18.dp
    val Space20 = 20.dp
    val Space24 = 24.dp
    val ScreenHorizontalPadding = Space24
    val ContentMaxWidth = 480.dp
    val MinTouchTarget = 48.dp
    val ButtonHeight = 52.dp
    val BorderWidth = 1.dp
    val BorderWidthInput = 1.5.dp
    val BorderWidthSelected = 2.dp
    val SmallIcon = Space18
    val Icon = Space24
    val SelectionMark = 28.dp
    val DirectionCardMinHeight = 112.dp
    val LevelCardMinHeight = 83.dp
    val CompactBrandLogo = 64.dp
    val BrandDecorMax = 72.dp
    val BrandTextMinWidth = 194.dp
    val HeroIllustrationWidth = 106.dp
    val HeroIllustrationHeight = 94.dp
    val HomeHeadingMinWidth = 240.dp
    val WelcomeWidth = 278.dp
    val WelcomeHeight = 246.dp
    val StatusArtWidth = 252.dp
    val StatusArtHeight = 210.dp
    val DialogMaxWidth = 354.dp
    val AboutMaxWidth = 370.dp
    val AboutSoundIcon = 60.dp
    val AboutButtonHeight = 61.dp
    val AboutButtonTop = 26.dp
    val ProgressHeight = 10.dp

    // The bottom navigation panel is sourced from SpeakEnot.
    val NavWideThreshold = 390.dp
    val NavPanelHeight = 64.dp
    val NavMarkerWidth = Space16
    val NavMarkerHeight = 3.dp
    val NavMarkerRadius = BorderWidthInput
}

object EnotRadius {
    val Small = Dimens.Space12
    val Button = Dimens.Space16
    val Input = Dimens.Space18
    val Card = Dimens.Space24
}

object EnotShadows {
    val Card = listOf(
        Shadow(radius = 15.dp, color = Color(0x2B1A3B63), offset = DpOffset(0.dp, 6.dp)),
        Shadow(radius = 3.dp, color = Color(0x141A3B63), offset = DpOffset(0.dp, 2.dp)),
    )
    val Subtle = listOf(
        Shadow(radius = 9.dp, color = Color(0x211A3B63), offset = DpOffset(0.dp, 4.dp)),
        Shadow(radius = 2.dp, color = Color(0x121A3B63), offset = DpOffset(0.dp, 1.dp)),
    )
    val Input = Subtle
    val InputInset = listOf(
        Shadow(radius = 5.dp, color = Color(0x1F1A3B63), offset = DpOffset(0.dp, 2.dp)),
    )
    val Dialog = listOf(
        Shadow(radius = 28.dp, color = Color(0x381A3B63), offset = DpOffset(0.dp, 12.dp)),
        Shadow(radius = 5.dp, color = Color(0x1A1A3B63), offset = DpOffset(0.dp, 2.dp)),
    )
    val Emphasized = listOf(
        Shadow(radius = 4.dp, color = Color(0x1F1A3B63), offset = DpOffset(0.dp, 3.dp)),
        Shadow(radius = 12.dp, color = Color(0x3D1A335C), offset = DpOffset(0.dp, 9.dp)),
    )
    val Raised = listOf(
        Shadow(radius = 17.dp, color = RaisedShadow, offset = DpOffset(0.dp, 6.dp)),
        Shadow(radius = 3.dp, color = ContactShadow, offset = DpOffset(0.dp, 1.dp)),
    )
}