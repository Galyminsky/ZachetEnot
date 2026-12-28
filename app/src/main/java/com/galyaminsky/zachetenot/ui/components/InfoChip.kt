package com.galyaminsky.zachetenot.ui.components

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.galyaminsky.zachetenot.ui.theme.*

@Composable
fun InfoChip(text: String, modifier: Modifier = Modifier) {
    Box(modifier = modifier.enotSurface(color = Selected, radius = EnotRadius.Small)
        .padding(horizontal = Dimens.Space12, vertical = Dimens.Space4)) {
        Text(text = text, style = EnotTypography.CaptionEmphasis, color = Primary)
    }
}