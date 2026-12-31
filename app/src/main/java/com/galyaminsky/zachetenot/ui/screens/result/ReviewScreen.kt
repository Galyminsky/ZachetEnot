package com.galyaminsky.zachetenot.ui.screens.result

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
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
    val mistakes = summary.result.outcomes.mapIndexedNotNull { index, outcome ->
        outcome.confirmation?.takeUnless { it.isCorrect }?.let { Triple(outcome.questionId, summary.questions[index], it) }
    }
    StudyPage(modifier = modifier, topPadding = Dimens.Space12, bottomPadding = Dimens.Space12,
        header = { BackButton(onClick = onBack, context = contextLine) },
        footer = { AppButton(text = stringResource(R.string.learning_new_training), onClick = onRetry,
            modifier = Modifier.fillMaxWidth().padding(top = Dimens.Space4, bottom = Dimens.Space8)) }) {
        Text(text = stringResource(R.string.learning_review_errors), style = EnotTypography.Headline,
            color = TextPrimary, modifier = Modifier.semantics { heading() })
        if (mistakes.isEmpty()) {
            Text(text = stringResource(R.string.learning_no_mistakes), style = EnotTypography.Title, color = Success)
        }
        mistakes.forEachIndexed { index, (id, question, confirmation) ->
            key(id) {
                MistakeCard(mistake = MistakeUi(
                    questionLabel = stringResource(R.string.learning_mistake_count, index + 1, mistakes.size),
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
}
