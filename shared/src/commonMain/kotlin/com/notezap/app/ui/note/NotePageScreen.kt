package com.notezap.app.ui.note

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.notezap.app.AppInfo
import com.notezap.app.data.PageRepository
import com.notezap.app.data.Ruling
import com.notezap.app.data.toElements
import com.notezap.app.page.DemoPageContent
import com.notezap.app.page.LayoutEngine
import com.notezap.app.theme.AppColors
import com.notezap.app.theme.AppSpacing
import com.notezap.app.theme.AppTypeScale
import com.notezap.app.theme.appFontFamilies
import com.notezap.app.theme.fluidDp
import com.notezap.app.theme.fluidSp
import com.notezap.app.ui.components.BackButton
import com.notezap.app.ui.components.IconTile
import com.notezap.app.ui.components.PaperSurface
import com.notezap.app.ui.icons.AppIcons
import kotlinx.coroutines.launch
import org.koin.compose.koinInject

@Composable
fun NotePageScreen(
    pageId: String,
    onBack: () -> Unit,
    pageRepository: PageRepository = koinInject(),
) {
    val fonts = appFontFamilies()
    val scope = rememberCoroutineScope()
    val page by remember(pageId) { pageRepository.observePage(pageId) }.collectAsState(initial = null)
    val currentPage = page

    if (currentPage == null) {
        Box(modifier = Modifier.fillMaxSize().background(AppColors.paper1))
        return
    }

    val savedElements = remember(currentPage.elementsJson) { currentPage.elementsJson.toElements() }
    var showSample by remember { mutableStateOf(false) }
    val rawElements = if (showSample) DemoPageContent.elements() else savedElements
    val laidOutElements = remember(rawElements) { LayoutEngine.layout(rawElements) }

    Box(modifier = Modifier.fillMaxSize().background(AppColors.paper1)) {
        Column(
            modifier =
                Modifier
                    .fillMaxSize()
                    .padding(horizontal = fluidDp(AppSpacing.margin))
                    .padding(top = 44.dp, bottom = 24.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                BackButton(onBack)
                RulingToggle(
                    ruling = currentPage.ruling,
                    onSelect = { ruling -> scope.launch { pageRepository.setRuling(pageId, ruling) } },
                )
                if (AppInfo.SHOW_UNFINISHED) {
                    IconTile(icon = AppIcons.MoreHorizontal, contentDescription = "More options", onClick = {})
                } else {
                    // Same width as the back button, so the toggle stays centred.
                    Spacer(modifier = Modifier.size(44.dp))
                }
            }

            if (currentPage.provenanceJson != null) {
                Row(
                    modifier = Modifier.padding(top = 12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Icon(
                        imageVector = AppIcons.Sparkle,
                        contentDescription = null,
                        tint = AppColors.ink2,
                        modifier = Modifier.height(16.dp),
                    )
                    Text(
                        text = "Drafted by AI",
                        color = AppColors.ink2,
                        fontFamily = fonts.mono,
                        fontSize = fluidSp(AppTypeScale.sMinus1),
                    )
                }
            }
            if (savedElements.isEmpty()) {
                Text(
                    text =
                        if (showSample) {
                            "This is a sample, not your notes."
                        } else {
                            "Empty page. Typing and drawing are not built yet."
                        },
                    modifier = Modifier.padding(top = 12.dp),
                    color = AppColors.ink2,
                    fontFamily = fonts.mono,
                    fontSize = fluidSp(AppTypeScale.sMinus1),
                )
                Box(
                    modifier = Modifier.heightIn(min = 44.dp).clickable { showSample = !showSample },
                    contentAlignment = Alignment.CenterStart,
                ) {
                    Text(
                        text = if (showSample) "Hide the sample" else "Show a sample page",
                        color = AppColors.penBlue,
                        fontFamily = fonts.body,
                        fontSize = fluidSp(AppTypeScale.s0),
                    )
                }
            }

            PaperSurface(
                modifier = Modifier.fillMaxWidth().weight(1f).padding(top = 10.dp),
            ) {
                PageCanvas(elements = laidOutElements, ruling = currentPage.ruling, modifier = Modifier.fillMaxSize())
            }
        }
    }
}

@Composable
private fun RulingToggle(
    ruling: Ruling,
    onSelect: (Ruling) -> Unit,
) {
    val fonts = appFontFamilies()
    Row(
        modifier =
            Modifier
                .background(AppColors.paper0, RoundedCornerShape(12.dp))
                .padding(2.dp),
        horizontalArrangement = Arrangement.spacedBy(4.dp),
    ) {
        Ruling.entries.forEach { option ->
            val selected = option == ruling
            Box(
                modifier =
                    Modifier
                        .height(44.dp)
                        .clickable { onSelect(option) }
                        .background(if (selected) AppColors.ink0 else Color.Transparent, RoundedCornerShape(9.dp))
                        .padding(horizontal = 16.dp),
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
}
