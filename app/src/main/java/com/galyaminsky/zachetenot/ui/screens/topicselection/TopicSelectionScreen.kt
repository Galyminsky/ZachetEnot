package com.galyaminsky.zachetenot.ui.screens.topicselection

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.key
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import com.galyaminsky.zachetenot.R
import com.galyaminsky.zachetenot.domain.model.Direction
import com.galyaminsky.zachetenot.domain.model.Topic
import com.galyaminsky.zachetenot.ui.StudyPage
import com.galyaminsky.zachetenot.ui.components.AppButton
import com.galyaminsky.zachetenot.ui.components.BackButton
import com.galyaminsky.zachetenot.ui.components.SectionHeader
import com.galyaminsky.zachetenot.ui.components.StatTile
import com.galyaminsky.zachetenot.ui.components.TopicCard
import com.galyaminsky.zachetenot.ui.directionLabel
import com.galyaminsky.zachetenot.ui.theme.EnotTypography
import com.galyaminsky.zachetenot.ui.theme.Primary
import com.galyaminsky.zachetenot.ui.theme.ProgressTrack
import com.galyaminsky.zachetenot.ui.theme.TextPrimary

@Composable
internal fun TopicSelectionScreen(
    gradeLabel: String,
    direction: Direction,
    topics: List<Topic>,
    onStart: (String?) -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
    canStart: Boolean = true,
) {
    StudyPage(modifier = modifier) {
        BackButton(onClick = onBack, context = gradeLabel)
        Text(text = directionLabel(direction), style = EnotTypography.ScreenTitle, color = TextPrimary,
            modifier = Modifier.semantics { heading() })
        if (topics.isEmpty()) {
            StatTile(value = stringResource(R.string.learning_topics_empty), label = gradeLabel, modifier = Modifier.fillMaxWidth())
        } else {
            AppButton(text = stringResource(R.string.learning_all_topics), onClick = { onStart(null) },
                modifier = Modifier.fillMaxWidth(), enabled = canStart)
            if (!canStart) CircularProgressIndicator(color = Primary, trackColor = ProgressTrack)
            SectionHeader(title = stringResource(R.string.learning_topics))
            topics.forEach { topic ->
                key(topic.id) {
                    TopicCard(title = topic.title, description = topic.description, onClick = { onStart(topic.id) },
                        enabled = canStart)
                }
            }
        }
    }
}
