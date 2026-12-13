package com.example.data.database

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.example.data.models.DhikrEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface DhikrDao {
    @Query("SELECT * FROM adhkar ORDER BY sortOrder ASC, id ASC")
    fun getAllAdhkar(): Flow<List<DhikrEntity>>

    @Query("SELECT * FROM adhkar WHERE categoryId = :categoryId ORDER BY sortOrder ASC, id ASC")
    fun getAdhkarByCategory(categoryId: String): Flow<List<DhikrEntity>>

    @Query("SELECT * FROM adhkar WHERE isFavorite = 1 ORDER BY lastUsedAt DESC, id ASC")
    fun getFavoriteAdhkar(): Flow<List<DhikrEntity>>

    @Query("SELECT * FROM adhkar WHERE lastUsedAt > 0 ORDER BY lastUsedAt DESC LIMIT 10")
    fun getRecentlyUsedAdhkar(): Flow<List<DhikrEntity>>

    @Query("SELECT * FROM adhkar WHERE id = :id LIMIT 1")
    fun observeDhikrById(id: Int): Flow<DhikrEntity?>

    @Query("SELECT * FROM adhkar WHERE id = :id LIMIT 1")
    suspend fun getDhikrById(id: Int): DhikrEntity?

    @Query("SELECT COUNT(*) FROM adhkar")
    suspend fun getCount(): Int

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertAll(items: List<DhikrEntity>)

    @Query("UPDATE adhkar SET isFavorite = :isFavorite WHERE id = :id")
    suspend fun setFavorite(id: Int, isFavorite: Boolean)

    @Query("UPDATE adhkar SET isFavorite = 0")
    suspend fun clearAllFavorites()

    @Query(
        """
        UPDATE adhkar
        SET completedTodayCount = CASE WHEN lastCompletedDate = :dateKey THEN completedTodayCount + :delta ELSE :delta END,
            lastCompletedDate = :dateKey,
            totalCountAllTime = totalCountAllTime + :delta,
            lastUsedAt = :timestamp
        WHERE id = :id
        """
    )
    suspend fun recordProgress(id: Int, delta: Int, dateKey: String, timestamp: Long)

    @Query("UPDATE adhkar SET totalCountAllTime = :count WHERE id = :id")
    suspend fun setTotalCountAllTime(id: Int, count: Long)

    @Query("UPDATE adhkar SET completedTodayCount = 0, lastCompletedDate = '' WHERE id = :id")
    suspend fun resetTodayProgressForDhikr(id: Int)

    @Query("UPDATE adhkar SET completedTodayCount = 0, lastCompletedDate = '', totalCountAllTime = 0, lastUsedAt = 0, isFavorite = 0")
    suspend fun resetAllUserProgress()

    @Query("SELECT * FROM adhkar")
    suspend fun getAllAdhkarOnce(): List<DhikrEntity>
}
