package com.galyaminsky.zachetenot.ui.screens.test

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.relocation.BringIntoViewRequester
import androidx.compose.foundation.relocation.bringIntoViewRequester
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.galyaminsky.zachetenot.AnswerAction
import com.galyaminsky.zachetenot.QuestionUi
import com.galyaminsky.zachetenot.R
import com.galyaminsky.zachetenot.domain.model.Answer
import com.galyaminsky.zachetenot.domain.model.QuestionTask
import com.galyaminsky.zachetenot.ui.FitStudyArtwork
import com.galyaminsky.zachetenot.ui.StudyPage
import com.galyaminsky.zachetenot.ui.components.*
import com.galyaminsky.zachetenot.ui.theme.*

@Composable
internal fun TrainingScreen(
    state: QuestionUi,
    contextLine: String,
    sessionLabel: String,
    onExit: () -> Unit,
    onAction: (AnswerAction) -> Unit,
    modifier: Modifier = Modifier,
    saving: Boolean = false,
    saveError: Boolean = false,
    title: String = stringResource(R.string.learning_training),
    finishLabel: String = stringResource(R.string.learning_finish_training),
    compact: Boolean = true,
    retrying: Boolean = false,
) {
    val confirmed = state.confirmation
    val task = state.question.task
    val focus = LocalFocusManager.current
    val density = LocalDensity.current
    val imeOpen = WindowInsets.ime.getBottom(density) > 0
    val feedback = remember(state.question.id) { BringIntoViewRequester() }
    val answered = if (confirmed == null) state.number - 1 else state.number
    val artwork = when (task) {
        is QuestionTask.Sequence, is QuestionTask.Matching -> R.drawable.decor_pen_pencil
        is QuestionTask.SingleChoice -> if (state.draft == null && confirmed == null &&
            glossaryStart(state.question.stimulus) != 0) R.drawable.raccoon_thinking else R.drawable.decor_pencil
        is QuestionTask.TextInput -> if (state.draft == null && confirmed == null && task.fields.size == 1) {
            R.drawable.raccoon_thinking
        } else R.drawable.decor_pencil
    }

    BoxWithConstraints(modifier = modifier.fillMaxSize().background(color = Background).imePadding()) {
        val narrow = maxWidth <= 320.dp
        val pinnedFeedback = confirmed != null && maxHeight >= 758.dp && density.fontScale < 1.3f &&
            (task is QuestionTask.Matching || maxWidth >= 600.dp &&
                (state.question.stimulus.length > 180 || state.question.text.length > 140))
        val feedbackMax = maxHeight * 0.34f
        val footerPadding = when {
            imeOpen -> Dimens.Space4
            narrow -> 0.dp
            else -> Dimens.Space12
        }
        val feedbackPanel: @Composable (Modifier) -> Unit = { panelModifier ->
            if (confirmed != null) {
                AnswerFeedback(isCorrect = confirmed.isCorrect, answer = answerText(task),
                    explanation = confirmed.explanation, modifier = panelModifier, separateExplanation = true)
            }
        }
        LaunchedEffect(confirmed, pinnedFeedback) {
            if (confirmed != null && !pinnedFeedback) {
                withFrameNanos { }
                feedback.bringIntoView()
            }
        }

        StudyPage(
            modifier = Modifier.fillMaxSize(),
            topPadding = if (narrow) Dimens.Space8 else Dimens.Space12,
            bottomPadding = if (narrow) Dimens.Space8 else Dimens.Space12,
            verticalArrangement = Arrangement.spacedBy(if (narrow) Dimens.Space8 else Dimens.Space12),
            header = {
                Column(verticalArrangement = Arrangement.spacedBy(if (narrow) Dimens.Space4 else Dimens.Space8)) {
                    BackButton(onClick = onExit, context = stringResource(R.string.question_n_of, state.number, state.total))
                    StepProgressBar(progress = answered.toFloat() / state.total,
                        modifier = Modifier.fillMaxWidth(), steps = state.total, fillColor = Primary)
                    Text(text = stringResource(R.string.figma_grade_subject, contextLine, sessionLabel.ifBlank { title }),
                        style = EnotTypography.Label, color = Primary)
                }
            },
            decoration = if (!imeOpen && !pinnedFeedback) {
                {
                    val width = when (artwork) {
                        R.drawable.raccoon_thinking -> 152.dp
                        else -> 144.dp
                    }
                    val ratio = when (artwork) {
                        R.drawable.raccoon_thinking -> 152f / 139f
                        R.drawable.decor_pen_pencil -> 1.5f
                        else -> 144f / 99f
                    }
                    FitStudyArtwork(resource = artwork, width = width, aspect = ratio)
                }
            } else null,
            footer = {
                Column(
                    modifier = Modifier.fillMaxWidth().padding(
                        top = if (pinnedFeedback || imeOpen || confirmed != null && !narrow &&
                            task is QuestionTask.SingleChoice) Dimens.Space4 else 0.dp,
                        bottom = footerPadding,
                    ),
                    verticalArrangement = Arrangement.spacedBy(Dimens.Space8),
                ) {
                    if (pinnedFeedback) {
                        feedbackPanel(Modifier.heightIn(max = feedbackMax).verticalScroll(rememberScrollState()))
                    }
                    val label = when {
                        saving && confirmed != null -> R.string.learning_saving_result
                        saving && retrying -> R.string.learning_resaving_answer
                        saving -> R.string.learning_saving_answer
                        confirmed == null -> R.string.learning_check
                        state.number != state.total -> R.string.learning_next
                        else -> null
                    }
                    AppButton(text = label?.let { stringResource(it) } ?: finishLabel,
                        onClick = {
                            focus.clearFocus()
                            onAction(if (confirmed == null) AnswerAction.Confirm else AnswerAction.Next)
                        },
                        modifier = Modifier.fillMaxWidth(),
                        enabled = !saveError && (confirmed != null || state.canConfirm),
                        loading = saving)
                }
            },
        ) {
            val material = state.question.stimulus
            val combineMaterial = narrow && density.fontScale >= 1.3f && material.isNotBlank() &&
                (material.contains('|') || material.length > 180)
            TaskCard(label = stringResource(R.string.learning_task_condition), text = state.question.text,
                trainingMaterial = if (combineMaterial) material else null,
                compact = narrow)
            if (!combineMaterial && material.isNotBlank()) TrainingMaterial(material = material)
            Text(text = if (confirmed != null) stringResource(R.string.learning_checked_answers)
                else trainingInstruction(task, state.draft, state.selectedLeftId),
                style = EnotTypography.BodySmall, color = if (confirmed == null) Primary else TextSecondary)
            TrainingAnswerFields(state = state, onAction = onAction, enabled = !saving && !saveError, compact = compact)
            if (!pinnedFeedback && confirmed != null) feedbackPanel(Modifier.bringIntoViewRequester(feedback))
        }
    }
}

@Composable
private fun trainingInstruction(task: QuestionTask, draft: Answer?, selectedLeft: String?): String =
    when (task) {
        is QuestionTask.SingleChoice -> stringResource(R.string.learning_choose_one)
        is QuestionTask.TextInput -> stringResource(
            if (task.fields.size == 1) R.string.learning_type_answer else R.string.learning_complete_fields)
        is QuestionTask.Matching -> {
            val count = (draft as? Answer.Matching)?.pairs?.size ?: 0
            when {
                selectedLeft != null || count == 0 -> stringResource(R.string.learning_matching_instruction)
                count == task.left.size -> stringResource(R.string.learning_pairs_ready)
                else -> stringResource(R.string.learning_pairs_progress, count, task.left.size)
            }
        }
        is QuestionTask.Sequence -> if ((draft as? Answer.Sequence)?.orderIds.isNullOrEmpty()) {
            stringResource(R.string.learning_sequence_start)
        } else stringResource(R.string.learning_sequence_instruction)
    }
