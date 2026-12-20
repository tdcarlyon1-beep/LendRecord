package com.carlyonapps.lendrecord.data.datastore

import android.content.Context
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.carlyonapps.lendrecord.domain.repository.ReminderPreferencesRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.reminderDataStore by preferencesDataStore(name = "reminder_settings")

private object ReminderPreferenceKeys {
    val ENABLED = booleanPreferencesKey("reminders_enabled")
    val LEAD_DAYS = intPreferencesKey("reminder_lead_days")
}

const val DEFAULT_REMINDER_LEAD_DAYS = 1

class DataStoreReminderPreferencesRepository(
    private val appContext: Context,
) : ReminderPreferencesRepository {

    override val enabled: Flow<Boolean> =
        appContext.reminderDataStore.data.map { it[ReminderPreferenceKeys.ENABLED] ?: true }

    override val leadDays: Flow<Int> =
        appContext.reminderDataStore.data.map { it[ReminderPreferenceKeys.LEAD_DAYS] ?: DEFAULT_REMINDER_LEAD_DAYS }

    override suspend fun setEnabled(value: Boolean) {
        appContext.reminderDataStore.edit { it[ReminderPreferenceKeys.ENABLED] = value }
    }

    override suspend fun setLeadDays(days: Int) {
        appContext.reminderDataStore.edit { it[ReminderPreferenceKeys.LEAD_DAYS] = days }
    }
}
