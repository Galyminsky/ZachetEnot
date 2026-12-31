package com.galyaminsky.zachetenot.domain.model

sealed interface Answer {
    data class SingleChoice(val optionId: String) : Answer
    data class TextInput(val fields: List<FieldAnswer>) : Answer
    data class Matching(val pairs: List<MatchedPair>) : Answer
    data class Sequence(val orderIds: List<String>) : Answer
}

data class FieldAnswer(val fieldId: String, val value: String)
