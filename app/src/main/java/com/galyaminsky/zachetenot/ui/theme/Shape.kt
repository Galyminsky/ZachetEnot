package com.galyaminsky.zachetenot.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Shapes

val AppShapes = Shapes(
    extraSmall = RoundedCornerShape(EnotRadius.Small),
    small = RoundedCornerShape(EnotRadius.Button),
    medium = RoundedCornerShape(EnotRadius.Input),
    large = RoundedCornerShape(EnotRadius.Card),
    extraLarge = RoundedCornerShape(EnotRadius.Card),
)

val CapsuleShape = RoundedCornerShape(percent = 50)