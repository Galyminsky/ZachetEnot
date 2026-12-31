package com.galyaminsky.zachetenot.ui.components

import android.view.WindowManager
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.paneTitle
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.compose.ui.window.DialogWindowProvider
import com.galyaminsky.zachetenot.R
import com.galyaminsky.zachetenot.ui.theme.*

@Composable
internal fun DialogPanel(
    title: String,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier,
    maxWidth: Dp = Dimens.DialogMaxWidth,
    footer: (@Composable () -> Unit)? = null,
    horizontalMargin: Dp = Dimens.Space16,
    verticalGap: Dp = Dimens.Space12,
    contentPadding: PaddingValues? = null,
    content: @Composable ColumnScope.() -> Unit,
) {
    val shortWindow = with(LocalDensity.current) {
        androidx.compose.ui.platform.LocalWindowInfo.current.containerSize.height.toDp() < Dimens.DialogMaxWidth * fontScale
    }
    Dialog(onDismissRequest = onDismiss, properties = DialogProperties(usePlatformDefaultWidth = false)) {
        val view = LocalView.current
        SideEffect {
            (view.parent as? DialogWindowProvider)?.window?.apply {
                addFlags(WindowManager.LayoutParams.FLAG_DIM_BEHIND)
                setDimAmount(Scrim.alpha)
            }
        }
        val surface = modifier.padding(horizontal = horizontalMargin, vertical = Dimens.Space16).widthIn(max = maxWidth).fillMaxWidth()
            .enotSurface(color = Surface, border = BorderStroke(width = Dimens.BorderWidth, color = Border), shadows = EnotShadows.Dialog)
            .semantics { paneTitle = title }
        if (footer == null || shortWindow) {
            Column(modifier = surface.verticalScroll(rememberScrollState())
                .padding(contentPadding ?: PaddingValues(Dimens.Space24)),
                verticalArrangement = Arrangement.spacedBy(verticalGap)) {
                content()
                footer?.invoke()
            }
        } else {
            Column(modifier = surface.padding(contentPadding ?:
                PaddingValues(horizontal = Dimens.Space24, vertical = Dimens.Space18))) {
                Column(modifier = Modifier.weight(1f, fill = false).verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(Dimens.Space8), content = content)
                footer()
            }
        }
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
    showBadge: Boolean = true,
) {
    DialogPanel(title = title, onDismiss = onDismiss, modifier = modifier,
        horizontalMargin = if (showBadge) Dimens.Space16 else Dimens.Space24,
        verticalGap = if (showBadge) Dimens.Space12 else Dimens.Space16) {
        if (destructive && showBadge) {
            Icon(painter = painterResource(R.drawable.ic_lucide_trash), contentDescription = null,
                modifier = Modifier.align(Alignment.CenterHorizontally)
                    .enotSurface(color = ErrorContainer, radius = EnotRadius.Input)
                    .padding(Dimens.Space12).size(Dimens.Icon), tint = Error)
        } else if (showBadge) {
            InfoChip(text = badge, modifier = Modifier.align(Alignment.CenterHorizontally))
        }
        Text(text = title, modifier = Modifier.fillMaxWidth().semantics { heading() },
            style = EnotTypography.DialogTitle, color = TextPrimary, textAlign = TextAlign.Center)
        Text(text = message, modifier = Modifier.fillMaxWidth(),
            style = EnotTypography.Instruction, color = TextPrimary, textAlign = TextAlign.Center)
        AppButton(text = primaryLabel, onClick = onPrimary, modifier = Modifier.fillMaxWidth(),
            style = if (destructive) AppButtonStyle.Destructive else AppButtonStyle.Primary)
        if (secondaryLabel != null && onSecondary != null) {
            AppButton(text = secondaryLabel, onClick = onSecondary, modifier = Modifier.fillMaxWidth(),
                style = AppButtonStyle.Secondary)
        }
    }
}
