package com.galyaminsky.zachetenot.ui.components

import androidx.annotation.DrawableRes
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.style.TextAlign
import com.galyaminsky.zachetenot.ui.theme.*

data class NavItem(val label: String, @DrawableRes val icon: Int)

@Composable
fun AppNavigationBar(items: List<NavItem>, selectedIndex: Int, onSelect: (Int) -> Unit, modifier: Modifier = Modifier) {
    Box(modifier = modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
        BoxWithConstraints(modifier = Modifier.widthIn(max = Dimens.ContentMaxWidth).fillMaxWidth()) {
            val gutter = if (maxWidth >= Dimens.NavWideThreshold) Dimens.Space24 else Dimens.Space20
            Row(
                modifier = Modifier.fillMaxWidth().padding(start = gutter, end = gutter, bottom = Dimens.Space16)
                    .heightIn(min = Dimens.NavPanelHeight).height(IntrinsicSize.Min)
                    .enotSurface(color = Surface, border = BorderStroke(width = Dimens.BorderWidth, color = Border), shadows = EnotShadows.Raised)
                    .selectableGroup().padding(Dimens.Space4),
                horizontalArrangement = Arrangement.spacedBy(Dimens.Space4),
            ) {
                items.forEachIndexed { index, item ->
                    val selected = index == selectedIndex
                    Column(
                        modifier = Modifier.weight(1f).fillMaxHeight().heightIn(min = Dimens.MinTouchTarget)
                            .selectable(selected = selected, role = Role.Tab, onClick = { onSelect(index) })
                            .padding(horizontal = Dimens.Space4),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center,
                    ) {
                        Icon(painter = painterResource(item.icon), contentDescription = null,
                            modifier = Modifier.size(Dimens.Icon), tint = if (selected) Secondary else Primary)
                        Spacer(modifier = Modifier.height(Dimens.Space4))
                        Text(text = item.label, modifier = Modifier.fillMaxWidth(), color = Primary,
                            style = if (selected) EnotTypography.TabActive else EnotTypography.TabInactive, textAlign = TextAlign.Center)
                        Spacer(modifier = Modifier.height(Dimens.Space4))
                        Box(modifier = Modifier.size(Dimens.NavMarkerWidth, Dimens.NavMarkerHeight).then(
                            if (selected) Modifier.background(color = Primary, shape = RoundedCornerShape(Dimens.NavMarkerRadius))
                            else Modifier,
                        ))
                    }
                }
            }
        }
    }
}