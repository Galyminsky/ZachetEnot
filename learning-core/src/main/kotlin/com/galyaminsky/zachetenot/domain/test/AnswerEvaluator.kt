package com.galyaminsky.zachetenot.domain.test

import com.galyaminsky.zachetenot.domain.model.Answer
import com.galyaminsky.zachetenot.domain.model.QuestionTask
import com.galyaminsky.zachetenot.domain.model.TextField
import java.text.Normalizer

object AnswerEvaluator {
    fun score(task: QuestionTask, answer: Answer): Int {
        val correct = when (task) {
            is QuestionTask.SingleChoice ->
                answer is Answer.SingleChoice && answer.optionId == task.correctOptionId
            is QuestionTask.TextInput ->
                answer is Answer.TextInput && matchesFields(task, answer)
            is QuestionTask.Matching ->
                answer is Answer.Matching && answer.pairs.size == task.pairs.size &&
                    answer.pairs.toSet() == task.pairs.toSet()
            is QuestionTask.Sequence ->
                answer is Answer.Sequence && answer.orderIds == task.orderIds
        }
        return if (correct) 1 else 0
    }

    fun partCorrectness(task: QuestionTask, answer: Answer): List<Boolean> = when (task) {
        is QuestionTask.SingleChoice -> listOf(score(task, answer) == 1)
        is QuestionTask.TextInput -> {
            val values = (answer as? Answer.TextInput)?.fields.orEmpty().associate { it.fieldId to it.value }
            task.fields.map { field -> values[field.id]?.let { matchesField(field, it) } ?: false }
        }
        is QuestionTask.Matching -> {
            val selected = (answer as? Answer.Matching)?.pairs.orEmpty().associate { it.leftId to it.rightId }
            val expected = task.pairs.associate { it.leftId to it.rightId }
            task.left.map { selected[it.id] == expected.getValue(it.id) }
        }
        is QuestionTask.Sequence -> {
            val order = (answer as? Answer.Sequence)?.orderIds.orEmpty()
            task.orderIds.mapIndexed { index, id -> order.getOrNull(index) == id }
        }
    }

    private fun matchesFields(task: QuestionTask.TextInput, answer: Answer.TextInput): Boolean {
        if (answer.fields.size != task.fields.size) return false

        val valuesById = answer.fields.associate { it.fieldId to it.value }
        if (valuesById.size != answer.fields.size) return false

        return task.fields.all { field ->
            val value = valuesById[field.id] ?: return@all false
            matchesField(field, value)
        }
    }

    private fun matchesField(field: TextField, value: String): Boolean {
        val normalizedValue = Normalizer.normalize(value.trim(' '), Normalizer.Form.NFC)
        return field.acceptedAnswers.any { expected ->
            normalizedValue == Normalizer.normalize(expected, Normalizer.Form.NFC)
        }
    }
}
