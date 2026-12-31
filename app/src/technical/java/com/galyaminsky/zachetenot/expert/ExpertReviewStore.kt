package com.galyaminsky.zachetenot.expert

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.galyaminsky.zachetenot.domain.model.ContentPackageMetadata
import com.galyaminsky.zachetenot.domain.model.Question
import kotlinx.coroutines.flow.first
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json

private val Context.expertDataStore by preferencesDataStore(name = "expert_review_v1")

@Serializable
internal data class ReviewReference(
    val grade: Int,
    val packageId: String,
    val manifestId: String,
    val contractVersion: String,
    val scoringPolicyVersion: String,
    val questionId: String,
    val questionVersion: String,
    val sourceDecisionId: String
) {
    companion object {
        fun from(metadata: ContentPackageMetadata, question: Question): ReviewReference {
            require(metadata.grade == question.grade)
            return ReviewReference(
                metadata.grade, metadata.packageId, metadata.manifestId, metadata.contractVersion,
                metadata.scoringPolicyVersion, question.id, requireNotNull(question.version),
                requireNotNull(question.decisionId)
            )
        }
    }
}

@Serializable
internal enum class PedagogicalDecision {
    @SerialName("accepted") ACCEPTED,
    @SerialName("needs_correction") NEEDS_CORRECTION
}

@Serializable
internal data class ExpertRecord(
    val reference: ReviewReference,
    val decision: PedagogicalDecision,
    val reviewer: String,
    val comment: String,
    val reviewedAt: String
)

internal class ExpertReviewStore(private val dataStore: DataStore<Preferences>) {
    constructor(context: Context) : this(context.applicationContext.expertDataStore)

    private val decisionsKey = stringPreferencesKey("decisions")

    suspend fun read(): List<ExpertRecord> = dataStore.data.first().records()

    suspend fun save(record: ExpertRecord): List<ExpertRecord> = dataStore.edit { preferences ->
        val records = preferences.records().filterNot { it.reference == record.reference } + record
        preferences[decisionsKey] = Json.encodeToString(records)
    }.records()

    private fun Preferences.records(): List<ExpertRecord> {
        val stored = asMap()[decisionsKey] ?: return emptyList()
        require(stored is String) { "Invalid preference type for decisions" }
        return Json.decodeFromString<List<ExpertRecord>>(stored)
    }
}

@Serializable
internal data class ExpertReviewReport(
    val records: List<ExpertRecord>,
    val reportType: String = "pedagogical_review",
    val reportVersion: Int = 1
)

internal fun expertReport(records: List<ExpertRecord>): ByteArray {
    val json = Json { encodeDefaults = true; prettyPrint = true }
    val sorted = records.sortedWith(compareBy(
        { it.reference.grade }, { it.reference.packageId }, { it.reference.manifestId },
        { it.reference.questionId }, { it.reference.questionVersion }
    ))
    return json.encodeToString(ExpertReviewReport(sorted)).toByteArray(Charsets.UTF_8)
}
