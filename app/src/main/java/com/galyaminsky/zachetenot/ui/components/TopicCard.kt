package com.galyaminsky.zachetenot.ui.components

import androidx.annotation.DrawableRes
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
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.style.TextAlign
import com.galyaminsky.zachetenot.R
import com.galyaminsky.zachetenot.ui.theme.Dimens
import com.galyaminsky.zachetenot.ui.theme.Disabled
import com.galyaminsky.zachetenot.ui.theme.EnotRadius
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
    compact: Boolean = false,
    tile: Boolean = false,
    number: Int? = null,
) {
    val largeText = LocalDensity.current.fontScale >= 1.3f
    val card = modifier.fillMaxWidth()
        .heightIn(min = if (compact) Dimens.MinTouchTarget + Dimens.Space16 else Dimens.DirectionCardMinHeight)
        .enotSurface(color = if (enabled) surfaceColor else Disabled,
            radius = if (compact) EnotRadius.Input else EnotRadius.Card,
            shadows = if (enabled) EnotShadows.Subtle else emptyList())
        .clickable(enabled = enabled, role = Role.Button, onClick = onClick)
    val ink = if (enabled) accentColor else TextSecondary
    if (tile) {
        Column(modifier = card.padding(Dimens.Space12),
            verticalArrangement = Arrangement.spacedBy(Dimens.Space8, Alignment.CenterVertically),
            horizontalAlignment = Alignment.CenterHorizontally) {
            leadingIcon?.let {
                Icon(painter = painterResource(it), contentDescription = null,
                    modifier = Modifier.size(Dimens.SelectionMark), tint = ink)
            }
            Text(text = title, style = EnotTypography.BodyStrong, color = TextPrimary, textAlign = TextAlign.Center)
        }
        return
    }
    Row(
        modifier = card.padding(horizontal = if (largeText) Dimens.Space12 else Dimens.Space16, vertical = Dimens.Space12),
        horizontalArrangement = Arrangement.spacedBy(if (largeText) Dimens.Space8 else Dimens.Space12),
        verticalAlignment = Alignment.CenterVertically
    ) {
        if (number != null) {
            Text(text = number.toString(), style = EnotTypography.Title, color = ink,
                modifier = Modifier.enotSurface(color = Surface, radius = EnotRadius.Small)
                    .padding(horizontal = if (largeText) Dimens.Space8 else Dimens.Space12, vertical = Dimens.Space4))
        }
        leadingIcon?.let {
            Icon(painter = painterResource(it), contentDescription = null,
                modifier = Modifier.size(Dimens.Icon), tint = ink)
        }
        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(Dimens.Space4)) {
            Text(text = title, style = if (compact) EnotTypography.BodyStrong else EnotTypography.DirectionTitle,
                color = if (enabled) TextPrimary else TextSecondary)
            if (description.isNotBlank()) {
                Text(text = description, style = EnotTypography.Description, color = TextSecondary)
            }
        }
        Icon(painter = painterResource(R.drawable.ic_arrow_right), contentDescription = null,
            modifier = Modifier.size(Dimens.Icon), tint = ink)
    }
}
