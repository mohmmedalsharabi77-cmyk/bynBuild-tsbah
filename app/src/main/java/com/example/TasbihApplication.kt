package com.example

import android.app.Application
import android.content.Context
import com.example.data.database.AppDatabase
import com.example.data.repository.BackupRepository
import com.example.data.repository.DhikrRepository
import com.example.data.repository.ReminderRepository
import com.example.data.repository.SmartTasbihRepository
import com.example.data.repository.StatsRepository
import com.example.notifications.ReminderScheduler
import com.example.settings.SettingsDataStore
import com.example.utils.FeedbackHelper
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch

class AppContainer(context: Context) {
    val database: AppDatabase = AppDatabase.getInstance(context)
    val settingsDataStore = SettingsDataStore(context)
    val feedbackHelper = FeedbackHelper(context)
    val reminderScheduler = ReminderScheduler(context)

    val dhikrRepository = DhikrRepository(database.dhikrDao())
    val statsRepository = StatsRepository(database.dailyStatDao())
    val smartTasbihRepository = SmartTasbihRepository(database.smartListDao())
    val reminderRepository = ReminderRepository(database.reminderDao(), reminderScheduler)
    val backupRepository = BackupRepository(context, database, settingsDataStore, reminderRepository)
}

class TasbihApplication : Application() {
    lateinit var container: AppContainer
        private set

    private val appScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    override fun onCreate() {
        super.onCreate()
        container = AppContainer(this)
        appScope.launch {
            AppDatabase.seedIfEmpty(container.database)
            container.reminderRepository.rescheduleAllEnabled()
        }
    }
}
