package com.galyaminsky.zachetenot.ui.components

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
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.Role
import com.galyaminsky.zachetenot.R
import com.galyaminsky.zachetenot.ui.theme.CapsuleShape
import com.galyaminsky.zachetenot.ui.theme.Dimens
import com.galyaminsky.zachetenot.ui.theme.EnotTypography
import com.galyaminsky.zachetenot.ui.theme.Primary
import com.galyaminsky.zachetenot.ui.theme.TextPrimary
import com.galyaminsky.zachetenot.ui.theme.TextSecondary

@Composable
fun ChoiceOption(
    text: String, selected: Boolean, locked: Boolean, onClick: () -> Unit, modifier: Modifier = Modifier,
    correct: Boolean? = null, enabled: Boolean = true, compact: Boolean = false,
) {
    Row(modifier = modifier.fillMaxWidth().heightIn(min = answerMinHeight(compact))
        .answerSurface(selected = selected, locked = locked || !enabled, correct = correct)
        .selectable(selected = selected, enabled = enabled && !locked, role = Role.RadioButton, onClick = onClick)
        .padding(horizontal = if (compact) Dimens.Space12 else Dimens.Space16, vertical = answerVerticalPadding(compact)),
        horizontalArrangement = Arrangement.spacedBy(if (compact) Dimens.Space8 else Dimens.Space12), verticalAlignment = Alignment.CenterVertically) {
        RadioMark(selected = selected)
        Text(text = text, style = when {
            compact && selected -> EnotTypography.BodyStrong
            compact -> EnotTypography.TaskBody
            else -> MaterialTheme.typography.bodyLarge
        },
            color = if (!enabled && !locked) TextSecondary else TextPrimary, modifier = Modifier.weight(1f))
        if (correct != null) AnswerMark(correct = correct)
        else if (locked && selected) Icon(painter = painterResource(R.drawable.ic_lock), contentDescription = null,
            modifier = Modifier.size(Dimens.SmallIcon), tint = Primary)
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
