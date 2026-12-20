package com.carlyonapps.lendrecord.feature.home

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.carlyonapps.lendrecord.core.designsystem.LendRecordColor
import com.carlyonapps.lendrecord.core.designsystem.LendRecordSpacing
import com.carlyonapps.lendrecord.domain.model.ActivityEntry
import com.carlyonapps.lendrecord.domain.model.ActivityType
import com.carlyonapps.lendrecord.domain.model.LoanRecord

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(
    viewModel: HomeViewModel,
    onViewLent: () -> Unit,
    onViewBorrowed: () -> Unit,
    onViewDueSoon: () -> Unit,
    onViewOverdue: () -> Unit,
    onLendSomething: () -> Unit,
    onBorrowSomething: () -> Unit,
    onAddPerson: () -> Unit,
    onOpenRecord: (String) -> Unit,
    onViewStatistics: () -> Unit = {},
) {
    val state by viewModel.uiState.collectAsState()

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(LendRecordSpacing.md),
        verticalArrangement = Arrangement.spacedBy(LendRecordSpacing.md),
    ) {
        item {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.Top) {
                Column {
                    Text("LendRecord", style = MaterialTheme.typography.headlineLarge, fontWeight = FontWeight.Bold)
                    Text(
                        "Here's what's out and about right now.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
                IconButton(onClick = onViewStatistics) { Icon(Icons.Default.BarChart, contentDescription = "Statistics") }
            }
        }

        item {
            Row(horizontalArrangement = Arrangement.spacedBy(LendRecordSpacing.sm)) {
                SummaryCard("Currently Lent", state.summary.currentlyLentCount, LendRecordColor.ProfessionalBlue, Modifier.weight(1f), onViewLent)
                SummaryCard("Currently Borrowed", state.summary.currentlyBorrowedCount, LendRecordColor.BrandTeal, Modifier.weight(1f), onViewBorrowed)
            }
        }
        item {
            Row(horizontalArrangement = Arrangement.spacedBy(LendRecordSpacing.sm)) {
                SummaryCard("Due Soon", state.summary.dueSoonCount, LendRecordColor.Warning, Modifier.weight(1f), onViewDueSoon)
                SummaryCard("Overdue", state.summary.overdueCount, LendRecordColor.Overdue, Modifier.weight(1f), onViewOverdue)
            }
        }

        item {
            Row(horizontalArrangement = Arrangement.spacedBy(LendRecordSpacing.sm)) {
                FilledTonalButton(onClick = onLendSomething, modifier = Modifier.weight(1f)) {
                    Icon(Icons.Default.Upload, null); Spacer(Modifier.width(6.dp)); Text("Lend Something")
                }
                FilledTonalButton(onClick = onBorrowSomething, modifier = Modifier.weight(1f)) {
                    Icon(Icons.Default.Download, null); Spacer(Modifier.width(6.dp)); Text("Borrow Something")
                }
            }
        }
        item {
            OutlinedButton(onClick = onAddPerson, modifier = Modifier.fillMaxWidth()) {
                Icon(Icons.Default.PersonAdd, null); Spacer(Modifier.width(6.dp)); Text("Add Person")
            }
        }

        if (state.overdue.isNotEmpty()) {
            item { SectionHeader("Overdue", LendRecordColor.Overdue) }
            items(state.overdue, key = { it.id }) { RecordRow(it, onClick = { onOpenRecord(it.id) }) }
        }
        if (state.dueSoon.isNotEmpty()) {
            item { SectionHeader("Due Soon", LendRecordColor.Warning) }
            items(state.dueSoon, key = { it.id }) { RecordRow(it, onClick = { onOpenRecord(it.id) }) }
        }
        if (state.dueSoon.isEmpty() && state.overdue.isEmpty() && !state.isLoading) {
            item {
                Text(
                    "Nothing due soon or overdue — you're all caught up.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }

        if (state.recentActivity.isNotEmpty()) {
            item { SectionHeader("Recent Activity", LendRecordColor.ProfessionalBlue) }
            items(state.recentActivity, key = { it.id }) { entry ->
                ActivityRow(entry, onClick = { entry.loanRecordId?.let(onOpenRecord) })
            }
        }
    }
}

@Composable
private fun ActivityRow(entry: ActivityEntry, onClick: () -> Unit) {
    ListItem(
        headlineContent = { Text(homeActivityDescription(entry)) },
        supportingContent = { Text(java.text.SimpleDateFormat("d MMM, h:mm a").format(java.util.Date(entry.timestamp))) },
        leadingContent = { Icon(homeActivityIcon(entry.type), contentDescription = null) },
        modifier = Modifier.clickable(enabled = entry.loanRecordId != null, onClick = onClick),
    )
}

/** Same per-type presentation as feature/records' ActivityTimeline, kept as
 *  its own small copy here rather than a new feature-to-feature dependency —
 *  feature/home has never depended on feature/records, and this is the only
 *  thing that would need it. Unlike that per-record timeline, these entries
 *  always carry [ActivityEntry.itemName] (this feed spans every record), so
 *  every row names what it's about. */
private fun homeActivityIcon(type: ActivityType) = when (type) {
    ActivityType.RECORD_CREATED -> Icons.Default.History
    ActivityType.ITEM_HANDED_OVER -> Icons.Default.History
    ActivityType.RETURN_DATE_CHANGED -> Icons.Default.Schedule
    ActivityType.REMINDER_CHANGED -> Icons.Default.NotificationsActive
    ActivityType.NOTES_UPDATED -> Icons.Default.NoteAlt
    ActivityType.PHOTO_ADDED -> Icons.Default.Image
    ActivityType.CONDITION_CHANGED -> Icons.Default.Edit
    ActivityType.ITEM_RETURNED -> Icons.Default.AssignmentReturn
    ActivityType.RECORD_REOPENED -> Icons.Default.Replay
    ActivityType.RECORD_ARCHIVED -> Icons.Default.Archive
    ActivityType.OTHER -> Icons.Default.CheckCircle
}

private fun homeActivityDescription(entry: ActivityEntry): String {
    val subject = entry.itemName?.let { "“$it”" } ?: "A record"
    return when (entry.type) {
        ActivityType.RECORD_CREATED -> "$subject created"
        ActivityType.ITEM_HANDED_OVER -> "$subject handed over"
        ActivityType.RETURN_DATE_CHANGED -> "Return date changed for $subject"
        ActivityType.REMINDER_CHANGED -> "Reminder changed for $subject"
        ActivityType.NOTES_UPDATED -> "Notes updated for $subject"
        ActivityType.PHOTO_ADDED -> "Photo added to $subject"
        ActivityType.CONDITION_CHANGED -> "Condition updated for $subject"
        ActivityType.ITEM_RETURNED -> "$subject marked as returned"
        ActivityType.RECORD_REOPENED -> "$subject reopened"
        ActivityType.RECORD_ARCHIVED -> "$subject archived"
        ActivityType.OTHER -> entry.newValue ?: "$subject updated"
    }
}

@Composable
private fun SummaryCard(label: String, count: Int, accent: Color, modifier: Modifier = Modifier, onClick: () -> Unit) {
    Card(modifier = modifier, onClick = onClick, shape = RoundedCornerShape(16.dp)) {
        Column(Modifier.padding(LendRecordSpacing.md)) {
            Text("$count", style = MaterialTheme.typography.headlineMedium, color = accent, fontWeight = FontWeight.Bold)
            Text(label, style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}

@Composable
private fun SectionHeader(title: String, accent: Color) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Box(Modifier.size(8.dp).background(accent, RoundedCornerShape(50)))
        Spacer(Modifier.width(8.dp))
        Text(title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
    }
}

@Composable
internal fun RecordRow(record: LoanRecord, onClick: () -> Unit) {
    ListItem(
        headlineContent = { Text(record.item.name) },
        supportingContent = { Text(record.person.name) },
        trailingContent = {
            record.expectedReturnDate?.let {
                Text(java.text.SimpleDateFormat("d MMM").format(java.util.Date(it)), style = MaterialTheme.typography.labelMedium)
            }
        },
        modifier = Modifier.clickable(onClick = onClick),
    )
}
