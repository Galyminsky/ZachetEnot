package com.galyaminsky.zachetenot.data

import com.galyaminsky.zachetenot.domain.model.Direction
import com.galyaminsky.zachetenot.domain.model.Question
import com.galyaminsky.zachetenot.domain.model.TestConfig

internal data class StudySection(val id: String, val title: String, val questionIds: Set<String>)

internal data class StudyDirection(
    val direction: Direction,
    val sections: List<StudySection>,
    val canStart: Boolean,
    private val legacyTopics: Map<String, StudySection>,
) {
    fun resolveSavedSection(id: String?): StudySection? =
        id?.let { sections.firstOrNull { section -> section.id == it } ?: legacyTopics[it] }
}

internal fun studyCatalog(grade: Int, questions: List<Question>): List<StudyDirection> {
    val byDirection = questions.filter { it.grade == grade }.groupBy { it.direction }
    return Direction.entries.mapNotNull { direction ->
        val pool = byDirection[direction]?.distinctBy { it.id } ?: return@mapNotNull null
        val sections = studySectionDefinitions.filter { it.grade == grade && it.direction == direction }
            .mapNotNull { definition ->
                val ids = pool.filter { question -> question.skillId?.let(definition.skillIds::contains) == true }
                    .mapTo(mutableSetOf()) { it.id }
                if (ids.size < TestConfig.MAX_SESSION_QUESTIONS) null
                else StudySection(definition.id, definition.title, ids)
            }
        val legacyTopics = pool.groupBy { it.topicId }.mapNotNull { (id, sourceQuestions) ->
            // A CF topic can span multiple sections or include questions only offered in the direction.
            sections.singleOrNull { section -> sourceQuestions.all { it.id in section.questionIds } }?.let { id to it }
        }.toMap()
        StudyDirection(direction, sections, pool.size >= TestConfig.MAX_SESSION_QUESTIONS, legacyTopics)
    }
}
