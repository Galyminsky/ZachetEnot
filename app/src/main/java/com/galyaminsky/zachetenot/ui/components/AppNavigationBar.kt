package com.galyaminsky.zachetenot.ui.components

import androidx.annotation.DrawableRes
import androidx.compose.foundation.background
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
import com.galyaminsky.zachetenot.ui.theme.*

data class NavItem(val label: String, @DrawableRes val icon: Int)

@Composable
fun AppNavigationBar(items: List<NavItem>, selectedIndex: Int, onSelect: (Int) -> Unit, modifier: Modifier = Modifier) {
    Box(modifier = modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
        Box(modifier = Modifier.widthIn(max = Dimens.ContentMaxWidth).fillMaxWidth()) {
            Row(
                modifier = Modifier.fillMaxWidth().padding(horizontal = Dimens.Space8)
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
                            .padding(horizontal = Dimens.Space4),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center,
                    ) {
                        Box(modifier = Modifier
                            .then(if (selected) Modifier.background(color = Selected, shape = CapsuleShape) else Modifier)
                            .padding(horizontal = Dimens.Space16, vertical = Dimens.Space4),
                            contentAlignment = Alignment.Center) {
                            Icon(painter = painterResource(item.icon), contentDescription = null,
                                modifier = Modifier.size(Dimens.SelectionMark), tint = ink)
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
