package com.galyaminsky.zachetenot.ui.screens.topicselection

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.key
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import com.galyaminsky.zachetenot.DirectionUi
import com.galyaminsky.zachetenot.R
import com.galyaminsky.zachetenot.domain.model.Direction
import com.galyaminsky.zachetenot.ui.StudyPage
import com.galyaminsky.zachetenot.ui.components.AppButton
import com.galyaminsky.zachetenot.ui.components.BackButton
import com.galyaminsky.zachetenot.ui.components.TopicCard
import com.galyaminsky.zachetenot.ui.components.VariantHeader
import com.galyaminsky.zachetenot.ui.directionLabel
import com.galyaminsky.zachetenot.ui.theme.TextPrimary

@Composable
internal fun TopicSelectionScreen(
    gradeLabel: String,
    directions: List<DirectionUi>,
    selected: Direction?,
    onDirection: (Direction) -> Unit,
    onPrepare: (String?) -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    key(selected) {
        StudyPage(modifier = modifier) {
            VariantHeader(label = gradeLabel)
            if (selected == null) {
                Text(text = stringResource(R.string.learning_directions), style = MaterialTheme.typography.headlineLarge, color = TextPrimary)
                directions.forEach { item ->
                    TopicCard(title = directionLabel(item.direction), onClick = { onDirection(item.direction) })
                }
            } else {
                BackButton(onClick = onBack)
                Text(text = directionLabel(selected), style = MaterialTheme.typography.headlineLarge, color = TextPrimary)
                AppButton(
                    text = stringResource(R.string.learning_all_topics),
                    onClick = { onPrepare(null) },
                    modifier = Modifier.fillMaxWidth()
                )
                directions.firstOrNull { it.direction == selected }?.topics.orEmpty().forEach { topic ->
                    key(topic.id) {
                        TopicCard(title = topic.title, description = topic.description, onClick = { onPrepare(topic.id) })
                    }
                }
            }
        }
    }
}
