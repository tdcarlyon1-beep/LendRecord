package com.carlyonapps.lendrecord.feature.records

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import com.carlyonapps.lendrecord.core.designsystem.LendRecordSpacing
import com.carlyonapps.lendrecord.domain.model.LoanDirection
import java.text.SimpleDateFormat
import java.util.Date

/** Part 7 — every record's detail screen. PDF/QR/photo actions are Phase 4
 * follow-ups (see IMPLEMENTATION_STATUS.md); Edit / Mark Returned / Archive
 * are wired now since they're the core loop. */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RecordDetailScreen(
    viewModel: RecordDetailViewModel,
    onBack: () -> Unit,
    onMarkReturned: () -> Unit,
) {
    val record by viewModel.record.collectAsState()
    var showArchiveConfirm by remember { mutableStateOf(false) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(record?.item?.name ?: "Record") },
                navigationIcon = { TextButton(onClick = onBack) { Text("Back") } },
            )
        }
    ) { padding ->
        val r = record ?: run {
            Box(Modifier.fillMaxSize().padding(padding), contentAlignment = androidx.compose.ui.Alignment.Center) { CircularProgressIndicator() }
            return@Scaffold
        }

        Column(Modifier.fillMaxSize().padding(padding).padding(LendRecordSpacing.md).verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(LendRecordSpacing.sm)) {
            AssistChip(onClick = {}, label = { Text(r.status.name.replace('_', ' ')) })
            Text(r.item.name, style = MaterialTheme.typography.headlineMedium)
            Text(
                if (r.direction == LoanDirection.LENT) "Lent to ${r.person.name}" else "Borrowed from ${r.person.name}",
                style = MaterialTheme.typography.titleMedium,
            )
            DetailRow("Start date", SimpleDateFormat("d MMM yyyy").format(Date(r.startDate)))
            r.expectedReturnDate?.let { DetailRow("Expected return", SimpleDateFormat("d MMM yyyy").format(Date(it))) }
            DetailRow("Condition at handover", r.conditionAtHandover.name.lowercase().replaceFirstChar { it.uppercase() })
            r.item.brand?.let { DetailRow("Brand", it) }
            r.item.model?.let { DetailRow("Model", it) }
            r.item.serialNumber?.let { DetailRow("Serial number", it) }
            r.item.estimatedValue?.let { DetailRow("Estimated value", it.toString()) }
            r.item.description?.let { DetailRow("Description", it) }
            r.handoverNotes?.let { DetailRow("Notes", it) }
            if (r.accessories.isNotEmpty()) {
                Text("Accessories", style = MaterialTheme.typography.titleSmall)
                r.accessories.forEach { Text("• ${it.name}" + if (it.isReturned) " (returned)" else "") }
            }

            Spacer(Modifier.height(LendRecordSpacing.md))
            if (r.status.name != "RETURNED" && r.status.name != "ARCHIVED") {
                Button(onClick = onMarkReturned, modifier = Modifier.fillMaxWidth()) { Text("Mark as Returned") }
            }
            OutlinedButton(onClick = { showArchiveConfirm = true }, modifier = Modifier.fillMaxWidth()) { Text("Archive") }
        }
    }

    if (showArchiveConfirm) {
        AlertDialog(
            onDismissRequest = { showArchiveConfirm = false },
            title = { Text("Archive this record?") },
            text = { Text("Archived records are hidden from your active lists but kept in full, with their history, so nothing is lost.") },
            confirmButton = { TextButton(onClick = { viewModel.archive(); showArchiveConfirm = false; onBack() }) { Text("Archive") } },
            dismissButton = { TextButton(onClick = { showArchiveConfirm = false }) { Text("Cancel") } },
        )
    }
}

@Composable
private fun DetailRow(label: String, value: String) {
    Row(Modifier.fillMaxWidth()) {
        Text(label, modifier = Modifier.weight(1f), color = MaterialTheme.colorScheme.onSurfaceVariant)
        Text(value, modifier = Modifier.weight(1f))
    }
}
