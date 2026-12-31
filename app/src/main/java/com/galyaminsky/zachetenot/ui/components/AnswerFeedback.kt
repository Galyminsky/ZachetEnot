package com.galyaminsky.zachetenot.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.galyaminsky.zachetenot.R
import com.galyaminsky.zachetenot.ui.theme.*

@Composable
internal fun AnswerMark(correct: Boolean) {
    Icon(
        painter = painterResource(if (correct) R.drawable.ic_lucide_circle_check else R.drawable.ic_lucide_circle_x),
        contentDescription = stringResource(if (correct) R.string.learning_correct else R.string.learning_incorrect),
        modifier = Modifier.size(Dimens.Icon),
        tint = if (correct) Success else Error,
    )
}

@Composable
internal fun AnswerFeedback(
    isCorrect: Boolean,
    answer: String,
    explanation: String,
    modifier: Modifier = Modifier,
    separateExplanation: Boolean = false,
) {
    val statusColor = if (isCorrect) SuccessContainer else ErrorContainer
    Column(
        modifier = modifier.fillMaxWidth()
            .enotSurface(color = if (separateExplanation) Selected else statusColor,
                radius = EnotRadius.Input, shadows = EnotShadows.Subtle)
            .padding(14.dp)
            .semantics(mergeDescendants = true) { liveRegion = LiveRegionMode.Polite },
        verticalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        Row(modifier = Modifier.fillMaxWidth()
            .background(color = statusColor, shape = RoundedCornerShape(EnotRadius.Small))
            .padding(horizontal = Dimens.Space8, vertical = 6.dp),
            horizontalArrangement = Arrangement.spacedBy(Dimens.Space8), verticalAlignment = Alignment.CenterVertically) {
            AnswerMark(correct = isCorrect)
            Text(text = stringResource(if (isCorrect) R.string.learning_correct else R.string.learning_incorrect),
                style = EnotTypography.Label, color = TextPrimary)
        }
        Text(text = stringResource(R.string.learning_correct_value, answer),
            style = EnotTypography.Body, color = SuccessInk)
        if (explanation.isNotBlank()) {
            Text(text = stringResource(R.string.learning_explanation), style = EnotTypography.Label, color = Primary)
            Text(text = explanation, style = EnotTypography.Body, color = TextPrimary)
        }
    }
}
