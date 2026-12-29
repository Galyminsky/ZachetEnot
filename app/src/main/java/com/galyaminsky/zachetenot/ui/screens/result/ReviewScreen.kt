package com.galyaminsky.zachetenot.ui.screens.result

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.key
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import com.galyaminsky.zachetenot.R
import com.galyaminsky.zachetenot.SessionSummary
import com.galyaminsky.zachetenot.ui.StudyPage
import com.galyaminsky.zachetenot.ui.components.*
import com.galyaminsky.zachetenot.ui.screens.test.answerText
import com.galyaminsky.zachetenot.ui.theme.Dimens
import com.galyaminsky.zachetenot.ui.theme.EnotTypography
import com.galyaminsky.zachetenot.ui.theme.Success
import com.galyaminsky.zachetenot.ui.theme.TextPrimary

@Composable
internal fun ReviewScreen(
    contextLine: String,
    summary: SessionSummary,
    onBack: () -> Unit,
    onRetry: () -> Unit,
    modifier: Modifier = Modifier,
) {
    StudyPage(modifier = modifier, centerBody = true) {
        Column(verticalArrangement = Arrangement.spacedBy(Dimens.Space8)) {
            BackButton(onClick = onBack, context = contextLine)
            Text(text = stringResource(R.string.learning_review_errors), style = EnotTypography.Headline,
                color = TextPrimary, modifier = Modifier.semantics { heading() })
        }
        if (summary.result.incorrectCount == 0) {
            Text(text = stringResource(R.string.learning_no_mistakes), style = EnotTypography.Title, color = Success)
        }
        summary.result.outcomes.forEachIndexed { index, outcome ->
            val confirmation = outcome.confirmation
            if (confirmation != null && !confirmation.isCorrect) {
                val question = summary.questions[index]
                key(outcome.questionId) {
                    MistakeCard(mistake = MistakeUi(
                        questionLabel = stringResource(R.string.question_n_of, index + 1, summary.result.totalCount),
                        questionText = question.text,
                        material = question.stimulus,
                        yourAnswerLabel = stringResource(R.string.learning_your_answer),
                        yourAnswer = answerText(question.task, confirmation.answer, numberedSequence = true),
                        correctLabel = stringResource(R.string.learning_correct_answer),
                        correctAnswer = answerText(question.task, numberedSequence = true),
                        ruleTitle = stringResource(R.string.learning_explanation),
                        ruleText = confirmation.explanation,
                    ))
                }
            }
        }
        AppButton(text = stringResource(R.string.learning_new_training), onClick = onRetry,
            modifier = Modifier.fillMaxWidth(), trailingIcon = R.drawable.ic_lucide_rotate_ccw)
    }
}