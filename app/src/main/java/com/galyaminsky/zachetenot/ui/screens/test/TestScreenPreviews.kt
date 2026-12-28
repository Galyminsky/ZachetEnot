package com.galyaminsky.zachetenot.ui.screens.test

import androidx.compose.runtime.Composable
import androidx.compose.ui.tooling.preview.Preview
import com.galyaminsky.zachetenot.QuestionUi
import com.galyaminsky.zachetenot.domain.model.Answer
import com.galyaminsky.zachetenot.domain.model.Direction
import com.galyaminsky.zachetenot.domain.model.FieldAnswer
import com.galyaminsky.zachetenot.domain.model.MatchedPair
import com.galyaminsky.zachetenot.domain.model.Option
import com.galyaminsky.zachetenot.domain.model.Question
import com.galyaminsky.zachetenot.domain.model.QuestionTask
import com.galyaminsky.zachetenot.domain.model.TextField
import com.galyaminsky.zachetenot.domain.test.TestSession

@Composable
private fun QuestionPreview(task: QuestionTask, text: String, draft: Answer? = null, confirmed: Boolean = false) {
    val question = Question(
        id = "preview", topicId = "topic", ruleId = "rule", text = text,
        task = task, grade = 3, direction = Direction.WORD, explanation = "Проверь форму слова в контексте."
    )
    val confirmation = if (confirmed) TestSession(listOf(question)).submitAnswer(requireNotNull(draft)) else null
    PreviewFrame {
        TestScreen(
            state = QuestionUi(question, 1, 4, draft = draft, confirmation = confirmation),
            contextLine = "3 класс",
            sessionLabel = "Слово",
            onExit = {},
            onAction = {}
        )
    }
}

@Preview
@Composable
private fun ChoicePreview() = QuestionPreview(
    QuestionTask.SingleChoice(listOf(Option("a", "Лес"), Option("b", "Леса")), "a"),
    "Какое слово стоит в единственном числе?",
    Answer.SingleChoice("a"),
    confirmed = true
)

@Preview
@Composable
private fun TextPreview() = QuestionPreview(
    QuestionTask.TextInput(listOf(
        TextField("a", "Единственное число", listOf("лес")),
        TextField("b", "Множественное число", listOf("леса"))
    )),
    "Запиши обе формы слова.",
    Answer.TextInput(listOf(FieldAnswer("a", "лес")))
)

@Preview
@Composable
private fun MatchingPreview() = QuestionPreview(
    QuestionTask.Matching(
        listOf(Option("l1", "Лес"), Option("l2", "Леса")),
        listOf(Option("r1", "Единственное число"), Option("r2", "Множественное число")),
        listOf(MatchedPair("l1", "r1"), MatchedPair("l2", "r2"))
    ),
    "Сопоставь форму и число."
)

@Preview
@Composable
private fun SequencePreview() = QuestionPreview(
    QuestionTask.Sequence(listOf(Option("b", "Л"), Option("a", "А")), listOf("a", "b")),
    "Расположи буквы по алфавиту."
)
