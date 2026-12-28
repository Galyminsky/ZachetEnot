package com.galyaminsky.zachetenot.domain.test

import com.galyaminsky.zachetenot.domain.model.Answer
import com.galyaminsky.zachetenot.domain.model.FieldAnswer
import com.galyaminsky.zachetenot.domain.model.MatchedPair
import com.galyaminsky.zachetenot.domain.model.Option
import com.galyaminsky.zachetenot.domain.model.QuestionTask
import com.galyaminsky.zachetenot.domain.model.TextField
import org.junit.Assert.assertEquals
import org.junit.Assert.assertThrows
import org.junit.Test

class AnswerEvaluatorTest {
    private val left = listOf(Option("l1", "Левый 1"), Option("l2", "Левый 2"))
    private val right = listOf(Option("r1", "Правый 1"), Option("r2", "Правый 2"))
    private val pairs = listOf(MatchedPair("l1", "r2"), MatchedPair("l2", "r1"))

    @Test
    fun `single choice compares exact IDs and rejects different formats`() {
        val task = QuestionTask.SingleChoice(left, "l1")

        assertEquals(1, AnswerEvaluator.score(task, Answer.SingleChoice("l1")))
        assertIncorrect(task,
            Answer.SingleChoice("l2"), Answer.SingleChoice("L1"), Answer.SingleChoice(""),
            Answer.SingleChoice("unknown"), Answer.Sequence(listOf("l1"))
        )
    }

    @Test
    fun `compound input requires every unique field and accepts listed alternatives`() {
        val task = QuestionTask.TextInput(listOf(
            TextField("letters", "Буквы", listOf("4", "четыре")),
            TextField("sounds", "Звуки", listOf("5"))
        ))
        val letters = FieldAnswer("letters", "  четыре ")
        val sounds = FieldAnswer("sounds", "5")

        assertEquals(1, AnswerEvaluator.score(task, Answer.TextInput(listOf(sounds, letters))))
        assertIncorrect(task,
            Answer.TextInput(listOf(letters)),
            Answer.TextInput(listOf(letters, letters)),
            Answer.TextInput(listOf(letters, sounds, sounds)),
            Answer.TextInput(listOf(letters, FieldAnswer("unknown", "5"))),
            Answer.TextInput(listOf(letters, sounds.copy(value = "4")))
        )
    }

    @Test
    fun `text input trims only edge U plus 0020 and preserves exact symbols`() {
        val expected = "Ё\u0301ж  идёт!"
        val task = QuestionTask.TextInput(listOf(TextField("field", "Ответ", listOf(expected))))

        assertEquals(1, AnswerEvaluator.score(task, Answer.TextInput(listOf(FieldAnswer("field", "  $expected ")))))
        listOf(
            "Е\u0301ж  идёт!", "Е\u0308\u0301ж  идёт!", "ё\u0301ж  идёт!", "Ёж  идёт!",
            "Ё\u0301ж идёт!", "Ё\u0301ж  идёт", "\t$expected", "$expected\n", "\u00A0$expected"
        ).forEach { value ->
            assertIncorrect(task, Answer.TextInput(listOf(FieldAnswer("field", value))))
        }
    }

    @Test
    fun `matching requires a complete bijection regardless of pair list order`() {
        val task = QuestionTask.Matching(left, right, pairs)

        assertEquals(1, AnswerEvaluator.score(task, Answer.Matching(pairs.reversed())))
        assertIncorrect(task,
            Answer.Matching(pairs.take(1)),
            Answer.Matching(pairs + pairs.first()),
            Answer.Matching(listOf(pairs.first(), pairs.first())),
            Answer.Matching(listOf(pairs.first(), MatchedPair("l2", "r2"))),
            Answer.Matching(listOf(pairs.first(), MatchedPair("unknown", "r1"))),
            Answer.Matching(listOf(pairs.first(), MatchedPair("l2", "unknown"))),
            Answer.Matching(listOf(MatchedPair("l1", "r1"), MatchedPair("l2", "r2")))
        )
    }

    @Test
    fun `sequence requires all IDs in the exact order`() {
        val order = listOf("l2", "l1")
        val task = QuestionTask.Sequence(left, order)

        assertEquals(1, AnswerEvaluator.score(task, Answer.Sequence(order)))
        assertIncorrect(task,
            Answer.Sequence(order.reversed()),
            Answer.Sequence(order.take(1)),
            Answer.Sequence(order + "l1"),
            Answer.Sequence(listOf("l2", "l2")),
            Answer.Sequence(listOf("l2", "unknown"))
        )
    }

    @Test
    fun `invalid format keys cannot become questions`() {
        val field = TextField("field", "Ответ", listOf("Да"))
        assertThrows(IllegalArgumentException::class.java) { QuestionTask.TextInput(listOf(field, field)) }
        assertThrows(IllegalArgumentException::class.java) { TextField("field", "Ответ", emptyList()) }
        assertThrows(IllegalArgumentException::class.java) { QuestionTask.Matching(left, right, pairs.take(1)) }
        assertThrows(IllegalArgumentException::class.java) {
            QuestionTask.Matching(left, right, listOf(pairs.first(), MatchedPair("l2", "r2")))
        }
        assertThrows(IllegalArgumentException::class.java) { QuestionTask.Sequence(left, listOf("l1", "unknown")) }
        assertThrows(IllegalArgumentException::class.java) { QuestionTask.Sequence(left, listOf("l1", "l1")) }
    }

    private fun assertIncorrect(task: QuestionTask, vararg answers: Answer) {
        answers.forEach { answer -> assertEquals(answer.toString(), 0, AnswerEvaluator.score(task, answer)) }
    }
}
