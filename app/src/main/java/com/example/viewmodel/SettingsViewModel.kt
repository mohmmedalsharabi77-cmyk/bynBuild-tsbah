package com.example.viewmodel

import android.net.Uri
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.AppContainer
import com.example.data.models.AppColorPalette
import com.example.data.models.FontScaleOption
import com.example.data.models.ReminderEntity
import com.example.data.models.TasbihSoundOption
import com.example.data.models.ThemeMode
import com.example.data.models.VibrationIntensity
import com.example.data.repository.BackupRepository
import com.example.data.repository.DhikrRepository
import com.example.data.repository.ReminderRepository
import com.example.data.repository.StatsRepository
import com.example.settings.SettingsDataStore
import com.example.settings.UserSettings
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class SettingsViewModel(
    private val settingsDataStore: SettingsDataStore,
    private val reminderRepository: ReminderRepository,
    private val backupRepository: BackupRepository,
    private val dhikrRepository: DhikrRepository,
    private val statsRepository: StatsRepository,
    private val container: AppContainer
) : ViewModel() {

    val userSettings: StateFlow<UserSettings> = settingsDataStore.settingsFlow
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = UserSettings()
        )

    val reminders: StateFlow<List<ReminderEntity>> = reminderRepository.reminders
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    private val _toastMessage = MutableSharedFlow<String>(extraBufferCapacity = 4)
    val toastMessage = _toastMessage.asSharedFlow()

    fun setThemeMode(mode: ThemeMode) {
        viewModelScope.launch { settingsDataStore.setThemeMode(mode) }
    }

    fun setColorPalette(palette: AppColorPalette) {
        viewModelScope.launch { settingsDataStore.setColorPalette(palette) }
    }

    fun setFontScale(option: FontScaleOption) {
        viewModelScope.launch { settingsDataStore.setFontScale(option) }
    }

    fun setVibrationEnabled(enabled: Boolean) {
        viewModelScope.launch {
            settingsDataStore.setVibrationEnabled(enabled)
            if (enabled) {
                val intensity = settingsDataStore.getSnapshot().vibrationIntensity
                container.feedbackHelper.previewVibration(intensity)
            }
        }
    }

    fun setVibrationIntensity(intensity: VibrationIntensity) {
        viewModelScope.launch {
            settingsDataStore.setVibrationIntensity(intensity)
            container.feedbackHelper.previewVibration(intensity)
        }
    }

    fun setSoundEnabled(enabled: Boolean) {
        viewModelScope.launch {
            settingsDataStore.setSoundEnabled(enabled)
            if (enabled) {
                val option = settingsDataStore.getSnapshot().soundOption
                container.feedbackHelper.previewSound(option)
            }
        }
    }

    fun setSoundOption(option: TasbihSoundOption) {
        viewModelScope.launch {
            settingsDataStore.setSoundOption(option)
            container.feedbackHelper.previewSound(option)
        }
    }

    fun setDailyGoal(goal: Int) {
        viewModelScope.launch { settingsDataStore.setDailyGoal(goal) }
    }

    fun setUserName(name: String) {
        viewModelScope.launch { settingsDataStore.setUserName(name) }
    }

    fun updateReminder(reminder: ReminderEntity) {
        viewModelScope.launch {
            reminderRepository.saveAndSchedule(reminder)
        }
    }

    fun exportBackup(uri: Uri) {
        viewModelScope.launch {
            val result = backupRepository.exportToUri(uri)
            if (result.isSuccess) {
                _toastMessage.tryEmit("تم تصدير النسخة الاحتياطية بنجاح")
            } else {
                _toastMessage.tryEmit("تعذر تصدير النسخة الاحتياطية")
            }
        }
    }

    fun importBackup(uri: Uri) {
        viewModelScope.launch {
            val result = backupRepository.importFromUri(uri)
            if (result.isSuccess) {
                _toastMessage.tryEmit("تمت استعادة البيانات بنجاح")
            } else {
                _toastMessage.tryEmit("ملف النسخة الاحتياطية غير صالح")
            }
        }
    }

    fun resetAllData() {
        viewModelScope.launch {
            statsRepository.clearAll()
            dhikrRepository.resetAllUserProgress()
            container.database.smartListDao().clearAll()
            settingsDataStore.resetSessionAndDefaults()
            _toastMessage.tryEmit("تمت إعادة ضبط جميع البيانات بنجاح")
        }
    }

    class Factory(private val container: AppContainer) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return SettingsViewModel(
                container.settingsDataStore,
                container.reminderRepository,
                container.backupRepository,
                container.dhikrRepository,
                container.statsRepository,
                container
            ) as T
        }
    }
}
