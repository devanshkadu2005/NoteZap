package com.notezap.app.ui.note

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.gestures.detectTransformGestures
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.withTransform
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.TextMeasurer
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.TextUnit
import com.notezap.app.data.Element
import com.notezap.app.data.Ruling
import com.notezap.app.page.PageGeometry
import com.notezap.app.page.diagramKind
import com.notezap.app.page.estimatedTextHeight
import com.notezap.app.page.parseCurveDiagram
import com.notezap.app.page.squigglePath
import com.notezap.app.theme.AppColors
import com.notezap.app.theme.AppMotion
import com.notezap.app.theme.appFontFamilies

private fun penColor(pen: String?): Color =
    when (pen) {
        "blue" -> AppColors.penBlue
        "red" -> AppColors.penRed
        "green" -> AppColors.penGreen
        else -> AppColors.ink1
    }

private fun markerColor(marker: String?): Color? =
    when (marker) {
        "yellow" -> AppColors.marker
        "sage" -> AppColors.sage.copy(alpha = 0.5f)
        else -> null
    }

/** Font size in page units, so text keeps its size relative to the ruled lines on every screen. */
private fun DrawScope.sp(
    units: Float,
    unitScale: Float,
): TextUnit = (units * unitScale).toSp()

/**
 * Per-type content height, in page units. Mirrors [com.notezap.app.page.LayoutEngine]'s own
 * size table (kept as a separate table on purpose: layout must stay
 * pure/testable) but shares [estimatedTextHeight] for wrapping text so the
 * two never disagree on how tall a long bullet/caption actually is.
 */
private fun renderHeight(element: Element): Float =
    when (element.type) {
        "heading" -> 64f
        "formula" -> 64f
        "checkbox" -> 40f
        "sticky" -> 140f
        "diagram" -> 280f
        "image" -> 240f
        else -> estimatedTextHeight(element.text)
    }

@Composable
fun PageCanvas(
    elements: List<Element>,
    ruling: Ruling,
    modifier: Modifier = Modifier,
) {
    val fonts = appFontFamilies()
    val textMeasurer = rememberTextMeasurer()
    var scale by remember { mutableFloatStateOf(1f) }
    var offset by remember { mutableStateOf(Offset.Zero) }
    val lineAlpha by animateFloatAsState(
        targetValue = if (ruling == Ruling.LINED) 1f else 0f,
        animationSpec = tween(AppMotion.ENTRANCE_MS),
        label = "lineAlpha",
    )

    val contentBottom = (elements.maxOfOrNull { it.y + renderHeight(it) } ?: 0f) + PageGeometry.MARGIN

    Canvas(
        modifier =
            modifier
                .fillMaxSize()
                .clipToBounds()
                .pointerInput(Unit) {
                    detectTransformGestures { _, pan, zoom, _ ->
                        scale = (scale * zoom).coerceIn(1f, 6f)
                        offset += pan
                    }
                },
    ) {
        val unitScale = size.width / PageGeometry.PAGE_WIDTH
        val pageHeightPx = maxOf(contentBottom * unitScale, size.height)

        withTransform({
            translate(offset.x, offset.y)
            scale(scale, scale, pivot = Offset(size.width / 2f, size.height / 2f))
        }) {
            drawRect(AppColors.paper0, size = Size(size.width, pageHeightPx))

            if (lineAlpha > 0f) {
                var lineY = PageGeometry.LINE_PITCH * unitScale
                val lineColor = Color(0.227f, 0.220f, 0.184f, 0.16f * lineAlpha)
                while (lineY < pageHeightPx) {
                    drawLine(lineColor, Offset(0f, lineY), Offset(size.width, lineY), strokeWidth = 1.5f)
                    lineY += PageGeometry.LINE_PITCH * unitScale
                }
            }

            elements.forEach { element ->
                drawElement(element, unitScale, textMeasurer, fonts.handwriting, fonts.mono)
            }
        }
    }
}

private fun DrawScope.drawElement(
    element: Element,
    unitScale: Float,
    textMeasurer: TextMeasurer,
    handFont: FontFamily,
    monoFont: FontFamily,
) {
    val topLeft = Offset(element.x * unitScale, element.y * unitScale)
    val widthPx = element.w * unitScale

    withTransform({
        rotate(element.rotation, pivot = Offset(topLeft.x + widthPx / 2f, topLeft.y))
    }) {
        when (element.type) {
            "heading" -> {
                drawHandText(
                    textMeasurer,
                    element.text.orEmpty(),
                    topLeft,
                    widthPx,
                    sp(40f, unitScale),
                    penColor(element.pen),
                    handFont,
                    FontWeight.Bold,
                )
                val underlineWidth = (widthPx * 0.5f).coerceAtMost(200f * unitScale)
                drawPath(
                    squigglePath(
                        Offset(topLeft.x + 4f * unitScale, topLeft.y + 44f * unitScale),
                        underlineWidth,
                        element.id,
                        amplitude = 3f * unitScale,
                        waveLength = 12f * unitScale,
                    ),
                    penColor(element.pen),
                    style = Stroke(width = 2.5f * unitScale, cap = StrokeCap.Round),
                )
            }
            "formula" -> {
                markerColor(element.marker)?.let {
                    drawRect(it, topLeft = topLeft, size = Size(widthPx, renderHeight(element) * unitScale * 0.7f))
                }
                drawHandText(
                    textMeasurer,
                    element.latex.orEmpty(),
                    Offset(topLeft.x + 8f * unitScale, topLeft.y),
                    widthPx,
                    sp(28f, unitScale),
                    AppColors.ink0,
                    handFont,
                    FontWeight.Medium,
                )
            }
            "checkbox" -> drawCheckbox(element, topLeft, widthPx, unitScale, handFont, textMeasurer)
            "bullet" ->
                drawHandText(
                    textMeasurer,
                    "– ${element.text.orEmpty()}",
                    topLeft,
                    widthPx,
                    sp(24f, unitScale),
                    penColor(element.pen),
                    handFont,
                    FontWeight.Medium,
                    highlight = markerColor(element.marker),
                )
            "sticky" -> drawSticky(element, topLeft, widthPx, unitScale, handFont, textMeasurer)
            "diagram" -> drawDiagram(element, topLeft, widthPx, unitScale, handFont, monoFont, textMeasurer)
            "image" -> drawImagePlaceholder(topLeft, widthPx, unitScale, monoFont, textMeasurer)
            else ->
                drawHandText(
                    textMeasurer,
                    element.text.orEmpty(),
                    topLeft,
                    widthPx,
                    sp(24f, unitScale),
                    penColor(element.pen),
                    handFont,
                    FontWeight.Medium,
                    highlight = markerColor(element.marker),
                )
        }

        if (element.flagged) {
            drawFlagBadge(Offset(topLeft.x + widthPx - 26f * unitScale, topLeft.y), unitScale, monoFont, textMeasurer)
        }
        if (element.added) {
            drawAddedBadge(Offset(topLeft.x, topLeft.y - 20f * unitScale), unitScale, monoFont, textMeasurer)
        }
    }
}

private fun DrawScope.drawHandText(
    textMeasurer: TextMeasurer,
    text: String,
    topLeft: Offset,
    widthPx: Float,
    fontSize: TextUnit,
    color: Color,
    fontFamily: FontFamily,
    weight: FontWeight,
    highlight: Color? = null,
) {
    if (text.isEmpty()) return
    val style =
        TextStyle(
            color = color,
            fontFamily = fontFamily,
            fontWeight = weight,
            fontSize = fontSize,
            textAlign = TextAlign.Start,
        )
    val layout =
        textMeasurer.measure(
            text,
            style,
            constraints = Constraints(maxWidth = widthPx.toInt().coerceAtLeast(1)),
        )
    if (highlight != null) {
        drawRect(
            highlight,
            topLeft = Offset(topLeft.x - 2f, topLeft.y + layout.size.height * 0.15f),
            size = Size(layout.size.width.toFloat() + 4f, layout.size.height * 0.75f),
        )
    }
    drawText(layout, topLeft = topLeft)
}

private fun DrawScope.drawCheckbox(
    element: Element,
    topLeft: Offset,
    widthPx: Float,
    unitScale: Float,
    fontFamily: FontFamily,
    textMeasurer: TextMeasurer,
) {
    val boxSize = 20f * unitScale
    val boxTop = Offset(topLeft.x, topLeft.y + 4f * unitScale)
    drawRect(AppColors.ink0, topLeft = boxTop, size = Size(boxSize, boxSize), style = Stroke(2f))
    drawHandText(
        textMeasurer,
        element.text.orEmpty(),
        Offset(topLeft.x + boxSize + 10f * unitScale, topLeft.y),
        widthPx - boxSize - 10f * unitScale,
        sp(24f, unitScale),
        penColor(element.pen),
        fontFamily,
        FontWeight.Medium,
    )
}

private fun DrawScope.drawSticky(
    element: Element,
    topLeft: Offset,
    widthPx: Float,
    unitScale: Float,
    fontFamily: FontFamily,
    textMeasurer: TextMeasurer,
) {
    val heightPx = renderHeight(element) * unitScale
    val shadowColor = Color(0x472B2A25)
    drawRect(
        shadowColor,
        topLeft = Offset(topLeft.x + 3f * unitScale, topLeft.y + 4f * unitScale),
        size = Size(widthPx, heightPx),
    )
    drawRect(AppColors.butter, topLeft = topLeft, size = Size(widthPx, heightPx))
    drawHandText(
        textMeasurer,
        element.text.orEmpty(),
        Offset(topLeft.x + 10f * unitScale, topLeft.y + 10f * unitScale),
        widthPx - 20f * unitScale,
        sp(22f, unitScale),
        AppColors.ink0,
        fontFamily,
        FontWeight.Medium,
    )
}

private fun DrawScope.drawDiagram(
    element: Element,
    topLeft: Offset,
    widthPx: Float,
    unitScale: Float,
    handFont: FontFamily,
    monoFont: FontFamily,
    textMeasurer: TextMeasurer,
) {
    val heightPx = renderHeight(element) * unitScale
    val diagramJson = element.diagram
    val curve = diagramJson?.let { parseCurveDiagram(it) }

    drawRect(AppColors.ink0, topLeft = topLeft, size = Size(widthPx, heightPx), style = Stroke(2f))

    if (curve != null && curve.points.size >= 2) {
        val toPx = {
                pt: List<Float> ->
            Offset(topLeft.x + pt[0] / 100f * widthPx, topLeft.y + pt[1] / 100f * heightPx)
        }
        val path = Path()
        val first = toPx(curve.points.first())
        path.moveTo(first.x, first.y)
        curve.points.drop(1).forEach { path.lineTo(toPx(it).x, toPx(it).y) }
        drawPath(path, AppColors.penBlue, style = Stroke(width = 2.5f * unitScale, cap = StrokeCap.Round))

        curve.markers.forEach { marker -> drawCircle(AppColors.penRed, radius = 4f * unitScale, center = toPx(marker)) }

        curve.labels.forEach { label ->
            val color = if (label.color == "green") AppColors.penGreen else AppColors.ink2
            val style =
                TextStyle(
                    color = color,
                    fontFamily = handFont,
                    fontSize = sp(18f, unitScale),
                    textAlign = TextAlign.Center,
                )
            val layout = textMeasurer.measure(AnnotatedString(label.text), style)
            val pos = toPx(listOf(label.x, label.y))
            drawText(layout, topLeft = Offset(pos.x - layout.size.width / 2f, pos.y))
        }
    } else {
        val kind = diagramJson?.let { diagramKind(it) } ?: "diagram"
        val style =
            TextStyle(
                color = AppColors.ink2,
                fontFamily = monoFont,
                fontSize = sp(20f, unitScale),
                textAlign = TextAlign.Center,
            )
        val layout = textMeasurer.measure(AnnotatedString(kind.uppercase()), style)
        drawText(
            layout,
            topLeft =
                Offset(
                    topLeft.x + widthPx / 2f - layout.size.width / 2f,
                    topLeft.y + heightPx / 2f - layout.size.height / 2f,
                ),
        )
    }
}

private fun DrawScope.drawImagePlaceholder(
    topLeft: Offset,
    widthPx: Float,
    unitScale: Float,
    monoFont: FontFamily,
    textMeasurer: TextMeasurer,
) {
    val heightPx = 240f * unitScale
    drawRect(AppColors.paper3, topLeft = topLeft, size = Size(widthPx, heightPx))
    drawRect(AppColors.ink0, topLeft = topLeft, size = Size(widthPx, heightPx), style = Stroke(2f))
    val style =
        TextStyle(
            color = AppColors.ink2,
            fontFamily = monoFont,
            fontSize = sp(18f, unitScale),
            textAlign = TextAlign.Center,
        )
    val layout = textMeasurer.measure(AnnotatedString("IMAGE"), style)
    drawText(
        layout,
        topLeft =
            Offset(
                topLeft.x + widthPx / 2f - layout.size.width / 2f,
                topLeft.y + heightPx / 2f - layout.size.height / 2f,
            ),
    )
}

private fun DrawScope.drawFlagBadge(
    topLeft: Offset,
    unitScale: Float,
    monoFont: FontFamily,
    textMeasurer: TextMeasurer,
) {
    val style =
        TextStyle(
            color = AppColors.paper0,
            fontFamily = monoFont,
            fontWeight = FontWeight.Bold,
            fontSize = sp(18f, unitScale),
        )
    val layout = textMeasurer.measure(AnnotatedString("?"), style)
    val size = 20f * unitScale
    drawCircle(AppColors.penRed, radius = size / 2f, center = Offset(topLeft.x + size / 2f, topLeft.y + size / 2f))
    drawText(
        layout,
        topLeft =
            Offset(
                topLeft.x + size / 2f - layout.size.width / 2f,
                topLeft.y + size / 2f - layout.size.height / 2f,
            ),
    )
}

private fun DrawScope.drawAddedBadge(
    topLeft: Offset,
    unitScale: Float,
    monoFont: FontFamily,
    textMeasurer: TextMeasurer,
) {
    val style = TextStyle(color = AppColors.ink2, fontFamily = monoFont, fontSize = sp(14f, unitScale))
    val layout = textMeasurer.measure(AnnotatedString("AI added"), style)
    drawText(layout, topLeft = topLeft)
}
