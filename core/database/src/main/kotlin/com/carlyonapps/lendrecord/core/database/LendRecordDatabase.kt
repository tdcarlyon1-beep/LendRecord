package com.carlyonapps.lendrecord.core.database

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.TypeConverters
import com.carlyonapps.lendrecord.core.database.dao.*
import com.carlyonapps.lendrecord.core.database.entity.*

@Database(
    entities = [
        PersonEntity::class, ItemEntity::class, LoanRecordEntity::class, AccessoryEntity::class,
        PhotoEntity::class, ReminderEntity::class, ActivityLogEntryEntity::class, CategoryEntity::class,
        PurchaseEntitlementEntity::class,
    ],
    version = 1,
    exportSchema = true,
)
@TypeConverters(Converters::class)
abstract class LendRecordDatabase : RoomDatabase() {
    abstract fun personDao(): PersonDao
    abstract fun itemDao(): ItemDao
    abstract fun loanRecordDao(): LoanRecordDao
    abstract fun accessoryDao(): AccessoryDao
    abstract fun photoDao(): PhotoDao
    abstract fun reminderDao(): ReminderDao
    abstract fun activityLogDao(): ActivityLogDao
    abstract fun categoryDao(): CategoryDao
    abstract fun purchaseEntitlementDao(): PurchaseEntitlementDao

    companion object {
        // NOTE: schema is version 1 and unreleased, so no migrations exist yet.
        // Once this ships, every future schema change MUST ship a tested
        // Migration — never fallbackToDestructiveMigration() (Part 24/27).
        @Volatile private var instance: LendRecordDatabase? = null

        fun getInstance(context: Context): LendRecordDatabase =
            instance ?: synchronized(this) {
                instance ?: Room.databaseBuilder(
                    context.applicationContext,
                    LendRecordDatabase::class.java,
                    "lendrecord.db",
                ).build().also { instance = it }
            }
    }
}
