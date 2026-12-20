package com.carlyonapps.lendrecord.domain.repository

import com.carlyonapps.lendrecord.domain.model.DarkModePreference
import com.carlyonapps.lendrecord.domain.model.ThemeVariant
import kotlinx.coroutines.flow.Flow

/** Backs the Settings > Appearance section (Part 23 / Phase 4). */
interface ThemePreferencesRepository {
    val themeVariant: Flow<ThemeVariant>
    val darkModePreference: Flow<DarkModePreference>
    suspend fun setThemeVariant(variant: ThemeVariant)
    suspend fun setDarkModePreference(preference: DarkModePreference)
}
