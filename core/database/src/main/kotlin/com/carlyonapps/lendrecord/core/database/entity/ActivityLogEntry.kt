package com.carlyonapps.lendrecord.core.database.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

enum class ActivityType {
    RECORD_CREATED, ITEM_HANDED_OVER, RETURN_DATE_CHANGED, REMINDER_CHANGED,
    NOTES_UPDATED, PHOTO_ADDED, CONDITION_CHANGED, ITEM_RETURNED, RECORD_REOPENED,
    RECORD_ARCHIVED, OTHER,
}

/** Append-only audit trail — never rewritten when a record is edited (Part 16/24). */
@Entity(tableName = "activity_log")
data class ActivityLogEntryEntity(
    @PrimaryKey val id: String,
    val loanRecordId: String? = null,
    val personId: String? = null,
    val type: ActivityType,
    val previousValue: String? = null,
    val newValue: String? = null,
    val timestamp: Long,
)
