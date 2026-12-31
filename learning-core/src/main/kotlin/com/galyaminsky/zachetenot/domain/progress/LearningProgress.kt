package com.galyaminsky.zachetenot.domain.progress

import com.galyaminsky.zachetenot.domain.model.ConfirmedAnswer
import com.galyaminsky.zachetenot.domain.model.Direction
import com.galyaminsky.zachetenot.domain.model.Question

data class QuestionRevision(val id: String, val version: String?) {
    init { require(id.isNotBlank() && (version == null || version.isNotBlank())) }
}
val Question.revision: QuestionRevision get() = QuestionRevision(id, version)

data class AnswerTally(
    val revision: QuestionRevision,
    val direction: Direction,
    val answered: Int,
    val correct: Int,
    val lastAnsweredAt: Long,
    val lastSession: Long,
    val lastAnswerCorrect: Boolean? = null,
) {
    init {
        require(answered > 0 && correct in 0..answered && lastAnsweredAt >= 0 && lastSession > 0)
    }

    // In legacy tallies with mixed results the most recent outcome is unknown.
    val hasUnresolvedError: Boolean get() = lastAnswerCorrect?.let { !it } ?: (correct == 0)
}

data class LastResult(val correct: Int, val total: Int) {
    init { require(total > 0 && correct in 0..total) }
}

data class GradeProgress(
    val session: Long = 0,
    val answers: List<AnswerTally> = emptyList(),
    val lastResult: LastResult? = null
) {
    init {
        require(session >= 0 && answers.all { it.lastSession <= session })
        require(answers.map { it.revision }.toSet().size == answers.size)
    }

    fun beginSession(): GradeProgress = copy(session = session + 1)
    fun reset(): GradeProgress = GradeProgress(session = session + 1)

    fun record(sessionNumber: Long, answer: ConfirmedAnswer, direction: Direction, timestamp: Long): GradeProgress {
        if (sessionNumber != session || sessionNumber <= 0) return this
        val revision = QuestionRevision(answer.questionId, answer.questionVersion)
        val previous = answers.firstOrNull { it.revision == revision }
        if (previous?.lastSession == sessionNumber) return this

        val updated = AnswerTally(
            revision, direction, (previous?.answered ?: 0) + 1, (previous?.correct ?: 0) + answer.points,
            timestamp, sessionNumber, answer.isCorrect
        )
        return copy(answers = answers.filterNot { it.revision == revision } + updated)
    }

    fun finish(sessionNumber: Long, result: LastResult): GradeProgress =
        if (sessionNumber == session && sessionNumber > 0) copy(lastResult = result) else this

    fun metrics(grade: Int, bank: List<Question>?): ProgressMetrics {
        val available = bank?.filter { it.grade == grade }
        val completed = answers.map { it.revision }.toSet()
        fun metric(tallies: List<AnswerTally>, questions: List<Question>?): AnswerMetrics {
            val coverage = questions?.map { it.revision }?.toSet()?.let { revisions ->
                Coverage(revisions.count { it in completed }, revisions.size)
            }
            return AnswerMetrics(tallies.sumOf { it.answered }, tallies.sumOf { it.correct }, coverage)
        }
        return ProgressMetrics(
            overall = metric(answers, available),
            directions = Direction.entries.associateWith { direction ->
                metric(answers.filter { it.direction == direction }, available?.filter { it.direction == direction })
            },
            lastResult = lastResult
        )
    }
}

data class Coverage(val answered: Int, val available: Int)

data class AnswerMetrics(val answered: Int, val correct: Int, val coverage: Coverage?) {
    val accuracy: Int? get() = if (answered > 0) (correct * 100L / answered).toInt() else null
}

data class ProgressMetrics(
    val overall: AnswerMetrics,
    val directions: Map<Direction, AnswerMetrics>,
    val lastResult: LastResult?
)

interface ProgressRepository {
    suspend fun selectedGrade(): Int?
    suspend fun read(grade: Int): GradeProgress
    suspend fun selectGrade(grade: Int): GradeProgress
    suspend fun beginSession(grade: Int): GradeProgress
    suspend fun record(grade: Int, session: Long, answer: ConfirmedAnswer, direction: Direction, timestamp: Long): GradeProgress
    suspend fun finish(grade: Int, session: Long, result: LastResult): GradeProgress
    suspend fun reset(grade: Int): GradeProgress
}
