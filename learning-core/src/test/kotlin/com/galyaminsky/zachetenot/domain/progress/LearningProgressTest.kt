package com.galyaminsky.zachetenot.domain.progress

import com.galyaminsky.zachetenot.domain.model.Answer
import com.galyaminsky.zachetenot.domain.model.ConfirmedAnswer
import com.galyaminsky.zachetenot.domain.model.Direction
import com.galyaminsky.zachetenot.domain.model.Option
import com.galyaminsky.zachetenot.domain.model.Question
import com.galyaminsky.zachetenot.domain.model.QuestionTask
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertSame
import org.junit.Assert.assertTrue
import org.junit.Test

class LearningProgressTest {
    @Test
    fun totalsAccuracyAndCoverageAreComputedFromSeparateCounts() {
        val a = question("a", "1")
        val b = question("b", "1", Direction.TEXT)
        val otherClass = question("foreign", "1").copy(grade = 2)
        val first = GradeProgress().beginSession()
        val oneAnswer = first.record(first.session, answer(a, 0), Direction.WORD, 100)
        assertTrue(oneAnswer.answers.single().hasUnresolvedError)
        val retry = oneAnswer.record(first.session, answer(a, 1), Direction.WORD, 101)
        assertSame(oneAnswer, retry)

        val next = oneAnswer.beginSession()
        val complete = next.record(next.session, answer(a, 1), Direction.WORD, 200)
            .record(next.session, answer(b, 1), Direction.TEXT, 201)
            .finish(next.session, LastResult(2, 2))
        val metrics = complete.metrics(1, listOf(a, b, otherClass))

        val corrected = complete.answers.single { it.revision == a.revision }
        assertFalse(corrected.hasUnresolvedError)
        assertEquals(true, corrected.lastAnswerCorrect)
        assertEquals(AnswerMetrics(3, 2, Coverage(2, 2)), metrics.overall)
        assertEquals(66, metrics.overall.accuracy)
        assertEquals(AnswerMetrics(2, 1, Coverage(1, 1)), metrics.directions[Direction.WORD])
        assertEquals(AnswerMetrics(1, 1, Coverage(1, 1)), metrics.directions[Direction.TEXT])
        assertEquals(LastResult(2, 2), metrics.lastResult)
        assertEquals(201L, complete.answers.maxOf { it.lastAnsweredAt })
        assertNull(complete.metrics(1, null).overall.coverage)
    }

    @Test
    fun aLegacyMixedTallyDoesNotGuessWhichAnswerWasLast() {
        val legacy = AnswerTally(QuestionRevision("a", "1"), Direction.WORD, 2, 1, 100, 2)
        assertFalse(legacy.hasUnresolvedError)
        assertTrue(legacy.copy(correct = 0).hasUnresolvedError)
        assertTrue(legacy.copy(lastAnswerCorrect = false).hasUnresolvedError)
    }

    @Test
    fun aNewRevisionIsUnseenAndResetPreventsStaleWrites() {
        val old = question("a", "1")
        val revised = question("a", "2")
        val first = GradeProgress().beginSession()
        val answered = first.record(first.session, answer(old, 1), Direction.WORD, 100)
        assertEquals(Coverage(0, 1), answered.metrics(1, listOf(revised)).overall.coverage)
        assertEquals(1, answered.metrics(1, listOf(revised)).overall.answered)
        val next = answered.beginSession()
        val updated = next.record(next.session, answer(revised, 0), Direction.WORD, 200)
        assertEquals(2, updated.answers.size)
        assertEquals(Coverage(1, 1), updated.metrics(1, listOf(revised)).overall.coverage)

        val reset = updated.reset()
        assertTrue(reset.answers.isEmpty())
        assertNull(reset.lastResult)
        assertSame(reset, reset.record(next.session, answer(revised, 1), Direction.WORD, 300))
        assertSame(reset, reset.finish(next.session, LastResult(1, 1)))
    }

    private fun question(id: String, version: String, direction: Direction = Direction.WORD) =
        Question(id, "topic", "rule", "Question",
            QuestionTask.SingleChoice(listOf(Option("a", "A"), Option("b", "B")), "a"),
            grade = 1, direction = direction, version = version)

    private fun answer(question: Question, points: Int) = ConfirmedAnswer(
        question.id, question.version, question.grade, null, Answer.SingleChoice("a"), points, ""
    )
}
