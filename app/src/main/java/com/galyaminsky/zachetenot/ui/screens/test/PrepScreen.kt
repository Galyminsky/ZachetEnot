package com.galyaminsky.zachetenot.ui.screens.test

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import com.galyaminsky.zachetenot.R
import com.galyaminsky.zachetenot.ui.StudyPage
import com.galyaminsky.zachetenot.ui.components.AppButton
import com.galyaminsky.zachetenot.ui.components.BackButton
import com.galyaminsky.zachetenot.ui.components.VariantHeader
import com.galyaminsky.zachetenot.ui.theme.Dimens
import com.galyaminsky.zachetenot.ui.theme.HeroShape22
import com.galyaminsky.zachetenot.ui.theme.Selected
import com.galyaminsky.zachetenot.ui.theme.TextPrimary
import com.galyaminsky.zachetenot.ui.theme.TextSecondary

@Composable
fun PrepScreen(title: String, gradeLabel: String, count: Int, onBack: () -> Unit, onStart: () -> Unit, modifier: Modifier = Modifier) {
    StudyPage(modifier = modifier) {
        VariantHeader(label = gradeLabel)
        BackButton(onClick = onBack)
        Text(text = stringResource(R.string.learning_preparation), style = MaterialTheme.typography.headlineLarge, color = TextPrimary)
        Row(
            modifier = Modifier.fillMaxWidth().background(color = Selected, shape = HeroShape22).padding(Dimens.Space16),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(Dimens.Space8)) {
                Text(text = title, style = MaterialTheme.typography.headlineMedium, color = TextPrimary)
                Text(text = stringResource(R.string.learning_question_count, count), style = MaterialTheme.typography.bodyLarge, color = TextSecondary)
            }
            Image(painter = painterResource(R.drawable.figma_rocket), contentDescription = null,
                modifier = Modifier.size(width = Dimens.HeroIllustrationWidth, height = Dimens.HeroIllustrationHeight))
        }
        AppButton(text = stringResource(R.string.learning_start), onClick = onStart, modifier = Modifier.fillMaxWidth())
    }
}
