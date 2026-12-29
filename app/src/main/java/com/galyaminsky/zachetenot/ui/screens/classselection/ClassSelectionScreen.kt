package com.galyaminsky.zachetenot.ui.screens.classselection

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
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
    BoxWithConstraints(modifier = modifier.fillMaxSize()) {
        StudyPage(
            minContentHeight = maxHeight,
            verticalArrangement = Arrangement.spacedBy(Dimens.Space16, Alignment.CenterVertically),
        ) {
            if (onBack == null) VariantHeader() else BackButton(onClick = onBack)
            Column(modifier = Modifier.fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(Dimens.Space4)) {
                Text(text = stringResource(R.string.figma_class_title), textAlign = TextAlign.Center, style = EnotTypography.ScreenTitle, color = TextPrimary,
                    modifier = Modifier.semantics { heading() })
                Text(text = stringResource(R.string.figma_class_subtitle), textAlign = TextAlign.Center, style = EnotTypography.Body, color = TextSecondary)
            }
            Column(modifier = Modifier.fillMaxWidth().selectableGroup(), verticalArrangement = Arrangement.spacedBy(Dimens.Space12)) {
                AppCatalog.grades.chunked(2).forEach { grades ->
                    Row(modifier = Modifier.fillMaxWidth().height(IntrinsicSize.Min),
                        horizontalArrangement = Arrangement.spacedBy(Dimens.Space12)) {
                        grades.forEach { grade ->
                            ClassCard(
                                grade = grade,
                                state = if (grade == selectedGrade) SelectionState.Selected else SelectionState.Default,
                                onClick = { onGradeSelected(grade) },
                                modifier = Modifier.weight(1f).fillMaxHeight(),
                            )
                        }
                    }
                }
            }
        }
    }
}
