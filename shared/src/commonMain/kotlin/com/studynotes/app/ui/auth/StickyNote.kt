package com.studynotes.app.ui.auth

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

/** A tilted, hard-shadowed sticky note — decoration on the Log in screen. */
@Composable
fun StickyNote(
    color: Color,
    rotationDegrees: Float,
    offsetX: Dp,
    offsetY: Dp,
    width: Dp,
    height: Dp,
    content: @Composable () -> Unit,
) {
    val shadowColor = Color(0x472B2A25)
    Box(
        modifier =
            Modifier
                .offset(offsetX, offsetY)
                .size(width, height)
                .rotate(rotationDegrees)
                .drawBehind {
                    drawRect(color = shadowColor, topLeft = Offset(3.dp.toPx(), 4.dp.toPx()), size = this.size)
                }
                .background(color)
                .padding(horizontal = 14.dp, vertical = 12.dp),
    ) {
        content()
    }
}

fun stickyNoteLine(
    heading: String,
    headingColor: Color,
    body: String,
    tail: String = "",
    tailColor: Color = Color.Unspecified,
) = buildAnnotatedString {
    withStyle(SpanStyle(color = headingColor, fontWeight = FontWeight.Bold)) { append(heading) }
    append("\n")
    append(body)
    if (tail.isNotEmpty()) {
        append("\n")
        withStyle(SpanStyle(color = tailColor)) { append(tail) }
    }
}
