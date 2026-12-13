package com.example.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.AppContainer
import com.example.data.models.DailyStatEntity
import com.example.data.repository.StatsRepository
import com.example.settings.SettingsDataStore
import com.example.utils.HijriDateUtils
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn

data class ChartDayPoint(
    val dateKey: String,
    val label: String,
    val totalTasbih: Long,
    val totalIstighfar: Long
)

data class StatsUiState(
    val totalTasbihAllTime: Long = 0L,
    val totalIstighfarAllTime: Long = 0L,
    val todayTasbih: Long = 0L,
    val todayIstighfar: Long = 0L,
    val dailyGoal: Int = 100,
    val weeklyTasbih: Long = 0L,
    val monthlyTasbih: Long = 0L,
    val completedGoalsCount: Int = 0,
    val currentStreakDays: Int = 0,
    val bestDay: DailyStatEntity? = null,
    val last7DaysChart: List<ChartDayPoint> = emptyList(),
    val last30DaysChart: List<ChartDayPoint> = emptyList()
)

class StatsViewModel(
    statsRepository: StatsRepository,
    settingsDataStore: SettingsDataStore
) : ViewModel() {

    val uiState: StateFlow<StatsUiState> = combine(
        statsRepository.allStats,
        settingsDataStore.settingsFlow
    ) { allStats, settings ->
        val statsMap = allStats.associateBy { it.dateKey }
        val todayKey = HijriDateUtils.todayDateKey()
        val todayStat = statsMap[todayKey]

        val last7Keys = (6 downTo 0).map { HijriDateUtils.dateKeyDaysAgo(it) }
        val last30Keys = (29 downTo 0).map { HijriDateUtils.dateKeyDaysAgo(it) }

        val last7Chart = last7Keys.map { key ->
            val stat = statsMap[key]
            ChartDayPoint(
                dateKey = key,
                label = HijriDateUtils.shortArabicDayLabel(key),
                totalTasbih = stat?.totalTasbih ?: 0L,
                totalIstighfar = stat?.totalIstighfar ?: 0L
            )
        }

        val last30Chart = last30Keys.map { key ->
            val stat = statsMap[key]
            ChartDayPoint(
                dateKey = key,
                label = key.takeLast(2),
                totalTasbih = stat?.totalTasbih ?: 0L,
                totalIstighfar = stat?.totalIstighfar ?: 0L
            )
        }

        val weeklyTotal = last7Chart.sumOf { it.totalTasbih }
        val monthlyTotal = last30Chart.sumOf { it.totalTasbih }
        val allTimeTasbih = allStats.sumOf { it.totalTasbih }
        val allTimeIstighfar = allStats.sumOf { it.totalIstighfar }
        val totalGoals = allStats.sumOf { it.completedGoals }
        val bestDay = allStats.filter { it.totalTasbih > 0L }.maxByOrNull { it.totalTasbih }

        // Compute streak: consecutive active days ending today (or yesterday if today not started yet)
        var streak = 0
        val startOffset = if ((todayStat?.totalTasbih ?: 0L) > 0L) 0 else 1
        for (i in startOffset..3650) {
            val key = HijriDateUtils.dateKeyDaysAgo(i)
            val stat = statsMap[key]
            if (stat != null && stat.totalTasbih > 0L) {
                streak++
            } else {
                break
            }
        }

        StatsUiState(
            totalTasbihAllTime = allTimeTasbih,
            totalIstighfarAllTime = allTimeIstighfar,
            todayTasbih = todayStat?.totalTasbih ?: 0L,
            todayIstighfar = todayStat?.totalIstighfar ?: 0L,
            dailyGoal = settings.dailyGoal,
            weeklyTasbih = weeklyTotal,
            monthlyTasbih = monthlyTotal,
            completedGoalsCount = totalGoals,
            currentStreakDays = streak,
            bestDay = bestDay,
            last7DaysChart = last7Chart,
            last30DaysChart = last30Chart
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = StatsUiState()
    )

    class Factory(private val container: AppContainer) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return StatsViewModel(
                container.statsRepository,
                container.settingsDataStore
            ) as T
        }
    }
}
