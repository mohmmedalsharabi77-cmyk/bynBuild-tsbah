package com.example.data.repository

import com.example.data.database.DhikrDao
import com.example.data.models.DhikrEntity
import com.example.utils.HijriDateUtils
import kotlinx.coroutines.flow.Flow

class DhikrRepository(private val dhikrDao: DhikrDao) {

    val allAdhkar: Flow<List<DhikrEntity>> = dhikrDao.getAllAdhkar()
    val favoriteAdhkar: Flow<List<DhikrEntity>> = dhikrDao.getFavoriteAdhkar()
    val recentlyUsedAdhkar: Flow<List<DhikrEntity>> = dhikrDao.getRecentlyUsedAdhkar()

    fun getByCategory(categoryId: String): Flow<List<DhikrEntity>> =
        dhikrDao.getAdhkarByCategory(categoryId)

    fun observeById(id: Int): Flow<DhikrEntity?> = dhikrDao.observeDhikrById(id)

    suspend fun getById(id: Int): DhikrEntity? = dhikrDao.getDhikrById(id)

    suspend fun toggleFavorite(id: Int, currentlyFavorite: Boolean) {
        dhikrDao.setFavorite(id, !currentlyFavorite)
    }

    suspend fun recordProgress(id: Int, delta: Int) {
        dhikrDao.recordProgress(
            id = id,
            delta = delta,
            dateKey = HijriDateUtils.todayDateKey(),
            timestamp = System.currentTimeMillis()
        )
    }

    suspend fun resetTodayProgressForDhikr(id: Int) {
        dhikrDao.resetTodayProgressForDhikr(id)
    }

    suspend fun resetAllUserProgress() {
        dhikrDao.resetAllUserProgress()
    }
}
