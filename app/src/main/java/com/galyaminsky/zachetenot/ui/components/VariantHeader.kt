package com.galyaminsky.zachetenot.ui.components

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.*
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import com.galyaminsky.zachetenot.R
import com.galyaminsky.zachetenot.ui.theme.*

@Composable
internal fun brandName(): AnnotatedString {
    val first = stringResource(R.string.enot_brand_first)
    val second = stringResource(R.string.enot_brand_second)
    return buildAnnotatedString {
        withStyle(SpanStyle(color = Primary)) { append(first) }
        withStyle(SpanStyle(color = Secondary)) { append(second) }
    }
}

@Composable
fun VariantHeader(label: String = "", modifier: Modifier = Modifier, actions: (@Composable () -> Unit)? = null) {
    val showDecor = LocalConfiguration.current.screenWidthDp.dp
        .coerceAtMost(Dimens.ContentMaxWidth) >=
        Dimens.ScreenHorizontalPadding * 2 + Dimens.CompactBrandLogo + Dimens.Space8 * 2 +
        Dimens.BrandTextMinWidth * LocalDensity.current.fontScale + Dimens.MinTouchTarget
    Column(modifier = modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(Dimens.Space4)) {
        Row(
            modifier = Modifier.fillMaxWidth().heightIn(min = Dimens.BrandDecorMax),
            horizontalArrangement = Arrangement.spacedBy(Dimens.Space8),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Row(
                modifier = Modifier.weight(1f),
                horizontalArrangement = Arrangement.spacedBy(Dimens.Space8),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                AppLogo(artwork = R.drawable.raccoon_book_star, modifier = Modifier.size(Dimens.CompactBrandLogo))
                Column(modifier = Modifier.weight(1f)) {
                    Text(text = brandName(), style = EnotTypography.BrandTitle)
                    Text(
                        text = stringResource(R.string.enot_brand_subtitle),
                        style = EnotTypography.BrandSubtitle,
                        color = TextSecondary,
                    )
                }
            }
            if (actions == null && showDecor) {
                Image(
                    painter = painterResource(R.drawable.decor_sparkles),
                    contentDescription = null,
                    modifier = Modifier
                        .weight(Dimens.BrandDecorMax / (Dimens.BrandDecorMax + Dimens.Space8 + Dimens.BrandTextMinWidth))
                        .heightIn(max = Dimens.BrandDecorMax).aspectRatio(1f),
                )
            } else {
                actions?.invoke()
            }
        }
        if (label.isNotBlank()) InfoChip(text = label)
    }
}