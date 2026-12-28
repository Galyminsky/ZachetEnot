package com.galyaminsky.zachetenot.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import com.galyaminsky.zachetenot.ui.theme.*

data class MistakeUi(
    val questionLabel: String,
    val questionText: String,
    val yourAnswerLabel: String,
    val yourAnswer: String,
    val correctLabel: String,
    val correctAnswer: String,
    val ruleTitle: String,
    val ruleText: String,
    val material: String = "",
)

@Composable
fun MistakeCard(mistake: MistakeUi, modifier: Modifier = Modifier) {
    Column(
        modifier = modifier.fillMaxWidth().enotSurface(color = Surface,
            border = BorderStroke(width = Dimens.BorderWidth, color = Border), shadows = EnotShadows.Card)
            .padding(Dimens.Space16),
        verticalArrangement = Arrangement.spacedBy(Dimens.Space12),
    ) {
        Text(text = mistake.questionLabel, style = EnotTypography.CaptionEmphasis, color = Primary)
        Text(text = mistake.questionText, style = EnotTypography.TaskBody, color = TextPrimary)
        if (mistake.material.isNotBlank()) {
            HorizontalDivider(color = Border)
            Text(text = mistake.material, style = EnotTypography.ReviewBody, color = TextPrimary)
        }
        AnswerBlock(title = mistake.yourAnswerLabel, answer = mistake.yourAnswer, ink = Error, background = ErrorContainer)
        AnswerBlock(title = mistake.correctLabel, answer = mistake.correctAnswer, ink = Success, background = SuccessContainer)
        AnswerBlock(title = mistake.ruleTitle, answer = mistake.ruleText, ink = Primary, background = Selected)
    }
}

@Composable
private fun AnswerBlock(title: String, answer: String, ink: Color, background: Color) {
    Column(modifier = Modifier.fillMaxWidth().enotSurface(color = background, radius = EnotRadius.Input)
        .padding(Dimens.Space12), verticalArrangement = Arrangement.spacedBy(Dimens.Space4)) {
        Text(text = title, style = EnotTypography.Supporting, color = ink)
        Text(text = answer, style = EnotTypography.ReviewBody, color = TextPrimary)
    }
}