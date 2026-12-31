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
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.unit.dp
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import com.galyaminsky.zachetenot.R
import com.galyaminsky.zachetenot.data.StudySection
import com.galyaminsky.zachetenot.domain.model.Direction
import com.galyaminsky.zachetenot.ui.StudyPage
import com.galyaminsky.zachetenot.ui.screenGutter
import com.galyaminsky.zachetenot.ui.components.AppButton
import com.galyaminsky.zachetenot.ui.components.BackButton
import com.galyaminsky.zachetenot.ui.components.SectionHeader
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
    val narrow = screenGutter() == Dimens.Space16
    StudyPage(modifier = modifier, topPadding = Dimens.Space12, bottomPadding = Dimens.Space12,
        centerBody = !hasDirectionLesson,
        header = { BackButton(onClick = onBack, context = gradeLabel) }) {
        Column(
            modifier = Modifier.fillMaxWidth().enotSurface(color = presentation.surface, shadows = EnotShadows.Card)
                .padding(if (narrow) Dimens.Space12 else Dimens.Space16),
            verticalArrangement = Arrangement.spacedBy(if (hasDirectionLesson) Dimens.Space12 else Dimens.Space8),
        ) {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(Dimens.Space8),
                verticalAlignment = Alignment.CenterVertically) {
                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(Dimens.Space8)) {
                    Icon(painter = painterResource(presentation.icon), contentDescription = null,
                        modifier = Modifier.size(32.dp), tint = presentation.ink)
                    Text(text = directionLabel(direction), style = EnotTypography.DirectionTitle,
                        color = TextPrimary, modifier = Modifier.semantics { heading() })
                }
                val artWidth = when {
                    narrow -> 80.dp
                    !hasDirectionLesson -> 100.dp
                    else -> 112.dp
                }
                Image(painter = painterResource(R.drawable.raccoon_thinking), contentDescription = null,
                    modifier = Modifier.size(artWidth, artWidth * (102f / 112f)), contentScale = ContentScale.Fit)
            }
            if (!hasDirectionLesson) {
                Text(text = stringResource(R.string.learning_topics_low), style = EnotTypography.Body, color = TextPrimary)
            }
            AppButton(text = stringResource(R.string.learning_all_topics), onClick = { onStart(null) },
                modifier = Modifier.fillMaxWidth(), enabled = hasDirectionLesson && canStart,
                textStyle = if (hasDirectionLesson) EnotTypography.ActionLabel else EnotTypography.CompactAction)
        }
        if (hasDirectionLesson) {
            if (!canStart) CircularProgressIndicator(color = Primary, trackColor = ProgressTrack)
            if (sections.isNotEmpty()) {
                Column(verticalArrangement = Arrangement.spacedBy(Dimens.Space8)) {
                    SectionHeader(title = stringResource(R.string.learning_topics))
                    sections.forEachIndexed { index, section ->
                        key(section.id) {
                            TopicCard(title = section.title, onClick = { onStart(section.id) },
                                compact = true, number = index + 1, enabled = canStart,
                                accentColor = presentation.ink)
                        }
                    }
                }
            }
        }
    }
}
