package com.example.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.AppContainer
import com.example.data.models.DhikrEntity
import com.example.data.repository.DhikrRepository
import com.example.data.repository.StatsRepository
import com.example.settings.SettingsDataStore
import com.example.settings.UserSettings
import com.example.utils.HijriDateUtils
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn

data class DashboardUiState(
    val greeting: String = HijriDateUtils.getGreetingAr(),
    val userName: String = "",
    val hijriDate: String = HijriDateUtils.getHijriDateAr(),
    val gregorianDate: String = HijriDateUtils.getGregorianDateAr(),
    val dailyFaithPhrase: String = HijriDateUtils.getDailyFaithPhrase(),
    val todayTasbih: Long = 0L,
    val todayIstighfar: Long = 0L,
    val dailyGoal: Int = 100,
    val dailyProgress: Float = 0f,
    val lastUsedDhikr: DhikrEntity? = null,
    val totalAllTimeTasbih: Long = 0L,
    val encouragementTitle: String = "",
    val encouragementBody: String = ""
)

class MainViewModel(
    settingsDataStore: SettingsDataStore,
    dhikrRepository: DhikrRepository,
    statsRepository: StatsRepository
) : ViewModel() {

    val userSettings: StateFlow<UserSettings> = settingsDataStore.settingsFlow
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = UserSettings()
        )

    val dashboardState: StateFlow<DashboardUiState> = combine(
        settingsDataStore.settingsFlow,
        statsRepository.observeTodayStat(),
        statsRepository.allStats,
        dhikrRepository.recentlyUsedAdhkar,
        dhikrRepository.allAdhkar
    ) { settings, todayStat, allStats, recentList, allAdhkar ->
        val todayTasbih = todayStat?.totalTasbih ?: 0L
        val todayIstighfar = todayStat?.totalIstighfar ?: 0L
        val goal = settings.dailyGoal.coerceAtLeast(1)
        val progress = (todayTasbih.toFloat() / goal.toFloat()).coerceIn(0f, 1f)
        val totalAllTime = allStats.sumOf { it.totalTasbih }
        val lastDhikr = recentList.firstOrNull()
            ?: allAdhkar.firstOrNull { it.id == settings.currentTasbihDhikrId }
            ?: allAdhkar.firstOrNull()

        val (encTitle, encBody) = when {
            todayTasbih == 0L -> "ابدأ يومك بذكر الله" to "بضع تسبيحات الآن تملأ قلبك طمأنينة وبركة وتفتح لك أبواب الخير."
            todayTasbih < goal -> "أنت على الطريق المبارك" to "تبقّى لك ${goal - todayTasbih} ذكراً فقط لإتمام هدفك اليومي، واصل المسير!"
            else -> "ما شاء الله، أتممت هدفك اليومي!" to "هنيئاً لك هذا الحصاد الطيب، والزيادة في الذكر نورٌ ورفعة في الدرجات."
        }

        DashboardUiState(
            greeting = HijriDateUtils.getGreetingAr(),
            userName = settings.userName,
            hijriDate = HijriDateUtils.getHijriDateAr(),
            gregorianDate = HijriDateUtils.getGregorianDateAr(),
            dailyFaithPhrase = HijriDateUtils.getDailyFaithPhrase(),
            todayTasbih = todayTasbih,
            todayIstighfar = todayIstighfar,
            dailyGoal = goal,
            dailyProgress = progress,
            lastUsedDhikr = lastDhikr,
            totalAllTimeTasbih = totalAllTime,
            encouragementTitle = encTitle,
            encouragementBody = encBody
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = DashboardUiState()
    )

    class Factory(private val container: AppContainer) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return MainViewModel(
                container.settingsDataStore,
                container.dhikrRepository,
                container.statsRepository
            ) as T
        }
    }
}
