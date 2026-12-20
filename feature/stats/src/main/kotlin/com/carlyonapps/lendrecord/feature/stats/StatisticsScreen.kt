package com.carlyonapps.lendrecord.feature.stats

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.carlyonapps.lendrecord.core.designsystem.LendRecordColor
import com.carlyonapps.lendrecord.core.designsystem.LendRecordSpacing
import com.carlyonapps.lendrecord.domain.model.StatisticsSummary
import java.text.NumberFormat
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun StatisticsScreen(viewModel: StatisticsViewModel, onBack: () -> Unit = {}) {
    val summary by viewModel.summary.collectAsState()
    val isLoading by viewModel.isLoading.collectAsState()

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Statistics") },
                navigationIcon = { TextButton(onClick = onBack) { Text("Back") } },
                actions = {
                    IconButton(onClick = viewModel::refresh) { Icon(Icons.Default.Refresh, contentDescription = "Refresh") }
                },
            )
        }
    ) { padding ->
        Box(Modifier.fillMaxSize().padding(padding)) {
            val s = summary
            when {
                isLoading && s == null -> CircularProgressIndicator(Modifier.align(Alignment.Center))
                s == null -> Text("Couldn't load statistics", Modifier.align(Alignment.Center))
                s.totalRecordsAllTime == 0 -> EmptyState(Modifier.align(Alignment.Center))
                else -> StatisticsContent(s)
            }
        }
    }
}

@Composable
private fun EmptyState(modifier: Modifier = Modifier) {
    Column(modifier.padding(LendRecordSpacing.lg), horizontalAlignment = Alignment.CenterHorizontally) {
        Icon(Icons.Default.BarChart, contentDescription = null, tint = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.size(48.dp))
        Spacer(Modifier.height(LendRecordSpacing.sm))
        Text("Nothing to show yet", style = MaterialTheme.typography.titleMedium)
        Spacer(Modifier.height(4.dp))
        Text(
            "Lend or borrow your first item and your stats will start building up here.",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}

@Composable
private fun StatisticsContent(s: StatisticsSummary) {
    val currencyFormat = remember(s.estimatedValueLentOut) { NumberFormat.getCurrencyInstance(Locale.UK) }

    Column(
        Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(LendRecordSpacing.md),
        verticalArrangement = Arrangement.spacedBy(LendRecordSpacing.md),
    ) {
        Row(horizontalArrangement = Arrangement.spacedBy(LendRecordSpacing.sm)) {
            StatCard("Currently lent", s.currentlyLentCount.toString(), Icons.Default.Upload, LendRecordColor.ProfessionalBlue, Modifier.weight(1f))
            StatCard("Currently borrowed", s.currentlyBorrowedCount.toString(), Icons.Default.Download, LendRecordColor.BrandTeal, Modifier.weight(1f))
        }
        Row(horizontalArrangement = Arrangement.spacedBy(LendRecordSpacing.sm)) {
            StatCard("Overdue now", s.currentlyOverdueCount.toString(), Icons.Default.Warning, LendRecordColor.Overdue, Modifier.weight(1f))
            StatCard(
                "Value lent out",
                if (s.estimatedValueLentOut > 0) currencyFormat.format(s.estimatedValueLentOut) else "—",
                Icons.Default.AttachMoney, LendRecordColor.Success, Modifier.weight(1f),
            )
        }

        ElevatedCard(Modifier.fillMaxWidth()) {
            Column(Modifier.padding(LendRecordSpacing.md), verticalArrangement = Arrangement.spacedBy(LendRecordSpacing.sm)) {
                Text("All-time activity", style = MaterialTheme.typography.titleMedium)
                DetailRow("Total records", s.totalRecordsAllTime.toString())
                DetailRow("Lent out", s.totalLentAllTime.toString())
                DetailRow("Borrowed", s.totalBorrowedAllTime.toString())
                DetailRow("Returned", s.totalReturnedCount.toString())
            }
        }

        val onTimeRate = s.onTimeReturnRate
        if (onTimeRate != null) {
            ElevatedCard(Modifier.fillMaxWidth()) {
                Column(Modifier.padding(LendRecordSpacing.md), verticalArrangement = Arrangement.spacedBy(LendRecordSpacing.sm)) {
                    Text("On-time return rate", style = MaterialTheme.typography.titleMedium)
                    val percent = (onTimeRate * 100).toInt()
                    LinearProgressIndicator(
                        progress = { onTimeRate },
                        modifier = Modifier.fillMaxWidth().height(8.dp),
                        color = if (percent >= 80) LendRecordColor.Success else if (percent >= 50) LendRecordColor.Warning else LendRecordColor.Overdue,
                    )
                    Text(
                        "$percent% returned on time (${s.returnedOnTimeCount} of ${s.totalReturnedCount})",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
        }

        if (s.topPeople.isNotEmpty()) {
            ElevatedCard(Modifier.fillMaxWidth()) {
                Column(Modifier.padding(LendRecordSpacing.md), verticalArrangement = Arrangement.spacedBy(LendRecordSpacing.sm)) {
                    Text("Most frequent", style = MaterialTheme.typography.titleMedium)
                    s.topPeople.forEach { person ->
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text(person.personName)
                            Text("${person.loanCount} record" + if (person.loanCount == 1) "" else "s", fontWeight = FontWeight.Medium)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun StatCard(label: String, value: String, icon: androidx.compose.ui.graphics.vector.ImageVector, tint: Color, modifier: Modifier = Modifier) {
    ElevatedCard(modifier) {
        Column(Modifier.padding(LendRecordSpacing.md)) {
            Icon(icon, contentDescription = null, tint = tint)
            Spacer(Modifier.height(8.dp))
            Text(value, style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
            Text(label, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}

@Composable
private fun DetailRow(label: String, value: String) {
    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
        Text(label, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Text(value, fontWeight = FontWeight.Medium)
    }
}
