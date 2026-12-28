package com.galyaminsky.zachetenot.domain.test

import com.galyaminsky.zachetenot.domain.model.Answer
import com.galyaminsky.zachetenot.domain.model.Direction
import com.galyaminsky.zachetenot.domain.model.Option
import com.galyaminsky.zachetenot.domain.model.Question
import com.galyaminsky.zachetenot.domain.model.QuestionTask
import com.galyaminsky.zachetenot.domain.model.TestConfig
import com.galyaminsky.zachetenot.domain.progress.AnswerTally
import com.galyaminsky.zachetenot.domain.progress.GradeProgress
import com.galyaminsky.zachetenot.domain.progress.revision
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import kotlin.random.Random

class TestEngineTest {
    @Test
    fun `learning sessions explicitly handle a bank of zero and use up to ten unique questions`() {
        val engine = TestEngine(Random(42))
        assertNull(engine.startSession(emptyList(), grade = 3, direction = Direction.WORD))
        mapOf(1 to 1, 9 to 9, 10 to 10, 11 to 10).forEach { (bankSize, expectedSize) ->
            val bank = (1..bankSize).map { question(it) }
            val session = requireNotNull(engine.startSession(bank + bank, grade = 3, direction = Direction.WORD))

            assertEquals(expectedSize, session.questions.size)
            assertEquals(expectedSize, session.questions.map { it.id }.toSet().size)
        }
    }

    @Test
    fun `selection filters by grade and direction and optionally by topic`() {
        val expected = question(1)
        val anotherTopic = question(2).copy(topicId = "another")
        val bank = listOf(expected, anotherTopic, question(3).copy(grade = 2),
            question(4).copy(direction = Direction.SPELLING))
        val engine = TestEngine(Random(42))

        val allTopics = requireNotNull(engine.startSession(bank, 3, Direction.WORD))
        assertEquals(setOf(expected.id, anotherTopic.id), allTopics.questions.map { it.id }.toSet())
        val oneTopic = requireNotNull(engine.startSession(bank, 3, Direction.WORD, topicId = expected.topicId))
        assertEquals(listOf(expected.id), oneTopic.questions.map { it.id })
        assertNull(engine.startSession(bank, 3, Direction.TEXT))
        assertNull(engine.startSession(bank, 3, Direction.WORD, topicId = "missing"))
    }

    @Test
    fun `the last wrong answer ranks before unseen and a corrected question returns to repetition`() {
        val unresolved = question(1, difficulty = 3)
        val unseen = question(2).copy(version = "current")
        val corrected = question(3)
        val repetition = question(4)
        val bank = listOf(repetition, unseen, corrected, unresolved)
        val history = GradeProgress(session = 2, answers = listOf(
            answerFor(unresolved, points = 0),
            answerFor(corrected, points = 1).copy(answered = 2, correct = 1, lastSession = 2),
            answerFor(repetition, points = 1),
            answerFor(unseen.copy(version = "old"), points = 0)
        ))

        val session = requireNotNull(TestEngine(Random(31)).startSession(
            bank, 3, Direction.WORD, topicId = "topic", progress = history
        ))

        assertEquals(listOf(unresolved.id, unseen.id, repetition.id, corrected.id), session.questions.map { it.id })
    }

    @Test
    fun `an eligible unseen question is included even when mistakes can fill the session`() {
        val mistakes = (1..11).map { question(it) }
        val unseen = question(12)
        val newOtherTopic = question(13).copy(topicId = "outside")
        val history = GradeProgress(session = 1, answers = mistakes.map { answerFor(it, points = 0) })
        val engine = TestEngine(Random(44))
        val session = requireNotNull(engine.startSession(mistakes + unseen + newOtherTopic,
            3, Direction.WORD, topicId = "topic", progress = history))

        assertEquals(TestConfig.MAX_SESSION_QUESTIONS, session.questions.size)
        assertEquals(unseen.id, session.questions.last().id)
        val mistakeIds = mistakes.map { it.id }.toSet()
        assertTrue(session.questions.dropLast(1).all { it.id in mistakeIds })
        val onlyMistakes = requireNotNull(engine.startSession(mistakes, 3, Direction.WORD, progress = history))
        assertEquals(TestConfig.MAX_SESSION_QUESTIONS, onlyMistakes.questions.size)
    }

    @Test
    fun `among new questions of equal difficulty the skill with a current error is preferred`() {
        val source = question(1).copy(topicId = "outside")
        val related = question(2).copy(skillId = source.skillId)
        val unrelated = question(3)
        val history = GradeProgress(session = 1, answers = listOf(answerFor(source, points = 0)))
        val session = requireNotNull(TestEngine(Random(4)).startSession(listOf(unrelated, source, related),
            3, Direction.WORD, topicId = "topic", progress = history))

        assertEquals(listOf(related.id, unrelated.id), session.questions.map { it.id })
    }

    @Test
    fun `difficulty starts at one and a supplied target is preferred without dropping fallback levels`() {
        val bank = (1..11).map { question(it, difficulty = when (it) {
            1 -> 1
            2 -> 2
            else -> 3
        }) }
        val firstSession = requireNotNull(TestEngine(Random(1)).startSession(bank, 3, Direction.WORD))
        val targeted = requireNotNull(TestEngine(Random(1)).startSession(bank, 3, Direction.WORD, targetDifficulty = 2))
        val noTargetMatches = requireNotNull(TestEngine(Random(1)).startSession(bank.drop(2), 3, Direction.WORD))

        assertEquals(1, firstSession.questions.first().difficulty)
        assertEquals(2, targeted.questions.first().difficulty)
        assertEquals(10, targeted.questions.size)
        assertEquals(9, noTargetMatches.questions.size)
        assertTrue(noTargetMatches.questions.all { it.difficulty == 3 })
    }

    @Test
    fun `same random seed produces the same selection and option order`() {
        val bank = (1..15).map { question(it) }
        val first = requireNotNull(TestEngine(Random(1234)).startSession(bank, 3, Direction.WORD))
        val second = requireNotNull(TestEngine(Random(1234)).startSession(bank, 3, Direction.WORD))

        assertEquals(first.questions, second.questions)
    }

    @Test
    fun `learning session preserves shuffled option sets and keys`() {
        val bank = (1..18).map { question(it) }
        val originals = bank.associateBy { it.id }
        val engine = TestEngine(Random(7))
        val session = requireNotNull(engine.startSession(bank + bank.take(10), 3, Direction.WORD))

        assertEquals(TestConfig.MAX_SESSION_QUESTIONS, session.questions.map { it.id }.toSet().size)
        session.questions.forEach { selected ->
            val original = originals.getValue(selected.id).task as QuestionTask.SingleChoice
            val task = selected.task as QuestionTask.SingleChoice
            assertEquals(original.options.toSet(), task.options.toSet())
            assertEquals(original.correctOptionId, task.correctOptionId)
            session.submitAnswer(Answer.SingleChoice(task.correctOptionId))
            if (!session.isLastQuestion) session.moveToNext()
        }
        assertEquals(100, session.finish().percent)
    }

    private fun answerFor(question: Question, points: Int) =
        AnswerTally(question.revision, Direction.WORD, answered = 1, correct = points, lastAnsweredAt = 1,
            lastSession = 1, lastAnswerCorrect = points == 1)

    private fun question(index: Int, difficulty: Int = 1) = Question(
        id = "question-$index",
        topicId = "topic",
        ruleId = "rule",
        text = "Вопрос $index?",
        task = QuestionTask.SingleChoice(listOf(Option("correct", "Да"), Option("wrong", "Нет")), "correct"),
        grade = 3,
        direction = Direction.WORD,
        difficulty = difficulty,
        skillId = "skill-$index"
    )
}
