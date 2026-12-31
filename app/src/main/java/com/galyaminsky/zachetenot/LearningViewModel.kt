package com.galyaminsky.zachetenot

import androidx.datastore.core.CorruptionException
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.galyaminsky.zachetenot.data.ClassProgress
import com.galyaminsky.zachetenot.data.CorruptClassProgress
import com.galyaminsky.zachetenot.data.LearningProgressRepository
import com.galyaminsky.zachetenot.data.LessonScope
import com.galyaminsky.zachetenot.data.StudyDirection
import com.galyaminsky.zachetenot.data.StudySection
import com.galyaminsky.zachetenot.data.studyCatalog
import com.galyaminsky.zachetenot.domain.catalog.AppCatalog
import com.galyaminsky.zachetenot.domain.content.ContentRepository
import com.galyaminsky.zachetenot.domain.model.Answer
import com.galyaminsky.zachetenot.domain.model.ConfirmedAnswer
import com.galyaminsky.zachetenot.domain.model.ContentBundle
import com.galyaminsky.zachetenot.domain.model.Direction
import com.galyaminsky.zachetenot.domain.model.FieldAnswer
import com.galyaminsky.zachetenot.domain.model.MatchedPair
import com.galyaminsky.zachetenot.domain.model.Question
import com.galyaminsky.zachetenot.domain.model.QuestionTask
import com.galyaminsky.zachetenot.domain.model.TestResult
import com.galyaminsky.zachetenot.domain.model.isComplete
import com.galyaminsky.zachetenot.domain.progress.GradeProgress
import com.galyaminsky.zachetenot.domain.progress.LastResult
import com.galyaminsky.zachetenot.domain.progress.ProgressMetrics
import com.galyaminsky.zachetenot.domain.test.AnswerEvaluator
import com.galyaminsky.zachetenot.domain.test.TestEngine
import com.galyaminsky.zachetenot.domain.test.TestSession
import java.io.FileNotFoundException
import java.io.IOException
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

internal enum class Route { CLASS, HOME, TOPICS, PROGRESS, SETTINGS, SESSION, RESULT, REVIEW }
internal val mainRoutes = listOf(Route.HOME, Route.PROGRESS, Route.SETTINGS)

internal enum class ContentStatus { LOADING, READY, EMPTY, UNAVAILABLE, ERROR }

internal enum class StorageOperation { INITIAL_READ, SELECT_CLASS, START_LESSON, SAVE_ANSWER, SAVE_RESULT, SAVE_SOUND, RESET }

internal data class QuestionUi(
    val question: Question,
    val number: Int,
    val total: Int,
    val draft: Answer? = null,
    val selectedLeftId: String? = null,
    val confirmation: ConfirmedAnswer? = null
) {
    val partCorrectness: List<Boolean> =
        confirmation?.let { AnswerEvaluator.partCorrectness(question.task, it.answer) }.orEmpty()

    val canConfirm: Boolean
        get() = confirmation == null && question.task.isComplete(draft)
}

internal data class SessionSummary(val result: TestResult, val questions: List<Question>)

internal data class LearningState(
    val route: Route = Route.CLASS,
    val grade: Int? = null,
    val classReturnRoute: Route? = null,
    val contentStatus: ContentStatus = ContentStatus.LOADING,
    val directions: List<StudyDirection> = emptyList(),
    val direction: Direction? = null,
    val section: StudySection? = null,
    val current: QuestionUi? = null,
    val summary: SessionSummary? = null,
    val confirmExit: Boolean = false,
    val confirmReset: Boolean = false,
    val resetCompleted: Boolean = false,
    val progress: ProgressMetrics? = null,
    val lastLesson: LessonScope? = null,
    val soundEnabled: Boolean = true,
    val storageBusy: Boolean = true,
    val storageError: Boolean = false,
    val storageErrorDismissible: Boolean = false,
    val storageOperation: StorageOperation? = null,
    val retryingStorage: Boolean = false,
    val corruptGrade: Int? = null,
    val corruptStore: Boolean = false,
    val sessionExpired: Boolean = false
) {
    val visibleLastLesson: LessonScope?
        get() = lastLesson?.let { lesson ->
            val section = directions.firstOrNull { it.direction == lesson.direction }?.resolveSavedSection(lesson.topicId)
            LessonScope(lesson.direction, section?.id, section?.title)
        }

    val canRepeatLastLesson: Boolean
        get() {
            val lesson = lastLesson ?: return false
            if (contentStatus != ContentStatus.READY || progress?.lastResult == null) return false
            return directions.any { it.direction == lesson.direction && it.canStart }
        }

    val canLeaveAfterStorageError: Boolean
        get() = storageError && !storageErrorDismissible && route == Route.SESSION
}

internal sealed interface LearningEvent {
    data class SetSound(val enabled: Boolean) : LearningEvent
    data class SelectGrade(val grade: Int) : LearningEvent
    data class OpenTab(val route: Route) : LearningEvent
    data class SelectDirection(val direction: Direction) : LearningEvent
    data class StartLesson(val sectionId: String? = null) : LearningEvent
    data class QuestionAction(val questionId: String, val action: AnswerAction) : LearningEvent
    data object ChangeGrade : LearningEvent
    data object Reload : LearningEvent
    data object RepeatLastLesson : LearningEvent
    data object Back : LearningEvent
    data object KeepLearning : LearningEvent
    data object LeaveSession : LearningEvent
    data object Retry : LearningEvent
    data object Review : LearningEvent
    data object BackToTopics : LearningEvent
    data object RequestReset : LearningEvent
    data object CancelReset : LearningEvent
    data object ResetProgress : LearningEvent
    data object RecoverClassProgress : LearningEvent
    data object RecoverProgressStore : LearningEvent
    data object RetryStorage : LearningEvent
    data object DismissStorageError : LearningEvent
    data object LeaveAfterStorageError : LearningEvent
    data object DismissSessionExpired : LearningEvent
}

internal sealed interface AnswerAction {
    data class Choose(val optionId: String) : AnswerAction
    data class Input(val fieldId: String, val value: String) : AnswerAction
    data class Left(val id: String) : AnswerAction
    data class Right(val id: String, val keepExistingPairs: Boolean = false) : AnswerAction
    data class RemovePair(val leftId: String) : AnswerAction
    data class SequenceItem(val id: String) : AnswerAction
    data class MoveSequenceItem(val id: String, val offset: Int) : AnswerAction
    data object Confirm : AnswerAction
    data object Next : AnswerAction
}

internal class LearningViewModel(
    private val repository: ContentRepository,
    private val progressRepository: LearningProgressRepository,
    private val engine: TestEngine = TestEngine(),
    private val analytics: LearningAnalytics? = null,
) : ViewModel() {
    private val mutableState = MutableStateFlow(LearningState(soundEnabled = false))
    val state = mutableState.asStateFlow()

    private var loadJob: Job? = null
    private var content: ContentBundle? = null
    private var session: TestSession? = null
    private var gradeProgress = GradeProgress()
    private var sessionNumber = 0L
    private var sessionOrigin = Route.TOPICS
    private var retryStorage: (() -> Unit)? = null
    private var soundRestored = false

    init {
        storage(StorageOperation.INITIAL_READ) { restorePreferences() }
    }

    private suspend fun restorePreferences() {
        restoreSoundIfNeeded()
        val grade = progressRepository.selectedGrade()
        mutableState.value = state.value.copy(grade = grade)
    }

    private suspend fun restoreSoundIfNeeded() {
        if (soundRestored) return
        val enabled = progressRepository.soundEnabled()
        mutableState.value = state.value.copy(soundEnabled = enabled)
        soundRestored = true
    }

    fun onEvent(event: LearningEvent) {
        val current = state.value
        if (current.storageBusy) return
        if (current.storageError) {
            if (event == LearningEvent.LeaveAfterStorageError && current.canLeaveAfterStorageError) {
                retryStorage = null
                val abandoned = session?.isFinished == false
                leaveLesson(sessionOrigin)
                mutableState.value = state.value.copy(storageError = false, storageErrorDismissible = false,
                    storageOperation = null, corruptGrade = null, corruptStore = false)
                if (abandoned) {
                    report(LearningAnalyticsEvent.TRAINING_ABANDONED, current.grade, current.direction, current.section?.id)
                }
            }
            if (event == LearningEvent.RetryStorage) retryStorage?.invoke()
            if (event == LearningEvent.RecoverClassProgress) current.corruptGrade?.let { grade ->
                storage(StorageOperation.SELECT_CLASS) {
                    val saved = progressRepository.recoverClass(grade)
                    gradeProgress = saved.progress
                    load(grade, Route.HOME, saved.lastLesson)
                }
            }
            if (event == LearningEvent.RecoverProgressStore && current.corruptStore) {
                storage(StorageOperation.INITIAL_READ) {
                    progressRepository.recoverStore()
                    loadJob?.cancel()
                    content = null
                    session = null
                    gradeProgress = GradeProgress()
                    soundRestored = false
                    mutableState.value = LearningState(
                        soundEnabled = false, storageOperation = StorageOperation.INITIAL_READ,
                    )
                    restorePreferences()
                }
            }
            if (event == LearningEvent.DismissStorageError && current.storageErrorDismissible) {
                retryStorage = null
                mutableState.value = current.copy(storageError = false, storageErrorDismissible = false,
                    storageOperation = null, corruptGrade = null, corruptStore = false)
            }
            return
        }
        if (current.sessionExpired) {
            if (event == LearningEvent.DismissSessionExpired || event == LearningEvent.Back) {
                mutableState.value = current.copy(sessionExpired = false)
            }
            return
        }
        if (current.confirmReset && event != LearningEvent.CancelReset &&
            event != LearningEvent.ResetProgress && event != LearningEvent.Back
        ) return
        if (current.confirmExit && event != LearningEvent.Back &&
            event != LearningEvent.KeepLearning && event != LearningEvent.LeaveSession
        ) return

        when (event) {
            is LearningEvent.SetSound -> if (current.route == Route.SETTINGS && current.soundEnabled != event.enabled) {
                storage(StorageOperation.SAVE_SOUND) {
                    mutableState.value = state.value.copy(soundEnabled = event.enabled)
                    var saved = false
                    try {
                        progressRepository.setSoundEnabled(event.enabled)
                        saved = true
                    } finally {
                        if (!saved) mutableState.value = state.value.copy(soundEnabled = current.soundEnabled)
                    }
                }
            }
            is LearningEvent.SelectGrade -> if (current.route == Route.CLASS && event.grade in AppCatalog.grades) {
                storage(StorageOperation.SELECT_CLASS) {
                    // The initial read error may have been dismissed without retrying.
                    restoreSoundIfNeeded()
                    val saved = progressRepository.selectClass(event.grade)
                    gradeProgress = saved.progress
                    load(event.grade, Route.HOME, saved.lastLesson)
                    report(LearningAnalyticsEvent.GRADE_SELECTED, event.grade)
                }
            }
            is LearningEvent.OpenTab -> if (current.route in mainRoutes && event.route in mainRoutes) {
                mutableState.value = current.copy(route = event.route, direction = null, section = null, resetCompleted = false)
            }
            is LearningEvent.SelectDirection -> if (current.route == Route.HOME && current.contentStatus == ContentStatus.READY) {
                mutableState.value = current.copy(route = Route.TOPICS, direction = event.direction, section = null)
                report(LearningAnalyticsEvent.DIRECTION_SELECTED, current.grade, event.direction)
            }
            is LearningEvent.StartLesson -> if (current.route == Route.TOPICS) {
                current.direction?.let { startLesson(it, event.sectionId, Route.TOPICS, choosingTopic = true) }
            }
            is LearningEvent.QuestionAction -> onQuestionAction(event)
            LearningEvent.ChangeGrade -> if (current.route == Route.HOME || current.route == Route.SETTINGS) {
                mutableState.value = current.copy(route = Route.CLASS, classReturnRoute = current.route, resetCompleted = false)
            }
            LearningEvent.Reload -> if (current.route in mainRoutes && current.contentStatus != ContentStatus.LOADING) {
                current.grade?.let { load(it, current.route, current.lastLesson) }
            }
            LearningEvent.RepeatLastLesson -> if (
                current.route in listOf(Route.HOME, Route.PROGRESS) && current.canRepeatLastLesson
            ) {
                current.visibleLastLesson?.let { startLesson(it.direction, it.topicId, Route.HOME) }
            }
            LearningEvent.Back -> back()
            LearningEvent.KeepLearning -> if (current.confirmExit) {
                mutableState.value = current.copy(confirmExit = false)
            }
            LearningEvent.LeaveSession -> if (current.confirmExit) {
                leaveLesson(sessionOrigin)
                report(LearningAnalyticsEvent.TRAINING_ABANDONED, current.grade, current.direction, current.section?.id)
            }
            LearningEvent.Retry -> if (current.route == Route.RESULT || current.route == Route.REVIEW) {
                current.direction?.let { startLesson(it, current.section?.id, sessionOrigin) }
            }
            LearningEvent.Review -> if (current.route == Route.RESULT && (current.summary?.result?.incorrectCount ?: 0) > 0) {
                mutableState.value = current.copy(route = Route.REVIEW)
                report(LearningAnalyticsEvent.ERROR_REVIEW_OPENED, current.grade, current.direction, current.section?.id)
            }
            LearningEvent.BackToTopics -> if (current.route == Route.RESULT) {
                leaveLesson(Route.TOPICS)
            }
            LearningEvent.RequestReset -> if (current.route == Route.SETTINGS && current.grade != null) {
                mutableState.value = current.copy(confirmReset = true, resetCompleted = false)
            }
            LearningEvent.CancelReset -> mutableState.value = current.copy(confirmReset = false)
            LearningEvent.ResetProgress -> if (current.confirmReset) {
                val grade = current.grade ?: return
                mutableState.value = current.copy(confirmReset = false)
                storage(StorageOperation.RESET) {
                    val metrics = updateProgress(progressRepository.reset(grade))
                    mutableState.value = state.value.copy(
                        progress = metrics, summary = null, lastLesson = null, resetCompleted = true
                    )
                }
            }
            LearningEvent.RetryStorage, LearningEvent.DismissStorageError, LearningEvent.LeaveAfterStorageError,
            LearningEvent.DismissSessionExpired, LearningEvent.RecoverClassProgress, LearningEvent.RecoverProgressStore -> Unit
        }
    }

    private fun storage(
        operation: StorageOperation,
        retrying: Boolean = false,
        action: suspend () -> Unit,
    ) {
        retryStorage = { storage(operation, retrying = true, action = action) }
        mutableState.value = state.value.copy(
            storageBusy = true, storageError = false, storageOperation = operation,
            retryingStorage = retrying, corruptGrade = null, corruptStore = false,
        )
        viewModelScope.launch {
            try {
                action()
                retryStorage = null
                mutableState.value = state.value.copy(
                    storageBusy = false, storageErrorDismissible = false,
                    storageOperation = null, retryingStorage = false,
                )
            } catch (error: CancellationException) {
                throw error
            } catch (error: CorruptClassProgress) {
                showStorageError(corruptGrade = error.grade)
            } catch (_: CorruptionException) {
                showStorageError(corruptStore = true)
            } catch (_: IOException) {
                showStorageError()
            } catch (_: IllegalArgumentException) {
                showStorageError()
            }
        }
    }

    private fun showStorageError(corruptGrade: Int? = null, corruptStore: Boolean = false) {
        val current = state.value
        // The session may already have accepted the answer, even if recovery failed.
        mutableState.value = current.copy(
            storageBusy = false, storageError = true, storageErrorDismissible = current.route != Route.SESSION,
            retryingStorage = false, corruptGrade = corruptGrade, corruptStore = corruptStore,
        )
    }

    private fun updateProgress(progress: GradeProgress): ProgressMetrics? {
        gradeProgress = progress
        val current = state.value
        return current.grade?.let { progress.metrics(it, content?.questions) } ?: current.progress
    }

    private fun applySessionProgress(saved: ClassProgress, number: Long): Boolean {
        val metrics = updateProgress(saved.progress)
        mutableState.value = state.value.copy(progress = metrics, lastLesson = saved.lastLesson)
        if (saved.progress.session == number) return true
        leaveLesson(sessionOrigin)
        mutableState.value = state.value.copy(sessionExpired = true)
        return false
    }

    private fun load(grade: Int, route: Route, lastLesson: LessonScope?) {
        loadJob?.cancel()
        content = null
        session = null
        val summary = state.value.summary.takeIf { state.value.grade == grade }
        mutableState.value = LearningState(
            route = route, grade = grade, summary = summary, progress = gradeProgress.metrics(grade, null),
            soundEnabled = state.value.soundEnabled, storageBusy = state.value.storageBusy, lastLesson = lastLesson,
            storageOperation = state.value.storageOperation
        )
        loadJob = viewModelScope.launch {
            try {
                val bank = repository.loadContent(grade)
                currentCoroutineContext().ensureActive()
                val directions = studyCatalog(grade, bank.questions)
                content = bank
                mutableState.value = state.value.copy(
                    contentStatus = if (directions.any { it.canStart }) ContentStatus.READY else ContentStatus.EMPTY,
                    directions = directions,
                    progress = gradeProgress.metrics(grade, bank.questions)
                )
            } catch (error: CancellationException) {
                throw error
            } catch (error: IOException) {
                currentCoroutineContext().ensureActive()
                mutableState.value = state.value.copy(
                    contentStatus = if (generateSequence<Throwable>(error) { it.cause }.any { it is FileNotFoundException }) {
                        ContentStatus.UNAVAILABLE
                    } else ContentStatus.ERROR
                )
            } catch (error: IllegalArgumentException) {
                currentCoroutineContext().ensureActive()
                mutableState.value = state.value.copy(contentStatus = ContentStatus.ERROR)
            }
        }
    }

    private fun report(
        event: LearningAnalyticsEvent,
        grade: Int?,
        direction: Direction? = null,
        topicId: String? = null,
    ) {
        if (grade == null) return
        try {
            analytics?.log(event, grade, direction, topicId)
        } catch (_: RuntimeException) {
            // A reporting failure must not turn a successful action into a storage error.
        } catch (_: LinkageError) {
            // Learning remains available if an optional SDK reference cannot be loaded.
        }
    }

    private fun startLesson(direction: Direction, sectionId: String?, origin: Route, choosingTopic: Boolean = false) {
        val current = state.value
        val grade = current.grade ?: return
        val bank = content ?: return
        val catalogue = current.directions.firstOrNull { it.direction == direction && it.canStart } ?: return
        val section = sectionId?.let { id -> catalogue.sections.firstOrNull { it.id == id } ?: return }
        val prepared = engine.startSession(bank.questions, grade, direction, progress = gradeProgress,
            questionIds = section?.questionIds) ?: return
        storage(StorageOperation.START_LESSON) {
            val metrics = updateProgress(progressRepository.beginSession(grade))
            sessionNumber = gradeProgress.session
            session = prepared
            sessionOrigin = origin
            mutableState.value = state.value.copy(
                route = Route.SESSION, direction = direction, section = section,
                current = prepared.questionUi(), summary = null, progress = metrics,
            )
            if (choosingTopic && section != null) {
                report(LearningAnalyticsEvent.TOPIC_SELECTED, grade, direction, section.id)
            }
            report(LearningAnalyticsEvent.TRAINING_STARTED, grade, direction, section?.id)
        }
    }

    private fun onQuestionAction(event: LearningEvent.QuestionAction) {
        val current = state.value
        val active = session ?: return
        val screen = current.current ?: return
        if (current.route != Route.SESSION || event.questionId != screen.question.id) return

        when (val action = event.action) {
            AnswerAction.Confirm -> if (screen.canConfirm) {
                val answer = requireNotNull(screen.draft)
                val confirmation = active.submitAnswer(answer)
                val timestamp = System.currentTimeMillis()
                val direction = requireNotNull(screen.question.direction)
                val number = sessionNumber
                storage(StorageOperation.SAVE_ANSWER) {
                    val progress = progressRepository.record(confirmation.grade, number, confirmation, direction, timestamp)
                    if (progress.session == number) {
                        val metrics = updateProgress(progress)
                        mutableState.value = state.value.copy(
                            progress = metrics, current = screen.copy(confirmation = confirmation, selectedLeftId = null)
                        )
                    } else {
                        applySessionProgress(progressRepository.snapshot(confirmation.grade), number)
                    }
                }
            }
            AnswerAction.Next -> if (screen.confirmation != null) {
                if (active.isLastQuestion) {
                    val summary = SessionSummary(active.finish(), active.questions)
                    val grade = requireNotNull(current.grade)
                    val number = sessionNumber
                    val lesson = LessonScope(requireNotNull(current.direction), current.section?.id, current.section?.title)
                    storage(StorageOperation.SAVE_RESULT) {
                        val saved = progressRepository.finish(
                            grade, number, LastResult(summary.result.correctCount, summary.result.totalCount), lesson
                        )
                        if (applySessionProgress(saved, number)) {
                            session = null
                            mutableState.value = state.value.copy(route = Route.RESULT, current = null, summary = summary)
                            report(LearningAnalyticsEvent.TRAINING_COMPLETED, grade, lesson.direction, lesson.topicId)
                        }
                    }
                } else {
                    active.moveToNext()
                    mutableState.value = current.copy(current = active.questionUi())
                }
            }
            else -> if (screen.confirmation == null) {
                mutableState.value = current.copy(current = screen.edit(action))
            }
        }
    }

    private fun back() {
        val current = state.value
        if (current.confirmReset) {
            mutableState.value = current.copy(confirmReset = false)
            return
        }
        when (current.route) {
            Route.CLASS -> current.classReturnRoute?.let {
                mutableState.value = current.copy(route = it, classReturnRoute = null)
            } ?: Unit
            Route.HOME -> Unit
            Route.TOPICS -> leaveLesson(Route.HOME)
            Route.PROGRESS, Route.SETTINGS -> mutableState.value = current.copy(route = Route.HOME, resetCompleted = false)
            Route.RESULT -> leaveLesson(Route.TOPICS)
            Route.SESSION -> mutableState.value = current.copy(confirmExit = !current.confirmExit)
            Route.REVIEW -> mutableState.value = current.copy(route = Route.RESULT)
        }
    }

    private fun leaveLesson(destination: Route) {
        session = null
        val current = state.value
        mutableState.value = current.copy(
            route = destination, direction = current.direction.takeIf { destination == Route.TOPICS },
            section = null, current = null, summary = null, confirmExit = false
        )
    }

    private fun TestSession.questionUi() = QuestionUi(currentQuestion, currentIndex + 1, questions.size)
}

internal fun QuestionUi.edit(action: AnswerAction): QuestionUi {
    val task = question.task
    return when (action) {
        is AnswerAction.Choose -> if (task is QuestionTask.SingleChoice && task.options.any { it.id == action.optionId }) {
            copy(draft = Answer.SingleChoice(action.optionId))
        } else this
        is AnswerAction.Input -> if (task is QuestionTask.TextInput && task.fields.any { it.id == action.fieldId }) {
            val fields = (draft as? Answer.TextInput)?.fields.orEmpty().filterNot { it.fieldId == action.fieldId }
            copy(draft = Answer.TextInput(fields + FieldAnswer(action.fieldId, action.value)))
        } else this
        is AnswerAction.Left -> if (task is QuestionTask.Matching && task.left.any { it.id == action.id }) {
            copy(selectedLeftId = action.id.takeUnless { it == selectedLeftId })
        } else this
        is AnswerAction.Right -> if (task is QuestionTask.Matching && selectedLeftId != null && task.right.any { it.id == action.id }) {
            val pairs = (draft as? Answer.Matching)?.pairs.orEmpty()
            if (action.keepExistingPairs && pairs.any { it.leftId != selectedLeftId && it.rightId == action.id }) return this
            val remaining = pairs.filterNot { it.leftId == selectedLeftId || it.rightId == action.id }
            copy(draft = Answer.Matching(remaining + MatchedPair(selectedLeftId, action.id)), selectedLeftId = null)
        } else this
        is AnswerAction.RemovePair -> if (task is QuestionTask.Matching) {
            val pairs = (draft as? Answer.Matching)?.pairs.orEmpty()
            copy(draft = Answer.Matching(pairs.filterNot { it.leftId == action.leftId }),
                selectedLeftId = selectedLeftId.takeUnless { it == action.leftId })
        } else this
        is AnswerAction.SequenceItem -> if (task is QuestionTask.Sequence && task.items.any { it.id == action.id }) {
            val order = (draft as? Answer.Sequence)?.orderIds.orEmpty()
            copy(draft = Answer.Sequence(if (action.id in order) order - action.id else order + action.id))
        } else this
        is AnswerAction.MoveSequenceItem -> if (task is QuestionTask.Sequence && (action.offset == -1 || action.offset == 1)) {
            val order = (draft as? Answer.Sequence)?.orderIds.orEmpty()
            val from = order.indexOf(action.id)
            val to = from + action.offset
            if (from < 0 || to !in order.indices) this else {
                val moved = order.toMutableList()
                moved.add(to, moved.removeAt(from))
                copy(draft = Answer.Sequence(moved))
            }
        } else this
        AnswerAction.Confirm, AnswerAction.Next -> this
    }
}
