package com.galyaminsky.zachetenot.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.painterResource
import com.galyaminsky.zachetenot.R
import com.galyaminsky.zachetenot.ui.theme.Border
import com.galyaminsky.zachetenot.ui.theme.CapsuleShape
import com.galyaminsky.zachetenot.ui.theme.Dimens
import com.galyaminsky.zachetenot.ui.theme.Primary
import com.galyaminsky.zachetenot.ui.theme.Surface

enum class SelectionState { Default, Selected }

@Composable
fun SelectionIndicator(state: SelectionState, modifier: Modifier = Modifier) {
    val backgroundColor = when (state) {
        SelectionState.Default -> Surface
        SelectionState.Selected -> Primary
    }

    Box(
        modifier = modifier
            .size(Dimens.SelectionMark)
            .clip(CapsuleShape)
            .background(color = backgroundColor)
            .then(if (state == SelectionState.Default) Modifier.border(width = Dimens.BorderWidthSelected, color = Border, shape = CapsuleShape) else Modifier),
        contentAlignment = Alignment.Center
    ) {
        when (state) {
            SelectionState.Default -> Unit
            SelectionState.Selected -> Icon(
                painter = painterResource(R.drawable.ic_check),
                contentDescription = null,
                tint = Surface,
                modifier = Modifier.size(Dimens.SmallIcon)
            )
        }
    }
}
