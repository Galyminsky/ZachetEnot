package com.galyaminsky.zachetenot.ui.components

import androidx.annotation.DrawableRes
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import com.galyaminsky.zachetenot.ui.theme.*

enum class AppButtonStyle { Primary, Secondary, Text, Destructive }

@Composable
fun AppButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    style: AppButtonStyle = AppButtonStyle.Primary,
    enabled: Boolean = true,
    height: Dp = Dimens.ButtonHeight,
    @DrawableRes trailingIcon: Int? = null,
    radius: Dp = EnotRadius.Button,
    textStyle: TextStyle = EnotTypography.ActionLabel,
    loading: Boolean = false,
    outlineColor: Color = Primary,
    @DrawableRes leadingIcon: Int? = null,
    alignStart: Boolean = false,
    containerColor: Color? = null,
) {
    val interactive = enabled && !loading
    val container = when {
        style == AppButtonStyle.Text -> Color.Transparent
        !interactive -> Disabled
        containerColor != null -> containerColor
        style == AppButtonStyle.Secondary -> Surface
        style == AppButtonStyle.Destructive -> Error
        else -> Primary
    }
    val foreground = when {
        loading -> Primary
        !interactive -> TextSecondary
        style == AppButtonStyle.Text || style == AppButtonStyle.Secondary -> Primary
        else -> Surface
    }
    val outline = if (style == AppButtonStyle.Secondary) {
        BorderStroke(width = Dimens.BorderWidth, color = if (interactive) outlineColor else Border)
    } else null
    val shadows = when {
        !interactive || style == AppButtonStyle.Text -> emptyList()
        style == AppButtonStyle.Secondary -> EnotShadows.Subtle
        else -> EnotShadows.Emphasized
    }
    Box(
        modifier = modifier.heightIn(min = height.coerceAtLeast(Dimens.MinTouchTarget))
            .enotSurface(color = container, radius = radius, border = outline, shadows = shadows)
            .clickable(enabled = interactive, role = Role.Button, onClick = onClick)
            .then(if (loading) Modifier.semantics { liveRegion = LiveRegionMode.Polite } else Modifier)
            .padding(horizontal = Dimens.Space12, vertical = Dimens.Space8),
        contentAlignment = if (alignStart) Alignment.CenterStart else Alignment.Center,
    ) {
        Row(
            horizontalArrangement = Arrangement.spacedBy(Dimens.Space12, Alignment.CenterHorizontally),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            if (loading) CircularProgressIndicator(modifier = Modifier.size(Dimens.SmallIcon),
                color = Primary, strokeWidth = 2.dp)
            if (!loading && leadingIcon != null) Icon(painter = painterResource(leadingIcon),
                contentDescription = null, modifier = Modifier.size(20.dp), tint = foreground)
            Text(text = text, style = textStyle, color = foreground, textAlign = TextAlign.Center,
                modifier = Modifier.weight(1f, fill = alignStart))
            trailingIcon?.takeUnless { loading }?.let {
                Icon(
                    painter = painterResource(it),
                    contentDescription = null,
                    modifier = Modifier.size(Dimens.Icon),
                    tint = foreground,
                )
            }
        }
    }
}
