package com.galyaminsky.zachetenot.ui.components

import android.view.WindowManager
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.paneTitle
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.compose.ui.window.DialogWindowProvider
import com.galyaminsky.zachetenot.ui.theme.*

@Composable
internal fun DialogPanel(
    title: String,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier,
    maxWidth: Dp = Dimens.DialogMaxWidth,
    content: @Composable ColumnScope.() -> Unit,
) {
    Dialog(onDismissRequest = onDismiss, properties = DialogProperties(usePlatformDefaultWidth = false)) {
        val view = LocalView.current
        SideEffect {
            (view.parent as? DialogWindowProvider)?.window?.apply {
                addFlags(WindowManager.LayoutParams.FLAG_DIM_BEHIND)
                setDimAmount(Scrim.alpha)
            }
        }
        Column(
            modifier = modifier.padding(Dimens.Space24).widthIn(max = maxWidth).fillMaxWidth()
                .enotSurface(color = Surface, border = BorderStroke(width = Dimens.BorderWidth, color = Border), shadows = EnotShadows.Dialog)
                .semantics { paneTitle = title }.verticalScroll(rememberScrollState()).padding(Dimens.Space24),
            verticalArrangement = Arrangement.spacedBy(Dimens.Space12),
            content = content,
        )
    }
}

@Composable
fun StateDialog(
    badge: String,
    title: String,
    message: String,
    primaryLabel: String,
    onPrimary: () -> Unit,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier,
    secondaryLabel: String? = null,
    onSecondary: (() -> Unit)? = null,
    destructive: Boolean = false,
) {
    DialogPanel(title = title, onDismiss = onDismiss, modifier = modifier) {
        InfoChip(text = badge, modifier = Modifier.align(Alignment.CenterHorizontally))
        Text(text = title, modifier = Modifier.fillMaxWidth().semantics { heading() },
            style = EnotTypography.DialogTitle, color = TextPrimary, textAlign = TextAlign.Center)
        Text(text = message, modifier = Modifier.fillMaxWidth(),
            style = EnotTypography.Instruction, color = TextSecondary, textAlign = TextAlign.Center)
        AppButton(text = primaryLabel, onClick = onPrimary, modifier = Modifier.fillMaxWidth(),
            style = if (destructive) AppButtonStyle.Destructive else AppButtonStyle.Primary)
        if (secondaryLabel != null && onSecondary != null) {
            AppButton(text = secondaryLabel, onClick = onSecondary, modifier = Modifier.fillMaxWidth(),
                style = AppButtonStyle.Secondary)
        }
    }
}