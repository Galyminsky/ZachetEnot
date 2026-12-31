package com.galyaminsky.zachetenot.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import com.galyaminsky.zachetenot.ContentStatus
import com.galyaminsky.zachetenot.LearningState
import com.galyaminsky.zachetenot.R
import com.galyaminsky.zachetenot.Route
import com.galyaminsky.zachetenot.data.LessonScope
import com.galyaminsky.zachetenot.data.StudySection
import com.galyaminsky.zachetenot.domain.model.Direction
import com.galyaminsky.zachetenot.domain.progress.AnswerMetrics
import com.galyaminsky.zachetenot.domain.progress.Coverage
import com.galyaminsky.zachetenot.domain.progress.LastResult
import com.galyaminsky.zachetenot.domain.progress.ProgressMetrics
import com.galyaminsky.zachetenot.ui.LearningScreen
import com.galyaminsky.zachetenot.ui.StudyPage
import com.galyaminsky.zachetenot.ui.components.*
import com.galyaminsky.zachetenot.ui.screens.home.HomeScreen
import com.galyaminsky.zachetenot.ui.screens.progress.ProgressScreen
import com.galyaminsky.zachetenot.ui.screens.settings.SettingsScreen
import com.galyaminsky.zachetenot.ui.screens.status.StatusScreen
import com.galyaminsky.zachetenot.ui.screens.topicselection.TopicSelectionScreen
import com.galyaminsky.zachetenot.ui.theme.*

@Preview(name = "402 × 874 · основной", widthDp = 402, heightDp = 874, showSystemUi = true)
@Preview(name = "320 × 640 · 1", widthDp = 320, heightDp = 640, fontScale = 1.0f)
@Preview(name = "360 × 800 · 1", widthDp = 360, heightDp = 800, fontScale = 1.0f)
@Preview(name = "393 × 873 · 1", widthDp = 393, heightDp = 873, fontScale = 1.0f)
@Preview(name = "412 × 915 · 1", widthDp = 412, heightDp = 915, fontScale = 1.0f)
@Preview(name = "600 × 960 · 1", widthDp = 600, heightDp = 960, fontScale = 1.0f)
@Preview(name = "360 × 800 · 1.3", widthDp = 360, heightDp = 800, fontScale = 1.3f)
@Preview(name = "320 × 640 · 1.5", widthDp = 320, heightDp = 640, fontScale = 1.5f)
@Target(AnnotationTarget.FUNCTION)
@Retention(AnnotationRetention.BINARY)
internal annotation class EnotScreenPreviews

@Preview(name = "Хедер, действия и вкладки", widthDp = 360, heightDp = 750)
@Preview(name = "Узкий экран, крупный текст", widthDp = 320, heightDp = 640, fontScale = 1.3f)
@Composable
private fun ControlsPreview() {
    var selected by remember { mutableIntStateOf(0) }
    ZachetEnotTheme {
        StudyPage {
            VariantHeader(label = "3 класс")
            BackButton(onClick = {}, context = "Русский язык")
            AppButton(text = "Начать сессию", onClick = {}, modifier = Modifier.fillMaxWidth())
            AppButton(text = "Выбрать другое направление", onClick = {}, modifier = Modifier.fillMaxWidth(), style = AppButtonStyle.Secondary)
            AppButton(text = "Подтвердить ответ", onClick = {}, modifier = Modifier.fillMaxWidth(), enabled = false)
            AppNavigationBar(
                items = listOf(
                    NavItem("Главная", R.drawable.ic_lucide_house),
                    NavItem("Прогресс", R.drawable.ic_lucide_chart_no_axes_column),
                    NavItem("Настройки", R.drawable.ic_lucide_settings),
                ),
                selectedIndex = selected,
                onSelect = { selected = it },
            )
        }
    }
}

@Preview(name = "Карточки, ввод и обратная связь", widthDp = 390, heightDp = 1000)
@Composable
private fun StudyStatesPreview() {
    var value by remember { mutableStateOf("") }
    ZachetEnotTheme {
        StudyPage {
            InfoChip(text = "3 класс")
            TopicCard(title = "Орфография", description = "Безударные гласные в корне", onClick = {})
            TaskCard(label = "Задание", text = "Подбери проверочное слово.")
            TextAnswerField(label = "Проверочное слово", value = value, onValueChange = { value = it },
                placeholder = "Введи ответ", hint = "", locked = false)
            TextAnswerField(label = "Подтверждённый ответ", value = "лес", onValueChange = {},
                placeholder = "", hint = "", locked = true)
            StepProgressBar(progress = 0.4f, modifier = Modifier.fillMaxWidth())
            AnswerFeedback(isCorrect = true, separateExplanation = true, answer = "лес", explanation = "Под ударением слышится е.")
            AnswerFeedback(isCorrect = false, separateExplanation = true, answer = "лес", explanation = "Поставь гласную под ударение.")
        }
    }
}

@Preview(name = "Приветствие", widthDp = 390, heightDp = 780)
@Composable
private fun WelcomeTemplatePreview() {
    ZachetEnotTheme {
        WelcomeTemplate(title = "Давай потренируемся!", message = "Закрепляй русский язык в своём темпе.",
            support = "Для 1–4 классов", action = "Начать", onAction = {})
    }
}

@Preview(name = "Главная · 402 × 874", widthDp = 402, heightDp = 874, showSystemUi = true)
@Preview(name = "Главная · одна колонка", widthDp = 320, heightDp = 640)
@Preview(name = "Главная", widthDp = 390, heightDp = 780)
@Preview(name = "Главная · последнее занятие", widthDp = 394, heightDp = 854)
@Preview(name = "Главная · планшет", widthDp = 600, heightDp = 960)
@Composable
private fun HomeTemplatePreview() {
    ZachetEnotTheme {
        HomeScreen(gradeLabel = "3 класс", status = ContentStatus.READY, lastResult = LastResult(8, 10),
            lastLesson = LessonScope(Direction.SPELLING, "vowels", "Безударные гласные"),
            onDirection = {}, onReload = {}, onSettings = {}, onChangeGrade = {}, onRepeat = {})
    }
}

@Preview(name = "Главная · учебный пакет отсутствует", widthDp = 390, heightDp = 780)
@Composable
private fun HomeUnavailablePreview() {
    ZachetEnotTheme {
        HomeScreen(gradeLabel = "3 класс", status = ContentStatus.UNAVAILABLE, lastResult = LastResult(8, 10),
            lastLesson = null, onDirection = {}, onReload = {}, onSettings = {}, onChangeGrade = {})
    }
}

@Preview(name = "Темы · цветная карточка", widthDp = 390, heightDp = 820)
@Preview(name = "Темы · длинные названия", widthDp = 320, heightDp = 640, fontScale = 1.3f)
@Composable
private fun TopicsPreview() {
    ZachetEnotTheme {
        TopicSelectionScreen(
            gradeLabel = "4 класс",
            direction = Direction.PARTS_OF_SPEECH,
            sections = listOf(
                StudySection("shared", "Определение частей речи и их грамматических признаков в предложении", emptySet()),
                StudySection("pronoun", "Местоимения", emptySet()),
            ),
            hasDirectionLesson = true,
            onStart = {}, onBack = {},
        )
    }
}

@Preview(name = "Темы · енот под одной темой", widthDp = 394, heightDp = 854, showSystemUi = true)
@EnotScreenPreviews
@Composable
private fun SingleTopicPreview() {
    ZachetEnotTheme {
        TopicSelectionScreen(gradeLabel = "3 класс", direction = Direction.SENTENCE,
            sections = listOf(StudySection("sentence", "Виды предложений и знаки", emptySet())),
            hasDirectionLesson = true, onStart = {}, onBack = {})
    }
}

@Preview(name = "Темы · планшет и крупный текст", widthDp = 800, heightDp = 1024, fontScale = 1.4f)
@Preview(name = "Темы · енот под пятью карточками", widthDp = 600, heightDp = 960)
@Preview(name = "Темы · пять карточек", widthDp = 394, heightDp = 854, showSystemUi = true)
@Preview(name = "Темы · прокрутка", widthDp = 320, heightDp = 520, fontScale = 1.5f)
@Composable
private fun TopicPalettePreview() {
    val titles = listOf("Имена существительные", "Личные местоимения", "Время глагола",
        "Лицо и число глагола", "Начальная форма и вид глагола")
    ZachetEnotTheme {
        TopicSelectionScreen(gradeLabel = "4 класс", direction = Direction.PARTS_OF_SPEECH,
            sections = titles.mapIndexed { index, title -> StudySection("topic-$index", title, emptySet()) },
            hasDirectionLesson = true, onStart = {}, onBack = {})
    }
}

@Preview(name = "Темы · нет заданий", widthDp = 390, heightDp = 780)
@Composable
private fun EmptyTopicsPreview() {
    ZachetEnotTheme {
        TopicSelectionScreen(gradeLabel = "1 класс", direction = Direction.TEXT,
            sections = emptyList(), hasDirectionLesson = false, onStart = {}, onBack = {})
    }
}

@Preview(name = "Прогресс · компактный экран", widthDp = 320, heightDp = 600, fontScale = 1.5f)
@Preview(name = "Прогресс · без ответов", widthDp = 390, heightDp = 780)
@EnotScreenPreviews
@Composable
private fun EmptyProgressPreview() {
    val directions = Direction.entries.associateWith { AnswerMetrics(0, 0, Coverage(0, 55)) }
    ZachetEnotTheme {
        ProgressScreen(gradeLabel = "2 класс",
            progress = ProgressMetrics(AnswerMetrics(0, 0, Coverage(0, 330)), directions, null),
            lastLesson = null, loading = false, error = false)
    }
}

@Preview(name = "Прогресс · крупные цифры", widthDp = 320, heightDp = 720, fontScale = 1.6f)
@Preview(name = "Прогресс · накопленная статистика", widthDp = 390, heightDp = 780)
@EnotScreenPreviews
@Composable
private fun ProgressWithAnswersPreview() {
    val totals = Direction.entries.associateWith { direction ->
        if (direction == Direction.SPELLING) AnswerMetrics(15, 11, Coverage(10, 70))
        else AnswerMetrics(0, 0, Coverage(0, 60))
    }
    ZachetEnotTheme {
        ProgressScreen(gradeLabel = "3 класс",
            progress = ProgressMetrics(AnswerMetrics(15, 11, Coverage(10, 370)), totals, LastResult(8, 10)),
            lastLesson = LessonScope(Direction.SPELLING, "vowels", "Безударные гласные"),
            loading = false, error = false)
    }
}

@Preview(name = "Настройки · узкий экран", widthDp = 320, heightDp = 640, fontScale = 1.4f)
@Preview(name = "Настройки · 412 × 915", widthDp = 412, heightDp = 915, showSystemUi = true)
@Preview(name = "Настройки · 402 × 874", widthDp = 402, heightDp = 874, showSystemUi = true)
@Preview(name = "Настройки · мало высоты", widthDp = 720, heightDp = 360)
@Preview(name = "Настройки · логотип и офлайн", widthDp = 394, heightDp = 854, showSystemUi = true)
@Preview(name = "Настройки", widthDp = 390, heightDp = 780)
@EnotScreenPreviews
@Composable
private fun SettingsTemplatePreview() {
    ZachetEnotTheme {
        LearningScreen(state = LearningState(route = Route.SETTINGS, grade = 4, storageBusy = false), onEvent = {})
    }
}

@Preview(name = "Настройки · звук выключен", widthDp = 320, heightDp = 640, fontScale = 1.3f)
@Composable
private fun MutedSettingsPreview() {
    ZachetEnotTheme {
        LearningScreen(state = LearningState(route = Route.SETTINGS, grade = 2,
            storageBusy = false, soundEnabled = false), onEvent = {})
    }
}

@Preview(name = "Настройки · прогресс сброшен", widthDp = 390, heightDp = 780)
@Composable
private fun SettingsResetDonePreview() {
    ZachetEnotTheme {
        SettingsScreen(gradeLabel = "3 класс", onGradeClick = {}, onReset = {}, resetCompleted = true,
            soundEnabled = false, onSoundChanged = {})
    }
}

@Preview(name = "О приложении · альбомный экран", widthDp = 720, heightDp = 320)
@Preview(name = "О приложении · планшет", widthDp = 768, heightDp = 1024)
@Preview(name = "О приложении", widthDp = 390, heightDp = 780)
@Preview(name = "О приложении · крупный текст", widthDp = 320, heightDp = 660, fontScale = 1.4f)
@Composable
private fun AboutTemplatePreview() {
    ZachetEnotTheme {
        AboutTemplate(title = "О приложении", subtitle = "Офлайн-тренажёр русского языка для 1–4 классов",
            description = "Выбирай темы и закрепляй то, что изучил в школе.",
            close = "Закрыть", onClose = {}) {
            Text(text = "Версия 1.0", style = EnotTypography.BodySmall, color = TextSecondary)
        }
    }
}

@Preview(name = "Сброс · мало высоты", widthDp = 640, heightDp = 320, fontScale = 1.4f)
@Preview(name = "Подтверждение сброса", widthDp = 390, heightDp = 780)
@Composable
private fun ResetDialogPreview() {
    ZachetEnotTheme {
        LearningScreen(state = LearningState(route = Route.SETTINGS, grade = 3,
            storageBusy = false, confirmReset = true), onEvent = {})
    }
}

@Preview(name = "Загрузка", widthDp = 390, heightDp = 780)
@Composable
private fun LoadingPreview() {
    ZachetEnotTheme { StatusScreen(status = ContentStatus.LOADING, gradeLabel = "3 класс", onRetry = {}) }
}

@Preview(name = "Пустой пакет", widthDp = 390, heightDp = 780)
@Composable
private fun EmptyPreview() {
    ZachetEnotTheme {
        LearningScreen(state = LearningState(route = Route.HOME, grade = 3, storageBusy = false,
            contentStatus = ContentStatus.EMPTY), onEvent = {})
    }
}

@Preview(name = "Ошибка · длинная подпись действия", widthDp = 320, heightDp = 580, fontScale = 1.6f)
@Preview(name = "Ошибка загрузки", widthDp = 390, heightDp = 780)
@Composable
private fun ErrorPreview() {
    ZachetEnotTheme {
        LearningScreen(state = LearningState(route = Route.HOME, grade = 3, storageBusy = false,
            contentStatus = ContentStatus.ERROR), onEvent = {})
    }
}

@Preview(name = "Главная · без занятий", widthDp = 394, heightDp = 854, showSystemUi = true)
@Preview(name = "Главная · крупный текст и вкладки", widthDp = 320, heightDp = 640, fontScale = 1.6f)
@Preview(name = "Главная · вкладки", widthDp = 390, heightDp = 844)
@Preview(name = "Главная · горизонтально", widthDp = 760, heightDp = 350, fontScale = 1.3f)
@EnotScreenPreviews
@Composable
private fun HomeNavigationPreview() {
    ZachetEnotTheme {
        LearningScreen(state = LearningState(route = Route.HOME, grade = 2,
            contentStatus = ContentStatus.READY, storageBusy = false), onEvent = {})
    }
}

@Preview(name = "Прогресс · загрузка", widthDp = 360, heightDp = 700)
@Composable
private fun ProgressLoadingPreview() {
    ZachetEnotTheme {
        LearningScreen(state = LearningState(route = Route.PROGRESS, grade = 1), onEvent = {})
    }
}

@Preview(name = "Настройки · ошибка записи", widthDp = 320, heightDp = 640, fontScale = 1.4f)
@Composable
private fun SettingsStorageErrorPreview() {
    ZachetEnotTheme {
        LearningScreen(state = LearningState(route = Route.SETTINGS, grade = 4, storageBusy = false,
            storageError = true, storageErrorDismissible = true,
            storageOperation = com.galyaminsky.zachetenot.StorageOperation.RESET), onEvent = {})
    }
}

@Preview(name = "Темы · запуск недоступен", widthDp = 360, heightDp = 720)
@Composable
private fun BusyTopicsPreview() {
    ZachetEnotTheme {
        TopicSelectionScreen(gradeLabel = "1 класс", direction = Direction.WORD,
            sections = listOf(StudySection("word", "Слова из букв", emptySet())),
            hasDirectionLesson = true, onStart = {}, onBack = {}, canStart = false)
    }
}

@Preview(name = "Прогресс · без банка заданий", widthDp = 390, heightDp = 780)
@Composable
private fun ProgressWithoutBankPreview() {
    ZachetEnotTheme {
        ProgressScreen(gradeLabel = "4 класс", progress = ProgressMetrics(
            AnswerMetrics(20, 17, null), mapOf(Direction.WORD to AnswerMetrics(20, 17, null)), null),
            lastLesson = null, loading = false, error = false)
    }
}
