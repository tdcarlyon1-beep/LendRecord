package com.carlyonapps.lendrecord.feature.settings

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.fragment.app.FragmentActivity
import com.carlyonapps.lendrecord.core.designsystem.LendRecordSpacing
import com.carlyonapps.lendrecord.core.security.BiometricAuthenticator
import com.carlyonapps.lendrecord.domain.model.BillingConnectionState
import com.carlyonapps.lendrecord.domain.model.DarkModePreference
import com.carlyonapps.lendrecord.domain.model.EntitlementProduct
import com.carlyonapps.lendrecord.domain.model.ProductOffer
import com.carlyonapps.lendrecord.domain.model.ThemeVariant

@Composable
fun SettingsScreen(viewModel: SettingsViewModel) {
    val remindersEnabled by viewModel.remindersEnabled.collectAsState()
    val leadDays by viewModel.reminderLeadDays.collectAsState()
    val themeVariant by viewModel.themeVariant.collectAsState()
    val darkMode by viewModel.darkModePreference.collectAsState()
    val appLockEnabled by viewModel.appLockEnabled.collectAsState()

    // SettingsScreen is only ever hosted inside MainActivity, which is a
    // FragmentActivity (required for BiometricPrompt — see Part 19.4).
    val activity = LocalContext.current as? FragmentActivity
    val biometricAvailable = remember(activity) { activity?.let { BiometricAuthenticator.canAuthenticate(it) } ?: false }

    Column(
        Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(LendRecordSpacing.md),
        verticalArrangement = Arrangement.spacedBy(LendRecordSpacing.sm),
    ) {
        Text("Settings", style = MaterialTheme.typography.headlineMedium)

        SettingsSection("Appearance") {
            Text("Theme", style = MaterialTheme.typography.bodySmall)
            Spacer(Modifier.height(4.dp))
            Row(
                Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(LendRecordSpacing.sm),
            ) {
                ThemeVariant.entries.forEach { variant ->
                    FilterChip(
                        selected = themeVariant == variant,
                        onClick = { viewModel.setThemeVariant(variant) },
                        label = { Text(variant.displayName()) },
                    )
                }
            }
            Spacer(Modifier.height(LendRecordSpacing.sm))
            Text("Appearance mode", style = MaterialTheme.typography.bodySmall)
            Spacer(Modifier.height(4.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(LendRecordSpacing.sm)) {
                DarkModePreference.entries.forEach { mode ->
                    FilterChip(
                        selected = darkMode == mode,
                        onClick = { viewModel.setDarkModePreference(mode) },
                        label = { Text(mode.displayName()) },
                    )
                }
            }
        }

        SettingsSection("Reminders") {
            Row(
                Modifier.fillMaxWidth().toggleable(
                    value = remindersEnabled, onValueChange = viewModel::setRemindersEnabled, role = Role.Switch,
                ),
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Text("Remind me when something is due back")
                Switch(checked = remindersEnabled, onCheckedChange = null)
            }
            if (remindersEnabled) {
                Spacer(Modifier.height(8.dp))
                Text("Remind me this many days before the expected return date:", style = MaterialTheme.typography.bodySmall)
                Spacer(Modifier.height(4.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(LendRecordSpacing.sm)) {
                    listOf(1, 2, 3).forEach { days ->
                        FilterChip(
                            selected = leadDays == days,
                            onClick = { viewModel.setReminderLeadDays(days) },
                            label = { Text(if (days == 1) "1 day" else "$days days") },
                        )
                    }
                }
            }
        }

        SettingsSection("Security") {
            Row(
                Modifier.fillMaxWidth().toggleable(
                    value = appLockEnabled, onValueChange = viewModel::setAppLockEnabled, role = Role.Switch,
                ),
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Text("Require fingerprint/face unlock to open the app")
                Switch(checked = appLockEnabled, onCheckedChange = null)
            }
            if (!biometricAvailable) {
                Spacer(Modifier.height(8.dp))
                Text(
                    "Your device has no fingerprint or face unlock set up. Add one in your " +
                        "device's security settings for App Lock to work.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.error,
                )
            }
        }
        BackupRestoreSection(viewModel)
        PurchasesSection(viewModel, activity)
        SettingsSection("About") { Text("LendRecord 0.1.0 · Know what you've lent. Know what you've borrowed. Never lose track.") }
    }
}

private fun ThemeVariant.displayName(): String = when (this) {
    ThemeVariant.NAVY -> "Navy"
    ThemeVariant.MIDNIGHT -> "Midnight"
    ThemeVariant.SLATE -> "Slate"
    ThemeVariant.OCEAN -> "Ocean"
    ThemeVariant.LIGHT_PROFESSIONAL -> "Light Professional"
}

private fun DarkModePreference.displayName(): String = when (this) {
    DarkModePreference.SYSTEM -> "System"
    DarkModePreference.LIGHT -> "Light"
    DarkModePreference.DARK -> "Dark"
}

@Composable
private fun SettingsSection(title: String, content: @Composable ColumnScope.() -> Unit) {
    ElevatedCard(Modifier.fillMaxWidth()) {
        Column(Modifier.padding(LendRecordSpacing.md)) {
            Text(title, style = MaterialTheme.typography.titleMedium)
            Spacer(Modifier.height(4.dp))
            content()
        }
    }
}

/**
 * Part 19.6 — encrypted manual backup & restore. A password dialog for
 * export, a confirm-then-pick-file-then-password flow for restore (since
 * restoring destroys the device's current data, the "this can't be undone"
 * warning comes before the file picker, not after), and simple AlertDialogs
 * for every result — this screen has no Scaffold/SnackbarHost of its own.
 */
@Composable
private fun BackupRestoreSection(viewModel: SettingsViewModel) {
    val context = LocalContext.current
    val exportState by viewModel.exportState.collectAsState()
    val restoreState by viewModel.restoreState.collectAsState()
    val csvExportState by viewModel.csvExportState.collectAsState()

    var showBackupPasswordDialog by rememberSaveable { mutableStateOf(false) }
    var showRestoreWarningDialog by rememberSaveable { mutableStateOf(false) }
    var showRestorePasswordDialog by rememberSaveable { mutableStateOf(false) }
    var pendingRestoreBytes by remember { mutableStateOf<ByteArray?>(null) }

    val saveCsvLauncher = rememberLauncherForActivityResult(ActivityResultContracts.CreateDocument("text/csv")) { uri ->
        val csv = (csvExportState as? CsvExportState.Ready)?.csv
        if (uri != null && csv != null) {
            context.contentResolver.openOutputStream(uri)?.use { it.write(csv.toByteArray(Charsets.UTF_8)) }
        }
        viewModel.resetCsvExportState()
    }

    LaunchedEffect(csvExportState) {
        if (csvExportState is CsvExportState.Ready) {
            saveCsvLauncher.launch("lendrecord-records-${System.currentTimeMillis()}.csv")
        }
    }

    val saveBackupLauncher = rememberLauncherForActivityResult(ActivityResultContracts.CreateDocument("application/octet-stream")) { uri ->
        val data = (exportState as? BackupExportState.Ready)?.data
        if (uri != null && data != null) {
            context.contentResolver.openOutputStream(uri)?.use { it.write(data) }
        }
        viewModel.resetExportState()
    }

    val openBackupLauncher = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
        val bytes = uri?.let { context.contentResolver.openInputStream(it)?.use { input -> input.readBytes() } }
        if (bytes != null) {
            pendingRestoreBytes = bytes
            showRestorePasswordDialog = true
        }
    }

    // The export flow produces the file in two steps — encrypt, then let the
    // user choose where to save it — so this fires the save picker the
    // moment the (possibly slow) encryption step finishes.
    LaunchedEffect(exportState) {
        if (exportState is BackupExportState.Ready) {
            saveBackupLauncher.launch("lendrecord-backup-${System.currentTimeMillis()}.lrbk")
        }
    }

    SettingsSection("Data") {
        Text("Back up all your items, people and loan records to an encrypted file you keep yourself.", style = MaterialTheme.typography.bodySmall)
        Spacer(Modifier.height(LendRecordSpacing.sm))
        Row(horizontalArrangement = Arrangement.spacedBy(LendRecordSpacing.sm)) {
            OutlinedButton(onClick = { showBackupPasswordDialog = true }, enabled = exportState !is BackupExportState.InProgress) {
                Text("Back up now")
            }
            OutlinedButton(onClick = { showRestoreWarningDialog = true }, enabled = restoreState !is BackupRestoreState.InProgress) {
                Text("Restore from backup")
            }
        }
        if (exportState is BackupExportState.InProgress || restoreState is BackupRestoreState.InProgress) {
            Spacer(Modifier.height(LendRecordSpacing.sm))
            LinearProgressIndicator(Modifier.fillMaxWidth())
        }

        Spacer(Modifier.height(LendRecordSpacing.md))
        HorizontalDivider()
        Spacer(Modifier.height(LendRecordSpacing.md))

        Text("Export every loan record as a spreadsheet (CSV) — for your own reference, not an encrypted backup. A LendRecord Plus feature.", style = MaterialTheme.typography.bodySmall)
        Spacer(Modifier.height(LendRecordSpacing.sm))
        OutlinedButton(onClick = viewModel::startCsvExport, enabled = csvExportState !is CsvExportState.InProgress) {
            Text("Export to CSV (Plus)")
        }
        if (csvExportState is CsvExportState.InProgress) {
            Spacer(Modifier.height(LendRecordSpacing.sm))
            LinearProgressIndicator(Modifier.fillMaxWidth())
        }
    }

    if (showBackupPasswordDialog) {
        PasswordPromptDialog(
            title = "Back up now",
            message = "Choose a password for this backup. You'll need it to restore from this file later — LendRecord can't recover it for you if you forget it.",
            confirmLabel = "Back up",
            requireConfirmation = true,
            onDismiss = { showBackupPasswordDialog = false },
            onConfirm = { password ->
                showBackupPasswordDialog = false
                viewModel.startBackupExport(password)
            },
        )
    }

    if (showRestoreWarningDialog) {
        AlertDialog(
            onDismissRequest = { showRestoreWarningDialog = false },
            title = { Text("Restore from backup?") },
            text = { Text("This replaces everything currently in LendRecord — every item, person and loan record — with what's in the backup file. This can't be undone.") },
            confirmButton = {
                TextButton(onClick = {
                    showRestoreWarningDialog = false
                    openBackupLauncher.launch(arrayOf("*/*"))
                }) { Text("Choose file") }
            },
            dismissButton = { TextButton(onClick = { showRestoreWarningDialog = false }) { Text("Cancel") } },
        )
    }

    if (showRestorePasswordDialog) {
        PasswordPromptDialog(
            title = "Enter backup password",
            message = "Enter the password this backup was created with.",
            confirmLabel = "Restore",
            requireConfirmation = false,
            onDismiss = {
                showRestorePasswordDialog = false
                pendingRestoreBytes = null
            },
            onConfirm = { password ->
                showRestorePasswordDialog = false
                pendingRestoreBytes?.let { viewModel.startBackupRestore(password, it) }
                pendingRestoreBytes = null
            },
        )
    }

    if (exportState is BackupExportState.Failed) {
        AlertDialog(
            onDismissRequest = viewModel::resetExportState,
            title = { Text("Backup failed") },
            text = { Text((exportState as BackupExportState.Failed).message) },
            confirmButton = { TextButton(onClick = viewModel::resetExportState) { Text("OK") } },
        )
    }

    if (csvExportState is CsvExportState.Failed) {
        AlertDialog(
            onDismissRequest = viewModel::resetCsvExportState,
            title = { Text("Export failed") },
            text = { Text((csvExportState as CsvExportState.Failed).message) },
            confirmButton = { TextButton(onClick = viewModel::resetCsvExportState) { Text("OK") } },
        )
    }

    if (csvExportState is CsvExportState.RequiresPlus) {
        AlertDialog(
            onDismissRequest = viewModel::resetCsvExportState,
            title = { Text("LendRecord Plus required") },
            text = { Text("Exporting to CSV is a LendRecord Plus feature. Upgrade to Plus to export your records as a spreadsheet.") },
            confirmButton = { TextButton(onClick = viewModel::resetCsvExportState) { Text("OK") } },
        )
    }

    when (restoreState) {
        is BackupRestoreState.Success -> AlertDialog(
            onDismissRequest = viewModel::resetRestoreState,
            title = { Text("Restore complete") },
            text = { Text("Your data has been restored from the backup.") },
            confirmButton = { TextButton(onClick = viewModel::resetRestoreState) { Text("OK") } },
        )
        is BackupRestoreState.WrongPasswordOrCorrupted -> AlertDialog(
            onDismissRequest = viewModel::resetRestoreState,
            title = { Text("Couldn't restore") },
            text = { Text("That password wasn't right for this file, or the file isn't a valid LendRecord backup.") },
            confirmButton = { TextButton(onClick = viewModel::resetRestoreState) { Text("OK") } },
        )
        is BackupRestoreState.UnsupportedVersion -> AlertDialog(
            onDismissRequest = viewModel::resetRestoreState,
            title = { Text("Couldn't restore") },
            text = { Text("This backup was made with a newer version of LendRecord. Update the app, then try restoring again.") },
            confirmButton = { TextButton(onClick = viewModel::resetRestoreState) { Text("OK") } },
        )
        is BackupRestoreState.Failed -> AlertDialog(
            onDismissRequest = viewModel::resetRestoreState,
            title = { Text("Restore failed") },
            text = { Text((restoreState as BackupRestoreState.Failed).message) },
            confirmButton = { TextButton(onClick = viewModel::resetRestoreState) { Text("OK") } },
        )
        else -> Unit
    }
}

/**
 * Part 20.4 — Google Play Billing. Remove Ads and LendRecord Plus are both
 * one-time (non-consumable) products; once owned, the row shows "Owned"
 * instead of a price forever (there's nothing left to buy again). A price
 * only shows once Play Billing has actually reported one back via
 * [SettingsViewModel.availableProducts] — see BillingRepository's "needs
 * your input" note on the Play Console product IDs this depends on.
 */
@Composable
private fun PurchasesSection(viewModel: SettingsViewModel, activity: FragmentActivity?) {
    val connectionState by viewModel.billingConnectionState.collectAsState()
    val owned by viewModel.ownedEntitlements.collectAsState()
    val products by viewModel.availableProducts.collectAsState()
    val restoring by viewModel.restorePurchasesInProgress.collectAsState()

    SettingsSection("Purchases") {
        if (connectionState == BillingConnectionState.UNAVAILABLE || connectionState == BillingConnectionState.ERROR) {
            Text(
                "Google Play Billing isn't available right now — make sure you're signed in to the Play Store and connected to the internet, then try again.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.error,
            )
            Spacer(Modifier.height(LendRecordSpacing.sm))
        }

        PurchaseRow(
            title = "Remove Ads",
            description = "Hide ads throughout the app, forever.",
            offer = products.find { it.product == EntitlementProduct.REMOVE_ADS },
            owned = EntitlementProduct.REMOVE_ADS in owned,
            onPurchase = { activity?.let { viewModel.purchase(it, EntitlementProduct.REMOVE_ADS) } },
        )
        Spacer(Modifier.height(LendRecordSpacing.sm))
        PurchaseRow(
            title = "LendRecord Plus",
            description = "Unlimited active records and CSV export.",
            offer = products.find { it.product == EntitlementProduct.PLUS },
            owned = EntitlementProduct.PLUS in owned,
            onPurchase = { activity?.let { viewModel.purchase(it, EntitlementProduct.PLUS) } },
        )

        Spacer(Modifier.height(LendRecordSpacing.md))
        OutlinedButton(onClick = viewModel::restorePurchases, enabled = !restoring) {
            Text(if (restoring) "Restoring…" else "Restore purchases")
        }
    }
}

@Composable
private fun PurchaseRow(title: String, description: String, offer: ProductOffer?, owned: Boolean, onPurchase: () -> Unit) {
    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
        Column(Modifier.weight(1f)) {
            Text(title, style = MaterialTheme.typography.bodyLarge)
            Text(description, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
        Spacer(Modifier.width(LendRecordSpacing.sm))
        when {
            owned -> AssistChip(
                onClick = {},
                enabled = false,
                label = { Text("Owned") },
                leadingIcon = { Icon(Icons.Default.Check, contentDescription = null) },
            )
            offer != null -> Button(onClick = onPurchase) { Text(offer.formattedPrice) }
            // No ProductDetails yet — still connecting, or the matching Play
            // Console product doesn't exist/propagate yet. Deliberately no
            // button here: a price-less purchase button would either do
            // nothing or crash inside launchPurchaseFlow.
            else -> Text("—", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}

@Composable
private fun PasswordPromptDialog(
    title: String,
    message: String,
    confirmLabel: String,
    requireConfirmation: Boolean,
    onDismiss: () -> Unit,
    onConfirm: (String) -> Unit,
) {
    var password by rememberSaveable { mutableStateOf("") }
    var confirmPassword by rememberSaveable { mutableStateOf("") }
    val mismatch = requireConfirmation && confirmPassword.isNotEmpty() && password != confirmPassword
    val canConfirm = password.isNotBlank() && (!requireConfirmation || password == confirmPassword)

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(title) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(LendRecordSpacing.sm)) {
                Text(message, style = MaterialTheme.typography.bodySmall)
                OutlinedTextField(
                    value = password,
                    onValueChange = { password = it },
                    label = { Text("Password") },
                    singleLine = true,
                    visualTransformation = PasswordVisualTransformation(),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                    modifier = Modifier.fillMaxWidth(),
                )
                if (requireConfirmation) {
                    OutlinedTextField(
                        value = confirmPassword,
                        onValueChange = { confirmPassword = it },
                        label = { Text("Confirm password") },
                        singleLine = true,
                        isError = mismatch,
                        visualTransformation = PasswordVisualTransformation(),
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                        modifier = Modifier.fillMaxWidth(),
                    )
                    if (mismatch) {
                        Text("Passwords don't match", color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = { onConfirm(password) }, enabled = canConfirm) { Text(confirmLabel) }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel") } },
    )
}
