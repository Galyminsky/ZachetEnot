package com.galyaminsky.zachetenot.ui.components

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.style.TextAlign
import com.galyaminsky.zachetenot.R
import com.galyaminsky.zachetenot.ui.theme.Dimens
import com.galyaminsky.zachetenot.ui.theme.EnotTypography
import com.galyaminsky.zachetenot.ui.theme.Primary

@Composable
fun BackButton(onClick: () -> Unit, modifier: Modifier = Modifier, context: String = "") {
    Row(modifier = modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
        Row(
            modifier = Modifier.sizeIn(minWidth = Dimens.MinTouchTarget, minHeight = Dimens.MinTouchTarget)
                .clickable(role = Role.Button, onClick = onClick).padding(end = Dimens.Space8),
            horizontalArrangement = Arrangement.spacedBy(Dimens.Space8),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Icon(painter = painterResource(R.drawable.ic_arrow_left), contentDescription = null,
                modifier = Modifier.size(Dimens.Icon), tint = Primary)
            Text(text = stringResource(R.string.back), style = EnotTypography.Navigation, color = Primary)
        }
        if (context.isNotBlank()) {
            Text(text = context, style = EnotTypography.CaptionEmphasis, color = Primary,
                modifier = Modifier.weight(1f), textAlign = TextAlign.End)
        }
    }
}