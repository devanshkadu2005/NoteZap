package com.notezap.app.ui.home

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import com.notezap.app.theme.AppColors
import com.notezap.app.ui.icons.AppIcons

/** Maps the string keys stored on [com.notezap.app.data.SubjectEntity] to the icon/color used to draw it. */
object SubjectPalette {
    data class IconOption(val key: String, val icon: ImageVector)

    val icons =
        listOf(
            IconOption("unsorted", AppIcons.SubjectUnsorted),
            IconOption("ml", AppIcons.SubjectMl),
            IconOption("dbms", AppIcons.SubjectDbms),
            IconOption("os", AppIcons.SubjectOs),
            IconOption("algo", AppIcons.SubjectAlgorithms),
            IconOption("iot", AppIcons.SubjectIot),
        )

    fun iconFor(key: String): ImageVector = icons.firstOrNull { it.key == key }?.icon ?: AppIcons.SubjectUnsorted

    data class ColorOption(val key: String, val color: Color)

    val colors =
        listOf(
            ColorOption("sage", AppColors.sage),
            ColorOption("blue", AppColors.blue),
            ColorOption("butter", AppColors.butter),
            ColorOption("lavender", AppColors.lavender),
            ColorOption("teal", AppColors.teal),
            ColorOption("amber", AppColors.amber),
        )

    fun colorFor(key: String): Color = colors.firstOrNull { it.key == key }?.color ?: AppColors.sage
}
