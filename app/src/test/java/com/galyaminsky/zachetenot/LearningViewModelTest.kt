package com.galyaminsky.zachetenot

import com.galyaminsky.zachetenot.domain.content.ContentRepository
import com.galyaminsky.zachetenot.domain.model.ContentBundle
import com.galyaminsky.zachetenot.domain.model.ConfirmedAnswer
import com.galyaminsky.zachetenot.domain.model.Direction
import com.galyaminsky.zachetenot.domain.model.MatchedPair
import com.galyaminsky.zachetenot.domain.model.Option
import com.galyaminsky.zachetenot.domain.model.Question
import com.galyaminsky.zachetenot.domain.model.QuestionTask
import com.galyaminsky.zachetenot.domain.model.Rule
import com.galyaminsky.zachetenot.domain.model.TextField
import com.galyaminsky.zachetenot.domain.model.Topic
import com.galyaminsky.zachetenot.domain.progress.GradeProgress
import com.galyaminsky.zachetenot.domain.progress.LastResult
import com.galyaminsky.zachetenot.domain.progress.ProgressRepository
import java.io.FileNotFoundException
import java.io.IOException
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class LearningViewModelTest {
    @Test
    fun gradeSelectionLoadsCatalogAndDistinguishesLoadingEmptyUnavailableAndError() = withMain {
        val loaded = CompletableDeferred<ContentBundle>()
        val requested = mutableListOf<Int>()
        val viewModel = model { grade ->
            requested += grade
            when (grade) {
                1 -> loaded.await()
                2 -> ContentBundle(emptyList(), emptyList(), emptyList())
                3 -> throw FileNotFoundException("RU03")
                else -> throw IllegalArgumentException("Invalid package")
            }
        }

        viewModel.onEvent(LearningEvent.SelectGrade(1))
        runCurrent()
        assertEquals(Route.HOME, viewModel.state.value.route)
        assertEquals(ContentStatus.LOADING, viewModel.state.value.contentStatus)
        loaded.complete(bundle(1))
        runCurrent()
        assertEquals(ContentStatus.READY, viewModel.state.value.contentStatus)

        listOf(ContentStatus.EMPTY, ContentStatus.UNAVAILABLE, ContentStatus.ERROR).forEachIndexed { index, status ->
            viewModel.onEvent(LearningEvent.OpenTab(Route.SETTINGS))
            viewModel.onEvent(LearningEvent.ChangeGrade)
            viewModel.onEvent(LearningEvent.SelectGrade(index + 2))
            runCurrent()
            assertEquals(status, viewModel.state.value.contentStatus)
            assertTrue(viewModel.state.value.directions.isEmpty())
        }
        assertEquals(listOf(1, 2, 3, 4), requested)
    }

    @Test
    fun fourFormatsReachResultAndReviewWithStableConfirmationAndRealScore() = withMain {
        val viewModel = enterDirection()
        viewModel.onEvent(LearningEvent.Prepare())
        assertEquals(4, viewModel.state.value.preparedCount)
        assertEquals(Route.PREP, viewModel.state.value.route)
        viewModel.onEvent(LearningEvent.Start)
        runCurrent()
        val ids = mutableSetOf<String>()

        repeat(4) {
            val question = requireNotNull(viewModel.state.value.current).question
            assertTrue(ids.add(question.id))
            viewModel.answer(AnswerAction.Confirm)
            assertNull(viewModel.state.value.current?.confirmation)

            when (question.task) {
                is QuestionTask.SingleChoice -> viewModel.answer(AnswerAction.Choose("a"))
                is QuestionTask.TextInput -> {
                    viewModel.answer(AnswerAction.Input("f1", "Ё"))
                    assertFalse(requireNotNull(viewModel.state.value.current).canConfirm)
                    viewModel.answer(AnswerAction.Input("f2", "-"))
                }
                is QuestionTask.Matching -> {
                    viewModel.answer(AnswerAction.Left("l1"))
                    viewModel.answer(AnswerAction.Right("r1"))
                    viewModel.answer(AnswerAction.Left("l2"))
                    viewModel.answer(AnswerAction.Right("r2"))
                }
                is QuestionTask.Sequence -> {
                    viewModel.answer(AnswerAction.SequenceItem("b"))
                    viewModel.answer(AnswerAction.SequenceItem("a"))
                }
            }
            viewModel.answer(AnswerAction.Confirm)
            viewModel.answer(AnswerAction.Confirm)
            viewModel.answer(AnswerAction.Next)
            assertNull(viewModel.state.value.current?.confirmation)
            runCurrent()
            val confirmation = requireNotNull(viewModel.state.value.current?.confirmation)
            assertEquals(question.explanation, confirmation.explanation)
            assertEquals(question.id, viewModel.state.value.current?.question?.id)
            viewModel.answer(AnswerAction.Choose("b"))
            viewModel.answer(AnswerAction.Confirm)
            assertEquals(confirmation, viewModel.state.value.current?.confirmation)
            viewModel.answer(AnswerAction.Next)
            runCurrent()
        }

        assertEquals(Route.RESULT, viewModel.state.value.route)
        val result = requireNotNull(viewModel.state.value.summary).result
        assertEquals(3, result.correctCount)
        assertEquals(1, result.incorrectCount)
        assertEquals(4, viewModel.state.value.progress?.overall?.answered)
        assertEquals(LastResult(3, 4), viewModel.state.value.progress?.lastResult)
        viewModel.onEvent(LearningEvent.Review)
        assertEquals(Route.REVIEW, viewModel.state.value.route)
        viewModel.onEvent(LearningEvent.Back)
        assertEquals(Route.RESULT, viewModel.state.value.route)
        viewModel.onEvent(LearningEvent.Retry)
        assertEquals(Route.PREP, viewModel.state.value.route)
        assertNotNull(viewModel.state.value.summary)
    }

    @Test
    fun optionalTopicFiltersPreparationAndBackCanCancelOrConfirmExit() = withMain {
        val viewModel = enterDirection()
        viewModel.onEvent(LearningEvent.Prepare("missing"))
        assertEquals(Route.DIRECTIONS, viewModel.state.value.route)
        viewModel.onEvent(LearningEvent.Prepare("single"))
        assertEquals(1, viewModel.state.value.preparedCount)
        viewModel.onEvent(LearningEvent.Start)
        runCurrent()
        assertEquals("single", viewModel.state.value.current?.question?.topicId)
        viewModel.answer(AnswerAction.Choose("b"))
        val draft = viewModel.state.value.current?.draft

        viewModel.onEvent(LearningEvent.Back)
        assertTrue(viewModel.state.value.confirmExit)
        viewModel.answer(AnswerAction.Confirm)
        assertNull(viewModel.state.value.current?.confirmation)
        viewModel.onEvent(LearningEvent.KeepLearning)
        assertEquals(draft, viewModel.state.value.current?.draft)
        viewModel.onEvent(LearningEvent.Back)
        viewModel.onEvent(LearningEvent.LeaveSession)
        assertEquals(Route.DIRECTIONS, viewModel.state.value.route)
        assertFalse(viewModel.state.value.confirmExit)
        assertNull(viewModel.state.value.current)
        assertNull(viewModel.state.value.summary)
    }

    @Test
    fun aFailedWriteCanRetryAndTheConfirmedAnswerSurvivesLeaving() = withMain {
        val progress = MemoryProgress()
        val viewModel = enterDirection(progress)
        viewModel.onEvent(LearningEvent.Prepare("single"))
        viewModel.onEvent(LearningEvent.Start)
        runCurrent()
        progress.failNextWrite = true
        viewModel.answer(AnswerAction.Choose("b"))
        viewModel.answer(AnswerAction.Confirm)
        runCurrent()
        assertTrue(viewModel.state.value.storageError)
        assertNull(viewModel.state.value.current?.confirmation)
        viewModel.onEvent(LearningEvent.Back)
        assertFalse(viewModel.state.value.confirmExit)
        viewModel.onEvent(LearningEvent.RetryStorage)
        runCurrent()
        assertFalse(viewModel.state.value.storageError)
        assertNotNull(viewModel.state.value.current?.confirmation)
        viewModel.onEvent(LearningEvent.Back)
        viewModel.onEvent(LearningEvent.LeaveSession)
        assertEquals(1, progress.read(1).answers.single().answered)
        assertNull(progress.read(1).lastResult)
        val restored = model(progress, ::bundle)
        assertEquals(1, restored.state.value.grade)
        assertEquals(1, restored.state.value.progress?.overall?.answered)
        restored.onEvent(LearningEvent.OpenTab(Route.SETTINGS))
        restored.onEvent(LearningEvent.RequestReset)
        assertTrue(restored.state.value.confirmReset)
        restored.onEvent(LearningEvent.ResetProgress)
        runCurrent()
        assertTrue(progress.read(1).answers.isEmpty())
    }

    @Test
    fun aSessionSupersededByAnotherStartDoesNotShowConfirmation() = withMain {
        val progress = MemoryProgress()
        val viewModel = enterDirection(progress)
        viewModel.onEvent(LearningEvent.Prepare("single"))
        viewModel.onEvent(LearningEvent.Start)
        runCurrent()
        progress.beginSession(1)
        viewModel.answer(AnswerAction.Choose("a"))
        viewModel.answer(AnswerAction.Confirm)
        runCurrent()

        assertEquals(Route.DIRECTIONS, viewModel.state.value.route)
        assertTrue(viewModel.state.value.sessionExpired)
        assertNull(viewModel.state.value.current)
        assertTrue(progress.read(1).answers.isEmpty())
        viewModel.onEvent(LearningEvent.Back)
        assertFalse(viewModel.state.value.sessionExpired)
        assertEquals(Direction.WORD, viewModel.state.value.direction)
    }

    @Test
    fun aSessionInvalidatedByResetDoesNotShowAResult() = withMain {
        val progress = MemoryProgress()
        val viewModel = enterDirection(progress)
        viewModel.onEvent(LearningEvent.Prepare("single"))
        viewModel.onEvent(LearningEvent.Start)
        runCurrent()
        viewModel.answer(AnswerAction.Choose("a"))
        viewModel.answer(AnswerAction.Confirm)
        runCurrent()
        assertNotNull(viewModel.state.value.current?.confirmation)
        progress.reset(1)
        viewModel.answer(AnswerAction.Next)
        runCurrent()

        assertEquals(Route.DIRECTIONS, viewModel.state.value.route)
        assertTrue(viewModel.state.value.sessionExpired)
        assertNull(viewModel.state.value.summary)
        assertNull(progress.read(1).lastResult)
        assertTrue(progress.read(1).answers.isEmpty())
    }

    private fun withMain(block: suspend TestScope.() -> Unit) = runTest {
        Dispatchers.setMain(StandardTestDispatcher(testScheduler))
        try {
            block()
        } finally {
            Dispatchers.resetMain()
        }
    }

    private fun TestScope.enterDirection(progress: MemoryProgress = MemoryProgress()): LearningViewModel = model(progress, ::bundle).also {
        it.onEvent(LearningEvent.SelectGrade(1))
        runCurrent()
        it.onEvent(LearningEvent.OpenTab(Route.DIRECTIONS))
        it.onEvent(LearningEvent.SelectDirection(Direction.WORD))
    }

    private fun TestScope.model(progress: MemoryProgress = MemoryProgress(), load: suspend (Int) -> ContentBundle) =
        LearningViewModel(object : ContentRepository {
            override suspend fun loadContent(grade: Int): ContentBundle = load(grade)
        }, progress).also { runCurrent() }

    private class MemoryProgress : ProgressRepository {
        private val grades = mutableMapOf<Int, GradeProgress>()
        private var selected: Int? = null
        var failNextWrite = false
        override suspend fun selectedGrade() = selected
        override suspend fun read(grade: Int) = grades[grade] ?: GradeProgress()
        override suspend fun selectGrade(grade: Int) = read(grade).also { selected = grade }
        override suspend fun beginSession(grade: Int) = read(grade).beginSession().also { grades[grade] = it }
        override suspend fun record(grade: Int, session: Long, answer: ConfirmedAnswer, direction: Direction, timestamp: Long): GradeProgress {
            if (failNextWrite) {
                failNextWrite = false
                throw IOException("Fixture write error")
            }
            return read(grade).record(session, answer, direction, timestamp).also { grades[grade] = it }
        }
        override suspend fun finish(grade: Int, session: Long, result: LastResult) =
            read(grade).finish(session, result).also { grades[grade] = it }
        override suspend fun reset(grade: Int) = read(grade).reset().also { grades[grade] = it }
    }

    private fun LearningViewModel.answer(action: AnswerAction) {
        val id = requireNotNull(state.value.current).question.id
        onEvent(LearningEvent.QuestionAction(id, action))
    }

    private fun bundle(grade: Int): ContentBundle {
        val options = listOf(Option("a", "А"), Option("b", "Б"))
        val tasks = listOf(
            QuestionTask.SingleChoice(options, "b"),
            QuestionTask.TextInput(listOf(TextField("f1", "Буква", listOf("Ё")), TextField("f2", "Знак", listOf("-")))),
            QuestionTask.Matching(
                listOf(Option("l1", "Один"), Option("l2", "Два")),
                listOf(Option("r1", "Первый"), Option("r2", "Второй")),
                listOf(MatchedPair("l1", "r1"), MatchedPair("l2", "r2"))
            ),
            QuestionTask.Sequence(options, listOf("b", "a"))
        )
        val topics = listOf(Topic("single", "Выбор", 1), Topic("other", "Формы", 2))
        val questions = tasks.mapIndexed { index, task ->
            Question(
                id = "q$index", topicId = if (index == 0) "single" else "other",
                ruleId = "rule", text = "Задание", task = task, grade = grade,
                direction = Direction.WORD, explanation = "Объяснение.", version = "1"
            )
        }
        return ContentBundle(topics, listOf(Rule("rule", "Правило", "Объяснение.")), questions)
    }
}
