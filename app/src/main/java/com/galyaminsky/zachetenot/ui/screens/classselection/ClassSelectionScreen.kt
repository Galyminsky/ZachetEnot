package com.galyaminsky.zachetenot.ui.screens.classselection

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.galyaminsky.zachetenot.R
import com.galyaminsky.zachetenot.domain.catalog.AppCatalog
import com.galyaminsky.zachetenot.ui.LocalUiTap
import com.galyaminsky.zachetenot.ui.StudyPage
import com.galyaminsky.zachetenot.ui.screenGutter
import com.galyaminsky.zachetenot.ui.components.*
import com.galyaminsky.zachetenot.ui.theme.*

@Composable
fun ClassSelectionScreen(
    selectedGrade: Int?,
    onGradeSelected: (Int) -> Unit,
    modifier: Modifier = Modifier,
    onBack: (() -> Unit)? = null,
    saving: Boolean = false,
) {
    val tap = LocalUiTap.current
    val narrow = screenGutter() == Dimens.Space16
    var pendingGrade by rememberSaveable(selectedGrade) { mutableStateOf(selectedGrade) }
    StudyPage(modifier = modifier,
        topPadding = if (narrow) Dimens.Space8 else Dimens.Space12,
        bottomPadding = Dimens.Space12,
        verticalArrangement = Arrangement.spacedBy(if (narrow) Dimens.Space12 else Dimens.Space16),
        header = { if (onBack == null) VariantHeader() else BackButton(onClick = onBack,
            context = stringResource(R.string.learning_classes)) },
        footer = {
            AppButton(text = stringResource(if (saving) R.string.learning_saving_class else R.string.continue_label),
                enabled = pendingGrade != null, loading = saving, onClick = { pendingGrade?.let(onGradeSelected) },
                modifier = Modifier.fillMaxWidth().padding(top = if (narrow) 0.dp else Dimens.Space8),
                textStyle = if (narrow) EnotTypography.ActionLabel else EnotTypography.CompactAction)
        },
        decoration = {
            if (maxHeight >= Dimens.Space24) Text(text = stringResource(R.string.variant_home_subtitle),
                style = EnotTypography.Body, color = Primary, textAlign = TextAlign.Center)
        },
    ) {
        Column(modifier = Modifier.fillMaxWidth().padding(vertical = if (narrow) Dimens.Space8 else Dimens.Space12),
            verticalArrangement = Arrangement.spacedBy(Dimens.Space8)) {
            Box(modifier = Modifier.size(40.dp, Dimens.Space4).clip(CapsuleShape).background(color = Accent))
            Text(text = stringResource(if (onBack == null) R.string.learning_class_question else R.string.figma_class_title),
                style = if (narrow) EnotTypography.SectionTitle else EnotTypography.ScreenTitle,
                color = TextPrimary, modifier = Modifier.semantics { heading() })
            Text(text = if (onBack != null && selectedGrade != null) {
                stringResource(R.string.learning_current_class, selectedGrade)
            } else stringResource(R.string.learning_class_hint),
                style = if (narrow) EnotTypography.Body else EnotTypography.Instruction, color = Primary)
            if (onBack == null && selectedGrade != null) Text(text = stringResource(R.string.learning_class_saved),
                style = EnotTypography.Label, color = Primary)
        }
        Column(modifier = Modifier.fillMaxWidth().selectableGroup(),
            verticalArrangement = Arrangement.spacedBy(if (narrow) Dimens.Space8 else Dimens.Space12)) {
            AppCatalog.grades.chunked(2).forEach { grades ->
                Row(modifier = Modifier.fillMaxWidth().height(IntrinsicSize.Min),
                    horizontalArrangement = Arrangement.spacedBy(if (narrow) Dimens.Space8 else Dimens.Space12)) {
                    grades.forEach { grade ->
                        ClassCard(grade = grade, state = if (grade == pendingGrade) SelectionState.Selected else SelectionState.Default,
                            onClick = {
                                if (!saving) {
                                    tap()
                                    pendingGrade = grade
                                }
                            }, modifier = Modifier.weight(1f).fillMaxHeight(), narrow = narrow)
                    }
                }
            }
        }
    }
}
