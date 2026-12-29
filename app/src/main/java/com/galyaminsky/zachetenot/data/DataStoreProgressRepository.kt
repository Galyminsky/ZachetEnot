package com.galyaminsky.zachetenot.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.galyaminsky.zachetenot.domain.model.ConfirmedAnswer
import com.galyaminsky.zachetenot.domain.model.Direction
import com.galyaminsky.zachetenot.domain.progress.AnswerTally
import com.galyaminsky.zachetenot.domain.progress.GradeProgress
import com.galyaminsky.zachetenot.domain.progress.LastResult
import com.galyaminsky.zachetenot.domain.progress.ProgressRepository
import com.galyaminsky.zachetenot.domain.progress.QuestionRevision
import kotlinx.coroutines.flow.first
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json

private val Context.learningDataStore by preferencesDataStore(name = "learning_progress_v2")

internal data class LessonScope(val direction: Direction, val topicId: String? = null, val topicTitle: String? = null)

internal data class ClassProgress(val progress: GradeProgress = GradeProgress(), val lastLesson: LessonScope? = null)

internal interface LearningProgressRepository : ProgressRepository {
    suspend fun soundEnabled(): Boolean
    suspend fun setSoundEnabled(enabled: Boolean)
    suspend fun snapshot(grade: Int): ClassProgress
    suspend fun selectClass(grade: Int): ClassProgress
    suspend fun finish(grade: Int, session: Long, result: LastResult, lesson: LessonScope): ClassProgress
}

internal class DataStoreProgressRepository(private val dataStore: DataStore<Preferences>) : LearningProgressRepository {
    constructor(context: Context) : this(context.applicationContext.learningDataStore)

    private val selectedGradeKey = intPreferencesKey("selected_grade")
    private val soundKey = booleanPreferencesKey("sound.enabled")

    override suspend fun soundEnabled(): Boolean = dataStore.data.first()[soundKey] ?: true

    override suspend fun setSoundEnabled(enabled: Boolean) {
        dataStore.edit { it[soundKey] = enabled }
    }

    override suspend fun selectedGrade(): Int? = dataStore.data.first()[selectedGradeKey]?.also {
        require(it in 1..4)
    }

    override suspend fun snapshot(grade: Int): ClassProgress = dataStore.data.first().snapshot(key(grade))

    override suspend fun read(grade: Int): GradeProgress = snapshot(grade).progress

    override suspend fun selectGrade(grade: Int): GradeProgress = selectClass(grade).progress

    override suspend fun selectClass(grade: Int): ClassProgress {
        val key = key(grade)
        return dataStore.edit { preferences ->
            preferences.snapshot(key)
            preferences[selectedGradeKey] = grade
        }.snapshot(key)
    }

    override suspend fun beginSession(grade: Int): GradeProgress =
        update(grade) { it.copy(progress = it.progress.beginSession()) }.progress

    override suspend fun record(
        grade: Int, session: Long, answer: ConfirmedAnswer, direction: Direction, timestamp: Long
    ): GradeProgress {
        require(answer.grade == grade)
        return update(grade) { it.copy(progress = it.progress.record(session, answer, direction, timestamp)) }.progress
    }

    override suspend fun finish(grade: Int, session: Long, result: LastResult): GradeProgress =
        finishLesson(grade, session, result, null).progress

    override suspend fun finish(grade: Int, session: Long, result: LastResult, lesson: LessonScope): ClassProgress =
        finishLesson(grade, session, result, lesson)

    private suspend fun finishLesson(grade: Int, session: Long, result: LastResult, lesson: LessonScope?) =
        update(grade) {
            if (session > 0 && session == it.progress.session) {
                ClassProgress(it.progress.finish(session, result), lesson)
            } else it
        }

    override suspend fun reset(grade: Int): GradeProgress =
        update(grade) { ClassProgress(it.progress.reset()) }.progress

    private suspend fun update(grade: Int, change: (ClassProgress) -> ClassProgress): ClassProgress {
        val key = key(grade)
        return dataStore.edit { preferences ->
            val previous = preferences.snapshot(key)
            val updated = change(previous)
            if (updated != previous) preferences[key] = Json.encodeToString(StoredGrade.from(updated))
        }.snapshot(key)
    }

    private fun key(grade: Int): Preferences.Key<String> {
        require(grade in 1..4)
        return stringPreferencesKey("grade_$grade")
    }

    private fun Preferences.snapshot(key: Preferences.Key<String>): ClassProgress =
        get(key)?.let { Json.decodeFromString<StoredGrade>(it).toDomain() } ?: ClassProgress()
}

@Serializable
private data class StoredGrade(
    val session: Long,
    val answers: List<StoredAnswer>,
    val lastResult: StoredResult?
) {
    fun toDomain() = ClassProgress(
        GradeProgress(session, answers.map { it.toDomain() }, lastResult?.toDomain()),
        lastResult?.lesson?.toDomain(),
    )

    companion object {
        fun from(snapshot: ClassProgress) = StoredGrade(
            snapshot.progress.session, snapshot.progress.answers.map { StoredAnswer.from(it) },
            snapshot.progress.lastResult?.let { StoredResult(it.correct, it.total, snapshot.lastLesson?.let(StoredLesson::from)) }
        )
    }
}

@Serializable
private data class StoredAnswer(
    val id: String, val version: String?, val direction: String, val answered: Int,
    val correct: Int, val lastAnsweredAt: Long, val lastSession: Long,
    val lastAnswerCorrect: Boolean? = null,
) {
    fun toDomain() = AnswerTally(
        QuestionRevision(id, version), Direction.valueOf(direction), answered, correct, lastAnsweredAt, lastSession,
        lastAnswerCorrect,
    )

    companion object {
        fun from(answer: AnswerTally) = StoredAnswer(
            answer.revision.id, answer.revision.version, answer.direction.name,
            answer.answered, answer.correct, answer.lastAnsweredAt, answer.lastSession, answer.lastAnswerCorrect,
        )
    }
}

@Serializable
private data class StoredResult(val correct: Int, val total: Int, val lesson: StoredLesson? = null) {
    fun toDomain() = LastResult(correct, total)
}

@Serializable
private data class StoredLesson(val direction: String, val topicId: String?, val topicTitle: String?) {
    fun toDomain() = LessonScope(Direction.valueOf(direction), topicId, topicTitle)

    companion object {
        fun from(lesson: LessonScope) = StoredLesson(lesson.direction.name, lesson.topicId, lesson.topicTitle)
    }
}
