package com.example.data.repository

import com.example.data.database.ReminderDao
import com.example.data.models.ReminderEntity
import com.example.notifications.ReminderScheduler
import kotlinx.coroutines.flow.Flow

class ReminderRepository(
    private val reminderDao: ReminderDao,
    private val scheduler: ReminderScheduler
) {
    val reminders: Flow<List<ReminderEntity>> = reminderDao.getAllReminders()

    suspend fun saveAndSchedule(reminder: ReminderEntity) {
        reminderDao.upsertReminder(reminder)
        if (reminder.isEnabled) {
            scheduler.scheduleReminder(reminder)
        } else {
            scheduler.cancelReminder(reminder.id)
        }
    }

    suspend fun rescheduleAllEnabled() {
        reminderDao.getAllRemindersOnce().forEach { reminder ->
            if (reminder.isEnabled) {
                scheduler.scheduleReminder(reminder)
            }
        }
    }
}
