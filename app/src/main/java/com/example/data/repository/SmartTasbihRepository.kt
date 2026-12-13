package com.example.data.repository

import com.example.data.database.SmartListDao
import com.example.data.models.SmartListEntity
import com.example.data.models.SmartListItemEntity
import com.example.data.models.SmartListWithItems
import kotlinx.coroutines.flow.Flow

class SmartTasbihRepository(private val smartListDao: SmartListDao) {

    val allSmartLists: Flow<List<SmartListWithItems>> = smartListDao.getAllSmartLists()

    fun observeSmartList(listId: Long): Flow<SmartListWithItems?> =
        smartListDao.observeSmartList(listId)

    suspend fun getSmartListOnce(listId: Long): SmartListWithItems? =
        smartListDao.getSmartListOnce(listId)

    suspend fun createSmartList(
        name: String,
        description: String,
        items: List<Pair<Int, Pair<String, Int>>> // dhikrId to (text, targetCount)
    ): Long {
        val listId = smartListDao.insertList(
            SmartListEntity(
                name = name.trim(),
                description = description.trim()
            )
        )
        val entities = items.mapIndexed { index, pair ->
            SmartListItemEntity(
                listId = listId,
                dhikrId = pair.first,
                dhikrTextSnapshot = pair.second.first,
                targetCount = pair.second.second.coerceAtLeast(1),
                sortOrder = index
            )
        }
        smartListDao.insertItems(entities)
        return listId
    }

    suspend fun updateItemProgress(item: SmartListItemEntity, newCount: Int) {
        smartListDao.updateItem(item.copy(completedCount = newCount.coerceAtLeast(0)))
    }

    suspend fun updateListSession(list: SmartListEntity, currentIndex: Int, completedCycles: Int = list.completedCycles) {
        smartListDao.updateList(
            list.copy(
                currentItemIndex = currentIndex,
                completedCycles = completedCycles
            )
        )
    }

    suspend fun resetSmartListProgress(list: SmartListEntity) {
        smartListDao.resetListItemsProgress(list.id)
        smartListDao.updateList(list.copy(currentItemIndex = 0, currentItemProgress = 0))
    }

    suspend fun deleteSmartList(listId: Long) {
        smartListDao.deleteList(listId)
    }
}
