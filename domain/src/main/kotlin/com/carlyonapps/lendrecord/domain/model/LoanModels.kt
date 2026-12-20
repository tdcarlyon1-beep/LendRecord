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
