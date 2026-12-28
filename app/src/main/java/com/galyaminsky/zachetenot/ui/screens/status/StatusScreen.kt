package com.galyaminsky.zachetenot.ui.screens.status

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import com.galyaminsky.zachetenot.ContentStatus
import com.galyaminsky.zachetenot.R
import com.galyaminsky.zachetenot.ui.StudyPage
import com.galyaminsky.zachetenot.ui.components.AppButton
import com.galyaminsky.zachetenot.ui.components.VariantHeader
import com.galyaminsky.zachetenot.ui.theme.Dimens
import com.galyaminsky.zachetenot.ui.theme.InfoContainer
import com.galyaminsky.zachetenot.ui.theme.Primary
import com.galyaminsky.zachetenot.ui.theme.TextPrimary

@Composable
internal fun StatusScreen(status: ContentStatus, gradeLabel: String, onRetry: () -> Unit, modifier: Modifier = Modifier) {
    if (status == ContentStatus.READY) return
    StudyPage(modifier = modifier) {
        VariantHeader(label = gradeLabel)
        Column(
            modifier = Modifier.fillMaxWidth().background(color = InfoContainer, shape = MaterialTheme.shapes.large)
                .padding(Dimens.Space16),
            verticalArrangement = Arrangement.spacedBy(Dimens.Space12)
        ) {
            if (status == ContentStatus.LOADING) CircularProgressIndicator(color = Primary)
            Text(
                text = stringResource(when (status) {
                    ContentStatus.LOADING -> R.string.learning_loading
                    ContentStatus.EMPTY -> R.string.learning_content_empty
                    ContentStatus.UNAVAILABLE -> R.string.learning_content_unavailable
                    ContentStatus.ERROR -> R.string.learning_content_error
                    ContentStatus.READY -> R.string.learning_directions
                }),
                style = MaterialTheme.typography.headlineMedium,
                color = TextPrimary
            )
        }
        if (status == ContentStatus.ERROR || status == ContentStatus.UNAVAILABLE) {
            AppButton(text = stringResource(R.string.learning_reload), onClick = onRetry, modifier = Modifier.fillMaxWidth())
        }
    }
}
