package com.galyaminsky.zachetenot.ui

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.BoxWithConstraintsScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.displayCutout
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.key
import androidx.compose.runtime.saveable.rememberSaveableStateHolder
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.Density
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
import com.galyaminsky.zachetenot.ui.screens.test.TrainingScreen
import com.galyaminsky.zachetenot.ui.screens.topicselection.TopicSelectionScreen
import com.galyaminsky.zachetenot.ui.theme.Background
import com.galyaminsky.zachetenot.ui.theme.Dimens

@Composable
internal fun LearningScreen(state: LearningState, onEvent: (LearningEvent) -> Unit) {
    val back = { onEvent(LearningEvent.Back) }
    val catalogState = rememberSaveableStateHolder()
    BackHandler(
        enabled = state.storageBusy || state.storageError || state.sessionExpired ||
            (state.route != Route.HOME && (state.route != Route.CLASS || state.classReturnRoute != null)),
        onBack = back
    )
    val gradeLabel = state.grade?.let { stringResource(R.string.learning_grade, it) }.orEmpty()
    val sessionLabel = state.section?.title ?: state.direction?.let { directionLabel(it) }.orEmpty()
    Scaffold(
        containerColor = Background,
        bottomBar = {
            if (state.route in mainRoutes) {
                AppNavigationBar(
                    items = listOf(
                        NavItem(stringResource(R.string.home_nav_home), R.drawable.ic_lucide_house),
                        NavItem(stringResource(R.string.nav_progress), R.drawable.ic_lucide_chart_no_axes_column),
                        NavItem(stringResource(R.string.nav_settings), R.drawable.ic_lucide_settings)
                    ),
                    selectedIndex = mainRoutes.indexOf(state.route),
                    onSelect = { onEvent(LearningEvent.OpenTab(mainRoutes[it])) },
                    modifier = Modifier.navigationBarsPadding()
                        .windowInsetsPadding(WindowInsets.displayCutout.only(WindowInsetsSides.Horizontal))
                )
            }
        }
    ) { insets ->
        val modifier = Modifier.padding(insets).consumeWindowInsets(insets)
        key(state.route) {
            when (state.route) {
                Route.CLASS -> if (state.storageBusy) {
                    StatusScreen(ContentStatus.LOADING, gradeLabel, onRetry = {}, modifier = modifier)
                } else ClassSelectionScreen(
                    selectedGrade = state.grade,
                    onGradeSelected = { onEvent(LearningEvent.SelectGrade(it)) },
                    modifier = modifier,
                    onBack = back.takeIf { state.classReturnRoute != null },
                )
                Route.HOME -> catalogState.SaveableStateProvider("home-${state.grade}") {
                    HomeScreen(
                        gradeLabel = gradeLabel,
                        status = state.contentStatus,
                        lastResult = state.progress?.lastResult,
                        lastLesson = state.visibleLastLesson,
                        onDirection = { onEvent(LearningEvent.SelectDirection(it)) },
                        onReload = { onEvent(LearningEvent.Reload) },
                        onSettings = { onEvent(LearningEvent.OpenTab(Route.SETTINGS)) },
                        onChangeGrade = { onEvent(LearningEvent.ChangeGrade) },
                        modifier = modifier,
                        canStart = !state.storageBusy,
                        onRepeat = if (state.canRepeatLastLesson) {
                            { onEvent(LearningEvent.RepeatLastLesson) }
                        } else null,
                    )
                }
                Route.TOPICS -> state.direction?.let { direction ->
                    catalogState.SaveableStateProvider("topics-${state.grade}-${direction.name}") {
                        val catalogue = state.directions.firstOrNull { it.direction == direction }
                        TopicSelectionScreen(
                            gradeLabel = gradeLabel,
                            direction = direction,
                            sections = catalogue?.sections.orEmpty(),
                            hasDirectionLesson = catalogue?.canStart == true,
                            onStart = { onEvent(LearningEvent.StartLesson(it)) },
                            onBack = back,
                            modifier = modifier,
                            canStart = !state.storageBusy,
                        )
                    }
                }
                Route.PROGRESS -> ProgressScreen(
                    gradeLabel = gradeLabel, progress = state.progress,
                    lastLesson = state.visibleLastLesson,
                    loading = state.storageBusy, error = state.storageError, modifier = modifier
                )
                Route.SETTINGS -> SettingsScreen(
                    soundEnabled = state.soundEnabled,
                    onSoundChanged = { onEvent(LearningEvent.SetSound(it)) },
                    gradeLabel = gradeLabel,
                    onGradeClick = { onEvent(LearningEvent.ChangeGrade) },
                    onReset = { onEvent(LearningEvent.RequestReset) },
                    modifier = modifier,
                    enabled = !state.storageBusy,
                    resetCompleted = state.resetCompleted,
                )
                Route.SESSION -> state.current?.let { question ->
                    key(question.question.id) {
                        TrainingScreen(
                            state = question,
                            contextLine = gradeLabel,
                            sessionLabel = state.directions.firstOrNull { it.direction == state.direction }
                                ?.sections?.firstOrNull { question.question.id in it.questionIds }?.title ?: sessionLabel,
                            onExit = back,
                            onAction = { onEvent(LearningEvent.QuestionAction(question.question.id, it)) },
                            modifier = modifier,
                            saving = state.storageBusy,
                            saveError = state.storageError,
                            compact = true,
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
                        onTopics = { onEvent(LearningEvent.BackToTopics) },
                        modifier = modifier
                    )
                }
                Route.REVIEW -> state.summary?.let {
                    ReviewScreen(
                        contextLine = gradeLabel,
                        summary = it,
                        onBack = back,
                        onRetry = { onEvent(LearningEvent.Retry) },
                        modifier = modifier
                    )
                }
            }
        }
    }
    if (state.confirmExit) {
        StateDialog(
            badge = stringResource(R.string.state_confirm_badge),
            title = stringResource(R.string.learning_exit_title),
            message = stringResource(R.string.learning_exit_message),
            primaryLabel = stringResource(R.string.learning_continue),
            onPrimary = { onEvent(LearningEvent.KeepLearning) },
            onDismiss = { onEvent(LearningEvent.KeepLearning) },
            secondaryLabel = stringResource(R.string.learning_leave),
            onSecondary = { onEvent(LearningEvent.LeaveSession) }
        )
    }
    if (state.confirmReset) {
        StateDialog(
            badge = stringResource(R.string.state_confirm_badge),
            title = stringResource(R.string.progress_reset),
            message = stringResource(R.string.progress_reset_message, gradeLabel),
            primaryLabel = stringResource(R.string.progress_reset_confirm),
            onPrimary = { onEvent(LearningEvent.ResetProgress) },
            destructive = true,
            onDismiss = { onEvent(LearningEvent.CancelReset) },
            secondaryLabel = stringResource(R.string.progress_cancel),
            onSecondary = { onEvent(LearningEvent.CancelReset) }
        )
    }
    if (state.storageError) {
        val settings = state.route == Route.SETTINGS
        StateDialog(
            badge = stringResource(if (settings) R.string.nav_settings else R.string.nav_progress),
            title = stringResource(if (settings) R.string.settings_storage_error else R.string.progress_storage_error),
            message = stringResource(if (state.canLeaveAfterStorageError) R.string.learning_save_error_exit_note
                else R.string.progress_storage_retry_note),
            primaryLabel = stringResource(if (settings || state.canLeaveAfterStorageError) R.string.learning_retry_save else R.string.learning_reload),
            onPrimary = { onEvent(LearningEvent.RetryStorage) },
            onDismiss = { onEvent(LearningEvent.DismissStorageError) },
            secondaryLabel = when {
                state.canLeaveAfterStorageError -> stringResource(R.string.learning_leave_training)
                state.storageErrorDismissible -> stringResource(R.string.progress_cancel)
                else -> null
            },
            onSecondary = {
                onEvent(if (state.canLeaveAfterStorageError) LearningEvent.LeaveAfterStorageError
                    else LearningEvent.DismissStorageError)
            },
        )
    }
    if (state.sessionExpired) {
        val dismiss = { onEvent(LearningEvent.DismissSessionExpired) }
        StateDialog(
            badge = stringResource(R.string.nav_progress),
            title = stringResource(R.string.learning_session_expired_title),
            message = stringResource(R.string.learning_session_expired_message),
            primaryLabel = stringResource(if (state.route == Route.TOPICS) R.string.learning_topics else R.string.home_nav_home),
            onPrimary = dismiss,
            onDismiss = dismiss,
        )
    }
}

@Composable
internal fun StudyPage(
    modifier: Modifier = Modifier,
    decoration: (@Composable BoxWithConstraintsScope.() -> Unit)? = null,
    balance: Boolean = false,
    centerBody: Boolean = false,
    verticalArrangement: Arrangement.Vertical = Arrangement.spacedBy(Dimens.Space16),
    content: @Composable ColumnScope.() -> Unit,
) {
    Column(
        modifier = modifier.fillMaxSize().background(color = Background),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Column(
            modifier = Modifier.widthIn(max = Dimens.ContentMaxWidth).fillMaxWidth()
                .then(if (balance || centerBody) Modifier.fillMaxHeight() else Modifier)
                .verticalScroll(rememberScrollState())
                .padding(start = Dimens.ScreenHorizontalPadding, end = Dimens.ScreenHorizontalPadding,
                    top = Dimens.Space8, bottom = Dimens.Space24),
            verticalArrangement = when {
                centerBody -> CenteredStudyBody
                balance -> Arrangement.SpaceBetween
                else -> verticalArrangement
            },
            content = content,
        )
        // The scrollable content takes priority. Decoration only receives the remaining viewport.
        if (decoration != null) {
            BoxWithConstraints(
                modifier = Modifier.widthIn(max = Dimens.ContentMaxWidth).fillMaxSize()
                    .padding(horizontal = Dimens.ScreenHorizontalPadding).padding(bottom = Dimens.Space24),
                contentAlignment = Alignment.Center,
                content = decoration,
            )
        }
    }
}

// Keep navigation at the top. Only distribute space left after measuring the content.
internal object CenteredStudyBody : Arrangement.Vertical {
    override val spacing = Dimens.Space16

    override fun Density.arrange(totalSize: Int, sizes: IntArray, outPositions: IntArray) {
        val gap = spacing.roundToPx()
        val free = (totalSize - sizes.sum() - gap * (sizes.size - 1)).coerceAtLeast(0)
        val innerGaps = (sizes.size - 2).coerceAtLeast(0)
        val extra = minOf(Dimens.Space24.roundToPx(), free / (innerGaps + 2))
        var y = 0
        sizes.forEachIndexed { index, height ->
            if (index == 1) y += (free - innerGaps * extra) / 2
            if (index > 1) y += extra
            outPositions[index] = y
            y += height + gap
        }
    }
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
