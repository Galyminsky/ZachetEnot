package com.galyaminsky.zachetenot

import com.galyaminsky.zachetenot.domain.model.Direction

internal enum class LearningAnalyticsEvent(val eventName: String) {
    GRADE_SELECTED("grade_selected"),
    DIRECTION_SELECTED("direction_selected"),
    TOPIC_SELECTED("topic_selected"),
    TRAINING_STARTED("training_started"),
    TRAINING_COMPLETED("training_completed"),
    TRAINING_ABANDONED("training_abandoned"),
    ERROR_REVIEW_OPENED("error_review_opened"),
}

internal fun interface LearningAnalytics {
    fun log(event: LearningAnalyticsEvent, grade: Int, direction: Direction?, topicId: String?)
}
