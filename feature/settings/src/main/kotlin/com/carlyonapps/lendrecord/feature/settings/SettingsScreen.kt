package com.carlyonapps.lendrecord.feature.settings

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.carlyonapps.lendrecord.core.designsystem.LendRecordSpacing

@Composable
fun SettingsScreen(viewModel: SettingsViewModel) {
    Column(Modifier.fillMaxSize().padding(LendRecordSpacing.md), verticalArrangement = Arrangement.spacedBy(LendRecordSpacing.sm)) {
        Text("Settings", style = MaterialTheme.typography.headlineMedium)

        SettingsSection("Appearance") { Text("Dark / Light / System theme — Phase 4") }
        SettingsSection("Reminders") { Text("Enable reminders, default timing — Phase 4 (core/notifications)") }
        SettingsSection("Security") { Text("App lock, biometrics — Phase 5 (core/security)") }
        SettingsSection("Data") { Text("Backup, restore, export, import — Phase 5 (encrypted manual backup)") }
        SettingsSection("Purchases") { Text("Remove Ads · LendRecord Plus · Restore purchases — Phase 6 (core/billing)") }
        SettingsSection("About") { Text("LendRecord 0.1.0 · Know what you've lent. Know what you've borrowed. Never lose track.") }
    }
}

@Composable
private fun SettingsSection(title: String, content: @Composable () -> Unit) {
    ElevatedCard(Modifier.fillMaxWidth()) {
        Column(Modifier.padding(LendRecordSpacing.md)) {
            Text(title, style = MaterialTheme.typography.titleMedium)
            Spacer(Modifier.height(4.dp()))
            content()
        }
    }
}
private fun Int.dp() = androidx.compose.ui.unit.Dp(this.toFloat())
