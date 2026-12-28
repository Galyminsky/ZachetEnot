package com.galyaminsky.zachetenot.ui.screens.classselection

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import com.galyaminsky.zachetenot.R
import com.galyaminsky.zachetenot.domain.catalog.AppCatalog
import com.galyaminsky.zachetenot.ui.StudyPage
import com.galyaminsky.zachetenot.ui.components.ClassCard
import com.galyaminsky.zachetenot.ui.components.SelectionState
import com.galyaminsky.zachetenot.ui.components.VariantHeader
import com.galyaminsky.zachetenot.ui.theme.ClassHeadline
import com.galyaminsky.zachetenot.ui.theme.ClassSubtitle
import com.galyaminsky.zachetenot.ui.theme.Dimens
import com.galyaminsky.zachetenot.ui.theme.TextPrimary
import com.galyaminsky.zachetenot.ui.theme.TextSecondary

@Composable
fun ClassSelectionScreen(selectedGrade: Int?, onGradeSelected: (Int) -> Unit, modifier: Modifier = Modifier) {
    StudyPage(modifier = modifier) {
        VariantHeader(label = stringResource(R.string.screen_class_label))
        Text(text = stringResource(R.string.figma_class_title), style = ClassHeadline, color = TextPrimary)
        Text(text = stringResource(R.string.figma_class_subtitle), style = ClassSubtitle, color = TextSecondary)
        AppCatalog.grades.chunked(2).forEach { grades ->
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(Dimens.Space12)) {
                grades.forEach { grade ->
                    ClassCard(
                        grade = grade,
                        state = if (grade == selectedGrade) SelectionState.Selected else SelectionState.Default,
                        illustration = R.drawable.illustration_school,
                        onClick = { onGradeSelected(grade) },
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }
    }
}
