package com.studynotes.app.ui.components

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.unit.dp
import com.studynotes.app.theme.AppColors
import com.studynotes.app.theme.AppSpacing
import com.studynotes.app.theme.AppTypeScale
import com.studynotes.app.theme.appFontFamilies
import com.studynotes.app.theme.fluidSp

@Composable
fun AppTextField(
    value: String,
    onValueChange: (String) -> Unit,
    modifier: Modifier = Modifier,
    placeholder: String = "",
) {
    val fonts = appFontFamilies()
    val textStyle =
        TextStyle(
            color = AppColors.ink0,
            fontFamily = fonts.body,
            fontSize = fluidSp(AppTypeScale.s0),
        )

    PaperSurface(
        modifier = modifier.fillMaxWidth().heightIn(min = AppSpacing.minTouchTarget + 8.dp),
    ) {
        Box(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 14.dp),
            contentAlignment = Alignment.CenterStart,
        ) {
            if (value.isEmpty()) {
                Text(text = placeholder, style = textStyle, color = AppColors.ink2)
            }
            BasicTextField(
                value = value,
                onValueChange = onValueChange,
                textStyle = textStyle,
                cursorBrush = SolidColor(AppColors.ink0),
                modifier = Modifier.fillMaxWidth(),
            )
        }
    }
}
