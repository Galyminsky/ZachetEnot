package com.galyaminsky.zachetenot.ui.screens.status

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.*
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import com.galyaminsky.zachetenot.ContentStatus
import com.galyaminsky.zachetenot.R
import com.galyaminsky.zachetenot.ui.StudyPage
import com.galyaminsky.zachetenot.ui.components.AppButton
import com.galyaminsky.zachetenot.ui.components.AppButtonStyle
import com.galyaminsky.zachetenot.ui.components.VariantHeader
import com.galyaminsky.zachetenot.ui.components.enotSurface
import com.galyaminsky.zachetenot.ui.theme.*

@Composable
internal fun StatusScreen(status: ContentStatus, gradeLabel: String, onRetry: () -> Unit, modifier: Modifier = Modifier) {
    StudyPage(modifier = modifier, centerBody = true) {
        VariantHeader(label = gradeLabel)
        ContentStatusPanel(status = status, onRetry = onRetry)
    }
}

@Composable
internal fun ContentStatusPanel(status: ContentStatus, onRetry: () -> Unit, onSettings: (() -> Unit)? = null) {
    if (status == ContentStatus.READY) return
    val title = stringResource(when (status) {
        ContentStatus.LOADING -> R.string.learning_loading
        ContentStatus.EMPTY -> R.string.learning_content_empty
        ContentStatus.UNAVAILABLE -> R.string.learning_content_unavailable
        ContentStatus.ERROR -> R.string.learning_content_error
        ContentStatus.READY -> R.string.learning_directions
    })
    Column(modifier = Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(Dimens.Space12)) {
        Column(
            modifier = Modifier.fillMaxWidth()
                .enotSurface(color = if (status == ContentStatus.ERROR) ErrorContainer else Selected)
                .padding(Dimens.Space16)
                .semantics { liveRegion = LiveRegionMode.Polite },
            verticalArrangement = Arrangement.spacedBy(Dimens.Space12),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Text(text = title, style = EnotTypography.SectionTitle,
                color = if (status == ContentStatus.ERROR) Error else Primary, textAlign = TextAlign.Center,
                modifier = Modifier.semantics { heading() })
            if (status == ContentStatus.LOADING) {
                CircularProgressIndicator(color = Primary, trackColor = ProgressTrack)
            } else {
                Image(painter = painterResource(R.drawable.raccoon_thinking), contentDescription = null,
                    modifier = Modifier.size(Dimens.HeroIllustrationWidth, Dimens.HeroIllustrationHeight), contentScale = ContentScale.Fit)
            }
        }
        if (status == ContentStatus.UNAVAILABLE) {
            Text(text = stringResource(R.string.learning_content_installed), style = EnotTypography.Body,
                color = TextPrimary, textAlign = TextAlign.Center, modifier = Modifier.fillMaxWidth())
        }
        if (status == ContentStatus.ERROR) {
            AppButton(text = stringResource(R.string.learning_reload), onClick = onRetry, modifier = Modifier.fillMaxWidth())
        }
        if (status != ContentStatus.LOADING && onSettings != null) {
            AppButton(text = stringResource(R.string.learning_content_settings), onClick = onSettings,
                modifier = Modifier.fillMaxWidth(), style = AppButtonStyle.Secondary)
        }
    }
}
