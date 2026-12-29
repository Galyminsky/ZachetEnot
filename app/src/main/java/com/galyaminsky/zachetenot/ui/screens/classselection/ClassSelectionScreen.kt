package com.galyaminsky.zachetenot.ui.screens.classselection

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import com.galyaminsky.zachetenot.R
import com.galyaminsky.zachetenot.domain.catalog.AppCatalog
import com.galyaminsky.zachetenot.ui.LocalUiTap
import com.galyaminsky.zachetenot.ui.StudyPage
import com.galyaminsky.zachetenot.ui.components.AppButton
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
    val tap = LocalUiTap.current
    var pendingGrade by rememberSaveable(selectedGrade) { mutableStateOf(selectedGrade) }
    StudyPage(modifier = modifier, balance = true) {
        Column(modifier = Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(Dimens.Space16)) {
            if (onBack == null) VariantHeader() else BackButton(onClick = onBack)
            Column(verticalArrangement = Arrangement.spacedBy(Dimens.Space8)) {
                Text(text = stringResource(if (onBack == null) R.string.grade_welcome else R.string.figma_class_title),
                    style = EnotTypography.ScreenTitle, color = TextPrimary, modifier = Modifier.semantics { heading() })
                Text(text = stringResource(R.string.grade_confirm_hint), style = EnotTypography.TaskBody, color = TextSecondary)
            }
        }
        Column(modifier = Modifier.fillMaxWidth().padding(vertical = Dimens.Space20).selectableGroup(),
            verticalArrangement = Arrangement.spacedBy(Dimens.Space12)) {
            AppCatalog.grades.chunked(2).forEach { grades ->
                Row(modifier = Modifier.fillMaxWidth().height(IntrinsicSize.Min),
                    horizontalArrangement = Arrangement.spacedBy(Dimens.Space12)) {
                    grades.forEach { grade ->
                        ClassCard(
                            grade = grade,
                            state = if (grade == pendingGrade) SelectionState.Selected else SelectionState.Default,
                            onClick = {
                                tap()
                                pendingGrade = grade
                            },
                            modifier = Modifier.weight(1f).fillMaxHeight(),
                        )
                    }
                }
            }
        }
        AppButton(text = stringResource(R.string.continue_label), enabled = pendingGrade != null,
            onClick = { pendingGrade?.let(onGradeSelected) }, modifier = Modifier.fillMaxWidth(),
            trailingIcon = R.drawable.ic_arrow_right)
    }
}
