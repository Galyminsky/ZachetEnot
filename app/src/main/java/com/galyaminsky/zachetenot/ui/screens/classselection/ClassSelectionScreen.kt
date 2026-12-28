package com.galyaminsky.zachetenot.ui.screens.classselection

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import com.galyaminsky.zachetenot.R
import com.galyaminsky.zachetenot.domain.catalog.AppCatalog
import com.galyaminsky.zachetenot.ui.StudyPage
import com.galyaminsky.zachetenot.ui.components.BackButton
import com.galyaminsky.zachetenot.ui.components.ClassCard
import com.galyaminsky.zachetenot.ui.components.SelectionState
import com.galyaminsky.zachetenot.ui.components.VariantHeader
import com.galyaminsky.zachetenot.ui.theme.Dimens
import com.galyaminsky.zachetenot.ui.theme.EnotTypography
import com.galyaminsky.zachetenot.ui.theme.TextPrimary
import com.galyaminsky.zachetenot.ui.theme.TextSecondary

@Composable
fun ClassSelectionScreen(
    selectedGrade: Int?,
    onGradeSelected: (Int) -> Unit,
    modifier: Modifier = Modifier,
    onBack: (() -> Unit)? = null,
) {
    StudyPage(modifier = modifier) {
        VariantHeader()
        if (onBack != null) BackButton(onClick = onBack)
        Text(text = stringResource(R.string.figma_class_title), style = EnotTypography.ScreenTitle, color = TextPrimary)
        Text(text = stringResource(R.string.figma_class_subtitle), style = EnotTypography.TaskBody, color = TextSecondary)
        Column(modifier = Modifier.fillMaxWidth().selectableGroup(), verticalArrangement = Arrangement.spacedBy(Dimens.Space12)) {
            AppCatalog.grades.chunked(2).forEach { grades ->
                Row(modifier = Modifier.fillMaxWidth().height(IntrinsicSize.Min),
                    horizontalArrangement = Arrangement.spacedBy(Dimens.Space12)) {
                    grades.forEach { grade ->
                        ClassCard(
                            grade = grade,
                            state = if (grade == selectedGrade) SelectionState.Selected else SelectionState.Default,
                            illustration = R.drawable.raccoon_levels,
                            onClick = { onGradeSelected(grade) },
                            modifier = Modifier.weight(1f).fillMaxHeight()
                        )
                    }
                }
            }
        }
    }
}
