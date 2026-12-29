package com.galyaminsky.zachetenot.domain.test

import com.galyaminsky.zachetenot.domain.model.Direction
import com.galyaminsky.zachetenot.domain.model.Question
import com.galyaminsky.zachetenot.domain.model.QuestionTask
import com.galyaminsky.zachetenot.domain.model.TestConfig
import com.galyaminsky.zachetenot.domain.progress.GradeProgress
import com.galyaminsky.zachetenot.domain.progress.revision
import kotlin.random.Random

class TestEngine(private val random: Random = Random.Default) {
    /** Returns null unless a full session can be formed. Difficulty breaks ties within each history priority. */
    fun startSession(
        bank: List<Question>,
        grade: Int,
        direction: Direction,
        topicId: String? = null,
        progress: GradeProgress = GradeProgress(),
        targetDifficulty: Int = TestConfig.INITIAL_DIFFICULTY,
        questionIds: Set<String>? = null,
    ): TestSession? {
        require(grade in 1..4) { "Grade must be between 1 and 4" }
        require(targetDifficulty in TestConfig.DIFFICULTY_LEVELS) { "Invalid target difficulty" }

        val classBank = bank.filter { it.grade == grade }
        val eligible = classBank.filter { question ->
            question.direction == direction &&
                (topicId == null || question.topicId == topicId) &&
                (questionIds == null || question.id in questionIds)
        }.distinctBy { it.id }
        if (eligible.size < TestConfig.MAX_SESSION_QUESTIONS) return null

        val history = progress.answers.associateBy { it.revision }
        val mistakenSkills = classBank.mapNotNull { question ->
            val tally = history[question.revision]
            question.skillId?.takeIf { tally?.hasUnresolvedError == true }
        }.toSet()
        val ranked = eligible.shuffled(random)
            .sortedWith(compareBy<Question> { question ->
                val tally = history[question.revision]
                when {
                    tally?.hasUnresolvedError == true -> 0
                    tally == null -> 1
                    else -> 2
                }
            }.thenBy { it.difficulty != targetDifficulty }
                .thenBy { it.revision in history || it.skillId == null || it.skillId !in mistakenSkills }
                .thenBy { history[it.revision]?.answered ?: 0 })
        val preferred = ranked.take(TestConfig.MAX_SESSION_QUESTIONS)
        val unseen = ranked.firstOrNull { it.revision !in history }
        // Keep one new question when current errors would occupy the entire session.
        val selected = if (unseen != null && preferred.all { history[it.revision]?.hasUnresolvedError == true }) {
            preferred.dropLast(1) + unseen
        } else preferred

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
