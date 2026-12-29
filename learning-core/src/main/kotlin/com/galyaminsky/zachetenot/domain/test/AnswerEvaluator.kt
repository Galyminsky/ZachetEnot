package com.galyaminsky.zachetenot.domain.test

import com.galyaminsky.zachetenot.domain.model.Answer
import com.galyaminsky.zachetenot.domain.model.QuestionTask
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

    private fun matchesFields(task: QuestionTask.TextInput, answer: Answer.TextInput): Boolean {
        if (answer.fields.size != task.fields.size) return false

        val valuesById = answer.fields.associate { it.fieldId to it.value }
        if (valuesById.size != answer.fields.size) return false

        return task.fields.all { field ->
            val value = valuesById[field.id] ?: return@all false
            val normalizedValue = Normalizer.normalize(value.trim(' '), Normalizer.Form.NFC)
            field.acceptedAnswers.any { expected ->
                normalizedValue == Normalizer.normalize(expected, Normalizer.Form.NFC)
            }
        }
    }
}
