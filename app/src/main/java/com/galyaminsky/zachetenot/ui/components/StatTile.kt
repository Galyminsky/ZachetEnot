package com.galyaminsky.zachetenot.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.galyaminsky.zachetenot.ui.theme.Border
import com.galyaminsky.zachetenot.ui.theme.Dimens
import com.galyaminsky.zachetenot.ui.theme.EnotShadows
import com.galyaminsky.zachetenot.ui.theme.Surface
import com.galyaminsky.zachetenot.ui.theme.TextPrimary
import com.galyaminsky.zachetenot.ui.theme.TextSecondary

@Composable
fun StatTile(value: String, label: String, modifier: Modifier = Modifier) {
    Column(
        modifier = modifier.enotSurface(color = Surface, border = BorderStroke(width = Dimens.BorderWidth, color = Border), shadows = EnotShadows.Subtle).padding(Dimens.Space16),
        verticalArrangement = Arrangement.spacedBy(Dimens.Space8)
    ) {
        Text(text = value, style = MaterialTheme.typography.titleLarge, color = TextPrimary)
        Text(text = label, style = MaterialTheme.typography.labelMedium, color = TextSecondary)
    }
}
