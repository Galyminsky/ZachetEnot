package com.galyaminsky.zachetenot.ui.screens.classselection

import androidx.compose.runtime.Composable
import androidx.compose.ui.tooling.preview.Preview
import com.galyaminsky.zachetenot.ui.theme.ZachetEnotTheme

@Preview(name = "Смена класса · крупный текст", widthDp = 320, heightDp = 800, fontScale = 1.3f)
@Composable
private fun SelectedClassPreview() {
    ZachetEnotTheme {
        ClassSelectionScreen(selectedGrade = 3, onGradeSelected = {}, onBack = {})
    }
}

@Preview(name = "Первый выбор класса", widthDp = 390, heightDp = 780)
@Preview(name = "Первый выбор класса · планшет", widthDp = 720, heightDp = 920)
@Composable
private fun UnselectedClassPreview() {
    ZachetEnotTheme {
        ClassSelectionScreen(selectedGrade = null, onGradeSelected = {})
    }
}

@Preview(name = "Старт · альбомный экран", widthDp = 720, heightDp = 360)
@Preview(name = "Старт · крупный текст", widthDp = 320, heightDp = 640, fontScale = 1.6f)
@Preview(name = "Новый запуск · класс сохранён", widthDp = 390, heightDp = 780)
@Composable
private fun ReturningClassPreview() {
    ZachetEnotTheme { ClassSelectionScreen(selectedGrade = 3, onGradeSelected = {}) }
}
