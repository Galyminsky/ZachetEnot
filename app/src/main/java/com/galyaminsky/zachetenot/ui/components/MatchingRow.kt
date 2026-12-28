package com.galyaminsky.zachetenot.ui.components

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import com.galyaminsky.zachetenot.R
import com.galyaminsky.zachetenot.ui.theme.Dimens
import com.galyaminsky.zachetenot.ui.theme.EnotTypography
import com.galyaminsky.zachetenot.ui.theme.Primary
import com.galyaminsky.zachetenot.ui.theme.TextPrimary
import com.galyaminsky.zachetenot.ui.theme.TextSecondary

@Composable
fun MatchingRow(
    prompt: String, chosen: String?, locked: Boolean, onClick: () -> Unit,
    modifier: Modifier = Modifier, active: Boolean = false, correct: Boolean? = null, enabled: Boolean = true,
) {
    Row(
        modifier = modifier.fillMaxWidth().heightIn(min = Dimens.ButtonHeight)
            .answerSurface(selected = active || chosen != null, locked = locked, emphasized = active, correct = correct)
            .clickable(enabled = enabled && !locked, role = Role.Button, onClick = onClick)
            .padding(horizontal = Dimens.Space16, vertical = Dimens.Space8),
        horizontalArrangement = Arrangement.spacedBy(Dimens.Space12),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(text = prompt, style = EnotTypography.BodyStrong, color = TextPrimary, modifier = Modifier.weight(1f))
        Icon(painter = painterResource(R.drawable.ic_arrow_right), contentDescription = null, modifier = Modifier.size(Dimens.SmallIcon), tint = Primary)
        Text(text = chosen ?: stringResource(R.string.matching_choose), style = MaterialTheme.typography.bodyLarge, color = if (chosen == null) TextSecondary else TextPrimary, modifier = Modifier.weight(1f))
        if (correct != null) AnswerMark(correct = correct)
        else if (locked) Icon(painter = painterResource(R.drawable.ic_lock), contentDescription = null,
            modifier = Modifier.size(Dimens.SmallIcon), tint = Primary)
    }
}
