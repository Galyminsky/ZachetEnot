package com.galyaminsky.zachetenot.expert

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.galyaminsky.zachetenot.AnswerAction
import com.galyaminsky.zachetenot.QuestionUi
import com.galyaminsky.zachetenot.domain.content.ContentRepository
import com.galyaminsky.zachetenot.domain.model.ContentBundle
import com.galyaminsky.zachetenot.domain.model.Direction
import com.galyaminsky.zachetenot.domain.model.Question
import com.galyaminsky.zachetenot.domain.model.QuestionTask
import com.galyaminsky.zachetenot.domain.test.TestSession
import com.galyaminsky.zachetenot.edit
import java.io.IOException
import java.time.Instant
import kotlin.reflect.KClass
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

internal enum class ExpertFormat(val type: KClass<out QuestionTask>) {
    CHOICE(QuestionTask.SingleChoice::class), TEXT(QuestionTask.TextInput::class),
    MATCHING(QuestionTask.Matching::class), SEQUENCE(QuestionTask.Sequence::class)
}
internal enum class ReviewFilter { UNREVIEWED, ACCEPTED, NEEDS_CORRECTION }
internal enum class ExpertNotice { SAVED, SAVE_ERROR, EXPORTED, EXPORT_ERROR }

internal sealed interface ExpertEvent {
    data class Grade(val value: Int) : ExpertEvent
    data class DirectionFilter(val value: Direction?) : ExpertEvent
    data class TopicFilter(val id: String?) : ExpertEvent
    data class FormatFilter(val value: ExpertFormat?) : ExpertEvent
    data class StatusFilter(val value: ReviewFilter?) : ExpertEvent
    data class Query(val text: String) : ExpertEvent
    data class Move(val offset: Int) : ExpertEvent
    data class Reviewer(val name: String) : ExpertEvent
    data class Comment(val text: String) : ExpertEvent
    data class Save(val decision: PedagogicalDecision) : ExpertEvent
    data class PracticeAnswer(val action: AnswerAction) : ExpertEvent
    data object Practice : ExpertEvent
    data object LeavePractice : ExpertEvent
}

internal data class ExpertState(
    val grade: Int = 1,
    val loading: Boolean = true,
    val loadError: Boolean = false,
    val busy: Boolean = false,
    val bundle: ContentBundle? = null,
    val records: Map<ReviewReference, ExpertRecord> = emptyMap(),
    val direction: Direction? = null,
    val topicId: String? = null,
    val format: ExpertFormat? = null,
    val reviewFilter: ReviewFilter? = null,
    val query: String = "",
    val position: Int = 0,
    val reviewer: String = "",
    val comment: String = "",
    val practice: QuestionUi? = null,
    val notice: ExpertNotice? = null
) {
    val availableTopics get() = bundle?.let { bank ->
        val ids = bank.questions.filter { direction == null || direction == it.direction }.map { it.topicId }.toSet()
        bank.topics.filter { it.id in ids }.sortedBy { it.order }
    }.orEmpty()

    fun reference(question: Question): ReviewReference? =
        bundle?.packageMetadata?.let { ReviewReference.from(it, question) }

    fun record(question: Question): ExpertRecord? = reference(question)?.let(records::get)

    val checkedCount get() = bundle?.questions.orEmpty().count { record(it) != null }

    val filtered: List<Question> get() {
        val questions = bundle?.questions.orEmpty()
        if (query.isNotEmpty()) return questions.filter { it.id == query }
        return questions.filter { question ->
            (direction == null || question.direction == direction) &&
                (topicId == null || question.topicId == topicId) &&
                (format == null || format.type == question.task::class) &&
                when (reviewFilter) {
                    null -> true
                    ReviewFilter.UNREVIEWED -> record(question) == null
                    ReviewFilter.ACCEPTED -> record(question)?.decision == PedagogicalDecision.ACCEPTED
                    ReviewFilter.NEEDS_CORRECTION -> record(question)?.decision == PedagogicalDecision.NEEDS_CORRECTION
                }
        }
    }

    val selected get() = filtered.getOrNull(position)
    val canSave get() = selected != null && reviewer.isNotBlank() && comment.isNotBlank() && !busy
}

internal class ExpertViewModel(
    private val repository: ContentRepository,
    private val store: ExpertReviewStore
) : ViewModel() {
    private val mutableState = MutableStateFlow(ExpertState())
    val state = mutableState.asStateFlow()
    private var loadJob: Job? = null
    private var practiceSession: TestSession? = null

    init { selectGrade(1) }

    fun onEvent(event: ExpertEvent) {
        when (event) {
            is ExpertEvent.Grade -> selectGrade(event.value)
            is ExpertEvent.DirectionFilter -> changeFilter { it.copy(direction = event.value, topicId = null) }
            is ExpertEvent.TopicFilter -> changeFilter { it.copy(topicId = event.id) }
            is ExpertEvent.FormatFilter -> changeFilter { it.copy(format = event.value) }
            is ExpertEvent.StatusFilter -> changeFilter { it.copy(reviewFilter = event.value) }
            is ExpertEvent.Query -> changeFilter { it.copy(query = event.text) }
            is ExpertEvent.Move -> move(event.offset)
            is ExpertEvent.Reviewer -> if (!state.value.busy) {
                mutableState.value = state.value.copy(reviewer = event.name)
            }
            is ExpertEvent.Comment -> if (!state.value.busy) {
                mutableState.value = state.value.copy(comment = event.text)
            }
            is ExpertEvent.Save -> save(event.decision)
            is ExpertEvent.PracticeAnswer -> answer(event.action)
            ExpertEvent.Practice -> practice()
            ExpertEvent.LeavePractice -> leavePractice()
        }
    }

    private fun selectGrade(grade: Int) {
        if (state.value.busy || grade !in 1..4) return
        loadJob?.cancel()
        practiceSession = null
        mutableState.value = ExpertState(grade = grade, records = state.value.records, reviewer = state.value.reviewer)
        loadJob = viewModelScope.launch {
            try {
                val reviews = store.read().associateBy { it.reference }
                currentCoroutineContext().ensureActive()
                mutableState.value = state.value.copy(records = reviews)
                val bundle = repository.loadContent(grade)
                requireNotNull(bundle.packageMetadata)
                currentCoroutineContext().ensureActive()
                select(state.value.copy(bundle = bundle, loading = false), 0)
            } catch (error: CancellationException) {
                throw error
            } catch (_: IOException) {
                loadFailed()
            } catch (_: IllegalArgumentException) {
                loadFailed()
            }
        }
    }

    private suspend fun loadFailed() {
        currentCoroutineContext().ensureActive()
        mutableState.value = state.value.copy(loading = false, loadError = true)
    }

    private fun changeFilter(change: (ExpertState) -> ExpertState) {
        val current = state.value
        if (!current.busy && !current.loading) select(change(current).copy(notice = null), 0)
    }

    private fun move(offset: Int) {
        val current = state.value
        if (!current.busy && current.position + offset in current.filtered.indices) {
            select(current.copy(notice = null), current.position + offset)
        }
    }

    private fun select(current: ExpertState, position: Int) {
        val record = current.filtered.getOrNull(position)?.let(current::record)
        mutableState.value = current.copy(
            position = position, reviewer = record?.reviewer ?: current.reviewer,
            comment = record?.comment.orEmpty()
        )
    }

    private fun save(decision: PedagogicalDecision) {
        val current = state.value
        if (!current.canSave) return
        val question = current.selected ?: return
        val reference = current.reference(question) ?: return
        val record = ExpertRecord(reference, decision, current.reviewer.trim(), current.comment, Instant.now().toString())
        operation(ExpertNotice.SAVE_ERROR) {
            val records = store.save(record).associateBy { it.reference }
            val updated = state.value.copy(records = records, notice = ExpertNotice.SAVED)
            val visible = updated.filtered
            val position = visible.indexOfFirst { it.id == question.id }
                .takeIf { it >= 0 } ?: current.position.coerceAtMost((visible.size - 1).coerceAtLeast(0))
            select(updated, position)
        }
    }

    private fun practice() {
        val current = state.value
        val question = current.selected ?: return
        if (current.busy) return
        practiceSession = TestSession(listOf(question))
        mutableState.value = current.copy(practice = QuestionUi(question, 1, 1))
    }

    private fun answer(action: AnswerAction) {
        val current = state.value
        val practice = current.practice ?: return
        val session = practiceSession ?: return
        when (action) {
            AnswerAction.Confirm -> if (practice.canConfirm) {
                val confirmation = session.submitAnswer(requireNotNull(practice.draft))
                mutableState.value = current.copy(practice = practice.copy(confirmation = confirmation, selectedLeftId = null))
            }
            AnswerAction.Next -> if (practice.confirmation != null) leavePractice()
            else -> if (practice.confirmation == null) mutableState.value = current.copy(practice = practice.edit(action))
        }
    }

    private fun leavePractice() {
        practiceSession = null
        mutableState.value = state.value.copy(practice = null)
    }

    fun export(write: suspend (ByteArray) -> Unit) {
        if (state.value.busy) return
        operation(ExpertNotice.EXPORT_ERROR) {
            val records = store.read()
            require(records.isNotEmpty())
            write(expertReport(records))
            mutableState.value = state.value.copy(notice = ExpertNotice.EXPORTED)
        }
    }

    private fun operation(failure: ExpertNotice, action: suspend () -> Unit) {
        mutableState.value = state.value.copy(busy = true, notice = null)
        viewModelScope.launch {
            try {
                action()
            } catch (error: CancellationException) {
                throw error
            } catch (_: IOException) {
                mutableState.value = state.value.copy(notice = failure)
            } catch (_: IllegalArgumentException) {
                mutableState.value = state.value.copy(notice = failure)
            } catch (_: SecurityException) {
                mutableState.value = state.value.copy(notice = failure)
            } finally {
                mutableState.value = state.value.copy(busy = false)
            }
        }
    }
}
