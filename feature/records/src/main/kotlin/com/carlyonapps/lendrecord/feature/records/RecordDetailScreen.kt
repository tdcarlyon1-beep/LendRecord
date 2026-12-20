package com.carlyonapps.lendrecord.feature.records

import android.content.Intent
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AddAPhoto
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.PhotoLibrary
import androidx.compose.material.icons.filled.PictureAsPdf
import androidx.compose.material.icons.filled.QrCode
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.core.content.FileProvider
import com.carlyonapps.lendrecord.core.designsystem.LendRecordSpacing
import com.carlyonapps.lendrecord.domain.model.LoanDirection
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import java.io.File
import java.text.SimpleDateFormat
import java.util.Date

/** Part 7 — every record's detail screen. Edit is a Phase 5 follow-up; Mark
 * Returned / Archive / Photos / PDF receipt / QR code are wired now. */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RecordDetailScreen(
    viewModel: RecordDetailViewModel,
    onBack: () -> Unit,
    onMarkReturned: () -> Unit,
) {
    val record by viewModel.record.collectAsState()
    val photos by viewModel.photos.collectAsState()
    var showArchiveConfirm by remember { mutableStateOf(false) }
    var showQrCode by remember { mutableStateOf(false) }
    val context = LocalContext.current
    val coroutineScope = rememberCoroutineScope()
    var pendingCameraUri by remember { mutableStateOf<Uri?>(null) }

    val galleryLauncher = rememberLauncherForActivityResult(ActivityResultContracts.GetContent()) { uri ->
        uri?.let { viewModel.addPhoto(it.toString()) }
    }
    val cameraLauncher = rememberLauncherForActivityResult(ActivityResultContracts.TakePicture()) { success ->
        if (success) pendingCameraUri?.let { viewModel.addPhoto(it.toString()) }
    }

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

            Text("Photos", style = MaterialTheme.typography.titleSmall)
            Row(horizontalArrangement = Arrangement.spacedBy(LendRecordSpacing.sm)) {
                OutlinedButton(onClick = {
                    val photoFile = File(context.cacheDir, "capture_${System.currentTimeMillis()}.jpg")
                    val uri = FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", photoFile)
                    pendingCameraUri = uri
                    cameraLauncher.launch(uri)
                }) { Icon(Icons.Default.AddAPhoto, null); Spacer(Modifier.width(6.dp)); Text("Camera") }
                OutlinedButton(onClick = { galleryLauncher.launch("image/*") }) {
                    Icon(Icons.Default.PhotoLibrary, null); Spacer(Modifier.width(6.dp)); Text("Gallery")
                }
            }
            if (photos.isNotEmpty()) {
                LazyRow(horizontalArrangement = Arrangement.spacedBy(LendRecordSpacing.sm)) {
                    items(photos, key = { it.id }) { photo ->
                        Box {
                            PhotoThumbnail(photo.filePath, size = 84.dp)
                            IconButton(onClick = { viewModel.deletePhoto(photo.id) }, modifier = Modifier.align(Alignment.TopEnd).size(24.dp)) {
                                Icon(Icons.Default.Close, contentDescription = "Delete photo", tint = MaterialTheme.colorScheme.error)
                            }
                        }
                    }
                }
            }

            OutlinedButton(
                onClick = {
                    coroutineScope.launch {
                        val file = kotlinx.coroutines.withContext(Dispatchers.IO) { ReceiptPdfGenerator.generate(context, r) }
                        val uri = FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", file)
                        val shareIntent = Intent(Intent.ACTION_SEND).apply {
                            type = "application/pdf"
                            putExtra(Intent.EXTRA_STREAM, uri)
                            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                        }
        context.startActivity(Intent.createChooser(shareIntent, "Share receipt"))
                    }
                },
                modifier = Modifier.fillMaxWidth(),
            ) { Icon(Icons.Default.PictureAsPdf, null); Spacer(Modifier.width(6.dp)); Text("Share Receipt (PDF)") }

            OutlinedButton(onClick = { showQrCode = true }, modifier = Modifier.fillMaxWidth()) {
                Icon(Icons.Default.QrCode, null); Spacer(Modifier.width(6.dp)); Text("Show QR Code")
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

    if (showQrCode) {
        val r = record
        AlertDialog(
            onDismissRequest = { showQrCode = false },
            title = { Text("Scan to open this record") },
            text = {
                Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(LendRecordSpacing.sm)) {
                    if (r != null) {
                        val qrBitmap = remember(r.id) { QrCodeGenerator.generate(deepLinkUriFor(r.id), 512) }
                        Image(bitmap = qrBitmap.asImageBitmap(), contentDescription = "QR code linking to this record", modifier = Modifier.size(220.dp))
                    }
                    Text(
                        "Print or stick this next to the item. Scanning it with any phone's camera opens this record directly — no account or internet needed, but only on a phone that already has LendRecord with this record on it.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            },
            confirmButton = { TextButton(onClick = { showQrCode = false }) { Text("Done") } },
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
