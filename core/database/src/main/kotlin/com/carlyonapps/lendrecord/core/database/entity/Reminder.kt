package com.carlyonapps.lendrecord.core.database.entity

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "reminders",
    foreignKeys = [ForeignKey(entity = LoanRecordEntity::class, parentColumns = ["id"], childColumns = ["loanRecordId"], onDelete = ForeignKey.CASCADE)],
    indices = [Index("loanRecordId")],
)
data class ReminderEntity(
    @PrimaryKey val id: String,
    val loanRecordId: String,
    val triggerAtMillis: Long,
    val workRequestId: String? = null, // links to the scheduled WorkManager/AlarmManager job
    val isCancelled: Boolean = false,
)
