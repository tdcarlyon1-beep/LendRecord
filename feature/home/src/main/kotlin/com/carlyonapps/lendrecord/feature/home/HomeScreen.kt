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
