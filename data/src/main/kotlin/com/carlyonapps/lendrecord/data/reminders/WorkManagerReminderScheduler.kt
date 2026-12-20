package com.carlyonapps.lendrecord.data.reminders

import android.content.Context
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.WorkManager
import androidx.work.workDataOf
import com.carlyonapps.lendrecord.core.database.dao.ReminderDao
import com.carlyonapps.lendrecord.core.database.entity.ReminderEntity
import com.carlyonapps.lendrecord.domain.model.LoanDirection
import com.carlyonapps.lendrecord.domain.repository.ReminderPreferencesRepository
import com.carlyonapps.lendrecord.domain.repository.ReminderScheduler
import kotlinx.coroutines.flow.first
import java.util.UUID
import java.util.concurrent.TimeUnit

class WorkManagerReminderScheduler(
    private val appContext: Context,
    private val reminderDao: ReminderDao,
    private val reminderPreferences: ReminderPreferencesRepository,
) : ReminderScheduler {

    override suspend fun scheduleForLoan(loanRecordId: String, itemName: String, direction: LoanDirection, expectedReturnDate: Long?) {
        // Always clear any existing schedule first — covers edits and the
        // "no expected date / reminders off" cases falling through below.
        cancelForLoan(loanRecordId)

        if (expectedReturnDate == null) return
        if (!reminderPreferences.enabled.first()) return

        val leadDays = reminderPreferences.leadDays.first()
        val triggerAtMillis = expectedReturnDate - TimeUnit.DAYS.toMillis(leadDays.toLong())
        val delayMillis = triggerAtMillis - System.currentTimeMillis()
        if (delayMillis <= 0) return // the lead window has already passed — nothing useful to schedule

        val request = OneTimeWorkRequestBuilder<ReminderWorker>()
            .setInitialDelay(delayMillis, TimeUnit.MILLISECONDS)
            .setInputData(
                workDataOf(
                    ReminderWorker.KEY_RECORD_ID to loanRecordId,
                    ReminderWorker.KEY_ITEM_NAME to itemName,
                    ReminderWorker.KEY_IS_LENT to (direction == LoanDirection.LENT),
                )
            )
            .addTag(tagFor(loanRecordId))
            .build()

        WorkManager.getInstance(appContext).enqueue(request)
        reminderDao.upsert(
            ReminderEntity(
                id = UUID.randomUUID().toString(),
                loanRecordId = loanRecordId,
                triggerAtMillis = triggerAtMillis,
                workRequestId = request.id.toString(),
            )
        )
    }

    override suspend fun cancelForLoan(loanRecordId: String) {
        WorkManager.getInstance(appContext).cancelAllWorkByTag(tagFor(loanRecordId))
        reminderDao.cancelAllForLoan(loanRecordId)
    }

    private fun tagFor(loanRecordId: String) = "reminder_$loanRecordId"
}
