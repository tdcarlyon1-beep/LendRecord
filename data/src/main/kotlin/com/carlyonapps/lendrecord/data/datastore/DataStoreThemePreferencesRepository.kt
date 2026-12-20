package com.carlyonapps.lendrecord.data.datastore

import android.content.Context
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.carlyonapps.lendrecord.domain.model.DarkModePreference
import com.carlyonapps.lendrecord.domain.model.ThemeVariant
import com.carlyonapps.lendrecord.domain.repository.ThemePreferencesRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.themeDataStore by preferencesDataStore(name = "theme_settings")

private object ThemePreferenceKeys {
    val VARIANT = stringPreferencesKey("theme_variant")
    val DARK_MODE = stringPreferencesKey("dark_mode_preference")
}

class DataStoreThemePreferencesRepository(
    private val appContext: Context,
) : ThemePreferencesRepository {

    override val themeVariant: Flow<ThemeVariant> =
        appContext.themeDataStore.data.map { prefs ->
            // Stored as the enum's name; valueOf on an unrecognised/missing
            // value (e.g. after a future rename) falls back to the brand
            // default rather than crashing.
            prefs[ThemePreferenceKeys.VARIANT]?.let {
                runCatching { ThemeVariant.valueOf(it) }.getOrNull()
            } ?: ThemeVariant.NAVY
        }

    override val darkModePreference: Flow<DarkModePreference> =
        appContext.themeDataStore.data.map { prefs ->
            prefs[ThemePreferenceKeys.DARK_MODE]?.let {
                runCatching { DarkModePreference.valueOf(it) }.getOrNull()
            } ?: DarkModePreference.SYSTEM
        }

    override suspend fun setThemeVariant(variant: ThemeVariant) {
        appContext.themeDataStore.edit { it[ThemePreferenceKeys.VARIANT] = variant.name }
    }

    override suspend fun setDarkModePreference(preference: DarkModePreference) {
        appContext.themeDataStore.edit { it[ThemePreferenceKeys.DARK_MODE] = preference.name }
    }
}
