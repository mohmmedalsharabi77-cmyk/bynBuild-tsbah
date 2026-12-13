package com.example.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.AppContainer
import com.example.data.models.DhikrEntity
import com.example.data.models.SmartListWithItems
import com.example.data.models.TasbihSoundOption
import com.example.data.models.VibrationIntensity
import com.example.data.repository.DhikrRepository
import com.example.data.repository.SmartTasbihRepository
import com.example.data.repository.StatsRepository
import com.example.settings.SettingsDataStore
import com.example.settings.UserSettings
import com.example.utils.FeedbackHelper
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class TasbihUiState(
    val currentCount: Int = 0,
    val targetCount: Int = 33,
    val activeDhikr: DhikrEntity? = null,
    val allAdhkar: List<DhikrEntity> = emptyList(),
    val smartList: SmartListWithItems? = null,
    val isSmartMode: Boolean = false,
    val smartItemIndex: Int = 0,
    val smartListProgressFraction: Float = 0f,
    val canUndo: Boolean = false,
    val vibrationEnabled: Boolean = true,
    val vibrationIntensity: VibrationIntensity = VibrationIntensity.MEDIUM,
    val soundEnabled: Boolean = false,
    val soundOption: TasbihSoundOption = TasbihSoundOption.WOOD,
    val todayTotalTasbih: Long = 0L,
    val goalReachedThisTap: Boolean = false
)

sealed interface TasbihEvent {
    data class GoalCompleted(val dhikrTitle: String, val target: Int) : TasbihEvent
    data class SmartItemAdvanced(val nextText: String) : TasbihEvent
    data class SmartListCompleted(val listName: String, val cycles: Int) : TasbihEvent
}

private data class UndoRecord(
    val dhikrId: Int,
    val isIstighfar: Boolean,
    val previousCount: Int,
    val smartItemId: Long? = null,
    val smartItemPrevCount: Int = 0,
    val smartPrevIndex: Int = 0
)

class TasbihViewModel(
    private val settingsDataStore: SettingsDataStore,
    private val dhikrRepository: DhikrRepository,
    private val smartTasbihRepository: SmartTasbihRepository,
    private val statsRepository: StatsRepository,
    private val feedbackHelper: FeedbackHelper
) : ViewModel() {

    private val undoStack = MutableStateFlow<List<UndoRecord>>(emptyList())
    private val _events = MutableSharedFlow<TasbihEvent>(extraBufferCapacity = 4)
    val events = _events.asSharedFlow()

    @OptIn(ExperimentalCoroutinesApi::class)
    private val activeSmartListFlow = settingsDataStore.settingsFlow
        .flatMapLatest { settings ->
            if (settings.activeSmartListId > 0L) {
                smartTasbihRepository.observeSmartList(settings.activeSmartListId)
            } else {
                flowOf(null)
            }
        }

    val allSmartLists: StateFlow<List<SmartListWithItems>> = smartTasbihRepository.allSmartLists
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    val uiState: StateFlow<TasbihUiState> = combine(
        settingsDataStore.settingsFlow,
        dhikrRepository.allAdhkar,
        activeSmartListFlow,
        statsRepository.observeTodayStat(),
        undoStack
    ) { settings, allAdhkar, smartList, todayStat, undoList ->
        val orderedItems = smartList?.orderedItems.orEmpty()
        val isSmart = smartList != null && orderedItems.isNotEmpty()
        if (isSmart && smartList != null) {
            val safeIndex = smartList.list.currentItemIndex.coerceIn(0, orderedItems.lastIndex)
            val currentItem = orderedItems[safeIndex]
            val matchingDhikr = allAdhkar.firstOrNull { it.id == currentItem.dhikrId }
                ?: DhikrEntity(
                    id = currentItem.dhikrId,
                    categoryId = "tasbih",
                    title = smartList.list.name,
                    arabicText = currentItem.dhikrTextSnapshot,
                    targetCount = currentItem.targetCount,
                    source = "قائمة أذكار شخصية",
                    authenticityGrade = "ذكر مشروع"
                )
            TasbihUiState(
                currentCount = currentItem.completedCount,
                targetCount = currentItem.targetCount,
                activeDhikr = matchingDhikr,
                allAdhkar = allAdhkar,
                smartList = smartList,
                isSmartMode = true,
                smartItemIndex = safeIndex,
                smartListProgressFraction = smartList.progressFraction,
                canUndo = undoList.isNotEmpty(),
                vibrationEnabled = settings.vibrationEnabled,
                vibrationIntensity = settings.vibrationIntensity,
                soundEnabled = settings.soundEnabled,
                soundOption = settings.soundOption,
                todayTotalTasbih = todayStat?.totalTasbih ?: 0L
            )
        } else {
            val activeDhikr = allAdhkar.firstOrNull { it.id == settings.currentTasbihDhikrId }
                ?: allAdhkar.firstOrNull()
            TasbihUiState(
                currentCount = settings.currentTasbihCount,
                targetCount = settings.currentTasbihTarget,
                activeDhikr = activeDhikr,
                allAdhkar = allAdhkar,
                smartList = null,
                isSmartMode = false,
                smartItemIndex = 0,
                smartListProgressFraction = 0f,
                canUndo = undoList.isNotEmpty(),
                vibrationEnabled = settings.vibrationEnabled,
                vibrationIntensity = settings.vibrationIntensity,
                soundEnabled = settings.soundEnabled,
                soundOption = settings.soundOption,
                todayTotalTasbih = todayStat?.totalTasbih ?: 0L
            )
        }
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = TasbihUiState()
    )

    fun increment() {
        val state = uiState.value
        val activeDhikr = state.activeDhikr ?: return

        viewModelScope.launch {
            val settings = settingsDataStore.getSnapshot()
            val smartList = state.smartList

            if (state.isSmartMode && smartList != null) {
                val ordered = smartList.orderedItems
                val idx = state.smartItemIndex.coerceIn(0, ordered.lastIndex)
                val item = ordered[idx]
                val prevCount = item.completedCount
                val newCount = prevCount + 1
                val reachedTarget = newCount >= item.targetCount

                undoStack.value = (undoStack.value + UndoRecord(
                    dhikrId = activeDhikr.id,
                    isIstighfar = activeDhikr.isIstighfar,
                    previousCount = prevCount,
                    smartItemId = item.id,
                    smartItemPrevCount = prevCount,
                    smartPrevIndex = idx
                )).takeLast(50)

                if (reachedTarget) {
                    feedbackHelper.onGoalReached(
                        vibrationEnabled = settings.vibrationEnabled,
                        vibrationIntensity = settings.vibrationIntensity,
                        soundEnabled = settings.soundEnabled
                    )
                    smartTasbihRepository.updateItemProgress(item, item.targetCount)
                    statsRepository.incrementToday(
                        isIstighfar = activeDhikr.isIstighfar,
                        dailyGoalTarget = settings.dailyGoal,
                        goalCompletedNow = true
                    )
                    dhikrRepository.recordProgress(activeDhikr.id, 1)

                    if (idx < ordered.lastIndex) {
                        val nextIdx = idx + 1
                        smartTasbihRepository.updateListSession(smartList.list, nextIdx)
                        _events.tryEmit(TasbihEvent.SmartItemAdvanced(ordered[nextIdx].dhikrTextSnapshot))
                    } else {
                        val newCycles = smartList.list.completedCycles + 1
                        smartTasbihRepository.updateListSession(
                            smartList.list,
                            currentIndex = idx,
                            completedCycles = newCycles
                        )
                        _events.tryEmit(TasbihEvent.SmartListCompleted(smartList.list.name, newCycles))
                    }
                } else {
                    feedbackHelper.onTasbihTap(
                        vibrationEnabled = settings.vibrationEnabled,
                        vibrationIntensity = settings.vibrationIntensity,
                        soundEnabled = settings.soundEnabled,
                        soundOption = settings.soundOption
                    )
                    smartTasbihRepository.updateItemProgress(item, newCount)
                    statsRepository.incrementToday(
                        isIstighfar = activeDhikr.isIstighfar,
                        dailyGoalTarget = settings.dailyGoal
                    )
                    dhikrRepository.recordProgress(activeDhikr.id, 1)
                }
            } else {
                val prevCount = settings.currentTasbihCount
                val target = settings.currentTasbihTarget.coerceAtLeast(1)
                val newCount = prevCount + 1
                val reachedTargetNow = newCount == target

                undoStack.value = (undoStack.value + UndoRecord(
                    dhikrId = activeDhikr.id,
                    isIstighfar = activeDhikr.isIstighfar,
                    previousCount = prevCount
                )).takeLast(50)

                // Persist immediately after every single tap
                settingsDataStore.updateCurrentCount(newCount)
                dhikrRepository.recordProgress(activeDhikr.id, 1)
                statsRepository.incrementToday(
                    isIstighfar = activeDhikr.isIstighfar,
                    dailyGoalTarget = settings.dailyGoal,
                    goalCompletedNow = reachedTargetNow
                )

                if (reachedTargetNow) {
                    feedbackHelper.onGoalReached(
                        vibrationEnabled = settings.vibrationEnabled,
                        vibrationIntensity = settings.vibrationIntensity,
                        soundEnabled = settings.soundEnabled
                    )
                    _events.tryEmit(TasbihEvent.GoalCompleted(activeDhikr.title, target))
                } else {
                    feedbackHelper.onTasbihTap(
                        vibrationEnabled = settings.vibrationEnabled,
                        vibrationIntensity = settings.vibrationIntensity,
                        soundEnabled = settings.soundEnabled,
                        soundOption = settings.soundOption
                    )
                }
            }
        }
    }

    fun undo() {
        val stack = undoStack.value
        val last = stack.lastOrNull() ?: return
        undoStack.value = stack.dropLast(1)

        viewModelScope.launch {
            statsRepository.decrementToday(last.isIstighfar)
            if (last.smartItemId != null) {
                val smartList = uiState.value.smartList
                if (smartList != null) {
                    val item = smartList.items.firstOrNull { it.id == last.smartItemId }
                    if (item != null) {
                        smartTasbihRepository.updateItemProgress(item, last.smartItemPrevCount)
                        smartTasbihRepository.updateListSession(smartList.list, last.smartPrevIndex)
                    }
                }
            } else {
                settingsDataStore.updateCurrentCount(last.previousCount)
            }
        }
    }

    fun resetCounter() {
        viewModelScope.launch {
            val state = uiState.value
            undoStack.value = emptyList()
            if (state.isSmartMode && state.smartList != null) {
                smartTasbihRepository.resetSmartListProgress(state.smartList.list)
            } else {
                settingsDataStore.updateCurrentCount(0)
            }
        }
    }

    fun selectDhikr(dhikr: DhikrEntity, resetCount: Boolean = true) {
        viewModelScope.launch {
            undoStack.value = emptyList()
            val target = dhikr.targetCount.coerceAtLeast(1)
            val current = if (resetCount) 0 else settingsDataStore.getSnapshot().currentTasbihCount
            settingsDataStore.saveTasbihSession(
                dhikrId = dhikr.id,
                count = current,
                target = target,
                activeSmartListId = -1L
            )
        }
    }

    fun selectTarget(newTarget: Int) {
        if (newTarget <= 0) return
        viewModelScope.launch {
            settingsDataStore.updateCurrentTarget(newTarget)
        }
    }

    fun toggleVibration() {
        viewModelScope.launch {
            val current = settingsDataStore.getSnapshot().vibrationEnabled
            settingsDataStore.setVibrationEnabled(!current)
        }
    }

    fun toggleSound() {
        viewModelScope.launch {
            val current = settingsDataStore.getSnapshot().soundEnabled
            settingsDataStore.setSoundEnabled(!current)
        }
    }

    fun startSmartList(listId: Long) {
        viewModelScope.launch {
            undoStack.value = emptyList()
            val smartList = smartTasbihRepository.getSmartListOnce(listId) ?: return@launch
            val ordered = smartList.orderedItems
            if (ordered.isEmpty()) return@launch
            val safeIdx = smartList.list.currentItemIndex.coerceIn(0, ordered.lastIndex)
            val item = ordered[safeIdx]
            settingsDataStore.saveTasbihSession(
                dhikrId = item.dhikrId,
                count = item.completedCount,
                target = item.targetCount,
                activeSmartListId = listId
            )
        }
    }

    fun selectSmartListItem(index: Int) {
        viewModelScope.launch {
            val smartList = uiState.value.smartList ?: return@launch
            val ordered = smartList.orderedItems
            if (index !in ordered.indices) return@launch
            smartTasbihRepository.updateListSession(smartList.list, index)
        }
    }

    fun restartSmartListCycle() {
        viewModelScope.launch {
            val smartList = uiState.value.smartList ?: return@launch
            smartTasbihRepository.resetSmartListProgress(smartList.list)
        }
    }

    fun exitSmartListMode() {
        viewModelScope.launch {
            undoStack.value = emptyList()
            settingsDataStore.setActiveSmartListId(-1L)
        }
    }

    class Factory(private val container: AppContainer) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return TasbihViewModel(
                container.settingsDataStore,
                container.dhikrRepository,
                container.smartTasbihRepository,
                container.statsRepository,
                container.feedbackHelper
            ) as T
        }
    }
}
