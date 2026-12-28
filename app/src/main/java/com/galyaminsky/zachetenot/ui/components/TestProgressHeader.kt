package com.galyaminsky.zachetenot.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import com.galyaminsky.zachetenot.R
import com.galyaminsky.zachetenot.ui.theme.Dimens
import com.galyaminsky.zachetenot.ui.theme.EnotTypography
import com.galyaminsky.zachetenot.ui.theme.Primary
import com.galyaminsky.zachetenot.ui.theme.Secondary
import com.galyaminsky.zachetenot.ui.theme.TextPrimary

@Composable
fun TestProgressHeader(title: String, questionNumber: Int, total: Int, answered: Int, modifier: Modifier = Modifier) {
    Column(modifier = modifier.fillMaxWidth()) {
        Text(text = title, style = MaterialTheme.typography.titleLarge, color = TextPrimary)
        Spacer(modifier = Modifier.height(Dimens.Space8))
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
            Text(text = stringResource(R.string.question_n_of, questionNumber, total), style = EnotTypography.Supporting, color = TextPrimary)
            Text(text = stringResource(R.string.answered_n_of, answered, total), style = EnotTypography.Supporting, color = Secondary)
        }
        Spacer(modifier = Modifier.height(Dimens.Space8))
        StepProgressBar(progress = answered.toFloat() / total, fillColor = Primary)
    }
}
