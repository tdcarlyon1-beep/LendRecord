package com.carlyonapps.lendrecord.domain.repository

import kotlinx.coroutines.flow.Flow

/** Backs the Settings > Reminders section (Part 22). [leadDays] is how many
 *  days before a loan's expected return date the reminder fires. */
interface ReminderPreferencesRepository {
    val enabled: Flow<Boolean>
    val leadDays: Flow<Int>
    suspend fun setEnabled(value: Boolean)
    suspend fun setLeadDays(days: Int)
}
