package com.example.data.database

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.example.data.models.DailyStatEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface DailyStatDao {
    @Query("SELECT * FROM daily_stats ORDER BY dateKey DESC")
    fun getAllStats(): Flow<List<DailyStatEntity>>

    @Query("SELECT * FROM daily_stats WHERE dateKey = :dateKey LIMIT 1")
    fun observeStatForDate(dateKey: String): Flow<DailyStatEntity?>

    @Query("SELECT * FROM daily_stats WHERE dateKey = :dateKey LIMIT 1")
    suspend fun getStatForDate(dateKey: String): DailyStatEntity?

    @Query("SELECT * FROM daily_stats ORDER BY dateKey DESC")
    suspend fun getAllStatsOnce(): List<DailyStatEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertStat(stat: DailyStatEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(stats: List<DailyStatEntity>)

    @Query("DELETE FROM daily_stats")
    suspend fun clearAll()
}
