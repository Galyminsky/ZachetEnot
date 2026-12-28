package com.galyaminsky.zachetenot.domain.test

import com.galyaminsky.zachetenot.domain.model.Answer
import com.galyaminsky.zachetenot.domain.model.ConfirmedAnswer
import com.galyaminsky.zachetenot.domain.model.Question
import com.galyaminsky.zachetenot.domain.model.QuestionOutcome
import com.galyaminsky.zachetenot.domain.model.TestResult

class TestSession(questions: List<Question>) {
    val questions = questions.toList()
    var currentIndex: Int = 0
        private set

    private val answers = mutableMapOf<String, ConfirmedAnswer>()
    private var completedResult: TestResult? = null

    val currentQuestion: Question
        get() = questions[currentIndex]

    val currentConfirmation: ConfirmedAnswer?
        get() = answers[currentQuestion.id]

    val isCurrentAnswered: Boolean
        get() = currentConfirmation != null

    val isLastQuestion: Boolean
        get() = currentIndex == questions.lastIndex

    val isFinished: Boolean
        get() = completedResult != null

    init {
        require(questions.isNotEmpty()) { "A test session must contain at least one question" }
        require(questions.map { it.id }.toSet().size == questions.size) {
            "Question IDs must be unique within a test session"
        }
    }

    fun submitAnswer(answer: Answer): ConfirmedAnswer {
        check(!isFinished) { "The test session is finished" }
        check(!isCurrentAnswered) { "The current question has already been answered" }

        val snapshot = when (answer) {
            is Answer.SingleChoice -> answer
            is Answer.TextInput -> answer.copy(fields = answer.fields.toList())
            is Answer.Matching -> answer.copy(pairs = answer.pairs.toList())
            is Answer.Sequence -> answer.copy(orderIds = answer.orderIds.toList())
        }
        val question = currentQuestion
        val confirmation = ConfirmedAnswer(
            questionId = question.id,
            questionVersion = question.version,
            grade = question.grade,
            skillId = question.skillId,
            answer = snapshot,
            points = AnswerEvaluator.score(question.task, snapshot),
            explanation = question.explanation
        )
        answers[question.id] = confirmation
        return confirmation
    }

    fun moveToNext() {
        check(!isFinished) { "The test session is finished" }
        check(isCurrentAnswered) { "The current question must be answered first" }
        check(!isLastQuestion) { "There is no next question" }
        currentIndex++
    }

    fun finish(): TestResult {
        completedResult?.let { return it }

        return TestResult(questions.map { question ->
            QuestionOutcome(question.id, question.ruleId, answers[question.id])
        }).also { completedResult = it }
    }
}
