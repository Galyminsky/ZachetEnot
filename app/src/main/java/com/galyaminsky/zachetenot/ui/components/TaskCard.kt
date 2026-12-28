package com.galyaminsky.zachetenot.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Text
import androidx.compose.material3.HorizontalDivider
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.galyaminsky.zachetenot.ui.theme.Accent
import com.galyaminsky.zachetenot.ui.theme.Border
import com.galyaminsky.zachetenot.ui.theme.Dimens
import com.galyaminsky.zachetenot.ui.theme.EnotShadows
import com.galyaminsky.zachetenot.ui.theme.EnotTypography
import com.galyaminsky.zachetenot.ui.theme.Primary
import com.galyaminsky.zachetenot.ui.theme.Surface
import com.galyaminsky.zachetenot.ui.theme.TextPrimary

@Composable
fun TaskCard(label: String, text: String, modifier: Modifier = Modifier, material: String = "") {
    Column(modifier = modifier.fillMaxWidth().enotSurface(color = Surface, border = BorderStroke(width = Dimens.BorderWidthSelected, color = Accent), shadows = EnotShadows.Card).padding(horizontal = Dimens.Space16, vertical = Dimens.Space12),
        verticalArrangement = Arrangement.spacedBy(Dimens.Space16)) {
        Text(text = label, style = EnotTypography.CompactAction, color = Primary)
        Text(text = text, style = EnotTypography.TaskBody, color = TextPrimary)
        if (material.isNotBlank()) {
            HorizontalDivider(color = Border)
            Text(text = material, style = EnotTypography.TaskBody, color = TextPrimary)
        }
    }
}
