package com.carlyonapps.lendrecord.feature.lent

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.carlyonapps.lendrecord.core.designsystem.LendRecordSpacing

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun LentScreen(viewModel: LentViewModel, onOpenRecord: (String) -> Unit) {
    val records by viewModel.uiState.collectAsState()
    var query by remember { mutableStateOf("") }

    Column(Modifier.fillMaxSize().padding(LendRecordSpacing.md)) {
        Text("Items I Have Lent", style = MaterialTheme.typography.headlineMedium)
        Spacer(Modifier.height(LendRecordSpacing.sm))

        OutlinedTextField(
            value = query,
            onValueChange = { query = it; viewModel.setQuery(it) },
            placeholder = { Text("Search lent items or people") },
            singleLine = true,
            modifier = Modifier.fillMaxWidth(),
        )
        Spacer(Modifier.height(LendRecordSpacing.sm))

        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            RecordFilter.values().forEach { f ->
                FilterChip(selected = false, onClick = { viewModel.setFilter(f) }, label = { Text(f.name.replace('_', ' ').lowercase().replaceFirstChar { it.uppercase() }) })
            }
        }
        Spacer(Modifier.height(LendRecordSpacing.sm))

        if (records.isEmpty()) {
            Box(Modifier.fillMaxSize(), contentAlignment = androidx.compose.ui.Alignment.Center) {
                Text("Nothing lent out yet. Tap \"Lend Something\" from Home to get started.", textAlign = androidx.compose.ui.text.style.TextAlign.Center)
            }
        } else {
            LazyColumn(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                items(records, key = { it.id }) { record ->
                    LentRecordRow(record, onClick = { onOpenRecord(record.id) })
                }
            }
        }
    }
}

@Composable
private fun LentRecordRow(record: com.carlyonapps.lendrecord.domain.model.LoanRecord, onClick: () -> Unit) {
    ListItem(
        headlineContent = { Text(record.item.name) },
        supportingContent = { Text("Lent to " + record.person.name) },
        trailingContent = {
            record.expectedReturnDate?.let {
                Text(java.text.SimpleDateFormat("d MMM").format(java.util.Date(it)), style = MaterialTheme.typography.labelMedium)
            }
        },
        modifier = Modifier.clickable(onClick = onClick),
    )
}
