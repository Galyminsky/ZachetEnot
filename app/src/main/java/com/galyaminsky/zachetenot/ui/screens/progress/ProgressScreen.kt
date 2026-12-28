package com.galyaminsky.zachetenot.ui.screens.progress

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import com.galyaminsky.zachetenot.R
import com.galyaminsky.zachetenot.data.LessonScope
import com.galyaminsky.zachetenot.domain.model.Direction
import com.galyaminsky.zachetenot.domain.progress.AnswerMetrics
import com.galyaminsky.zachetenot.domain.progress.ProgressMetrics
import com.galyaminsky.zachetenot.ui.StudyPage
import com.galyaminsky.zachetenot.ui.components.LastLessonTile
import com.galyaminsky.zachetenot.ui.components.SectionHeader
import com.galyaminsky.zachetenot.ui.components.StatTile
import com.galyaminsky.zachetenot.ui.components.VariantHeader
import com.galyaminsky.zachetenot.ui.directionLabel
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
    StudyPage(modifier = modifier) {
        VariantHeader(label = gradeLabel)
        Text(text = stringResource(R.string.nav_progress), style = EnotTypography.ScreenTitle, color = TextPrimary)
        when {
            loading -> CircularProgressIndicator(color = Primary, trackColor = ProgressTrack)
            error -> Text(text = stringResource(R.string.progress_storage_error), style = EnotTypography.BodyLarge, color = Error)
            progress != null -> {
                if (progress.overall.answered == 0) {
                    Text(text = stringResource(R.string.progress_no_answers), style = EnotTypography.BodyLarge, color = TextSecondary)
                }
                MetricsTile(stringResource(R.string.progress_overall), progress.overall)
                progress.lastResult?.let { LastLessonTile(result = it, scope = lastLesson) }
                if (progress.directions.isNotEmpty()) {
                    SectionHeader(title = stringResource(R.string.learning_directions))
                    Direction.entries.forEach { direction ->
                        progress.directions[direction]?.let { MetricsTile(directionLabel(direction), it) }
                    }
                }
            }
            else -> Text(text = stringResource(R.string.progress_no_answers), style = EnotTypography.BodyLarge, color = TextSecondary)
        }
    }
}

@Composable
private fun MetricsTile(title: String, totals: AnswerMetrics) {
    val answers = stringResource(R.string.progress_answer_totals, totals.answered, totals.correct)
    val accuracy = totals.accuracy?.let { stringResource(R.string.progress_accuracy, it) }
        ?: stringResource(R.string.progress_accuracy_unavailable)
    val coverage = totals.coverage?.let { stringResource(R.string.progress_coverage, it.answered, it.available) }
        ?: stringResource(R.string.progress_coverage_unavailable)
    StatTile(value = title, label = listOf(answers, accuracy, coverage).joinToString("\n"), modifier = Modifier.fillMaxWidth())
}
