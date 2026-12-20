package com.carlyonapps.lendrecord.data.repository

import com.carlyonapps.lendrecord.core.database.dao.*
import com.carlyonapps.lendrecord.core.database.entity.*
import com.carlyonapps.lendrecord.core.database.entity.LoanDirection as DbDirection
import com.carlyonapps.lendrecord.domain.model.*
import com.carlyonapps.lendrecord.domain.repository.*
import kotlinx.coroutines.flow.*
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.UUID
import java.util.concurrent.TimeUnit

// NOTE: core.database.entity and domain.model both declare a LoanDirection
// enum, and both packages are wildcard-imported above (this file needs most
// of each). A bare `LoanDirection` would be an ambiguous-import compile
// error, so the database one is aliased to DbDirection here — same fix
// Mappers.kt already uses. Everywhere below, a bare `LoanDirection` means the
// domain enum; `DbDirection` means the Room entity enum the DAOs expect.

private const val FREE_ACTIVE_RECORD_LIMIT = 10
private val DUE_SOON_WINDOW_MILLIS = TimeUnit.DAYS.toMillis(3)

class LoanRepositoryImpl(
    private val loanRecordDao: LoanRecordDao,
    private val itemDao: ItemDao,
    private val personDao: PersonDao,
    private val categoryDao: CategoryDao,
    private val accessoryDao: AccessoryDao,
    private val activityLogDao: ActivityLogDao,
    private val reminderScheduler: ReminderScheduler,
    private val isPlusOwned: suspend () -> Boolean,
) : LoanRepository {

    private suspend fun categoryNameFor(categoryId: String?): String? =
        categoryId?.let { id -> categoryDao.observeAll().first().firstOrNull { it.id == id }?.name }

    private suspend fun List<LoanRecordWithDetails>.toDomainList(): List<LoanRecord> {
        val now = System.currentTimeMillis()
        return map { row ->
            val categoryName = categoryNameFor(row.item.categoryId)
            val accessories = accessoryDao.observeForLoan(row.record.id).first().map { it.toDomain() }
            row.toDomain(categoryName, now, DUE_SOON_WINDOW_MILLIS, accessories)
        }
    }

    override fun observeDashboardSummary(): Flow<DashboardSummary> {
        val now = System.currentTimeMillis()
        val windowEnd = now + DUE_SOON_WINDOW_MILLIS
        return combine(
            loanRecordDao.observeActiveCount(DbDirection.LENT),
            loanRecordDao.observeActiveCount(DbDirection.BORROWED),
            loanRecordDao.observeDueSoonCount(now, windowEnd),
            loanRecordDao.observeOverdueCount(now),
        ) { lent, borrowed, dueSoon, overdue -> DashboardSummary(lent, borrowed, dueSoon, overdue) }
    }

    override fun observeLent(): Flow<List<LoanRecord>> =
        loanRecordDao.observeByDirectionAndState(DbDirection.LENT, LoanLifecycleState.ACTIVE).map { it.toDomainList() }

    override fun observeBorrowed(): Flow<List<LoanRecord>> =
        loanRecordDao.observeByDirectionAndState(DbDirection.BORROWED, LoanLifecycleState.ACTIVE).map { it.toDomainList() }

    override fun observeDueSoon(): Flow<List<LoanRecord>> {
        val now = System.currentTimeMillis()
        return loanRecordDao.observeDueSoon(now, now + DUE_SOON_WINDOW_MILLIS).map { it.toDomainList() }
    }

    override fun observeOverdue(): Flow<List<LoanRecord>> =
        loanRecordDao.observeOverdue(System.currentTimeMillis()).map { it.toDomainList() }

    override fun observeById(id: String): Flow<LoanRecord?> =
        loanRecordDao.observeById(id).map { row -> row?.let { listOf(it).toDomainList().first() } }

    override fun searchRecords(query: String): Flow<List<LoanRecord>> =
        combine(observeLent(), observeBorrowed()) { lent, borrowed -> lent + borrowed }
            .map { all -> all.filter { r -> r.item.name.contains(query, true) || r.person.name.contains(query, true) } }

    override fun observeForPerson(personId: String): Flow<List<LoanRecord>> =
        loanRecordDao.observeByPersonId(personId).map { it.toDomainList() }

    override suspend fun createLoan(request: NewLoanRequest): String {
        if (!isPlusOwned() && loanRecordDao.countActiveRecords() >= FREE_ACTIVE_RECORD_LIMIT) {
            throw FreeLimitReachedException(FREE_ACTIVE_RECORD_LIMIT)
        }

        val personId = request.existingPersonId ?: run {
            val newId = UUID.randomUUID().toString()
            personDao.upsert(
                PersonEntity(
                    id = newId, name = request.newPersonName.orEmpty(), phone = request.newPersonPhone,
                    email = request.newPersonEmail, address = null, photoPath = null, notes = null,
                    createdAt = System.currentTimeMillis(),
                )
            )
            newId
        }

        val itemId = UUID.randomUUID().toString()
        itemDao.upsert(
            ItemEntity(
                id = itemId, name = request.itemName, categoryId = null, description = request.itemDescription,
                brand = request.brand, model = request.model, serialNumber = request.serialNumber,
                estimatedValue = request.estimatedValue, notes = request.itemNotes, createdAt = System.currentTimeMillis(),
            )
        )

        val recordId = UUID.randomUUID().toString()
        val now = System.currentTimeMillis()
        loanRecordDao.upsert(
            LoanRecordEntity(
                id = recordId, itemId = itemId, personId = personId, direction = request.direction.toDb(),
                startDate = request.startDate, expectedReturnDate = request.expectedReturnDate,
                conditionAtHandover = request.conditionAtHandover.toDb(), handoverNotes = request.handoverNotes,
                state = LoanLifecycleState.ACTIVE, createdAt = now, updatedAt = now,
            )
        )
        if (request.accessoryNames.isNotEmpty()) {
            accessoryDao.upsertAll(request.accessoryNames.map { AccessoryEntity(UUID.randomUUID().toString(), recordId, it) })
        }
        activityLogDao.insert(ActivityLogEntryEntity(UUID.randomUUID().toString(), recordId, personId, ActivityType.RECORD_CREATED, null, request.itemName, now))
        reminderScheduler.scheduleForLoan(recordId, request.itemName, request.direction, request.expectedReturnDate)
        return recordId
    }

    override suspend fun markReturned(request: ReturnRequest) {
        val existing = loanRecordDao.observeById(request.loanRecordId).first() ?: return
        loanRecordDao.upsert(
            existing.record.copy(
                state = LoanLifecycleState.RETURNED,
                returnedDate = request.returnedDate,
                conditionOnReturn = request.conditionOnReturn.toDb(),
                allAccessoriesReturned = request.allAccessoriesReturned,
                returnNotes = request.returnNotes,
                updatedAt = System.currentTimeMillis(),
            )
        )
        request.missingAccessoryIds.forEach { accessoryDao.setReturned(it, false) }
        accessoryDao.observeForLoan(request.loanRecordId).first()
            .filter { it.id !in request.missingAccessoryIds }
            .forEach { accessoryDao.setReturned(it.id, true) }
        activityLogDao.insert(
            ActivityLogEntryEntity(UUID.randomUUID().toString(), request.loanRecordId, existing.person.id, ActivityType.ITEM_RETURNED, null, null, System.currentTimeMillis())
        )
        reminderScheduler.cancelForLoan(request.loanRecordId)
    }

    override suspend fun archive(loanRecordId: String) {
        val existing = loanRecordDao.observeById(loanRecordId).first() ?: return
        loanRecordDao.upsert(existing.record.copy(state = LoanLifecycleState.ARCHIVED, updatedAt = System.currentTimeMillis()))
        activityLogDao.insert(
            ActivityLogEntryEntity(UUID.randomUUID().toString(), loanRecordId, existing.person.id, ActivityType.RECORD_ARCHIVED, null, null, System.currentTimeMillis())
        )
        reminderScheduler.cancelForLoan(loanRecordId)
    }

    override suspend fun getStatistics(): StatisticsSummary {
        val now = System.currentTimeMillis()
        return StatisticsSummary(
            totalRecordsAllTime = loanRecordDao.countAllTime(),
            totalLentAllTime = loanRecordDao.countAllTimeByDirection(LoanDirection.LENT.toDb()),
            totalBorrowedAllTime = loanRecordDao.countAllTimeByDirection(LoanDirection.BORROWED.toDb()),
            currentlyLentCount = loanRecordDao.observeActiveCount(LoanDirection.LENT.toDb()).first(),
            currentlyBorrowedCount = loanRecordDao.observeActiveCount(LoanDirection.BORROWED.toDb()).first(),
            currentlyOverdueCount = loanRecordDao.observeOverdueCount(now).first(),
            returnedOnTimeCount = loanRecordDao.countReturnedOnTime(),
            returnedLateCount = loanRecordDao.countReturnedLate(),
            estimatedValueLentOut = loanRecordDao.sumEstimatedValueOfActiveLentItems() ?: 0.0,
            topPeople = loanRecordDao.topPeopleByLoanCount(5).map { PersonLoanCount(it.personName, it.loanCount) },
        )
    }

    override suspend fun exportLoanRecordsCsv(): String {
        if (!isPlusOwned()) throw PlusRequiredException("CSV export")

        val rows = loanRecordDao.getAllWithDetailsForExport()
        val accessoryNamesByLoan = loanRecordDao.accessoryNamesByLoanForExport().associate { it.loanRecordId to it.names }
        val dateFormat = SimpleDateFormat("dd/MM/yyyy", Locale.UK)

        // Record ID is included so an export taken later can still be matched
        // back to the same loan even if the item/person have since been
        // renamed — it's a stable reference, not something to edit and
        // re-import (CSV import isn't supported; see IMPLEMENTATION_STATUS.md).
        val header = listOf(
            "Record ID", "Direction", "Item", "Category", "Person", "Status", "Start Date", "Expected Return Date",
            "Returned Date", "Condition At Handover", "Condition On Return", "Accessories", "Estimated Value", "Notes",
        )
        val builder = StringBuilder(header.joinToString(",") { csvField(it) }).append("\r\n")

        for (row in rows) {
            val record = row.record
            val fields = listOf(
                record.id,
                record.direction.name,
                row.item.name,
                categoryNameFor(row.item.categoryId).orEmpty(),
                row.person.name,
                record.state.name,
                dateFormat.format(Date(record.startDate)),
                record.expectedReturnDate?.let { dateFormat.format(Date(it)) }.orEmpty(),
                record.returnedDate?.let { dateFormat.format(Date(it)) }.orEmpty(),
                record.conditionAtHandover.name,
                record.conditionOnReturn?.name.orEmpty(),
                accessoryNamesByLoan[record.id].orEmpty(),
                row.item.estimatedValue?.toString().orEmpty(),
                listOfNotNull(record.handoverNotes, record.returnNotes).joinToString(" / "),
            )
            builder.append(fields.joinToString(",") { csvField(it) }).append("\r\n")
        }
        return builder.toString()
    }

    /** CSV (RFC 4180) escaping, plus formula-injection hardening: a field
     *  whose first character is one of `= + - @` (or a tab) is read as a
     *  formula by Excel/Sheets/LibreOffice when the CSV is opened, so a
     *  leading apostrophe is added to force it to be read as plain text —
     *  the same mitigation OWASP recommends for CSV export. None of this
     *  app's own data is attacker-controlled, but a borrower's/item's name
     *  is still free text the user typed, so it's treated the same as any
     *  untrusted field would be. */
    private fun csvField(value: String): String {
        val neutralized = if (value.firstOrNull() in FORMULA_TRIGGER_CHARS) "'$value" else value
        return if (neutralized.any { it == ',' || it == '"' || it == '\n' || it == '\r' }) {
            "\"${neutralized.replace("\"", "\"\"")}\""
        } else {
            neutralized
        }
    }

    private companion object {
        val FORMULA_TRIGGER_CHARS = setOf('=', '+', '-', '@', '\t')
    }
}
