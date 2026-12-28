package com.galyaminsky.zachetenot.ui.screens.test

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.relocation.BringIntoViewRequester
import androidx.compose.foundation.relocation.bringIntoViewRequester
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.key
import androidx.compose.runtime.remember
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.res.stringResource
import com.galyaminsky.zachetenot.AnswerAction
import com.galyaminsky.zachetenot.QuestionUi
import com.galyaminsky.zachetenot.R
import com.galyaminsky.zachetenot.domain.model.Answer
import com.galyaminsky.zachetenot.domain.model.QuestionTask
import com.galyaminsky.zachetenot.domain.model.correctAnswer
import com.galyaminsky.zachetenot.ui.components.AppButton
import com.galyaminsky.zachetenot.ui.components.BackButton
import com.galyaminsky.zachetenot.ui.components.ChoiceOption
import com.galyaminsky.zachetenot.ui.components.MatchingRow
import com.galyaminsky.zachetenot.ui.components.SequenceItem
import com.galyaminsky.zachetenot.ui.components.TaskCard
import com.galyaminsky.zachetenot.ui.components.TestProgressHeader
import com.galyaminsky.zachetenot.ui.theme.AttentionContainer
import com.galyaminsky.zachetenot.ui.theme.Background
import com.galyaminsky.zachetenot.ui.theme.Dimens
import com.galyaminsky.zachetenot.ui.theme.SuccessContainer
import com.galyaminsky.zachetenot.ui.theme.TextPrimary
import com.galyaminsky.zachetenot.ui.components.TextAnswerField

@Composable
internal fun TestScreen(
    state: QuestionUi,
    contextLine: String,
    sessionLabel: String,
    onExit: () -> Unit,
    onAction: (AnswerAction) -> Unit,
    modifier: Modifier = Modifier,
    actionEnabled: Boolean = true
) {
    val confirmed = state.confirmation
    val focusManager = LocalFocusManager.current
    val feedbackRequester = remember { BringIntoViewRequester() }
    LaunchedEffect(confirmed) {
        if (confirmed != null) {
            withFrameNanos { }
            feedbackRequester.bringIntoView()
        }
    }
    Column(modifier = modifier.fillMaxSize().background(color = Background).imePadding()) {
        Column(
            modifier = Modifier.weight(1f).verticalScroll(rememberScrollState())
                .padding(horizontal = Dimens.ScreenHorizontalPadding, vertical = Dimens.Space8),
            verticalArrangement = Arrangement.spacedBy(Dimens.Space16)
        ) {
            BackButton(onClick = onExit)
            TestProgressHeader(
                contextLine = contextLine,
                title = sessionLabel,
                questionNumber = state.number,
                total = state.total,
                answered = if (confirmed == null) state.number - 1 else state.number
            )
            TaskCard(
                label = stringResource(R.string.variant_test_task, state.number),
                text = listOf(state.question.text, state.question.stimulus)
                    .filter { it.isNotEmpty() }.joinToString("\n\n")
            )
            AnswerFields(state, onAction)
            if (confirmed != null) {
                Column(
                    modifier = Modifier.fillMaxWidth().bringIntoViewRequester(feedbackRequester).background(
                        color = if (confirmed.isCorrect) SuccessContainer else AttentionContainer,
                        shape = MaterialTheme.shapes.medium
                    ).padding(Dimens.Space16),
                    verticalArrangement = Arrangement.spacedBy(Dimens.Space8)
                ) {
                    Text(
                        text = stringResource(if (confirmed.isCorrect) R.string.learning_correct else R.string.learning_incorrect),
                        style = MaterialTheme.typography.titleMedium,
                        color = TextPrimary
                    )
                    Text(text = stringResource(R.string.learning_correct_answer),
                        style = MaterialTheme.typography.labelLarge, color = TextPrimary)
                    Text(text = answerText(state.question.task), style = MaterialTheme.typography.bodyLarge, color = TextPrimary)
                    Text(text = confirmed.explanation, style = MaterialTheme.typography.bodyLarge, color = TextPrimary)
                }
            }
        }
        AppButton(
            text = stringResource(when {
                confirmed == null -> R.string.variant_test_confirm
                state.number == state.total -> R.string.learning_finish
                else -> R.string.learning_next
            }),
            enabled = actionEnabled && (confirmed != null || state.canConfirm),
            onClick = {
                if (confirmed == null) {
                    focusManager.clearFocus()
                    onAction(AnswerAction.Confirm)
                } else onAction(AnswerAction.Next)
            },
            modifier = Modifier.fillMaxWidth().padding(horizontal = Dimens.ScreenHorizontalPadding, vertical = Dimens.Space8)
        )
    }
}

@Composable
private fun AnswerFields(state: QuestionUi, onAction: (AnswerAction) -> Unit) {
    val locked = state.confirmation != null
    val answer = state.confirmation?.answer ?: state.draft
    when (val task = state.question.task) {
        is QuestionTask.SingleChoice -> task.options.forEach { option ->
            key(option.id) {
                ChoiceOption(
                    text = option.text, selected = (answer as? Answer.SingleChoice)?.optionId == option.id,
                    locked = locked, onClick = { onAction(AnswerAction.Choose(option.id)) }
                )
            }
        }
        is QuestionTask.TextInput -> {
            val values = (answer as? Answer.TextInput)?.fields.orEmpty().associate { it.fieldId to it.value }
            task.fields.forEach { field ->
                key(field.id) {
                    TextAnswerField(
                        label = field.label, value = values[field.id].orEmpty(),
                        onValueChange = { onAction(AnswerAction.Input(field.id, it)) },
                        placeholder = stringResource(R.string.learning_text_placeholder), hint = "", locked = locked
                    )
                }
            }
        }
        is QuestionTask.Matching -> {
            val pairs = (answer as? Answer.Matching)?.pairs.orEmpty().associate { it.leftId to it.rightId }
            val partnerRequester = remember { BringIntoViewRequester() }
            LaunchedEffect(state.selectedLeftId, locked) {
                if (state.selectedLeftId != null && !locked) {
                    withFrameNanos { }
                    partnerRequester.bringIntoView()
                }
            }
            task.left.forEach { item ->
                key(item.id) {
                    MatchingRow(
                        prompt = item.text,
                        chosen = task.right.firstOrNull { it.id == pairs[item.id] }?.text,
                        locked = locked, active = state.selectedLeftId == item.id,
                        onClick = { onAction(AnswerAction.Left(item.id)) }
                    )
                }
            }
            if (state.selectedLeftId != null && !locked) {
                val prompt = task.left.first { it.id == state.selectedLeftId }
                Column(
                    modifier = Modifier.bringIntoViewRequester(partnerRequester),
                    verticalArrangement = Arrangement.spacedBy(Dimens.Space8)
                ) {
                    Text(text = stringResource(R.string.learning_match_for, prompt.text),
                        style = MaterialTheme.typography.labelLarge, color = TextPrimary)
                    task.right.forEach { item ->
                        key(item.id) {
                            ChoiceOption(
                                text = item.text, selected = pairs[state.selectedLeftId] == item.id, locked = false,
                                onClick = { onAction(AnswerAction.Right(item.id)) }
                            )
                        }
                    }
                }
            }
        }
        is QuestionTask.Sequence -> {
            val order = (answer as? Answer.Sequence)?.orderIds.orEmpty()
            task.items.forEach { item ->
                key(item.id) {
                    SequenceItem(
                        text = item.text, position = order.indexOf(item.id).takeIf { it >= 0 }?.plus(1),
                        locked = locked, onClick = { onAction(AnswerAction.SequenceItem(item.id)) }
                    )
                }
            }
        }
    }
}

@Composable
internal fun answerText(task: QuestionTask, submitted: Answer? = null): String {
    val answer = submitted ?: task.correctAnswer()
    return when (task) {
        is QuestionTask.SingleChoice -> task.options.firstOrNull {
            it.id == (answer as? Answer.SingleChoice)?.optionId
        }?.text.orEmpty()
        is QuestionTask.TextInput -> {
            val values = (answer as? Answer.TextInput)?.fields.orEmpty().associate { it.fieldId to it.value }
            val alternativeSeparator = stringResource(R.string.learning_alternative_separator)
            task.fields.map { field ->
                val value = if (submitted == null) field.acceptedAnswers.joinToString(alternativeSeparator)
                else values[field.id].orEmpty()
                stringResource(R.string.learning_field_answer, field.label, value)
            }.joinToString("\n")
        }
        is QuestionTask.Matching -> {
            val pairs = (answer as? Answer.Matching)?.pairs.orEmpty().associate { it.leftId to it.rightId }
            task.left.map { item ->
                val option = task.right.firstOrNull { it.id == pairs[item.id] }
                stringResource(R.string.learning_pair_answer, item.text, option?.text.orEmpty())
            }.joinToString("\n")
        }
        is QuestionTask.Sequence -> {
            val items = task.items.associate { it.id to it.text }
            (answer as? Answer.Sequence)?.orderIds.orEmpty().mapNotNull(items::get)
                .joinToString(stringResource(R.string.learning_sequence_separator))
        }
    }
}
