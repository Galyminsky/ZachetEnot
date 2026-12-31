package com.galyaminsky.zachetenot.ui.components

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.*
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.withStyle
import com.galyaminsky.zachetenot.R
import com.galyaminsky.zachetenot.ui.theme.*

// Compact BrandHeader from ZadachEnot. The complete logo and the text column are separate.
@Composable
fun VariantHeader(modifier: Modifier = Modifier, label: String = "") {
    Column(modifier = modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(Dimens.Space4)) {
        Row(modifier = Modifier.fillMaxWidth().heightIn(min = Dimens.BrandDecorMax),
            horizontalArrangement = Arrangement.spacedBy(Dimens.Space8),
            verticalAlignment = Alignment.CenterVertically) {
            Row(modifier = Modifier.weight(1f), horizontalArrangement = Arrangement.spacedBy(Dimens.Space8),
                verticalAlignment = Alignment.CenterVertically) {
                AppLogo(modifier = Modifier.size(Dimens.CompactBrandLogo)
                    .sizeIn(minWidth = Dimens.MinTouchTarget, minHeight = Dimens.MinTouchTarget))
                Column(modifier = Modifier.weight(1f)) {
                    val first = stringResource(R.string.enot_brand_first)
                    val second = stringResource(R.string.enot_brand_second)
                    Text(text = buildAnnotatedString {
                        withStyle(SpanStyle(color = Primary)) { append(first) }
                        withStyle(SpanStyle(color = Secondary)) { append(second) }
                    }, style = EnotTypography.BrandTitle)
                    Text(text = stringResource(R.string.enot_brand_subtitle), style = EnotTypography.BrandSubtitle,
                        color = TextSecondary)
                }
            }
            Image(painter = painterResource(R.drawable.decor_sparkles), contentDescription = null,
                modifier = Modifier.weight(Dimens.BrandDecorMax /
                    (Dimens.BrandDecorMax + Dimens.Space8 + Dimens.BrandTextMinWidth))
                    .heightIn(max = Dimens.BrandDecorMax).aspectRatio(1f))
        }
        if (label.isNotBlank()) InfoChip(text = label)
    }
}
