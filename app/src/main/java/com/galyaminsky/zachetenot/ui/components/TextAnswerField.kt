package com.galyaminsky.zachetenot.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.ime
import androidx.compose.foundation.relocation.BringIntoViewRequester
import androidx.compose.foundation.relocation.bringIntoViewRequester
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.input.ImeAction
import com.galyaminsky.zachetenot.R
import com.galyaminsky.zachetenot.ui.theme.Border
import com.galyaminsky.zachetenot.ui.theme.Dimens
import com.galyaminsky.zachetenot.ui.theme.Disabled
import com.galyaminsky.zachetenot.ui.theme.EnotRadius
import com.galyaminsky.zachetenot.ui.theme.EnotShadows
import com.galyaminsky.zachetenot.ui.theme.EnotTypography
import com.galyaminsky.zachetenot.ui.theme.Error
import com.galyaminsky.zachetenot.ui.theme.ErrorContainer
import com.galyaminsky.zachetenot.ui.theme.Primary
import com.galyaminsky.zachetenot.ui.theme.Selected
import com.galyaminsky.zachetenot.ui.theme.Success
import com.galyaminsky.zachetenot.ui.theme.SuccessContainer
import com.galyaminsky.zachetenot.ui.theme.Surface
import com.galyaminsky.zachetenot.ui.theme.TextPrimary
import com.galyaminsky.zachetenot.ui.theme.TextSecondary

@Composable
fun TextAnswerField(
    label: String,
    value: String,
    onValueChange: (String) -> Unit,
    placeholder: String,
    hint: String,
    locked: Boolean,
    modifier: Modifier = Modifier,
    correct: Boolean? = null,
    enabled: Boolean = true,
    inputModifier: Modifier = Modifier,
    imeAction: ImeAction = ImeAction.Done,
    keyboardActions: KeyboardActions = KeyboardActions.Default,
    compact: Boolean = false,
) {
    var isFocused by remember { mutableStateOf(false) }
    val bringIntoView = remember { BringIntoViewRequester() }
    val imeBottom = WindowInsets.ime.getBottom(LocalDensity.current)
    LaunchedEffect(isFocused, imeBottom) {
        if (isFocused && imeBottom > 0) {
            withFrameNanos { }
            bringIntoView.bringIntoView()
        }
    }
    val emphasized = isFocused || value.isNotEmpty()
    Column(modifier = modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(Dimens.Space4)) {
        Text(text = label, style = EnotTypography.Label, color = TextSecondary)
        Row(
            modifier = Modifier.fillMaxWidth()
                .heightIn(min = Dimens.ButtonHeight)
                .enotSurface(
                    color = when (correct) {
                        true -> SuccessContainer
                        false -> ErrorContainer
                        null -> if (locked || !enabled) Disabled else if (emphasized) Selected else Surface
                    },
                    radius = EnotRadius.Input,
                    border = BorderStroke(
                        width = if (isFocused || correct != null) Dimens.BorderWidthInput else Dimens.BorderWidth,
                        color = when (correct) {
                            true -> Success
                            false -> Error
                            null -> if (emphasized && !locked) Primary else Border
                        },
                    ),
                    shadows = if (locked) emptyList() else EnotShadows.Input,
                    innerShadows = if (locked) emptyList() else EnotShadows.InputInset,
                )
                .padding(horizontal = Dimens.Space12),
            horizontalArrangement = Arrangement.spacedBy(Dimens.Space12),
            verticalAlignment = Alignment.CenterVertically
        ) {
            BasicTextField(
                value = value,
                onValueChange = onValueChange,
                modifier = Modifier.weight(1f).heightIn(min = Dimens.MinTouchTarget).then(inputModifier).bringIntoViewRequester(bringIntoView).onFocusChanged { isFocused = it.isFocused }
                    .semantics { contentDescription = label },
                enabled = enabled && !locked,
                singleLine = !locked,
                textStyle = EnotTypography.TaskBody.copy(color = TextPrimary),
                cursorBrush = SolidColor(Primary),
                keyboardOptions = KeyboardOptions(imeAction = imeAction, autoCorrectEnabled = false),
                keyboardActions = keyboardActions,
                decorationBox = { inner ->
                    Box(modifier = Modifier.padding(vertical = answerVerticalPadding(compact)), contentAlignment = Alignment.CenterStart) {
                        if (value.isEmpty()) {
                            Text(text = placeholder, style = MaterialTheme.typography.bodyLarge, color = TextSecondary)
                        }
                        inner()
                    }
                }
            )
            if (correct != null) {
                AnswerMark(correct = correct)
            } else if (locked) {
                Icon(painter = painterResource(R.drawable.ic_lock), contentDescription = null, modifier = Modifier.size(Dimens.SmallIcon), tint = Primary)
            }
        }
        if (hint.isNotEmpty()) {
            Text(text = hint, style = MaterialTheme.typography.labelMedium, color = TextSecondary)
        }
    }
}
