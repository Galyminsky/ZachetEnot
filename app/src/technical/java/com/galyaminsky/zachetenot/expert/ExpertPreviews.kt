package com.galyaminsky.zachetenot.expert

import androidx.compose.runtime.Composable
import androidx.compose.ui.tooling.preview.Preview
import com.galyaminsky.zachetenot.domain.model.ContentBundle
import com.galyaminsky.zachetenot.domain.model.ContentPackageMetadata
import com.galyaminsky.zachetenot.domain.model.Direction
import com.galyaminsky.zachetenot.domain.model.EvidenceRef
import com.galyaminsky.zachetenot.domain.model.Option
import com.galyaminsky.zachetenot.domain.model.Question
import com.galyaminsky.zachetenot.domain.model.QuestionTask
import com.galyaminsky.zachetenot.domain.model.Topic
import com.galyaminsky.zachetenot.ui.theme.ZachetEnotTheme

private val previewQuestion = Question(
    id = "PREVIEW-001", topicId = "topic", ruleId = "rule", grade = 3, direction = Direction.SOUNDS_AND_LETTERS,
    text = "В каком слове первый звук мягкий?",
    task = QuestionTask.SingleChoice(listOf(Option("a", "Мир"), Option("b", "Мост")), "a"),
    explanation = "Гласная и показывает мягкость звука м.", version = "1", decisionId = "preview-decision",
    evidenceRefs = listOf(EvidenceRef("preview-evidence", "preview-source", 12)),
)

private val previewCatalog = ExpertState(
    loading = false,
    bundles = mapOf(3 to ContentBundle(
        topics = listOf(Topic("topic", "Мягкие и твёрдые согласные звуки в начале слова", 1)),
        rules = emptyList(),
        questions = listOf(previewQuestion, previewQuestion.copy(id = "PREVIEW-002", text = "Найди слово с мягким звуком.")),
        packageMetadata = ContentPackageMetadata("2.0.0", "preview", 3, "CF-2.0.0", "preview"),
    )),
)

@Preview(name = "Каталог", widthDp = 360)
@Preview(name = "Каталог · крупный текст", widthDp = 360, fontScale = 1.6f)
@Composable
private fun CatalogPreview() {
    ExpertPreview(state = previewCatalog)
}

@Preview(name = "Нет совпадений", widthDp = 360)
@Composable
private fun EmptyCatalogPreview() {
    ExpertPreview(state = previewCatalog.copy(query = "Нет совпадений"))
}

@Preview(name = "Ошибка чтения", widthDp = 360)
@Composable
private fun ExpertLoadErrorPreview() {
    ExpertPreview(state = ExpertState(loading = false, loadError = true))
}

@Preview(name = "Карточка с черновиком", widthDp = 360)
@Composable
private fun ExpertDraftPreview() {
    ExpertPreview(state = previewCatalog.copy(
        selectedKey = previewQuestion.expertKey, reviewer = "Эксперт", comment = "Уточнить формулировку задания.",
        pendingNavigation = ExpertNavigation(null),
    ))
}

@Composable
private fun ExpertPreview(state: ExpertState) {
    ZachetEnotTheme { ExpertScreen(state = state, onEvent = {}, onExport = {}) }
}
