package com.galyaminsky.zachetenot.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.selection.selectable
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.style.TextAlign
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
    Column(
        modifier = modifier.heightIn(min = Dimens.LevelCardMinHeight)
            .enotSurface(
                color = if (selected) Selected else Surface,
                radius = EnotRadius.Input,
                border = BorderStroke(
                    width = if (selected) Dimens.BorderWidthSelected else Dimens.BorderWidth,
                    color = if (selected) Primary else Border,
                ),
                shadows = EnotShadows.Subtle,
            )
            .selectable(selected = selected, role = Role.RadioButton, onClick = onClick)
            .padding(Dimens.Space12),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(Dimens.Space8, Alignment.CenterVertically),
    ) {
        Box(modifier = Modifier.fillMaxWidth()) {
            Image(
                painter = painterResource(when (grade) {
                    1 -> R.drawable.raccoon_smile
                    2 -> R.drawable.raccoon_levels
                    3 -> R.drawable.raccoon_welcome
                    else -> R.drawable.raccoon_book_star
                }),
                contentDescription = null,
                modifier = Modifier.align(Alignment.Center)
                    .size(Dimens.HeroIllustrationWidth, Dimens.HeroIllustrationHeight),
                contentScale = ContentScale.Fit,
            )
            if (selected) SelectionIndicator(state = state, modifier = Modifier.align(Alignment.TopEnd))
        }
        Text(text = stringResource(R.string.learning_grade, grade), style = EnotTypography.SectionTitle,
            color = if (selected) Primary else TextPrimary, textAlign = TextAlign.Center)
    }
}
