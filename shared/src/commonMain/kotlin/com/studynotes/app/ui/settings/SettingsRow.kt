package com.studynotes.app.ui.settings

import androidx.compose.ui.graphics.Color

sealed class SettingsRow(
    open val label: String,
    open val sub: String? = null,
) {
    data class Link(
        override val label: String,
        override val sub: String? = null,
        val value: String? = null,
    ) : SettingsRow(label, sub)

    data class Toggle(
        override val label: String,
        override val sub: String? = null,
        val checked: Boolean,
        val onToggle: () -> Unit,
    ) : SettingsRow(label, sub)

    data class Segmented(
        override val label: String,
        val options: List<String>,
        val selected: String,
        val onSelect: (String) -> Unit,
    ) : SettingsRow(label)

    data class Swatch(
        override val label: String,
        val options: List<Pair<String, Color>>,
        val selected: String,
        val onSelect: (String) -> Unit,
    ) : SettingsRow(label)

    data class Meter(
        override val label: String,
        val value: String,
        val fraction: Float,
    ) : SettingsRow(label)
}

data class SettingsGroup(
    val title: String,
    val tint: Color,
    val rows: List<SettingsRow>,
)
