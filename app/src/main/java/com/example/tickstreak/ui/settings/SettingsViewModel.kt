package com.example.tickstreak.ui.settings

import android.content.Context
import android.net.Uri
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.tickstreak.data.backup.BackupManager
import com.example.tickstreak.data.preferences.AppPreferences
import com.example.tickstreak.data.preferences.HomeLayoutMode
import com.example.tickstreak.data.preferences.UserSettings
import com.example.tickstreak.data.repository.HabitRepository
import com.example.tickstreak.domain.model.Category
import com.example.tickstreak.domain.model.Habit
import com.example.tickstreak.reminders.ReminderScheduler
import com.example.tickstreak.widget.WidgetUpdater
import dagger.hilt.android.lifecycle.HiltViewModel
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.time.DayOfWeek
import javax.inject.Inject

@HiltViewModel
class SettingsViewModel @Inject constructor(
    private val preferences: AppPreferences,
    private val repository: HabitRepository,
    private val backupManager: BackupManager,
    @ApplicationContext private val context: Context,
) : ViewModel() {

    val settings: StateFlow<UserSettings> = preferences.settings
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), UserSettings())

    val activeHabits: StateFlow<List<Habit>> = repository.observeActiveHabits()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val archivedHabits: StateFlow<List<Habit>> = repository.observeArchivedHabits()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val categories: StateFlow<List<Category>> = repository.observeCategories()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    private val _statusMessage = MutableStateFlow<String?>(null)
    val statusMessage: StateFlow<String?> = _statusMessage.asStateFlow()

    fun clearStatusMessage() {
        _statusMessage.value = null
    }

    fun setAccentColor(argb: Int) {
        viewModelScope.launch { preferences.setAccentColor(argb) }
    }

    fun setFontScale(scale: Float) {
        viewModelScope.launch { preferences.setFontScale(scale) }
    }

    fun setDefaultLayout(mode: HomeLayoutMode) {
        viewModelScope.launch { preferences.setDefaultLayout(mode) }
    }

    fun setShowHeatmap(show: Boolean) {
        viewModelScope.launch { preferences.setShowHeatmap(show) }
    }

    fun setWeekStartDay(day: DayOfWeek) {
        viewModelScope.launch { preferences.setWeekStartDay(day) }
    }

    fun setHapticsEnabled(enabled: Boolean) {
        viewModelScope.launch { preferences.setHapticsEnabled(enabled) }
    }

    fun setUse24HourTime(use24h: Boolean) {
        viewModelScope.launch { preferences.setUse24HourTime(use24h) }
    }

    fun moveHabit(habits: List<Habit>, fromIndex: Int, toIndex: Int) {
        if (fromIndex !in habits.indices || toIndex !in habits.indices) return
        val mutable = habits.toMutableList()
        val item = mutable.removeAt(fromIndex)
        mutable.add(toIndex, item)
        viewModelScope.launch {
            repository.reorderHabits(mutable.map { it.id })
        }
    }

    fun createCategory(name: String) {
        if (name.trim().isEmpty()) return
        viewModelScope.launch { repository.createCategory(name) }
    }

    fun renameCategory(category: Category, newName: String) {
        if (newName.trim().isEmpty()) return
        viewModelScope.launch { repository.renameCategory(category, newName) }
    }

    fun deleteCategory(categoryId: Long) {
        viewModelScope.launch { repository.deleteCategory(categoryId) }
    }

    fun assignHabitCategory(habitId: Long, categoryId: Long?) {
        viewModelScope.launch { repository.assignHabitCategory(habitId, categoryId) }
    }

    fun restoreHabit(habitId: Long) {
        viewModelScope.launch { repository.setArchived(habitId, false) }
    }

    fun deleteHabitPermanently(habitId: Long) {
        viewModelScope.launch { repository.deleteHabit(habitId) }
    }

    fun exportBackupToUri(uri: Uri) {
        viewModelScope.launch {
            val result = withContext(Dispatchers.IO) {
                runCatching {
                    val json = backupManager.exportJson()
                    context.contentResolver.openOutputStream(uri)?.use { out ->
                        out.write(json.toByteArray(Charsets.UTF_8))
                    } ?: error("Cannot open destination")
                }
            }
            _statusMessage.value = if (result.isSuccess) {
                "Backup exported successfully"
            } else {
                "Export failed: ${result.exceptionOrNull()?.message ?: "Unknown error"}"
            }
        }
    }

    fun importBackupFromUri(uri: Uri) {
        viewModelScope.launch {
            val result = withContext(Dispatchers.IO) {
                runCatching {
                    val raw = context.contentResolver.openInputStream(uri)?.use { input ->
                        input.readBytes().toString(Charsets.UTF_8)
                    } ?: error("Cannot read file")
                    backupManager.importJson(raw)
                }
            }
            if (result.isSuccess) {
                ReminderScheduler.rescheduleAll(context, repository)
                WidgetUpdater.updateAll(context)
                _statusMessage.value = "Backup restored successfully"
            } else {
                _statusMessage.value = "Restore failed: ${result.exceptionOrNull()?.message ?: "Invalid file"}"
            }
        }
    }

    fun exportCsvToUri(uri: Uri) {
        viewModelScope.launch {
            val result = withContext(Dispatchers.IO) {
                runCatching {
                    val csv = backupManager.exportCsv()
                    context.contentResolver.openOutputStream(uri)?.use { out ->
                        out.write(csv.toByteArray(Charsets.UTF_8))
                    } ?: error("Cannot open destination")
                }
            }
            _statusMessage.value = if (result.isSuccess) {
                "CSV exported successfully"
            } else {
                "CSV export failed: ${result.exceptionOrNull()?.message ?: "Unknown error"}"
            }
        }
    }
}
