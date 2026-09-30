package com.studynotes.app.ui.gallery

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.TextUnitType
import androidx.compose.ui.unit.dp
import com.studynotes.app.theme.AppColors
import com.studynotes.app.theme.AppFontFamilies
import com.studynotes.app.theme.AppShape
import com.studynotes.app.theme.AppSpacing
import com.studynotes.app.theme.AppTheme
import com.studynotes.app.theme.AppTypeScale
import com.studynotes.app.theme.FluidSp
import com.studynotes.app.theme.appFontFamilies
import com.studynotes.app.theme.columnCountFor
import com.studynotes.app.theme.fluidDp
import com.studynotes.app.theme.fluidSp
import com.studynotes.app.ui.components.AppButton
import com.studynotes.app.ui.components.AppButtonVariant
import com.studynotes.app.ui.components.AppCard
import com.studynotes.app.ui.components.AppTextField

private data class Swatch(val name: String, val color: Color)

private val paperInkSwatches =
    listOf(
        Swatch("paper0", AppColors.paper0),
        Swatch("paper1", AppColors.paper1),
        Swatch("paper2", AppColors.paper2),
        Swatch("paper3", AppColors.paper3),
        Swatch("paper4", AppColors.paper4),
        Swatch("ink2", AppColors.ink2),
        Swatch("ink1", AppColors.ink1),
        Swatch("ink0", AppColors.ink0),
    )

private val subjectSwatches =
    listOf(
        Swatch("sage", AppColors.sage),
        Swatch("blue", AppColors.blue),
        Swatch("butter", AppColors.butter),
        Swatch("lavender", AppColors.lavender),
        Swatch("teal", AppColors.teal),
        Swatch("amber", AppColors.amber),
    )

private data class TypeSample(val label: String, val scale: FluidSp)

private val typeSamples =
    listOf(
        TypeSample("s4 · screen title", AppTypeScale.s4),
        TypeSample("s2 · heading", AppTypeScale.s2),
        TypeSample("s0 · body", AppTypeScale.s0),
        TypeSample("s-1 · meta", AppTypeScale.sMinus1),
    )

/**
 * M1 "done when" screen: exercises every token and the three base components
 * against the design reference (design-reference/System-*.dc.html).
 */
@Composable
fun ComponentGalleryScreen() {
    BoxWithConstraints(modifier = Modifier.fillMaxSize().background(AppColors.paper1)) {
        val widthDp = maxWidth
        AppTheme(fluidWidth = widthDp) {
            GalleryContent(containerWidthDp = widthDp.value.toInt())
        }
    }
}

@Composable
private fun GalleryContent(containerWidthDp: Int) {
    val fonts = appFontFamilies()
    val columns = columnCountFor(containerWidthDp)

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(fluidDp(AppSpacing.margin)),
        verticalArrangement = Arrangement.spacedBy(fluidDp(AppSpacing.sp6)),
    ) {
        item {
            Column(verticalArrangement = Arrangement.spacedBy(AppSpacing.sp1)) {
                Text(
                    text = "Component gallery",
                    color = AppColors.ink0,
                    fontFamily = fonts.display,
                    fontSize = fluidSp(AppTypeScale.s4),
                )
                Text(
                    text = "$columns columns at ${containerWidthDp}dp",
                    color = AppColors.ink2,
                    fontFamily = fonts.mono,
                    fontSize = fluidSp(AppTypeScale.sMinus1),
                )
            }
        }

        item { SectionLabel("Color", fonts) }
        item { ColorRow(paperInkSwatches, fonts) }
        item { ColorRow(subjectSwatches, fonts) }

        item { SectionLabel("Pens and highlighter", fonts) }
        item { PenSamples(fonts) }

        item { SectionLabel("Type scale", fonts) }
        items(typeSamples) { sample ->
            Text(
                text = "Study notes — ${sample.label}",
                color = AppColors.ink0,
                fontFamily = fonts.display,
                fontSize = fluidSp(sample.scale),
            )
        }

        item { SectionLabel("Buttons", fonts) }
        item {
            Row(horizontalArrangement = Arrangement.spacedBy(fluidDp(AppSpacing.sp3))) {
                AppButton(text = "Log in", onClick = {}, variant = AppButtonVariant.Primary)
                AppButton(text = "Google", onClick = {}, variant = AppButtonVariant.Secondary)
            }
        }

        item { SectionLabel("Card", fonts) }
        item {
            AppCard(onClick = {}) {
                Column(verticalArrangement = Arrangement.spacedBy(AppSpacing.sp1)) {
                    Text(
                        text = "DBMS",
                        color = AppColors.ink0,
                        fontFamily = fonts.display,
                        fontSize = fluidSp(AppTypeScale.s1),
                    )
                    Text(
                        text = "12 notes",
                        color = AppColors.ink2,
                        fontFamily = fonts.mono,
                        fontSize = fluidSp(AppTypeScale.sMinus1),
                    )
                }
            }
        }

        item { SectionLabel("Input", fonts) }
        item {
            var text by remember { mutableStateOf("") }
            AppTextField(value = text, onValueChange = { text = it }, placeholder = "you@college.edu")
        }

        item { SectionLabel("Grid ($columns columns)", fonts) }
        item { GridSwatch(columns) }
    }
}

@Composable
private fun SectionLabel(
    text: String,
    fonts: AppFontFamilies,
) {
    Text(
        text = text.uppercase(),
        color = AppColors.ink2,
        fontFamily = fonts.mono,
        fontSize = fluidSp(AppTypeScale.sMinus1),
        letterSpacing = TextUnit(0.08f, TextUnitType.Em),
    )
}

@Composable
private fun ColorRow(
    swatches: List<Swatch>,
    fonts: AppFontFamilies,
) {
    Row(horizontalArrangement = Arrangement.spacedBy(AppSpacing.sp2)) {
        swatches.forEach { swatch ->
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Box(
                    modifier =
                        Modifier
                            .size(44.dp)
                            .background(swatch.color, RoundedCornerShape(AppShape.radiusSmall))
                            .border(AppShape.borderWidth, AppColors.ink0, RoundedCornerShape(AppShape.radiusSmall)),
                )
                Text(
                    text = swatch.name,
                    color = AppColors.ink2,
                    fontFamily = fonts.mono,
                    fontSize = fluidSp(AppTypeScale.sMinus1),
                )
            }
        }
    }
}

@Composable
private fun PenSamples(fonts: AppFontFamilies) {
    Row(horizontalArrangement = Arrangement.spacedBy(fluidDp(AppSpacing.sp4))) {
        PenSample("blue pen: headings", AppColors.penBlue, fonts.handwriting)
        PenSample("red pen: warnings", AppColors.penRed, fonts.handwriting)
        PenSample("green pen: tips", AppColors.penGreen, fonts.handwriting)
    }
}

@Composable
private fun PenSample(
    text: String,
    color: Color,
    family: FontFamily,
) {
    Text(text = text, color = color, fontFamily = family, fontSize = fluidSp(AppTypeScale.s2))
}

@Composable
private fun GridSwatch(columns: Int) {
    Row(
        modifier =
            Modifier
                .fillMaxWidth()
                .height(48.dp)
                .background(AppColors.paper0)
                .border(AppShape.borderWidth, AppColors.ink0, RoundedCornerShape(AppShape.radiusMedium)),
        horizontalArrangement = Arrangement.spacedBy(2.dp),
    ) {
        repeat(columns) {
            Box(
                modifier =
                    Modifier
                        .weight(1f)
                        .fillMaxWidth()
                        .padding(2.dp)
                        .background(AppColors.paper2),
            )
        }
    }
}
