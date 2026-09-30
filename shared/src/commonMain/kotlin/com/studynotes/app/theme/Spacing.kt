package com.studynotes.app.theme

import androidx.compose.ui.unit.dp

object AppSpacing {
    val sp1 = 4.dp
    val sp2 = 8.dp
    val sp3 = FluidDp(12.dp, 16.dp)
    val sp4 = FluidDp(16.dp, 24.dp)
    val sp5 = FluidDp(24.dp, 36.dp)
    val sp6 = FluidDp(32.dp, 52.dp)
    val sp7 = FluidDp(48.dp, 80.dp)

    val margin = FluidDp(16.dp, 40.dp)
    val gutter = FluidDp(10.dp, 24.dp)

    val baseline = 4.dp
    val minTouchTarget = 44.dp

    val collectionCardMin = 148.dp
    val collectionRowGap = 12.dp
}

/** 4 columns below 600dp, 8 from 600 to 1023dp, 12 from 1024dp up. */
fun columnCountFor(containerWidthDp: Int): Int =
    when {
        containerWidthDp >= 1024 -> 12
        containerWidthDp >= 600 -> 8
        else -> 4
    }
