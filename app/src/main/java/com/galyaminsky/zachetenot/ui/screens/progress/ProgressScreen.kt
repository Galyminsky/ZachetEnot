package com.galyaminsky.zachetenot.ui.screens.progress

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.*
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import com.galyaminsky.zachetenot.R
import com.galyaminsky.zachetenot.data.LessonScope
import com.galyaminsky.zachetenot.domain.model.Direction
import com.galyaminsky.zachetenot.domain.progress.AnswerMetrics
import com.galyaminsky.zachetenot.domain.progress.ProgressMetrics
import com.galyaminsky.zachetenot.ui.StudyPage
import com.galyaminsky.zachetenot.ui.components.InfoChip
import com.galyaminsky.zachetenot.ui.components.LastLessonTile
import com.galyaminsky.zachetenot.ui.components.SectionHeader
import com.galyaminsky.zachetenot.ui.components.StepProgressBar
import com.galyaminsky.zachetenot.ui.components.VariantHeader
import com.galyaminsky.zachetenot.ui.components.enotSurface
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
) {
    val empty = progress == null || progress.overall.answered == 0
    StudyPage(modifier = modifier, centerBody = empty || loading || error) {
        Column(verticalArrangement = Arrangement.spacedBy(Dimens.Space16)) {
            VariantHeader()
            FlowRow(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween,
                verticalArrangement = Arrangement.spacedBy(Dimens.Space8), itemVerticalAlignment = Alignment.CenterVertically) {
                Text(text = stringResource(R.string.nav_progress), style = EnotTypography.ScreenTitle, color = TextPrimary,
                    modifier = Modifier.semantics { heading() })
                InfoChip(text = gradeLabel)
            }
        }
        when {
            loading -> CircularProgressIndicator(color = Primary, trackColor = ProgressTrack,
                modifier = Modifier.align(Alignment.CenterHorizontally))
            error -> Text(text = stringResource(R.string.progress_storage_error), style = EnotTypography.BodyLarge, color = Error)
            progress == null || progress.overall.answered == 0 -> {
                Column(modifier = Modifier.fillMaxWidth().enotSurface(color = Selected).padding(Dimens.Space24),
                    horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(Dimens.Space16)) {
                    Image(painter = painterResource(R.drawable.raccoon_smile), contentDescription = null,
                        modifier = Modifier.widthIn(max = Dimens.StatusArtWidth).fillMaxWidth()
                            .aspectRatio(Dimens.StatusArtWidth / Dimens.StatusArtHeight))
                    Text(text = stringResource(R.string.progress_no_answers), style = EnotTypography.TaskBody,
                        color = TextPrimary, textAlign = TextAlign.Center)
                }
                progress?.lastResult?.let { LastLessonTile(result = it, scope = lastLesson) }
            }
            else -> {
                OverallMetrics(totals = progress.overall)
                progress.lastResult?.let { LastLessonTile(result = it, scope = lastLesson) }
                if (progress.directions.isNotEmpty()) {
                    Column(verticalArrangement = Arrangement.spacedBy(Dimens.Space12)) {
                        SectionHeader(title = stringResource(R.string.learning_directions))
                        Direction.entries.forEach { direction ->
                            progress.directions[direction]?.let { DirectionMetrics(direction = direction, totals = it) }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun OverallMetrics(totals: AnswerMetrics) {
    Column(modifier = Modifier.fillMaxWidth().enotSurface(color = Primary, shadows = EnotShadows.Card)
        .padding(Dimens.Space16), verticalArrangement = Arrangement.spacedBy(Dimens.Space12)) {
        Text(text = stringResource(R.string.progress_overall), style = EnotTypography.Title, color = Surface)
        FlowRow(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(Dimens.Space16),
            verticalArrangement = Arrangement.spacedBy(Dimens.Space12)) {
            Column(modifier = Modifier.widthIn(min = Dimens.DirectionCardMinHeight * LocalDensity.current.fontScale)) {
                Text(text = totals.correct.toString(), style = EnotTypography.Display, color = Surface)
                Text(text = stringResource(R.string.progress_correct_out_of, totals.answered),
                    style = EnotTypography.BodySmall, color = Surface)
            }
            Column(modifier = Modifier.widthIn(min = Dimens.DirectionCardMinHeight * LocalDensity.current.fontScale)) {
                val accuracy = totals.accuracy
                if (accuracy != null) {
                    Text(text = stringResource(R.string.progress_percent, accuracy), style = EnotTypography.Display, color = Accent)
                    Text(text = stringResource(R.string.progress_accuracy_label), style = EnotTypography.BodySmall, color = Surface)
                } else {
                    Text(text = stringResource(R.string.progress_accuracy_unavailable), style = EnotTypography.Body, color = Surface)
                }
            }
        }
        HorizontalDivider(color = Selected)
        CoverageMetrics(totals = totals, ink = Surface, track = TextPrimary, fill = Accent)
    }
}

@Composable
private fun DirectionMetrics(direction: Direction, totals: AnswerMetrics) {
    val appearance = direction.presentation()
    Column(modifier = Modifier.fillMaxWidth().enotSurface(color = appearance.surface,
        shadows = EnotShadows.Subtle)
        .padding(Dimens.Space16), verticalArrangement = Arrangement.spacedBy(Dimens.Space8)) {
        Row(horizontalArrangement = Arrangement.spacedBy(Dimens.Space8), verticalAlignment = Alignment.CenterVertically) {
            Icon(painter = painterResource(appearance.icon), contentDescription = null,
                modifier = Modifier.size(Dimens.Icon), tint = appearance.ink)
            Text(text = directionLabel(direction), style = EnotTypography.Title, color = appearance.ink,
                modifier = Modifier.weight(1f))
        }
        if (totals.answered == 0) {
            Text(text = stringResource(R.string.progress_not_started), style = EnotTypography.Body, color = TextPrimary)
            return@Column
        }
        Text(text = stringResource(R.string.progress_answer_totals, totals.answered, totals.correct),
            style = EnotTypography.Body, color = TextPrimary)
        val accuracy = totals.accuracy?.let { stringResource(R.string.progress_accuracy, it) }
            ?: stringResource(R.string.progress_accuracy_unavailable)
        Text(text = accuracy, style = EnotTypography.Link, color = TextPrimary)
        CoverageMetrics(totals = totals, ink = TextPrimary, track = ProgressTrack, fill = appearance.ink)
    }
}

@Composable
private fun CoverageMetrics(totals: AnswerMetrics, ink: Color, track: Color, fill: Color) {
    val coverage = totals.coverage
    Text(text = if (coverage != null) stringResource(R.string.progress_coverage, coverage.answered, coverage.available)
        else stringResource(R.string.progress_coverage_unavailable), style = EnotTypography.BodySmall, color = ink)
    if (coverage != null && coverage.available > 0) {
        StepProgressBar(progress = coverage.answered.toFloat() / coverage.available,
            modifier = Modifier.fillMaxWidth(), trackColor = track, fillColor = fill)
    }
}
