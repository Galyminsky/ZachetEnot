package com.galyaminsky.zachetenot.ui

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.Image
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
import androidx.compose.foundation.layout.size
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
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalWindowInfo
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.galyaminsky.zachetenot.ContentStatus
import com.galyaminsky.zachetenot.LearningEvent
import com.galyaminsky.zachetenot.LearningState
import com.galyaminsky.zachetenot.R
import com.galyaminsky.zachetenot.Route
import com.galyaminsky.zachetenot.StorageOperation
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
    val narrow = screenGutter() == Dimens.Space16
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
                    topGap = if (state.route == Route.HOME && state.contentStatus in
                        listOf(ContentStatus.ERROR, ContentStatus.EMPTY, ContentStatus.UNAVAILABLE)) 0.dp else Dimens.Space4,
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
                Route.CLASS -> if (state.storageBusy && state.storageOperation == StorageOperation.INITIAL_READ) {
                    StatusScreen(ContentStatus.LOADING, gradeLabel, onRetry = {}, modifier = modifier)
                } else ClassSelectionScreen(
                    selectedGrade = state.grade,
                    onGradeSelected = { onEvent(LearningEvent.SelectGrade(it)) },
                    saving = state.storageBusy,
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
                    loading = false, error = false, modifier = modifier,
                    onHome = { onEvent(LearningEvent.OpenTab(Route.HOME)) },
                    onRetry = { onEvent(LearningEvent.RetryStorage) },
                    onRepeat = if (state.canRepeatLastLesson) ({ onEvent(LearningEvent.RepeatLastLesson) }) else null,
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
                            retrying = state.retryingStorage && state.storageOperation == StorageOperation.SAVE_ANSWER,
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
            showBadge = false,
            badge = stringResource(R.string.state_confirm_badge),
            title = stringResource(R.string.learning_exit_title),
            message = stringResource(if (narrow) R.string.learning_exit_short_note else R.string.learning_exit_message),
            primaryLabel = stringResource(if (narrow) R.string.continue_label else R.string.learning_continue),
            onPrimary = { onEvent(LearningEvent.KeepLearning) },
            onDismiss = { onEvent(LearningEvent.KeepLearning) },
            secondaryLabel = stringResource(if (narrow) R.string.learning_exit_short else R.string.learning_leave_training),
            onSecondary = { onEvent(LearningEvent.LeaveSession) }
        )
    }
    if (state.confirmReset) {
        StateDialog(
            showBadge = false,
            badge = stringResource(R.string.state_confirm_badge),
            title = state.grade?.let { stringResource(R.string.learning_reset_title, it) }
                ?: stringResource(R.string.progress_reset),
            message = stringResource(R.string.progress_reset_message),
            primaryLabel = stringResource(R.string.progress_reset_confirm),
            onPrimary = { onEvent(LearningEvent.ResetProgress) },
            destructive = true,
            onDismiss = { onEvent(LearningEvent.CancelReset) },
            secondaryLabel = stringResource(R.string.progress_cancel),
            onSecondary = { onEvent(LearningEvent.CancelReset) }
        )
    }
    if (state.storageError) {
        val operation = state.storageOperation
        val damagedGrade = state.corruptGrade
        val title = when {
            damagedGrade != null -> R.string.learning_progress_corrupt_class
            state.corruptStore -> R.string.learning_progress_corrupt_store
            else -> when (operation) {
                StorageOperation.SAVE_RESULT -> R.string.learning_result_save_error
                StorageOperation.SAVE_ANSWER -> R.string.learning_answer_save_error
                StorageOperation.SAVE_SOUND -> R.string.learning_sound_save_error
                StorageOperation.START_LESSON -> R.string.learning_start_storage_error
                StorageOperation.RESET -> R.string.settings_storage_error
                StorageOperation.INITIAL_READ, StorageOperation.SELECT_CLASS -> R.string.learning_progress_load_error
                null -> R.string.progress_storage_error
            }
        }
        val message = when {
            damagedGrade != null -> stringResource(R.string.learning_progress_corrupt_class_note, damagedGrade)
            state.corruptStore -> stringResource(R.string.learning_progress_corrupt_store_note)
            else -> stringResource(when (operation) {
                StorageOperation.SAVE_RESULT -> R.string.learning_result_save_note
                StorageOperation.SAVE_ANSWER -> R.string.learning_answer_save_note
                StorageOperation.SAVE_SOUND -> R.string.learning_sound_save_note
                StorageOperation.INITIAL_READ, StorageOperation.SELECT_CLASS -> R.string.learning_progress_load_note
                else -> R.string.progress_storage_retry_note
            })
        }
        StateDialog(
            showBadge = false,
            badge = "",
            title = stringResource(title),
            message = message,
            destructive = damagedGrade != null || state.corruptStore,
            primaryLabel = stringResource(when {
                damagedGrade != null -> R.string.progress_reset_confirm
                state.corruptStore -> R.string.learning_progress_recreate_store
                operation == StorageOperation.START_LESSON -> R.string.learning_retry_start
                state.canLeaveAfterStorageError || operation == StorageOperation.SAVE_SOUND ||
                    operation == StorageOperation.RESET -> R.string.learning_retry_save
                else -> R.string.learning_reload
            }),
            onPrimary = {
                onEvent(when {
                    damagedGrade != null -> LearningEvent.RecoverClassProgress
                    state.corruptStore -> LearningEvent.RecoverProgressStore
                    else -> LearningEvent.RetryStorage
                })
            },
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
            showBadge = false,
            badge = stringResource(R.string.nav_progress),
            title = stringResource(R.string.learning_session_expired_title),
            message = stringResource(R.string.learning_session_expired_message),
            primaryLabel = stringResource(if (state.route == Route.TOPICS) R.string.learning_back_to_topics else R.string.learning_back_to_home),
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
    header: (@Composable () -> Unit)? = null,
    footer: (@Composable () -> Unit)? = null,
    topPadding: Dp = Dimens.Space8,
    bottomPadding: Dp = Dimens.Space24,
    content: @Composable ColumnScope.() -> Unit,
) {
    if (header == null && footer == null && decoration == null && !balance && !centerBody) {
        Column(modifier = modifier.fillMaxSize().background(color = Background),
            horizontalAlignment = Alignment.CenterHorizontally) {
            Column(modifier = Modifier.widthIn(max = Dimens.ContentMaxWidth).fillMaxWidth()
                .verticalScroll(rememberScrollState()).padding(horizontal = Dimens.ScreenHorizontalPadding)
                .padding(top = topPadding, bottom = bottomPadding),
                verticalArrangement = verticalArrangement, content = content)
        }
        return
    }
    val gutter = screenGutter()
    val columnWidth = Modifier.widthIn(max = Dimens.ContentMaxWidth + gutter * 2).fillMaxWidth()
    Column(modifier = modifier.fillMaxSize().background(color = Background),
        horizontalAlignment = Alignment.CenterHorizontally) {
        if (header != null) Column(modifier = columnWidth.padding(horizontal = gutter)) { header() }
        Column(modifier = Modifier.fillMaxWidth().weight(1f), horizontalAlignment = Alignment.CenterHorizontally) {
            Column(
                modifier = columnWidth
                    .then(if (balance || centerBody) Modifier.fillMaxHeight() else Modifier)
                    .verticalScroll(rememberScrollState()).padding(horizontal = gutter)
                    .padding(top = topPadding, bottom = bottomPadding),
                verticalArrangement = when {
                    centerBody && header != null -> Arrangement.spacedBy(Dimens.Space16, Alignment.CenterVertically)
                    centerBody -> CenteredStudyBody
                    balance -> Arrangement.SpaceBetween
                    else -> verticalArrangement
                },
                content = content,
            )
            if (decoration != null) BoxWithConstraints(
                modifier = columnWidth.weight(1f).padding(horizontal = gutter),
                contentAlignment = Alignment.Center,
                content = decoration,
            )
        }
        if (footer != null) Column(modifier = columnWidth.padding(horizontal = gutter)) { footer() }
    }
}

@Composable
internal fun screenGutter(): Dp =
    if (with(LocalDensity.current) { LocalWindowInfo.current.containerSize.width.toDp() } <= 320.dp) {
        Dimens.Space16
    } else Dimens.ScreenHorizontalPadding

@Composable
internal fun BoxWithConstraintsScope.FitStudyArtwork(resource: Int, width: Dp, aspect: Float) {
    val fittedWidth = minOf(width, maxWidth, maxHeight * aspect)
    if (fittedWidth >= Dimens.MinTouchTarget) {
        Image(painter = painterResource(resource), contentDescription = null,
            modifier = Modifier.size(fittedWidth, fittedWidth / aspect), contentScale = ContentScale.Fit)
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
