package com.carlyonapps.lendrecord.data.reminders

import android.Manifest
import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.Context
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import com.carlyonapps.lendrecord.data.R

const val REMINDER_CHANNEL_ID = "due_date_reminders"
const val REMINDER_DEEP_LINK_EXTRA = "openRecordId"

/** Part 12 — fires once, at the due-date-minus-lead-time moment scheduled by
 *  [WorkManagerReminderScheduler]. Everything it needs travels in [inputData]
 *  rather than being looked up from the database here, so this worker needs
 *  no DI/custom WorkerFactory — WorkManager's default reflective instantiation
 *  (Context, WorkerParameters) is all it requires. */
class ReminderWorker(appContext: Context, params: WorkerParameters) : CoroutineWorker(appContext, params) {

    override suspend fun doWork(): Result {
        val recordId = inputData.getString(KEY_RECORD_ID) ?: return Result.failure()
        val itemName = inputData.getString(KEY_ITEM_NAME) ?: return Result.failure()
        val isLent = inputData.getBoolean(KEY_IS_LENT, true)
        showNotification(applicationContext, recordId, itemName, isLent)
        return Result.success()
    }

    private fun showNotification(context: Context, recordId: String, itemName: String, isLent: Boolean) {
        ensureChannel(context)

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
            ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED
        ) {
            return // user never granted (or revoked) notification permission — nothing we can do
        }

        // Launch intent rather than a direct Activity reference: `data` sits
        // below `app` in the module graph and can't see MainActivity.
        val contentIntent = context.packageManager.getLaunchIntentForPackage(context.packageName)?.apply {
            putExtra(REMINDER_DEEP_LINK_EXTRA, recordId)
        }
        val pendingIntent = contentIntent?.let {
            android.app.PendingIntent.getActivity(
                context, recordId.hashCode(), it,
                android.app.PendingIntent.FLAG_UPDATE_CURRENT or android.app.PendingIntent.FLAG_IMMUTABLE,
            )
        }

        val title = if (isLent) "Return due soon" else "Return it soon"
        val body = if (isLent) "$itemName is due back from the person you lent it to." else "$itemName is due back to its owner."

        val notification = NotificationCompat.Builder(context, REMINDER_CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_notification)
            .setContentTitle(title)
            .setContentText(body)
            .setStyle(NotificationCompat.BigTextStyle().bigText(body))
            .setPriority(NotificationCompat.PRIORITY_DEFAULT)
            .setAutoCancel(true)
            .apply { pendingIntent?.let { setContentIntent(it) } }
            .build()

        NotificationManagerCompat.from(context).notify(recordId.hashCode(), notification)
    }

    private fun ensureChannel(context: Context) {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.O) return
        val manager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        if (manager.getNotificationChannel(REMINDER_CHANNEL_ID) != null) return
        manager.createNotificationChannel(
            NotificationChannel(REMINDER_CHANNEL_ID, "Due-date reminders", NotificationManager.IMPORTANCE_DEFAULT).apply {
                description = "Reminds you when something you've lent or borrowed is due back"
            }
        )
    }

    companion object {
        const val KEY_RECORD_ID = "recordId"
        const val KEY_ITEM_NAME = "itemName"
        const val KEY_IS_LENT = "isLent"
    }
}
