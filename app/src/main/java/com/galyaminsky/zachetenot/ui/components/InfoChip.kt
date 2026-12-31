package com.galyaminsky.zachetenot.ui.components

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import com.galyaminsky.zachetenot.R
import com.galyaminsky.zachetenot.ui.theme.*

@Composable
fun InfoChip(
    text: String,
    modifier: Modifier = Modifier,
    containerColor: Color = Selected,
    onClick: (() -> Unit)? = null,
) {
    val interaction = if (onClick == null) Modifier else Modifier.heightIn(min = Dimens.MinTouchTarget)
        .clickable(role = Role.Button, onClickLabel = stringResource(R.string.learning_change_grade), onClick = onClick)
    Row(modifier = modifier.enotSurface(color = containerColor, radius = EnotRadius.Small)
        .then(interaction).padding(horizontal = Dimens.Space12, vertical = Dimens.Space4),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(Dimens.Space8)) {
        Text(text = text, style = if (onClick == null) EnotTypography.CaptionEmphasis else EnotTypography.CompactAction,
            color = Primary, modifier = Modifier.weight(1f, fill = false))
        if (onClick != null) {
            Icon(painter = painterResource(R.drawable.ic_arrow_right), contentDescription = null,
                modifier = Modifier.size(Dimens.SmallIcon), tint = Primary)
        }
    }
}
