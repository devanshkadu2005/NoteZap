package com.studynotes.app.theme

import androidx.compose.runtime.Composable
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import com.studynotes.app.resources.Res
import com.studynotes.app.resources.caveat
import com.studynotes.app.resources.dm_mono_medium
import com.studynotes.app.resources.dm_mono_regular
import com.studynotes.app.resources.newsreader
import com.studynotes.app.resources.newsreader_italic
import com.studynotes.app.resources.playpen_sans
import com.studynotes.app.resources.young_serif
import org.jetbrains.compose.resources.Font

/** The fluid type scale from the design reference — section 10.2 / System-Type.dc.html. */
object AppTypeScale {
    val s6 = FluidSp(47.8.sp, 68.7.sp)
    val s5 = FluidSp(39.8.sp, 54.9.sp)
    val s4 = FluidSp(33.2.sp, 43.9.sp)
    val s3 = FluidSp(27.6.sp, 35.2.sp)
    val s2 = FluidSp(23.0.sp, 28.1.sp)
    val s1 = FluidSp(19.2.sp, 22.5.sp)
    val s0 = FluidSp(16.0.sp, 18.0.sp)
    val sMinus1 = FluidSp(13.3.sp, 14.4.sp)
}

class AppFontFamilies(
    val display: FontFamily,
    val body: FontFamily,
    val mono: FontFamily,
    val handwriting: FontFamily,
    /**
     * Caveat has no Greek letters or math symbols. Playpen Sans (OFL, Google
     * Fonts) is a handwriting-style font that covers both — verified against
     * its glyph table (Greek block + common math operators: ∑ √ ∞ ≤ ≥ ≠ ± ∫ ∂).
     * Compose doesn't chain fonts for per-glyph fallback the way CSS does, so
     * callers rendering Greek/math content must switch to this family
     * explicitly rather than relying on [handwriting] to fall back on its own.
     */
    val handwritingFallback: FontFamily,
)

@Composable
fun appFontFamilies(): AppFontFamilies {
    val display = FontFamily(Font(Res.font.young_serif, FontWeight.Normal))
    val body =
        FontFamily(
            Font(Res.font.newsreader, FontWeight.Normal),
            Font(Res.font.newsreader, FontWeight.Medium),
            Font(Res.font.newsreader, FontWeight.SemiBold),
            Font(Res.font.newsreader, FontWeight.Bold),
            Font(Res.font.newsreader_italic, FontWeight.Normal, FontStyle.Italic),
        )
    val mono =
        FontFamily(
            Font(Res.font.dm_mono_regular, FontWeight.Normal),
            Font(Res.font.dm_mono_medium, FontWeight.Medium),
        )
    val handwriting =
        FontFamily(
            Font(Res.font.caveat, FontWeight.Medium),
            Font(Res.font.caveat, FontWeight.Bold),
        )
    val handwritingFallback = FontFamily(Font(Res.font.playpen_sans, FontWeight.Medium))
    return AppFontFamilies(display, body, mono, handwriting, handwritingFallback)
}
