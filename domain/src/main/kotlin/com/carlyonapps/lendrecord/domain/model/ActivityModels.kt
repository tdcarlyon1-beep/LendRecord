package com.carlyonapps.lendrecord.domain.model

/** Mirrors core.database.entity.ActivityType — kept as a separate domain-level
 *  enum (not a dependency on the database module) per this project's existing
 *  LoanDirection/ItemCondition pattern; mapped in data/repository/Mappers.kt. */
enum class ActivityType {
    RECORD_CREATED, ITEM_HANDED_OVER, RETURN_DATE_CHANGED, REMINDER_CHANGED,
    NOTES_UPDATED, PHOTO_ADDED, CONDITION_CHANGED, ITEM_RETURNED, RECORD_REOPENED,
    RECORD_ARCHIVED, OTHER,
}

/**
 * One row of the append-only audit trail (Part 16/24) — never rewritten when
 * a record is edited, so it stays a true history even after the record it
 * describes has changed or been archived.
 *
 * [itemName]/[personName] are only populated for a cross-record feed (e.g. a
 * "Recent Activity" list spanning every record), where the entry needs to
 * say *which* record it's about. Inside a single record's own detail screen
 * they're left null — the record is already on screen, so repeating its
 * name in every row would just be noise.
 */
data class ActivityEntry(
    val id: String,
    val loanRecordId: String?,
    val type: ActivityType,
    val previousValue: String?,
    val newValue: String?,
    val timestamp: Long,
    val itemName: String? = null,
    val personName: String? = null,
)
