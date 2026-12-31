package com.galyaminsky.zachetenot.expert

import androidx.datastore.core.DataStore
import androidx.datastore.core.okio.OkioStorage
import androidx.datastore.preferences.core.PreferenceDataStoreFactory
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.PreferencesSerializer
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import com.galyaminsky.zachetenot.data.DataStoreProgressRepository
import com.galyaminsky.zachetenot.domain.content.ContentRepository
import com.galyaminsky.zachetenot.domain.model.Answer
import com.galyaminsky.zachetenot.domain.model.ConfirmedAnswer
import com.galyaminsky.zachetenot.domain.model.ContentBundle
import com.galyaminsky.zachetenot.domain.model.ContentPackageMetadata
import com.galyaminsky.zachetenot.domain.model.Direction
import com.galyaminsky.zachetenot.domain.model.Option
import com.galyaminsky.zachetenot.domain.model.Question
import com.galyaminsky.zachetenot.domain.model.QuestionTask
import java.io.File
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancelAndJoin
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.jsonArray
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive
import okio.FileSystem
import okio.Path.Companion.toPath
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder

class ExpertReviewStoreTest {
    @get:Rule val folder = TemporaryFolder()

    @Test
    fun decisionsSurviveReopeningAndDoNotAffectLearningProgress() = runTest {
        val revision = record("Z87-R1")
        val updated = revision.copy(decision = PedagogicalDecision.NEEDS_CORRECTION, comment = "Уточнить Ё.")
        val otherRevision = record("Z87-R2").copy(reference = revision.reference.copy(
            questionVersion = "Z87-R2", manifestId = "TECH-Z87-RU01-other", sourceDecisionId = "TECH-Z87-RU01-PILOT-0001-Z87-R2"
        ))
        withStores { expert, progress, _ ->
            val session = progress.beginSession(1).session
            progress.record(1, session,
                ConfirmedAnswer("RU01-PILOT-0001", "Z87-R1", 1, "skill", Answer.SingleChoice("a"), 1, ""),
                Direction.WORD, 100)
            expert.save(revision)
            expert.save(updated)
            expert.save(otherRevision)
            assertEquals(1, progress.read(1).answers.single().answered)
        }
        withStores { expert, progress, _ ->
            assertEquals(setOf(updated, otherRevision), expert.read().toSet())
            progress.reset(1)
            assertTrue(progress.read(1).answers.isEmpty())
            assertEquals(setOf(updated, otherRevision), expert.read().toSet())
        }
    }

    @Test
    fun utf8ReportCarriesFactoryTraceabilityAndManualDecision() {
        val review = record("Z87-R1").copy(comment = "Ё, ударе́ние и \"кавычки\"")
        val jsonText = expertReport(listOf(review)).toString(Charsets.UTF_8)
        val report = Json.parseToJsonElement(jsonText).jsonObject
        assertEquals("pedagogical_review", report["reportType"]?.jsonPrimitive?.content)
        assertFalse(report.containsKey("questions"))
        val item = report.getValue("records").jsonArray.single().jsonObject
        val ref = item.getValue("reference").jsonObject
        assertEquals("1", ref["grade"]?.jsonPrimitive?.content)
        assertEquals("RU01-CF2", ref["packageId"]?.jsonPrimitive?.content)
        assertEquals("TECH-Z87-RU01-manifest", ref["manifestId"]?.jsonPrimitive?.content)
        assertEquals("2.0.0", ref["contractVersion"]?.jsonPrimitive?.content)
        assertEquals("CF-2.0.0", ref["scoringPolicyVersion"]?.jsonPrimitive?.content)
        assertEquals("RU01-PILOT-0001", ref["questionId"]?.jsonPrimitive?.content)
        assertEquals("Z87-R1", ref["questionVersion"]?.jsonPrimitive?.content)
        assertEquals("TECH-Z87-RU01-PILOT-0001-Z87-R1", ref["sourceDecisionId"]?.jsonPrimitive?.content)
        assertEquals("accepted", item["decision"]?.jsonPrimitive?.content)
        assertEquals(review.reviewer, item["reviewer"]?.jsonPrimitive?.content)
        assertEquals(review.comment, item["comment"]?.jsonPrimitive?.content)
        assertEquals(review.reviewedAt, item["reviewedAt"]?.jsonPrimitive?.content)
    }

    @Test
    fun browserCountsOnlyTheReviewedRevisionAndSearchesByExactId() {
        val review = record("Z87-R1")
        val ref = review.reference
        val first = Question(
            id = ref.questionId, topicId = "topic", ruleId = "rule", text = "Вопрос",
            task = QuestionTask.SingleChoice(listOf(Option("a", "А"), Option("b", "Б")), "a"),
            grade = ref.grade, version = ref.questionVersion, decisionId = ref.sourceDecisionId,
            direction = Direction.WORD
        )
        val second = first.copy(id = "RU01-PILOT-0002", text = "Подбери проверочное слово", stimulus = "Буква Ё")
        val packageMetadata = ContentPackageMetadata(
            ref.contractVersion, ref.packageId, ref.grade, ref.scoringPolicyVersion, ref.manifestId
        )
        val bank = ContentBundle(emptyList(), emptyList(), listOf(first, second), packageMetadata)
        val state = ExpertState(bundles = mapOf(ref.grade to bank), records = mapOf(ref to review))
        assertEquals(1, state.checkedCount)
        assertEquals(listOf(second), state.copy(reviewFilter = ReviewFilter.UNREVIEWED).filtered)
        assertEquals(listOf(first), state.copy(search = ExpertSearch.EXACT_ID, query = " ${first.id} ").filtered)
        assertTrue(state.copy(search = ExpertSearch.EXACT_ID, query = first.id, direction = Direction.TEXT).filtered.isEmpty())
        assertTrue(state.copy(search = ExpertSearch.EXACT_ID, query = "RU01-PILOT").filtered.isEmpty())
        assertEquals(listOf(second), state.copy(query = "ПРОВЕРОЧНОЕ", grade = ref.grade).filtered)
        assertEquals(listOf(second), state.copy(query = "буква ё").filtered)
        assertTrue(state.copy(query = "буква ё", grade = 4).filtered.isEmpty())
        val revised = bank.copy(questions = listOf(first.copy(version = "Z87-R2")))
        assertEquals(0, state.copy(bundles = mapOf(ref.grade to revised)).checkedCount)
        assertEquals(mapOf(ref.grade to 1), state.copy(bundles = mapOf(ref.grade to revised)).exportCounts)
        assertFalse(state.copy(selectedKey = first.expertKey, comment = review.comment).hasDraft)
        assertTrue(state.copy(selectedKey = first.expertKey, comment = "Исправил основание").hasDraft)
    }

    @OptIn(ExperimentalCoroutinesApi::class)
    @Test
    fun dirtyCommentBlocksSequentialNavigationAndBackUntilDiscardIsConfirmed() = runTest {
        Dispatchers.setMain(StandardTestDispatcher(testScheduler))
        try {
            withStores { store, _, _ ->
                val ref = record("Z87-R1").reference
                val first = Question(id = ref.questionId, topicId = "topic", ruleId = "rule", text = "Вопрос",
                    task = QuestionTask.SingleChoice(listOf(Option("a", "А"), Option("b", "Б")), "a"),
                    grade = ref.grade, version = ref.questionVersion, decisionId = ref.sourceDecisionId,
                    direction = Direction.WORD)
                val second = first.copy(id = "second")
                val viewModel = ExpertViewModel(object : ContentRepository {
                    override suspend fun loadContent(grade: Int) = ContentBundle(
                        emptyList(), emptyList(), if (grade == 1) listOf(first, second) else emptyList(),
                        ContentPackageMetadata(ref.contractVersion, ref.packageId, grade, ref.scoringPolicyVersion, ref.manifestId),
                    )
                }, store)
                viewModel.state.first { !it.loading }
                viewModel.onEvent(ExpertEvent.Open(first.expertKey))
                viewModel.onEvent(ExpertEvent.Comment("Черновик"))
                viewModel.onEvent(ExpertEvent.Move(1))
                assertEquals(first, viewModel.state.value.selected)
                assertEquals(ExpertNavigation(second.expertKey), viewModel.state.value.pendingNavigation)
                viewModel.onEvent(ExpertEvent.KeepDraft)
                assertEquals("Черновик", viewModel.state.value.comment)
                viewModel.onEvent(ExpertEvent.Back)
                assertEquals(ExpertNavigation(null), viewModel.state.value.pendingNavigation)
                assertEquals(first, viewModel.state.value.selected)
                viewModel.onEvent(ExpertEvent.DiscardDraft)
                assertNull(viewModel.state.value.selected)
                assertTrue(store.read().isEmpty())
            }
        } finally {
            Dispatchers.resetMain()
        }
    }

    @Test
    fun invalidDecisionsTypeBlocksReadAndSaveWithoutOverwritingData() = runTest {
        withStores { expert, _, preferences ->
            val key = intPreferencesKey("decisions")
            preferences.edit { it[key] = 42 }
            assertTrue(runCatching { expert.read() }.exceptionOrNull() is IllegalArgumentException)
            assertTrue(runCatching { expert.save(record("Z87-R1")) }.exceptionOrNull() is IllegalArgumentException)
            assertEquals(42, preferences.data.first()[key])
        }
    }

    private suspend fun withStores(
        block: suspend (ExpertReviewStore, DataStoreProgressRepository, DataStore<Preferences>) -> Unit,
    ) {
        val job = SupervisorJob()
        val scope = CoroutineScope(job + Dispatchers.IO)
        fun createStore(name: String) = PreferenceDataStoreFactory.create(
            scope = scope,
            storage = OkioStorage(FileSystem.SYSTEM, PreferencesSerializer) {
                File(folder.root, name).absolutePath.toPath()
            }
        )
        try {
            val preferences = createStore("expert.preferences_pb")
            val progress = DataStoreProgressRepository(createStore("progress.preferences_pb"))
            block(ExpertReviewStore(preferences), progress, preferences)
        } finally {
            job.cancelAndJoin()
        }
    }

    private fun record(version: String) = ExpertRecord(
        ReviewReference(1, "RU01-CF2", "TECH-Z87-RU01-manifest", "2.0.0", "CF-2.0.0",
            "RU01-PILOT-0001", version, "TECH-Z87-RU01-PILOT-0001-$version"),
        PedagogicalDecision.ACCEPTED, "Педагог", "Подтверждено.", "2026-12-28T08:00:00Z"
    )
}
