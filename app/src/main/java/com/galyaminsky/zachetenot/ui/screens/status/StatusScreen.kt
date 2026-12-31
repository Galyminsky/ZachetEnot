package com.galyaminsky.zachetenot.ui.screens.status

import androidx.compose.foundation.layout.*
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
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
    StudyPage(modifier = modifier, centerBody = true, header = { VariantHeader(label = gradeLabel) }) {
        ContentStatusPanel(status = status, onRetry = onRetry)
    }
}

@Composable
internal fun ContentStatusPanel(status: ContentStatus, onRetry: () -> Unit, onSettings: (() -> Unit)? = null) {
    if (status == ContentStatus.READY) return
    val title = when (status) {
        ContentStatus.LOADING -> R.string.learning_loading
        ContentStatus.EMPTY -> R.string.learning_bank_empty
        ContentStatus.UNAVAILABLE -> R.string.learning_bank_unavailable
        ContentStatus.ERROR -> R.string.learning_bank_error
        ContentStatus.READY -> return
    }
    val note = when (status) {
        ContentStatus.EMPTY -> R.string.learning_bank_empty_note
        ContentStatus.UNAVAILABLE -> R.string.learning_bank_unavailable_note
        ContentStatus.ERROR -> R.string.learning_bank_error_note
        else -> null
    }
    Column(modifier = Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(Dimens.Space8)) {
        Column(
            modifier = Modifier.fillMaxWidth().enotSurface(color = when (status) {
                ContentStatus.ERROR -> ErrorContainer
                ContentStatus.LOADING -> Selected
                else -> Warm
            }).padding(Dimens.Space16).semantics { liveRegion = LiveRegionMode.Polite },
            verticalArrangement = Arrangement.spacedBy(Dimens.Space12),
        ) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(Dimens.Space8)) {
                if (status == ContentStatus.LOADING) CircularProgressIndicator(
                    modifier = Modifier.size(Dimens.Icon), color = Primary, strokeWidth = 2.dp)
                else Icon(painter = painterResource(if (status == ContentStatus.ERROR) R.drawable.ic_lucide_circle_alert
                    else R.drawable.ic_book_open), contentDescription = null,
                    modifier = Modifier.size(22.dp), tint = if (status == ContentStatus.ERROR) Error else Primary)
                Text(text = stringResource(title), style = EnotTypography.Title, color = TextPrimary,
                    modifier = Modifier.weight(1f).semantics { heading() })
            }
            note?.let { Text(text = stringResource(it), style = EnotTypography.Body, color = TextPrimary) }
            if (status == ContentStatus.ERROR) AppButton(text = stringResource(R.string.learning_reload),
                onClick = onRetry, modifier = Modifier.fillMaxWidth())
            if (status != ContentStatus.LOADING && onSettings != null) {
                AppButton(text = stringResource(R.string.learning_content_settings), onClick = onSettings,
                    modifier = Modifier.fillMaxWidth(), style = AppButtonStyle.Secondary, textStyle = EnotTypography.CompactAction)
            }
        }
        if (status == ContentStatus.LOADING && onSettings != null) {
            repeat(2) {
                Row(horizontalArrangement = Arrangement.spacedBy(Dimens.Space8)) {
                    repeat(2) {
                        Spacer(modifier = Modifier.weight(1f).height(64.dp)
                            .enotSurface(color = Disabled, shadows = emptyList()))
                    }
                }
            }
        }
    }
}
