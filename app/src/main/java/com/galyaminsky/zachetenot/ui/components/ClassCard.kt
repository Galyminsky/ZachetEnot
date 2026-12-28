package com.galyaminsky.zachetenot.ui.components

import androidx.annotation.DrawableRes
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
import com.galyaminsky.zachetenot.R
import com.galyaminsky.zachetenot.ui.theme.*

@Composable
fun ClassCard(
    grade: Int,
    state: SelectionState,
    @DrawableRes illustration: Int,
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
            .padding(Dimens.Space16),
        verticalArrangement = Arrangement.spacedBy(Dimens.Space8),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(Dimens.Space8),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(text = stringResource(R.string.learning_grade, grade), style = EnotTypography.AboutBrandTitle,
                color = if (selected) Primary else TextPrimary, modifier = Modifier.weight(1f))
            SelectionIndicator(state = state)
        }
        Image(
            painter = painterResource(illustration), contentDescription = null,
            modifier = Modifier.align(Alignment.CenterHorizontally).size(Dimens.HeroIllustrationWidth, Dimens.HeroIllustrationHeight),
            contentScale = ContentScale.Fit,
        )
    }
}