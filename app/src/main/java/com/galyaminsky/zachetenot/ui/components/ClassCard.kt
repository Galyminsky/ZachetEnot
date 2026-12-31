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
import androidx.compose.ui.unit.dp
import com.galyaminsky.zachetenot.R
import com.galyaminsky.zachetenot.ui.theme.*

@Composable
fun ClassCard(
    grade: Int,
    state: SelectionState,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    narrow: Boolean = false,
) {
    val selected = state == SelectionState.Selected
    val surface = when (grade) {
        1 -> Selected
        2 -> SuccessContainer
        3 -> SoundsSurface
        else -> Warm
    }
    val art = when (grade) {
        1 -> R.drawable.raccoon_smile
        2 -> R.drawable.raccoon_book_star
        3 -> R.drawable.raccoon_thinking
        else -> R.drawable.raccoon_levels
    }
    Column(
        modifier = modifier.heightIn(min = if (narrow) 141.dp else 214.dp)
            .enotSurface(color = surface, border = if (selected) BorderStroke(
                width = Dimens.BorderWidthSelected, color = Primary) else null, shadows = EnotShadows.Card)
            .selectable(selected = selected, role = Role.RadioButton, onClick = onClick)
            .padding(if (narrow) Dimens.Space8 else Dimens.Space12),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(Dimens.Space4),
    ) {
        Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(Dimens.Space4)) {
            Text(text = stringResource(R.string.learning_grade, grade),
                style = if (narrow) EnotTypography.Title else EnotTypography.AboutBrandTitle,
                color = if (selected) Primary else TextPrimary, modifier = Modifier.weight(1f))
            SelectionIndicator(state = state)
        }
        Image(painter = painterResource(art), contentDescription = null, contentScale = ContentScale.Fit,
            modifier = Modifier.widthIn(max = if (narrow) 101.dp else 144.dp).fillMaxWidth()
                .aspectRatio(if (grade == 2) 1f else 144f / 132f))
    }
}
