package com.carlyonapps.lendrecord.domain.repository

import kotlinx.coroutines.flow.Flow

/** Backs the Settings > Security > App Lock switch (Part 19.4). */
interface AppLockPreferencesRepository {
    val enabled: Flow<Boolean>
    suspend fun setEnabled(value: Boolean)
}
