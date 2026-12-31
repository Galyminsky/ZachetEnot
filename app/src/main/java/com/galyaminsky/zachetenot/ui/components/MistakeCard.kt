package com.galyaminsky.zachetenot.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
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
            shadows = EnotShadows.Subtle)
            .padding(Dimens.Space16),
        verticalArrangement = Arrangement.spacedBy(Dimens.Space12),
    ) {
        Text(text = mistake.questionLabel, style = EnotTypography.Label, color = Primary,
            modifier = Modifier.semantics { heading() })
        Text(text = mistake.questionText, style = EnotTypography.ReviewTitle, color = TextPrimary)
        if (mistake.material.isNotBlank()) {
            TrainingMaterial(material = mistake.material)
        }
        AnswerBlock(title = mistake.yourAnswerLabel, answer = mistake.yourAnswer, ink = TextPrimary, background = ErrorContainer)
        AnswerBlock(title = mistake.correctLabel, answer = mistake.correctAnswer, ink = SuccessInk, background = SuccessContainer)
        if (mistake.ruleText.isNotBlank()) {
            Column(modifier = Modifier.fillMaxWidth().enotSurface(color = Selected, radius = EnotRadius.Input,
                shadows = emptyList()).padding(Dimens.Space12), verticalArrangement = Arrangement.spacedBy(Dimens.Space4)) {
                Text(text = mistake.ruleTitle, style = EnotTypography.Label, color = Primary)
                Text(text = mistake.ruleText, style = EnotTypography.Body, color = TextPrimary)
            }
        }
    }
}

@Composable
private fun AnswerBlock(title: String, answer: String, ink: Color, background: Color) {
    Column(modifier = Modifier.fillMaxWidth().enotSurface(color = background, radius = EnotRadius.Input)
        .padding(Dimens.Space12), verticalArrangement = Arrangement.spacedBy(Dimens.Space4)) {
        Text(text = title, style = EnotTypography.Label, color = ink)
        Text(text = answer, style = EnotTypography.Body, color = TextPrimary)
    }
}