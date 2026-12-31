package com.galyaminsky.zachetenot.expert

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusDirection
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextOverflow
import com.galyaminsky.zachetenot.R
import com.galyaminsky.zachetenot.domain.catalog.AppCatalog
import com.galyaminsky.zachetenot.domain.model.Direction
import com.galyaminsky.zachetenot.domain.model.Question
import com.galyaminsky.zachetenot.ui.StudyPage
import com.galyaminsky.zachetenot.ui.components.*
import com.galyaminsky.zachetenot.ui.directionLabel
import com.galyaminsky.zachetenot.ui.screens.test.TrainingScreen
import com.galyaminsky.zachetenot.ui.screens.test.answerText
import com.galyaminsky.zachetenot.ui.theme.*

@Composable
internal fun ExpertScreen(state: ExpertState, onEvent: (ExpertEvent) -> Unit, onExport: () -> Unit) {
    val practice = state.practice
    val question = state.selected
    val catalogScroll = rememberLazyListState()
    BackHandler(enabled = question != null || state.busy) { onEvent(ExpertEvent.Back) }
    Scaffold(containerColor = Background) { inset ->
        val modifier = Modifier.padding(inset).consumeWindowInsets(inset)
        when {
            practice != null -> key(practice.question.expertKey) {
                TrainingScreen(
                    state = practice,
                    contextLine = stringResource(R.string.expert_launcher),
                    sessionLabel = practice.question.id,
                    onExit = { onEvent(ExpertEvent.LeavePractice) },
                    onAction = { onEvent(ExpertEvent.PracticeAnswer(it)) },
                    modifier = modifier,
                    title = stringResource(R.string.expert_practice_title),
                    finishLabel = stringResource(R.string.expert_back_to_question),
                )
            }
            question != null -> key(question.expertKey) {
                ExpertQuestionScreen(state = state, question = question, onEvent = onEvent, modifier = modifier.imePadding())
            }
            else -> Box(modifier = modifier.fillMaxSize().imePadding(), contentAlignment = Alignment.TopCenter) {
                LazyColumn(
                    modifier = Modifier.widthIn(max = Dimens.ContentMaxWidth).fillMaxSize(),
                    state = catalogScroll,
                    contentPadding = PaddingValues(start = Dimens.Space24, end = Dimens.Space24,
                        top = Dimens.Space8, bottom = Dimens.Space24),
                    verticalArrangement = Arrangement.spacedBy(Dimens.Space12),
                ) {
                    item(key = "header") {
                        VariantHeader(label = stringResource(R.string.expert_launcher))
                    }
                    if (state.loading || state.loadError || state.failedGrades.isNotEmpty()) {
                        item(key = "status") { ExpertLoadStatus(state = state, onRetry = { onEvent(ExpertEvent.Reload) }) }
                    }
                    if (!state.loading && !state.loadError && state.bundles.isNotEmpty()) {
                        item(key = "filters") { CatalogFilters(state = state, onEvent = onEvent) }
                    }
                    item(key = "export") { ExpertExport(state = state, onExport = onExport) }
                    if (!state.loading && !state.loadError && state.bundles.isNotEmpty()) {
                        if (state.filtered.isEmpty()) {
                            item(key = "empty") {
                                Column(verticalArrangement = Arrangement.spacedBy(Dimens.Space8)) {
                                    Text(text = stringResource(R.string.expert_no_questions),
                                        style = EnotTypography.Title, color = TextPrimary)
                                    AppButton(text = stringResource(R.string.expert_reset_filters),
                                        onClick = { onEvent(ExpertEvent.ResetFilters) }, enabled = !state.busy,
                                        modifier = Modifier.fillMaxWidth(), style = AppButtonStyle.Secondary)
                                }
                            }
                        }
                        items(state.filtered, key = { "question-${it.grade}-${it.id}" }) { entry ->
                            ExpertListItem(question = entry, record = state.record(entry), enabled = !state.busy,
                                onClick = { onEvent(ExpertEvent.Open(entry.expertKey)) })
                        }
                    }
                }
            }
        }
    }
    if (state.pendingNavigation != null) {
        StateDialog(
            badge = stringResource(R.string.expert_launcher),
            title = stringResource(R.string.expert_draft_title),
            message = stringResource(R.string.expert_draft_message),
            primaryLabel = stringResource(R.string.expert_keep_draft),
            onPrimary = { onEvent(ExpertEvent.KeepDraft) },
            onDismiss = { onEvent(ExpertEvent.KeepDraft) },
            secondaryLabel = stringResource(R.string.expert_discard_draft),
            onSecondary = { onEvent(ExpertEvent.DiscardDraft) },
        )
    }
}

@Composable
private fun ExpertLoadStatus(state: ExpertState, onRetry: () -> Unit) {
    Column(verticalArrangement = Arrangement.spacedBy(Dimens.Space8)) {
        if (state.loading) {
            CircularProgressIndicator(color = Primary)
            Text(text = stringResource(R.string.expert_loading), style = EnotTypography.Body, color = TextSecondary)
        } else {
            val message = if (state.loadError) stringResource(R.string.expert_load_error) else {
                val classes = state.failedGrades.joinToString(", ")
                stringResource(R.string.expert_failed_classes, classes)
            }
            Text(text = message, style = EnotTypography.Body, color = Error,
                modifier = Modifier.semantics { liveRegion = LiveRegionMode.Polite })
            AppButton(text = stringResource(R.string.learning_reload), onClick = onRetry,
                style = AppButtonStyle.Secondary, modifier = Modifier.fillMaxWidth(), enabled = !state.busy)
        }
    }
}

@Composable
private fun CatalogFilters(state: ExpertState, onEvent: (ExpertEvent) -> Unit) {
    var expanded by rememberSaveable { mutableStateOf(false) }
    val focus = LocalFocusManager.current
    val activeFilters = listOf(state.grade, state.direction, state.topic, state.format, state.reviewFilter)
        .count { it != null } + if (state.query.isNotBlank()) 1 else 0
    Column(verticalArrangement = Arrangement.spacedBy(Dimens.Space8)) {
        FilterMenu(label = stringResource(R.string.expert_search_mode), selected = state.search,
            options = ExpertSearch.entries, enabled = !state.busy,
            itemLabel = { stringResource(if (it == ExpertSearch.EXACT_ID) R.string.expert_exact_id else R.string.expert_text_search) },
            onSelect = { it?.let { mode -> onEvent(ExpertEvent.SearchMode(mode)) } })
        OutlinedTextField(
            value = state.query,
            onValueChange = { onEvent(ExpertEvent.Query(it)) },
            label = { Text(text = stringResource(if (state.search == ExpertSearch.EXACT_ID) R.string.expert_exact_id else R.string.expert_text_search)) },
            leadingIcon = { Icon(painter = painterResource(R.drawable.ic_lucide_search), contentDescription = null,
                modifier = Modifier.size(Dimens.Icon), tint = Primary) },
            trailingIcon = if (state.query.isEmpty()) null else {
                {
                    IconButton(onClick = { onEvent(ExpertEvent.Query("")) }, enabled = !state.busy,
                        modifier = Modifier.size(Dimens.MinTouchTarget)) {
                        Icon(painter = painterResource(R.drawable.ic_lucide_circle_x), tint = Primary,
                            contentDescription = stringResource(R.string.expert_clear_search))
                    }
                }
            },
            modifier = Modifier.fillMaxWidth(),
            enabled = !state.busy,
            singleLine = true,
            shape = MaterialTheme.shapes.medium,
            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search, autoCorrectEnabled = false),
            keyboardActions = KeyboardActions(onSearch = { focus.clearFocus() }),
        )
        AppButton(text = stringResource(if (expanded) R.string.expert_hide_filters else R.string.expert_show_filters, activeFilters),
            onClick = {
                focus.clearFocus()
                expanded = !expanded
            }, enabled = !state.busy,
            style = AppButtonStyle.Secondary, modifier = Modifier.fillMaxWidth(),
            trailingIcon = R.drawable.ic_lucide_chevron_down)
        if (expanded) {
            ExpertFilters(state = state, onEvent = onEvent)
            if (activeFilters > 0) {
                AppButton(text = stringResource(R.string.expert_reset_filters), onClick = { onEvent(ExpertEvent.ResetFilters) },
                    enabled = !state.busy, style = AppButtonStyle.Text, modifier = Modifier.fillMaxWidth())
            }
        }
        Text(text = stringResource(R.string.expert_results_count, state.filtered.size, state.checkedInResults),
            style = EnotTypography.BodyStrong, color = TextPrimary,
            modifier = Modifier.semantics { liveRegion = LiveRegionMode.Polite })
        Text(text = stringResource(R.string.expert_checked_total, state.checkedCount, state.totalCount),
            style = EnotTypography.BodySmall, color = TextSecondary)
    }
}

@Composable
private fun ExpertFilters(state: ExpertState, onEvent: (ExpertEvent) -> Unit) {
    val all = stringResource(R.string.expert_all)
    val enabled = !state.busy
    FilterMenu(label = stringResource(R.string.expert_grade), selected = state.grade,
        options = AppCatalog.grades.toList(), enabled = enabled, all = all,
        itemLabel = { stringResource(R.string.learning_grade, it) }, onSelect = { onEvent(ExpertEvent.Grade(it)) })
    FilterMenu(label = stringResource(R.string.expert_direction), selected = state.direction,
        options = Direction.entries, enabled = enabled, all = all,
        itemLabel = { directionLabel(it) }, onSelect = { onEvent(ExpertEvent.DirectionFilter(it)) })
    FilterMenu(label = stringResource(R.string.expert_topic), selected = state.topic,
        options = state.availableTopics, enabled = enabled, all = all, itemLabel = {
            if (state.grade == null) stringResource(R.string.expert_topic_in_class, it.grade, it.topic.title) else it.topic.title
        }, onSelect = { onEvent(ExpertEvent.TopicFilter(it)) })
    FilterMenu(label = stringResource(R.string.expert_format), selected = state.format,
        options = ExpertFormat.entries, enabled = enabled, all = all,
        itemLabel = { stringResource(formatLabel(it)) }, onSelect = { onEvent(ExpertEvent.FormatFilter(it)) })
    FilterMenu(label = stringResource(R.string.expert_status), selected = state.reviewFilter,
        options = ReviewFilter.entries, enabled = enabled, all = all, itemLabel = {
            stringResource(when (it) {
                ReviewFilter.UNREVIEWED -> R.string.expert_unreviewed
                ReviewFilter.ACCEPTED -> R.string.expert_accepted
                ReviewFilter.NEEDS_CORRECTION -> R.string.expert_needs_correction
            })
        }, onSelect = { onEvent(ExpertEvent.StatusFilter(it)) })
}

@Composable
private fun ExpertListItem(question: Question, record: ExpertRecord?, enabled: Boolean, onClick: () -> Unit) {
    Column(
        modifier = Modifier.fillMaxWidth().heightIn(min = Dimens.MinTouchTarget)
            .enotSurface(color = Surface, border = BorderStroke(width = Dimens.BorderWidth, color = Border),
                shadows = EnotShadows.Subtle)
            .clickable(enabled = enabled, role = Role.Button, onClick = onClick)
            .padding(Dimens.Space16),
        verticalArrangement = Arrangement.spacedBy(Dimens.Space4),
    ) {
        Text(text = question.id, style = EnotTypography.CompactAction, color = Primary)
        Text(text = question.text, style = EnotTypography.Body, color = TextPrimary,
            maxLines = 3, overflow = TextOverflow.Ellipsis)
        Text(text = stringResource(R.string.expert_row_context, question.grade, stringResource(decisionLabel(record?.decision))),
            style = EnotTypography.Label, color = TextSecondary)
    }
}

@Composable
private fun ExpertQuestionScreen(state: ExpertState, question: Question, onEvent: (ExpertEvent) -> Unit, modifier: Modifier) {
    val record = state.record(question)
    StudyPage(modifier = modifier) {
        BackButton(onClick = { onEvent(ExpertEvent.Back) }, context = stringResource(R.string.expert_catalog))
        Text(text = question.id, style = EnotTypography.ScreenTitle, color = TextPrimary,
            modifier = Modifier.semantics { heading() })
        if (state.selectedPosition >= 0) {
            InfoChip(text = stringResource(R.string.question_n_of, state.selectedPosition + 1, state.filtered.size))
        } else {
            Text(text = stringResource(R.string.expert_moved_out_of_results), style = EnotTypography.Body, color = TextSecondary)
        }
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(Dimens.Space8)) {
            AppButton(text = stringResource(R.string.expert_previous), onClick = { onEvent(ExpertEvent.Move(-1)) },
                modifier = Modifier.weight(1f), enabled = !state.busy && state.previous != null, style = AppButtonStyle.Secondary)
            AppButton(text = stringResource(R.string.expert_next), onClick = { onEvent(ExpertEvent.Move(1)) },
                modifier = Modifier.weight(1f), enabled = !state.busy && state.next != null, style = AppButtonStyle.Secondary)
        }
        Text(text = stringResource(R.string.expert_detail_context, question.grade,
            question.direction?.let { directionLabel(it) }.orEmpty(),
            state.bundles[question.grade]?.topics?.firstOrNull { it.id == question.topicId }?.title ?: question.topicId,
            stringResource(formatLabel(ExpertFormat.entries.first { it.type == question.task::class }))),
            style = EnotTypography.Supporting, color = TextSecondary)
        TaskCard(label = stringResource(R.string.expert_reference, question.id, question.version.orEmpty()),
            text = question.text, material = question.stimulus)
        TaskCard(label = stringResource(R.string.learning_correct_answer), text = answerText(question.task, numberedSequence = true))
        TaskCard(label = stringResource(R.string.learning_explanation), text = question.explanation)
        TaskCard(label = stringResource(R.string.expert_sources), text = if (question.evidenceRefs.isEmpty()) {
            stringResource(R.string.expert_no_sources)
        } else question.evidenceRefs.map { stringResource(R.string.expert_source, it.sourceId, it.page, it.id) }
            .joinToString("\n"))
        AppButton(text = stringResource(R.string.expert_try_question), onClick = { onEvent(ExpertEvent.Practice) },
            enabled = !state.busy, modifier = Modifier.fillMaxWidth(), style = AppButtonStyle.Secondary)
        ExpertDecisionForm(state = state, record = record, onEvent = onEvent)
    }
}

@Composable
private fun ExpertDecisionForm(state: ExpertState, record: ExpertRecord?, onEvent: (ExpertEvent) -> Unit) {
    Text(text = stringResource(R.string.expert_filter_value, stringResource(R.string.expert_status), stringResource(decisionLabel(record?.decision))),
        style = EnotTypography.Title, color = TextPrimary, modifier = Modifier.semantics { heading() })
    if (record != null) {
        Text(text = stringResource(R.string.expert_saved_by, record.reviewer), style = EnotTypography.Supporting, color = TextSecondary)
    }
    val focus = LocalFocusManager.current
    OutlinedTextField(
        value = state.reviewer, onValueChange = { onEvent(ExpertEvent.Reviewer(it)) },
        label = { Text(text = stringResource(R.string.expert_reviewer)) },
        modifier = Modifier.fillMaxWidth(), enabled = !state.busy, singleLine = true, shape = MaterialTheme.shapes.medium,
        keyboardOptions = KeyboardOptions(imeAction = ImeAction.Next),
        keyboardActions = KeyboardActions(onNext = { focus.moveFocus(FocusDirection.Next) }),
    )
    OutlinedTextField(value = state.comment, onValueChange = { onEvent(ExpertEvent.Comment(it)) },
        label = { Text(text = stringResource(R.string.expert_comment)) },
        modifier = Modifier.fillMaxWidth(), enabled = !state.busy, minLines = 2, shape = MaterialTheme.shapes.medium)
    AppButton(text = stringResource(R.string.expert_accept), onClick = {
        focus.clearFocus()
        onEvent(ExpertEvent.Save(PedagogicalDecision.ACCEPTED))
    }, enabled = state.canSave, modifier = Modifier.fillMaxWidth())
    AppButton(text = stringResource(R.string.expert_send_to_correction), onClick = {
        focus.clearFocus()
        onEvent(ExpertEvent.Save(PedagogicalDecision.NEEDS_CORRECTION))
    }, enabled = state.canSave, modifier = Modifier.fillMaxWidth(), style = AppButtonStyle.Secondary)
    if (state.busy) CircularProgressIndicator(color = Primary)
    ExpertNoticeText(state.notice)
}

@Composable
private fun ExpertExport(state: ExpertState, onExport: () -> Unit) {
    Column(modifier = Modifier.fillMaxWidth().enotSurface(color = Surface,
        border = BorderStroke(width = Dimens.BorderWidth, color = Border), shadows = EnotShadows.Subtle)
        .padding(Dimens.Space16), verticalArrangement = Arrangement.spacedBy(Dimens.Space8)) {
        Text(text = stringResource(R.string.expert_export_scope, state.records.size),
            style = EnotTypography.BodyStrong, color = TextPrimary)
        if (state.exportCounts.isNotEmpty()) {
            state.exportCounts.forEach { (grade, count) ->
                Text(text = stringResource(R.string.expert_export_class, grade, count),
                    style = EnotTypography.BodySmall, color = TextSecondary)
            }
        }
        AppButton(text = stringResource(R.string.expert_export), onClick = onExport,
            trailingIcon = R.drawable.ic_lucide_download, enabled = state.canExport,
            modifier = Modifier.fillMaxWidth(), style = AppButtonStyle.Secondary)
        if (state.busy) CircularProgressIndicator(color = Primary)
        ExpertNoticeText(state.notice)
        Text(text = stringResource(R.string.expert_release_note), style = EnotTypography.BodySmall, color = TextSecondary)
    }
}

@Composable
private fun ExpertNoticeText(notice: ExpertNotice?) {
    val message = when (notice) {
        ExpertNotice.SAVED -> R.string.expert_saved
        ExpertNotice.SAVE_ERROR -> R.string.expert_save_error
        ExpertNotice.EXPORTED -> R.string.expert_exported
        ExpertNotice.EXPORT_ERROR -> R.string.expert_export_error
        null -> return
    }
    Text(text = stringResource(message), style = EnotTypography.Supporting,
        color = if (notice == ExpertNotice.SAVE_ERROR || notice == ExpertNotice.EXPORT_ERROR) Error else Success,
        modifier = Modifier.semantics { liveRegion = LiveRegionMode.Polite })
}

private fun decisionLabel(decision: PedagogicalDecision?) = when (decision) {
    null -> R.string.expert_unreviewed
    PedagogicalDecision.ACCEPTED -> R.string.expert_accepted
    PedagogicalDecision.NEEDS_CORRECTION -> R.string.expert_needs_correction
}

private fun formatLabel(format: ExpertFormat) = when (format) {
    ExpertFormat.CHOICE -> R.string.expert_single_choice
    ExpertFormat.TEXT -> R.string.expert_text_input
    ExpertFormat.MATCHING -> R.string.expert_matching
    ExpertFormat.SEQUENCE -> R.string.expert_sequence
}

@Composable
private fun <T : Any> FilterMenu(
    label: String, selected: T?, options: List<T>, enabled: Boolean,
    all: String? = null, itemLabel: @Composable (T) -> String, onSelect: (T?) -> Unit,
) {
    var expanded by remember { mutableStateOf(false) }
    Box(modifier = Modifier.fillMaxWidth()) {
        val value = selected?.let { itemLabel(it) } ?: all.orEmpty()
        AppButton(text = stringResource(R.string.expert_filter_value, label, value),
            onClick = { expanded = true }, modifier = Modifier.fillMaxWidth(), trailingIcon = R.drawable.ic_lucide_chevron_down,
            enabled = enabled, style = AppButtonStyle.Secondary)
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
