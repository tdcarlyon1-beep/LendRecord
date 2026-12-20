package com.carlyonapps.lendrecord.feature.settings

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.carlyonapps.lendrecord.core.designsystem.LendRecordSpacing

@Composable
fun SettingsScreen(viewModel: SettingsViewModel) {
    val remindersEnabled by viewModel.remindersEnabled.collectAsState()
    val leadDays by viewModel.reminderLeadDays.collectAsState()

    Column(Modifier.fillMaxSize().padding(LendRecordSpacing.md), verticalArrangement = Arrangement.spacedBy(LendRecordSpacing.sm)) {
        Text("Settings", style = MaterialTheme.typography.headlineMedium)

        SettingsSection("Appearance") { Text("Dark / Light / System theme — Phase 4") }

        SettingsSection("Reminders") {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Text("Remind me when something is due back")
                Switch(checked = remindersEnabled, onCheckedChange = viewModel::setRemindersEnabled)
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

        SettingsSection("Security") { Text("App lock, biometrics — Phase 5 (core/security)") }
        SettingsSection("Data") { Text("Backup, restore, export, import — Phase 5 (encrypted manual backup)") }
        SettingsSection("Purchases") { Text("Remove Ads · LendRecord Plus · Restore purchases — Phase 6 (core/billing)") }
        SettingsSection("About") { Text("LendRecord 0.1.0 · Know what you've lent. Know what you've borrowed. Never lose track.") }
    }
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
