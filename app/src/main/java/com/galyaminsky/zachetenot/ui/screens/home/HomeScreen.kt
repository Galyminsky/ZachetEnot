package com.galyaminsky.zachetenot.ui.screens.home

import androidx.compose.foundation.layout.*
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.galyaminsky.zachetenot.ContentStatus
import com.galyaminsky.zachetenot.R
import com.galyaminsky.zachetenot.data.LessonScope
import com.galyaminsky.zachetenot.domain.model.Direction
import com.galyaminsky.zachetenot.domain.progress.LastResult
import com.galyaminsky.zachetenot.ui.FitStudyArtwork
import com.galyaminsky.zachetenot.ui.components.LastLessonTile
import com.galyaminsky.zachetenot.ui.components.TopicCard
import com.galyaminsky.zachetenot.ui.directionLabel
import com.galyaminsky.zachetenot.ui.screens.HomeTemplate
import com.galyaminsky.zachetenot.ui.screens.status.ContentStatusPanel
import com.galyaminsky.zachetenot.ui.theme.*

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
    val hasHistory = lastResult != null && status == ContentStatus.READY
    val density = LocalDensity.current
    var heroHeight by remember { mutableIntStateOf(0) }
    var headingHeight by remember { mutableIntStateOf(0) }

    BoxWithConstraints(modifier = modifier.fillMaxSize()) {
        val narrow = maxWidth <= 320.dp || density.fontScale >= 1.3f
        val columns = if (narrow) 1 else 2
        val groups = Direction.entries.chunked(columns)
        val gutter = Dimens.Space8
        val minimum = if (narrow) 64.dp else if (hasHistory) 100.dp else 112.dp
        val freeToDistribute = maxHeight - Dimens.BrandDecorMax - Dimens.Space12 * 3 - Dimens.Space16 -
            with(density) { (heroHeight + headingHeight).toDp() } - gutter * (groups.size - 1)
        val rowMinHeight = if (hasHistory || narrow || heroHeight == 0 || headingHeight == 0) minimum
            else maxOf(minimum, (kotlin.math.floor((freeToDistribute / groups.size).value / 4f) * 4f).dp)
        HomeTemplate(title = stringResource(R.string.variant_home_title),
            supportingText = stringResource(R.string.variant_home_subtitle), gradeLabel = gradeLabel,
            onChangeGrade = onChangeGrade.takeIf { canStart }, hasHistory = hasHistory,
            heroModifier = Modifier.onSizeChanged { heroHeight = it.height },
            decoration = if (status != ContentStatus.READY && status != ContentStatus.LOADING) {
                { FitStudyArtwork(resource = R.drawable.raccoon_failure, width = 120.dp, aspect = 120f / 110f) }
            } else null) {
            Column(verticalArrangement = Arrangement.spacedBy(if (narrow) Dimens.Space8 else Dimens.Space12)) {
                Text(text = stringResource(R.string.learning_directions), style = EnotTypography.SectionTitle,
                    color = TextPrimary,
                    modifier = Modifier.onSizeChanged { headingHeight = it.height }.semantics { heading() })
                if (status == ContentStatus.READY) {
                    Column(verticalArrangement = Arrangement.spacedBy(gutter)) {
                        groups.forEach { directions ->
                            Row(modifier = Modifier.fillMaxWidth().heightIn(min = rowMinHeight).height(IntrinsicSize.Min),
                                horizontalArrangement = Arrangement.spacedBy(gutter)) {
                                directions.forEach { direction ->
                                    val appearance = direction.presentation()
                                    val summary = when (direction) {
                                        Direction.SOUNDS_AND_LETTERS -> R.string.learning_direction_sounds_note
                                        Direction.WORD -> R.string.learning_direction_word_note
                                        Direction.SPELLING -> R.string.learning_direction_spelling_note
                                        Direction.PARTS_OF_SPEECH -> R.string.learning_direction_parts_note
                                        Direction.SENTENCE -> R.string.learning_direction_sentence_note
                                        Direction.TEXT -> R.string.learning_direction_text_note
                                    }
                                    TopicCard(title = directionLabel(direction), description = stringResource(summary),
                                        onClick = { onDirection(direction) }, leadingIcon = appearance.icon,
                                        modifier = Modifier.weight(1f).fillMaxHeight(), surfaceColor = appearance.surface,
                                        accentColor = appearance.ink, enabled = canStart, tile = !narrow,
                                        compact = hasHistory || narrow, homeDirection = true)
                                }
                            }
                        }
                    }
                } else ContentStatusPanel(status = status, onRetry = onReload, onSettings = onSettings)
            }
            if (lastResult != null && hasHistory) {
                LastLessonTile(result = lastResult, scope = lastLesson, onRepeat = onRepeat, repeatEnabled = canStart)
            }
        }
    }
}
