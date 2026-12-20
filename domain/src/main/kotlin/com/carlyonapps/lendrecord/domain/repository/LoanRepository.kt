package com.carlyonapps.lendrecord.domain.repository

import com.carlyonapps.lendrecord.domain.model.*
import kotlinx.coroutines.flow.Flow

data class NewLoanRequest(
    val direction: LoanDirection,
    val itemName: String,
    val categoryName: String?,
    val itemDescription: String?,
    val brand: String?,
    val model: String?,
    val serialNumber: String?,
    val estimatedValue: Double?,
    val itemNotes: String?,
    val existingPersonId: String?,
    val newPersonName: String?,
    val newPersonPhone: String?,
    val newPersonEmail: String?,
    val startDate: Long,
    val expectedReturnDate: Long?,
    val conditionAtHandover: ItemCondition,
    val handoverNotes: String?,
    val accessoryNames: List<String>,
)

data class ReturnRequest(
    val loanRecordId: String,
    val returnedDate: Long,
    val conditionOnReturn: ItemCondition,
    val allAccessoriesReturned: Boolean,
    val missingAccessoryIds: List<String>,
    val returnNotes: String?,
)

interface LoanRepository {
    fun observeDashboardSummary(): Flow<DashboardSummary>
    fun observeLent(): Flow<List<LoanRecord>>
    fun observeBorrowed(): Flow<List<LoanRecord>>
    fun observeDueSoon(): Flow<List<LoanRecord>>
    fun observeOverdue(): Flow<List<LoanRecord>>
    fun observeById(id: String): Flow<LoanRecord?>
    fun searchRecords(query: String): Flow<List<LoanRecord>>

    /** Every record involving this person, in any state — for the Person
     *  Detail screen's history (unlike [observeLent]/[observeBorrowed],
     *  which only show currently-active records). */
    fun observeForPerson(personId: String): Flow<List<LoanRecord>>

    /** Returns the new record's id. Throws [FreeLimitReachedException] once the
     *  10-active-record free cap (Part 20.1) is hit and Plus isn't owned. */
    suspend fun createLoan(request: NewLoanRequest): String
    suspend fun markReturned(request: ReturnRequest)
    suspend fun archive(loanRecordId: String)

    /** Part 17 — a one-shot snapshot for the Statistics screen. */
    suspend fun getStatistics(): StatisticsSummary

    /** A plain-text CSV of every loan record, for opening in a spreadsheet —
     *  not encrypted and not meant to be re-imported 1:1 (that's what the
     *  encrypted backup in Settings > Data is for). A LendRecord Plus
     *  feature: throws [PlusRequiredException] if Plus isn't owned. */
    suspend fun exportLoanRecordsCsv(): String
}

class FreeLimitReachedException(val limit: Int) : Exception("Free plan limit of $limit active records reached")

class PlusRequiredException(val feature: String) : Exception("$feature requires LendRecord Plus")
