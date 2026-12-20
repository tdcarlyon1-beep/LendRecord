package com.carlyonapps.lendrecord.feature.settings

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider

/** Theme/reminder/security/data/purchase prefs will back onto DataStore in
 * Phase 4-6 (core/datastore, core/billing). This is the real navigable
 * Settings shell from Part 22 with the sections that already have something
 * behind them wired up now. */
class SettingsViewModel : ViewModel() {
    class Factory : ViewModelProvider.Factory {
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            @Suppress("UNCHECKED_CAST") return SettingsViewModel() as T
        }
    }
}
