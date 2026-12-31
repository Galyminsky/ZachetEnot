package com.galyaminsky.zachetenot.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import kotlin.math.roundToInt
import androidx.compose.ui.semantics.ProgressBarRangeInfo
import androidx.compose.ui.semantics.progressBarRangeInfo
import androidx.compose.ui.semantics.semantics
import com.galyaminsky.zachetenot.ui.theme.CapsuleShape
import com.galyaminsky.zachetenot.ui.theme.Dimens
import com.galyaminsky.zachetenot.ui.theme.Primary
import com.galyaminsky.zachetenot.ui.theme.ProgressTrack
import com.galyaminsky.zachetenot.ui.theme.Success

@Composable
fun StepProgressBar(
    progress: Float,
    modifier: Modifier = Modifier,
    trackColor: Color = ProgressTrack,
    fillColor: Color? = null,
    steps: Int? = null,
) {
    val clampedProgress = progress.coerceIn(0f, 1f)
    val resolvedFillColor = fillColor ?: if (progress >= 1f) Success else Primary

    if (steps != null && steps > 0) {
        val completed = (clampedProgress * steps).roundToInt()
        Row(modifier = modifier.height(8.dp).semantics {
            progressBarRangeInfo = ProgressBarRangeInfo(clampedProgress, 0f..1f)
        }, horizontalArrangement = Arrangement.spacedBy(Dimens.Space4)) {
            repeat(steps) { index ->
                Box(modifier = Modifier.weight(1f).fillMaxHeight().background(
                    color = if (index < completed) resolvedFillColor else trackColor, shape = CapsuleShape))
            }
        }
        return
    }

    Box(
        modifier = modifier
            .height(Dimens.ProgressHeight)
            .clip(CapsuleShape)
            .background(color = trackColor)
            .semantics {
                progressBarRangeInfo = ProgressBarRangeInfo(clampedProgress, 0f..1f)
            }
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth(clampedProgress)
                .fillMaxHeight()
                .background(color = resolvedFillColor, shape = CapsuleShape)
        )
    }
}
