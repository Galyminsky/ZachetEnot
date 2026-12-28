package com.galyaminsky.zachetenot.domain.model

object TestConfig {
    const val MAX_SESSION_QUESTIONS = 10
    const val INITIAL_DIFFICULTY = 1
    val DIFFICULTY_LEVELS = 1..3

    // The existing Android test route still uses these limits.
    const val LEGACY_QUESTIONS_PER_TEST = 15
    private const val LEGACY_PASS_THRESHOLD_PERCENT = 90
    const val TIME_LIMIT_MINUTES = 20
    const val BACKGROUND_RESET_SECONDS = 60
    val WARNING_MINUTES = listOf(5, 1)

    fun passesLegacyThreshold(result: TestResult): Boolean =
        result.correctCount * 100 >= LEGACY_PASS_THRESHOLD_PERCENT * result.totalCount
}
