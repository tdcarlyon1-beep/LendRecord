package com.carlyonapps.lendrecord.feature.people

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Archive
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Phone
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.StarBorder
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.carlyonapps.lendrecord.core.designsystem.LendRecordSpacing
import com.carlyonapps.lendrecord.domain.model.LoanDirection
import com.carlyonapps.lendrecord.domain.model.LoanRecord
import java.text.SimpleDateFormat
import java.util.Date

/** Part 10/14 — tapping a person in People opens this: their contact details
 *  (editable) plus every record they've ever been part of, in any state, so
 *  it reads as a true history rather than just "what's out right now". */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PersonDetailScreen(
    viewModel: PersonDetailViewModel,
    onBack: () -> Unit,
    onOpenRecord: (String) -> Unit,
) {
    val person by viewModel.person.collectAsState()
    val history by viewModel.loanHistory.collectAsState()
    var showEditDialog by remember { mutableStateOf(false) }
    var showArchiveConfirm by remember { mutableStateOf(false) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(person?.name ?: "Person") },
                navigationIcon = { TextButton(onClick = onBack) { Text("Back") } },
                actions = {
                    person?.let { p ->
                        IconButton(onClick = viewModel::toggleFavourite) {
                            Icon(
                                if (p.isFavourite) Icons.Default.Star else Icons.Default.StarBorder,
                                contentDescription = if (p.isFavourite) "Unmark favourite" else "Mark favourite",
                                tint = if (p.isFavourite) MaterialTheme.colorScheme.primary else LocalContentColor.current,
                            )
                        }
                        IconButton(onClick = { showEditDialog = true }) { Icon(Icons.Default.Edit, contentDescription = "Edit details") }
                    }
                },
            )
        }
    ) { padding ->
        val p = person ?: run {
            Box(Modifier.fillMaxSize().padding(padding), contentAlignment = Alignment.Center) { CircularProgressIndicator() }
            return@Scaffold
        }

        Column(Modifier.fillMaxSize().padding(padding).padding(LendRecordSpacing.md).verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(LendRecordSpacing.sm)) {
            Text(p.name, style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Bold)

            p.phone?.let { ContactRow(Icons.Default.Phone, it) }
            p.email?.let { ContactRow(Icons.Default.Email, it) }
            p.address?.let { ContactRow(Icons.Default.Home, it) }
            p.notes?.let {
                Spacer(Modifier.height(LendRecordSpacing.sm))
                Text("Notes", style = MaterialTheme.typography.titleSmall)
                Text(it, style = MaterialTheme.typography.bodyMedium)
            }
            if (p.phone == null && p.email == null && p.address == null) {
                Text(
                    "No contact details yet.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }

            Spacer(Modifier.height(LendRecordSpacing.md))
            Text("Loan History", style = MaterialTheme.typography.titleSmall)
            if (history.isEmpty()) {
                Text(
                    "No records with ${p.name} yet.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            } else {
                Column(verticalArrangement = Arrangement.spacedBy(LendRecordSpacing.xs)) {
                    history.forEach { record -> PersonHistoryRow(record, onClick = { onOpenRecord(record.id) }) }
                }
            }

            Spacer(Modifier.height(LendRecordSpacing.md))
            OutlinedButton(onClick = { showArchiveConfirm = true }, modifier = Modifier.fillMaxWidth()) {
                Icon(Icons.Default.Archive, null); Spacer(Modifier.width(6.dp)); Text("Archive Person")
            }
        }
    }

    if (showEditDialog) {
        val p = person
        if (p != null) {
            EditPersonDialog(
                initialName = p.name, initialPhone = p.phone, initialEmail = p.email,
                initialAddress = p.address, initialNotes = p.notes,
                onDismiss = { showEditDialog = false },
                onConfirm = { name, phone, email, address, notes ->
                    viewModel.updateDetails(name, phone, email, address, notes)
                    showEditDialog = false
                },
            )
        }
    }

    if (showArchiveConfirm) {
        AlertDialog(
            onDismissRequest = { showArchiveConfirm = false },
            title = { Text("Archive this person?") },
            text = { Text("They'll no longer appear when adding a new record, but every past record with them is kept in full — nothing is lost.") },
            confirmButton = { TextButton(onClick = { viewModel.archivePerson(onBack); showArchiveConfirm = false }) { Text("Archive") } },
            dismissButton = { TextButton(onClick = { showArchiveConfirm = false }) { Text("Cancel") } },
        )
    }
}

@Composable
private fun ContactRow(icon: androidx.compose.ui.graphics.vector.ImageVector, value: String) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Icon(icon, contentDescription = null, modifier = Modifier.size(18.dp), tint = MaterialTheme.colorScheme.onSurfaceVariant)
        Spacer(Modifier.width(LendRecordSpacing.sm))
        Text(value, style = MaterialTheme.typography.bodyMedium)
    }
}

@Composable
private fun PersonHistoryRow(record: LoanRecord, onClick: () -> Unit) {
    ListItem(
        headlineContent = { Text(record.item.name) },
        supportingContent = {
            Text(
                (if (record.direction == LoanDirection.LENT) "Lent • " else "Borrowed • ") +
                    record.status.name.replace('_', ' ').lowercase().replaceFirstChar { it.uppercase() },
            )
        },
        trailingContent = { Text(SimpleDateFormat("d MMM yyyy").format(Date(record.startDate)), style = MaterialTheme.typography.labelMedium) },
        modifier = Modifier.clickable(onClick = onClick),
    )
}

@Composable
private fun EditPersonDialog(
    initialName: String,
    initialPhone: String?,
    initialEmail: String?,
    initialAddress: String?,
    initialNotes: String?,
    onDismiss: () -> Unit,
    onConfirm: (name: String, phone: String?, email: String?, address: String?, notes: String?) -> Unit,
) {
    var name by remember { mutableStateOf(initialName) }
    var phone by remember { mutableStateOf(initialPhone.orEmpty()) }
    var email by remember { mutableStateOf(initialEmail.orEmpty()) }
    var address by remember { mutableStateOf(initialAddress.orEmpty()) }
    var notes by remember { mutableStateOf(initialNotes.orEmpty()) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Edit Person") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(value = name, onValueChange = { name = it }, label = { Text("Name") }, singleLine = true)
                OutlinedTextField(value = phone, onValueChange = { phone = it }, label = { Text("Phone (optional)") }, singleLine = true)
                OutlinedTextField(value = email, onValueChange = { email = it }, label = { Text("Email (optional)") }, singleLine = true)
                OutlinedTextField(value = address, onValueChange = { address = it }, label = { Text("Address (optional)") }, singleLine = true)
                OutlinedTextField(value = notes, onValueChange = { notes = it }, label = { Text("Notes (optional)") }, minLines = 2)
            }
        },
        confirmButton = {
            TextButton(
                onClick = {
                    onConfirm(name, phone.ifBlank { null }, email.ifBlank { null }, address.ifBlank { null }, notes.ifBlank { null })
                },
                enabled = name.isNotBlank(),
            ) { Text("Save") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel") } },
    )
}
