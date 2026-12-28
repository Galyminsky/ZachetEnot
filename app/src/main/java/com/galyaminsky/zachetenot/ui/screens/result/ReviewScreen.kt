package com.galyaminsky.zachetenot.ui.screens.result

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import com.galyaminsky.zachetenot.R
import com.galyaminsky.zachetenot.SessionSummary
import com.galyaminsky.zachetenot.ui.StudyPage
import com.galyaminsky.zachetenot.ui.components.BackButton
import com.galyaminsky.zachetenot.ui.components.MistakeCard
import com.galyaminsky.zachetenot.ui.components.MistakeUi
import com.galyaminsky.zachetenot.ui.components.VariantHeader
import com.galyaminsky.zachetenot.ui.screens.test.answerText
import com.galyaminsky.zachetenot.ui.theme.TextPrimary

@Composable
internal fun ReviewScreen(contextLine: String, summary: SessionSummary, onBack: () -> Unit, modifier: Modifier = Modifier) {
    StudyPage(modifier = modifier) {
        VariantHeader(label = contextLine)
        BackButton(onClick = onBack)
        Text(text = stringResource(R.string.learning_review), style = MaterialTheme.typography.headlineLarge, color = TextPrimary)
        if (summary.result.incorrectCount == 0) {
            Text(text = stringResource(R.string.learning_no_mistakes), style = MaterialTheme.typography.titleLarge, color = TextPrimary)
        }
        summary.result.outcomes.forEachIndexed { index, outcome ->
            val confirmation = outcome.confirmation
            if (confirmation != null && !confirmation.isCorrect) {
                val question = summary.questions[index]
                MistakeCard(mistake = MistakeUi(
                    questionLabel = stringResource(R.string.question_n_of, index + 1, summary.result.totalCount),
                    questionText = listOf(question.text, question.stimulus).filter { it.isNotEmpty() }.joinToString("\n\n"),
                    yourAnswerLabel = stringResource(R.string.learning_your_answer),
                    yourAnswer = answerText(question.task, confirmation.answer),
                    correctLabel = stringResource(R.string.learning_correct_answer),
                    correctAnswer = answerText(question.task),
                    ruleTitle = stringResource(R.string.learning_explanation),
                    ruleText = confirmation.explanation
                ))
            }
        }
    }
}
