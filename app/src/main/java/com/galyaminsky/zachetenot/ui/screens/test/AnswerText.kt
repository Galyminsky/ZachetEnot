package com.galyaminsky.zachetenot.ui.screens.test

import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource
import com.galyaminsky.zachetenot.R
import com.galyaminsky.zachetenot.domain.model.Answer
import com.galyaminsky.zachetenot.domain.model.QuestionTask
import com.galyaminsky.zachetenot.domain.model.correctAnswer

@Composable
internal fun answerText(task: QuestionTask, submitted: Answer? = null, numberedSequence: Boolean = false): String {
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
            val ordered = (answer as? Answer.Sequence)?.orderIds.orEmpty().mapNotNull(items::get)
            if (numberedSequence) {
                ordered.mapIndexed { index, text -> stringResource(R.string.learning_sequence_line, index + 1, text) }
                    .joinToString("\n")
            } else ordered.joinToString(stringResource(R.string.learning_sequence_separator))
        }
    }
}
