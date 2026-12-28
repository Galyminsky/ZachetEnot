package com.galyaminsky.zachetenot.ui.components

import androidx.annotation.DrawableRes
import androidx.compose.foundation.Image
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import com.galyaminsky.zachetenot.R

@Composable
fun AppLogo(modifier: Modifier, @DrawableRes artwork: Int = R.drawable.logo_zachetenot) {
    Image(
        painter = painterResource(artwork),
        contentDescription = null,
        modifier = modifier,
        contentScale = ContentScale.Fit,
    )
}