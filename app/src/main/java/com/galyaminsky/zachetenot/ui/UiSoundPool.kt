package com.galyaminsky.zachetenot.ui

import android.media.AudioAttributes
import android.media.SoundPool
import androidx.activity.ComponentActivity
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.lifecycle.DefaultLifecycleObserver
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleOwner
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import com.galyaminsky.zachetenot.AnswerAction
import com.galyaminsky.zachetenot.LearningEvent
import com.galyaminsky.zachetenot.LearningState
import com.galyaminsky.zachetenot.R
import com.galyaminsky.zachetenot.Route
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

internal val LocalUiTap = staticCompositionLocalOf<() -> Unit> { {} }

// Created on the main thread. Load callbacks and lifecycle events use the same looper.
internal class UiSoundPool(activity: ComponentActivity, private val state: StateFlow<LearningState>) :
    DefaultLifecycleObserver {
    private val lifecycle = activity.lifecycle
    private val pool = SoundPool.Builder().setMaxStreams(1).setAudioAttributes(
        AudioAttributes.Builder().setUsage(AudioAttributes.USAGE_GAME)
            .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION).build()
    ).build()
    private val loaded = mutableSetOf<Int>()
    private val ids: Map<Int, Int>
    private var pending: Int? = null
    private var stream = 0
    private var released = false

    init {
        pool.setOnLoadCompleteListener { _, id, status ->
            if (!released) {
                if (status == 0) loaded += id
                if (pending == id) {
                    pending = null
                    if (status == 0 && canPlay()) start(id)
                }
            }
        }
        ids = listOf(R.raw.tap, R.raw.answer_correct, R.raw.answer_wrong, R.raw.game_win, R.raw.game_lose)
            .associateWith { pool.load(activity.applicationContext, it, 1) }
        lifecycle.addObserver(this)
        activity.lifecycleScope.launch {
            activity.repeatOnLifecycle(Lifecycle.State.RESUMED) {
                // Take a fresh baseline after rotation or backgrounding. Never replay old results.
                var previous = state.value
                state.collect { current ->
                    val confirmation = current.current?.confirmation
                    when {
                        !current.soundEnabled -> stop()
                        current.storageError -> stop()
                        previous.route == Route.SETTINGS && !previous.soundEnabled && current.soundEnabled ->
                            tap()
                        // The series uses the same sample for deletion and a zero result.
                        current.resetCompleted && !previous.resetCompleted -> play(R.raw.game_lose)
                        confirmation != null && previous.current?.confirmation == null ->
                            play(if (confirmation.isCorrect) R.raw.answer_correct else R.raw.answer_wrong)
                        previous.route == Route.SESSION && current.route == Route.RESULT && current.summary != null -> {
                            val result = current.summary.result
                            play(when (result.correctCount) {
                                result.totalCount -> R.raw.game_win
                                0 -> R.raw.game_lose
                                else -> R.raw.tap
                            })
                        }
                    }
                    previous = current
                }
            }
        }
    }

    fun onAction(event: LearningEvent) {
        if (state.value.storageBusy) return
        when (event) {
            is LearningEvent.SetSound -> {
                if (!event.enabled) stop()
                return
            }
            LearningEvent.ResetProgress -> return
            is LearningEvent.QuestionAction -> when (event.action) {
                is AnswerAction.Input, AnswerAction.Confirm -> return
                AnswerAction.Next -> if (state.value.current?.let { it.number == it.total } == true) return
                else -> Unit
            }
            else -> Unit
        }
        tap()
    }

    fun tap() = play(R.raw.tap)

    private fun canPlay() = !released && state.value.soundEnabled &&
        lifecycle.currentState.isAtLeast(Lifecycle.State.RESUMED)

    private fun play(resource: Int) {
        if (!canPlay()) return
        stop()
        val id = ids[resource] ?: return
        if (id in loaded) start(id) else if (id != 0) pending = id
    }

    private fun start(id: Int) {
        stream = pool.play(id, 1f, 1f, 1, 0, 1f)
    }

    private fun stop() {
        pending = null
        if (stream != 0) pool.stop(stream)
        stream = 0
    }

    override fun onPause(owner: LifecycleOwner) = stop()

    override fun onDestroy(owner: LifecycleOwner) {
        released = true
        stop()
        pool.setOnLoadCompleteListener(null)
        pool.release()
    }
}
