package com.galyaminsky.zachetenot.domain.model

sealed interface QuestionTask {
    data class SingleChoice(val options: List<Option>, val correctOptionId: String) : QuestionTask {
        init {
            require(options.size >= 2) { "A question must have at least two options" }
            require(options.map { it.id }.areUniqueIds()) { "Option IDs must be nonblank and unique" }
            require(options.any { it.id == correctOptionId }) { "Unknown correct option ID" }
        }
    }

    data class TextInput(val fields: List<TextField>) : QuestionTask {
        init {
            require(fields.isNotEmpty() && fields.map { it.id }.areUniqueIds()) {
                "Text input must contain fields with nonblank, unique IDs"
            }
        }
    }

    data class Matching(
        val left: List<Option>,
        val right: List<Option>,
        val pairs: List<MatchedPair>
    ) : QuestionTask {
        init {
            val leftIds = left.map { it.id }
            val rightIds = right.map { it.id }
            require(leftIds.isNotEmpty() && leftIds.areUniqueIds() && rightIds.areUniqueIds())
            require(pairs.size == leftIds.size && pairs.size == rightIds.size &&
                pairs.map { it.leftId }.toSet() == leftIds.toSet() &&
                pairs.map { it.rightId }.toSet() == rightIds.toSet()
            ) { "The key must match every left and right ID exactly once" }
        }
    }

    data class Sequence(val items: List<Option>, val orderIds: List<String>) : QuestionTask {
        init {
            val itemIds = items.map { it.id }
            require(itemIds.isNotEmpty() && itemIds.areUniqueIds())
            require(orderIds.size == itemIds.size && orderIds.toSet() == itemIds.toSet()) {
                "The key must contain every item ID exactly once"
            }
        }
    }
}

fun QuestionTask.correctAnswer(): Answer = when (this) {
    is QuestionTask.SingleChoice -> Answer.SingleChoice(correctOptionId)
    is QuestionTask.TextInput -> Answer.TextInput(fields.map { FieldAnswer(it.id, it.acceptedAnswers.first()) })
    is QuestionTask.Matching -> Answer.Matching(pairs)
    is QuestionTask.Sequence -> Answer.Sequence(orderIds)
}

fun QuestionTask.isComplete(answer: Answer?): Boolean = when (this) {
    is QuestionTask.SingleChoice -> answer is Answer.SingleChoice && options.any { it.id == answer.optionId }
    is QuestionTask.TextInput -> answer is Answer.TextInput && answer.fields.size == fields.size &&
        answer.fields.map { it.fieldId }.toSet() == fields.map { it.id }.toSet() &&
        answer.fields.all { it.value.trim(' ').isNotEmpty() }
    is QuestionTask.Matching -> answer is Answer.Matching && answer.pairs.size == left.size &&
        answer.pairs.map { it.leftId }.toSet() == left.map { it.id }.toSet() &&
        answer.pairs.map { it.rightId }.toSet() == right.map { it.id }.toSet()
    is QuestionTask.Sequence -> answer is Answer.Sequence && answer.orderIds.size == items.size &&
        answer.orderIds.toSet() == items.map { it.id }.toSet()
}

data class TextField(val id: String, val label: String, val acceptedAnswers: List<String>) {
    init {
        require(id.isNotBlank() && label.isNotBlank() && acceptedAnswers.isNotEmpty())
    }
}

data class MatchedPair(val leftId: String, val rightId: String)

private fun List<String>.areUniqueIds(): Boolean = none { it.isBlank() } && toSet().size == size
