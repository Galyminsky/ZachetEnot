package com.galyaminsky.zachetenot.domain.test

import com.galyaminsky.zachetenot.domain.model.Answer
import com.galyaminsky.zachetenot.domain.model.FieldAnswer
import com.galyaminsky.zachetenot.domain.model.Option
import com.galyaminsky.zachetenot.domain.model.Question
import com.galyaminsky.zachetenot.domain.model.QuestionTask
import com.galyaminsky.zachetenot.domain.model.TestConfig
import com.galyaminsky.zachetenot.domain.model.TextField
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertSame
import org.junit.Assert.assertThrows
import org.junit.Assert.assertTrue
import org.junit.Test

class TestSessionTest {
    @Test
    fun `session rejects duplicate question IDs`() {
        val question = question(1)

        assertThrows(IllegalArgumentException::class.java) { TestSession(listOf(question, question)) }
    }

    @Test
    fun `confirmation saves the exact answer points and explanation without advancing`() {
        val task = QuestionTask.TextInput(listOf(TextField("name", "Имя", listOf("Алёна"))))
        val firstQuestion = question(1).copy(task = task)
        val session = TestSession(listOf(firstQuestion, question(2)))
        val values = mutableListOf(FieldAnswer("name", " Алёна "))
        val confirmation = session.submitAnswer(Answer.TextInput(values))
        values[0] = FieldAnswer("name", "Изменено")

        assertEquals(Answer.TextInput(listOf(FieldAnswer("name", " Алёна "))), confirmation.answer)
        assertEquals(1, confirmation.points)
        assertEquals(firstQuestion.explanation, confirmation.explanation)
        assertEquals(firstQuestion.version, confirmation.questionVersion)
        assertEquals(0, session.currentIndex)
        assertSame(confirmation, session.currentConfirmation)

        session.moveToNext()

        assertEquals(1, session.currentIndex)
        assertNull(session.currentConfirmation)
    }

    @Test
    fun `unknown ID is confirmed as wrong and cannot be confirmed again`() {
        val session = TestSession(listOf(question(1)))
        val confirmation = session.submitAnswer(Answer.SingleChoice("unknown"))

        assertFalse(confirmation.isCorrect)
        assertEquals(0, confirmation.points)
        assertThrows(IllegalStateException::class.java) { session.submitAnswer(Answer.SingleChoice("correct")) }
    }

    @Test
    fun `advancing before confirmation or past the last question is rejected`() {
        val session = TestSession(listOf(question(1)))

        assertThrows(IllegalStateException::class.java) { session.moveToNext() }
        session.submitAnswer(Answer.SingleChoice("correct"))
        assertThrows(IllegalStateException::class.java) { session.moveToNext() }
    }

    @Test
    fun `finish distinguishes wrong and unconfirmed outcomes and is idempotent`() {
        val session = TestSession((1..3).map(::question))
        session.submitAnswer(Answer.SingleChoice("correct"))
        session.moveToNext()
        val wrong = session.submitAnswer(Answer.SingleChoice("wrong"))

        val result = session.finish()

        assertEquals(3, result.totalCount)
        assertEquals(1, result.correctCount)
        assertEquals(1, result.incorrectCount)
        assertEquals(1, result.unansweredCount)
        assertEquals(33, result.percent)
        assertEquals(mapOf("rule-2" to 1), result.mistakesByRule)
        assertSame(wrong, result.outcomes[1].confirmation)
        assertNull(result.outcomes[2].confirmation)
        assertSame(result, session.finish())
        assertTrue(session.isFinished)
        assertThrows(IllegalStateException::class.java) { session.moveToNext() }
        assertThrows(IllegalStateException::class.java) { session.submitAnswer(Answer.SingleChoice("correct")) }
    }

    @Test
    fun `legacy threshold still passes fourteen and fails thirteen out of fifteen`() {
        assertFalse(TestConfig.passesLegacyThreshold(completedLegacySession(13)))
        assertTrue(TestConfig.passesLegacyThreshold(completedLegacySession(14)))
        val perfect = completedLegacySession(15)
        assertEquals(100, perfect.percent)
        assertEquals(15, perfect.correctCount)
    }

    private fun completedLegacySession(correctCount: Int) =
        TestSession((1..15).map(::question)).let { session ->
            session.questions.indices.forEach { index ->
                session.submitAnswer(Answer.SingleChoice(if (index < correctCount) "correct" else "wrong"))
                if (!session.isLastQuestion) session.moveToNext()
            }
            session.finish()
        }

    private fun question(index: Int) = Question(
        id = "question-$index",
        topicId = "topic",
        ruleId = "rule-$index",
        text = "Вопрос $index?",
        task = QuestionTask.SingleChoice(listOf(Option("correct", "Да"), Option("wrong", "Нет")), "correct"),
        grade = 3,
        explanation = "Объяснение $index",
        version = "1"
    )
}
