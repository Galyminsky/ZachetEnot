package com.galyaminsky.zachetenot

import android.content.Intent
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.SemanticsNodeInteraction
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsEnabled
import androidx.compose.ui.test.assertIsFocused
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.hasClickAction
import androidx.compose.ui.test.hasContentDescription
import androidx.compose.ui.test.hasScrollToIndexAction
import androidx.compose.ui.test.hasSetTextAction
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.isDisplayed
import androidx.compose.ui.test.junit4.ComposeTestRule
import androidx.compose.ui.test.junit4.createEmptyComposeRule
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performImeAction
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performScrollToNode
import androidx.compose.ui.test.performTextReplacement
import androidx.test.core.app.ActivityScenario
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import androidx.test.runner.lifecycle.ActivityLifecycleCallback
import androidx.test.runner.lifecycle.ActivityLifecycleMonitorRegistry
import androidx.test.runner.lifecycle.Stage
import com.galyaminsky.zachetenot.data.AssetContentRepository
import com.galyaminsky.zachetenot.domain.model.Direction
import com.galyaminsky.zachetenot.domain.model.Question
import com.galyaminsky.zachetenot.domain.model.QuestionTask
import com.galyaminsky.zachetenot.expert.ExpertActivity
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.junit.runners.Parameterized
import java.text.Normalizer

@RunWith(Parameterized::class)
class Qa07ExpertAndroidTest(private val id: String, private val expectedVersion: String) {
    @get:Rule
    val compose = createEmptyComposeRule()

    private var expertActivity: ExpertActivity? = null
    private var expertStage: Stage? = null
    private val expertLifecycle = ActivityLifecycleCallback { activity, stage ->
        if (activity is ExpertActivity && activity.intent?.action == expertTestAction) {
            expertActivity = activity.takeUnless { stage == Stage.DESTROYED }
            expertStage = stage
        }
    }

    @Before
    fun launchExpert() {
        val instrumentation = InstrumentationRegistry.getInstrumentation()
        val context = instrumentation.targetContext
        instrumentation.runOnMainSync {
            ActivityLifecycleMonitorRegistry.getInstance().addLifecycleCallback(expertLifecycle)
            // Avoid ActivityScenario's synchronous launcher start and CLEAR_TASK.
            context.startActivity(Intent(context, ExpertActivity::class.java)
                .setAction(expertTestAction)
                .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
        }
        compose.waitUntil("Test ExpertActivity reaches RESUMED", 15_000) {
            compose.runOnUiThread { expertStage == Stage.RESUMED }
        }
    }

    @After
    fun closeExpert() {
        InstrumentationRegistry.getInstrumentation().runOnMainSync {
            ActivityLifecycleMonitorRegistry.getInstance().removeLifecycleCallback(expertLifecycle)
            expertActivity?.finish()
        }
    }

    @Test
    fun exactRevisionChecksCorrectAndIncorrectAnswersThroughTrainingUi() {
        val ui = TrainingDriver(compose)
        val question = ui.questions(id[3].digitToInt()).single { it.id == id }
        assertEquals(expectedVersion, question.version)
        ui.waitFor(hasSetTextAction())
        ui.click(ui.string(R.string.expert_filter_value,
            ui.string(R.string.expert_search_mode), ui.string(R.string.expert_text_search)))
        ui.click(ui.string(R.string.expert_exact_id))
        ui.waitFor(hasText(ui.string(R.string.expert_filter_value,
            ui.string(R.string.expert_search_mode), ui.string(R.string.expert_exact_id))) and hasClickAction())
        val search = compose.onNode(hasSetTextAction())
        search.performClick()
        search.performTextReplacement(id)
        search.performImeAction()
        val resultRow = hasClickAction() and hasText(id) and hasText(question.text) and !hasSetTextAction()
        compose.onNode(hasScrollToIndexAction()).performScrollToNode(resultRow)
        ui.show(compose.onNode(resultRow)).performClick()

        val revisionLabel = ui.string(R.string.expert_reference, id, expectedVersion)
        ui.show(compose.onNode(hasText(revisionLabel))).assertIsDisplayed()

        for (correct in listOf(true, false)) {
            ui.click(ui.string(R.string.expert_try_question))
            ui.checkButton().assertIsNotEnabled()
            ui.enter(question, correct, checkEditing = true)
            ui.confirm(question, correct)
            ui.click(ui.string(R.string.expert_back_to_question))
            ui.show(compose.onNode(hasText(revisionLabel))).assertIsDisplayed()
        }
    }

    companion object {
        private const val expertTestAction = "com.galyaminsky.zachetenot.test.OPEN_EXPERT"

        @JvmStatic
        @Parameterized.Parameters(name = "{0}")
        fun questionIds(): List<Array<String>> = listOf(
            "RU01-PILOT-0072",
            "RU02-PILOT-0048", "RU02-PILOT-0300", "RU02-PILOT-0301",
            "RU03-PILOT-0078", "RU03-PILOT-0319", "RU03-PILOT-0386",
            "RU04-PILOT-0050", "RU04-PILOT-0066", "RU04-PILOT-0110", "RU04-PILOT-0129",
            "RU04-PILOT-0132", "RU04-PILOT-0137", "RU04-PILOT-0140",
            "RU04-PILOT-0182", "RU04-PILOT-0183", "RU04-PILOT-0184", "RU04-PILOT-0185",
            "RU04-PILOT-0186", "RU04-PILOT-0187", "RU04-PILOT-0188", "RU04-PILOT-0189",
            "RU04-PILOT-0190", "RU04-PILOT-0392",
        ).map { arrayOf(it, "Z113-R1") } + listOf(arrayOf("RU01-PILOT-0109", "Z115-R1"))
    }
}

@RunWith(AndroidJUnit4::class)
class Qa07StudentResultAndroidTest {
    @get:Rule
    val compose = createEmptyComposeRule()

    @Test
    fun sequenceErrorAppearsInReviewAndCompletedResultSurvivesRelaunch() {
        val ui = TrainingDriver(compose)
        val pool = ui.questions(1).filter { it.direction == Direction.SENTENCE }
        assertEquals(10, pool.size)
        val focusQuestion = pool.single { it.id == "RU01-PILOT-0072" && it.version == "Z113-R1" }
        assertEquals(10, pool.map { it.text to it.stimulus }.distinct().size)
        val remaining = pool.toMutableList()
        val score = ui.string(R.string.learning_score_fraction, 9, 10)

        ActivityScenario.launch(MainActivity::class.java).use {
            ui.click(ui.string(R.string.learning_grade, 1))
            ui.click(ui.string(R.string.continue_label))
            ui.click(ui.string(R.string.learning_direction_sentence))
            ui.click(ui.string(R.string.learning_all_topics))

            repeat(pool.size) { index ->
                val number = ui.string(R.string.question_n_of, index + 1, pool.size)
                ui.waitFor(hasText(number))
                ui.waitFor(hasText(ui.string(R.string.learning_check)) and hasClickAction())
                val question = remaining.single { candidate ->
                    ui.exists(hasText(candidate.text)) &&
                        (candidate.stimulus.isBlank() || ui.exists(hasText(candidate.stimulus)))
                }
                remaining.remove(question)
                val correct = question.id != focusQuestion.id
                ui.enter(question, correct)
                ui.confirm(question, correct)
                ui.click(ui.string(if (remaining.isEmpty()) R.string.learning_finish_training else R.string.learning_next))
            }

            val correct = hasText(score) and hasText(ui.string(R.string.learning_result_hits))
            ui.waitFor(correct)
            ui.show(compose.onNode(correct)).assertIsDisplayed()
            val errors = hasText("1") and hasText(ui.string(R.string.learning_result_misses))
            ui.show(compose.onNode(errors)).assertIsDisplayed()
            ui.click(ui.string(R.string.learning_review_errors))
            ui.show(compose.onNode(hasText(focusQuestion.text))).assertIsDisplayed()
            ui.show(compose.onNode(hasText(focusQuestion.explanation))).assertIsDisplayed()
            val key = focusQuestion.task as QuestionTask.Sequence
            val labels = key.items.associate { it.id to it.text }
            fun numbered(order: List<String>) = order.mapIndexed { index, id ->
                ui.string(R.string.learning_sequence_line, index + 1, labels.getValue(id))
            }.joinToString("\n")
            ui.show(compose.onNode(hasText(numbered(key.orderIds.reversed())))).assertIsDisplayed()
            ui.show(compose.onNode(hasText(numbered(key.orderIds)))).assertIsDisplayed()
        }

        ActivityScenario.launch(MainActivity::class.java).use {
            ui.click(ui.string(R.string.learning_grade, 1))
            ui.click(ui.string(R.string.continue_label))
            val lastLesson = hasText(ui.string(R.string.learning_last_session)) and hasText(score)
            ui.waitFor(lastLesson)
            ui.show(compose.onNode(lastLesson)).assertIsDisplayed()
        }
    }
}

private class TrainingDriver(private val compose: ComposeTestRule) {
    private val context = InstrumentationRegistry.getInstrumentation().targetContext

    fun string(id: Int, vararg args: Any): String = context.getString(id, *args)

    fun questions(grade: Int): List<Question> = runBlocking {
        AssetContentRepository(context).loadContent(grade).questions
    }

    fun exists(matcher: SemanticsMatcher): Boolean =
        compose.onAllNodes(matcher).fetchSemanticsNodes().isNotEmpty()

    fun waitFor(matcher: SemanticsMatcher) = compose.waitUntil(15_000) { exists(matcher) }

    fun show(node: SemanticsNodeInteraction): SemanticsNodeInteraction =
        if (node.isDisplayed()) node else node.performScrollTo()

    fun click(label: String) {
        val matcher = hasText(label) and hasClickAction()
        waitFor(matcher)
        show(compose.onNode(matcher)).performClick()
    }

    fun checkButton(): SemanticsNodeInteraction =
        compose.onNode(hasText(string(R.string.learning_check)) and hasClickAction())

    fun enter(question: Question, correct: Boolean, checkEditing: Boolean = false) {
        when (val task = question.task) {
            is QuestionTask.SingleChoice -> {
                val option = task.options.first { (it.id == task.correctOptionId) == correct }
                click(option.text)
            }
            is QuestionTask.TextInput -> enterText(question.id, task, correct)
            is QuestionTask.Matching -> {
                val pairs = task.pairs
                val rightIds = pairs.map { it.rightId }.toMutableList()
                if (!correct) {
                    rightIds[0] = pairs[1].rightId
                    rightIds[1] = pairs[0].rightId
                }
                val left = task.left.associate { it.id to it.text }
                val right = task.right.associate { it.id to it.text }
                pairs.forEachIndexed { index, pair ->
                    click(left.getValue(pair.leftId))
                    if (checkEditing && index == 1) {
                        val taken = string(R.string.learning_match_taken,
                            right.getValue(rightIds[0]), left.getValue(pairs[0].leftId))
                        show(compose.onNode(hasText(taken) and hasClickAction())).assertIsNotEnabled()
                    }
                    click(right.getValue(rightIds[index]))
                }
                if (checkEditing) {
                    click(left.getValue(pairs.first().leftId))
                    click(string(R.string.learning_remove_pair))
                    checkButton().assertIsNotEnabled()
                    click(left.getValue(pairs.first().leftId))
                    click(right.getValue(rightIds.first()))
                }
            }
            is QuestionTask.Sequence -> {
                val items = task.items.associate { it.id to it.text }
                val ordered = task.orderIds
                val presented = when {
                    !correct -> ordered.reversed()
                    checkEditing -> listOf(ordered[1], ordered[0]) + ordered.drop(2)
                    else -> ordered
                }
                presented.forEach { click(items.getValue(it)) }
                if (checkEditing) {
                    val lastLabel = items.getValue(presented.last())
                    show(compose.onNode(hasContentDescription(string(R.string.learning_sequence_remove_item, lastLabel)))).performClick()
                    checkButton().assertIsNotEnabled()
                    click(lastLabel)
                    if (correct) {
                        val firstLabel = items.getValue(ordered.first())
                        val handle = hasContentDescription(string(R.string.learning_sequence_move, firstLabel))
                        show(compose.onNode(handle)).assertIsEnabled().performClick()
                        click(string(R.string.learning_move_up))
                    }
                }
            }
        }
    }

    private fun enterText(id: String, task: QuestionTask.TextInput, correct: Boolean) {
        task.fields.forEachIndexed { index, field ->
            val fieldMatcher = hasContentDescription(field.label) and hasSetTextAction()
            show(compose.onNode(fieldMatcher)).performClick()
                .performTextReplacement(submittedText(id, task, field.id, correct))
            val next = task.fields.getOrNull(index + 1)
            if (next != null) {
                checkButton().assertIsNotEnabled()
                compose.onNode(fieldMatcher).performImeAction()
                compose.onNode(hasContentDescription(next.label) and hasSetTextAction()).assertIsFocused()
            }
        }
    }

    private fun submittedText(id: String, task: QuestionTask.TextInput, fieldId: String, correct: Boolean): String {
        val key = task.fields.first { it.id == fieldId }.acceptedAnswers.first()
        val target = if (id == "RU04-PILOT-0137") task.fields.last() else task.fields.first()
        if (!correct && fieldId == target.id) return when (id) {
            "RU02-PILOT-0048", "RU04-PILOT-0066" -> key.replace('ё', 'е')
            "RU03-PILOT-0319", "RU04-PILOT-0137" -> key.replace(" ", "  ")
            else -> key + "!"
        }
        return if (id in canonicalExamples) Normalizer.normalize(key, Normalizer.Form.NFD) else key
    }

    fun confirm(question: Question, correct: Boolean) {
        checkButton().assertIsEnabled().performClick()
        val task = question.task
        val feedback = hasText(string(if (correct) R.string.learning_correct else R.string.learning_incorrect)) and
            hasText(string(R.string.learning_correct_value, answerKey(task)))
        waitFor(feedback)
        show(compose.onNode(feedback)).assertIsDisplayed()
        val explanation = hasText(question.explanation)
        waitFor(explanation)
        show(compose.onNode(explanation)).assertIsDisplayed()

        if (task is QuestionTask.TextInput) {
            val wrongField = if (question.id == "RU04-PILOT-0137") task.fields.last() else task.fields.first()
            task.fields.forEach { field ->
                val entered = submittedText(question.id, task, field.id, correct)
                val fieldCorrect = correct || field.id != wrongField.id
                val report = if (fieldCorrect) string(R.string.learning_checked_correct, entered)
                else string(R.string.learning_checked_wrong, entered, field.acceptedAnswers.first())
                val row = hasText(field.label) and hasText(report) and
                    hasContentDescription(string(if (fieldCorrect) R.string.learning_correct else R.string.learning_incorrect))
                show(compose.onNode(row)).assertIsDisplayed()
                compose.onNode(hasContentDescription(field.label) and hasSetTextAction()).assertDoesNotExist()
            }
        }
    }

    private fun answerKey(task: QuestionTask): String = when (task) {
        is QuestionTask.SingleChoice -> task.options.single { it.id == task.correctOptionId }.text
        is QuestionTask.TextInput -> task.fields.joinToString("\n") { field ->
            string(R.string.learning_field_answer, field.label,
                field.acceptedAnswers.joinToString(string(R.string.learning_alternative_separator)))
        }
        is QuestionTask.Matching -> task.left.joinToString("\n") { item ->
            val rightId = task.pairs.single { it.leftId == item.id }.rightId
            string(R.string.learning_pair_answer, item.text, task.right.single { it.id == rightId }.text)
        }
        is QuestionTask.Sequence -> task.orderIds.joinToString(string(R.string.learning_sequence_separator)) { id ->
            task.items.single { it.id == id }.text
        }
    }

    private companion object {
        val canonicalExamples = setOf("RU02-PILOT-0048", "RU04-PILOT-0066", "RU04-PILOT-0137")
    }
}
