package com.galyaminsky.zachetenot.ui.screens.result

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.*
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalConfiguration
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
    val allCorrect = result.correctCount == result.totalCount
    val noneCorrect = result.correctCount == 0
    val bannerColor = when {
        allCorrect -> SuccessContainer
        noneCorrect -> Warm
        else -> Selected
    }
    val artwork = when {
        allCorrect -> R.drawable.raccoon_success
        noneCorrect -> R.drawable.raccoon_thinking
        else -> R.drawable.raccoon_happy
    }
    val message = stringResource(when {
        allCorrect -> R.string.learning_result_all_correct
        noneCorrect -> R.string.learning_result_keep_trying
        else -> R.string.learning_result_some_correct
    })
    val artHeight = (LocalConfiguration.current.screenHeightDp.dp / 5)
        .coerceIn(Dimens.HeroIllustrationHeight, Dimens.StatusArtHeight)
    StudyPage(modifier = modifier, balance = true) {
        Column(verticalArrangement = Arrangement.spacedBy(Dimens.Space8)) {
            FlowRow(modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween, verticalArrangement = Arrangement.spacedBy(Dimens.Space8),
                itemVerticalAlignment = Alignment.CenterVertically) {
                Text(text = stringResource(R.string.learning_result_title), style = EnotTypography.Headline,
                    color = TextPrimary, modifier = Modifier.semantics { heading() })
                InfoChip(text = contextLine)
            }
            Text(text = title, style = EnotTypography.BodyStrong, color = TextSecondary)
        }
        Column(
            modifier = Modifier.fillMaxWidth().padding(vertical = Dimens.Space16)
                .enotSurface(color = bannerColor, shadows = EnotShadows.Card)
                .padding(Dimens.Space16),
            verticalArrangement = Arrangement.spacedBy(Dimens.Space8),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Image(painter = painterResource(artwork), contentDescription = null, contentScale = ContentScale.Fit,
                modifier = Modifier.size(Dimens.StatusArtWidth, artHeight))
            Text(text = stringResource(R.string.learning_result_correct_total, result.correctCount, result.totalCount),
                style = EnotTypography.Display, color = if (allCorrect) Success else Primary, textAlign = TextAlign.Center)
            Text(text = stringResource(R.string.learning_result_error_total, result.incorrectCount),
                style = EnotTypography.BodyStrong, color = TextPrimary, textAlign = TextAlign.Center)
            Text(text = message, style = EnotTypography.TaskBody, color = TextPrimary, textAlign = TextAlign.Center)
        }
        Column(verticalArrangement = Arrangement.spacedBy(Dimens.Space12)) {
            if (result.incorrectCount > 0) {
                AppButton(text = stringResource(R.string.learning_review_errors), onClick = onReview,
                    modifier = Modifier.fillMaxWidth())
            }
            AppButton(text = stringResource(R.string.learning_new_training), onClick = onRetry,
                modifier = Modifier.fillMaxWidth(), trailingIcon = R.drawable.ic_lucide_rotate_ccw,
                style = if (result.incorrectCount == 0) AppButtonStyle.Primary else AppButtonStyle.Secondary)
            AppButton(text = stringResource(R.string.learning_back_to_topics), onClick = onTopics,
                modifier = Modifier.fillMaxWidth(), style = AppButtonStyle.Text)
        }
    }
}