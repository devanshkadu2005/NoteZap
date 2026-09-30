package com.notezap.app.ui.home

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import com.notezap.app.theme.AppColors
import com.notezap.app.theme.AppShape
import com.notezap.app.theme.AppTypeScale
import com.notezap.app.theme.appFontFamilies
import com.notezap.app.theme.fluidSp
import com.notezap.app.ui.components.AppButton
import com.notezap.app.ui.components.AppTextField
import com.notezap.app.ui.components.PaperSurface

@Composable
fun CreateSubjectDialog(
    onDismiss: () -> Unit,
    onCreate: (name: String, colorToken: String, icon: String) -> Unit,
) {
    val fonts = appFontFamilies()
    var name by remember { mutableStateOf("") }
    var selectedIcon by remember { mutableStateOf(SubjectPalette.icons.first().key) }
    var selectedColor by remember { mutableStateOf(SubjectPalette.colors.first().key) }

    Dialog(onDismissRequest = onDismiss) {
        PaperSurface {
            Column(
                modifier = Modifier.padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp),
            ) {
                Text(
                    "New subject",
                    color = AppColors.ink0,
                    fontFamily = fonts.display,
                    fontSize = fluidSp(AppTypeScale.s2),
                )
                AppTextField(value = name, onValueChange = { name = it }, label = "Name", placeholder = "Subject name")

                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(
                        "Icon",
                        color = AppColors.ink2,
                        fontFamily = fonts.mono,
                        fontSize = fluidSp(AppTypeScale.sMinus1),
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        SubjectPalette.icons.forEach { option ->
                            val selected = option.key == selectedIcon
                            Box(
                                modifier =
                                    Modifier
                                        .size(40.dp)
                                        .clickable { selectedIcon = option.key }
                                        .background(AppColors.paper0, RoundedCornerShape(AppShape.radiusSmall))
                                        .border(
                                            width = if (selected) 3.dp else AppShape.borderWidth,
                                            color = AppColors.ink0,
                                            shape = RoundedCornerShape(AppShape.radiusSmall),
                                        ),
                                contentAlignment = Alignment.Center,
                            ) {
                                Icon(imageVector = option.icon, contentDescription = option.key, tint = AppColors.ink0)
                            }
                        }
                    }
                }

                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(
                        "Color",
                        color = AppColors.ink2,
                        fontFamily = fonts.mono,
                        fontSize = fluidSp(AppTypeScale.sMinus1),
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        SubjectPalette.colors.forEach { option ->
                            val selected = option.key == selectedColor
                            Box(
                                modifier =
                                    Modifier
                                        .size(32.dp)
                                        .clickable { selectedColor = option.key }
                                        .background(option.color, CircleShape)
                                        .border(
                                            width = if (selected) 3.dp else AppShape.borderWidth,
                                            color = AppColors.ink0,
                                            shape = CircleShape,
                                        ),
                            )
                        }
                    }
                }

                AppButton(
                    text = "Create",
                    onClick = { if (name.isNotBlank()) onCreate(name.trim(), selectedColor, selectedIcon) },
                    modifier = Modifier.fillMaxWidth().height(52.dp),
                )
            }
        }
    }
}
