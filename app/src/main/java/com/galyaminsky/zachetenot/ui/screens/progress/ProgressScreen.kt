package com.galyaminsky.zachetenot.ui.screens.progress

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import com.galyaminsky.zachetenot.R
import com.galyaminsky.zachetenot.domain.progress.AnswerMetrics
import com.galyaminsky.zachetenot.domain.progress.ProgressMetrics
import com.galyaminsky.zachetenot.ui.StudyPage
import com.galyaminsky.zachetenot.ui.components.StatTile
import com.galyaminsky.zachetenot.ui.components.VariantHeader
import com.galyaminsky.zachetenot.ui.directionLabel
import com.galyaminsky.zachetenot.ui.theme.Primary
import com.galyaminsky.zachetenot.ui.theme.TextPrimary
import com.galyaminsky.zachetenot.ui.theme.TextSecondary

@Composable
internal fun ProgressScreen(
    gradeLabel: String, progress: ProgressMetrics?, loading: Boolean, error: Boolean,
    modifier: Modifier = Modifier
) {
    StudyPage(modifier = modifier) {
        VariantHeader(label = gradeLabel)
        Text(text = stringResource(R.string.nav_progress), style = MaterialTheme.typography.headlineLarge, color = TextPrimary)
        when {
            loading -> CircularProgressIndicator(color = Primary)
            error -> Text(text = stringResource(R.string.progress_storage_error), style = MaterialTheme.typography.bodyLarge, color = TextSecondary)
            progress == null || progress.overall.answered == 0 -> {
                Text(text = stringResource(R.string.progress_no_answers), style = MaterialTheme.typography.bodyLarge, color = TextSecondary)
                progress?.overall?.coverage?.let {
                    Text(text = stringResource(R.string.progress_coverage, it.answered, it.available),
                        style = MaterialTheme.typography.bodyLarge, color = TextSecondary)
                }
            }
            else -> {
                MetricsTile(stringResource(R.string.nav_progress), progress.overall)
                progress.lastResult?.let {
                    StatTile(value = stringResource(R.string.learning_points, it.correct, it.total),
                        label = stringResource(R.string.learning_last_session), modifier = Modifier.fillMaxWidth())
                }
                progress.directions.forEach { (direction, totals) ->
                    MetricsTile(directionLabel(direction), totals)
                }
                Text(text = stringResource(R.string.progress_accuracy_note),
                    style = MaterialTheme.typography.bodyMedium, color = TextSecondary)
            }
        }
    }
}

@Composable
private fun MetricsTile(title: String, totals: AnswerMetrics) {
    val basic = stringResource(R.string.progress_answer_totals, totals.answered, totals.correct)
    val accuracy = totals.accuracy?.let { stringResource(R.string.progress_accuracy, it) }
    val coverage = totals.coverage?.let { stringResource(R.string.progress_coverage, it.answered, it.available) }
        ?: stringResource(R.string.progress_coverage_unavailable)
    StatTile(
        value = title, label = listOfNotNull(basic, accuracy, coverage).joinToString("\n"),
        modifier = Modifier.fillMaxWidth()
    )
}
