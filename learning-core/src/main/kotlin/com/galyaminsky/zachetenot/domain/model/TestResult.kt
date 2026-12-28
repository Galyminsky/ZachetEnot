package com.galyaminsky.zachetenot.domain.model

data class ConfirmedAnswer(
    val questionId: String,
    val questionVersion: String?,
    val grade: Int,
    val skillId: String?,
    val answer: Answer,
    val points: Int,
    val explanation: String
) {
    init {
        require(points in 0..1)
    }

    val isCorrect: Boolean
        get() = points == 1
}

data class QuestionOutcome(
    val questionId: String,
    val ruleId: String,
    val confirmation: ConfirmedAnswer?
)

data class TestResult(val outcomes: List<QuestionOutcome>) {
    init {
        require(outcomes.isNotEmpty()) { "A result must contain at least one question" }
    }

    val totalCount: Int
        get() = outcomes.size

    val correctCount: Int
        get() = outcomes.count { it.confirmation?.isCorrect == true }

    val incorrectCount: Int
        get() = outcomes.count { it.confirmation?.isCorrect == false }

    val unansweredCount: Int
        get() = outcomes.count { it.confirmation == null }

    val percent: Int
        get() = correctCount * 100 / totalCount

    val mistakesByRule: Map<String, Int>
        get() = outcomes.filter { it.confirmation?.isCorrect == false }
            .groupingBy { it.ruleId }
            .eachCount()
}
