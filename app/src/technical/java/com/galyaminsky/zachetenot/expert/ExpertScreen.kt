package com.galyaminsky.zachetenot.expert

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import com.galyaminsky.zachetenot.R
import com.galyaminsky.zachetenot.domain.catalog.AppCatalog
import com.galyaminsky.zachetenot.domain.model.Direction
import com.galyaminsky.zachetenot.ui.StudyPage
import com.galyaminsky.zachetenot.ui.components.AppButton
import com.galyaminsky.zachetenot.ui.components.AppButtonStyle
import com.galyaminsky.zachetenot.ui.components.TaskCard
import com.galyaminsky.zachetenot.ui.components.VariantHeader
import com.galyaminsky.zachetenot.ui.directionLabel
import com.galyaminsky.zachetenot.ui.screens.test.TestScreen
import com.galyaminsky.zachetenot.ui.screens.test.answerText
import com.galyaminsky.zachetenot.ui.theme.Background
import com.galyaminsky.zachetenot.ui.theme.Dimens
import com.galyaminsky.zachetenot.ui.theme.Primary
import com.galyaminsky.zachetenot.ui.theme.TextPrimary
import com.galyaminsky.zachetenot.ui.theme.TextSecondary

@Composable
internal fun ExpertScreen(state: ExpertState, onEvent: (ExpertEvent) -> Unit, onExport: () -> Unit) {
    val practice = state.practice
    val leavePractice = { onEvent(ExpertEvent.LeavePractice) }
    BackHandler(enabled = practice != null, onBack = leavePractice)
    Scaffold(containerColor = Background) { inset ->
        val modifier = Modifier.padding(inset)
        if (practice != null) {
            TestScreen(
                state = practice,
                contextLine = stringResource(R.string.expert_launcher),
                sessionLabel = practice.question.id,
                onExit = leavePractice,
                onAction = { onEvent(ExpertEvent.PracticeAnswer(it)) },
                modifier = modifier
            )
        } else StudyPage(modifier = modifier.imePadding()) {
            VariantHeader(label = stringResource(R.string.expert_launcher))
            FilterMenu(
                label = stringResource(R.string.expert_grade), selected = state.grade,
                options = AppCatalog.grades.toList(), enabled = !state.busy,
                itemLabel = { stringResource(R.string.learning_grade, it) }
            ) { it?.let { grade -> onEvent(ExpertEvent.Grade(grade)) } }
            when {
                state.loading -> CircularProgressIndicator(color = Primary)
                state.loadError -> {
                    Text(text = stringResource(R.string.expert_load_error), style = MaterialTheme.typography.bodyLarge, color = TextPrimary)
                    AppButton(text = stringResource(R.string.learning_reload), onClick = { onEvent(ExpertEvent.Grade(state.grade)) })
                }
                else -> ExpertBrowser(state, onEvent)
            }
            state.notice?.let { notice ->
                Text(
                    text = stringResource(when (notice) {
                        ExpertNotice.SAVED -> R.string.expert_saved
                        ExpertNotice.SAVE_ERROR -> R.string.expert_save_error
                        ExpertNotice.EXPORTED -> R.string.expert_exported
                        ExpertNotice.EXPORT_ERROR -> R.string.expert_export_error
                    }),
                    style = MaterialTheme.typography.bodyLarge, color = TextPrimary
                )
            }
            AppButton(
                text = stringResource(R.string.expert_export), onClick = onExport,
                enabled = state.records.isNotEmpty() && !state.busy && !state.loading,
                modifier = Modifier.fillMaxWidth(), style = AppButtonStyle.Secondary
            )
            Text(text = stringResource(R.string.expert_release_note),
                style = MaterialTheme.typography.bodyMedium, color = TextSecondary)
        }
    }
}

@Composable
private fun ExpertBrowser(state: ExpertState, onEvent: (ExpertEvent) -> Unit) {
    val all = stringResource(R.string.expert_all)
    FilterMenu(
        label = stringResource(R.string.expert_direction), selected = state.direction,
        options = Direction.entries, all = all, enabled = !state.busy,
        itemLabel = { directionLabel(it) }, onSelect = { onEvent(ExpertEvent.DirectionFilter(it)) }
    )
    val topics = state.availableTopics
    FilterMenu(
        label = stringResource(R.string.expert_topic), selected = state.topicId,
        options = topics.map { it.id }, all = all, enabled = !state.busy,
        itemLabel = { id -> topics.first { it.id == id }.title }, onSelect = { onEvent(ExpertEvent.TopicFilter(it)) }
    )
    FilterMenu(
        label = stringResource(R.string.expert_format), selected = state.format,
        options = ExpertFormat.entries, all = all, enabled = !state.busy,
        itemLabel = { format ->
            stringResource(when (format) {
                ExpertFormat.CHOICE -> R.string.expert_single_choice
                ExpertFormat.TEXT -> R.string.expert_text_input
                ExpertFormat.MATCHING -> R.string.expert_matching
                ExpertFormat.SEQUENCE -> R.string.expert_sequence
            })
        }, onSelect = { onEvent(ExpertEvent.FormatFilter(it)) }
    )
    FilterMenu(
        label = stringResource(R.string.expert_status), selected = state.reviewFilter,
        options = ReviewFilter.entries, all = all, enabled = !state.busy,
        itemLabel = { filter ->
            stringResource(when (filter) {
                ReviewFilter.UNREVIEWED -> R.string.expert_unreviewed
                ReviewFilter.ACCEPTED -> R.string.expert_accepted
                ReviewFilter.NEEDS_CORRECTION -> R.string.expert_needs_correction
            })
        }, onSelect = { onEvent(ExpertEvent.StatusFilter(it)) }
    )
    OutlinedTextField(
        value = state.query, onValueChange = { onEvent(ExpertEvent.Query(it)) }, label = { Text(text = stringResource(R.string.expert_exact_id)) },
        modifier = Modifier.fillMaxWidth(), enabled = !state.busy, singleLine = true
    )
    Text(text = stringResource(R.string.expert_checked, state.checkedCount, state.bundle?.questions?.size ?: 0),
        style = MaterialTheme.typography.bodyLarge, color = TextSecondary)
    val questions = state.filtered
    val question = questions.getOrNull(state.position)
    if (question == null) {
        Text(text = stringResource(R.string.expert_no_questions), style = MaterialTheme.typography.bodyLarge, color = TextPrimary)
        return
    }
    Text(text = stringResource(R.string.question_n_of, state.position + 1, questions.size),
        style = MaterialTheme.typography.titleMedium, color = TextPrimary)
    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(Dimens.Space8)) {
        AppButton(
            text = stringResource(R.string.expert_previous), onClick = { onEvent(ExpertEvent.Move(-1)) },
            modifier = Modifier.weight(1f), enabled = !state.busy && state.position > 0, style = AppButtonStyle.Secondary
        )
        AppButton(
            text = stringResource(R.string.expert_next), onClick = { onEvent(ExpertEvent.Move(1)) },
            modifier = Modifier.weight(1f), enabled = !state.busy && state.position < questions.lastIndex, style = AppButtonStyle.Secondary
        )
    }
    TaskCard(
        label = stringResource(R.string.expert_reference, question.id, question.version.orEmpty()),
        text = listOf(question.text, question.stimulus).filter { it.isNotEmpty() }.joinToString("\n\n")
    )
    TaskCard(label = stringResource(R.string.learning_correct_answer), text = answerText(question.task))
    TaskCard(label = stringResource(R.string.learning_explanation), text = question.explanation)
    if (question.evidenceRefs.isNotEmpty()) {
        val sourceLines = question.evidenceRefs.map { reference ->
            stringResource(R.string.expert_source, reference.sourceId, reference.page, reference.id)
        }
        TaskCard(label = stringResource(R.string.expert_sources), text = sourceLines.joinToString("\n"))
    }
    AppButton(text = stringResource(R.string.expert_try_question), onClick = { onEvent(ExpertEvent.Practice) },
        enabled = !state.busy, modifier = Modifier.fillMaxWidth())
    val status = when (state.record(question)?.decision) {
        null -> R.string.expert_unreviewed
        PedagogicalDecision.ACCEPTED -> R.string.expert_accepted
        PedagogicalDecision.NEEDS_CORRECTION -> R.string.expert_needs_correction
    }
    Text(
        text = stringResource(R.string.expert_filter_value, stringResource(R.string.expert_status), stringResource(status)),
        style = MaterialTheme.typography.titleMedium, color = TextPrimary
    )
    OutlinedTextField(
        value = state.reviewer, onValueChange = { onEvent(ExpertEvent.Reviewer(it)) },
        label = { Text(text = stringResource(R.string.expert_reviewer)) },
        modifier = Modifier.fillMaxWidth(), enabled = !state.busy, singleLine = true
    )
    OutlinedTextField(
        value = state.comment, onValueChange = { onEvent(ExpertEvent.Comment(it)) },
        label = { Text(text = stringResource(R.string.expert_comment)) },
        modifier = Modifier.fillMaxWidth(), enabled = !state.busy, minLines = 2
    )
    AppButton(text = stringResource(R.string.expert_accept), onClick = { onEvent(ExpertEvent.Save(PedagogicalDecision.ACCEPTED)) },
        enabled = state.canSave, modifier = Modifier.fillMaxWidth())
    AppButton(text = stringResource(R.string.expert_send_to_correction),
        onClick = { onEvent(ExpertEvent.Save(PedagogicalDecision.NEEDS_CORRECTION)) },
        enabled = state.canSave, modifier = Modifier.fillMaxWidth(), style = AppButtonStyle.Secondary)
}

@Composable
private fun <T : Any> FilterMenu(
    label: String, selected: T?, options: List<T>, enabled: Boolean,
    all: String? = null, itemLabel: @Composable (T) -> String, onSelect: (T?) -> Unit
) {
    var expanded by remember { mutableStateOf(false) }
    Box(modifier = Modifier.fillMaxWidth()) {
        val value = selected?.let { itemLabel(it) } ?: all.orEmpty()
        AppButton(
            text = stringResource(R.string.expert_filter_value, label, value),
            onClick = { expanded = true }, modifier = Modifier.fillMaxWidth(),
            enabled = enabled, style = AppButtonStyle.Secondary
        )
        DropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }) {
            if (all != null) DropdownMenuItem(text = { Text(text = all) }, onClick = {
                expanded = false
                onSelect(null)
            })
            options.forEach { option ->
                DropdownMenuItem(text = { Text(text = itemLabel(option)) }, onClick = {
                    expanded = false
                    onSelect(option)
                })
            }
        }
    }
}
