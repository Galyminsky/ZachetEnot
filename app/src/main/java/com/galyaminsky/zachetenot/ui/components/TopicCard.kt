package com.galyaminsky.zachetenot.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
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
import com.galyaminsky.zachetenot.R
import com.galyaminsky.zachetenot.ui.theme.Border
import com.galyaminsky.zachetenot.ui.theme.Dimens
import com.galyaminsky.zachetenot.ui.theme.Primary
import com.galyaminsky.zachetenot.ui.theme.Surface
import com.galyaminsky.zachetenot.ui.theme.TextPrimary
import com.galyaminsky.zachetenot.ui.theme.TextSecondary

@Composable
fun TopicCard(title: String, onClick: () -> Unit, modifier: Modifier = Modifier, description: String = "") {
    val shape = MaterialTheme.shapes.large
    Row(
        modifier = modifier.fillMaxWidth().clip(shape).background(color = Surface)
            .border(Dimens.BorderWidth, Border, shape).clickable(role = Role.Button, onClick = onClick)
            .padding(Dimens.Space16),
        horizontalArrangement = Arrangement.spacedBy(Dimens.Space12),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(Dimens.Space8)) {
            Text(text = title, style = MaterialTheme.typography.titleMedium, color = TextPrimary)
            if (description.isNotBlank()) {
                Text(text = description, style = MaterialTheme.typography.bodySmall, color = TextSecondary)
            }
        }
        Icon(painter = painterResource(R.drawable.ic_arrow_right), contentDescription = null,
            modifier = Modifier.size(Dimens.Space20), tint = Primary)
    }
}
