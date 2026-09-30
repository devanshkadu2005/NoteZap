package com.studynotes.app.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.input.VisualTransformation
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
    label: String? = null,
    placeholder: String = "",
    visualTransformation: VisualTransformation = VisualTransformation.None,
    keyboardOptions: KeyboardOptions = KeyboardOptions.Default,
    trailingIcon: (@Composable () -> Unit)? = null,
) {
    val fonts = appFontFamilies()
    val textStyle =
        TextStyle(
            color = AppColors.ink0,
            fontFamily = fonts.body,
            fontSize = fluidSp(AppTypeScale.s0),
        )

    Column(modifier = modifier, verticalArrangement = Arrangement.spacedBy(6.dp)) {
        if (label != null) {
            Text(
                text = label,
                color = AppColors.ink2,
                fontFamily = fonts.mono,
                fontSize = fluidSp(AppTypeScale.sMinus1),
            )
        }
        PaperSurface(
            modifier = Modifier.fillMaxWidth().heightIn(min = AppSpacing.minTouchTarget + 8.dp),
        ) {
            Box(
                modifier = Modifier.fillMaxWidth(),
                contentAlignment = Alignment.CenterStart,
            ) {
                val fieldPadding = if (trailingIcon != null) 56.dp else 14.dp
                Box(
                    modifier = Modifier.fillMaxWidth().padding(start = 14.dp, end = fieldPadding),
                ) {
                    if (value.isEmpty()) {
                        Text(text = placeholder, style = textStyle, color = AppColors.ink2)
                    }
                    BasicTextField(
                        value = value,
                        onValueChange = onValueChange,
                        textStyle = textStyle,
                        cursorBrush = SolidColor(AppColors.ink0),
                        visualTransformation = visualTransformation,
                        keyboardOptions = keyboardOptions,
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth(),
                    )
                }
                if (trailingIcon != null) {
                    Box(modifier = Modifier.padding(end = 4.dp)) {
                        Box(modifier = Modifier.fillMaxWidth(), contentAlignment = Alignment.CenterEnd) {
                            trailingIcon()
                        }
                    }
                }
            }
        }
    }
}
