package com.studynotes.app.ui.components

import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.studynotes.app.theme.AppColors
import com.studynotes.app.theme.AppShape
import com.studynotes.app.theme.AppSpacing
import com.studynotes.app.theme.AppTypeScale
import com.studynotes.app.theme.appFontFamilies
import com.studynotes.app.theme.fluidSp

enum class AppButtonVariant { Primary, Secondary }

/**
 * Primary: ink0 fill, paper0 text (design-reference "Primary" swatch).
 * Secondary: paper0 fill, ink0 border+text (the "Rest" swatch), used for
 * things like "Google" / "Apple" sign-in buttons.
 */
@Composable
fun AppButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    variant: AppButtonVariant = AppButtonVariant.Primary,
) {
    val interactionSource = remember { MutableInteractionSource() }
    val fonts = appFontFamilies()
    val (background, contentColor) =
        when (variant) {
            AppButtonVariant.Primary -> AppColors.ink0 to AppColors.paper0
            AppButtonVariant.Secondary -> AppColors.paper0 to AppColors.ink0
        }

    PaperSurface(
        modifier = modifier.heightIn(min = AppSpacing.minTouchTarget),
        interactionSource = interactionSource,
        shape = RoundedCornerShape(AppShape.radiusSmall),
        background = background,
    ) {
        Box(
            modifier =
                Modifier
                    .clickable(
                        interactionSource = interactionSource,
                        indication = null,
                        onClick = onClick,
                    )
                    .padding(horizontal = 24.dp, vertical = 14.dp),
            contentAlignment = Alignment.Center,
        ) {
            Text(
                text = text,
                color = contentColor,
                fontFamily = fonts.display,
                fontWeight = FontWeight.Normal,
                fontSize = fluidSp(AppTypeScale.s0),
            )
        }
    }
}
