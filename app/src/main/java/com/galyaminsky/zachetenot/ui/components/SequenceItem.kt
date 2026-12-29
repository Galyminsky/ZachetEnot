package com.galyaminsky.zachetenot.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.Role
import com.galyaminsky.zachetenot.R
import com.galyaminsky.zachetenot.ui.theme.Dimens
import com.galyaminsky.zachetenot.ui.theme.EnotRadius
import com.galyaminsky.zachetenot.ui.theme.EnotTypography
import com.galyaminsky.zachetenot.ui.theme.Error
import com.galyaminsky.zachetenot.ui.theme.Primary
import com.galyaminsky.zachetenot.ui.theme.Success
import com.galyaminsky.zachetenot.ui.theme.Surface
import com.galyaminsky.zachetenot.ui.theme.TextPrimary

@Composable
fun SequenceItem(
    text: String, position: Int?, locked: Boolean, onClick: () -> Unit, modifier: Modifier = Modifier,
    correct: Boolean? = null, enabled: Boolean = true, clickLabel: String? = null,
    compact: Boolean = false,
) {
    Row(
        modifier = modifier.fillMaxWidth().heightIn(min = answerMinHeight(compact))
            .answerSurface(selected = position != null, locked = locked, correct = correct)
            .clickable(enabled = enabled && !locked, role = Role.Button, onClickLabel = clickLabel, onClick = onClick)
            .padding(horizontal = Dimens.Space12, vertical = answerVerticalPadding(compact)),
        horizontalArrangement = Arrangement.spacedBy(Dimens.Space12),
        verticalAlignment = Alignment.CenterVertically
    ) {
        if (position == null) {
            Box(contentAlignment = Alignment.Center, modifier = Modifier.size(Dimens.Icon)) {
                Box(modifier = Modifier.width(Dimens.Space12).height(Dimens.BorderWidthSelected).background(color = Primary))
                Box(modifier = Modifier.height(Dimens.Space12).width(Dimens.BorderWidthSelected).background(color = Primary))
            }
        } else {
            Text(text = position.toString(), style = EnotTypography.CompactAction, color = Surface,
                modifier = Modifier.enotSurface(color = when (correct) {
                    true -> Success
                    false -> Error
                    null -> Primary
                }, radius = EnotRadius.Small)
                    .padding(horizontal = Dimens.Space8, vertical = Dimens.Space4))
        }
        Text(text = text, style = EnotTypography.TaskBody, color = TextPrimary, modifier = Modifier.weight(1f))
        if (correct != null) AnswerMark(correct = correct)
        else if (locked) Icon(painter = painterResource(R.drawable.ic_lock), contentDescription = null,
            modifier = Modifier.size(Dimens.SmallIcon), tint = Primary)
    }
}
