package com.carlyonapps.lendrecord.feature.settings

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.carlyonapps.lendrecord.domain.model.DarkModePreference
import com.carlyonapps.lendrecord.domain.model.ThemeVariant
import com.carlyonapps.lendrecord.domain.repository.AppLockPreferencesRepository
import com.carlyonapps.lendrecord.domain.repository.ReminderPreferencesRepository
import com.carlyonapps.lendrecord.domain.repository.ThemePreferencesRepository
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

/** Data/purchase prefs will back onto core/billing in later Phase 5-6 work.
 * Reminders (Part 12), Appearance/themes (Part 23) and App Lock (Part 19.4)
 * are wired up now. */
class SettingsViewModel(
    private val reminderPreferences: ReminderPreferencesRepository,
    private val themePreferences: ThemePreferencesRepository,
    private val appLockPreferences: AppLockPreferencesRepository,
) : ViewModel() {

    val remindersEnabled: StateFlow<Boolean> =
        reminderPreferences.enabled.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), true)

    val reminderLeadDays: StateFlow<Int> =
        reminderPreferences.leadDays.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 1)

    val themeVariant: StateFlow<ThemeVariant> =
        themePreferences.themeVariant.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), ThemeVariant.NAVY)

    val darkModePreference: StateFlow<DarkModePreference> =
        themePreferences.darkModePreference.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), DarkModePreference.SYSTEM)

    val appLockEnabled: StateFlow<Boolean> =
        appLockPreferences.enabled.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), false)

    fun setRemindersEnabled(enabled: Boolean) {
        viewModelScope.launch { reminderPreferences.setEnabled(enabled) }
    }

    fun setReminderLeadDays(days: Int) {
        viewModelScope.launch { reminderPreferences.setLeadDays(days) }
    }

    fun setThemeVariant(variant: ThemeVariant) {
        viewModelScope.launch { themePreferences.setThemeVariant(variant) }
    }

    fun setDarkModePreference(preference: DarkModePreference) {
        viewModelScope.launch { themePreferences.setDarkModePreference(preference) }
    }

    fun setAppLockEnabled(enabled: Boolean) {
        viewModelScope.launch { appLockPreferences.setEnabled(enabled) }
    }

    class Factory(
        private val reminderPreferences: ReminderPreferencesRepository,
        private val themePreferences: ThemePreferencesRepository,
        private val appLockPreferences: AppLockPreferencesRepository,
    ) : ViewModelProvider.Factory {
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            @Suppress("UNCHECKED_CAST") return SettingsViewModel(reminderPreferences, themePreferences, appLockPreferences) as T
        }
    }
}
