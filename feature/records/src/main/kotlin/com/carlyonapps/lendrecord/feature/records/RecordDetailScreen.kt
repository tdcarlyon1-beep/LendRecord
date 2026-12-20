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
import androidx.compose.material.icons.filled.Archive
import androidx.compose.material.icons.filled.AssignmentReturn
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Image
import androidx.compose.material.icons.filled.NoteAlt
import androidx.compose.material.icons.filled.NotificationsActive
import androidx.compose.material.icons.filled.Replay
import androidx.compose.material.icons.filled.Schedule
import androidx.core.content.FileProvider
import com.carlyonapps.lendrecord.core.designsystem.LendRecordSpacing
import com.carlyonapps.lendrecord.domain.model.ActivityEntry
import com.carlyonapps.lendrecord.domain.model.ActivityType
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
    val activity by viewModel.activity.collectAsState()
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
                            IconButton(onClick = { viewModel.deletePhoto(photo.id) }, modifier = Modifier.align(Alignment.TopEnd).size(32.dp)) {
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

            if (activity.isNotEmpty()) {
                Spacer(Modifier.height(LendRecordSpacing.sm))
                Text("Activity", style = MaterialTheme.typography.titleSmall)
                ActivityTimeline(activity)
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

/**
 * This record's own audit trail (Part 16/24) — a plain read-only timeline,
 * newest first. Nothing here is editable: the log is append-only by design,
 * so a row that looks wrong means the record itself was changed again, not
 * that this entry can be corrected.
 */
@Composable
internal fun ActivityTimeline(entries: List<ActivityEntry>) {
    val timeFormat = remember { SimpleDateFormat("d MMM yyyy, h:mm a") }
    Column(verticalArrangement = Arrangement.spacedBy(LendRecordSpacing.sm)) {
        entries.forEach { entry ->
            Row(verticalAlignment = Alignment.Top) {
                Icon(
                    activityIcon(entry.type),
                    contentDescription = null,
                    modifier = Modifier.padding(top = 2.dp).size(18.dp),
                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Spacer(Modifier.width(LendRecordSpacing.sm))
                Column {
                    Text(activityDescription(entry), style = MaterialTheme.typography.bodyMedium)
                    Text(
                        timeFormat.format(Date(entry.timestamp)),
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
        }
    }
}

internal fun activityIcon(type: ActivityType) = when (type) {
    ActivityType.RECORD_CREATED -> Icons.Default.History
    ActivityType.ITEM_HANDED_OVER -> Icons.Default.History
    ActivityType.RETURN_DATE_CHANGED -> Icons.Default.Schedule
    ActivityType.REMINDER_CHANGED -> Icons.Default.NotificationsActive
    ActivityType.NOTES_UPDATED -> Icons.Default.NoteAlt
    ActivityType.PHOTO_ADDED -> Icons.Default.Image
    ActivityType.CONDITION_CHANGED -> Icons.Default.Edit
    ActivityType.ITEM_RETURNED -> Icons.Default.AssignmentReturn
    ActivityType.RECORD_REOPENED -> Icons.Default.Replay
    ActivityType.RECORD_ARCHIVED -> Icons.Default.Archive
    ActivityType.OTHER -> Icons.Default.CheckCircle
}

/** A human-readable sentence for one activity entry. [entry.itemName] is only
 *  set when the entry comes from a cross-record feed (Home's Recent Activity
 *  card) — inside a record's own detail screen it's left out, since the
 *  record is already on screen. */
internal fun activityDescription(entry: ActivityEntry): String {
    val subject = entry.itemName?.let { "“$it”" }
    return when (entry.type) {
        ActivityType.RECORD_CREATED -> if (subject != null) "Record created for $subject" else "Record created"
        ActivityType.ITEM_HANDED_OVER -> if (subject != null) "$subject handed over" else "Item handed over"
        ActivityType.RETURN_DATE_CHANGED -> if (subject != null) "Return date changed for $subject" else "Return date changed"
        ActivityType.REMINDER_CHANGED -> if (subject != null) "Reminder changed for $subject" else "Reminder changed"
        ActivityType.NOTES_UPDATED -> if (subject != null) "Notes updated for $subject" else "Notes updated"
        ActivityType.PHOTO_ADDED -> if (subject != null) "Photo added to $subject" else "Photo added"
        ActivityType.CONDITION_CHANGED -> if (subject != null) "Condition updated for $subject" else "Condition updated"
        ActivityType.ITEM_RETURNED -> if (subject != null) "$subject marked as returned" else "Marked as returned"
        ActivityType.RECORD_REOPENED -> if (subject != null) "$subject reopened" else "Record reopened"
        ActivityType.RECORD_ARCHIVED -> if (subject != null) "$subject archived" else "Record archived"
        ActivityType.OTHER -> entry.newValue ?: "Updated"
    }
}
