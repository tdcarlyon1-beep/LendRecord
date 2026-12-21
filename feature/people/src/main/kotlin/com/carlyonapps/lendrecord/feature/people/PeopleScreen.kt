package com.carlyonapps.lendrecord.feature.people

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.carlyonapps.lendrecord.core.designsystem.LendRecordSpacing

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PeopleScreen(viewModel: PeopleViewModel, onOpenPerson: (String) -> Unit) {
    val people by viewModel.uiState.collectAsState()
    var query by remember { mutableStateOf("") }
    var showAddDialog by remember { mutableStateOf(false) }

    Scaffold(
        floatingActionButton = {
            FloatingActionButton(onClick = { showAddDialog = true }) { Icon(Icons.Default.Add, "Add person") }
        }
    ) { padding ->
        Column(Modifier.fillMaxSize().padding(padding).padding(LendRecordSpacing.md)) {
            Text("People", style = MaterialTheme.typography.headlineMedium)
            Spacer(Modifier.height(LendRecordSpacing.sm))
            OutlinedTextField(
                value = query, onValueChange = { query = it; viewModel.setQuery(it) },
                placeholder = { Text("Search people") }, singleLine = true, modifier = Modifier.fillMaxWidth(),
            )
            Spacer(Modifier.height(LendRecordSpacing.sm))

            if (people.isEmpty()) {
                Text("No one here yet. People you lend to or borrow from appear automatically when you add a record, or you can add one directly.")
            } else {
                LazyColumn {
                    items(people, key = { it.id }) { person ->
                        ListItem(
                            headlineContent = { Text(person.name) },
                            supportingContent = { person.phone?.let { Text(it) } },
                            modifier = Modifier.clickable { onOpenPerson(person.id) },
                        )
                    }
                }
            }
        }
    }

    if (showAddDialog) {
        AddPersonDialog(onDismiss = { showAddDialog = false }, onConfirm = { name, phone, email ->
            viewModel.addPerson(name, phone, email); showAddDialog = false
        })
    }
}

@Composable
private fun AddPersonDialog(onDismiss: () -> Unit, onConfirm: (String, String?, String?) -> Unit) {
    var name by remember { mutableStateOf("") }
    var phone by remember { mutableStateOf("") }
    var email by remember { mutableStateOf("") }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Add Person") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(value = name, onValueChange = { name = it }, label = { Text("Name") }, singleLine = true)
                OutlinedTextField(value = phone, onValueChange = { phone = it }, label = { Text("Phone (optional)") }, singleLine = true)
                OutlinedTextField(value = email, onValueChange = { email = it }, label = { Text("Email (optional)") }, singleLine = true)
            }
        },
        confirmButton = { TextButton(onClick = { onConfirm(name, phone.ifBlank { null }, email.ifBlank { null }) }, enabled = name.isNotBlank()) { Text("Add") } },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel") } },
    )
}
