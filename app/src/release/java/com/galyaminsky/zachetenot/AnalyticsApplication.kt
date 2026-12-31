package com.galyaminsky.zachetenot

import android.app.Application
import android.os.Bundle
import com.galyaminsky.zachetenot.domain.model.Direction
import com.google.firebase.FirebaseApp
import com.google.firebase.analytics.FirebaseAnalytics

internal class AnalyticsApplication : Application(), LearningAnalytics {
    private var analytics: FirebaseAnalytics? = null

    override fun onCreate() {
        super.onCreate()
        analytics = try {
            if (FirebaseApp.initializeApp(this) == null) null else FirebaseAnalytics.getInstance(this)
        } catch (_: RuntimeException) {
            null
        } catch (_: LinkageError) {
            null
        }
    }

    override fun log(event: LearningAnalyticsEvent, grade: Int, direction: Direction?, topicId: String?) {
        analytics?.logEvent(event.eventName, Bundle().apply {
            putLong("grade", grade.toLong())
            direction?.let { putString("direction_id", it.name) }
            topicId?.let { putString("topic_id", it) }
        })
    }
}
