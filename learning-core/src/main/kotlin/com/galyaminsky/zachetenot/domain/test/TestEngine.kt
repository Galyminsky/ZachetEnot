package com.galyaminsky.zachetenot.domain.test

import com.galyaminsky.zachetenot.domain.model.Direction
import com.galyaminsky.zachetenot.domain.model.Question
import com.galyaminsky.zachetenot.domain.model.QuestionTask
import com.galyaminsky.zachetenot.domain.model.TestConfig
import com.galyaminsky.zachetenot.domain.progress.GradeProgress
import com.galyaminsky.zachetenot.domain.progress.revision
import kotlin.random.Random

class TestEngine(private val random: Random = Random.Default) {
    /** Returns null when there are no eligible questions. Difficulty breaks ties within each history priority. */
    fun startSession(
        bank: List<Question>,
        grade: Int,
        direction: Direction,
        topicId: String? = null,
        progress: GradeProgress = GradeProgress(),
        targetDifficulty: Int = TestConfig.INITIAL_DIFFICULTY
    ): TestSession? {
        require(grade in 1..4) { "Grade must be between 1 and 4" }
        require(targetDifficulty in TestConfig.DIFFICULTY_LEVELS) { "Invalid target difficulty" }

        val classBank = bank.filter { it.grade == grade }
        val eligible = classBank.filter { question ->
            question.direction == direction &&
                (topicId == null || question.topicId == topicId)
        }.distinctBy { it.id }
        if (eligible.isEmpty()) return null

        val history = progress.answers.associateBy { it.revision }
        val mistakenSkills = classBank.mapNotNull { question ->
            val tally = history[question.revision]
            question.skillId?.takeIf { tally != null && tally.correct < tally.answered }
        }.toSet()
        val selected = eligible.shuffled(random)
            .sortedWith(compareBy<Question> { question ->
                when {
                    question.skillId != null && question.skillId in mistakenSkills -> 0
                    question.revision !in history -> 1
                    else -> 2
                }
            }.thenBy { it.difficulty != targetDifficulty }
                .thenBy { history[it.revision]?.answered ?: 0 })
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
