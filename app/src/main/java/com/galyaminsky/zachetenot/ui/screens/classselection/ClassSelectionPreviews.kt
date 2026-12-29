package com.galyaminsky.zachetenot.ui.screens.classselection

import androidx.compose.runtime.Composable
import androidx.compose.ui.tooling.preview.Preview
import com.galyaminsky.zachetenot.LearningState
import com.galyaminsky.zachetenot.Route
import com.galyaminsky.zachetenot.ui.LearningScreen
import com.galyaminsky.zachetenot.ui.screens.EnotScreenPreviews
import com.galyaminsky.zachetenot.ui.theme.ZachetEnotTheme

@Preview(name = "Смена класса · возврат в настройки", widthDp = 394, heightDp = 854, showSystemUi = true)
@Preview(name = "Смена класса · крупный текст", widthDp = 320, heightDp = 800, fontScale = 1.3f)
@Composable
private fun SelectedClassPreview() {
    ZachetEnotTheme {
        LearningScreen(state = LearningState(route = Route.CLASS, classReturnRoute = Route.SETTINGS,
            grade = 3, storageBusy = false), onEvent = {})
    }
}

@Preview(name = "Первый запуск · компактный телефон", widthDp = 320, heightDp = 568, showSystemUi = true)
@Preview(name = "Первый выбор класса", widthDp = 390, heightDp = 780)
@Preview(name = "Первый выбор класса · планшет", widthDp = 720, heightDp = 920)
@EnotScreenPreviews
@Composable
private fun UnselectedClassPreview() {
    ZachetEnotTheme {
        ClassSelectionScreen(selectedGrade = null, onGradeSelected = {})
    }
}

@Preview(name = "Старт · альбомный экран", widthDp = 720, heightDp = 360)
@Preview(name = "Старт · крупный текст", widthDp = 320, heightDp = 640, fontScale = 1.6f)
@Preview(name = "Старт · логотип и приветствие", widthDp = 480, heightDp = 1024)
@Preview(name = "Старт · ограниченная высота", widthDp = 360, heightDp = 700)
@Preview(name = "Старт · высокий телефон", widthDp = 394, heightDp = 854, showSystemUi = true)
@Preview(name = "Новый запуск · класс сохранён", widthDp = 390, heightDp = 780)
@EnotScreenPreviews
@Composable
private fun ReturningClassPreview() {
    ZachetEnotTheme {
        LearningScreen(state = LearningState(route = Route.CLASS, grade = 4, storageBusy = false), onEvent = {})
    }
}
