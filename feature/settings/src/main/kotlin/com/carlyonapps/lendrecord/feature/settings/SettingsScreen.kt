package com.carlyonapps.lendrecord.feature.settings

import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.fragment.app.FragmentActivity
import com.carlyonapps.lendrecord.core.designsystem.LendRecordSpacing
import com.carlyonapps.lendrecord.core.security.BiometricAuthenticator
import com.carlyonapps.lendrecord.domain.model.DarkModePreference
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

        SettingsSection("Security") {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Text("Require fingerprint/face unlock to open the app")
                Switch(checked = appLockEnabled, onCheckedChange = viewModel::setAppLockEnabled)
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
        SettingsSection("Data") { Text("Backup, restore, export, import — Phase 5 (encrypted manual backup)") }
        SettingsSection("Purchases") { Text("Remove Ads · LendRecord Plus · Restore purchases — Phase 6 (core/billing)") }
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
