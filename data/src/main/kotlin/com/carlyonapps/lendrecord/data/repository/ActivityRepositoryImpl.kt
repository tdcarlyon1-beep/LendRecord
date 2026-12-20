package com.carlyonapps.lendrecord.data.repository

import com.carlyonapps.lendrecord.core.database.dao.ActivityLogDao
import com.carlyonapps.lendrecord.core.database.dao.ActivityLogWithNamesRow
import com.carlyonapps.lendrecord.core.database.entity.ActivityLogEntryEntity
import com.carlyonapps.lendrecord.domain.model.ActivityEntry
import com.carlyonapps.lendrecord.domain.repository.ActivityRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

/** Thin read-only layer over [ActivityLogDao] — see [ActivityRepository] for
 *  why nothing here writes to the log. */
class ActivityRepositoryImpl(private val activityLogDao: ActivityLogDao) : ActivityRepository {

    override fun observeForLoan(loanRecordId: String): Flow<List<ActivityEntry>> =
        activityLogDao.observeForLoan(loanRecordId).map { list -> list.map { it.toDomain() } }

    override fun observeRecent(limit: Int): Flow<List<ActivityEntry>> =
        activityLogDao.observeRecentWithNames(limit).map { list -> list.map { it.toDomain() } }
}

private fun ActivityLogEntryEntity.toDomain() = ActivityEntry(
    id = id,
    loanRecordId = loanRecordId,
    type = type.toDomain(),
    previousValue = previousValue,
    newValue = newValue,
    timestamp = timestamp,
)

private fun ActivityLogWithNamesRow.toDomain() = ActivityEntry(
    id = id,
    loanRecordId = loanRecordId,
    type = type.toDomain(),
    previousValue = previousValue,
    newValue = newValue,
    timestamp = timestamp,
    itemName = itemName,
    personName = personName,
)
