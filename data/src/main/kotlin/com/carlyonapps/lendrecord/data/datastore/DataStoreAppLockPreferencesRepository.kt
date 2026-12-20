package com.carlyonapps.lendrecord.data.datastore

import android.content.Context
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.preferencesDataStore
import com.carlyonapps.lendrecord.domain.repository.AppLockPreferencesRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.appLockDataStore by preferencesDataStore(name = "app_lock_settings")

private object AppLockPreferenceKeys {
    val ENABLED = booleanPreferencesKey("app_lock_enabled")
}

class DataStoreAppLockPreferencesRepository(
    private val appContext: Context,
) : AppLockPreferencesRepository {

    override val enabled: Flow<Boolean> =
        appContext.appLockDataStore.data.map { it[AppLockPreferenceKeys.ENABLED] ?: false }

    override suspend fun setEnabled(value: Boolean) {
        appContext.appLockDataStore.edit { it[AppLockPreferenceKeys.ENABLED] = value }
    }
}
