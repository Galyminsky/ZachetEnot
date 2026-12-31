package com.galyaminsky.zachetenot.ui.screens.progress

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.*
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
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
import com.galyaminsky.zachetenot.data.LessonScope
import com.galyaminsky.zachetenot.domain.model.Direction
import com.galyaminsky.zachetenot.domain.progress.AnswerMetrics
import com.galyaminsky.zachetenot.domain.progress.ProgressMetrics
import com.galyaminsky.zachetenot.ui.StudyPage
import com.galyaminsky.zachetenot.ui.components.*
import com.galyaminsky.zachetenot.ui.directionLabel
import com.galyaminsky.zachetenot.ui.screens.home.presentation
import com.galyaminsky.zachetenot.ui.theme.*

@Composable
internal fun ProgressScreen(
    gradeLabel: String,
    progress: ProgressMetrics?,
    lastLesson: LessonScope?,
    loading: Boolean,
    error: Boolean,
    modifier: Modifier = Modifier,
    onHome: () -> Unit = {},
    onRetry: () -> Unit = {},
    onRepeat: (() -> Unit)? = null,
) {
    val empty = progress == null || progress.overall.answered == 0
    val statusOnly = loading || error || empty
    StudyPage(modifier = modifier, topPadding = Dimens.Space12, bottomPadding = Dimens.Space12,
        centerBody = statusOnly,
        header = {
            VariantHeader()
            if (statusOnly) ProgressHeading(gradeLabel = gradeLabel, modifier = Modifier.padding(top = Dimens.Space12))
        }) {
        if (!statusOnly) ProgressHeading(gradeLabel = gradeLabel)
        when {
            loading -> CircularProgressIndicator(color = Primary, trackColor = ProgressTrack,
                modifier = Modifier.align(Alignment.CenterHorizontally))
            error -> Column(modifier = Modifier.fillMaxWidth().enotSurface(color = ErrorContainer).padding(Dimens.Space16),
                verticalArrangement = Arrangement.spacedBy(Dimens.Space12)) {
                Row(verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(Dimens.Space8)) {
                    Icon(painter = painterResource(R.drawable.ic_lucide_circle_alert), contentDescription = null,
                        modifier = Modifier.size(22.dp), tint = Error)
                    Text(text = stringResource(R.string.learning_progress_load_error),
                        style = EnotTypography.Title, color = TextPrimary, modifier = Modifier.weight(1f))
                }
                Text(text = stringResource(R.string.learning_progress_panel_note),
                    style = EnotTypography.Body, color = TextPrimary)
                AppButton(text = stringResource(R.string.learning_reload), onClick = onRetry,
                    modifier = Modifier.fillMaxWidth())
            }
            empty -> Column(modifier = Modifier.fillMaxWidth().enotSurface(color = Selected).padding(Dimens.Space20),
                horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(Dimens.Space12)) {
                Image(painter = painterResource(R.drawable.raccoon_smile), contentDescription = null,
                    modifier = Modifier.widthIn(max = 154.dp).fillMaxWidth().aspectRatio(154f / 141f),
                    contentScale = ContentScale.Fit)
                Text(text = stringResource(R.string.progress_not_started), style = EnotTypography.Title,
                    color = TextPrimary, textAlign = TextAlign.Center)
                Text(text = stringResource(R.string.progress_no_answers), style = EnotTypography.Body,
                    color = TextPrimary, textAlign = TextAlign.Center)
                AppButton(text = stringResource(R.string.learning_progress_home), onClick = onHome,
                    modifier = Modifier.fillMaxWidth(), style = AppButtonStyle.Secondary,
                    textStyle = EnotTypography.CompactAction)
            }
            progress != null -> {
                OverallMetrics(totals = progress.overall)
                if (progress.directions.isNotEmpty()) {
                    Column(verticalArrangement = Arrangement.spacedBy(Dimens.Space12)) {
                        SectionHeader(title = stringResource(R.string.learning_progress_by_direction))
                        Column(modifier = Modifier.fillMaxWidth().enotSurface(color = Surface,
                            border = BorderStroke(width = Dimens.BorderWidth, color = Border), shadows = EnotShadows.Subtle)
                            .padding(horizontal = Dimens.Space12, vertical = Dimens.Space4)) {
                            val directions = Direction.entries.mapNotNull { direction ->
                                progress.directions[direction]?.let { direction to it }
                            }
                            directions.forEachIndexed { index, (direction, totals) ->
                                if (index != 0) HorizontalDivider(color = Border)
                                DirectionMetrics(direction = direction, totals = totals)
                            }
                        }
                    }
                }
                progress.lastResult?.let { LastLessonTile(result = it, scope = lastLesson, onRepeat = onRepeat) }
            }
        }
    }
}

@Composable
private fun ProgressHeading(gradeLabel: String, modifier: Modifier = Modifier) {
    Column(modifier = modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(Dimens.Space16)) {
        Text(text = stringResource(R.string.nav_progress), style = EnotTypography.Headline, color = TextPrimary,
            modifier = Modifier.semantics { heading() })
        if (gradeLabel.isNotEmpty()) InfoChip(text = gradeLabel)
    }
}

@Composable
private fun OverallMetrics(totals: AnswerMetrics) {
    Column(modifier = Modifier.fillMaxWidth().enotSurface(color = Surface, radius = Dimens.Space20,
        border = BorderStroke(width = Dimens.BorderWidth, color = Primary), shadows = EnotShadows.Emphasized)
        .padding(Dimens.Space16), verticalArrangement = Arrangement.spacedBy(Dimens.Space8)) {
        Text(text = stringResource(R.string.progress_overall), style = EnotTypography.Title, color = Primary)
        Text(text = stringResource(R.string.learning_progress_score, totals.correct, totals.answered),
            style = EnotTypography.Display, color = if (totals.correct == 0) Error else SuccessInk,
            modifier = Modifier.fillMaxWidth(), textAlign = TextAlign.Center)
        totals.accuracy?.let {
            Text(text = stringResource(if (totals.answered == 1) R.string.learning_progress_first_accuracy
                else R.string.progress_accuracy, it), style = EnotTypography.Body, color = Primary)
        }
        val coverage = totals.coverage
        Text(text = if (coverage != null) stringResource(R.string.progress_coverage, coverage.answered, coverage.available)
            else stringResource(R.string.learning_progress_coverage_note), style = EnotTypography.BodySmall, color = TextPrimary)
    }
}

@Composable
private fun DirectionMetrics(direction: Direction, totals: AnswerMetrics) {
    val appearance = direction.presentation()
    Row(modifier = Modifier.fillMaxWidth().padding(vertical = 6.dp),
        horizontalArrangement = Arrangement.spacedBy(Dimens.Space12), verticalAlignment = Alignment.Top) {
        Box(modifier = Modifier.size(40.dp).enotSurface(color = appearance.surface,
            radius = EnotRadius.Small, shadows = emptyList()), contentAlignment = Alignment.Center) {
            Icon(painter = painterResource(appearance.icon), contentDescription = null,
                modifier = Modifier.size(22.dp), tint = appearance.ink)
        }
        Column(modifier = Modifier.weight(1f)) {
            Text(text = directionLabel(direction), style = EnotTypography.CompactAction, color = TextPrimary)
            val accuracy = totals.accuracy
            val score = if (accuracy == null) stringResource(R.string.progress_not_started) else {
                val count = stringResource(R.string.learning_progress_score, totals.correct, totals.answered)
                val percent = stringResource(R.string.progress_percent, accuracy)
                stringResource(R.string.figma_grade_subject, count, percent)
            }
            Text(text = score, style = EnotTypography.BodySmall, color = TextPrimary)
            totals.coverage?.let {
                Text(text = stringResource(R.string.learning_progress_direction_coverage, it.answered, it.available),
                    style = EnotTypography.BodySmall, color = TextSecondary)
            }
        }
    }
}
