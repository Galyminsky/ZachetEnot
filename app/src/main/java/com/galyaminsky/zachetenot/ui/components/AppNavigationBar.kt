package com.galyaminsky.zachetenot.ui.components

import androidx.annotation.DrawableRes
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.style.TextAlign
import com.galyaminsky.zachetenot.ui.screenGutter
import com.galyaminsky.zachetenot.ui.theme.*
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

data class NavItem(val label: String, @param:DrawableRes val icon: Int)

@Composable
fun AppNavigationBar(items: List<NavItem>, selectedIndex: Int, onSelect: (Int) -> Unit, modifier: Modifier = Modifier, topGap: Dp = Dimens.Space4) {
    val gutter = screenGutter()
    Box(modifier = modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
        Box(modifier = Modifier.widthIn(max = Dimens.ContentMaxWidth + gutter * 2).fillMaxWidth()
            .padding(horizontal = gutter).padding(top = topGap)) {
            Row(
                modifier = Modifier.fillMaxWidth()
                    .enotSurface(color = Surface, border = BorderStroke(width = Dimens.BorderWidth, color = Border),
                        shadows = EnotShadows.Subtle)
                    .heightIn(min = Dimens.NavPanelHeight).height(IntrinsicSize.Min)
                    .selectableGroup().padding(Dimens.Space4),
                horizontalArrangement = Arrangement.spacedBy(Dimens.Space4),
            ) {
                items.forEachIndexed { index, item ->
                    val selected = index == selectedIndex
                    val ink = if (selected) Primary else TextSecondary
                    Column(
                        modifier = Modifier.weight(1f).fillMaxHeight().heightIn(min = Dimens.MinTouchTarget)
                            .selectable(selected = selected, role = Role.Tab, onClick = { onSelect(index) })
                            .then(if (selected) Modifier.background(color = Selected, shape = RoundedCornerShape(18.dp)) else Modifier)
                            .padding(horizontal = Dimens.Space4),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center,
                    ) {
                        Box(modifier = Modifier
                            .padding(vertical = Dimens.Space4),
                            contentAlignment = Alignment.Center) {
                            Icon(painter = painterResource(item.icon), contentDescription = null,
                                modifier = Modifier.size(22.dp), tint = ink)
                        }
                        Spacer(modifier = Modifier.height(Dimens.Space4))
                        Text(text = item.label, modifier = Modifier.fillMaxWidth(), color = ink,
                            style = if (selected) EnotTypography.Label else EnotTypography.TabInactive, textAlign = TextAlign.Center)
                    }
                }
            }
        }
    }
}
