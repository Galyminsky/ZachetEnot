package com.galyaminsky.zachetenot.domain.model

data class ContentBundle(
    val topics: List<Topic>,
    val rules: List<Rule>,
    val questions: List<Question>,
    val packageMetadata: ContentPackageMetadata? = null
) {
    fun questionsOf(topicId: String): List<Question> = questions.filter { it.topicId == topicId }

    fun ruleOf(ruleId: String): Rule = rules.first { it.id == ruleId }
}

data class ContentPackageMetadata(
    val contractVersion: String,
    val packageId: String,
    val grade: Int,
    val scoringPolicyVersion: String,
    val manifestId: String
) {
    init {
        require(grade in 1..4)
        require(listOf(contractVersion, packageId, scoringPolicyVersion, manifestId).all { it.isNotBlank() })
    }
}
