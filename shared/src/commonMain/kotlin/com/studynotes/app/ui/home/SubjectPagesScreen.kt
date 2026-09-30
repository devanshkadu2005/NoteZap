package com.studynotes.app.ui.home

import androidx.compose.foundation.background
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.studynotes.app.data.PageUi
import com.studynotes.app.data.SyncStatus
import com.studynotes.app.theme.AppColors
import com.studynotes.app.theme.AppSpacing
import com.studynotes.app.theme.AppTypeScale
import com.studynotes.app.theme.appFontFamilies
import com.studynotes.app.theme.fluidDp
import com.studynotes.app.theme.fluidSp
import com.studynotes.app.ui.components.AppCard
import com.studynotes.app.ui.components.BackButton

/**
 * No design file for this screen — built in the established style per the
 * brief's Home section: "page cards with title, date, sync status".
 */
@Composable
fun SubjectPagesScreen(
    subjectName: String,
    pages: List<PageUi>,
    onBack: () -> Unit,
    onPageClick: (String) -> Unit,
) {
    val fonts = appFontFamilies()

    Box(modifier = Modifier.fillMaxSize().background(AppColors.paper1)) {
        Column(
            modifier =
                Modifier
                    .fillMaxSize()
                    .padding(horizontal = fluidDp(AppSpacing.margin))
                    .padding(top = 44.dp),
        ) {
            Row(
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

            LazyColumn(
                modifier = Modifier.fillMaxWidth().padding(top = fluidDp(AppSpacing.sp5)),
                verticalArrangement = Arrangement.spacedBy(fluidDp(AppSpacing.sp3)),
            ) {
                items(pages) { page ->
                    PageCard(page = page, onClick = { onPageClick(page.id) })
                }
            }
        }
    }
}

@Composable
private fun PageCard(
    page: PageUi,
    onClick: () -> Unit,
) {
    val fonts = appFontFamilies()
    AppCard(onClick = onClick, modifier = Modifier.fillMaxWidth()) {
        Column(modifier = Modifier.fillMaxWidth()) {
            Text(
                text = page.title,
                color = AppColors.ink0,
                fontFamily = fonts.display,
                fontSize = fluidSp(AppTypeScale.s0),
            )
            Row(
                modifier = Modifier.padding(top = 6.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                Text(
                    text = page.dateLabel,
                    color = AppColors.ink2,
                    fontFamily = fonts.mono,
                    fontSize = fluidSp(AppTypeScale.sMinus1),
                )
                Text("·", color = AppColors.ink2, fontFamily = fonts.mono, fontSize = fluidSp(AppTypeScale.sMinus1))
                Box(modifier = Modifier.size(6.dp).background(page.syncStatus.dotColor(), CircleShape))
                Text(
                    text = page.syncStatus.label,
                    color = AppColors.ink2,
                    fontFamily = fonts.mono,
                    fontSize = fluidSp(AppTypeScale.sMinus1),
                )
            }
        }
    }
}

private fun SyncStatus.dotColor(): Color =
    when (this) {
        SyncStatus.SAVED_ON_DEVICE -> AppColors.ink2
        SyncStatus.SYNCING -> AppColors.amber
        SyncStatus.SYNCED -> AppColors.teal
        SyncStatus.SYNC_FAILED -> AppColors.penRed
    }
