package com.galyaminsky.zachetenot.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.Role
import androidx.compose.foundation.selection.selectable
import androidx.compose.ui.unit.dp
import com.galyaminsky.zachetenot.R
import com.galyaminsky.zachetenot.ui.theme.Border
import com.galyaminsky.zachetenot.ui.theme.CapsuleShape
import com.galyaminsky.zachetenot.ui.theme.Dimens
import com.galyaminsky.zachetenot.ui.theme.Primary
import com.galyaminsky.zachetenot.ui.theme.Selected
import com.galyaminsky.zachetenot.ui.theme.Surface
import com.galyaminsky.zachetenot.ui.theme.TextPrimary

@Composable
fun ChoiceOption(text: String, selected: Boolean, locked: Boolean, onClick: () -> Unit, modifier: Modifier = Modifier) {
    Row(modifier = modifier.fillMaxWidth().heightIn(min = 56.dp).clip(MaterialTheme.shapes.medium)
        .background(color = if (selected) Selected else Surface)
        .border(width = if (selected) Dimens.BorderWidthSelected else Dimens.BorderWidth,
            color = if (selected) Primary else Border, shape = MaterialTheme.shapes.medium)
        .selectable(selected = selected, enabled = !locked, role = Role.RadioButton, onClick = onClick)
        .padding(horizontal = Dimens.Space16, vertical = Dimens.Space8),
        horizontalArrangement = Arrangement.spacedBy(Dimens.Space12), verticalAlignment = Alignment.CenterVertically) {
        RadioMark(selected)
        Text(text = text, style = MaterialTheme.typography.bodyLarge, color = TextPrimary, modifier = Modifier.weight(1f))
        if (locked && selected) Icon(painter = painterResource(R.drawable.ic_lock), contentDescription = null, modifier = Modifier.size(Dimens.Space18), tint = Primary)
    }
}

@Composable
private fun RadioMark(selected: Boolean) {
    Box(modifier = Modifier.size(Dimens.Space24).clip(CapsuleShape)
        .border(width = Dimens.BorderWidthSelected, color = if (selected) Primary else Border, shape = CapsuleShape),
        contentAlignment = Alignment.Center) {
        if (selected) Box(modifier = Modifier.size(Dimens.Space12).clip(CapsuleShape).background(color = Primary))
    }
}
