package com.notezap.app.ui.components

import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import com.notezap.app.theme.AppColors
import com.notezap.app.theme.AppSpacing
import com.notezap.app.theme.fluidDp

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun AppCard(
    modifier: Modifier = Modifier,
    onClick: (() -> Unit)? = null,
    onLongClick: (() -> Unit)? = null,
    background: Color = AppColors.paper0,
    content: @Composable () -> Unit,
) {
    val interactionSource = remember { MutableInteractionSource() }
    PaperSurface(
        modifier = modifier,
        interactionSource = interactionSource,
        background = background,
    ) {
        val clickModifier =
            if (onClick != null || onLongClick != null) {
                Modifier.combinedClickable(
                    interactionSource = interactionSource,
                    indication = null,
                    onClick = onClick ?: {},
                    onLongClick = onLongClick,
                )
            } else {
                Modifier
            }
        Box(modifier = clickModifier.padding(fluidDp(AppSpacing.sp4))) {
            content()
        }
    }
}
