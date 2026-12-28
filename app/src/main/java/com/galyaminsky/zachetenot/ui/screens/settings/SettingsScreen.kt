package com.galyaminsky.zachetenot.ui.screens.settings

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import com.galyaminsky.zachetenot.R
import com.galyaminsky.zachetenot.ui.StudyPage
import com.galyaminsky.zachetenot.ui.components.AppButton
import com.galyaminsky.zachetenot.ui.components.AppButtonStyle
import com.galyaminsky.zachetenot.ui.components.VariantHeader
import com.galyaminsky.zachetenot.ui.theme.TextPrimary

@Composable
fun SettingsScreen(gradeLabel: String, onGradeClick: () -> Unit, onReset: () -> Unit, modifier: Modifier = Modifier) {
    StudyPage(modifier = modifier) {
        VariantHeader(label = gradeLabel)
        Text(text = stringResource(R.string.nav_settings), style = MaterialTheme.typography.headlineLarge, color = TextPrimary)
        AppButton(
            text = stringResource(R.string.learning_change_grade),
            onClick = onGradeClick,
            modifier = Modifier.fillMaxWidth(),
            style = AppButtonStyle.Secondary
        )
        AppButton(
            text = stringResource(R.string.progress_reset),
            onClick = onReset,
            modifier = Modifier.fillMaxWidth(),
            style = AppButtonStyle.Text
        )
    }
}
