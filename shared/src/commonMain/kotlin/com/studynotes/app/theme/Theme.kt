package com.studynotes.app.theme

import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp

/**
 * The width fluid tokens scale against. Set once per screen from its root
 * `BoxWithConstraints`. This is window-width-based rather than true per-element
 * `cqi` container queries — nothing in the app yet nests independently-sized
 * containers that would need finer-grained scaling; upgrade to a container
 * composition local per nesting level if that changes.
 */
val LocalFluidWidth = compositionLocalOf { 360.dp }

@Composable
fun fluidDp(value: FluidDp): Dp = value.at(LocalFluidWidth.current)

@Composable
fun fluidSp(value: FluidSp): TextUnit = value.at(LocalFluidWidth.current)

@Composable
fun AppTheme(
    fluidWidth: Dp,
    content: @Composable () -> Unit,
) {
    CompositionLocalProvider(LocalFluidWidth provides fluidWidth) {
        content()
    }
}
