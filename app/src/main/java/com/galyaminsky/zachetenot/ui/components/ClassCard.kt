package com.galyaminsky.zachetenot.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.selection.selectable
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.galyaminsky.zachetenot.R
import com.galyaminsky.zachetenot.ui.theme.*

@Composable
fun ClassCard(
    grade: Int,
    state: SelectionState,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val selected = state == SelectionState.Selected
    val artScale = (LocalConfiguration.current.screenHeightDp.dp / (Dimens.HeroIllustrationHeight * 7))
        .coerceIn(0.8f, 1.25f)
    val background = when (grade) {
        1 -> SoundsSurface
        2 -> SpellingSurface
        3 -> PartsOfSpeechSurface
        else -> SentenceSurface
    }
    Column(
        modifier = modifier.heightIn(min = Dimens.LevelCardMinHeight)
            .enotSurface(
                color = background,
                radius = EnotRadius.Card,
                border = if (selected) BorderStroke(width = Dimens.BorderWidthSelected, color = Primary) else null,
                shadows = if (selected) EnotShadows.Card else EnotShadows.Subtle,
            )
            .selectable(selected = selected, role = Role.RadioButton, onClick = onClick)
            .padding(top = Dimens.Space12),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.SpaceBetween,
    ) {
        Box(modifier = Modifier.fillMaxWidth().padding(horizontal = Dimens.Space12).padding(bottom = Dimens.Space8)) {
            Image(
                painter = painterResource(when (grade) {
                    1 -> R.drawable.raccoon_smile
                    2 -> R.drawable.raccoon_levels
                    3 -> R.drawable.raccoon_welcome
                    else -> R.drawable.raccoon_book_star
                }),
                contentDescription = null,
                modifier = Modifier.align(Alignment.Center)
                    .size(Dimens.HeroIllustrationWidth * artScale, Dimens.HeroIllustrationHeight * artScale),
                contentScale = ContentScale.Fit,
            )
        }
        Row(modifier = Modifier.fillMaxWidth()
            .then(if (selected) Modifier.background(color = Primary) else Modifier)
            .padding(horizontal = Dimens.Space8, vertical = Dimens.Space12),
            horizontalArrangement = Arrangement.spacedBy(Dimens.Space4, Alignment.CenterHorizontally),
            verticalAlignment = Alignment.CenterVertically) {
            SelectionIndicator(state = state)
            Text(text = stringResource(R.string.learning_grade, grade), style = EnotTypography.Title,
                color = if (selected) Surface else TextPrimary, textAlign = TextAlign.Center,
                modifier = Modifier.weight(1f, fill = false))
        }
    }
}
