package com.studynotes.app.ui.components

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.studynotes.app.theme.AppColors
import com.studynotes.app.theme.AppShape
import com.studynotes.app.ui.icons.AppIcons

@Composable
fun BackButton(onClick: () -> Unit) {
    PaperSurface(
        modifier = Modifier.size(44.dp),
        shape = RoundedCornerShape(AppShape.radiusIconButton),
    ) {
        Box(
            modifier = Modifier.fillMaxSize().clickable(onClick = onClick).padding(11.dp),
            contentAlignment = Alignment.Center,
        ) {
            Icon(imageVector = AppIcons.Back, contentDescription = "Back", tint = AppColors.ink0)
        }
    }
}
