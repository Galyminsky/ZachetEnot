package com.galyaminsky.zachetenot

import com.galyaminsky.zachetenot.domain.content.ContentRepository
import com.galyaminsky.zachetenot.domain.model.Answer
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
import com.galyaminsky.zachetenot.domain.test.TestSession
import androidx.datastore.core.CorruptionException
import com.galyaminsky.zachetenot.data.ClassProgress
import com.galyaminsky.zachetenot.data.CorruptClassProgress
import com.galyaminsky.zachetenot.data.LearningProgressRepository
import com.galyaminsky.zachetenot.data.LessonScope
import java.io.FileNotFoundException
import java.io.IOException
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.UnconfinedTestDispatcher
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
    private val wordSection = "study-1-word-build-words"

    @Test
    fun selectingGradeAfterDismissedStartupErrorRestoresSavedSound() = withMain {
        for (enabled in listOf(true, false)) {
            val progress = MemoryProgress()
            progress.setSoundEnabled(enabled)
            progress.failNextSoundRead = true
            val viewModel = model(progress, ::bundle)
            assertTrue(viewModel.state.value.storageError)
            assertFalse(viewModel.state.value.soundEnabled)

            viewModel.onEvent(LearningEvent.DismissStorageError)
            viewModel.onEvent(LearningEvent.SelectGrade(1))
            runCurrent()
            assertEquals(Route.HOME, viewModel.state.value.route)
            assertEquals(enabled, viewModel.state.value.soundEnabled)
        }
    }

    @Test
    fun soundChangesWhileWriteIsPendingAndResetKeepsItMuted() = withMain {
        val progress = MemoryProgress()
        val viewModel = model(progress, ::bundle)
        viewModel.onEvent(LearningEvent.SelectGrade(1))
        runCurrent()
        viewModel.onEvent(LearningEvent.OpenTab(Route.SETTINGS))
        val gate = CompletableDeferred<Unit>()
        progress.soundWriteGate = gate
        viewModel.onEvent(LearningEvent.SetSound(false))
        runCurrent()
        assertTrue(viewModel.state.value.storageBusy)
        assertFalse(viewModel.state.value.soundEnabled)
        assertTrue(progress.soundEnabled())
        gate.complete(Unit)
        runCurrent()
        viewModel.onEvent(LearningEvent.RequestReset)
        viewModel.onEvent(LearningEvent.ResetProgress)
        runCurrent()
        assertTrue(viewModel.state.value.resetCompleted)
        assertFalse(viewModel.state.value.soundEnabled)
        assertFalse(progress.soundEnabled())
        viewModel.onEvent(LearningEvent.SetSound(true))
        runCurrent()
        assertTrue(viewModel.state.value.soundEnabled)
        assertTrue(progress.soundEnabled())
    }

    @Test
    fun soundChangeRollsBackOnWriteErrorAndRetriesAcrossClasses() = withMain {
        val progress = MemoryProgress()
        val viewModel = model(progress, ::bundle)
        assertTrue(viewModel.state.value.soundEnabled)
        viewModel.onEvent(LearningEvent.SelectGrade(1))
        runCurrent()
        viewModel.onEvent(LearningEvent.OpenTab(Route.SETTINGS))
        progress.failNextWrite = true
        viewModel.onEvent(LearningEvent.SetSound(false))
        runCurrent()
        assertTrue(viewModel.state.value.storageError)
        assertTrue(viewModel.state.value.soundEnabled)
        viewModel.onEvent(LearningEvent.RetryStorage)
        runCurrent()
        assertEquals(false, viewModel.state.value.soundEnabled)
        viewModel.onEvent(LearningEvent.ChangeGrade)
        viewModel.onEvent(LearningEvent.SelectGrade(2))
        runCurrent()
        assertEquals(false, viewModel.state.value.soundEnabled)
        assertEquals(false, model(progress, ::bundle).state.value.soundEnabled)
    }

    @Test
    fun gradeSelectionLoadsCatalogAndDistinguishesLoadingEmptyUnavailableAndError() = withMain {
        val loaded = CompletableDeferred<ContentBundle>()
        val requested = mutableListOf<Int>()
        val viewModel = model(load = { grade ->
            requested += grade
            when (grade) {
                1 -> loaded.await()
                2 -> ContentBundle(emptyList(), emptyList(), emptyList())
                3 -> throw FileNotFoundException("RU03")
                else -> throw IllegalArgumentException("Invalid package")
            }
        })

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
        val analytics = RecordedAnalytics()
        val viewModel = enterDirection(analytics = analytics) { grade ->
            bundle(grade).let { it.copy(questions = it.questions.take(10)) }
        }
        viewModel.onEvent(LearningEvent.StartLesson())
        runCurrent()
        assertEquals(Route.SESSION, viewModel.state.value.route)
        assertEquals(10, viewModel.state.value.current?.total)
        val ids = mutableSetOf<String>()

        repeat(10) {
            val question = requireNotNull(viewModel.state.value.current).question
            assertTrue(ids.add(question.id))
            viewModel.answer(AnswerAction.Confirm)
            assertNull(viewModel.state.value.current?.confirmation)

            when (question.task) {
                is QuestionTask.SingleChoice -> viewModel.answer(AnswerAction.Choose(if (question.id == "q0") "a" else "b"))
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
        assertEquals(9, result.correctCount)
        assertEquals(1, result.incorrectCount)
        assertEquals(10, viewModel.state.value.progress?.overall?.answered)
        assertEquals(LastResult(9, 10), viewModel.state.value.progress?.lastResult)
        viewModel.onEvent(LearningEvent.Review)
        viewModel.onEvent(LearningEvent.Review)
        assertEquals(Route.REVIEW, viewModel.state.value.route)
        assertEquals(
            listOf(
                ReportedEvent(LearningAnalyticsEvent.GRADE_SELECTED, 1),
                ReportedEvent(LearningAnalyticsEvent.DIRECTION_SELECTED, 1, Direction.WORD),
                ReportedEvent(LearningAnalyticsEvent.TRAINING_STARTED, 1, Direction.WORD),
                ReportedEvent(LearningAnalyticsEvent.TRAINING_COMPLETED, 1, Direction.WORD),
                ReportedEvent(LearningAnalyticsEvent.ERROR_REVIEW_OPENED, 1, Direction.WORD),
            ),
            analytics.events,
        )
        viewModel.onEvent(LearningEvent.Back)
        assertEquals(Route.RESULT, viewModel.state.value.route)
        viewModel.onEvent(LearningEvent.Retry)
        runCurrent()
        assertEquals(Route.SESSION, viewModel.state.value.route)
        assertNull(viewModel.state.value.summary)
    }

    @Test
    fun optionalTopicStartsDirectlyAndBackCanCancelOrConfirmExit() = withMain {
        val analytics = RecordedAnalytics()
        val viewModel = enterDirection(analytics = analytics)
        viewModel.onEvent(LearningEvent.StartLesson("missing"))
        assertEquals(Route.TOPICS, viewModel.state.value.route)
        viewModel.onEvent(LearningEvent.StartLesson(wordSection))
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
        assertEquals(Route.TOPICS, viewModel.state.value.route)
        assertFalse(viewModel.state.value.confirmExit)
        assertNull(viewModel.state.value.current)
        assertNull(viewModel.state.value.summary)
        viewModel.onEvent(LearningEvent.LeaveSession)
        assertEquals(
            listOf(
                ReportedEvent(LearningAnalyticsEvent.GRADE_SELECTED, 1),
                ReportedEvent(LearningAnalyticsEvent.DIRECTION_SELECTED, 1, Direction.WORD),
                ReportedEvent(LearningAnalyticsEvent.TOPIC_SELECTED, 1, Direction.WORD, wordSection),
                ReportedEvent(LearningAnalyticsEvent.TRAINING_STARTED, 1, Direction.WORD, wordSection),
                ReportedEvent(LearningAnalyticsEvent.TRAINING_ABANDONED, 1, Direction.WORD, wordSection),
            ),
            analytics.events,
        )
    }

    @Test
    fun savedAnswerAndProgressArePublishedTogether() = withMain {
        val viewModel = enterDirection()
        viewModel.onEvent(LearningEvent.StartLesson(wordSection))
        runCurrent()
        val observed = mutableListOf<LearningState>()
        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) {
            viewModel.state.collect { observed += it }
        }
        viewModel.answer(AnswerAction.Choose("b"))
        viewModel.answer(AnswerAction.Confirm)
        runCurrent()

        val recorded = observed.filter { it.progress?.overall?.answered == 1 }
        assertTrue(recorded.isNotEmpty())
        assertTrue(recorded.all { it.current?.confirmation != null })
    }

    @Test
    fun failedClassRecoveryAfterConfirmKeepsRetryInsteadOfReopeningTheQuestion() = withMain {
        val progress = MemoryProgress()
        val viewModel = enterDirection(progress)
        viewModel.onEvent(LearningEvent.StartLesson(wordSection))
        runCurrent()
        progress.damagedClass = 1
        progress.failRecovery = true
        viewModel.answer(AnswerAction.Choose("b"))
        viewModel.answer(AnswerAction.Confirm)
        runCurrent()
        assertEquals(1, viewModel.state.value.corruptGrade)
        viewModel.onEvent(LearningEvent.RecoverClassProgress)
        runCurrent()
        assertNull(viewModel.state.value.corruptGrade)
        viewModel.onEvent(LearningEvent.DismissStorageError)
        viewModel.answer(AnswerAction.Confirm)
        assertTrue(viewModel.state.value.canLeaveAfterStorageError)

        progress.failRecovery = false
        viewModel.onEvent(LearningEvent.RetryStorage)
        runCurrent()
        assertEquals(Route.HOME, viewModel.state.value.route)
        assertFalse(viewModel.state.value.storageError)
    }

    @Test
    fun failedStoreArchiveAfterConfirmAllowsExitWithoutCompletion() = withMain {
        val progress = MemoryProgress()
        val analytics = RecordedAnalytics()
        val viewModel = enterDirection(progress, analytics)
        viewModel.onEvent(LearningEvent.StartLesson(wordSection))
        runCurrent()
        progress.damagedStore = true
        progress.failRecovery = true
        viewModel.answer(AnswerAction.Choose("b"))
        viewModel.answer(AnswerAction.Confirm)
        runCurrent()
        assertTrue(viewModel.state.value.corruptStore)
        viewModel.onEvent(LearningEvent.RecoverProgressStore)
        runCurrent()
        assertFalse(viewModel.state.value.corruptStore)
        viewModel.onEvent(LearningEvent.DismissStorageError)
        assertTrue(viewModel.state.value.canLeaveAfterStorageError)
        viewModel.onEvent(LearningEvent.LeaveAfterStorageError)
        viewModel.onEvent(LearningEvent.RetryStorage)
        runCurrent()
        assertEquals(Route.TOPICS, viewModel.state.value.route)
        assertFalse(viewModel.state.value.storageError)
        assertEquals(1, analytics.events.count { it.event == LearningAnalyticsEvent.TRAINING_ABANDONED })
        assertTrue(analytics.events.none { it.event == LearningAnalyticsEvent.TRAINING_COMPLETED })
    }

    @Test
    fun aFailedWriteCanRetryAndTheConfirmedAnswerSurvivesLeaving() = withMain {
        val progress = MemoryProgress()
        val viewModel = enterDirection(progress)
        viewModel.onEvent(LearningEvent.StartLesson(wordSection))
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
        assertEquals(Route.CLASS, restored.state.value.route)
        assertNull(restored.state.value.classReturnRoute)
        restored.onEvent(LearningEvent.SelectGrade(1))
        runCurrent()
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
        viewModel.onEvent(LearningEvent.StartLesson(wordSection))
        runCurrent()
        progress.beginSession(1)
        viewModel.answer(AnswerAction.Choose("a"))
        viewModel.answer(AnswerAction.Confirm)
        runCurrent()

        assertEquals(Route.TOPICS, viewModel.state.value.route)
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
        viewModel.onEvent(LearningEvent.StartLesson(wordSection))
        runCurrent()
        advanceToLastQuestion(viewModel)
        viewModel.answer(AnswerAction.Choose("a"))
        viewModel.answer(AnswerAction.Confirm)
        runCurrent()
        assertNotNull(viewModel.state.value.current?.confirmation)
        progress.reset(1)
        viewModel.answer(AnswerAction.Next)
        runCurrent()

        assertEquals(Route.TOPICS, viewModel.state.value.route)
        assertTrue(viewModel.state.value.sessionExpired)
        assertNull(viewModel.state.value.summary)
        assertNull(progress.read(1).lastResult)
        assertTrue(progress.read(1).answers.isEmpty())
    }

    @Test
    fun repeatRestoredTopicStartsDirectlyAndExitReturnsHome() = withMain {
        val progress = MemoryProgress()
        val original = enterDirection(progress)
        original.onEvent(LearningEvent.StartLesson(wordSection))
        runCurrent()
        advanceToLastQuestion(original)
        original.answer(AnswerAction.Choose("b"))
        original.answer(AnswerAction.Confirm)
        runCurrent()
        original.answer(AnswerAction.Next)
        runCurrent()
        assertEquals(Route.RESULT, original.state.value.route)
        original.onEvent(LearningEvent.Retry)
        runCurrent()
        assertEquals(wordSection, original.state.value.section?.id)
        assertEquals(10, original.state.value.current?.total)

        val restored = model(progress, ::bundle)
        assertEquals(Route.CLASS, restored.state.value.route)
        restored.onEvent(LearningEvent.Back)
        assertEquals(Route.CLASS, restored.state.value.route)
        restored.onEvent(LearningEvent.SelectGrade(1))
        runCurrent()
        restored.onEvent(LearningEvent.ChangeGrade)
        assertEquals(Route.HOME, restored.state.value.classReturnRoute)
        restored.onEvent(LearningEvent.Back)
        assertEquals(Route.HOME, restored.state.value.route)
        assertEquals(LessonScope(Direction.WORD, wordSection, "Слова из букв"), restored.state.value.lastLesson)
        assertEquals(LastResult(10, 10), restored.state.value.progress?.lastResult)
        assertTrue(restored.state.value.canRepeatLastLesson)
        restored.onEvent(LearningEvent.RepeatLastLesson)
        runCurrent()
        assertEquals(Route.SESSION, restored.state.value.route)
        assertEquals(wordSection, restored.state.value.section?.id)
        assertEquals(10, restored.state.value.current?.total)
        assertEquals("single", restored.state.value.current?.question?.topicId)
        restored.onEvent(LearningEvent.Back)
        restored.onEvent(LearningEvent.LeaveSession)
        assertEquals(Route.HOME, restored.state.value.route)
    }

    @Test
    fun legacyScopeRestoresASemanticSectionOrOffersTheWholeDirectionWithoutRewritingProgress() = withMain {
        listOf("single" to wordSection, "other" to null).forEach { (legacyId, expected) ->
            val progress = MemoryProgress()
            val savedScope = LessonScope(Direction.WORD, legacyId, "Служебная тема")
            progress.selectClass(1)
            val number = progress.beginSession(1).session
            val oldQuestion = bundle(1).questions.first()
            val answer = TestSession(listOf(oldQuestion)).submitAnswer(Answer.SingleChoice("b"))
            progress.record(1, number, answer, Direction.WORD, 1)
            progress.finish(1, number, LastResult(1, 1), savedScope)

            val restored = model(progress, ::bundle)
            restored.onEvent(LearningEvent.SelectGrade(1))
            runCurrent()
            assertEquals(savedScope, restored.state.value.lastLesson)
            assertEquals(expected, restored.state.value.visibleLastLesson?.topicId)
            assertEquals(1, restored.state.value.progress?.overall?.answered)
            assertEquals(LastResult(1, 1), restored.state.value.progress?.lastResult)
            assertTrue(restored.state.value.canRepeatLastLesson)
            restored.onEvent(LearningEvent.RepeatLastLesson)
            runCurrent()
            assertEquals(Route.SESSION, restored.state.value.route)
            assertEquals(expected, restored.state.value.section?.id)
            assertEquals(10, restored.state.value.current?.total)
            assertEquals(savedScope, progress.snapshot(1).lastLesson)
        }
    }

    @Test
    fun underfilledSectionIsHiddenButItsQuestionsRemainInTheDirection() = withMain {
        val progress = MemoryProgress()
        val viewModel = enterDirection(progress) { grade ->
            bundle(grade).let { it.copy(questions = it.questions.dropLast(1)) }
        }
        assertTrue(viewModel.state.value.directions.single().sections.isEmpty())
        viewModel.onEvent(LearningEvent.StartLesson(wordSection))
        runCurrent()
        assertEquals(Route.TOPICS, viewModel.state.value.route)
        assertEquals(0L, progress.read(1).session)
        viewModel.onEvent(LearningEvent.StartLesson())
        runCurrent()
        assertEquals(Route.SESSION, viewModel.state.value.route)
        assertEquals(10, viewModel.state.value.current?.total)
    }

    private fun withMain(block: suspend TestScope.() -> Unit) = runTest {
        Dispatchers.setMain(StandardTestDispatcher(testScheduler))
        try {
            block()
        } finally {
            Dispatchers.resetMain()
        }
    }

    @Test
    fun adjustingOneMatchKeepsTheOtherPairAndOccupiedOptionsAreRejected() {
        val question = bundle(1).questions.first { it.task is QuestionTask.Matching }
        val initial = QuestionUi(question, 1, 1, draft = Answer.Matching(
            listOf(MatchedPair("l1", "r1"), MatchedPair("l2", "r2"))
        ))
        val editing = initial.edit(AnswerAction.Left("l1"))
        assertEquals(editing, editing.edit(AnswerAction.Right("r2", keepExistingPairs = true)))
        val removed = editing.edit(AnswerAction.RemovePair("l1"))
        assertFalse(removed.canConfirm)
        assertEquals(Answer.Matching(listOf(MatchedPair("l2", "r2"))), removed.draft)
        val replaced = removed.edit(AnswerAction.Left("l1")).edit(AnswerAction.Right("r1", keepExistingPairs = true))
        assertTrue(replaced.canConfirm)
        assertEquals((initial.draft as Answer.Matching).pairs.toSet(), (replaced.draft as Answer.Matching).pairs.toSet())
    }

    @Test
    fun sequenceCanMoveOneItemAndKeepTheRestOfTheOrder() {
        val task = QuestionTask.Sequence(listOf(Option("a", "A"), Option("b", "B"), Option("c", "C")), listOf("a", "b", "c"))
        val question = bundle(1).questions.last().copy(task = task)
        val before = QuestionUi(question, 1, 1, draft = Answer.Sequence(listOf("c", "a", "b")))
        assertEquals(before, before.edit(AnswerAction.MoveSequenceItem("c", -1)))
        val changed = before.edit(AnswerAction.MoveSequenceItem("c", 1))
        assertEquals(Answer.Sequence(listOf("a", "c", "b")), changed.draft)
        assertEquals(Answer.Sequence(listOf("a", "b", "c")), changed.edit(AnswerAction.MoveSequenceItem("c", 1)).draft)
    }

    @Test
    fun canLeaveAfterResultSaveFailsWithoutLosingOrCountingTheConfirmedAnswerTwice() = withMain {
        val progress = MemoryProgress()
        val viewModel = enterDirection(progress)
        viewModel.onEvent(LearningEvent.StartLesson(wordSection))
        runCurrent()
        advanceToLastQuestion(viewModel)
        viewModel.answer(AnswerAction.Choose("b"))
        viewModel.answer(AnswerAction.Confirm)
        runCurrent()
        progress.failNextFinish = true
        viewModel.answer(AnswerAction.Next)
        runCurrent()
        assertTrue(viewModel.state.value.canLeaveAfterStorageError)

        viewModel.onEvent(LearningEvent.LeaveAfterStorageError)
        viewModel.onEvent(LearningEvent.RetryStorage)
        runCurrent()
        assertEquals(Route.TOPICS, viewModel.state.value.route)
        assertFalse(viewModel.state.value.storageError)
        assertEquals(10, progress.read(1).answers.sumOf { it.answered })
        assertEquals(10, progress.read(1).answers.sumOf { it.correct })
        assertNull(progress.read(1).lastResult)
    }

    @Test
    fun resultWriteRetriesOnceDespiteRepeatedActions() = withMain {
        val progress = MemoryProgress()
        val analytics = RecordedAnalytics()
        val viewModel = enterDirection(progress, analytics)
        viewModel.onEvent(LearningEvent.StartLesson(wordSection))
        runCurrent()
        advanceToLastQuestion(viewModel)
        viewModel.answer(AnswerAction.Choose("b"))
        viewModel.answer(AnswerAction.Confirm)
        viewModel.answer(AnswerAction.Confirm)
        runCurrent()

        progress.failNextFinish = true
        viewModel.answer(AnswerAction.Next)
        runCurrent()
        assertEquals(StorageOperation.SAVE_RESULT, viewModel.state.value.storageOperation)
        assertTrue(analytics.events.none { it.event == LearningAnalyticsEvent.TRAINING_COMPLETED })

        viewModel.onEvent(LearningEvent.RetryStorage)
        assertTrue(viewModel.state.value.retryingStorage)
        viewModel.onEvent(LearningEvent.RetryStorage)
        viewModel.answer(AnswerAction.Next)
        runCurrent()

        assertEquals(Route.RESULT, viewModel.state.value.route)
        assertEquals(2, progress.finishAttempts)
        assertEquals(
            listOf(ReportedEvent(LearningAnalyticsEvent.TRAINING_COMPLETED, 1, Direction.WORD, wordSection)),
            analytics.events.filter { it.event == LearningAnalyticsEvent.TRAINING_COMPLETED },
        )
        assertEquals(LastResult(10, 10), progress.read(1).lastResult)
        assertEquals(10, progress.read(1).answers.sumOf { it.answered })
    }

    @Test
    fun failedRepeatFromProgressReportsStartOperation() = withMain {
        val progress = MemoryProgress()
        progress.finish(1, progress.beginSession(1).session, LastResult(1, 1), LessonScope(Direction.WORD))
        val failingAnalytics = LearningAnalytics { _, _, _, _ -> error("Analytics unavailable") }
        val viewModel = model(progress, ::bundle, failingAnalytics)
        viewModel.onEvent(LearningEvent.SelectGrade(1))
        runCurrent()
        viewModel.onEvent(LearningEvent.OpenTab(Route.PROGRESS))
        progress.failNextStart = true
        viewModel.onEvent(LearningEvent.RepeatLastLesson)
        runCurrent()
        assertEquals(Route.PROGRESS, viewModel.state.value.route)
        assertTrue(viewModel.state.value.storageError)
        assertEquals(StorageOperation.START_LESSON, viewModel.state.value.storageOperation)

        viewModel.onEvent(LearningEvent.RetryStorage)
        runCurrent()
        assertEquals(Route.SESSION, viewModel.state.value.route)
        assertNull(viewModel.state.value.storageOperation)
    }

    @Test
    fun damagedClassRequiresExplicitRecovery() = withMain {
        val progress = MemoryProgress().apply { damagedClass = 2 }
        val viewModel = model(progress, ::bundle)
        viewModel.onEvent(LearningEvent.SelectGrade(2))
        runCurrent()
        assertEquals(2, viewModel.state.value.corruptGrade)
        viewModel.onEvent(LearningEvent.RetryStorage)
        runCurrent()
        assertEquals(Route.CLASS, viewModel.state.value.route)
        assertEquals(2, progress.damagedClass)

        viewModel.onEvent(LearningEvent.RecoverClassProgress)
        runCurrent()
        assertEquals(Route.HOME, viewModel.state.value.route)
        assertEquals(2, viewModel.state.value.grade)
        assertNull(viewModel.state.value.corruptGrade)
    }

    @Test
    fun damagedStoreRequiresExplicitRecoveryAndRestartsAtClassSelection() = withMain {
        val progress = MemoryProgress().apply { damagedStore = true }
        val viewModel = model(progress, ::bundle)
        assertTrue(viewModel.state.value.corruptStore)
        viewModel.onEvent(LearningEvent.RetryStorage)
        runCurrent()
        assertTrue(progress.damagedStore)

        viewModel.onEvent(LearningEvent.RecoverProgressStore)
        runCurrent()
        assertFalse(progress.damagedStore)
        assertFalse(viewModel.state.value.storageError)
        assertTrue(viewModel.state.value.soundEnabled)
        assertEquals(Route.CLASS, viewModel.state.value.route)
    }

    private fun TestScope.advanceToLastQuestion(viewModel: LearningViewModel) {
        repeat(9) {
            viewModel.answer(AnswerAction.Choose("b"))
            viewModel.answer(AnswerAction.Confirm)
            runCurrent()
            viewModel.answer(AnswerAction.Next)
            runCurrent()
        }
        assertEquals(10, viewModel.state.value.current?.number)
    }

    private fun TestScope.enterDirection(
        progress: MemoryProgress = MemoryProgress(),
        analytics: LearningAnalytics? = null,
        load: suspend (Int) -> ContentBundle = ::bundle,
    ): LearningViewModel = model(progress, load, analytics).also {
        it.onEvent(LearningEvent.SelectGrade(1))
        runCurrent()
        it.onEvent(LearningEvent.SelectDirection(Direction.WORD))
    }

    private fun TestScope.model(
        progress: MemoryProgress = MemoryProgress(),
        load: suspend (Int) -> ContentBundle,
        analytics: LearningAnalytics? = null,
    ) =
        LearningViewModel(object : ContentRepository {
            override suspend fun loadContent(grade: Int): ContentBundle = load(grade)
        }, progress, analytics = analytics).also { runCurrent() }

    private data class ReportedEvent(
        val event: LearningAnalyticsEvent,
        val grade: Int,
        val direction: Direction? = null,
        val topicId: String? = null,
    )

    private class RecordedAnalytics : LearningAnalytics {
        val events = mutableListOf<ReportedEvent>()

        override fun log(event: LearningAnalyticsEvent, grade: Int, direction: Direction?, topicId: String?) {
            events += ReportedEvent(event, grade, direction, topicId)
        }
    }

    private class MemoryProgress : LearningProgressRepository {
        private val grades = mutableMapOf<Int, GradeProgress>()
        private val lessons = mutableMapOf<Int, LessonScope>()
        private var selected: Int? = null
        var failNextWrite = false
        var failNextFinish = false
        var failNextStart = false
        var finishAttempts = 0
        var damagedClass: Int? = null
        var damagedStore = false
        var failRecovery = false
        var soundWriteGate: CompletableDeferred<Unit>? = null
        private var sound = true
        var failNextSoundRead = false
        override suspend fun soundEnabled(): Boolean {
            if (damagedStore) throw CorruptionException("Fixture damaged file")
            if (failNextSoundRead) {
                failNextSoundRead = false
                throw IOException("Fixture sound read error")
            }
            return sound
        }
        override suspend fun setSoundEnabled(enabled: Boolean) {
            if (failNextWrite) {
                failNextWrite = false
                throw IOException("Fixture sound write error")
            }
            soundWriteGate?.await()
            sound = enabled
        }
        override suspend fun selectedGrade() = selected
        override suspend fun read(grade: Int) = grades[grade] ?: GradeProgress()
        override suspend fun selectGrade(grade: Int) = read(grade).also { selected = grade }
        override suspend fun snapshot(grade: Int) = ClassProgress(read(grade), lessons[grade])
        override suspend fun selectClass(grade: Int): ClassProgress {
            if (damagedClass == grade) throw CorruptClassProgress(grade, IllegalArgumentException("Fixture damaged class"))
            return ClassProgress(selectGrade(grade), lessons[grade])
        }
        override suspend fun recoverClass(grade: Int): ClassProgress {
            if (failRecovery) throw IOException("Fixture class recovery error")
            if (damagedClass == grade) damagedClass = null
            return selectClass(grade)
        }
        override suspend fun recoverStore() {
            if (failRecovery) throw IOException("Fixture archive error")
            damagedStore = false
        }
        override suspend fun beginSession(grade: Int): GradeProgress {
            if (failNextStart) {
                failNextStart = false
                throw IOException("Fixture start error")
            }
            return read(grade).beginSession().also { grades[grade] = it }
        }
        override suspend fun record(grade: Int, session: Long, answer: ConfirmedAnswer, direction: Direction, timestamp: Long): GradeProgress {
            if (damagedStore) throw CorruptionException("Fixture damaged file")
            if (damagedClass == grade) throw CorruptClassProgress(grade, IllegalArgumentException("Fixture damaged class"))
            if (failNextWrite) {
                failNextWrite = false
                throw IOException("Fixture write error")
            }
            return read(grade).record(session, answer, direction, timestamp).also { grades[grade] = it }
        }
        override suspend fun finish(grade: Int, session: Long, result: LastResult) =
            read(grade).finish(session, result).also { grades[grade] = it }
        override suspend fun finish(grade: Int, session: Long, result: LastResult, lesson: LessonScope): ClassProgress {
            finishAttempts++
            if (failNextFinish) {
                failNextFinish = false
                throw IOException("Fixture result write error")
            }
            if (session > 0 && session == read(grade).session) {
                finish(grade, session, result)
                lessons[grade] = lesson
            }
            return snapshot(grade)
        }
        override suspend fun reset(grade: Int) = read(grade).reset().also {
            grades[grade] = it
            lessons.remove(grade)
        }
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
                direction = Direction.WORD, explanation = "Объяснение.", version = "1",
                skillId = "RU01-SK-023".takeIf { index == 0 },
            )
        }
        val extra = (1..9).map { questions.first().copy(id = "single-$it") }
        return ContentBundle(topics, listOf(Rule("rule", "Правило", "Объяснение.")), questions + extra)
    }
}
