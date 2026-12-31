package com.galyaminsky.zachetenot.ui.theme

import androidx.compose.material3.Typography
import androidx.compose.ui.text.PlatformTextStyle
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontSynthesis
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import com.galyaminsky.zachetenot.R

private val Nunito = FontFamily(
    Font(R.font.nunito_regular, FontWeight.Normal),
    Font(R.font.nunito_semibold, FontWeight.SemiBold),
    Font(R.font.nunito_bold, FontWeight.Bold),
    Font(R.font.nunito_extra_bold, FontWeight.ExtraBold),
)

// Figma AUTO line height remains unspecified, as in ZadachEnot.
object EnotTypography {
    val Body = TextStyle(
        fontFamily = Nunito,
        fontWeight = FontWeight.SemiBold,
        fontSynthesis = FontSynthesis.None,
        fontSize = 16.sp,
        letterSpacing = 0.sp,
        platformStyle = PlatformTextStyle(includeFontPadding = false),
    )
    val Display = Body.copy(fontSize = 35.sp, fontWeight = FontWeight.ExtraBold)
    val Headline = Display.copy(fontSize = 29.sp)
    val ResultLabel = Display.copy(fontSize = 19.sp, lineHeight = 26.sp)
    val ResultTitle = Display.copy(fontSize = 30.sp, lineHeight = 34.sp)
    val Title = Display.copy(fontSize = 21.sp)
    val BodySmall = Body.copy(fontSize = 14.sp, fontWeight = FontWeight.Normal)
    val Label = Body.copy(fontSize = 12.sp, fontWeight = FontWeight.Bold)
    val BrandTitle = Display.copy(fontSize = 26.sp)
    val BrandSubtitle = Body.copy(fontSize = 12.sp)
    val WelcomeTitle = Display.copy(fontSize = 36.sp, lineHeight = 40.32.sp)
    val ScreenTitle = Display.copy(fontSize = 32.sp, lineHeight = 35.84.sp)
    val DialogTitle = Display.copy(fontSize = 26.sp)
    val SectionTitle = Display.copy(fontSize = 24.sp)
    val DirectionTitle = Display.copy(fontSize = 23.sp)
    val AboutBrandTitle = Display.copy(fontSize = 22.sp)
    val ActionLabel = Display.copy(fontSize = 20.sp)
    val BackArrow = BodySmall.copy(fontSize = 26.sp)
    val Navigation = Display.copy(fontSize = 17.sp)
    val CaptionEmphasis = Display.copy(fontSize = 14.sp)
    val CompactAction = Display.copy(fontSize = 16.sp)
    val BodyLarge = Body.copy(fontSize = 18.sp)
    val BodyStrong = BodyLarge.copy(fontWeight = FontWeight.Bold)
    val TaskBody = BodyLarge.copy(lineHeight = 23.76.sp)
    val ReviewBody = BodyLarge.copy(lineHeight = 22.5.sp)
    val ReviewTitle = Title.copy(lineHeight = 26.25.sp)
    val Instruction = Body.copy(fontSize = 17.sp)
    val Description = Body.copy(fontSize = 15.sp)
    val Supporting = Description.copy(fontWeight = FontWeight.Bold)
    val Link = Body.copy(fontWeight = FontWeight.Bold)
    val TabActive = BrandSubtitle
    val TabInactive = BrandSubtitle.copy(fontWeight = FontWeight.Normal)
}

val AppTypography = Typography(
    displayLarge = EnotTypography.Display,
    displayMedium = EnotTypography.Display,
    displaySmall = EnotTypography.Display,
    headlineLarge = EnotTypography.WelcomeTitle,
    headlineMedium = EnotTypography.ScreenTitle,
    headlineSmall = EnotTypography.DialogTitle,
    titleLarge = EnotTypography.Title,
    titleMedium = EnotTypography.ActionLabel,
    titleSmall = EnotTypography.Instruction,
    bodyLarge = EnotTypography.BodyLarge,
    bodyMedium = EnotTypography.Body,
    bodySmall = EnotTypography.BodySmall,
    labelLarge = EnotTypography.ActionLabel,
    labelMedium = EnotTypography.Link,
    labelSmall = EnotTypography.Label,
)