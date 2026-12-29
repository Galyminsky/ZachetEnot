package com.galyaminsky.zachetenot.ui.screens.topicselection

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.*
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.key
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import com.galyaminsky.zachetenot.R
import com.galyaminsky.zachetenot.data.StudySection
import com.galyaminsky.zachetenot.domain.model.Direction
import com.galyaminsky.zachetenot.ui.StudyPage
import com.galyaminsky.zachetenot.ui.components.AppButton
import com.galyaminsky.zachetenot.ui.components.BackButton
import com.galyaminsky.zachetenot.ui.components.SectionHeader
import com.galyaminsky.zachetenot.ui.components.StatTile
import com.galyaminsky.zachetenot.ui.components.TopicCard
import com.galyaminsky.zachetenot.ui.components.enotSurface
import com.galyaminsky.zachetenot.ui.directionLabel
import com.galyaminsky.zachetenot.ui.screens.home.presentation
import com.galyaminsky.zachetenot.ui.theme.*

@Composable
internal fun TopicSelectionScreen(
    gradeLabel: String,
    direction: Direction,
    sections: List<StudySection>,
    hasDirectionLesson: Boolean,
    onStart: (String?) -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
    canStart: Boolean = true,
) {
    val presentation = direction.presentation()
    StudyPage(modifier = modifier, verticalArrangement = Arrangement.spacedBy(Dimens.Space8)) {
        BackButton(onClick = onBack, context = gradeLabel)
        Column(
            modifier = Modifier.fillMaxWidth().enotSurface(color = presentation.surface,
                shadows = EnotShadows.Card).padding(Dimens.Space16),
            verticalArrangement = Arrangement.spacedBy(Dimens.Space12),
        ) {
            FlowRow(modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(Dimens.Space12, Alignment.CenterHorizontally),
                itemVerticalAlignment = Alignment.CenterVertically) {
                Image(painter = painterResource(R.drawable.raccoon_book_star), contentDescription = null,
                    modifier = Modifier.size(Dimens.BrandDecorMax))
                Text(text = directionLabel(direction), style = EnotTypography.SectionTitle,
                    color = presentation.ink, textAlign = TextAlign.Center,
                    modifier = Modifier.semantics { heading() })
            }
            if (hasDirectionLesson) {
                AppButton(text = stringResource(R.string.learning_all_topics), onClick = { onStart(null) },
                    modifier = Modifier.fillMaxWidth(), enabled = canStart)
            }
        }
        if (!hasDirectionLesson) {
            StatTile(value = stringResource(R.string.learning_topics_empty), label = gradeLabel, modifier = Modifier.fillMaxWidth())
        } else {
            if (!canStart) CircularProgressIndicator(color = Primary, trackColor = ProgressTrack)
            if (sections.isNotEmpty()) {
                Row(modifier = Modifier.padding(top = Dimens.Space12, bottom = Dimens.Space4),
                    verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(Dimens.Space8)) {
                    Icon(painter = painterResource(presentation.icon), contentDescription = null,
                        modifier = Modifier.size(Dimens.Icon), tint = presentation.ink)
                    SectionHeader(title = stringResource(R.string.learning_topics))
                }
            }
            sections.forEachIndexed { index, section ->
                key(section.id) {
                    TopicCard(title = section.title, onClick = { onStart(section.id) }, accentColor = presentation.ink,
                        compact = true, number = index + 1, surfaceColor = presentation.surface,
                        enabled = canStart)
                }
            }
        }
    }
}
