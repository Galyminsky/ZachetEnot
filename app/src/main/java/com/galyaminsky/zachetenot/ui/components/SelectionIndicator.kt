package com.galyaminsky.zachetenot.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.unit.dp
import com.galyaminsky.zachetenot.ui.theme.*

enum class SelectionState { Default, Selected }

@Composable
fun SelectionIndicator(state: SelectionState, modifier: Modifier = Modifier) {
    val selected = state == SelectionState.Selected
    Box(modifier = modifier.size(20.dp).clip(CapsuleShape).background(color = Surface)
        .border(width = Dimens.BorderWidthInput, color = if (selected) Primary else TextSecondary,
            shape = CapsuleShape), contentAlignment = Alignment.Center) {
        if (selected) Box(modifier = Modifier.size(10.dp).background(color = Primary, shape = CapsuleShape))
    }
}