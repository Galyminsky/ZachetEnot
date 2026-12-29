package com.galyaminsky.zachetenot.ui.screens.home

import androidx.compose.foundation.layout.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.galyaminsky.zachetenot.ContentStatus
import com.galyaminsky.zachetenot.R
import com.galyaminsky.zachetenot.data.LessonScope
import com.galyaminsky.zachetenot.domain.model.Direction
import com.galyaminsky.zachetenot.domain.progress.LastResult
import com.galyaminsky.zachetenot.ui.components.LastLessonTile
import com.galyaminsky.zachetenot.ui.components.SectionHeader
import com.galyaminsky.zachetenot.ui.components.TopicCard
import com.galyaminsky.zachetenot.ui.directionLabel
import com.galyaminsky.zachetenot.ui.screens.HomeTemplate
import com.galyaminsky.zachetenot.ui.screens.status.ContentStatusPanel
import com.galyaminsky.zachetenot.ui.theme.Dimens

@Composable
internal fun HomeScreen(
    gradeLabel: String,
    status: ContentStatus,
    lastResult: LastResult?,
    lastLesson: LessonScope?,
    onDirection: (Direction) -> Unit,
    onReload: () -> Unit,
    onSettings: () -> Unit,
    onChangeGrade: () -> Unit,
    modifier: Modifier = Modifier,
    canStart: Boolean = true,
    onRepeat: (() -> Unit)? = null,
) {
    HomeTemplate(
        title = stringResource(R.string.variant_home_title),
        supportingText = stringResource(R.string.variant_home_subtitle),
        gradeLabel = gradeLabel,
        onChangeGrade = onChangeGrade.takeIf { canStart },
        balance = status == ContentStatus.READY && lastResult == null,
        modifier = modifier,
    ) {
        if (status == ContentStatus.READY) {
            Column(verticalArrangement = Arrangement.spacedBy(Dimens.Space12)) {
                SectionHeader(title = stringResource(R.string.learning_directions))
                BoxWithConstraints(modifier = Modifier.fillMaxWidth()) {
                    val columns = if (maxWidth >= 328.dp * LocalDensity.current.fontScale) 2 else 1
                    Column(verticalArrangement = Arrangement.spacedBy(Dimens.Space12)) {
                        Direction.entries.chunked(columns).forEach { directions ->
                            Row(modifier = Modifier.fillMaxWidth().height(IntrinsicSize.Min),
                                horizontalArrangement = Arrangement.spacedBy(Dimens.Space12)) {
                                directions.forEach { direction ->
                                    val style = direction.presentation()
                                    TopicCard(
                                        title = directionLabel(direction),
                                        onClick = { onDirection(direction) },
                                        modifier = Modifier.weight(1f).fillMaxHeight(),
                                        leadingIcon = style.icon,
                                        surfaceColor = style.surface,
                                        accentColor = style.ink,
                                        enabled = canStart,
                                        tile = columns == 2,
                                        compact = columns == 1,
                                    )
                                }
                            }
                        }
                    }
                }
            }
        } else {
            ContentStatusPanel(status = status, onRetry = onReload, onSettings = onSettings)
        }
        if (lastResult != null) {
            LastLessonTile(result = lastResult, scope = lastLesson, onRepeat = onRepeat, repeatEnabled = canStart)
        }
    }
}
