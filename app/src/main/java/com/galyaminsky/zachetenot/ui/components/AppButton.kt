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
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.Role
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
) {
    val container = when {
        style == AppButtonStyle.Text -> Color.Transparent
        !enabled -> Disabled
        style == AppButtonStyle.Secondary -> Surface
        style == AppButtonStyle.Destructive -> Error
        else -> Primary
    }
    val foreground = when {
        !enabled -> TextSecondary
        style == AppButtonStyle.Text || style == AppButtonStyle.Secondary -> Primary
        else -> Surface
    }
    val outline = if (style == AppButtonStyle.Secondary) {
        BorderStroke(width = Dimens.BorderWidth, color = if (enabled) Primary else Border)
    } else null
    val shadows = when {
        !enabled || style == AppButtonStyle.Text -> emptyList()
        style == AppButtonStyle.Secondary -> EnotShadows.Subtle
        else -> EnotShadows.Emphasized
    }
    Box(
        modifier = modifier.heightIn(min = height.coerceAtLeast(Dimens.MinTouchTarget))
            .enotSurface(color = container, radius = radius, border = outline, shadows = shadows)
            .clickable(enabled = enabled, role = Role.Button, onClick = onClick)
            .padding(horizontal = Dimens.Space12, vertical = Dimens.Space8),
        contentAlignment = Alignment.Center,
    ) {
        Row(
            horizontalArrangement = Arrangement.spacedBy(Dimens.Space12, Alignment.CenterHorizontally),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(text = text, style = textStyle, color = foreground, textAlign = TextAlign.Center,
                modifier = Modifier.weight(1f, fill = false))
            trailingIcon?.let {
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