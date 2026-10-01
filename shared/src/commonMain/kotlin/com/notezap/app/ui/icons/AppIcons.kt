package com.notezap.app.ui.icons

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.PathParser
import androidx.compose.ui.unit.dp

/**
 * Icons reused verbatim from the design reference's inline SVG `d` paths
 * (stroke, no fill — Icon()'s `tint` recolors them, so the baked stroke
 * color here is irrelevant), so shapes match exactly rather than being
 * hand-approximated.
 */
private fun circleD(
    cx: Float,
    cy: Float,
    r: Float,
): String = "M${cx - r},$cy a$r,$r 0 1,0 ${r * 2},0 a$r,$r 0 1,0 -${r * 2},0"

private fun ellipseD(
    cx: Float,
    cy: Float,
    rx: Float,
    ry: Float,
): String = "M${cx - rx},$cy a$rx,$ry 0 1,0 ${rx * 2},0 a$rx,$ry 0 1,0 -${rx * 2},0"

private fun strokeIcon(
    name: String,
    paths: List<String>,
    viewport: Float = 24f,
    strokeWidth: Float = 2f,
): ImageVector {
    val builder =
        ImageVector.Builder(
            name = name,
            defaultWidth = viewport.dp,
            defaultHeight = viewport.dp,
            viewportWidth = viewport,
            viewportHeight = viewport,
        )
    paths.forEach { d ->
        builder.addPath(
            pathData = PathParser().parsePathString(d).toNodes(),
            stroke = SolidColor(Color.Black),
            strokeLineWidth = strokeWidth,
            strokeLineCap = StrokeCap.Round,
            strokeLineJoin = StrokeJoin.Round,
        )
    }
    return builder.build()
}

private fun fillIcon(
    name: String,
    paths: List<String>,
    viewport: Float = 24f,
): ImageVector {
    val builder =
        ImageVector.Builder(
            name = name,
            defaultWidth = viewport.dp,
            defaultHeight = viewport.dp,
            viewportWidth = viewport,
            viewportHeight = viewport,
        )
    paths.forEach { d ->
        builder.addPath(pathData = PathParser().parsePathString(d).toNodes(), fill = SolidColor(Color.Black))
    }
    return builder.build()
}

object AppIcons {
    val Eye =
        strokeIcon(
            "eye",
            listOf("M2 12s3.6-7 10-7 10 7 10 7-3.6 7-10 7S2 12 2 12Z", circleD(12f, 12f, 3f)),
        )
    val Settings =
        strokeIcon(
            "settings",
            listOf("M21 4h-7M10 4H3M21 12h-9M8 12H3M21 20h-5M12 20H3M14 2v4M8 10v4M16 18v4"),
        )
    val NewSubject =
        strokeIcon(
            "new_subject",
            listOf(
                "M4 20h16a2 2 0 0 0 2-2V8a2 2 0 0 0-2-2h-7.93a2 2 0 0 1-1.66-.9l-.82-1.2A2 2 0 0 0 " +
                    "7.93 3H4a2 2 0 0 0-2 2v13c0 1.1.9 2 2 2ZM12 10v6M9 13h6",
            ),
        )
    val Search =
        strokeIcon(
            "search",
            listOf(circleD(11f, 11f, 7f), "M21 21l-4.35-4.35"),
        )
    val QuickNote =
        strokeIcon(
            "quick_note",
            listOf("M12 20h9M16.5 3.5a2.12 2.12 0 0 1 3 3L7 19l-4 1 1-4Z"),
        )
    val Plus = strokeIcon("plus", listOf("M12 5v14M5 12h14"), strokeWidth = 2.5f)
    val Back = strokeIcon("back", listOf("M19 12H5M11 6l-6 6 6 6"))
    val ChevronRight = strokeIcon("chevron_right", listOf("M9 6l6 6-6 6"))
    val MoreHorizontal =
        fillIcon("more_horizontal", listOf(circleD(5f, 12f, 1.8f), circleD(12f, 12f, 1.8f), circleD(19f, 12f, 1.8f)))
    val Sparkle =
        strokeIcon(
            "sparkle",
            listOf(
                "M12 3l1.9 5.1L19 10l-5.1 1.9L12 17l-1.9-5.1L5 10l5.1-1.9z" +
                    "M19 16l.8 2.2L22 19l-2.2.8L19 22l-.8-2.2L16 19l2.2-.8z",
            ),
        )

    val SubjectUnsorted =
        strokeIcon(
            "subject_unsorted",
            listOf(
                "M4 20h16a2 2 0 0 0 2-2V8a2 2 0 0 0-2-2h-7.93a2 2 0 0 1-1.66-.9l-.82-1.2A2 2 0 0 0 " +
                    "7.93 3H4a2 2 0 0 0-2 2v13c0 1.1.9 2 2 2Z",
            ),
        )
    val SubjectMl =
        strokeIcon(
            "subject_ml",
            listOf(
                circleD(6f, 6f, 2.5f),
                circleD(18f, 6f, 2.5f),
                circleD(12f, 18f, 2.5f),
                "M8 7.5l3 8M16 7.5l-3 8M8.5 6h7",
            ),
        )
    val SubjectDbms =
        strokeIcon(
            "subject_dbms",
            listOf(
                ellipseD(12f, 5f, 8f, 3f),
                "M4 5v14c0 1.66 3.58 3 8 3s8-1.34 8-3V5M4 12c0 1.66 3.58 3 8 3s8-1.34 8-3",
            ),
        )
    val SubjectOs =
        strokeIcon(
            "subject_os",
            listOf(
                "M5,4 L19,4 A2,2 0 0 1 21,6 L21,18 A2,2 0 0 1 19,20 L5,20 A2,2 0 0 1 3,18 L3,6 A2,2 0 0 1 5,4 Z",
                "M7 9l3 3-3 3M13 15h4",
            ),
        )
    val SubjectAlgorithms = strokeIcon("subject_algo", listOf("M4 20v-8M10 20V5M16 20V10M22 20v-5"))
    val SubjectIot =
        strokeIcon(
            "subject_iot",
            listOf("M5 12.55a11 11 0 0 1 14.08 0M1.42 9a16 16 0 0 1 21.16 0M8.53 16.11a6 6 0 0 1 6.95 0M12 20h.01"),
        )
}
