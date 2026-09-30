package com.studynotes.app.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import com.studynotes.app.AppInfo
import com.studynotes.app.platformName

private val Paper1 = Color(0xFFD8D3C3)
private val Ink0 = Color(0xFF2B2A25)
private val Ink2 = Color(0xFF57533F)

/**
 * M0 placeholder screen — proves the Compose Multiplatform + Koin pipeline
 * builds and runs. Replaced by the real design system in M1.
 */
@Composable
fun App() {
    Box(
        modifier = Modifier.fillMaxSize().background(Paper1),
        contentAlignment = Alignment.Center,
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(
                text = AppInfo.APP_NAME,
                color = Ink0,
                style = MaterialTheme.typography.headlineMedium,
            )
            Text(
                text = "running on ${platformName()}",
                color = Ink2,
                style = MaterialTheme.typography.bodySmall,
            )
        }
    }
}
