package com.galyaminsky.zachetenot.ui.screens.test

import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.onPlaced
import androidx.compose.ui.layout.positionInParent
import androidx.compose.ui.zIndex
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.dp
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.input.ImeAction
import com.galyaminsky.zachetenot.AnswerAction
import com.galyaminsky.zachetenot.QuestionUi
import com.galyaminsky.zachetenot.R
import com.galyaminsky.zachetenot.domain.model.Answer
import com.galyaminsky.zachetenot.domain.model.QuestionTask
import com.galyaminsky.zachetenot.ui.components.*
import com.galyaminsky.zachetenot.ui.theme.*

@Composable
internal fun TrainingAnswerFields(
    state: QuestionUi,
    onAction: (AnswerAction) -> Unit,
    enabled: Boolean = true,
    compact: Boolean = false,
) {
    val locked = state.confirmation != null
    val answer = state.confirmation?.answer ?: state.draft
    when (val task = state.question.task) {
        is QuestionTask.SingleChoice -> SingleChoiceFields(task, answer as? Answer.SingleChoice, locked, enabled, onAction, compact)
        is QuestionTask.TextInput -> TextFields(task, answer as? Answer.TextInput, locked, state.partCorrectness, enabled, onAction, compact)
        is QuestionTask.Matching -> MatchingFields(task, answer as? Answer.Matching, state.selectedLeftId, locked, state.partCorrectness, enabled, onAction, compact)
        is QuestionTask.Sequence -> SequenceFields(task, answer as? Answer.Sequence, locked, state.partCorrectness, enabled, onAction, compact)
    }
}

@Composable
private fun SingleChoiceFields(
    task: QuestionTask.SingleChoice, answer: Answer.SingleChoice?, locked: Boolean,
    enabled: Boolean, onAction: (AnswerAction) -> Unit, compact: Boolean,
) {
    Column(modifier = Modifier.fillMaxWidth().selectableGroup(), verticalArrangement = Arrangement.spacedBy(Dimens.Space8)) {
        task.options.forEach { option ->
            key(option.id) {
                val selected = answer?.optionId == option.id
                val correct = when {
                    !locked -> null
                    option.id == task.correctOptionId -> true
                    selected -> false
                    else -> null
                }
                ChoiceOption(text = option.text, selected = selected, locked = locked, correct = correct, enabled = enabled,
                    compact = compact,
                    onClick = { onAction(AnswerAction.Choose(option.id)) })
            }
        }
    }
}

@Composable
private fun TextFields(
    task: QuestionTask.TextInput, answer: Answer.TextInput?, locked: Boolean,
    partCorrectness: List<Boolean>, enabled: Boolean,
    onAction: (AnswerAction) -> Unit, compact: Boolean,
) {
    val values = answer?.fields.orEmpty().associateBy { it.fieldId }
    val focus = LocalFocusManager.current
    val requesters = remember(task) { List(task.fields.size) { FocusRequester() } }
    Column(modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(if (compact) Dimens.Space8 else Dimens.Space12)) {
        task.fields.forEachIndexed { index, field ->
            key(field.id) {
                val input = values[field.id]
                val next = requesters.getOrNull(index + 1)
                if (locked) {
                    CheckedAnswer(label = field.label, answer = input?.value.orEmpty(),
                        expected = field.acceptedAnswers.firstOrNull().orEmpty(), correct = partCorrectness[index])
                } else TextAnswerField(
                    label = field.label, value = input?.value.orEmpty(), placeholder = stringResource(R.string.learning_text_placeholder),
                    hint = "", locked = false, enabled = enabled, compact = compact,
                    inputModifier = Modifier.focusRequester(requesters[index]),
                    imeAction = if (next == null) ImeAction.Done else ImeAction.Next,
                    keyboardActions = KeyboardActions(onNext = { next?.requestFocus() }, onDone = { focus.clearFocus() }),
                    onValueChange = { onAction(AnswerAction.Input(field.id, it)) },
                )
            }
        }
    }
}

@Composable
private fun MatchingFields(
    task: QuestionTask.Matching, answer: Answer.Matching?, selectedLeft: String?, locked: Boolean,
    partCorrectness: List<Boolean>, enabled: Boolean, onAction: (AnswerAction) -> Unit, compact: Boolean,
) {
    val pairs = answer?.pairs.orEmpty()
    val selected = pairs.associate { it.leftId to it.rightId }
    val expected = if (locked) task.pairs.associate { it.leftId to it.rightId } else emptyMap()
    Column(verticalArrangement = Arrangement.spacedBy(Dimens.Space12)) {
        task.left.forEachIndexed { index, item ->
            key(item.id) {
                val partner = selected[item.id]
                val editing = selectedLeft == item.id && !locked
                Column(verticalArrangement = Arrangement.spacedBy(Dimens.Space4)) {
                    if (locked) {
                        CheckedAnswer(label = item.text,
                            answer = task.right.firstOrNull { it.id == partner }?.text.orEmpty(),
                            expected = task.right.firstOrNull { it.id == expected[item.id] }?.text.orEmpty(),
                            correct = partCorrectness[index])
                    } else MatchingRow(prompt = item.text, chosen = task.right.firstOrNull { it.id == partner }?.text,
                        locked = false, active = editing, enabled = enabled, compact = compact,
                        onClick = { onAction(AnswerAction.Left(item.id)) })
                    if (editing) Column(
                        modifier = if (compact) Modifier.fillMaxWidth().enotSurface(color = Selected, radius = EnotRadius.Button)
                            .padding(Dimens.Space12) else Modifier,
                        verticalArrangement = Arrangement.spacedBy(if (compact) Dimens.Space8 else Dimens.Space4),
                    ) {
                        Text(text = stringResource(R.string.learning_match_for, item.text),
                            style = EnotTypography.Label,
                            color = if (compact) Primary else TextPrimary, modifier = Modifier.padding(vertical = Dimens.Space4))
                        val owners = pairs.associate { it.rightId to it.leftId }
                        task.right.forEach { option ->
                            key(option.id) {
                                val owner = owners[option.id]?.takeUnless { it == item.id }
                                val ownerText = task.left.firstOrNull { it.id == owner }?.text
                                ChoiceOption(
                                    text = if (ownerText == null) option.text else stringResource(R.string.learning_match_taken, option.text, ownerText),
                                    selected = partner == option.id, locked = false, enabled = owner == null && enabled,
                                    compact = compact,
                                    onClick = { onAction(AnswerAction.Right(option.id, keepExistingPairs = true)) },
                                )
                            }
                        }
                        if (partner != null) {
                            AppButton(text = stringResource(R.string.learning_remove_pair), style = AppButtonStyle.Secondary, modifier = Modifier.fillMaxWidth(),
                                textStyle = EnotTypography.CompactAction,
                                enabled = enabled, onClick = { onAction(AnswerAction.RemovePair(item.id)) })
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun SequenceFields(
    task: QuestionTask.Sequence, answer: Answer.Sequence?, locked: Boolean,
    partCorrectness: List<Boolean>, enabled: Boolean,
    onAction: (AnswerAction) -> Unit, compact: Boolean,
) {
    val order = answer?.orderIds.orEmpty()
    val currentOrder by rememberUpdatedState(order)
    val dispatch by rememberUpdatedState(onAction)
    val placements = remember(task) { mutableMapOf<String, Pair<Float, Int>>() }
    val gap = with(LocalDensity.current) { Dimens.Space8.toPx() }
    var draggedId by remember(task) { mutableStateOf<String?>(null) }
    var dragOffset by remember(task) { mutableFloatStateOf(0f) }
    var destination by remember(task) { mutableStateOf<Int?>(null) }
    val origin = draggedId?.let(order::indexOf) ?: -1
    val target = destination ?: origin

    Column(verticalArrangement = Arrangement.spacedBy(Dimens.Space8)) {
        if (order.isNotEmpty()) {
            val items = task.items.associateBy { it.id }
            if (!locked) Text(text = stringResource(R.string.learning_sequence_order),
                style = EnotTypography.Label, color = Primary)
            Column(verticalArrangement = Arrangement.spacedBy(Dimens.Space8)) {
                order.forEachIndexed { index, id ->
                    val item = items.getValue(id)
                    key(id) {
                        if (locked) {
                            val expected = task.orderIds.getOrNull(index)
                            CheckedAnswer(label = stringResource(R.string.learning_sequence_position, index + 1),
                                answer = item.text, expected = expected?.let(items::get)?.text.orEmpty(), correct = partCorrectness[index])
                        } else {
                            val moving = draggedId == id
                            val draggedHeight = draggedId?.let { placements[it]?.second } ?: 0
                            val translation = when {
                                moving -> dragOffset
                                origin >= 0 && index in (origin + 1)..target -> -(draggedHeight + gap)
                                origin >= 0 && index in target until origin -> draggedHeight + gap
                                else -> 0f
                            }
                            val dragHandle = Modifier.pointerInput(id, enabled) {
                                if (!enabled) return@pointerInput
                                detectDragGestures(
                                    onDragStart = {
                                        draggedId = id
                                        destination = currentOrder.indexOf(id)
                                        dragOffset = 0f
                                    },
                                    onDrag = { change, amount ->
                                        change.consume()
                                        val orderNow = currentOrder
                                        val start = placements[id]
                                        if (start != null && orderNow.isNotEmpty()) {
                                            val first = placements[orderNow.first()]?.first ?: start.first
                                            val last = placements[orderNow.last()]
                                            val maxOffset = (last?.let { it.first + it.second - start.second }
                                                ?: start.first) - start.first
                                            dragOffset = (dragOffset + amount.y).coerceIn(
                                                minOf(0f, first - start.first), maxOf(0f, maxOffset))
                                            val center = start.first + start.second / 2f + dragOffset
                                            destination = orderNow.indices.minByOrNull { candidate ->
                                                val row = placements[orderNow[candidate]]
                                                if (row == null) Float.MAX_VALUE
                                                else kotlin.math.abs(center - (row.first + row.second / 2f))
                                            }
                                        }
                                    },
                                    onDragEnd = {
                                        val from = currentOrder.indexOf(id)
                                        val to = destination ?: from
                                        draggedId = null
                                        destination = null
                                        dragOffset = 0f
                                        if (from >= 0 && to in currentOrder.indices && to != from) {
                                            val direction = if (to > from) 1 else -1
                                            repeat(kotlin.math.abs(to - from)) {
                                                dispatch(AnswerAction.MoveSequenceItem(id, direction))
                                            }
                                        }
                                    },
                                    onDragCancel = {
                                        draggedId = null
                                        destination = null
                                        dragOffset = 0f
                                    },
                                )
                            }
                            SequenceItem(text = item.text, position = index + 1, locked = false, enabled = enabled,
                                compact = compact, dragging = moving,
                                modifier = Modifier.onPlaced { coordinates ->
                                    placements[id] = coordinates.positionInParent().y to coordinates.size.height
                                }.zIndex(if (moving) 1f else 0f).graphicsLayer { translationY = translation },
                                onClick = { onAction(AnswerAction.SequenceItem(id)) },
                                onMoveUp = if (index > 0) ({ onAction(AnswerAction.MoveSequenceItem(id, -1)) }) else null,
                                onMoveDown = if (index < order.lastIndex) ({ onAction(AnswerAction.MoveSequenceItem(id, 1)) }) else null,
                                dragHandle = dragHandle)
                        }
                    }
                }
            }
        } else if (!locked) {
            Text(text = stringResource(R.string.learning_sequence_order), style = EnotTypography.Label, color = Primary)
            Text(text = stringResource(R.string.learning_sequence_first), style = EnotTypography.BodySmall, color = TextSecondary)
        }
        if (!locked && order.size < task.items.size) {
            Text(text = stringResource(R.string.learning_sequence_available), style = EnotTypography.Label, color = Primary)
            task.items.forEach { item ->
                if (item.id in order) return@forEach
                key(item.id) {
                    SequenceItem(text = item.text, position = null, locked = false, enabled = enabled,
                        compact = compact, clickLabel = stringResource(R.string.learning_sequence_add),
                        onClick = { onAction(AnswerAction.SequenceItem(item.id)) })
                }
            }
        }
    }
}

@Composable
private fun CheckedAnswer(label: String, answer: String, expected: String, correct: Boolean) {
    val report = if (correct) stringResource(R.string.learning_checked_correct, answer)
    else stringResource(R.string.learning_checked_wrong, answer, expected)
    Row(
        modifier = Modifier.fillMaxWidth()
            .enotSurface(color = if (correct) SuccessContainer else ErrorContainer,
                radius = EnotRadius.Small, shadows = emptyList())
            .padding(horizontal = 10.dp, vertical = 6.dp)
            .semantics(mergeDescendants = true) {},
        horizontalArrangement = Arrangement.spacedBy(Dimens.Space8),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        AnswerMark(correct = correct)
        Column(modifier = Modifier.weight(1f)) {
            Text(text = label, style = EnotTypography.Label, color = TextPrimary)
            Text(text = report, style = EnotTypography.BodySmall, color = TextPrimary)
        }
    }
}
