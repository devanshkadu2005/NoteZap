package com.notezap.app.ui.components

import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.notezap.app.theme.AppColors
import com.notezap.app.theme.AppEasing
import com.notezap.app.theme.AppMotion
import com.notezap.app.theme.AppShape

/**
 * The paper-and-ink surface shared by buttons, cards and inputs: a 2dp ink
 * border, a hard offset shadow (no blur), and a press state that drops the
 * shadow to 0 while the content sinks toward it. See design-reference
 * System-Tokens.dc.html "Border, radius, shadow".
 */
@Composable
fun PaperSurface(
    modifier: Modifier = Modifier,
    interactionSource: MutableInteractionSource = remember { MutableInteractionSource() },
    shape: Shape = RoundedCornerShape(AppShape.radiusMedium),
    background: Color = AppColors.paper0,
    borderColor: Color = AppColors.ink0,
    restShadow: Dp = AppMotion.restShadow,
    content: @Composable () -> Unit,
) {
    val pressed by interactionSource.collectIsPressedAsState()
    val shadowOffset by
        animateDpAsState(
            targetValue = if (pressed) 0.dp else restShadow,
            animationSpec = tween(AppMotion.PRESS_MS, easing = AppEasing),
            label = "shadowOffset",
        )
    val contentOffset by
        animateDpAsState(
            targetValue = if (pressed) AppMotion.pressTranslate else 0.dp,
            animationSpec = tween(AppMotion.PRESS_MS, easing = AppEasing),
            label = "contentOffset",
        )

    // Passes the caller's minimum size down; without it the surface shrinks to its text.
    Box(modifier = modifier, propagateMinConstraints = true) {
        Box(
            modifier =
                Modifier
                    .offset(shadowOffset, shadowOffset)
                    .matchParentSize()
                    .clip(shape)
                    .background(AppColors.ink0),
        )
        Box(
            modifier =
                Modifier
                    .offset(contentOffset, contentOffset)
                    .clip(shape)
                    .background(background)
                    .border(AppShape.borderWidth, borderColor, shape),
            propagateMinConstraints = true,
        ) {
            content()
        }
    }
}
