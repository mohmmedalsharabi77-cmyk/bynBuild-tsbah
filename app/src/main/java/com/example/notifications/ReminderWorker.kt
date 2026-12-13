package com.example.notifications

import android.content.Context
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import com.example.data.database.AppDatabase

class ReminderWorker(
    appContext: Context,
    params: WorkerParameters
) : CoroutineWorker(appContext, params) {

    override suspend fun doWork(): Result {
        val reminderId = inputData.getString(KEY_REMINDER_ID) ?: return Result.failure()
        val database = AppDatabase.getInstance(applicationContext)
        val reminder = database.reminderDao().getReminderById(reminderId) ?: return Result.success()

        if (reminder.isEnabled) {
            NotificationHelper.showReminderNotification(
                context = applicationContext,
                reminderId = reminder.id,
                title = reminder.title,
                message = reminder.message,
                soundUri = reminder.soundUri
            )
            // Schedule the next occurrence for tomorrow at the configured hour & minute
            ReminderScheduler(applicationContext).scheduleReminder(reminder, forceNextDay = true)
        }
        return Result.success()
    }

    companion object {
        const val KEY_REMINDER_ID = "reminder_id"
    }
}
