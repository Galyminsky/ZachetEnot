package com.galyaminsky.zachetenot.ui.screens.result

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.*
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.galyaminsky.zachetenot.R
import com.galyaminsky.zachetenot.domain.model.TestResult
import com.galyaminsky.zachetenot.ui.StudyPage
import com.galyaminsky.zachetenot.ui.components.*
import com.galyaminsky.zachetenot.ui.theme.*

@Composable
fun ResultScreen(
    contextLine: String,
    title: String,
    result: TestResult,
    onReview: () -> Unit,
    onRetry: () -> Unit,
    onTopics: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val allCorrect = result.incorrectCount == 0
    val noneCorrect = result.correctCount == 0
    val artwork = when {
        allCorrect -> R.drawable.raccoon_success
        noneCorrect -> R.drawable.raccoon_thinking
        else -> R.drawable.raccoon_happy
    }
    StudyPage(modifier = modifier, topPadding = Dimens.Space16, bottomPadding = Dimens.Space12,
        verticalArrangement = Arrangement.spacedBy(Dimens.Space20),
        footer = {
            Column(modifier = Modifier.fillMaxWidth().padding(vertical = Dimens.Space8),
                verticalArrangement = Arrangement.spacedBy(Dimens.Space8)) {
                if (!allCorrect) AppButton(text = stringResource(R.string.learning_review_errors), onClick = onReview,
                    modifier = Modifier.fillMaxWidth())
                AppButton(text = stringResource(R.string.learning_new_training), onClick = onRetry,
                    modifier = Modifier.fillMaxWidth(), style = if (allCorrect) AppButtonStyle.Primary else AppButtonStyle.Secondary,
                    outlineColor = Accent, textStyle = if (allCorrect) EnotTypography.ActionLabel else EnotTypography.CompactAction)
                AppButton(text = stringResource(R.string.learning_back_to_topics), onClick = onTopics,
                    modifier = Modifier.fillMaxWidth(), style = AppButtonStyle.Text)
            }
        }) {
        Column(verticalArrangement = Arrangement.spacedBy(Dimens.Space4)) {
            Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(Dimens.Space8)) {
                Text(text = stringResource(R.string.learning_result_title), style = EnotTypography.ResultLabel,
                    color = TextPrimary, modifier = Modifier.weight(1f).semantics { heading() })
                if (contextLine.isNotBlank()) InfoChip(text = contextLine)
            }
            Text(text = title, style = EnotTypography.BodySmall, color = TextSecondary)
        }
        Column(modifier = Modifier.fillMaxWidth().padding(top = Dimens.Space20, bottom = Dimens.Space8),
            horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(Dimens.Space12)) {
            Image(painter = painterResource(artwork), contentDescription = null, contentScale = ContentScale.Fit,
                modifier = Modifier.widthIn(max = 206.dp).fillMaxWidth().aspectRatio(if (allCorrect) 1f else 206f / 188f))
            Text(text = stringResource(when {
                allCorrect -> R.string.learning_result_all_correct
                noneCorrect -> R.string.learning_result_review
                else -> R.string.learning_result_complete
            }), style = EnotTypography.ResultTitle, color = TextPrimary, textAlign = TextAlign.Center)
            if (!allCorrect) Text(text = stringResource(R.string.learning_result_support),
                style = EnotTypography.Body, color = TextPrimary, textAlign = TextAlign.Center)
        }
        Row(modifier = Modifier.fillMaxWidth().enotSurface(color = Surface, radius = Dimens.Space20,
            border = BorderStroke(width = Dimens.BorderWidth, color = Border), shadows = EnotShadows.Card)
            .padding(horizontal = Dimens.Space16, vertical = 14.dp),
            horizontalArrangement = Arrangement.spacedBy(Dimens.Space8), verticalAlignment = Alignment.CenterVertically) {
            Column(modifier = Modifier.weight(1f).semantics(mergeDescendants = true) {},
                horizontalAlignment = Alignment.CenterHorizontally) {
                Text(text = stringResource(R.string.learning_score_fraction, result.correctCount, result.totalCount),
                    style = EnotTypography.Display, color = SuccessInk, textAlign = TextAlign.Center)
                Text(text = stringResource(R.string.learning_result_hits), style = EnotTypography.BodySmall,
                    color = TextSecondary, textAlign = TextAlign.Center)
            }
            Column(modifier = Modifier.weight(1f).semantics(mergeDescendants = true) {},
                horizontalAlignment = Alignment.CenterHorizontally) {
                Text(text = result.incorrectCount.toString(), style = EnotTypography.Display,
                    color = if (allCorrect) TextPrimary else Error)
                Text(text = stringResource(R.string.learning_result_misses), style = EnotTypography.BodySmall,
                    color = TextSecondary, textAlign = TextAlign.Center)
            }
        }
        Row(modifier = Modifier.fillMaxWidth().heightIn(min = 44.dp)
            .enotSurface(color = Selected, radius = 10.dp, shadows = emptyList())
            .padding(horizontal = Dimens.Space12, vertical = Dimens.Space4),
            verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(Dimens.Space8)) {
            Text(text = stringResource(R.string.learning_result_count), style = EnotTypography.Body,
                color = TextPrimary, modifier = Modifier.weight(1f))
            Text(text = result.totalCount.toString(), style = EnotTypography.Title, color = Primary)
        }
    }
}
