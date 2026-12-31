package com.galyaminsky.zachetenot.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.dropShadow
import androidx.compose.ui.draw.innerShadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.shadow.Shadow
import androidx.compose.ui.unit.Dp
import com.galyaminsky.zachetenot.ui.theme.*

internal fun Modifier.enotSurface(
    color: Color,
    radius: Dp = EnotRadius.Card,
    border: BorderStroke? = null,
    shadows: List<Shadow> = emptyList(),
    innerShadows: List<Shadow> = emptyList(),
): Modifier {
    val shape = RoundedCornerShape(radius)
    val raised = shadows.fold(this) { result, shadow ->
        result.dropShadow(shape = shape, shadow = shadow)
    }
    val surface = raised.clip(shape).background(color = color)
    val inset = innerShadows.fold(surface) { result, shadow ->
        result.innerShadow(shape = shape, shadow = shadow)
    }
    return if (border == null) inset else inset.border(border = border, shape = shape)
}

internal fun answerVerticalPadding(compact: Boolean): Dp =
    if (compact) Dimens.Space8 * 1.15f else Dimens.Space8
