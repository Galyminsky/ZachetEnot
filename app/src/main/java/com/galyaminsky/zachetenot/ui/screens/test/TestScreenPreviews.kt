package com.galyaminsky.zachetenot.ui.screens.test

import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.galyaminsky.zachetenot.LearningState
import com.galyaminsky.zachetenot.QuestionUi
import com.galyaminsky.zachetenot.Route
import com.galyaminsky.zachetenot.SessionSummary
import com.galyaminsky.zachetenot.domain.model.*
import com.galyaminsky.zachetenot.domain.test.TestSession
import com.galyaminsky.zachetenot.ui.LearningScreen
import com.galyaminsky.zachetenot.ui.screens.EnotScreenPreviews
import com.galyaminsky.zachetenot.ui.screens.result.ResultScreen
import com.galyaminsky.zachetenot.ui.screens.result.ReviewScreen
import com.galyaminsky.zachetenot.ui.theme.ZachetEnotTheme

private val choice = QuestionTask.SingleChoice(listOf(Option("a", "Лес"), Option("b", "Леса")), "a")
private val fields = QuestionTask.TextInput(listOf(
    TextField("a", "Единственное число", listOf("лес")),
    TextField("b", "Множественное число", listOf("леса")),
))
private val matching = QuestionTask.Matching(
    listOf(Option("l1", "Лес"), Option("l2", "Леса")),
    listOf(Option("r1", "Единственное число"), Option("r2", "Множественное число")),
    listOf(MatchedPair("l1", "r1"), MatchedPair("l2", "r2")),
)
private val sequence = QuestionTask.Sequence(
    listOf(Option("b", "Л"), Option("a", "А"), Option("c", "Р")),
    listOf("a", "b", "c"),
)
private val exampleQuestions = listOf(
    previewQuestion(choice, "Какое слово стоит в единственном числе?", "choice"),
    previewQuestion(fields, "Запиши обе формы слова.", "text", "Вдали виднеется лес. За рекой тянутся леса."),
    previewQuestion(matching, "Сопоставь форму слова и число.", "matching"),
    previewQuestion(sequence, "Расположи буквы по алфавиту.", "sequence"),
)
private val wrongAnswers = listOf(
    Answer.SingleChoice("b"),
    Answer.TextInput(listOf(FieldAnswer("a", "лес"), FieldAnswer("b", "лес"))),
    Answer.Matching(listOf(MatchedPair("l1", "r2"), MatchedPair("l2", "r1"))),
    Answer.Sequence(listOf("b", "a", "c")),
)

private fun previewQuestion(task: QuestionTask, text: String, id: String, stimulus: String = "") = Question(
    id = id, topicId = "topic", ruleId = "rule", text = text, stimulus = stimulus,
    task = task, grade = 3, direction = Direction.WORD, explanation = "Проверь форму слова в контексте.",
)

@Composable
private fun QuestionPreview(
    index: Int, draft: Answer? = null, confirmed: Boolean = false, selectedLeft: String? = null,
    last: Boolean = false, saving: Boolean = false, material: String? = null,
    keyboardInset: Dp = 0.dp,
) {
    val example = exampleQuestions[index]
    val question = if (material == null) example else example.copy(stimulus = material)
    val confirmation = if (confirmed) TestSession(listOf(question)).submitAnswer(requireNotNull(draft)) else null
    ZachetEnotTheme {
        TrainingScreen(
            state = QuestionUi(question, if (last) 10 else index + 1, 10,
                draft = draft, selectedLeftId = selectedLeft, confirmation = confirmation),
            contextLine = "3 класс", sessionLabel = "Изменение слов по числам", onExit = {}, onAction = {},
            saving = saving, compact = true, modifier = Modifier.padding(bottom = keyboardInset),
        )
    }
}

@Preview(name = "Ввод · имитация IME", widthDp = 360, heightDp = 800)
@Preview(name = "Ввод · имитация IME и крупный текст", widthDp = 320, heightDp = 640, fontScale = 1.5f)
@Composable
private fun KeyboardPreview() = QuestionPreview(1, Answer.TextInput(listOf(FieldAnswer("a", "лес"))),
    keyboardInset = 344.dp)

@Preview(name = "Выбор · звёзды 72 dp над кнопкой", widthDp = 412, heightDp = 960)
@Preview(name = "Выбор · до проверки", widthDp = 394, heightDp = 854, showSystemUi = true)
@Preview(name = "Выбор · незаполнен", widthDp = 390, heightDp = 780)
@EnotScreenPreviews
@Composable
private fun ChoicePreview() = QuestionPreview(0)

@Preview(name = "Длинный материал · тот же размер звёзд", widthDp = 412, heightDp = 960)
@Preview(name = "Длинный материал · компактный экран", widthDp = 320, heightDp = 568, fontScale = 1.5f)
@Composable
private fun LongMaterialPreview() = QuestionPreview(0,
    material = "За рекой виден густой лес. За полями до самого горизонта тянутся хвойные леса. " +
        "Прочитай оба предложения и сравни выделенные в задании формы слова.")

@Preview(name = "Выбор · отмечен", widthDp = 360, heightDp = 680)
@Composable
private fun SelectedChoicePreview() = QuestionPreview(0, wrongAnswers[0])

@Preview(name = "Выбор · неверно · адаптивный", widthDp = 320, heightDp = 640, fontScale = 1.5f)
@Preview(name = "Выбор · неверно", widthDp = 360, heightDp = 760)
@Composable
private fun WrongChoicePreview() = QuestionPreview(0, wrongAnswers[0], confirmed = true)

@Preview(name = "Тренировка · ответ и объяснение", widthDp = 480, heightDp = 1024)
@Preview(name = "Тренировка · ограниченная высота", widthDp = 390, heightDp = 710)
@Preview(name = "Тренировка · после проверки", widthDp = 394, heightDp = 854)
@Preview(name = "Тренировка · прокрутка без звёзд", widthDp = 320, heightDp = 480, fontScale = 1.5f)
@Preview(name = "Выбор · верный ответ", widthDp = 390, heightDp = 780)
@Composable
private fun ChoiceCorrectPreview() = QuestionPreview(0, Answer.SingleChoice("a"), confirmed = true)

@Preview(name = "Выбор · сохраняется", widthDp = 390, heightDp = 780)
@Composable
private fun SavingPreview() = QuestionPreview(0, Answer.SingleChoice("b"), saving = true)

@Preview(name = "Ввод · заполнено · малая высота", widthDp = 680, heightDp = 230, fontScale = 1.4f)
@Preview(name = "Ввод · заполнено одно поле", widthDp = 320, heightDp = 800, fontScale = 1.3f)
@EnotScreenPreviews
@Composable
private fun TextPreview() = QuestionPreview(1, Answer.TextInput(listOf(FieldAnswer("a", "лес"))))

@Preview(name = "Тренировка · таблица и крупный шрифт", widthDp = 320, heightDp = 800, fontScale = 1.4f)
@Composable
private fun TablePreview() = QuestionPreview(0, material = "Слово | Число\nЛес | Единственное\nЛеса | Множественное")

@Preview(name = "Тренировка · мини-словарь", widthDp = 390, heightDp = 800)
@Composable
private fun GlossaryPreview() = QuestionPreview(0,
    material = "Посмотри на слова в тексте. Учебный мини-словарь. Лес — деревья. Роща — небольшой лес.")

@Preview(name = "Ввод · одно поле неверно · адаптивный", widthDp = 320, heightDp = 640, fontScale = 1.5f)
@Preview(name = "Ввод · одно поле неверно", widthDp = 390, heightDp = 780)
@Composable
private fun TextFeedbackPreview() = QuestionPreview(1, wrongAnswers[1], confirmed = true)

@Preview(name = "Пары · редактирование · крупный текст", widthDp = 320, heightDp = 740, fontScale = 1.4f)
@Preview(name = "Пары · редактирование", widthDp = 390, heightDp = 840)
@EnotScreenPreviews
@Composable
private fun MatchingPreview() = QuestionPreview(2,
    Answer.Matching(listOf(MatchedPair("l1", "r1"))), selectedLeft = "l2")

@Preview(name = "Пары · неверный ответ · адаптивный", widthDp = 320, heightDp = 640, fontScale = 1.5f)
@Preview(name = "Пары · неверный ответ", widthDp = 390, heightDp = 780)
@Composable
private fun MatchingFeedbackPreview() = QuestionPreview(2, wrongAnswers[2], confirmed = true)

@Preview(name = "Порядок · перемещение · крупный текст", widthDp = 320, heightDp = 740, fontScale = 1.4f)
@Preview(name = "Порядок · перемещение", widthDp = 390, heightDp = 840)
@EnotScreenPreviews
@Composable
private fun SequencePreview() = QuestionPreview(3, Answer.Sequence(listOf("b", "a")))

@Preview(name = "Порядок · последнее задание · адаптивный", widthDp = 320, heightDp = 640, fontScale = 1.5f)
@Preview(name = "Порядок · последнее задание", widthDp = 390, heightDp = 840)
@Composable
private fun LastQuestionPreview() = QuestionPreview(3, wrongAnswers[3], confirmed = true, last = true)

@Preview(name = "Тренировка · ошибка сохранения · адаптивный", widthDp = 320, heightDp = 640, fontScale = 1.5f)
@Preview(name = "Тренировка · ошибка сохранения", widthDp = 390, heightDp = 780)
@Composable
private fun StorageErrorPreview() {
    ZachetEnotTheme {
        LearningScreen(state = LearningState(route = Route.SESSION, grade = 3, direction = Direction.WORD,
            current = QuestionUi(exampleQuestions[0], 1, 10, draft = wrongAnswers[0]),
            storageBusy = false, storageError = true), onEvent = {})
    }
}

@Preview(name = "Тренировка · подтверждение выхода · адаптивный", widthDp = 640, heightDp = 320, fontScale = 1.5f)
@Preview(name = "Тренировка · подтверждение выхода", widthDp = 390, heightDp = 780)
@Composable
private fun ExitPreview() {
    ZachetEnotTheme {
        LearningScreen(state = LearningState(route = Route.SESSION, grade = 3, direction = Direction.WORD,
            current = QuestionUi(exampleQuestions[0], 1, 10), storageBusy = false, confirmExit = true), onEvent = {})
    }
}

private fun exampleResult(correct: Int): SessionSummary {
    val questions = List(10) { index ->
        exampleQuestions[index % exampleQuestions.size].copy(id = "preview-$index")
    }
    val session = TestSession(questions)
    questions.forEachIndexed { index, question ->
        session.submitAnswer(if (index < correct) question.task.correctAnswer() else wrongAnswers[index % wrongAnswers.size])
        if (!session.isLastQuestion) session.moveToNext()
    }
    return SessionSummary(session.finish(), questions)
}

@Composable
private fun ResultPreview(correct: Int) {
    ZachetEnotTheme {
        ResultScreen(contextLine = "3 класс", title = "Безударные гласные в корне слова", result = exampleResult(correct).result,
            onReview = {}, onRetry = {}, onTopics = {})
    }
}

@Preview(name = "Результат · всё верно · крупный текст", widthDp = 320, heightDp = 740, fontScale = 1.4f)
@Preview(name = "Результат · все верно", widthDp = 390, heightDp = 780)
@Composable
private fun AllCorrectPreview() = ResultPreview(10)

@Preview(name = "Результат · часть верно · крупный текст", widthDp = 320, heightDp = 740, fontScale = 1.4f)
@Preview(name = "Результат · часть верно · адаптивный", widthDp = 320, heightDp = 640, fontScale = 1.5f)
@Preview(name = "Результат · часть верно", widthDp = 390, heightDp = 840)
@EnotScreenPreviews
@Composable
private fun PartialResultPreview() = ResultPreview(7)

@Preview(name = "Результат · без верных ответов · крупный текст", widthDp = 320, heightDp = 740, fontScale = 1.4f)
@Preview(name = "Результат · без верных ответов", widthDp = 390, heightDp = 840)
@Composable
private fun NoCorrectPreview() = ResultPreview(0)

@Preview(name = "Разбор · четыре формата · крупный текст", widthDp = 320, heightDp = 740, fontScale = 1.4f)
@Preview(name = "Разбор · все форматы · планшет", widthDp = 768, heightDp = 1024, fontScale = 1.5f)
@Preview(name = "Разбор · все форматы", widthDp = 390, heightDp = 1100)
@EnotScreenPreviews
@Composable
private fun ReviewPreview() {
    ZachetEnotTheme {
        ReviewScreen(contextLine = "3 класс", summary = exampleResult(6), onBack = {}, onRetry = {})
    }
}
