package com.galyaminsky.zachetenot.ui.components

import androidx.annotation.DrawableRes
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.Role
import com.galyaminsky.zachetenot.R
import com.galyaminsky.zachetenot.ui.theme.Border
import com.galyaminsky.zachetenot.ui.theme.Dimens
import com.galyaminsky.zachetenot.ui.theme.EnotShadows
import com.galyaminsky.zachetenot.ui.theme.EnotTypography
import com.galyaminsky.zachetenot.ui.theme.Primary
import com.galyaminsky.zachetenot.ui.theme.Surface
import com.galyaminsky.zachetenot.ui.theme.TextPrimary
import com.galyaminsky.zachetenot.ui.theme.TextSecondary

@Composable
fun TopicCard(
    title: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    description: String = "",
    @DrawableRes leadingIcon: Int? = null,
    surfaceColor: Color = Surface,
    accentColor: Color = Primary,
    enabled: Boolean = true,
) {
    Row(
        modifier = modifier.fillMaxWidth().heightIn(min = Dimens.DirectionCardMinHeight)
            .enotSurface(color = surfaceColor, border = BorderStroke(width = Dimens.BorderWidth, color = Border),
                shadows = EnotShadows.Card)
            .clickable(enabled = enabled, role = Role.Button, onClick = onClick)
            .padding(horizontal = Dimens.Space20, vertical = Dimens.Space12),
        horizontalArrangement = Arrangement.spacedBy(Dimens.Space12),
        verticalAlignment = Alignment.CenterVertically
    ) {
        leadingIcon?.let {
            Icon(painter = painterResource(it), contentDescription = null,
                modifier = Modifier.size(Dimens.Icon), tint = accentColor)
        }
        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(Dimens.Space8)) {
            Text(text = title, style = EnotTypography.DirectionTitle, color = TextPrimary)
            if (description.isNotBlank()) {
                Text(text = description, style = EnotTypography.Description, color = TextSecondary)
            }
        }
        Icon(painter = painterResource(R.drawable.ic_arrow_right), contentDescription = null,
            modifier = Modifier.size(Dimens.Icon), tint = accentColor)
    }
}
