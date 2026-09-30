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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import com.notezap.app.data.Ruling
import com.notezap.app.theme.AppColors
import com.notezap.app.theme.AppShape
import com.notezap.app.theme.AppTypeScale
import com.notezap.app.theme.appFontFamilies
import com.notezap.app.theme.fluidSp
import com.notezap.app.ui.components.AppButton
import com.notezap.app.ui.components.AppTextField
import com.notezap.app.ui.components.PaperSurface

@Composable
fun CreatePageDialog(
    onDismiss: () -> Unit,
    onCreate: (title: String, ruling: Ruling) -> Unit,
) {
    val fonts = appFontFamilies()
    var title by remember { mutableStateOf("") }
    var ruling by remember { mutableStateOf(Ruling.LINED) }

    Dialog(onDismissRequest = onDismiss) {
        PaperSurface {
            Column(
                modifier = Modifier.padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp),
            ) {
                Text(
                    "New page",
                    color = AppColors.ink0,
                    fontFamily = fonts.display,
                    fontSize = fluidSp(AppTypeScale.s2),
                )
                AppTextField(
                    value = title,
                    onValueChange = { title = it },
                    label = "Title",
                    placeholder = "Untitled note",
                )

                Row(
                    modifier =
                        Modifier
                            .border(AppShape.borderWidth, AppColors.ink0, RoundedCornerShape(10.dp))
                            .background(AppColors.paper1, RoundedCornerShape(10.dp))
                            .padding(2.dp),
                    horizontalArrangement = Arrangement.spacedBy(2.dp),
                ) {
                    Ruling.entries.forEach { option ->
                        val selected = option == ruling
                        Box(
                            modifier =
                                Modifier
                                    .height(40.dp)
                                    .clickable { ruling = option }
                                    .background(
                                        if (selected) AppColors.ink0 else Color.Transparent,
                                        RoundedCornerShape(8.dp),
                                    )
                                    .padding(horizontal = 14.dp),
                            contentAlignment = Alignment.Center,
                        ) {
                            Text(
                                text = if (option == Ruling.LINED) "Lined" else "Blank",
                                color = if (selected) AppColors.paper0 else AppColors.ink0,
                                fontFamily = fonts.mono,
                                fontSize = fluidSp(AppTypeScale.sMinus1),
                            )
                        }
                    }
                }

                AppButton(
                    text = "Create",
                    onClick = { onCreate(title.trim().ifEmpty { "Untitled note" }, ruling) },
                    modifier = Modifier.fillMaxWidth().height(52.dp),
                )
            }
        }
    }
}
