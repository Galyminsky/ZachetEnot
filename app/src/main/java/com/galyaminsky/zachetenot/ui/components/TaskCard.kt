package com.galyaminsky.zachetenot.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.*
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.galyaminsky.zachetenot.R
import com.galyaminsky.zachetenot.ui.theme.*

@Composable
fun TaskCard(
    label: String, text: String, modifier: Modifier = Modifier, material: String = "",
    trainingMaterial: String? = null, compact: Boolean = false,
) {
    Column(modifier = modifier.fillMaxWidth().enotSurface(color = Surface, border = BorderStroke(width = Dimens.BorderWidthSelected, color = Accent), shadows = EnotShadows.Card).padding(horizontal = if (compact) Dimens.Space12 else Dimens.Space16, vertical = Dimens.Space12),
        verticalArrangement = Arrangement.spacedBy(Dimens.Space8)) {
        Text(text = label, style = EnotTypography.CompactAction, color = Primary)
        Text(text = text, style = EnotTypography.TaskBody, color = TextPrimary)
        if (trainingMaterial != null) TrainingMaterial(material = trainingMaterial)
        if (material.isNotBlank()) {
            HorizontalDivider(color = Border)
            Text(text = material, style = EnotTypography.TaskBody, color = TextPrimary)
        }
    }
}

@Composable
internal fun TrainingMaterial(material: String) {
    val glossaryStart = glossaryStart(material)
    val glossary = glossaryStart?.let(material::substring)
    val headingEnd = glossary?.indexOf(". ") ?: -1
    if (glossary == null || headingEnd < 0) {
        TrainingMaterialPanel(material = material)
        return
    }
    val introduction = material.substring(0, requireNotNull(glossaryStart)).trimEnd()
    if (introduction.isNotEmpty()) TrainingMaterialPanel(material = introduction)
    TrainingMaterialPanel(
        material = glossary.substring(headingEnd + 2),
        glossaryHeading = glossary.substring(0, headingEnd + 1),
    )
}

private val glossaryMarker = Regex("Учебный мини[-‑]словарь", RegexOption.IGNORE_CASE)
internal fun glossaryStart(material: String): Int? = glossaryMarker.find(material)?.range?.first

private val glossaryEntryBreak = Regex("(?<=\\.)\\s+(?=\\p{Lu})")

@Composable
private fun TrainingMaterialPanel(material: String, glossaryHeading: String? = null) {
    val rows = if (glossaryHeading == null && '|' in material) {
        material.lineSequence().map { it.split('|') }.toList()
    } else emptyList()
    val columns = rows.firstOrNull()?.size ?: 0
    val isTable = rows.size > 1 && columns > 1 && rows.all { it.size == columns }
    Column(
        modifier = Modifier.fillMaxWidth().enotSurface(color = if (glossaryHeading == null) Selected else Warm, radius = EnotRadius.Input,
            shadows = EnotShadows.Subtle)
            .padding(horizontal = Dimens.Space16, vertical = 10.dp),
        verticalArrangement = Arrangement.spacedBy(Dimens.Space4),
    ) {
        Row(horizontalArrangement = Arrangement.spacedBy(Dimens.Space8), verticalAlignment = Alignment.CenterVertically) {
            Icon(painter = painterResource(if (glossaryHeading == null) R.drawable.ic_lucide_file_text
                else R.drawable.ic_book_open), contentDescription = null,
                tint = if (glossaryHeading == null) Primary else WarmInk, modifier = Modifier.size(Dimens.SmallIcon))
            Text(text = glossaryHeading ?: stringResource(R.string.learning_material), style = EnotTypography.Label,
                color = if (glossaryHeading == null) Primary else WarmInk, modifier = Modifier.semantics { heading() })
        }
        if (glossaryHeading != null) {
            material.split(glossaryEntryBreak).forEachIndexed { index, entry ->
                if (index > 0) HorizontalDivider(color = Border)
                Text(text = entry, style = EnotTypography.TaskBody, color = TextPrimary)
            }
        } else if (isTable) {
            BoxWithConstraints(modifier = Modifier.fillMaxWidth()) {
                val stack = maxWidth / columns < 112.dp * LocalDensity.current.fontScale
                Column(verticalArrangement = Arrangement.spacedBy(Dimens.Space8)) {
                    rows.forEachIndexed { index, cells ->
                        if (stack) {
                            if (index > 0) {
                                if (index > 1) HorizontalDivider(color = ProgressTrack)
                                cells.forEachIndexed { column, cell ->
                                    Text(text = rows.first()[column].trim(), style = EnotTypography.Link, color = Primary)
                                    Text(text = cell.trim(), style = EnotTypography.BodyLarge, color = TextPrimary)
                                }
                            }
                        } else {
                            if (index > 0) HorizontalDivider(color = ProgressTrack)
                            Row(horizontalArrangement = Arrangement.spacedBy(Dimens.Space8)) {
                                cells.forEach { cell ->
                                    Text(text = cell.trim(), style = if (index == 0) EnotTypography.BodyStrong else EnotTypography.Body,
                                        color = TextPrimary, modifier = Modifier.weight(1f))
                                }
                            }
                        }
                    }
                }
            }
        } else {
            Text(text = material, style = EnotTypography.TaskBody, color = TextPrimary)
        }
    }
}
