package com.example.data.database

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.sqlite.db.SupportSQLiteDatabase
import com.example.data.models.DailyStatEntity
import com.example.data.models.DhikrEntity
import com.example.data.models.ReminderEntity
import com.example.data.models.SmartListEntity
import com.example.data.models.SmartListItemEntity
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

@Database(
    entities = [
        DhikrEntity::class,
        DailyStatEntity::class,
        SmartListEntity::class,
        SmartListItemEntity::class,
        ReminderEntity::class
    ],
    version = 1,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun dhikrDao(): DhikrDao
    abstract fun dailyStatDao(): DailyStatDao
    abstract fun smartListDao(): SmartListDao
    abstract fun reminderDao(): ReminderDao

    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        fun getInstance(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "tasbih_adhkar.db"
                )
                    .addCallback(SeedCallback())
                    .build()
                INSTANCE = instance
                instance
            }
        }

        private class SeedCallback : Callback() {
            override fun onCreate(db: SupportSQLiteDatabase) {
                super.onCreate(db)
                INSTANCE?.let { database ->
                    CoroutineScope(Dispatchers.IO).launch {
                        seedIfEmpty(database)
                    }
                }
            }
        }

        suspend fun seedIfEmpty(database: AppDatabase) {
            val dhikrDao = database.dhikrDao()
            if (dhikrDao.getCount() == 0) {
                dhikrDao.insertAll(DhikrSeedData.getInitialAdhkar())
            }
            val reminderDao = database.reminderDao()
            if (reminderDao.getAllRemindersOnce().isEmpty()) {
                reminderDao.insertDefaults(DhikrSeedData.getDefaultReminders())
            }
            val smartListDao = database.smartListDao()
            if (smartListDao.getAllSmartListsOnce().isEmpty()) {
                val listId = smartListDao.insertList(
                    SmartListEntity(
                        name = "تسابيح ما بعد الصلاة",
                        description = "سنة التسبيح والتحميد والتكبير ٣٣ مرة ثم تمام المائة"
                    )
                )
                smartListDao.insertItems(
                    listOf(
                        SmartListItemEntity(
                            listId = listId,
                            dhikrId = 504,
                            dhikrTextSnapshot = "سُبْحَانَ اللَّهِ.",
                            targetCount = 33,
                            sortOrder = 0
                        ),
                        SmartListItemEntity(
                            listId = listId,
                            dhikrId = 505,
                            dhikrTextSnapshot = "الْحَمْدُ لِلَّهِ.",
                            targetCount = 33,
                            sortOrder = 1
                        ),
                        SmartListItemEntity(
                            listId = listId,
                            dhikrId = 506,
                            dhikrTextSnapshot = "اللَّهُ أَكْبَرُ.",
                            targetCount = 33,
                            sortOrder = 2
                        ),
                        SmartListItemEntity(
                            listId = listId,
                            dhikrId = 507,
                            dhikrTextSnapshot = "لَا إِلَهَ إِلَّا اللَّهُ وَحْدَهُ لَا شَرِيكَ لَهُ، لَهُ الْمُلْكُ وَلَهُ الْحَمْدُ وَهُوَ عَلَى كُلِّ شَيْءٍ قَدِيرٌ.",
                            targetCount = 1,
                            sortOrder = 3
                        )
                    )
                )
            }
        }
    }
}
