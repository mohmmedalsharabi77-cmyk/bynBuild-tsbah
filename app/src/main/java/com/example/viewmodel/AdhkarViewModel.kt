package com.example.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.AppContainer
import com.example.data.models.DhikrCategory
import com.example.data.models.DhikrEntity
import com.example.data.models.SmartListEntity
import com.example.data.models.SmartListWithItems
import com.example.data.repository.DhikrRepository
import com.example.data.repository.SmartTasbihRepository
import com.example.data.repository.StatsRepository
import com.example.settings.SettingsDataStore
import com.example.utils.FeedbackHelper
import com.example.utils.HijriDateUtils
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

enum class AdhkarTabFilter(val labelAr: String) {
    CATEGORIES("الأقسام"),
    FAVORITES("المفضلة"),
    RECENT("المستخدمة مؤخراً")
}

data class CategorySummary(
    val category: DhikrCategory,
    val totalItems: Int,
    val completedTodayItems: Int
)

data class AdhkarUiState(
    val searchQuery: String = "",
    val searchCategoryFilter: String? = null, // null = all categories
    val selectedTab: AdhkarTabFilter = AdhkarTabFilter.CATEGORIES,
    val categoriesSummary: List<CategorySummary> = emptyList(),
    val searchResults: List<DhikrEntity> = emptyList(),
    val favorites: List<DhikrEntity> = emptyList(),
    val recentlyUsed: List<DhikrEntity> = emptyList(),
    val allAdhkar: List<DhikrEntity> = emptyList(),
    val smartLists: List<SmartListWithItems> = emptyList()
)

class AdhkarViewModel(
    private val dhikrRepository: DhikrRepository,
    private val smartTasbihRepository: SmartTasbihRepository,
    private val statsRepository: StatsRepository,
    private val settingsDataStore: SettingsDataStore,
    private val feedbackHelper: FeedbackHelper
) : ViewModel() {

    private val _searchQuery = MutableStateFlow("")
    private val _searchCategoryFilter = MutableStateFlow<String?>(null)
    private val _selectedTab = MutableStateFlow(AdhkarTabFilter.CATEGORIES)

    val uiState: StateFlow<AdhkarUiState> = combine(
        _searchQuery,
        _searchCategoryFilter,
        _selectedTab,
        dhikrRepository.allAdhkar,
        dhikrRepository.favoriteAdhkar,
        dhikrRepository.recentlyUsedAdhkar,
        smartTasbihRepository.allSmartLists
    ) { values ->
        val query = values[0] as String
        val catFilter = values[1] as String?
        val tab = values[2] as AdhkarTabFilter
        @Suppress("UNCHECKED_CAST")
        val all = values[3] as List<DhikrEntity>
        @Suppress("UNCHECKED_CAST")
        val favs = values[4] as List<DhikrEntity>
        @Suppress("UNCHECKED_CAST")
        val recent = values[5] as List<DhikrEntity>
        @Suppress("UNCHECKED_CAST")
        val smarts = values[6] as List<SmartListWithItems>

        val today = HijriDateUtils.todayDateKey()
        val summaries = DhikrCategory.entries.map { category ->
            val items = all.filter { it.categoryId == category.id }
            val completed = items.count {
                it.lastCompletedDate == today && it.completedTodayCount >= it.targetCount
            }
            CategorySummary(
                category = category,
                totalItems = items.size,
                completedTodayItems = completed
            )
        }

        val normalizedQuery = normalizeArabicForSearch(query)
        val filteredResults = if (normalizedQuery.isBlank() && catFilter == null) {
            emptyList()
        } else {
            all.filter { item ->
                val matchesCat = catFilter == null || item.categoryId == catFilter
                val matchesText = normalizedQuery.isBlank() ||
                    normalizeArabicForSearch(item.title).contains(normalizedQuery) ||
                    normalizeArabicForSearch(item.arabicText).contains(normalizedQuery) ||
                    normalizeArabicForSearch(item.source).contains(normalizedQuery)
                matchesCat && matchesText
            }
        }

        AdhkarUiState(
            searchQuery = query,
            searchCategoryFilter = catFilter,
            selectedTab = tab,
            categoriesSummary = summaries,
            searchResults = filteredResults,
            favorites = favs,
            recentlyUsed = recent,
            allAdhkar = all,
            smartLists = smarts
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = AdhkarUiState()
    )

    fun observeCategory(categoryId: String) = dhikrRepository.getByCategory(categoryId)

    fun setSearchQuery(query: String) {
        _searchQuery.value = query
    }

    fun setSearchCategoryFilter(categoryId: String?) {
        _searchCategoryFilter.value = categoryId
    }

    fun setSelectedTab(tab: AdhkarTabFilter) {
        _selectedTab.value = tab
    }

    fun toggleFavorite(dhikr: DhikrEntity) {
        viewModelScope.launch {
            dhikrRepository.toggleFavorite(dhikr.id, dhikr.isFavorite)
        }
    }

    fun countDhikrInLibrary(dhikr: DhikrEntity) {
        viewModelScope.launch {
            val settings = settingsDataStore.getSnapshot()
            val today = HijriDateUtils.todayDateKey()
            val currentToday = if (dhikr.lastCompletedDate == today) dhikr.completedTodayCount else 0
            if (currentToday < dhikr.targetCount) {
                val reachedNow = (currentToday + 1) == dhikr.targetCount
                dhikrRepository.recordProgress(dhikr.id, 1)
                statsRepository.incrementToday(
                    isIstighfar = dhikr.isIstighfar,
                    dailyGoalTarget = settings.dailyGoal,
                    goalCompletedNow = reachedNow
                )
                if (reachedNow) {
                    feedbackHelper.onGoalReached(
                        vibrationEnabled = settings.vibrationEnabled,
                        vibrationIntensity = settings.vibrationIntensity,
                        soundEnabled = settings.soundEnabled
                    )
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

    fun resetDhikrTodayProgress(dhikr: DhikrEntity) {
        viewModelScope.launch {
            dhikrRepository.resetTodayProgressForDhikr(dhikr.id)
        }
    }

    fun startInTasbih(dhikr: DhikrEntity) {
        viewModelScope.launch {
            settingsDataStore.saveTasbihSession(
                dhikrId = dhikr.id,
                count = 0,
                target = dhikr.targetCount.coerceAtLeast(1),
                activeSmartListId = -1L
            )
        }
    }

    fun createSmartList(
        name: String,
        description: String,
        selectedItems: List<Pair<DhikrEntity, Int>>,
        onCreated: (Long) -> Unit = {}
    ) {
        if (name.isBlank() || selectedItems.isEmpty()) return
        viewModelScope.launch {
            val id = smartTasbihRepository.createSmartList(
                name = name,
                description = description,
                items = selectedItems.map { (dhikr, target) ->
                    dhikr.id to (dhikr.arabicText to target)
                }
            )
            onCreated(id)
        }
    }

    fun deleteSmartList(listId: Long) {
        viewModelScope.launch {
            val settings = settingsDataStore.getSnapshot()
            if (settings.activeSmartListId == listId) {
                settingsDataStore.setActiveSmartListId(-1L)
            }
            smartTasbihRepository.deleteSmartList(listId)
        }
    }

    fun resetSmartList(list: SmartListEntity) {
        viewModelScope.launch {
            smartTasbihRepository.resetSmartListProgress(list)
        }
    }

    private fun normalizeArabicForSearch(input: String): String {
        val diacriticsRegex = Regex("[\\u064B-\\u065F\\u0670\\u06D6-\\u06ED]")
        return input
            .replace(diacriticsRegex, "")
            .replace('أ', 'ا')
            .replace('إ', 'ا')
            .replace('آ', 'ا')
            .replace('ى', 'ي')
            .replace('ة', 'ه')
            .trim()
            .lowercase()
    }

    class Factory(private val container: AppContainer) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return AdhkarViewModel(
                container.dhikrRepository,
                container.smartTasbihRepository,
                container.statsRepository,
                container.settingsDataStore,
                container.feedbackHelper
            ) as T
        }
    }
}
