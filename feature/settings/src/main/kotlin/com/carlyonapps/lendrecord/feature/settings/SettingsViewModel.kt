package com.carlyonapps.lendrecord.feature.settings

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.carlyonapps.lendrecord.domain.repository.ReminderPreferencesRepository
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

/** Theme/security/data/purchase prefs will back onto DataStore/core/billing in
 * later Phase 4-6 work. Reminders is wired up now (Part 12). */
class SettingsViewModel(
    private val reminderPreferences: ReminderPreferencesRepository,
) : ViewModel() {

    val remindersEnabled: StateFlow<Boolean> =
        reminderPreferences.enabled.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), true)

    val reminderLeadDays: StateFlow<Int> =
        reminderPreferences.leadDays.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 1)

    fun setRemindersEnabled(enabled: Boolean) {
        viewModelScope.launch { reminderPreferences.setEnabled(enabled) }
    }

    fun setReminderLeadDays(days: Int) {
        viewModelScope.launch { reminderPreferences.setLeadDays(days) }
    }

    class Factory(private val reminderPreferences: ReminderPreferencesRepository) : ViewModelProvider.Factory {
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            @Suppress("UNCHECKED_CAST") return SettingsViewModel(reminderPreferences) as T
        }
    }
}
