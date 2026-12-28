package com.galyaminsky.zachetenot.ui.screens.result

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import com.galyaminsky.zachetenot.R
import com.galyaminsky.zachetenot.domain.model.TestResult
import com.galyaminsky.zachetenot.ui.StudyPage
import com.galyaminsky.zachetenot.ui.components.AppButton
import com.galyaminsky.zachetenot.ui.components.AppButtonStyle
import com.galyaminsky.zachetenot.ui.components.StatTile
import com.galyaminsky.zachetenot.ui.components.VariantHeader
import com.galyaminsky.zachetenot.ui.theme.Dimens
import com.galyaminsky.zachetenot.ui.theme.Selected
import com.galyaminsky.zachetenot.ui.theme.TextPrimary

@Composable
fun ResultScreen(
    contextLine: String,
    title: String,
    result: TestResult,
    onReview: () -> Unit,
    onRetry: () -> Unit,
    onList: () -> Unit,
    modifier: Modifier = Modifier
) {
    StudyPage(modifier = modifier) {
        VariantHeader(label = contextLine)
        Text(text = stringResource(R.string.figma_result_title), style = MaterialTheme.typography.headlineLarge, color = TextPrimary)
        Column(
            modifier = Modifier.fillMaxWidth().background(color = Selected, shape = MaterialTheme.shapes.large)
                .padding(Dimens.Space16),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(Dimens.Space8)
        ) {
            Image(painter = painterResource(R.drawable.figma_cup), contentDescription = null)
            Text(text = title, style = MaterialTheme.typography.headlineMedium, color = TextPrimary)
            Text(
                text = stringResource(R.string.learning_points, result.correctCount, result.totalCount),
                style = MaterialTheme.typography.titleLarge,
                color = TextPrimary
            )
        }
        StatTile(
            value = result.incorrectCount.toString(),
            label = stringResource(R.string.figma_result_errors),
            modifier = Modifier.fillMaxWidth()
        )
        AppButton(text = stringResource(R.string.learning_review), onClick = onReview, modifier = Modifier.fillMaxWidth())
        AppButton(text = stringResource(R.string.learning_new_session), onClick = onRetry,
            modifier = Modifier.fillMaxWidth(), style = AppButtonStyle.Secondary)
        AppButton(text = stringResource(R.string.learning_directions), onClick = onList,
            modifier = Modifier.fillMaxWidth(), style = AppButtonStyle.Text)
    }
}
