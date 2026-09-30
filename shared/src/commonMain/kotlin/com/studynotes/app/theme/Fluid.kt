package com.studynotes.app.theme

import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.sp

/**
 * CSS `clamp()` has no Compose equivalent, so fluid values interpolate linearly
 * between [min] and [max] across a 320dp-768dp container width, clamped outside
 * that range — matching the design reference's `--s*`/`--sp*`/margin/gutter tokens.
 */
private const val FLUID_MIN_WIDTH = 320f
private const val FLUID_MAX_WIDTH = 768f

private fun progress(containerWidth: Dp): Float =
    ((containerWidth.value - FLUID_MIN_WIDTH) / (FLUID_MAX_WIDTH - FLUID_MIN_WIDTH)).coerceIn(0f, 1f)

data class FluidDp(val min: Dp, val max: Dp) {
    fun at(containerWidth: Dp): Dp = min + (max - min) * progress(containerWidth)
}

data class FluidSp(val min: TextUnit, val max: TextUnit) {
    fun at(containerWidth: Dp): TextUnit {
        val t = progress(containerWidth)
        return (min.value + (max.value - min.value) * t).sp
    }
}
