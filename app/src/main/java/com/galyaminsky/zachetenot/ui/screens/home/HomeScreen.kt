package com.galyaminsky.zachetenot.ui.screens.home

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import com.galyaminsky.zachetenot.ContentStatus
import com.galyaminsky.zachetenot.R
import com.galyaminsky.zachetenot.data.LessonScope
import com.galyaminsky.zachetenot.domain.model.Direction
import com.galyaminsky.zachetenot.domain.progress.LastResult
import com.galyaminsky.zachetenot.ui.components.InfoChip
import com.galyaminsky.zachetenot.ui.components.LastLessonTile
import com.galyaminsky.zachetenot.ui.components.SectionHeader
import com.galyaminsky.zachetenot.ui.components.TopicCard
import com.galyaminsky.zachetenot.ui.directionLabel
import com.galyaminsky.zachetenot.ui.screens.HomeTemplate
import com.galyaminsky.zachetenot.ui.screens.status.ContentStatusPanel

@Composable
internal fun HomeScreen(
    gradeLabel: String,
    status: ContentStatus,
    lastResult: LastResult?,
    lastLesson: LessonScope?,
    onDirection: (Direction) -> Unit,
    onReload: () -> Unit,
    onSettings: () -> Unit,
    modifier: Modifier = Modifier,
    canStart: Boolean = true,
    onRepeat: (() -> Unit)? = null,
) {
    HomeTemplate(
        title = stringResource(R.string.variant_home_title),
        supportingText = stringResource(R.string.subject_russian),
        modifier = modifier,
    ) {
        InfoChip(text = gradeLabel)
        if (lastResult != null) {
            LastLessonTile(result = lastResult, scope = lastLesson, onRepeat = onRepeat, repeatEnabled = canStart)
        }
        if (status == ContentStatus.READY) {
            SectionHeader(title = stringResource(R.string.learning_directions))
            Direction.entries.forEach { direction ->
                val style = direction.presentation()
                TopicCard(
                    title = directionLabel(direction),
                    onClick = { onDirection(direction) },
                    modifier = Modifier.fillMaxWidth(),
                    leadingIcon = style.icon,
                    surfaceColor = style.surface,
                    accentColor = style.ink,
                    enabled = canStart,
                )
            }
        } else {
            ContentStatusPanel(status = status, onRetry = onReload, onSettings = onSettings)
        }
    }
}
