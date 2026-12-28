package com.galyaminsky.zachetenot.ui

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.key
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import com.galyaminsky.zachetenot.ContentStatus
import com.galyaminsky.zachetenot.LearningEvent
import com.galyaminsky.zachetenot.LearningState
import com.galyaminsky.zachetenot.R
import com.galyaminsky.zachetenot.Route
import com.galyaminsky.zachetenot.domain.model.Direction
import com.galyaminsky.zachetenot.mainRoutes
import com.galyaminsky.zachetenot.ui.components.AppNavigationBar
import com.galyaminsky.zachetenot.ui.components.NavItem
import com.galyaminsky.zachetenot.ui.components.StateDialog
import com.galyaminsky.zachetenot.ui.screens.classselection.ClassSelectionScreen
import com.galyaminsky.zachetenot.ui.screens.home.HomeScreen
import com.galyaminsky.zachetenot.ui.screens.progress.ProgressScreen
import com.galyaminsky.zachetenot.ui.screens.result.ResultScreen
import com.galyaminsky.zachetenot.ui.screens.result.ReviewScreen
import com.galyaminsky.zachetenot.ui.screens.settings.SettingsScreen
import com.galyaminsky.zachetenot.ui.screens.status.StatusScreen
import com.galyaminsky.zachetenot.ui.screens.test.PrepScreen
import com.galyaminsky.zachetenot.ui.screens.test.TestScreen
import com.galyaminsky.zachetenot.ui.screens.topicselection.TopicSelectionScreen
import com.galyaminsky.zachetenot.ui.theme.Background
import com.galyaminsky.zachetenot.ui.theme.Dimens
import com.galyaminsky.zachetenot.ui.theme.InfoContainer

@Composable
internal fun LearningScreen(state: LearningState, onEvent: (LearningEvent) -> Unit) {
    val back = { onEvent(LearningEvent.Back) }
    BackHandler(
        enabled = state.storageBusy || state.storageError || state.sessionExpired ||
            (state.route != Route.HOME && (state.route != Route.CLASS || state.grade != null)),
        onBack = back
    )
    val gradeLabel = state.grade?.let { stringResource(R.string.learning_grade, it) }.orEmpty()
    val sessionLabel = state.topic?.title ?: state.direction?.let { directionLabel(it) }.orEmpty()
    Scaffold(
        containerColor = Background,
        bottomBar = {
            if (state.route in mainRoutes) {
                AppNavigationBar(
                    items = listOf(
                        NavItem(stringResource(R.string.home_nav_home), R.drawable.ic_nav_home),
                        NavItem(stringResource(R.string.learning_directions), R.drawable.ic_nav_grid),
                        NavItem(stringResource(R.string.nav_progress), R.drawable.ic_nav_progress),
                        NavItem(stringResource(R.string.nav_settings), R.drawable.ic_settings)
                    ),
                    selectedIndex = mainRoutes.indexOf(state.route),
                    onSelect = { onEvent(LearningEvent.OpenTab(mainRoutes[it])) },
                    modifier = Modifier.navigationBarsPadding()
                )
            }
        }
    ) { insets ->
        val modifier = Modifier.padding(insets)
        key(state.route) {
            when (state.route) {
                Route.CLASS -> if (state.storageBusy && state.grade == null) {
                    StatusScreen(ContentStatus.LOADING, gradeLabel, onRetry = {}, modifier = modifier)
                } else ClassSelectionScreen(
                    selectedGrade = state.grade,
                    onGradeSelected = { onEvent(LearningEvent.SelectGrade(it)) },
                    modifier = modifier
                )
                Route.HOME, Route.DIRECTIONS -> when {
                    state.contentStatus != ContentStatus.READY -> StatusScreen(
                        status = state.contentStatus,
                        gradeLabel = gradeLabel,
                        onRetry = { onEvent(LearningEvent.Reload) },
                        modifier = modifier
                    )
                    state.route == Route.HOME -> HomeScreen(
                        gradeLabel = gradeLabel,
                        onDirections = { onEvent(LearningEvent.OpenTab(Route.DIRECTIONS)) },
                        modifier = modifier
                    )
                    else -> TopicSelectionScreen(
                        gradeLabel = gradeLabel,
                        directions = state.directions,
                        selected = state.direction,
                        onDirection = { onEvent(LearningEvent.SelectDirection(it)) },
                        onPrepare = { onEvent(LearningEvent.Prepare(it)) },
                        onBack = back,
                        modifier = modifier
                    )
                }
                Route.PROGRESS -> ProgressScreen(
                    gradeLabel = gradeLabel, progress = state.progress,
                    loading = state.storageBusy, error = state.storageError, modifier = modifier
                )
                Route.SETTINGS -> SettingsScreen(
                    gradeLabel = gradeLabel,
                    onGradeClick = { onEvent(LearningEvent.ChangeGrade) },
                    onReset = { onEvent(LearningEvent.RequestReset) },
                    modifier = modifier
                )
                Route.PREP -> PrepScreen(
                    title = sessionLabel,
                    gradeLabel = gradeLabel,
                    count = state.preparedCount,
                    onBack = back,
                    onStart = { onEvent(LearningEvent.Start) },
                    modifier = modifier
                )
                Route.SESSION -> state.current?.let { question ->
                    key(question.question.id) {
                        TestScreen(
                            state = question,
                            contextLine = gradeLabel,
                            sessionLabel = sessionLabel,
                            onExit = back,
                            onAction = { onEvent(LearningEvent.QuestionAction(question.question.id, it)) },
                            modifier = modifier,
                            actionEnabled = !state.storageBusy && !state.storageError
                        )
                    }
                }
                Route.RESULT -> state.summary?.let {
                    ResultScreen(
                        contextLine = gradeLabel,
                        title = sessionLabel,
                        result = it.result,
                        onReview = { onEvent(LearningEvent.Review) },
                        onRetry = { onEvent(LearningEvent.Retry) },
                        onList = { onEvent(LearningEvent.BackToDirections) },
                        modifier = modifier
                    )
                }
                Route.REVIEW -> state.summary?.let {
                    ReviewScreen(
                        contextLine = gradeLabel,
                        summary = it,
                        onBack = back,
                        modifier = modifier
                    )
                }
            }
        }
    }
    if (state.confirmExit) {
        StateDialog(
            illustration = R.drawable.ic_dialog_exit,
            badge = stringResource(R.string.state_confirm_badge),
            title = stringResource(R.string.learning_exit_title),
            message = stringResource(R.string.learning_exit_message),
            primaryLabel = stringResource(R.string.learning_continue),
            onPrimary = { onEvent(LearningEvent.KeepLearning) },
            onDismiss = { onEvent(LearningEvent.KeepLearning) },
            heroColor = InfoContainer,
            secondaryLabel = stringResource(R.string.learning_leave),
            onSecondary = { onEvent(LearningEvent.LeaveSession) }
        )
    }
    if (state.confirmReset) {
        StateDialog(
            illustration = R.drawable.ic_dialog_exit,
            badge = stringResource(R.string.state_confirm_badge),
            title = stringResource(R.string.progress_reset),
            message = stringResource(R.string.progress_reset_message, gradeLabel),
            primaryLabel = stringResource(R.string.progress_reset_confirm),
            onPrimary = { onEvent(LearningEvent.ResetProgress) },
            onDismiss = { onEvent(LearningEvent.CancelReset) },
            heroColor = InfoContainer,
            secondaryLabel = stringResource(R.string.progress_cancel),
            onSecondary = { onEvent(LearningEvent.CancelReset) }
        )
    }
    if (state.storageError) {
        StateDialog(
            illustration = R.drawable.ic_dialog_exit,
            badge = stringResource(R.string.nav_progress),
            title = stringResource(R.string.progress_storage_error),
            message = stringResource(R.string.progress_storage_retry_note),
            primaryLabel = stringResource(R.string.learning_reload),
            onPrimary = { onEvent(LearningEvent.RetryStorage) },
            onDismiss = { onEvent(LearningEvent.DismissStorageError) },
            heroColor = InfoContainer,
            secondaryLabel = if (state.storageErrorDismissible) stringResource(R.string.progress_cancel) else null,
            onSecondary = { onEvent(LearningEvent.DismissStorageError) }
        )
    }
    if (state.sessionExpired) {
        val dismiss = { onEvent(LearningEvent.DismissSessionExpired) }
        StateDialog(
            illustration = R.drawable.ic_dialog_exit,
            badge = stringResource(R.string.nav_progress),
            title = stringResource(R.string.learning_session_expired_title),
            message = stringResource(R.string.learning_session_expired_message),
            primaryLabel = stringResource(R.string.learning_directions),
            onPrimary = dismiss,
            onDismiss = dismiss,
            heroColor = InfoContainer
        )
    }
}

@Composable
internal fun StudyPage(modifier: Modifier = Modifier, content: @Composable ColumnScope.() -> Unit) {
    Column(
        modifier = modifier.fillMaxSize().background(color = Background)
            .verticalScroll(rememberScrollState())
            .padding(horizontal = Dimens.ScreenHorizontalPadding, vertical = Dimens.Space8),
        verticalArrangement = Arrangement.spacedBy(Dimens.Space16),
        content = content
    )
}

@Composable
internal fun directionLabel(direction: Direction): String = stringResource(when (direction) {
    Direction.SOUNDS_AND_LETTERS -> R.string.learning_direction_sounds
    Direction.WORD -> R.string.learning_direction_word
    Direction.SPELLING -> R.string.learning_direction_spelling
    Direction.PARTS_OF_SPEECH -> R.string.learning_direction_parts
    Direction.SENTENCE -> R.string.learning_direction_sentence
    Direction.TEXT -> R.string.learning_direction_text
})
