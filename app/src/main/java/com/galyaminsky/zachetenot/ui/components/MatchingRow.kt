package com.galyaminsky.zachetenot.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.unit.dp
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import com.galyaminsky.zachetenot.R
import com.galyaminsky.zachetenot.ui.theme.*

@Composable
fun MatchingRow(
    prompt: String, chosen: String?, locked: Boolean, onClick: () -> Unit,
    modifier: Modifier = Modifier, active: Boolean = false, correct: Boolean? = null, enabled: Boolean = true,
    compact: Boolean = false,
) {
    Row(
        modifier = modifier.fillMaxWidth().heightIn(min = if (compact) 66.dp else Dimens.ButtonHeight)
            .enotSurface(color = when {
                correct == true -> SuccessContainer
                correct == false -> ErrorContainer
                active -> Selected
                else -> Surface
            }, radius = EnotRadius.Input, border = BorderStroke(
                width = if (active) Dimens.BorderWidthInput else Dimens.BorderWidth,
                color = when (correct) {
                    true -> SuccessInk
                    false -> Error
                    null -> if (active) Primary else Border
                }), shadows = EnotShadows.Subtle)
            .clickable(enabled = enabled && !locked, role = Role.Button, onClick = onClick)
            .padding(horizontal = Dimens.Space12, vertical = 10.dp),
        horizontalArrangement = Arrangement.spacedBy(Dimens.Space12),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(Dimens.Space4)) {
            Text(text = prompt, style = EnotTypography.CompactAction, color = TextPrimary)
            Text(text = chosen ?: stringResource(R.string.matching_choose),
                style = EnotTypography.BodySmall, color = if (chosen == null) TextSecondary else TextPrimary)
        }
        if (correct != null) AnswerMark(correct = correct)
        else if (!locked) Icon(painter = painterResource(R.drawable.ic_lucide_chevron_down), contentDescription = null,
            modifier = Modifier.size(22.dp).rotate(if (active) 180f else 0f), tint = Primary)
    }
}
