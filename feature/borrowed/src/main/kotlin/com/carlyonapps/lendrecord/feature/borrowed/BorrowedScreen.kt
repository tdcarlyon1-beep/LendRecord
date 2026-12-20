package com.carlyonapps.lendrecord.feature.borrowed

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.carlyonapps.lendrecord.core.designsystem.LendRecordSpacing
import com.carlyonapps.lendrecord.domain.model.LoanRecord

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BorrowedScreen(viewModel: BorrowedViewModel, onOpenRecord: (String) -> Unit) {
    val records by viewModel.uiState.collectAsState()
    var query by remember { mutableStateOf("") }

    Column(Modifier.fillMaxSize().padding(LendRecordSpacing.md)) {
        Text("Items I Have Borrowed", style = MaterialTheme.typography.headlineMedium)
        Spacer(Modifier.height(LendRecordSpacing.sm))
        OutlinedTextField(
            value = query,
            onValueChange = { query = it; viewModel.setQuery(it) },
            placeholder = { Text("Search borrowed items or people") },
            singleLine = true,
            modifier = Modifier.fillMaxWidth(),
        )
        Spacer(Modifier.height(LendRecordSpacing.sm))

        if (records.isEmpty()) {
            Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Text("Nothing borrowed right now. Tap \"Borrow Something\" from Home to log one.", textAlign = TextAlign.Center)
            }
        } else {
            LazyColumn(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                items(records, key = { it.id }) { record -> BorrowedRecordRow(record, onClick = { onOpenRecord(record.id) }) }
            }
        }
    }
}

@Composable
private fun BorrowedRecordRow(record: LoanRecord, onClick: () -> Unit) {
    ListItem(
        headlineContent = { Text(record.item.name) },
        supportingContent = { Text("Borrowed from " + record.person.name) },
        trailingContent = {
            record.expectedReturnDate?.let {
                Text(java.text.SimpleDateFormat("d MMM").format(java.util.Date(it)), style = MaterialTheme.typography.labelMedium)
            }
        },
        modifier = Modifier.clickable(onClick = onClick),
    )
}
