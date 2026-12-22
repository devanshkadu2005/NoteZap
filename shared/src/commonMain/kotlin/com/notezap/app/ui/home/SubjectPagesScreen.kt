package com.notezap.app.ui.home

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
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
import androidx.compose.ui.unit.dp
import com.notezap.app.auth.AuthRepository
import com.notezap.app.data.PageEntity
import com.notezap.app.data.PageRepository
import com.notezap.app.data.SubjectRepository
import com.notezap.app.data.currentTimeMillis
import com.notezap.app.theme.AppColors
import com.notezap.app.theme.AppShape
import com.notezap.app.theme.AppSpacing
import com.notezap.app.theme.AppTypeScale
import com.notezap.app.theme.appFontFamilies
import com.notezap.app.theme.fluidDp
import com.notezap.app.theme.fluidSp
import com.notezap.app.ui.components.AppCard
import com.notezap.app.ui.components.BackButton
import com.notezap.app.ui.components.PaperSurface
import com.notezap.app.ui.icons.AppIcons
import kotlinx.coroutines.launch
import org.koin.compose.koinInject

/**
 * No design file for this screen — built in the established style per the
 * brief's Home section: "page cards with title, date, sync status". Sync
 * status itself isn't shown yet (no sync layer until M7).
 */
@Composable
fun SubjectPagesScreen(
    subjectId: String,
    onBack: () -> Unit,
    onPageClick: (String) -> Unit,
    authRepository: AuthRepository = koinInject(),
    subjectRepository: SubjectRepository = koinInject(),
    pageRepository: PageRepository = koinInject(),
) {
    val fonts = appFontFamilies()
    val scope = rememberCoroutineScope()
    val user by authRepository.currentUser.collectAsState(initial = null)
    val ownerId = user?.uid

    val subjects by remember(ownerId) { subjectRepository.observeSubjects(ownerId ?: "") }
        .collectAsState(initial = emptyList())
    val subjectName = subjects.firstOrNull { it.id == subjectId }?.name ?: "Subject"

    val pages by remember(subjectId) { pageRepository.observePages(subjectId) }
        .collectAsState(initial = emptyList())

    var showCreatePage by remember { mutableStateOf(false) }
    var pagePendingDelete by remember { mutableStateOf<PageEntity?>(null) }

    Box(modifier = Modifier.fillMaxSize().background(AppColors.paper1)) {
        Column(
            modifier =
                Modifier
                    .fillMaxSize()
                    .padding(horizontal = fluidDp(AppSpacing.margin))
                    .padding(top = 44.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Row(
                    modifier = Modifier.weight(1f),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(fluidDp(AppSpacing.gutter)),
                ) {
                    BackButton(onBack)
                    Text(
                        text = subjectName,
                        color = AppColors.ink0,
                        fontFamily = fonts.display,
                        fontSize = fluidSp(AppTypeScale.s4),
                    )
                }
                PaperSurface(modifier = Modifier.size(44.dp), shape = RoundedCornerShape(AppShape.radiusIconButton)) {
                    Box(
                        modifier = Modifier.fillMaxSize().clickable { showCreatePage = true },
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(imageVector = AppIcons.Plus, contentDescription = "New page", tint = AppColors.ink0)
                    }
                }
            }

            LazyColumn(
                modifier = Modifier.fillMaxWidth().padding(top = fluidDp(AppSpacing.sp5)),
                verticalArrangement = Arrangement.spacedBy(fluidDp(AppSpacing.sp3)),
            ) {
                items(pages, key = { it.id }) { page ->
                    PageCard(
                        page = page,
                        onClick = { onPageClick(page.id) },
                        onLongClick = { pagePendingDelete = page },
                    )
                }
            }
        }
    }

    if (showCreatePage && ownerId != null) {
        CreatePageDialog(
            onDismiss = { showCreatePage = false },
            onCreate = { title, ruling ->
                scope.launch { pageRepository.createPage(ownerId, subjectId, title, ruling) }
                showCreatePage = false
            },
        )
    }

    pagePendingDelete?.let { page ->
        AlertDialog(
            onDismissRequest = { pagePendingDelete = null },
            title = { Text("Delete \"${page.title}\"?") },
            text = { Text("This can't be undone.") },
            confirmButton = {
                Text(
                    "Delete",
                    modifier =
                        Modifier.clickable {
                            scope.launch { pageRepository.deletePage(page.id) }
                            pagePendingDelete = null
                        },
                    color = AppColors.penRed,
                )
            },
            dismissButton = {
                Text("Cancel", modifier = Modifier.clickable { pagePendingDelete = null })
            },
        )
    }
}

@Composable
private fun PageCard(
    page: PageEntity,
    onClick: () -> Unit,
    onLongClick: () -> Unit,
) {
    val fonts = appFontFamilies()
    AppCard(onClick = onClick, onLongClick = onLongClick, modifier = Modifier.fillMaxWidth()) {
        Column(modifier = Modifier.fillMaxWidth()) {
            Text(
                text = page.title,
                color = AppColors.ink0,
                fontFamily = fonts.display,
                fontSize = fluidSp(AppTypeScale.s0),
            )
            Text(
                text = relativeTimeLabel(page.updatedAt),
                modifier = Modifier.padding(top = 6.dp),
                color = AppColors.ink2,
                fontFamily = fonts.mono,
                fontSize = fluidSp(AppTypeScale.sMinus1),
            )
        }
    }
}

private fun relativeTimeLabel(updatedAt: Long): String {
    val diffMinutes = (currentTimeMillis() - updatedAt) / 60_000
    return when {
        diffMinutes < 1 -> "Just now"
        diffMinutes < 60 -> "$diffMinutes min ago"
        diffMinutes < 60 * 24 -> "${diffMinutes / 60}h ago"
        else -> "${diffMinutes / (60 * 24)}d ago"
    }
}
