package com.notezap.app.ui.settings

import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.notezap.app.AppInfo
import com.notezap.app.auth.AuthRepository
import com.notezap.app.auth.authCatching
import com.notezap.app.auth.deleteAccount
import com.notezap.app.data.PageRepository
import com.notezap.app.data.SubjectRepository
import com.notezap.app.theme.AppColors
import com.notezap.app.theme.AppEasing
import com.notezap.app.theme.AppMotion
import com.notezap.app.theme.AppShape
import com.notezap.app.theme.AppSpacing
import com.notezap.app.theme.AppTypeScale
import com.notezap.app.theme.appFontFamilies
import com.notezap.app.theme.fluidDp
import com.notezap.app.theme.fluidSp
import com.notezap.app.ui.components.AppButton
import com.notezap.app.ui.components.AppButtonVariant
import com.notezap.app.ui.components.AppCard
import com.notezap.app.ui.components.BackButton
import com.notezap.app.ui.icons.AppIcons
import kotlinx.coroutines.launch
import org.koin.compose.koinInject

@Composable
fun SettingsScreen(
    onBack: () -> Unit,
    authRepository: AuthRepository = koinInject(),
    pageRepository: PageRepository = koinInject(),
    subjectRepository: SubjectRepository = koinInject(),
) {
    val fonts = appFontFamilies()
    val scope = rememberCoroutineScope()
    val user by authRepository.currentUser.collectAsState(initial = null)
    var confirmDelete by remember { mutableStateOf(false) }
    var isDeleting by remember { mutableStateOf(false) }
    var deleteError by remember { mutableStateOf<String?>(null) }

    fun logOut() {
        scope.launch {
            authCatching { authRepository.signOut() }
        }
    }

    fun deleteEverything() {
        val userId = user?.uid ?: return
        if (isDeleting) return
        isDeleting = true
        deleteError = null
        scope.launch {
            authCatching { deleteAccount(userId, authRepository, pageRepository, subjectRepository) }
                .onFailure { deleteError = it.message ?: "Could not delete the account" }
            isDeleting = false
        }
    }

    var aiDrafts by remember { mutableStateOf(true) }
    var reminders by remember { mutableStateOf(true) }
    var syncAcrossDevices by remember { mutableStateOf(true) }
    var keepOffline by remember { mutableStateOf(false) }
    var defaultPage by remember { mutableStateOf("Lined") }
    var theme by remember { mutableStateOf("Paper") }
    var defaultPen by remember { mutableStateOf("Blue") }

    val inkOptions =
        listOf(
            "Blue" to AppColors.penBlue,
            "Red" to AppColors.penRed,
            "Green" to AppColors.penGreen,
            "Charcoal" to AppColors.ink0,
        )

    val groups =
        listOf(
            SettingsGroup(
                "Account",
                AppColors.lavender,
                listOf(
                    SettingsRow.Link("Profile", "Name, photo, college"),
                    SettingsRow.Link("Email and password"),
                    SettingsRow.Link("Linked sign-in", value = "Google"),
                    SettingsRow.Link("Plan", value = "Free"),
                ),
            ),
            SettingsGroup(
                "Notebook",
                AppColors.butter,
                listOf(
                    SettingsRow.Segmented("Default page", listOf("Lined", "Blank"), defaultPage) { defaultPage = it },
                    SettingsRow.Segmented("Theme", listOf("Paper", "Night"), theme) { theme = it },
                    SettingsRow.Swatch("Default pen", inkOptions, defaultPen) { defaultPen = it },
                    SettingsRow.Link("Handwriting style", value = "Caveat"),
                    SettingsRow.Link("Text size", value = "Medium"),
                ),
            ),
            SettingsGroup(
                "AI and study",
                AppColors.sage,
                listOf(
                    SettingsRow.Toggle("AI drafts new pages", "Turns lecture text into handwritten notes", aiDrafts) {
                        aiDrafts = !aiDrafts
                    },
                    SettingsRow.Link("AI note style", value = "Concise"),
                    SettingsRow.Toggle("Revision reminders", "Nudges before exam dates", reminders) {
                        reminders = !reminders
                    },
                    SettingsRow.Link("Exam dates"),
                ),
            ),
            SettingsGroup(
                "Storage and sync",
                AppColors.teal,
                listOf(
                    SettingsRow.Toggle("Sync across devices", checked = syncAcrossDevices) {
                        syncAcrossDevices = !syncAcrossDevices
                    },
                    SettingsRow.Toggle("Keep notebooks offline", checked = keepOffline) {
                        keepOffline = !keepOffline
                    },
                    SettingsRow.Meter("Storage", "[used] of [total]", 0.38f),
                    SettingsRow.Link("Export notes", "PDF or images"),
                    SettingsRow.Link("Import from PDF or photos"),
                ),
            ),
            SettingsGroup(
                "Privacy and policies",
                AppColors.blue,
                listOf(
                    SettingsRow.Link("How AI uses your notes"),
                    SettingsRow.Link("Data and permissions"),
                    SettingsRow.Link("Privacy policy"),
                    SettingsRow.Link("Terms of service"),
                    SettingsRow.Link("Open-source licences"),
                ),
            ),
            SettingsGroup(
                "Help",
                AppColors.amber,
                listOf(
                    SettingsRow.Link("Help centre"),
                    SettingsRow.Link("Send feedback"),
                    SettingsRow.Link("Rate the app"),
                ),
            ),
        )

    Box(modifier = Modifier.fillMaxSize().background(AppColors.paper1)) {
        Column(
            modifier =
                Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = fluidDp(AppSpacing.margin))
                    .padding(top = 44.dp, bottom = 40.dp),
            verticalArrangement = Arrangement.spacedBy(fluidDp(AppSpacing.sp5)),
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(fluidDp(AppSpacing.gutter)),
            ) {
                BackButton(onBack)
                Text(
                    "Settings",
                    color = AppColors.ink0,
                    fontFamily = fonts.display,
                    fontSize = fluidSp(AppTypeScale.s4),
                )
            }

            ProfileCard(displayName = user?.displayName, email = user?.email)

            if (AppInfo.SHOW_UNFINISHED) groups.forEach { group -> SettingsGroupSection(group) }

            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                AppButton(
                    text = "Log out",
                    onClick = ::logOut,
                    variant = AppButtonVariant.Secondary,
                    modifier = Modifier.fillMaxWidth().height(56.dp),
                )
                deleteError?.let {
                    Text(it, color = AppColors.penRed, fontFamily = fonts.body, fontSize = fluidSp(AppTypeScale.s0))
                }
                Text(
                    text = if (isDeleting) "Deleting account…" else "Delete account",
                    modifier =
                        Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .clickable { confirmDelete = true },
                    color = AppColors.penRed,
                    fontFamily = fonts.body,
                    fontSize = fluidSp(AppTypeScale.s0),
                    textAlign = TextAlign.Center,
                )
                if (AppInfo.SHOW_UNFINISHED) {
                    Text(
                        text = "Version [0.0.0]",
                        modifier = Modifier.fillMaxWidth(),
                        color = AppColors.ink2,
                        fontFamily = fonts.mono,
                        fontSize = fluidSp(AppTypeScale.sMinus1),
                        textAlign = TextAlign.Center,
                    )
                }
            }
        }
    }

    if (confirmDelete) {
        AlertDialog(
            onDismissRequest = { confirmDelete = false },
            title = { Text("Delete your account?") },
            text = { Text("This deletes your sign-in and all your notes on this phone. This can't be undone.") },
            confirmButton = {
                Text(
                    "Delete",
                    modifier =
                        Modifier.clickable {
                            confirmDelete = false
                            deleteEverything()
                        },
                    color = AppColors.penRed,
                )
            },
            dismissButton = {
                Text("Cancel", modifier = Modifier.clickable { confirmDelete = false })
            },
        )
    }
}

@Composable
private fun ProfileCard(
    displayName: String?,
    email: String?,
) {
    val fonts = appFontFamilies()
    val name = displayName?.takeIf { it.isNotBlank() } ?: "Your profile"
    AppCard(modifier = Modifier.fillMaxWidth()) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(14.dp)) {
            Box(
                modifier = Modifier.size(56.dp).background(AppColors.lavender, CircleShape),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    name.first().uppercase(),
                    color = AppColors.ink0,
                    fontFamily = fonts.handwriting,
                    fontSize = fluidSp(AppTypeScale.s2),
                )
            }
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    name,
                    color = AppColors.ink0,
                    fontFamily = fonts.display,
                    fontSize = fluidSp(AppTypeScale.s1),
                )
                Text(
                    email.orEmpty(),
                    color = AppColors.ink2,
                    fontFamily = fonts.mono,
                    fontSize = fluidSp(AppTypeScale.sMinus1),
                )
            }
            Box(
                modifier =
                    Modifier
                        .border(AppShape.borderWidth, AppColors.ink0, RoundedCornerShape(999.dp))
                        .background(AppColors.butter, RoundedCornerShape(999.dp))
                        .padding(horizontal = 10.dp, vertical = 3.dp),
            ) {
                Text("Free", color = AppColors.ink0, fontFamily = fonts.mono, fontSize = 12.sp)
            }
        }
    }
}

@Composable
private fun SettingsGroupSection(group: SettingsGroup) {
    val fonts = appFontFamilies()
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            Box(
                modifier =
                    Modifier
                        .size(14.dp)
                        .border(AppShape.borderWidth, AppColors.ink0, RoundedCornerShape(4.dp))
                        .background(group.tint, RoundedCornerShape(4.dp)),
            )
            Text(group.title, color = AppColors.ink0, fontFamily = fonts.display, fontSize = fluidSp(AppTypeScale.s1))
        }
        Column(
            modifier =
                Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(AppShape.radiusMedium))
                    .border(AppShape.borderWidth, AppColors.ink0, RoundedCornerShape(AppShape.radiusMedium))
                    .background(AppColors.paper0),
        ) {
            group.rows.forEachIndexed { index, row ->
                if (index > 0) {
                    Box(modifier = Modifier.fillMaxWidth().height(2.dp).background(AppColors.paper3))
                }
                SettingsRowContent(row)
            }
        }
    }
}

@Composable
private fun SettingsRowContent(row: SettingsRow) {
    val fonts = appFontFamilies()
    Row(
        modifier = Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(row.label, color = AppColors.ink0, fontFamily = fonts.body, fontSize = fluidSp(AppTypeScale.s0))
            row.sub?.let {
                Text(it, color = AppColors.ink2, fontFamily = fonts.mono, fontSize = 12.sp)
            }
        }
        when (row) {
            is SettingsRow.Link ->
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    row.value?.let {
                        Text(
                            it,
                            color = AppColors.ink2,
                            fontFamily = fonts.mono,
                            fontSize = fluidSp(AppTypeScale.sMinus1),
                        )
                    }
                    Icon(
                        imageVector = AppIcons.ChevronRight,
                        contentDescription = null,
                        tint = AppColors.ink0,
                        modifier = Modifier.size(18.dp),
                    )
                }
            is SettingsRow.Toggle -> ToggleSwitch(checked = row.checked, onToggle = row.onToggle)
            is SettingsRow.Segmented -> SegmentedControl(row)
            is SettingsRow.Swatch -> SwatchPicker(row)
            is SettingsRow.Meter -> MeterIndicator(row)
        }
    }
}

@Composable
private fun ToggleSwitch(
    checked: Boolean,
    onToggle: () -> Unit,
) {
    val knobOffset by animateDpAsState(if (checked) 26.dp else 0.dp, tween(AppMotion.STATE_MS, easing = AppEasing))
    val trackColor = if (checked) AppColors.penGreen else AppColors.paper2
    Box(
        modifier =
            Modifier
                .size(width = 56.dp, height = 44.dp)
                .clickable(onClick = onToggle),
        contentAlignment = Alignment.CenterStart,
    ) {
        Box(
            modifier =
                Modifier
                    .width(56.dp)
                    .height(30.dp)
                    .border(AppShape.borderWidth, AppColors.ink0, RoundedCornerShape(999.dp))
                    .background(trackColor, RoundedCornerShape(999.dp)),
        )
        Box(
            modifier =
                Modifier
                    .padding(start = 5.dp + knobOffset, top = 5.dp)
                    .size(20.dp)
                    .border(AppShape.borderWidth, AppColors.ink0, CircleShape)
                    .background(AppColors.paper0, CircleShape),
        )
    }
}

@Composable
private fun SegmentedControl(row: SettingsRow.Segmented) {
    val fonts = appFontFamilies()
    Row(
        modifier =
            Modifier
                .border(AppShape.borderWidth, AppColors.ink0, RoundedCornerShape(10.dp))
                .background(AppColors.paper1, RoundedCornerShape(10.dp))
                .padding(2.dp),
        horizontalArrangement = Arrangement.spacedBy(2.dp),
    ) {
        row.options.forEach { option ->
            val selected = option == row.selected
            Box(
                modifier =
                    Modifier
                        .height(40.dp)
                        .clip(RoundedCornerShape(8.dp))
                        .background(if (selected) AppColors.ink0 else Color.Transparent)
                        .clickable { row.onSelect(option) }
                        .padding(horizontal = 8.dp),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    text = option,
                    color = if (selected) AppColors.paper0 else AppColors.ink0,
                    fontFamily = fonts.mono,
                    fontSize = 12.sp,
                )
            }
        }
    }
}

@Composable
private fun SwatchPicker(row: SettingsRow.Swatch) {
    Row(horizontalArrangement = Arrangement.spacedBy(2.dp)) {
        row.options.forEach { (name, color) ->
            val selected = name == row.selected
            Box(
                modifier = Modifier.size(44.dp).clickable { row.onSelect(name) },
                contentAlignment = Alignment.Center,
            ) {
                Box(
                    modifier =
                        Modifier
                            .size(26.dp)
                            .then(
                                if (selected) {
                                    Modifier
                                        .border(3.dp, AppColors.paper0, CircleShape)
                                        .border(5.dp, AppColors.ink0, CircleShape)
                                } else {
                                    Modifier
                                },
                            )
                            .background(color, CircleShape),
                )
            }
        }
    }
}

@Composable
private fun MeterIndicator(row: SettingsRow.Meter) {
    val fonts = appFontFamilies()
    Column(horizontalAlignment = Alignment.End, verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Box(
            modifier =
                Modifier
                    .width(96.dp)
                    .height(10.dp)
                    .clip(RoundedCornerShape(999.dp))
                    .border(AppShape.borderWidth, AppColors.ink0, RoundedCornerShape(999.dp))
                    .background(AppColors.paper1),
        ) {
            Box(
                modifier =
                    Modifier
                        .fillMaxHeight()
                        .fillMaxWidth(row.fraction)
                        .background(AppColors.teal),
            )
        }
        Text(row.value, color = AppColors.ink2, fontFamily = fonts.mono, fontSize = 12.sp)
    }
}
