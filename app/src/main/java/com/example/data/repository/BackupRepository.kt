package com.example.data.repository

import android.content.Context
import android.net.Uri
import com.example.data.database.AppDatabase
import com.example.data.models.BackupPayload
import com.example.data.models.BackupSmartList
import com.example.data.models.BackupSmartListItem
import com.example.data.models.SmartListEntity
import com.example.data.models.SmartListItemEntity
import com.example.settings.SettingsDataStore
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.serialization.json.Json

class BackupRepository(
    private val context: Context,
    private val database: AppDatabase,
    private val settingsDataStore: SettingsDataStore,
    private val reminderRepository: ReminderRepository
) {
    private val json = Json {
        prettyPrint = true
        ignoreUnknownKeys = true
    }

    suspend fun exportToUri(uri: Uri): Result<Unit> = withContext(Dispatchers.IO) {
        runCatching {
            val settings = settingsDataStore.getSnapshot()
            val stats = database.dailyStatDao().getAllStatsOnce()
            val adhkar = database.dhikrDao().getAllAdhkarOnce()
            val smartLists = database.smartListDao().getAllSmartListsOnce()
            val reminders = database.reminderDao().getAllRemindersOnce()

            val payload = BackupPayload(
                version = 1,
                exportedAt = System.currentTimeMillis(),
                dailyStats = stats,
                favoriteDhikrIds = adhkar.filter { it.isFavorite }.map { it.id },
                dhikrTotalCounts = adhkar.filter { it.totalCountAllTime > 0L }
                    .associate { it.id to it.totalCountAllTime },
                smartLists = smartLists.map { sw ->
                    BackupSmartList(
                        name = sw.list.name,
                        description = sw.list.description,
                        currentItemIndex = sw.list.currentItemIndex,
                        completedCycles = sw.list.completedCycles,
                        items = sw.orderedItems.map { item ->
                            BackupSmartListItem(
                                dhikrId = item.dhikrId,
                                dhikrTextSnapshot = item.dhikrTextSnapshot,
                                targetCount = item.targetCount,
                                completedCount = item.completedCount,
                                sortOrder = item.sortOrder
                            )
                        }
                    )
                },
                reminders = reminders,
                dailyGoal = settings.dailyGoal,
                currentTasbihDhikrId = settings.currentTasbihDhikrId,
                currentTasbihCount = settings.currentTasbihCount,
                currentTasbihTarget = settings.currentTasbihTarget
            )

            val encoded = json.encodeToString(payload)
            context.contentResolver.openOutputStream(uri)?.use { stream ->
                stream.write(encoded.toByteArray(Charsets.UTF_8))
                stream.flush()
            } ?: error("تعذر فتح ملف التصدير")
        }
    }

    suspend fun importFromUri(uri: Uri): Result<Unit> = withContext(Dispatchers.IO) {
        runCatching {
            val content = context.contentResolver.openInputStream(uri)?.use { stream ->
                stream.bufferedReader(Charsets.UTF_8).readText()
            } ?: error("تعذر قراءة ملف النسخة الاحتياطية")

            val payload = json.decodeFromString<BackupPayload>(content)

            database.dailyStatDao().clearAll()
            if (payload.dailyStats.isNotEmpty()) {
                database.dailyStatDao().insertAll(payload.dailyStats)
            }

            val dhikrDao = database.dhikrDao()
            dhikrDao.clearAllFavorites()
            payload.favoriteDhikrIds.forEach { id ->
                dhikrDao.setFavorite(id, true)
            }
            payload.dhikrTotalCounts.forEach { (id, total) ->
                dhikrDao.setTotalCountAllTime(id, total)
            }

            database.smartListDao().clearAll()
            payload.smartLists.forEach { bList ->
                val listId = database.smartListDao().insertList(
                    SmartListEntity(
                        name = bList.name,
                        description = bList.description,
                        currentItemIndex = bList.currentItemIndex,
                        completedCycles = bList.completedCycles
                    )
                )
                database.smartListDao().insertItems(
                    bList.items.map { item ->
                        SmartListItemEntity(
                            listId = listId,
                            dhikrId = item.dhikrId,
                            dhikrTextSnapshot = item.dhikrTextSnapshot,
                            targetCount = item.targetCount,
                            completedCount = item.completedCount,
                            sortOrder = item.sortOrder
                        )
                    }
                )
            }

            payload.reminders.forEach { reminder ->
                reminderRepository.saveAndSchedule(reminder)
            }

            settingsDataStore.setDailyGoal(payload.dailyGoal)
            settingsDataStore.saveTasbihSession(
                dhikrId = payload.currentTasbihDhikrId,
                count = payload.currentTasbihCount,
                target = payload.currentTasbihTarget,
                activeSmartListId = -1L
            )
        }
    }
}
