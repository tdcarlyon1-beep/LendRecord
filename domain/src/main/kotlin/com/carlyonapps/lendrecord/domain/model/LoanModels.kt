package com.carlyonapps.lendrecord.domain.model

enum class LoanDirection { LENT, BORROWED }
enum class ItemCondition { NEW, EXCELLENT, GOOD, FAIR, WORN, DAMAGED }

/** The five states a record can show the user — Part 24. DUE_SOON/OVERDUE are
 *  derived at read time from dates, never stored as their own flag. */
enum class DisplayLoanStatus { ACTIVE, DUE_SOON, OVERDUE, RETURNED, ARCHIVED }

data class Person(
    val id: String,
    val name: String,
    val phone: String?,
    val email: String?,
    val address: String?,
    val photoPath: String?,
    val notes: String?,
    val isFavourite: Boolean,
)

data class Item(
    val id: String,
    val name: String,
    val categoryName: String?,
    val description: String?,
    val brand: String?,
    val model: String?,
    val serialNumber: String?,
    val estimatedValue: Double?,
    val notes: String?,
)

data class Accessory(val id: String, val name: String, val isReturned: Boolean)

/** Mirrors core.database.entity.PhotoPurpose — kept as a separate domain-level
 *  enum (not a dependency on the database module) per this project's existing
 *  LoanDirection/ItemCondition pattern; mapped in data/repository/Mappers.kt. */
enum class PhotoPurpose { ITEM, HANDOVER_CONDITION, RETURN_CONDITION, PERSON }

data class Photo(val id: String, val filePath: String, val purpose: PhotoPurpose, val createdAt: Long)

data class LoanRecord(
    val id: String,
    val item: Item,
    val person: Person,
    val direction: LoanDirection,
    val startDate: Long,
    val expectedReturnDate: Long?,
    val conditionAtHandover: ItemCondition,
    val handoverNotes: String?,
    val accessories: List<Accessory>,
    val status: DisplayLoanStatus,
    val returnedDate: Long?,
) {
    /** Wording must flip with direction throughout the UI/PDF (Part 6/13): a
     *  LENT record talks about "them", a BORROWED record talks about "you". */
    val otherPartyLabel: String get() = if (direction == LoanDirection.LENT) person.name else person.name
}

data class DashboardSummary(
    val currentlyLentCount: Int,
    val currentlyBorrowedCount: Int,
    val dueSoonCount: Int,
    val overdueCount: Int,
)

data class PersonLoanCount(val personName: String, val loanCount: Int)

/** Part 17 — the Statistics/insights screen. A one-shot snapshot rather than
 *  a live Flow: stats are read-once-per-visit by nature, and every other
 *  screen's live-Flow pattern would be overkill here. */
data class StatisticsSummary(
    val totalRecordsAllTime: Int,
    val totalLentAllTime: Int,
    val totalBorrowedAllTime: Int,
    val currentlyLentCount: Int,
    val currentlyBorrowedCount: Int,
    val currentlyOverdueCount: Int,
    val returnedOnTimeCount: Int,
    val returnedLateCount: Int,
    val estimatedValueLentOut: Double,
    val topPeople: List<PersonLoanCount>,
) {
    val totalReturnedCount: Int get() = returnedOnTimeCount + returnedLateCount
    /** Null when nothing's been returned yet — nothing to score on-time-ness against. */
    val onTimeReturnRate: Float? get() = if (totalReturnedCount == 0) null else returnedOnTimeCount.toFloat() / totalReturnedCount
}
