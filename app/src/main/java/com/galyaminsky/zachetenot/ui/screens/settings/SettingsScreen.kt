package com.galyaminsky.zachetenot.ui.screens.settings

import android.content.pm.PackageManager
import androidx.compose.foundation.layout.fillMaxWidth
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
import com.galyaminsky.zachetenot.ui.components.AppButton
import com.galyaminsky.zachetenot.ui.components.AppButtonStyle
import com.galyaminsky.zachetenot.ui.screens.AboutTemplate
import com.galyaminsky.zachetenot.ui.screens.SettingsTemplate
import com.galyaminsky.zachetenot.ui.theme.EnotTypography
import com.galyaminsky.zachetenot.ui.theme.Success
import com.galyaminsky.zachetenot.ui.theme.TextSecondary

@Composable
fun SettingsScreen(
    gradeLabel: String,
    onGradeClick: () -> Unit,
    onReset: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    resetCompleted: Boolean = false,
) {
    var showAbout by rememberSaveable { mutableStateOf(false) }
    SettingsTemplate(context = gradeLabel, modifier = modifier) {
        AppButton(text = stringResource(R.string.learning_change_grade), onClick = onGradeClick,
            modifier = Modifier.fillMaxWidth(), style = AppButtonStyle.Secondary, enabled = enabled)
        AppButton(text = stringResource(R.string.progress_reset), onClick = onReset,
            modifier = Modifier.fillMaxWidth(), style = AppButtonStyle.Text, enabled = enabled,
            trailingIcon = R.drawable.ic_lucide_trash)
        if (resetCompleted) {
            Text(text = stringResource(R.string.progress_reset_done, gradeLabel), style = EnotTypography.Body,
                color = Success, modifier = Modifier.semantics { liveRegion = LiveRegionMode.Polite })
        }
        AppButton(text = stringResource(R.string.learning_about), onClick = { showAbout = true },
            modifier = Modifier.fillMaxWidth(), style = AppButtonStyle.Secondary, enabled = enabled)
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
            description = stringResource(R.string.learning_about_description),
            close = stringResource(R.string.learning_close), onClose = { showAbout = false }) {
            if (!version.isNullOrBlank()) {
                Text(text = stringResource(R.string.learning_about_version, version),
                    style = EnotTypography.Label, color = TextSecondary)
            }
        }
    }
}
