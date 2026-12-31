package com.galyaminsky.zachetenot.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.ui.Alignment
import androidx.compose.ui.unit.dp
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.semantics
import com.galyaminsky.zachetenot.R
import com.galyaminsky.zachetenot.data.LessonScope
import com.galyaminsky.zachetenot.domain.progress.LastResult
import com.galyaminsky.zachetenot.ui.directionLabel
import com.galyaminsky.zachetenot.ui.theme.*

@Composable
internal fun LastLessonTile(
    result: LastResult,
    scope: LessonScope?,
    modifier: Modifier = Modifier,
    onRepeat: (() -> Unit)? = null,
    repeatEnabled: Boolean = true,
) {
    Column(
        modifier = modifier.fillMaxWidth()
            .enotSurface(color = Warm, radius = EnotRadius.Button,
                border = BorderStroke(width = Dimens.BorderWidth, color = Accent), shadows = EnotShadows.Subtle)
            .padding(horizontal = Dimens.Space12, vertical = 10.dp),
        verticalArrangement = Arrangement.spacedBy(Dimens.Space4),
    ) {
        Row(modifier = Modifier.semantics(mergeDescendants = true) {},
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(Dimens.Space8)) {
            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(Dimens.Space4)) {
                Text(text = stringResource(R.string.learning_last_session), style = EnotTypography.Label, color = TextPrimary)
                scope?.let { Text(text = it.topicTitle ?: directionLabel(it.direction),
                    style = EnotTypography.CompactAction, color = TextPrimary) }
            }
            Text(text = stringResource(R.string.learning_score_fraction, result.correct, result.total),
                style = EnotTypography.Label, color = Primary)
        }
        if (onRepeat != null) {
            AppButton(text = stringResource(R.string.learning_repeat_last), onClick = onRepeat,
                modifier = Modifier.fillMaxWidth(), height = Dimens.MinTouchTarget, enabled = repeatEnabled,
                style = AppButtonStyle.Text, textStyle = EnotTypography.CompactAction,
                trailingIcon = R.drawable.ic_arrow_right, leadingIcon = R.drawable.ic_lucide_rotate_ccw,
                alignStart = true)
        }
    }
}
