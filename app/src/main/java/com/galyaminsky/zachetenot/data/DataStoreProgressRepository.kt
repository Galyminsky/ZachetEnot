package com.galyaminsky.zachetenot.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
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

internal class DataStoreProgressRepository(private val dataStore: DataStore<Preferences>) : ProgressRepository {
    constructor(context: Context) : this(context.applicationContext.learningDataStore)

    private val selectedGradeKey = intPreferencesKey("selected_grade")

    override suspend fun selectedGrade(): Int? = dataStore.data.first()[selectedGradeKey]?.also {
        require(it in 1..4)
    }

    override suspend fun read(grade: Int): GradeProgress = dataStore.data.first().progress(key(grade))

    override suspend fun selectGrade(grade: Int): GradeProgress {
        val key = key(grade)
        return dataStore.edit { preferences ->
            preferences.progress(key)
            preferences[selectedGradeKey] = grade
        }.progress(key)
    }

    override suspend fun beginSession(grade: Int): GradeProgress = update(grade, GradeProgress::beginSession)

    override suspend fun record(
        grade: Int, session: Long, answer: ConfirmedAnswer, direction: Direction, timestamp: Long
    ): GradeProgress {
        require(answer.grade == grade)
        return update(grade) { progress -> progress.record(session, answer, direction, timestamp) }
    }

    override suspend fun finish(grade: Int, session: Long, result: LastResult): GradeProgress =
        update(grade) { it.finish(session, result) }

    override suspend fun reset(grade: Int): GradeProgress = update(grade, GradeProgress::reset)

    private suspend fun update(grade: Int, change: (GradeProgress) -> GradeProgress): GradeProgress {
        val key = key(grade)
        return dataStore.edit { preferences ->
            val previous = preferences.progress(key)
            val updated = change(previous)
            if (updated != previous) preferences[key] = Json.encodeToString(StoredGrade.from(updated))
        }.progress(key)
    }

    private fun key(grade: Int): Preferences.Key<String> {
        require(grade in 1..4)
        return stringPreferencesKey("grade_$grade")
    }

    private fun Preferences.progress(key: Preferences.Key<String>): GradeProgress =
        get(key)?.let { Json.decodeFromString<StoredGrade>(it).toDomain() } ?: GradeProgress()
}

@Serializable
private data class StoredGrade(
    val session: Long,
    val answers: List<StoredAnswer>,
    val lastResult: StoredResult?
) {
    fun toDomain() = GradeProgress(session, answers.map { it.toDomain() }, lastResult?.toDomain())

    companion object {
        fun from(progress: GradeProgress) = StoredGrade(
            progress.session, progress.answers.map { StoredAnswer.from(it) },
            progress.lastResult?.let { StoredResult(it.correct, it.total) }
        )
    }
}

@Serializable
private data class StoredAnswer(
    val id: String, val version: String?, val direction: String, val answered: Int,
    val correct: Int, val lastAnsweredAt: Long, val lastSession: Long
) {
    fun toDomain() = AnswerTally(
        QuestionRevision(id, version), Direction.valueOf(direction), answered, correct, lastAnsweredAt, lastSession
    )

    companion object {
        fun from(answer: AnswerTally) = StoredAnswer(
            answer.revision.id, answer.revision.version, answer.direction.name,
            answer.answered, answer.correct, answer.lastAnsweredAt, answer.lastSession
        )
    }
}

@Serializable
private data class StoredResult(val correct: Int, val total: Int) {
    fun toDomain() = LastResult(correct, total)
}
