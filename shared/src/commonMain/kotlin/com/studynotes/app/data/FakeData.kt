package com.studynotes.app.data

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import com.studynotes.app.theme.AppColors
import com.studynotes.app.ui.icons.AppIcons

/**
 * M2 fake data: stands in for the Room-backed subjects/pages of M4. Shape is
 * deliberately UI-only (not the full [Subject]/[Page] persistence model from
 * docs/BRIEF.md section 5) since this milestone has no data layer yet.
 */
data class SubjectUi(
    val id: String,
    val name: String,
    val icon: ImageVector,
    val tint: Color,
    val noteCountLabel: String,
    val extraLabel: String? = null,
    val isNew: Boolean = false,
)

data class PageUi(
    val id: String,
    val title: String,
    val dateLabel: String,
    val syncStatus: SyncStatus,
)

enum class SyncStatus(val label: String) {
    SAVED_ON_DEVICE("Saved on device"),
    SYNCING("Syncing"),
    SYNCED("Synced"),
    SYNC_FAILED("Sync failed"),
}

object FakeData {
    val subjects =
        listOf(
            SubjectUi("unsorted", "Unsorted", AppIcons.SubjectUnsorted, AppColors.sage, "1 note"),
            SubjectUi("ml", "Machine Learning", AppIcons.SubjectMl, AppColors.blue, "32 notes"),
            SubjectUi("dbms", "DBMS", AppIcons.SubjectDbms, AppColors.butter, "18 notes", "2 folders"),
            SubjectUi("os", "Operating Systems", AppIcons.SubjectOs, AppColors.lavender, "24 notes"),
            SubjectUi("algo", "Algorithms", AppIcons.SubjectAlgorithms, AppColors.teal, "11 notes", isNew = true),
            SubjectUi("iot", "IoT", AppIcons.SubjectIot, AppColors.amber, "7 notes"),
        )

    fun pagesFor(subjectId: String): List<PageUi> =
        when (subjectId) {
            "unsorted" ->
                listOf(PageUi("p1", "Untitled note", "Today", SyncStatus.SYNCED))
            "ml" ->
                listOf(
                    PageUi("p1", "Gradient descent", "Yesterday", SyncStatus.SYNCED),
                    PageUi("p2", "Backpropagation", "2 days ago", SyncStatus.SYNCED),
                    PageUi("p3", "Convolutional nets", "1 week ago", SyncStatus.SYNC_FAILED),
                )
            "dbms" ->
                listOf(
                    PageUi("p1", "Normalization forms", "3 hours ago", SyncStatus.SYNCING),
                    PageUi("p2", "Joins and indexing", "Yesterday", SyncStatus.SYNCED),
                    PageUi("p3", "Transactions and ACID", "3 days ago", SyncStatus.SYNCED),
                )
            "os" ->
                listOf(
                    PageUi("p1", "Process scheduling", "Today", SyncStatus.SAVED_ON_DEVICE),
                    PageUi("p2", "Deadlocks", "4 days ago", SyncStatus.SYNCED),
                )
            "algo" ->
                listOf(PageUi("p1", "Dynamic programming", "Today", SyncStatus.SYNCED))
            "iot" ->
                listOf(PageUi("p1", "MQTT basics", "1 week ago", SyncStatus.SYNCED))
            else -> emptyList()
        }
}
