package com.galyaminsky.zachetenot.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.background
import androidx.compose.ui.draw.clip
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.galyaminsky.zachetenot.R
import com.galyaminsky.zachetenot.ui.StudyPage
import com.galyaminsky.zachetenot.ui.screenGutter
import com.galyaminsky.zachetenot.ui.components.*
import com.galyaminsky.zachetenot.ui.theme.*

@Composable
internal fun WelcomeTemplate(
    title: String,
    message: String,
    support: String,
    action: String,
    onAction: () -> Unit,
    modifier: Modifier = Modifier,
) {
    StudyPage(modifier = modifier) {
        VariantHeader()
        Text(text = title, style = EnotTypography.WelcomeTitle, color = TextPrimary,
            modifier = Modifier.semantics { heading() })
        Text(text = message, style = EnotTypography.TaskBody, color = TextSecondary)
        Column(
            modifier = Modifier.fillMaxWidth().padding(Dimens.Space16),
            verticalArrangement = Arrangement.spacedBy(Dimens.Space12),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Image(painter = painterResource(R.drawable.raccoon_welcome), contentDescription = null,
                modifier = Modifier.size(Dimens.WelcomeWidth, Dimens.WelcomeHeight), contentScale = ContentScale.Fit)
            Text(text = support, style = EnotTypography.ActionLabel, color = TextPrimary, textAlign = TextAlign.Center,
                modifier = Modifier.enotSurface(color = Warm, radius = EnotRadius.Button, shadows = EnotShadows.Subtle)
                    .padding(horizontal = Dimens.Space16, vertical = Dimens.Space12))
        }
        AppButton(text = action, onClick = onAction, modifier = Modifier.fillMaxWidth())
    }
}

@Composable
internal fun HomeTemplate(
    title: String,
    supportingText: String,
    gradeLabel: String,
    onChangeGrade: (() -> Unit)?,
    modifier: Modifier = Modifier,
    heroModifier: Modifier = Modifier,
    hasHistory: Boolean = false,
    decoration: (@Composable BoxWithConstraintsScope.() -> Unit)? = null,
    content: @Composable ColumnScope.() -> Unit,
) {
    val narrow = screenGutter() == Dimens.Space16
    StudyPage(modifier = modifier, header = { VariantHeader() }, decoration = decoration,
        topPadding = if (narrow) Dimens.Space8 else Dimens.Space12,
        bottomPadding = if (decoration != null) 0.dp else if (hasHistory) Dimens.Space8 else Dimens.Space12,
        verticalArrangement = Arrangement.spacedBy(if (hasHistory || narrow) Dimens.Space12 else Dimens.Space16)) {
        Row(modifier = heroModifier.fillMaxWidth()
            .enotSurface(color = Selected, shadows = EnotShadows.Card)
            .padding(horizontal = if (narrow) Dimens.Space12 else Dimens.Space16,
                vertical = if (narrow) Dimens.Space8 else Dimens.Space16),
            horizontalArrangement = Arrangement.spacedBy(Dimens.Space8),
            verticalAlignment = Alignment.CenterVertically) {
            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(Dimens.Space8)) {
                Text(text = title, style = if (narrow) EnotTypography.Headline else EnotTypography.WelcomeTitle,
                    color = TextPrimary, modifier = Modifier.semantics { heading() })
                if (!narrow) Text(text = supportingText, style = EnotTypography.Body, color = Primary)
                AppButton(text = gradeLabel, onClick = { onChangeGrade?.invoke() }, enabled = onChangeGrade != null,
                    modifier = Modifier.widthIn(min = 111.dp, max = 132.dp), height = Dimens.MinTouchTarget,
                    style = AppButtonStyle.Secondary, outlineColor = Accent, containerColor = Warm,
                    textStyle = EnotTypography.CompactAction,
                    trailingIcon = R.drawable.ic_arrow_right)
            }
            Image(painter = painterResource(R.drawable.raccoon_welcome), contentDescription = null,
                modifier = Modifier.width((if (narrow) 80.dp else 142.dp) /
                    LocalDensity.current.fontScale.coerceAtLeast(1f)).aspectRatio(142f / 130f),
                contentScale = ContentScale.Fit)
        }
        content()
    }
}

@Composable
internal fun SettingsTemplate(
    soundEnabled: Boolean,
    onSoundChanged: (Boolean) -> Unit,
    enabled: Boolean,
    legalLinks: @Composable () -> Unit,
    modifier: Modifier = Modifier,
    content: @Composable ColumnScope.() -> Unit,
) {
    StudyPage(modifier = modifier, balance = true, header = { VariantHeader() },
        topPadding = Dimens.Space12, bottomPadding = Dimens.Space20) {
        Column(modifier = Modifier.fillMaxWidth().padding(bottom = Dimens.Space12),
            verticalArrangement = Arrangement.spacedBy(Dimens.Space12)) {
            Text(text = stringResource(R.string.nav_settings), style = EnotTypography.Headline, color = TextPrimary,
                modifier = Modifier.semantics { heading() })
            val soundState = stringResource(if (soundEnabled) R.string.sound_on else R.string.sound_off)
            Row(modifier = Modifier.fillMaxWidth()
                .enotSurface(color = Surface, border = BorderStroke(width = Dimens.BorderWidth, color = Border),
                    shadows = EnotShadows.Card)
                .toggleable(value = soundEnabled, enabled = enabled, role = Role.Switch, onValueChange = onSoundChanged)
                .semantics { stateDescription = soundState }
                .padding(Dimens.Space16),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(Dimens.Space12)) {
                Image(painter = painterResource(if (soundEnabled) R.drawable.ic_sound_on else R.drawable.ic_sound_off),
                    contentDescription = null, modifier = Modifier.size(36.dp), contentScale = ContentScale.Fit)
                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(Dimens.Space4)) {
                    Text(text = stringResource(R.string.sound), style = EnotTypography.CompactAction, color = TextPrimary)
                    Text(text = soundState, style = EnotTypography.BodySmall, color = TextSecondary)
                }
                Box(modifier = Modifier.size(50.dp, 30.dp).clip(CapsuleShape)
                    .background(color = if (soundEnabled) Primary else TextSecondary).padding(5.dp),
                    contentAlignment = if (soundEnabled) Alignment.CenterEnd else Alignment.CenterStart) {
                    Box(modifier = Modifier.size(Dimens.Space20).background(color = Surface, shape = CapsuleShape))
                }
            }
            content()
        }
        Column(modifier = Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(Dimens.Space8)) {
            Row(modifier = Modifier.fillMaxWidth().heightIn(min = 108.dp)
                .enotSurface(color = Warm, radius = EnotRadius.Button,
                    border = BorderStroke(width = Dimens.BorderWidth, color = Accent), shadows = EnotShadows.Subtle)
                .padding(Dimens.Space16),
                verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(Dimens.Space4)) {
                    Text(text = stringResource(R.string.figma_settings_offline), style = EnotTypography.Title, color = Primary)
                    Text(text = stringResource(R.string.figma_settings_offline_note), style = EnotTypography.Body, color = TextPrimary)
                }
                Image(painter = painterResource(R.drawable.raccoon_levels), contentDescription = null,
                    modifier = Modifier.size(80.dp, 73.dp), contentScale = ContentScale.Fit)
            }
            legalLinks()
        }
    }
}

@Composable
internal fun AboutTemplate(
    title: String,
    description: String,
    subtitle: String,
    close: String,
    onClose: () -> Unit,
    modifier: Modifier = Modifier,
    details: @Composable ColumnScope.() -> Unit,
) {
    DialogPanel(title = title, onDismiss = onClose, modifier = modifier, maxWidth = Dimens.DialogMaxWidth,
        horizontalMargin = Dimens.Space24, footer = {
        AppButton(text = close, onClick = onClose, modifier = Modifier.fillMaxWidth().padding(top = Dimens.Space12), textStyle = EnotTypography.CompactAction)
    }) {
        Text(text = title, style = EnotTypography.SectionTitle, color = TextPrimary,
            textAlign = TextAlign.Center, modifier = Modifier.fillMaxWidth().semantics { heading() })
        AppLogo(modifier = Modifier.align(Alignment.CenterHorizontally).size(120.dp), describe = true)
        Text(text = subtitle, style = EnotTypography.Title, color = TextPrimary,
            textAlign = TextAlign.Center, modifier = Modifier.fillMaxWidth())
        Text(text = description, style = EnotTypography.Body, color = TextSecondary,
            textAlign = TextAlign.Center, modifier = Modifier.fillMaxWidth())
        details()
    }
}
