package com.galyaminsky.zachetenot.domain.model

data class Question(
    val id: String,
    val topicId: String,
    val ruleId: String,
    val text: String,
    val task: QuestionTask,
    val grade: Int,
    val direction: Direction? = null,
    val difficulty: Int = TestConfig.INITIAL_DIFFICULTY,
    val stimulus: String = "",
    val explanation: String = "",
    val version: String? = null,
    val skillId: String? = null,
    val skillVersion: String? = null,
    val evidenceRefs: List<EvidenceRef> = emptyList(),
    val decisionId: String? = null
) {
    init {
        require(id.isNotBlank() && topicId.isNotBlank() && ruleId.isNotBlank())
        require(grade in 1..4) { "Grade must be between 1 and 4" }
        require(difficulty in TestConfig.DIFFICULTY_LEVELS) { "Invalid difficulty" }
        require(text.isNotBlank()) { "Question text must not be empty" }
        require(listOfNotNull(version, skillId, skillVersion, decisionId).all { it.isNotBlank() })
    }
}

enum class Direction(val label: String) {
    SOUNDS_AND_LETTERS("Звуки и буквы"),
    WORD("Слово"),
    SPELLING("Орфография"),
    PARTS_OF_SPEECH("Части речи"),
    SENTENCE("Предложение"),
    TEXT("Текст")
}

data class EvidenceRef(val id: String, val sourceId: String, val page: Int) {
    init {
        require(id.isNotBlank() && sourceId.isNotBlank() && page > 0)
    }
}
