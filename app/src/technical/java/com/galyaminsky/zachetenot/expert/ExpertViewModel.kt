package com.galyaminsky.zachetenot.expert

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.galyaminsky.zachetenot.AnswerAction
import com.galyaminsky.zachetenot.QuestionUi
import com.galyaminsky.zachetenot.domain.catalog.AppCatalog
import com.galyaminsky.zachetenot.domain.content.ContentRepository
import com.galyaminsky.zachetenot.domain.model.ContentBundle
import com.galyaminsky.zachetenot.domain.model.Direction
import com.galyaminsky.zachetenot.domain.model.Question
import com.galyaminsky.zachetenot.domain.model.QuestionTask
import com.galyaminsky.zachetenot.domain.model.Topic
import com.galyaminsky.zachetenot.domain.test.TestSession
import com.galyaminsky.zachetenot.edit
import java.io.IOException
import java.time.Instant
import kotlin.reflect.KClass
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

internal enum class ExpertFormat(val type: KClass<out QuestionTask>) {
    CHOICE(QuestionTask.SingleChoice::class), TEXT(QuestionTask.TextInput::class),
    MATCHING(QuestionTask.Matching::class), SEQUENCE(QuestionTask.Sequence::class)
}
internal enum class ReviewFilter { UNREVIEWED, ACCEPTED, NEEDS_CORRECTION }
internal enum class ExpertSearch { TEXT, EXACT_ID }
internal enum class ExpertNotice { SAVED, SAVE_ERROR, EXPORTED, EXPORT_ERROR }

internal data class ExpertQuestionKey(val grade: Int, val id: String)
internal data class ExpertTopic(val grade: Int, val topic: Topic)
internal data class ExpertNavigation(val destination: ExpertQuestionKey?)

internal val Question.expertKey get() = ExpertQuestionKey(grade, id)

internal sealed interface ExpertEvent {
    data class Grade(val value: Int?) : ExpertEvent
    data class DirectionFilter(val value: Direction?) : ExpertEvent
    data class TopicFilter(val value: ExpertTopic?) : ExpertEvent
    data class FormatFilter(val value: ExpertFormat?) : ExpertEvent
    data class StatusFilter(val value: ReviewFilter?) : ExpertEvent
    data class SearchMode(val value: ExpertSearch) : ExpertEvent
    data class Query(val text: String) : ExpertEvent
    data class Open(val key: ExpertQuestionKey) : ExpertEvent
    data class Move(val offset: Int) : ExpertEvent
    data class Reviewer(val name: String) : ExpertEvent
    data class Comment(val text: String) : ExpertEvent
    data class Save(val decision: PedagogicalDecision) : ExpertEvent
    data class PracticeAnswer(val action: AnswerAction) : ExpertEvent
    data object Reload : ExpertEvent
    data object ResetFilters : ExpertEvent
    data object Back : ExpertEvent
    data object DiscardDraft : ExpertEvent
    data object KeepDraft : ExpertEvent
    data object Practice : ExpertEvent
    data object LeavePractice : ExpertEvent
}

internal data class ExpertState(
    val loading: Boolean = true,
    val loadError: Boolean = false,
    val failedGrades: List<Int> = emptyList(),
    val busy: Boolean = false,
    val bundles: Map<Int, ContentBundle> = emptyMap(),
    val records: Map<ReviewReference, ExpertRecord> = emptyMap(),
    val grade: Int? = null,
    val direction: Direction? = null,
    val topic: ExpertTopic? = null,
    val format: ExpertFormat? = null,
    val reviewFilter: ReviewFilter? = null,
    val search: ExpertSearch = ExpertSearch.TEXT,
    val query: String = "",
    val selectedKey: ExpertQuestionKey? = null,
    val queuePosition: Int = 0,
    val reviewer: String = "",
    val comment: String = "",
    val pendingNavigation: ExpertNavigation? = null,
    val practice: QuestionUi? = null,
    val notice: ExpertNotice? = null,
) {
    private val questions by lazy { bundles.toSortedMap().values.flatMap { it.questions } }
    val totalCount get() = questions.size

    val availableTopics by lazy {
        bundles.toSortedMap().filterKeys { grade == null || grade == it }.flatMap { (classNumber, bank) ->
            val ids = bank.questions.asSequence().filter { direction == null || it.direction == direction }
                .map { it.topicId }.toSet()
            bank.topics.filter { it.id in ids }.sortedBy { it.order }.map { ExpertTopic(classNumber, it) }
        }
    }

    fun reference(question: Question): ReviewReference? =
        bundles[question.grade]?.packageMetadata?.let { ReviewReference.from(it, question) }

    fun record(question: Question): ExpertRecord? = reference(question)?.let(records::get)

    val checkedCount by lazy { questions.count { record(it) != null } }
    val exportCounts by lazy { records.keys.groupingBy { it.grade }.eachCount().toSortedMap() }

    val filtered by lazy {
        val term = query.trim()
        questions.filter { question ->
            (grade == null || question.grade == grade) &&
                (direction == null || question.direction == direction) &&
                (topic == null || (question.grade == topic.grade && question.topicId == topic.topic.id)) &&
                (format == null || format.type == question.task::class) &&
                (term.isEmpty() || when (search) {
                    ExpertSearch.EXACT_ID -> question.id == term
                    ExpertSearch.TEXT -> question.text.contains(term, ignoreCase = true) ||
                        question.stimulus.contains(term, ignoreCase = true)
                }) &&
                when (reviewFilter) {
                    null -> true
                    ReviewFilter.UNREVIEWED -> record(question) == null
                    ReviewFilter.ACCEPTED -> record(question)?.decision == PedagogicalDecision.ACCEPTED
                    ReviewFilter.NEEDS_CORRECTION -> record(question)?.decision == PedagogicalDecision.NEEDS_CORRECTION
                }
        }
    }
    val checkedInResults by lazy { filtered.count { record(it) != null } }
    val selected by lazy { selectedKey?.let { key -> bundles[key.grade]?.questions?.firstOrNull { it.id == key.id } } }
    val selectedPosition by lazy { filtered.indexOfFirst { it.expertKey == selectedKey } }
    val previous get() = filtered.getOrNull((if (selectedPosition >= 0) selectedPosition else queuePosition) - 1)
    val next get() = filtered.getOrNull(if (selectedPosition >= 0) selectedPosition + 1 else queuePosition)
    val hasDraft get() = selected?.let { comment != record(it)?.comment.orEmpty() } == true
    val canSave get() = selected != null && reviewer.isNotBlank() && comment.isNotBlank() && !busy
    val canExport get() = records.isNotEmpty() && !loading && !loadError && !busy && selected == null
}

internal class ExpertViewModel(
    private val repository: ContentRepository,
    private val store: ExpertReviewStore,
) : ViewModel() {
    private val mutableState = MutableStateFlow(ExpertState(loading = false))
    val state = mutableState.asStateFlow()
    private var practiceSession: TestSession? = null
    private var exportSnapshot: List<ExpertRecord>? = null

    init { load() }

    fun onEvent(event: ExpertEvent) {
        val current = state.value
        if (current.busy || current.loading) return
        if (current.pendingNavigation != null && event != ExpertEvent.DiscardDraft &&
            event != ExpertEvent.KeepDraft && event != ExpertEvent.Back) return

        when (event) {
            is ExpertEvent.Grade -> changeCatalog { it.copy(grade = event.value, topic = null) }
            is ExpertEvent.DirectionFilter -> changeCatalog { it.copy(direction = event.value, topic = null) }
            is ExpertEvent.TopicFilter -> changeCatalog { it.copy(topic = event.value) }
            is ExpertEvent.FormatFilter -> changeCatalog { it.copy(format = event.value) }
            is ExpertEvent.StatusFilter -> changeCatalog { it.copy(reviewFilter = event.value) }
            is ExpertEvent.SearchMode -> changeCatalog { it.copy(search = event.value) }
            is ExpertEvent.Query -> changeCatalog { it.copy(query = event.text) }
            is ExpertEvent.Open -> if (current.selected == null && current.filtered.any { it.expertKey == event.key }) navigate(event.key)
            is ExpertEvent.Move -> if (current.selected != null && current.practice == null) {
                val destination = when (event.offset) {
                    -1 -> current.previous
                    1 -> current.next
                    else -> null
                }
                destination?.let { requestNavigation(it.expertKey) }
            }
            is ExpertEvent.Reviewer -> if (current.selected != null) mutableState.value = current.copy(reviewer = event.name)
            is ExpertEvent.Comment -> if (current.selected != null) mutableState.value = current.copy(comment = event.text)
            is ExpertEvent.Save -> save(event.decision)
            is ExpertEvent.PracticeAnswer -> answer(event.action)
            ExpertEvent.Reload -> if (current.selected == null) load()
            ExpertEvent.ResetFilters -> changeCatalog {
                it.copy(grade = null, direction = null, topic = null, format = null, reviewFilter = null, query = "")
            }
            ExpertEvent.Back -> when {
                current.pendingNavigation != null -> mutableState.value = current.copy(pendingNavigation = null)
                current.practice != null -> leavePractice()
                current.selected != null -> requestNavigation(null)
                else -> Unit
            }
            ExpertEvent.DiscardDraft -> current.pendingNavigation?.let { navigate(it.destination) }
            ExpertEvent.KeepDraft -> mutableState.value = current.copy(pendingNavigation = null)
            ExpertEvent.Practice -> practice()
            ExpertEvent.LeavePractice -> leavePractice()
        }
    }

    private fun load() {
        mutableState.value = state.value.copy(loading = true, loadError = false, failedGrades = emptyList(), notice = null)
        viewModelScope.launch {
            val records = try {
                store.read().associateBy { it.reference }
            } catch (_: IOException) {
                mutableState.value = state.value.copy(loading = false, loadError = true)
                return@launch
            } catch (_: IllegalArgumentException) {
                mutableState.value = state.value.copy(loading = false, loadError = true)
                return@launch
            }
            val bundles = mutableMapOf<Int, ContentBundle>()
            val failed = mutableListOf<Int>()
            for (grade in AppCatalog.grades) {
                try {
                    val bundle = repository.loadContent(grade)
                    require(bundle.packageMetadata?.grade == grade)
                    bundles[grade] = bundle
                } catch (_: IOException) {
                    failed += grade
                } catch (_: IllegalArgumentException) {
                    failed += grade
                }
            }
            mutableState.value = state.value.copy(
                bundles = bundles.toMap(), records = records, loading = false, failedGrades = failed.toList(),
            )
        }
    }

    private fun changeCatalog(change: (ExpertState) -> ExpertState) {
        val current = state.value
        if (current.selected == null && !current.loadError) mutableState.value = change(current)
    }

    private fun requestNavigation(key: ExpertQuestionKey?) {
        val current = state.value
        if (current.hasDraft) mutableState.value = current.copy(pendingNavigation = ExpertNavigation(key))
        else navigate(key)
    }

    private fun navigate(key: ExpertQuestionKey?) {
        val current = state.value
        val opened = current.copy(selectedKey = key, queuePosition = 0, pendingNavigation = null, notice = null)
        mutableState.value = opened.copy(comment = opened.selected?.let(opened::record)?.comment.orEmpty())
    }

    private fun save(decision: PedagogicalDecision) {
        val current = state.value
        if (!current.canSave || current.practice != null) return
        val reference = current.selected?.let(current::reference) ?: return
        val record = ExpertRecord(reference, decision, current.reviewer.trim(), current.comment, Instant.now().toString())
        operation(ExpertNotice.SAVE_ERROR) {
            val records = store.save(record).associateBy { it.reference }
            mutableState.value = state.value.copy(records = records, notice = ExpertNotice.SAVED,
                queuePosition = current.selectedPosition.takeIf { it >= 0 } ?: current.queuePosition)
        }
    }

    private fun practice() {
        val current = state.value
        val question = current.selected ?: return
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

    fun prepareExport(): Boolean {
        val current = state.value
        if (!current.canExport) return false
        exportSnapshot = current.records.values.toList()
        mutableState.value = current.copy(busy = true, notice = null)
        return true
    }

    fun cancelExport(failed: Boolean = false) {
        if (exportSnapshot == null) return
        exportSnapshot = null
        mutableState.value = state.value.copy(busy = false, notice = if (failed) ExpertNotice.EXPORT_ERROR else null)
    }

    fun export(write: suspend (ByteArray) -> Unit) {
        val records = exportSnapshot
        exportSnapshot = null
        if (records == null) {
            mutableState.value = state.value.copy(notice = ExpertNotice.EXPORT_ERROR)
            return
        }
        operation(ExpertNotice.EXPORT_ERROR) {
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
