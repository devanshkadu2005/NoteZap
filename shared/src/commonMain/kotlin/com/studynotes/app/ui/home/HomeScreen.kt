package com.studynotes.app.ui.home

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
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
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.studynotes.app.data.FakeData
import com.studynotes.app.data.SubjectUi
import com.studynotes.app.theme.AppColors
import com.studynotes.app.theme.AppShape
import com.studynotes.app.theme.AppSpacing
import com.studynotes.app.theme.AppTypeScale
import com.studynotes.app.theme.appFontFamilies
import com.studynotes.app.theme.fluidDp
import com.studynotes.app.theme.fluidSp
import com.studynotes.app.ui.components.AppCard
import com.studynotes.app.ui.components.AppTextField
import com.studynotes.app.ui.components.PaperSurface
import com.studynotes.app.ui.icons.AppIcons

@Composable
fun HomeScreen(
    onSettings: () -> Unit,
    onSearch: () -> Unit,
    onAddNote: () -> Unit,
    onSubjectClick: (String) -> Unit,
) {
    val fonts = appFontFamilies()
    var quickNote by remember { mutableStateOf("") }

    Box(modifier = Modifier.fillMaxSize().background(AppColors.paper1)) {
        Box(
            modifier =
                Modifier
                    .offset((-120).dp, 150.dp)
                    .size(260.dp)
                    .background(AppColors.sage.copy(alpha = 0.45f), CircleShape),
        )

        Column(
            modifier =
                Modifier
                    .fillMaxSize()
                    .padding(horizontal = fluidDp(AppSpacing.margin))
                    .padding(top = 44.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                IconTile(icon = AppIcons.Settings, contentDescription = "Settings", onClick = onSettings)
                Row(horizontalArrangement = Arrangement.spacedBy(fluidDp(AppSpacing.gutter))) {
                    IconTile(icon = AppIcons.NewSubject, contentDescription = "New subject", onClick = {})
                    IconTile(icon = AppIcons.Search, contentDescription = "Search notes", onClick = onSearch)
                }
            }

            Text(
                text = "Note now.\nRevise anytime.",
                modifier = Modifier.padding(top = fluidDp(AppSpacing.sp5)),
                color = AppColors.ink0,
                fontFamily = fonts.display,
                fontSize = fluidSp(AppTypeScale.s4),
                lineHeight = fluidSp(AppTypeScale.s4),
            )

            Row(
                modifier = Modifier.fillMaxWidth().padding(top = fluidDp(AppSpacing.sp4)),
                horizontalArrangement = Arrangement.spacedBy(fluidDp(AppSpacing.gutter)),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                AppTextField(
                    value = quickNote,
                    onValueChange = { quickNote = it },
                    modifier = Modifier.weight(1f),
                    placeholder = "Jot a quick note",
                )
                PaperSurface(
                    modifier = Modifier.size(56.dp),
                    shape = RoundedCornerShape(AppShape.radiusMedium),
                    background = AppColors.ink0,
                ) {
                    Box(
                        modifier =
                            Modifier
                                .fillMaxSize()
                                .clickable(onClick = onAddNote),
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(imageVector = AppIcons.Plus, contentDescription = "Add note", tint = AppColors.paper0)
                    }
                }
            }

            Text(
                text = "My Subjects",
                modifier = Modifier.padding(top = fluidDp(AppSpacing.sp5)),
                color = AppColors.ink0,
                fontFamily = fonts.display,
                fontSize = fluidSp(AppTypeScale.s1),
            )

            LazyVerticalGrid(
                columns = GridCells.Adaptive(minSize = AppSpacing.collectionCardMin),
                horizontalArrangement = Arrangement.spacedBy(fluidDp(AppSpacing.gutter)),
                verticalArrangement = Arrangement.spacedBy(AppSpacing.collectionRowGap),
                modifier = Modifier.fillMaxWidth().padding(top = 12.dp),
            ) {
                items(FakeData.subjects) { subject ->
                    SubjectCard(subject = subject, onClick = { onSubjectClick(subject.id) })
                }
            }
        }
    }
}

@Composable
private fun IconTile(
    icon: ImageVector,
    contentDescription: String,
    onClick: () -> Unit,
) {
    PaperSurface(
        modifier = Modifier.size(44.dp),
        shape = RoundedCornerShape(AppShape.radiusIconButton),
    ) {
        Box(
            modifier = Modifier.fillMaxSize().clickable(onClick = onClick),
            contentAlignment = Alignment.Center,
        ) {
            Icon(imageVector = icon, contentDescription = contentDescription, tint = AppColors.ink0)
        }
    }
}

@Composable
private fun SubjectCard(
    subject: SubjectUi,
    onClick: () -> Unit,
) {
    val fonts = appFontFamilies()
    AppCard(onClick = onClick, modifier = Modifier.aspectRatio(1.12f)) {
        Column(
            modifier = Modifier.fillMaxSize(),
            verticalArrangement = Arrangement.SpaceBetween,
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top,
            ) {
                Box(
                    modifier =
                        Modifier
                            .size(40.dp)
                            .background(subject.tint, RoundedCornerShape(AppShape.radiusSmall)),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(imageVector = subject.icon, contentDescription = null, tint = AppColors.ink0)
                }
                Column(horizontalAlignment = Alignment.End) {
                    Text(
                        text = subject.noteCountLabel,
                        color = AppColors.ink2,
                        fontFamily = fonts.mono,
                        fontSize = fluidSp(AppTypeScale.sMinus1),
                    )
                    if (subject.isNew) {
                        Box(
                            modifier =
                                Modifier
                                    .padding(top = 4.dp)
                                    .background(AppColors.ink0, RoundedCornerShape(6.dp))
                                    .padding(horizontal = 6.dp, vertical = 1.dp),
                        ) {
                            Text(text = "NEW", color = AppColors.paper0, fontFamily = fonts.mono, fontSize = 12.sp)
                        }
                    } else if (subject.extraLabel != null) {
                        Text(
                            text = subject.extraLabel,
                            color = AppColors.ink2,
                            fontFamily = fonts.mono,
                            fontSize = fluidSp(AppTypeScale.sMinus1),
                        )
                    }
                }
            }
            Text(
                text = subject.name,
                color = AppColors.ink0,
                fontFamily = fonts.display,
                fontSize = fluidSp(AppTypeScale.s0),
            )
        }
    }
}
