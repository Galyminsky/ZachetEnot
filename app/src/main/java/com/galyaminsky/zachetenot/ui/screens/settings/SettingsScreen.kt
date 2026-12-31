package com.galyaminsky.zachetenot.ui.screens.settings

import android.content.pm.PackageManager
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import com.galyaminsky.zachetenot.R
import com.galyaminsky.zachetenot.ui.LocalUiTap
import com.galyaminsky.zachetenot.ui.components.TopicCard
import com.galyaminsky.zachetenot.ui.components.enotSurface
import com.galyaminsky.zachetenot.ui.screens.AboutTemplate
import com.galyaminsky.zachetenot.ui.screens.SettingsTemplate
import com.galyaminsky.zachetenot.ui.theme.Dimens
import com.galyaminsky.zachetenot.ui.theme.EnotRadius
import com.galyaminsky.zachetenot.ui.theme.EnotTypography
import com.galyaminsky.zachetenot.ui.theme.Error
import com.galyaminsky.zachetenot.ui.theme.Success
import com.galyaminsky.zachetenot.ui.theme.SuccessContainer
import com.galyaminsky.zachetenot.ui.theme.TextSecondary

@Composable
fun SettingsScreen(
    gradeLabel: String,
    onGradeClick: () -> Unit,
    onReset: () -> Unit,
    soundEnabled: Boolean,
    onSoundChanged: (Boolean) -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    resetCompleted: Boolean = false,
) {
    var showAbout by rememberSaveable { mutableStateOf(false) }
    val tap = LocalUiTap.current
    SettingsTemplate(modifier = modifier, soundEnabled = soundEnabled, onSoundChanged = onSoundChanged,
        enabled = enabled) {
        TopicCard(title = stringResource(R.string.learning_change_grade), description = gradeLabel,
            leadingIcon = R.drawable.ic_lucide_graduation_cap, onClick = onGradeClick, compact = true, settingsRow = true, enabled = enabled)
        TopicCard(title = stringResource(R.string.progress_reset),
            description = stringResource(R.string.figma_settings_reset_note), onClick = onReset,
            leadingIcon = R.drawable.ic_lucide_trash, compact = true, settingsRow = true, accentColor = Error, enabled = enabled)
        if (resetCompleted) {
            Text(text = stringResource(R.string.progress_reset_done, gradeLabel), style = EnotTypography.Link,
                color = Success, modifier = Modifier.fillMaxWidth()
                    .enotSurface(color = SuccessContainer, radius = EnotRadius.Input).padding(Dimens.Space16)
                    .semantics { liveRegion = LiveRegionMode.Polite })
        }
        TopicCard(title = stringResource(R.string.learning_about),
            description = stringResource(R.string.learning_about_subtitle), onClick = {
                tap()
                showAbout = true
            },
            leadingIcon = R.drawable.ic_lucide_info, compact = true, settingsRow = true, enabled = enabled)
    }
    if (showAbout) {
        val context = LocalContext.current
        val version = remember(context) {
            try {
                @Suppress("DEPRECATION")
                context.packageManager.getPackageInfo(context.packageName, 0).versionName
            } catch (_: PackageManager.NameNotFoundException) {
                null
            }
        }
        AboutTemplate(title = stringResource(R.string.learning_about),
            subtitle = stringResource(R.string.learning_about_subtitle),
            description = stringResource(R.string.learning_about_description),
            close = stringResource(R.string.learning_close), onClose = {
                tap()
                showAbout = false
            }) {
            if (!version.isNullOrBlank()) {
                Text(text = stringResource(R.string.learning_about_version, version),
                    style = EnotTypography.BodySmall, color = TextSecondary, modifier = Modifier.fillMaxWidth(),
                    textAlign = androidx.compose.ui.text.style.TextAlign.Center)
            }
        }
    }
}
