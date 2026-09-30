package com.studynotes.app.theme

import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.ui.unit.dp

val AppEasing = CubicBezierEasing(0.22f, 0.9f, 0.3f, 1f)

object AppMotion {
    const val PRESS_MS = 140
    const val STATE_MS = 260
    const val ENTRANCE_MS = 480
    const val ENTRANCE_STAGGER_MS = 70

    val entranceRise = 14.dp
    val pressTranslate = 3.dp
    val restShadow = 4.dp
    val smallRestShadow = 2.dp
}
