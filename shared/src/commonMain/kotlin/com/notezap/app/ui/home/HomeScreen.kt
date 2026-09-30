package com.notezap.app.ui.home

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
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.dp
import com.notezap.app.auth.AuthRepository
import com.notezap.app.data.PageRepository
import com.notezap.app.data.Ruling
import com.notezap.app.data.SubjectEntity
import com.notezap.app.data.SubjectRepository
import com.notezap.app.theme.AppColors
import com.notezap.app.theme.AppShape
import com.notezap.app.theme.AppSpacing
import com.notezap.app.theme.AppTypeScale
import com.notezap.app.theme.appFontFamilies
import com.notezap.app.theme.fluidDp
import com.notezap.app.theme.fluidSp
import com.notezap.app.ui.components.AppCard
import com.notezap.app.ui.components.AppTextField
import com.notezap.app.ui.components.PaperSurface
import com.notezap.app.ui.icons.AppIcons
import kotlinx.coroutines.launch
import org.koin.compose.koinInject

@Composable
fun HomeScreen(
    onSettings: () -> Unit,
    onSearch: () -> Unit,
    onSubjectClick: (String) -> Unit,
    authRepository: AuthRepository = koinInject(),
    subjectRepository: SubjectRepository = koinInject(),
    pageRepository: PageRepository = koinInject(),
) {
    val fonts = appFontFamilies()
    val scope = rememberCoroutineScope()
    val user by authRepository.currentUser.collectAsState(initial = null)
    val ownerId = user?.uid

    if (ownerId == null) {
        Box(modifier = Modifier.fillMaxSize().background(AppColors.paper1))
        return
    }

    val subjects by remember(ownerId) { subjectRepository.observeSubjects(ownerId) }
        .collectAsState(initial = emptyList())

    var quickNote by remember { mutableStateOf("") }
    var showCreateSubject by remember { mutableStateOf(false) }
    var subjectPendingDelete by remember { mutableStateOf<SubjectEntity?>(null) }

    fun submitQuickNote() {
        val text = quickNote.trim()
        if (text.isEmpty()) return
        scope.launch {
            val unsorted =
                subjects.firstOrNull { it.name == "Unsorted" }
                    ?: subjectRepository.createSubject(ownerId, "Unsorted", "sage", "unsorted")
            pageRepository.createPage(ownerId, unsorted.id, text, Ruling.LINED)
            quickNote = ""
        }
    }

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
                    IconTile(
                        icon = AppIcons.NewSubject,
                        contentDescription = "New subject",
                        onClick = { showCreateSubject = true },
                    )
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
                                .clickable(onClick = ::submitQuickNote),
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
                items(subjects, key = { it.id }) { subject ->
                    SubjectCard(
                        subject = subject,
                        pageRepository = pageRepository,
                        onClick = { onSubjectClick(subject.id) },
                        onLongClick = { subjectPendingDelete = subject },
                    )
                }
            }
        }
    }

    if (showCreateSubject) {
        CreateSubjectDialog(
            onDismiss = { showCreateSubject = false },
            onCreate = { name, colorToken, icon ->
                scope.launch { subjectRepository.createSubject(ownerId, name, colorToken, icon) }
                showCreateSubject = false
            },
        )
    }

    subjectPendingDelete?.let { subject ->
        AlertDialog(
            onDismissRequest = { subjectPendingDelete = null },
            title = { Text("Delete ${subject.name}?") },
            text = { Text("Its pages will no longer appear. This can't be undone.") },
            confirmButton = {
                Text(
                    "Delete",
                    modifier =
                        Modifier.clickable {
                            scope.launch { subjectRepository.deleteSubject(subject.id) }
                            subjectPendingDelete = null
                        },
                    color = AppColors.penRed,
                )
            },
            dismissButton = {
                Text("Cancel", modifier = Modifier.clickable { subjectPendingDelete = null })
            },
        )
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
    subject: SubjectEntity,
    pageRepository: PageRepository,
    onClick: () -> Unit,
    onLongClick: () -> Unit,
) {
    val fonts = appFontFamilies()
    val pages by remember(subject.id) { pageRepository.observePages(subject.id) }
        .collectAsState(initial = emptyList())

    AppCard(
        onClick = onClick,
        onLongClick = onLongClick,
        modifier = Modifier.aspectRatio(1.12f),
    ) {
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
                            .background(
                                SubjectPalette.colorFor(subject.colorToken),
                                RoundedCornerShape(AppShape.radiusSmall),
                            ),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        imageVector = SubjectPalette.iconFor(subject.icon),
                        contentDescription = null,
                        tint = AppColors.ink0,
                    )
                }
                Text(
                    text = "${pages.size} ${if (pages.size == 1) "note" else "notes"}",
                    color = AppColors.ink2,
                    fontFamily = fonts.mono,
                    fontSize = fluidSp(AppTypeScale.sMinus1),
                )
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
