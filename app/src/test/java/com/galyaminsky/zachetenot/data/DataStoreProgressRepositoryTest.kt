package com.galyaminsky.zachetenot.data

import androidx.datastore.core.CorruptionException
import androidx.datastore.core.DataStore
import androidx.datastore.core.okio.OkioStorage
import androidx.datastore.preferences.core.PreferenceDataStoreFactory
import androidx.datastore.preferences.core.PreferencesSerializer
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import com.galyaminsky.zachetenot.domain.model.Answer
import com.galyaminsky.zachetenot.domain.model.ConfirmedAnswer
import com.galyaminsky.zachetenot.domain.model.Direction
import com.galyaminsky.zachetenot.domain.progress.LastResult
import java.io.File
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancelAndJoin
import kotlinx.coroutines.test.runTest
import okio.FileSystem
import okio.Path.Companion.toPath
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder

class DataStoreProgressRepositoryTest {
    @get:Rule val folder = TemporaryFolder()

    @Test
    fun wrongPreferenceTypesAreIsolatedAndCanBeReplacedWithoutLosingProgress() = runTest {
        withStore(File(folder.root, "types.preferences_pb")) { store, preferences ->
            val session = store.beginSession(4).session
            store.record(4, session, answer(4, "1", 1), Direction.WORD, 1)
            preferences.edit {
                it[stringPreferencesKey("selected_grade")] = "2"
                it[stringPreferencesKey("sound.enabled")] = "true"
            }
            assertNull(store.selectedGrade())
            assertEquals(false, store.soundEnabled())
            preferences.edit { it[intPreferencesKey("selected_grade")] = 5 }
            assertNull(store.selectedGrade())
            store.selectGrade(2)
            store.setSoundEnabled(true)
            assertEquals(2, store.selectedGrade())
            assertTrue(store.soundEnabled())
            assertEquals(1, store.read(4).answers.single().correct)
        }
    }

    @Test
    fun soundDefaultsToOnAndSurvivesGradeChangesResetAndReopen() = runTest {
        val file = File(folder.root, "sound.preferences_pb")
        withStore(file) { store, _ ->
            assertTrue(store.soundEnabled())
            store.selectGrade(1)
            store.setSoundEnabled(false)
            store.selectGrade(4)
            store.reset(4)
            assertEquals(false, store.soundEnabled())
        }
        withStore(file) { store, _ ->
            assertEquals(false, store.soundEnabled())
            val session = store.beginSession(4).session
            store.record(4, session, answer(4, "1", 1), Direction.WORD, 1)
            store.setSoundEnabled(true)
        }
        withStore(file) { store, _ ->
            assertTrue(store.soundEnabled())
            assertEquals(4, store.selectedGrade())
            assertEquals(1, store.read(4).answers.single().correct)
        }
    }

    @Test
    fun reopeningPreservesSelectedGradeAnswersRevisionsAndLastResult() = runTest {
        val file = File(folder.root, "learning.preferences_pb")
        withStore(file) { store, _ ->
            store.selectGrade(2)
            val session = store.beginSession(2).session
            store.record(2, session, answer(2, "1", 1), Direction.WORD, 100)
            store.record(2, session, answer(2, "1", 1), Direction.WORD, 110)
            store.finish(2, session, LastResult(1, 1))
        }
        withStore(file) { store, _ ->
            assertEquals(2, store.selectedGrade())
            val snapshot = store.read(2)
            assertEquals(1, snapshot.answers.single().answered)
            assertEquals(100L, snapshot.answers.single().lastAnsweredAt)
            assertEquals(true, snapshot.answers.single().lastAnswerCorrect)
            assertEquals(LastResult(1, 1), snapshot.lastResult)
            assertNull(store.snapshot(2).lastLesson)
            val session = store.beginSession(2).session
            store.record(2, session, answer(2, "2", 0), Direction.WORD, 200)
            assertEquals(setOf("1", "2"), store.read(2).answers.map { it.revision.version }.toSet())
        }
    }

    @Test
    fun latestLessonScopeSurvivesReopenAndStaleCompletionCannotRestoreItAfterReset() = runTest {
        val file = File(folder.root, "last-lesson.preferences_pb")
        val lesson = LessonScope(Direction.WORD, "single", "Выбор")
        val session = withStore(file) { store, _ ->
            val number = store.beginSession(2).session
            store.finish(2, number, LastResult(1, 1), lesson)
            number
        }
        withStore(file) { store, _ ->
            assertEquals(lesson, store.selectClass(2).lastLesson)
            store.reset(2)
            val stale = store.finish(2, session, LastResult(1, 1), lesson)
            assertNull(stale.lastLesson)
            assertNull(stale.progress.lastResult)
        }
    }

    @Test
    fun resetClearsOnlyTheSelectedClassAndIgnoresLateWrites() = runTest {
        withStore(File(folder.root, "learning.preferences_pb")) { store, _ ->
            val firstSession = store.beginSession(1).session
            val secondSession = store.beginSession(2).session
            store.record(1, firstSession, answer(1, "1", 1), Direction.WORD, 100)
            store.record(2, secondSession, answer(2, "1", 0), Direction.WORD, 200)
            store.finish(1, firstSession, LastResult(1, 1))
            store.selectGrade(1)
            store.reset(1)
            store.record(1, firstSession, answer(1, "1", 1), Direction.WORD, 300)
            assertTrue(store.read(1).answers.isEmpty())
            assertNull(store.read(1).lastResult)
            assertEquals(1, store.read(2).answers.single().answered)
            assertEquals(1, store.selectedGrade())
        }
    }

    @Test
    fun recoveryReplacesOnlyDamagedClassAndIgnoresLateWrites() = runTest {
        withStore(File(folder.root, "damaged.preferences_pb")) { store, preferences ->
            val oldSession = store.beginSession(1).session
            val secondSession = store.beginSession(2).session
            store.record(2, secondSession, answer(2, "1", 1), Direction.WORD, 100)
            store.setSoundEnabled(false)
            store.selectClass(2)

            val gradeKey = stringPreferencesKey("grade_1")
            preferences.edit {
                it[gradeKey] = """{"session":1,"answers":[],"lastResult":{"correct":1,"total":1,"lesson":{"direction":"UNKNOWN","topicId":null,"topicTitle":null}}}"""
            }
            val failure = runCatching { store.selectClass(1) }.exceptionOrNull()
            assertEquals(1, (failure as CorruptClassProgress).grade)
            assertEquals(2, store.selectedGrade())

            val repaired = store.recoverClass(1)
            assertEquals(1, store.selectedGrade())
            assertEquals(repaired, store.recoverClass(1))
            assertTrue(store.record(1, oldSession, answer(1, "1", 1), Direction.WORD, 200).answers.isEmpty())
            assertEquals(1, store.read(2).answers.single().correct)
            assertEquals(false, store.soundEnabled())
        }
    }

    @Test
    fun corruptStoreIsArchivedOnlyAfterExplicitRecovery() = runTest {
        val file = File(folder.root, "corrupt.preferences_pb")
        val damagedBytes = byteArrayOf(0x80.toByte())
        file.writeBytes(damagedBytes)

        withStore(file) { store, _ ->
            assertTrue(runCatching { store.soundEnabled() }.exceptionOrNull() is CorruptionException)
            assertEquals(damagedBytes.toList(), file.readBytes().toList())
            assertTrue(folder.root.listFiles().orEmpty().none { it.extension == "corrupt" })

            store.recoverStore()
            assertTrue(store.soundEnabled())
            assertNull(store.selectedGrade())
            val archive = folder.root.listFiles().orEmpty().single { it.extension == "corrupt" }
            assertEquals(damagedBytes.toList(), archive.readBytes().toList())
        }
    }

    private suspend fun <T> withStore(file: File, block: suspend (DataStoreProgressRepository, DataStore<Preferences>) -> T): T {
        val job = SupervisorJob()
        val scope = CoroutineScope(job + Dispatchers.IO)
        try {
            val dataStore = PreferenceDataStoreFactory.create(
                scope = scope,
                corruptionHandler = progressCorruptionHandler,
                // The Android FileStorage fallback uses File.renameTo in the Windows unit-test JVM.
                storage = OkioStorage(FileSystem.SYSTEM, PreferencesSerializer) { file.absolutePath.toPath() }
            )
            return block(DataStoreProgressRepository(dataStore, file), dataStore)
        } finally {
            job.cancelAndJoin()
        }
    }

    private fun answer(grade: Int, version: String, points: Int) =
        ConfirmedAnswer("id", version, grade, "skill", Answer.SingleChoice("a"), points, "")
}
