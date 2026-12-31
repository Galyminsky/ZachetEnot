package com.galyaminsky.zachetenot.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.selection.selectable
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.semantics.Role
import com.galyaminsky.zachetenot.ui.theme.*

@Composable
fun ChoiceOption(
    text: String, selected: Boolean, locked: Boolean, onClick: () -> Unit, modifier: Modifier = Modifier,
    correct: Boolean? = null, enabled: Boolean = true, compact: Boolean = false,
) {
    Row(modifier = modifier.fillMaxWidth().heightIn(min = Dimens.ButtonHeight)
        .enotSurface(color = when {
            correct == true -> SuccessContainer
            correct == false -> ErrorContainer
            selected && !locked -> Selected
            !enabled && !locked -> Disabled
            else -> Surface
        }, radius = EnotRadius.Input, border = BorderStroke(
            width = if (selected && !locked) Dimens.BorderWidthSelected else Dimens.BorderWidth,
            color = when (correct) {
                true -> SuccessInk
                false -> Error
                null -> if (selected && !locked) Primary else Border
            }), shadows = if (locked) emptyList() else EnotShadows.Subtle)
        .selectable(selected = selected, enabled = enabled && !locked, role = Role.RadioButton, onClick = onClick)
        .padding(horizontal = if (compact) Dimens.Space12 else Dimens.Space16, vertical = answerVerticalPadding(compact)),
        horizontalArrangement = Arrangement.spacedBy(if (compact) Dimens.Space8 else Dimens.Space12), verticalAlignment = Alignment.CenterVertically) {
        if (correct != null) AnswerMark(correct = correct) else RadioMark(selected = selected)
        Text(text = text, style = EnotTypography.Body,
            color = if (!enabled && !locked) TextSecondary else TextPrimary, modifier = Modifier.weight(1f))
    }
}

@Composable
private fun RadioMark(selected: Boolean) {
    Box(modifier = Modifier.size(Dimens.Space24).clip(CapsuleShape)
        .border(width = Dimens.BorderWidthSelected, color = if (selected) Primary else TextSecondary, shape = CapsuleShape),
        contentAlignment = Alignment.Center) {
        if (selected) Box(modifier = Modifier.size(Dimens.Space12).clip(CapsuleShape).background(color = Primary))
    }
}
