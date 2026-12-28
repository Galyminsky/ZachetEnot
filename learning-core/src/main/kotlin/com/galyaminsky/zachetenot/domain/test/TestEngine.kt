package com.galyaminsky.zachetenot.domain.test

import com.galyaminsky.zachetenot.domain.model.ConfirmedAnswer
import com.galyaminsky.zachetenot.domain.model.Direction
import com.galyaminsky.zachetenot.domain.model.Question
import com.galyaminsky.zachetenot.domain.model.QuestionTask
import com.galyaminsky.zachetenot.domain.model.TestConfig
import kotlin.random.Random

class TestEngine(private val random: Random = Random.Default) {
    /** Retains the existing selection rules for the Android test route. */
    fun startLegacySession(bank: List<Question>): TestSession {
        val uniqueQuestions = bank.distinctBy { it.id }
        require(uniqueQuestions.size >= TestConfig.LEGACY_QUESTIONS_PER_TEST) {
            "The legacy test requires ${TestConfig.LEGACY_QUESTIONS_PER_TEST} unique questions"
        }

        return sessionWithShuffledOptions(
            uniqueQuestions.shuffled(random).take(TestConfig.LEGACY_QUESTIONS_PER_TEST)
        )
    }

    /** Returns null when there are no eligible questions. Difficulty breaks ties within each history priority. */
    fun startSession(
        bank: List<Question>,
        grade: Int,
        direction: Direction,
        topicId: String? = null,
        previousAnswers: List<ConfirmedAnswer> = emptyList(),
        targetDifficulty: Int = TestConfig.INITIAL_DIFFICULTY
    ): TestSession? {
        require(grade in 1..4) { "Grade must be between 1 and 4" }
        require(targetDifficulty in TestConfig.DIFFICULTY_LEVELS) { "Invalid target difficulty" }

        val eligible = bank.filter { question ->
            question.grade == grade && question.direction == direction &&
                (topicId == null || question.topicId == topicId)
        }.distinctBy { it.id }
        if (eligible.isEmpty()) return null

        val history = previousAnswers.filter { it.grade == grade }
        val seenIds = history.map { it.questionId }.toSet()
        val mistakenSkills = history.filterNot { it.isCorrect }.mapNotNull { it.skillId }.toSet()
        val selected = eligible.shuffled(random)
            .sortedWith(compareBy<Question> { question ->
                when {
                    question.skillId != null && question.skillId in mistakenSkills -> 0
                    question.id !in seenIds -> 1
                    else -> 2
                }
            }.thenBy { it.difficulty != targetDifficulty })
            .take(TestConfig.MAX_SESSION_QUESTIONS)

        return sessionWithShuffledOptions(selected)
    }

    private fun sessionWithShuffledOptions(questions: List<Question>): TestSession =
        TestSession(questions.map { question ->
            val task = question.task
            if (task is QuestionTask.SingleChoice) {
                question.copy(task = task.copy(options = task.options.shuffled(random)))
            } else {
                question
            }
        })
}
