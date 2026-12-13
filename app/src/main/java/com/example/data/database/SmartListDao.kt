package com.example.data.database

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import androidx.room.Update
import com.example.data.models.SmartListEntity
import com.example.data.models.SmartListItemEntity
import com.example.data.models.SmartListWithItems
import kotlinx.coroutines.flow.Flow

@Dao
interface SmartListDao {
    @Transaction
    @Query("SELECT * FROM smart_lists ORDER BY createdAt DESC")
    fun getAllSmartLists(): Flow<List<SmartListWithItems>>

    @Transaction
    @Query("SELECT * FROM smart_lists WHERE id = :listId LIMIT 1")
    fun observeSmartList(listId: Long): Flow<SmartListWithItems?>

    @Transaction
    @Query("SELECT * FROM smart_lists WHERE id = :listId LIMIT 1")
    suspend fun getSmartListOnce(listId: Long): SmartListWithItems?

    @Transaction
    @Query("SELECT * FROM smart_lists ORDER BY createdAt DESC")
    suspend fun getAllSmartListsOnce(): List<SmartListWithItems>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertList(list: SmartListEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertItems(items: List<SmartListItemEntity>)

    @Update
    suspend fun updateList(list: SmartListEntity)

    @Update
    suspend fun updateItem(item: SmartListItemEntity)

    @Query("DELETE FROM smart_lists WHERE id = :listId")
    suspend fun deleteList(listId: Long)

    @Query("DELETE FROM smart_lists")
    suspend fun clearAll()

    @Query("UPDATE smart_list_items SET completedCount = 0 WHERE listId = :listId")
    suspend fun resetListItemsProgress(listId: Long)
}
