package com.galyaminsky.zachetenot.ui.components

import androidx.compose.foundation.Image
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import com.galyaminsky.zachetenot.R

@Composable
fun AppLogo(modifier: Modifier, describe: Boolean = false) {
    Image(
        painter = painterResource(R.drawable.logo_zachetenot),
        contentDescription = if (describe) stringResource(R.string.enot_brand_first) + stringResource(R.string.enot_brand_second) else null,
        modifier = modifier,
        contentScale = ContentScale.Fit,
    )
}