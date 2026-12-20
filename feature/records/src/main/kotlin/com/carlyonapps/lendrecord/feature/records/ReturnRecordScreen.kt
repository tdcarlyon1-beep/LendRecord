package com.carlyonapps.lendrecord.feature.records

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import com.carlyonapps.lendrecord.core.designsystem.LendRecordSpacing
import com.carlyonapps.lendrecord.domain.model.Accessory
import com.carlyonapps.lendrecord.domain.model.ItemCondition

/** Part 8 — a proper return workflow, not a status toggle: condition on
 * return, which accessories actually came back, and notes, all recorded. */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ReturnRecordScreen(
    viewModel: RecordDetailViewModel,
    onDone: () -> Unit,
    onCancel: () -> Unit,
) {
    val record by viewModel.record.collectAsState()
    var condition by remember { mutableStateOf(ItemCondition.GOOD) }
    var notes by remember { mutableStateOf("") }
    var returnedDate by remember { mutableStateOf(System.currentTimeMillis()) }
    var dateError by remember { mutableStateOf<String?>(null) }
    val missing = remember { mutableStateListOf<String>() }

    Scaffold(
        topBar = { TopAppBar(title = { Text("Confirm Return") }, navigationIcon = { TextButton(onClick = onCancel) { Text("Cancel") } }) }
    ) { padding ->
        Column(Modifier.fillMaxSize().padding(padding).padding(LendRecordSpacing.md), verticalArrangement = Arrangement.spacedBy(LendRecordSpacing.sm)) {
            DateField(label = "Return date", dateMillis = returnedDate, onDateSelected = { d -> d?.let { returnedDate = it } }, modifier = Modifier.fillMaxWidth())
            dateError?.let { Text(it, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall) }

            Text("Condition on return", style = MaterialTheme.typography.titleMedium)
            ConditionRow(selected = condition, onSelect = { condition = it })

            val accessories: List<Accessory> = record?.accessories.orEmpty()
            if (accessories.isNotEmpty()) {
                Text("Accessories returned?", style = MaterialTheme.typography.titleMedium)
                accessories.forEach { acc ->
                    Row {
                        Checkbox(checked = acc.id !in missing, onCheckedChange = { checked -> if (checked) missing.remove(acc.id) else missing.add(acc.id) })
                        Text(acc.name)
                    }
                }
            }

            OutlinedTextField(value = notes, onValueChange = { notes = it }, label = { Text("Notes (optional)") }, modifier = Modifier.fillMaxWidth())

            Button(
                onClick = {
                    val startDate = record?.startDate
                    if (startDate != null && returnedDate < startDate) {
                        dateError = "Return date can't be before the start date."
                    } else {
                        dateError = null
                        viewModel.markReturned(returnedDate, condition, missing.isEmpty(), missing.toList(), notes.ifBlank { null }, onDone)
                    }
                },
                modifier = Modifier.fillMaxWidth(),
            ) { Text("Confirm Returned") }
        }
    }
}

@Composable
private fun ConditionRow(selected: ItemCondition, onSelect: (ItemCondition) -> Unit) {
    Row(horizontalArrangement = Arrangement.spacedBy(6.dp())) {
        ItemCondition.values().forEach { c ->
            FilterChip(selected = c == selected, onClick = { onSelect(c) }, label = { Text(c.name.lowercase().replaceFirstChar { it.uppercase() }) })
        }
    }
}
private fun Int.dp() = androidx.compose.ui.unit.Dp(this.toFloat())
