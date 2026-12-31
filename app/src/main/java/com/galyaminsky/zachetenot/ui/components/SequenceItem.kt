package com.galyaminsky.zachetenot.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.withFrameNanos
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.CustomAccessibilityAction
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.customActions
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.unit.dp
import com.galyaminsky.zachetenot.R
import com.galyaminsky.zachetenot.ui.theme.*

@Composable
fun SequenceItem(
    text: String, position: Int?, locked: Boolean, onClick: () -> Unit, modifier: Modifier = Modifier,
    correct: Boolean? = null, enabled: Boolean = true, clickLabel: String? = null,
    compact: Boolean = false,
    dragging: Boolean = false,
    onMoveUp: (() -> Unit)? = null,
    onMoveDown: (() -> Unit)? = null,
    dragHandle: Modifier = Modifier,
) {
    val editable = enabled && !locked
    var showMoves by remember { mutableStateOf(false) }
    var handleFocused by remember { mutableStateOf(false) }
    var restoreHandleFocus by remember { mutableStateOf(false) }
    val handleFocus = remember { FocusRequester() }
    LaunchedEffect(restoreHandleFocus, showMoves) {
        if (restoreHandleFocus && !showMoves) {
            withFrameNanos { }
            if (editable && (onMoveUp != null || onMoveDown != null)) handleFocus.requestFocus()
            restoreHandleFocus = false
        }
    }
    val number = position?.let { stringResource(R.string.learning_sequence_position, it) }.orEmpty()
    val up = stringResource(R.string.learning_sequence_up, text)
    val down = stringResource(R.string.learning_sequence_down, text)
    Row(
        modifier = modifier.fillMaxWidth().heightIn(min = if (compact) 58.dp else Dimens.ButtonHeight)
            .enotSurface(color = when {
                dragging -> Selected
                correct == true -> SuccessContainer
                correct == false -> ErrorContainer
                else -> Surface
            }, radius = EnotRadius.Input,
                border = BorderStroke(width = if (dragging) Dimens.BorderWidthSelected else Dimens.BorderWidth,
                    color = if (dragging) Primary else Border),
                shadows = if (dragging) EnotShadows.Card else EnotShadows.Subtle)
            .then(if (position == null) Modifier.clickable(enabled = editable, role = Role.Button,
                onClickLabel = clickLabel, onClick = onClick) else Modifier)
            .padding(start = Dimens.Space12, end = Dimens.Space8, top = Dimens.Space4, bottom = Dimens.Space4),
        horizontalArrangement = Arrangement.spacedBy(Dimens.Space4),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        if (position != null) Text(text = position.toString(), style = EnotTypography.Label,
            color = TextSecondary, modifier = Modifier.widthIn(min = Dimens.Space16))
        Text(text = text, style = EnotTypography.Body, color = TextPrimary, modifier = Modifier.weight(1f))
        when {
            correct != null -> AnswerMark(correct = correct)
            position == null -> Box(modifier = Modifier.size(Dimens.MinTouchTarget),
                contentAlignment = Alignment.Center) {
                Box(modifier = Modifier.fillMaxSize().background(color = Selected,
                    shape = RoundedCornerShape(EnotRadius.Small)), contentAlignment = Alignment.Center) {
                    Icon(painter = painterResource(R.drawable.ic_lucide_plus), contentDescription = null,
                        modifier = Modifier.size(20.dp), tint = Primary)
                }
            }
            !locked -> {
                Box {
                    IconButton(onClick = {
                        restoreHandleFocus = handleFocused
                        showMoves = true
                    },
                        enabled = editable && (onMoveUp != null || onMoveDown != null),
                        modifier = dragHandle.size(Dimens.MinTouchTarget).focusRequester(handleFocus)
                            .onFocusChanged { handleFocused = it.isFocused }.semantics {
                            liveRegion = LiveRegionMode.Polite
                            stateDescription = number
                            if (editable) customActions = listOfNotNull(
                                onMoveUp?.let { action -> CustomAccessibilityAction(up) { action(); true } },
                                onMoveDown?.let { action -> CustomAccessibilityAction(down) { action(); true } },
                            )
                        }) {
                        Icon(painter = painterResource(R.drawable.ic_lucide_grip_vertical),
                            contentDescription = stringResource(R.string.learning_sequence_move, text),
                            modifier = Modifier.size(Dimens.Icon), tint = Primary)
                    }
                    DropdownMenu(expanded = showMoves && editable && !dragging, onDismissRequest = { showMoves = false }) {
                        if (onMoveUp != null) DropdownMenuItem(
                            text = { Text(text = stringResource(R.string.learning_move_up)) },
                            onClick = { showMoves = false; onMoveUp() })
                        if (onMoveDown != null) DropdownMenuItem(
                            text = { Text(text = stringResource(R.string.learning_move_down)) },
                            onClick = { showMoves = false; onMoveDown() })
                    }
                }
                IconButton(onClick = onClick, enabled = editable, modifier = Modifier.size(Dimens.MinTouchTarget)) {
                    Icon(painter = painterResource(R.drawable.ic_lucide_x),
                        contentDescription = stringResource(R.string.learning_sequence_remove_item, text),
                        modifier = Modifier.size(20.dp), tint = Primary)
                }
            }
        }
    }
}
