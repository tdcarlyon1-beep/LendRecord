package com.carlyonapps.lendrecord.feature.records

import android.graphics.BitmapFactory
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Image
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.ui.draw.clip
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AddAPhoto
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.PhotoLibrary
import androidx.compose.material.icons.filled.Upload
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.core.content.FileProvider
import com.carlyonapps.lendrecord.core.designsystem.LendRecordSpacing
import com.carlyonapps.lendrecord.domain.model.ItemCondition
import com.carlyonapps.lendrecord.domain.model.LoanDirection
import java.io.File

/**
 * Part 6: the central "lend or borrow something" workflow. Implemented as one
 * scrollable form (direction → item → person → loan details → accessories →
 * review) rather than literal paged screens — simpler, and the spec's own
 * requirement is "simple, clear, professional", not a specific widget.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddRecordScreen(
    viewModel: AddRecordViewModel,
    initialDirection: LoanDirection?,
    onSaved: (String) -> Unit,
    onCancel: () -> Unit,
) {
    val form by viewModel.form.collectAsState()
    val people by viewModel.people.collectAsState()

    LaunchedEffect(initialDirection) {
        if (initialDirection != null) viewModel.update { it.copy(direction = initialDirection) }
    }
    LaunchedEffect(form.savedRecordId) { form.savedRecordId?.let(onSaved) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(if (form.direction == LoanDirection.BORROWED) "I Am Borrowing Something" else "I Am Lending Something") },
                navigationIcon = { TextButton(onClick = onCancel) { Text("Cancel") } },
            )
        }
    ) { padding ->
        Column(
            Modifier.fillMaxSize().padding(padding).padding(LendRecordSpacing.md).verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(LendRecordSpacing.md),
        ) {
            if (form.direction == null) {
                Text("What's happening?", style = MaterialTheme.typography.titleLarge)
                Row(horizontalArrangement = Arrangement.spacedBy(LendRecordSpacing.sm)) {
                    FilledTonalButton(onClick = { viewModel.update { it.copy(direction = LoanDirection.LENT) } }, modifier = Modifier.weight(1f)) {
                        Icon(Icons.Default.Upload, null); Spacer(Modifier.width(6.dp)); Text("I Am Lending")
                    }
                    FilledTonalButton(onClick = { viewModel.update { it.copy(direction = LoanDirection.BORROWED) } }, modifier = Modifier.weight(1f)) {
                        Icon(Icons.Default.Download, null); Spacer(Modifier.width(6.dp)); Text("I Am Borrowing")
                    }
                }
                return@Scaffold
            }

            val otherPartyVerb = if (form.direction == LoanDirection.LENT) "Who are you lending it to?" else "Who are you borrowing it from?"

            SectionTitle("Item")
            OutlinedTextField(value = form.itemName, onValueChange = { v -> viewModel.update { it.copy(itemName = v) } }, label = { Text("Item name") }, singleLine = true, modifier = Modifier.fillMaxWidth())
            OutlinedTextField(value = form.description, onValueChange = { v -> viewModel.update { it.copy(description = v) } }, label = { Text("Description (optional)") }, modifier = Modifier.fillMaxWidth())
            Row(horizontalArrangement = Arrangement.spacedBy(LendRecordSpacing.sm)) {
                OutlinedTextField(value = form.brand, onValueChange = { v -> viewModel.update { it.copy(brand = v) } }, label = { Text("Brand") }, modifier = Modifier.weight(1f), singleLine = true)
                OutlinedTextField(value = form.model, onValueChange = { v -> viewModel.update { it.copy(model = v) } }, label = { Text("Model") }, modifier = Modifier.weight(1f), singleLine = true)
            }
            OutlinedTextField(value = form.estimatedValue, onValueChange = { v -> viewModel.update { it.copy(estimatedValue = v) } }, label = { Text("Estimated value (optional)") }, singleLine = true, modifier = Modifier.fillMaxWidth())

            SectionTitle("Person")
            Text(otherPartyVerb, style = MaterialTheme.typography.bodyMedium)
            if (people.isNotEmpty()) {
                var expanded by remember { mutableStateOf(false) }
                ExposedDropdownMenuBox(expanded = expanded, onExpandedChange = { expanded = it }) {
                    OutlinedTextField(
                        value = people.firstOrNull { it.id == form.existingPersonId }?.name ?: "Someone new",
                        onValueChange = {}, readOnly = true, label = { Text("Existing person") },
                        modifier = Modifier.menuAnchor().fillMaxWidth(),
                    )
                    ExposedDropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }) {
                        DropdownMenuItem(text = { Text("Someone new") }, onClick = { viewModel.update { it.copy(existingPersonId = null) }; expanded = false })
                        people.forEach { p ->
                            DropdownMenuItem(text = { Text(p.name) }, onClick = { viewModel.update { it.copy(existingPersonId = p.id) }; expanded = false })
                        }
                    }
                }
            }
            if (form.existingPersonId == null) {
                OutlinedTextField(value = form.newPersonName, onValueChange = { v -> viewModel.update { it.copy(newPersonName = v) } }, label = { Text("Name") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = form.newPersonPhone, onValueChange = { v -> viewModel.update { it.copy(newPersonPhone = v) } }, label = { Text("Phone (optional)") }, singleLine = true, modifier = Modifier.fillMaxWidth())
            }

            SectionTitle("Loan details")
            DateField(label = "Start date", dateMillis = form.startDateMillis, onDateSelected = { d -> d?.let { viewModel.update { f -> f.copy(startDateMillis = it) } } }, modifier = Modifier.fillMaxWidth())
            DateField(label = "Expected return date (optional)", dateMillis = form.expectedReturnDateMillis, onDateSelected = { d -> viewModel.update { it.copy(expectedReturnDateMillis = d) } }, modifier = Modifier.fillMaxWidth(), allowClear = true)
            ConditionDropdown(form.conditionAtHandover) { c -> viewModel.update { it.copy(conditionAtHandover = c) } }
            OutlinedTextField(value = form.handoverNotes, onValueChange = { v -> viewModel.update { it.copy(handoverNotes = v) } }, label = { Text("Notes (optional)") }, modifier = Modifier.fillMaxWidth())

            AccessoriesEditor(form.accessories) { list -> viewModel.update { it.copy(accessories = list) } }

            PhotosEditor(
                pendingUris = form.pendingPhotoUris,
                onAdd = { uri -> viewModel.addPendingPhoto(uri) },
                onRemove = { uri -> viewModel.removePendingPhoto(uri) },
            )

            form.errorMessage?.let {
                Text(it, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodyMedium)
            }

            Button(
                onClick = { viewModel.submit() },
                enabled = !form.isSaving && form.itemName.isNotBlank() && (form.existingPersonId != null || form.newPersonName.isNotBlank()),
                modifier = Modifier.fillMaxWidth(),
            ) { Text(if (form.isSaving) "Saving…" else "Save Record") }
        }
    }
}

@Composable private fun SectionTitle(text: String) {
    Text(text, style = MaterialTheme.typography.titleMedium)
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun ConditionDropdown(selected: ItemCondition, onSelected: (ItemCondition) -> Unit) {
    var expanded by remember { mutableStateOf(false) }
    ExposedDropdownMenuBox(expanded = expanded, onExpandedChange = { expanded = it }) {
        OutlinedTextField(
            value = selected.name.lowercase().replaceFirstChar { it.uppercase() },
            onValueChange = {}, readOnly = true, label = { Text("Condition at handover") },
            modifier = Modifier.menuAnchor().fillMaxWidth(),
        )
        ExposedDropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }) {
            ItemCondition.values().forEach { c ->
                DropdownMenuItem(text = { Text(c.name.lowercase().replaceFirstChar { it.uppercase() }) }, onClick = { onSelected(c); expanded = false })
            }
        }
    }
}

/**
 * Part 15 — attach photos from the camera or gallery. Picked/captured content
 * is held here only as a URI string until the record is saved, at which point
 * AddRecordViewModel copies each into app-private storage (see PhotoRepository).
 */
@Composable
internal fun PhotosEditor(pendingUris: List<String>, onAdd: (String) -> Unit, onRemove: (String) -> Unit) {
    val context = LocalContext.current
    var pendingCameraUri by remember { mutableStateOf<Uri?>(null) }

    val galleryLauncher = rememberLauncherForActivityResult(ActivityResultContracts.GetContent()) { uri ->
        uri?.let { onAdd(it.toString()) }
    }
    val cameraLauncher = rememberLauncherForActivityResult(ActivityResultContracts.TakePicture()) { success ->
        if (success) pendingCameraUri?.let { onAdd(it.toString()) }
    }

    Column {
        SectionTitle("Photos (optional)")
        Row(horizontalArrangement = Arrangement.spacedBy(LendRecordSpacing.sm)) {
            OutlinedButton(onClick = {
                val photoFile = File(context.cacheDir, "capture_${System.currentTimeMillis()}.jpg")
                val authority = "${context.packageName}.fileprovider"
                val uri = FileProvider.getUriForFile(context, authority, photoFile)
                pendingCameraUri = uri
                cameraLauncher.launch(uri)
            }) {
                Icon(Icons.Default.AddAPhoto, null); Spacer(Modifier.width(6.dp)); Text("Camera")
            }
            OutlinedButton(onClick = { galleryLauncher.launch("image/*") }) {
                Icon(Icons.Default.PhotoLibrary, null); Spacer(Modifier.width(6.dp)); Text("Gallery")
            }
        }
        if (pendingUris.isNotEmpty()) {
            Spacer(Modifier.height(LendRecordSpacing.sm))
            LazyRow(horizontalArrangement = Arrangement.spacedBy(LendRecordSpacing.sm)) {
                items(pendingUris) { uri ->
                    Box {
                        PhotoThumbnail(uri, size = 72.dp)
                        IconButton(
                            onClick = { onRemove(uri) },
                            modifier = Modifier.align(Alignment.TopEnd).size(24.dp),
                        ) {
                            Icon(Icons.Default.Close, contentDescription = "Remove photo", tint = MaterialTheme.colorScheme.error)
                        }
                    }
                }
            }
        }
    }
}

/** Decodes a local content:// URI (a pending pick/capture, before the record is
 *  saved) or a plain absolute file path (an already-saved Photo.filePath, once
 *  PhotoRepositoryImpl has copied it into app-private storage) off the main
 *  thread for a small preview — deliberately dependency-free (no Coil) since
 *  this is the only place that needs it. */
@Composable
internal fun PhotoThumbnail(uriOrPath: String, size: androidx.compose.ui.unit.Dp) {
    val context = LocalContext.current
    val bitmapState = produceState<android.graphics.Bitmap?>(initialValue = null, uriOrPath) {
        value = try {
            if (uriOrPath.startsWith("/")) {
                File(uriOrPath).inputStream().use { BitmapFactory.decodeStream(it) }
            } else {
                context.contentResolver.openInputStream(Uri.parse(uriOrPath))?.use { BitmapFactory.decodeStream(it) }
            }
        } catch (e: Exception) { null }
    }
    Box(
        modifier = Modifier.size(size).clip(RoundedCornerShape(8.dp)).border(1.dp, MaterialTheme.colorScheme.outlineVariant, RoundedCornerShape(8.dp)),
        contentAlignment = Alignment.Center,
    ) {
        val bmp = bitmapState.value
        if (bmp != null) {
            Image(bmp.asImageBitmap(), contentDescription = null, modifier = Modifier.size(size))
        } else {
            CircularProgressIndicator(modifier = Modifier.size(20.dp), strokeWidth = 2.dp)
        }
    }
}

@Composable
private fun AccessoriesEditor(accessories: List<String>, onChange: (List<String>) -> Unit) {
    var newAccessory by remember { mutableStateOf("") }
    Column {
        SectionTitle("Accessories")
        accessories.forEach { name ->
            Row(verticalAlignment = androidx.compose.ui.Alignment.CenterVertically) {
                Text(name, modifier = Modifier.weight(1f))
                TextButton(onClick = { onChange(accessories - name) }) { Text("Remove") }
            }
        }
        Row {
            OutlinedTextField(value = newAccessory, onValueChange = { newAccessory = it }, label = { Text("e.g. Charger") }, singleLine = true, modifier = Modifier.weight(1f))
            TextButton(onClick = { if (newAccessory.isNotBlank()) { onChange(accessories + newAccessory.trim()); newAccessory = "" } }) { Text("Add") }
        }
    }
}
