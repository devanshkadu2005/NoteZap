package com.notezap.app.page

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Path
import kotlin.math.PI
import kotlin.math.sin

/**
 * A slightly wobbly squiggle underline (rough.js-style hand-drawn look, §9), built
 * from a sine wave with a deterministic phase/amplitude per [seedKey] so it looks
 * hand-drawn but never redraws differently.
 */
fun squigglePath(
    start: Offset,
    width: Float,
    seedKey: String,
    amplitude: Float = 3f,
    waveLength: Float = 12f,
): Path {
    val phase = seededFloat("$seedKey:phase") * 2f * PI.toFloat()
    val ampJitter = amplitude * (0.7f + seededFloat("$seedKey:amp") * 0.6f)
    val path = Path()
    val steps = (width / 2f).toInt().coerceAtLeast(2)
    path.moveTo(start.x, start.y)
    for (i in 1..steps) {
        val x = start.x + width * (i / steps.toFloat())
        val y = start.y + sin((x / waveLength) + phase) * ampJitter
        path.lineTo(x, y)
    }
    return path
}
