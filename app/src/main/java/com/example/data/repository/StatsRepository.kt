package com.example.data.repository

import com.example.data.database.DailyStatDao
import com.example.data.models.DailyStatEntity
import com.example.utils.HijriDateUtils
import kotlinx.coroutines.flow.Flow

class StatsRepository(private val dailyStatDao: DailyStatDao) {

    val allStats: Flow<List<DailyStatEntity>> = dailyStatDao.getAllStats()

    fun observeTodayStat(): Flow<DailyStatEntity?> =
        dailyStatDao.observeStatForDate(HijriDateUtils.todayDateKey())

    suspend fun incrementToday(isIstighfar: Boolean, dailyGoalTarget: Int, goalCompletedNow: Boolean = false) {
        val today = HijriDateUtils.todayDateKey()
        val existing = dailyStatDao.getStatForDate(today) ?: DailyStatEntity(
            dateKey = today,
            dailyGoalTarget = dailyGoalTarget
        )
        val updated = existing.copy(
            totalTasbih = existing.totalTasbih + 1L,
            totalIstighfar = existing.totalIstighfar + if (isIstighfar) 1L else 0L,
            completedGoals = existing.completedGoals + if (goalCompletedNow) 1 else 0,
            dailyGoalTarget = dailyGoalTarget
        )
        dailyStatDao.upsertStat(updated)
    }

    suspend fun decrementToday(isIstighfar: Boolean) {
        val today = HijriDateUtils.todayDateKey()
        val existing = dailyStatDao.getStatForDate(today) ?: return
        val updated = existing.copy(
            totalTasbih = (existing.totalTasbih - 1L).coerceAtLeast(0L),
            totalIstighfar = if (isIstighfar) (existing.totalIstighfar - 1L).coerceAtLeast(0L) else existing.totalIstighfar
        )
        dailyStatDao.upsertStat(updated)
    }

    suspend fun recordGoalCompleted(dailyGoalTarget: Int) {
        val today = HijriDateUtils.todayDateKey()
        val existing = dailyStatDao.getStatForDate(today) ?: DailyStatEntity(
            dateKey = today,
            dailyGoalTarget = dailyGoalTarget
        )
        dailyStatDao.upsertStat(
            existing.copy(
                completedGoals = existing.completedGoals + 1,
                dailyGoalTarget = dailyGoalTarget
            )
        )
    }

    suspend fun clearAll() {
        dailyStatDao.clearAll()
    }
}
