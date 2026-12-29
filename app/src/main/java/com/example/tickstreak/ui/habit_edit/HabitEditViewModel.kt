package com.example.tickstreak.ui.habit_edit

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.tickstreak.data.preferences.AppPreferences
import com.example.tickstreak.data.repository.HabitRepository
import com.example.tickstreak.domain.model.Category
import com.example.tickstreak.domain.model.FrequencyConfig
import com.example.tickstreak.domain.model.FrequencyType
import com.example.tickstreak.domain.model.Habit
import com.example.tickstreak.domain.model.HabitType
import com.example.tickstreak.domain.model.PeriodUnit
import com.example.tickstreak.domain.model.Reminder
import com.example.tickstreak.domain.model.TargetMode
import com.example.tickstreak.domain.model.TrackingType
import com.example.tickstreak.ui.theme.HabitPalette
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.time.LocalDate
import javax.inject.Inject

data class HabitEditState(
    val habitId: Long = 0L,
    val isEditing: Boolean = false,
    val title: String = "",
    val description: String = "",
    val colorArgb: Int = HabitPalette.first().argb,
    val iconKey: String = "fitness_center",
    val habitType: HabitType = HabitType.BUILD,
    val frequencyType: FrequencyType = FrequencyType.DAILY,
    val weekdays: Set<Int> = setOf(1, 2, 3, 4, 5, 6, 7),
    val monthDays: Set<Int> = setOf(1),
    val periodTarget: Int = 3,
    val periodUnit: PeriodUnit = PeriodUnit.WEEK,
    val periodCustomDays: Int = 7,
    val trackingType: TrackingType = TrackingType.TICK,
    val targetValueText: String = "10",
    val unit: String = "",
    val stepSizeText: String = "1",
    val targetMode: TargetMode = TargetMode.AT_LEAST,
    val checklistItems: List<String> = listOf(""),
    val categoryId: Long? = null,
    val reminders: List<Reminder> = emptyList(),
    val startDate: Long = LocalDate.now().toEpochDay(),
    val endDate: Long? = null,
    val notesEnabled: Boolean = true,
    val sortOrder: Int = 0,
    val archived: Boolean = false,
    val createdAt: Long = System.currentTimeMillis(),
    val isSaving: Boolean = false,
    val loaded: Boolean = false,
) {
    val canSave: Boolean
        get() = title.trim().isNotEmpty() && !isSaving
}

@HiltViewModel
class HabitEditViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    private val repository: HabitRepository,
    preferences: AppPreferences,
) : ViewModel() {

    private val argHabitId: Long = savedStateHandle.get<Long>("habitId") ?: 0L

    private val _state = MutableStateFlow(HabitEditState(habitId = argHabitId, isEditing = argHabitId > 0L))
    val state: StateFlow<HabitEditState> = _state.asStateFlow()

    val categories: StateFlow<List<Category>> = repository.observeCategories()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val inUseIconKeys: StateFlow<List<String>> = repository.observeActiveHabits()
        .let { flow ->
            MutableStateFlow<List<String>>(emptyList()).also { out ->
                viewModelScope.launch {
                    flow.collect { list -> out.value = list.map { it.iconKey } }
                }
            }
        }

    val userSettings = preferences.settings
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), com.example.tickstreak.data.preferences.UserSettings())

    init {
        if (argHabitId > 0L) {
            viewModelScope.launch {
                val habit = repository.getHabitOnce(argHabitId)
                if (habit != null) {
                    val items = repository.getChecklistForHabitOnce(argHabitId).map { it.text }
                    val reminders = repository.getRemindersForHabitOnce(argHabitId)
                    _state.update {
                        it.copy(
                            habitId = habit.id,
                            isEditing = true,
                            title = habit.title,
                            description = habit.description,
                            colorArgb = habit.colorArgb,
                            iconKey = habit.iconKey,
                            habitType = habit.type,
                            frequencyType = habit.frequencyType,
                            weekdays = habit.frequencyConfig.weekdays,
                            monthDays = habit.frequencyConfig.monthDays,
                            periodTarget = habit.frequencyConfig.periodTarget,
                            periodUnit = habit.frequencyConfig.periodUnit,
                            periodCustomDays = habit.frequencyConfig.periodDaysLength,
                            trackingType = habit.trackingType,
                            targetValueText = formatNum(habit.targetValue),
                            unit = habit.unit,
                            stepSizeText = formatNum(habit.stepSize),
                            targetMode = habit.targetMode,
                            checklistItems = items.ifEmpty { listOf("") },
                            categoryId = habit.categoryId,
                            reminders = reminders,
                            startDate = habit.startDate,
                            endDate = habit.endDate,
                            notesEnabled = habit.notesEnabled,
                            sortOrder = habit.sortOrder,
                            archived = habit.archived,
                            createdAt = habit.createdAt,
                            loaded = true,
                        )
                    }
                } else {
                    _state.update { it.copy(loaded = true) }
                }
            }
        } else {
            _state.update { it.copy(loaded = true) }
        }
    }

    private fun formatNum(v: Double): String =
        if (v % 1.0 == 0.0) v.toLong().toString() else v.toString()

    fun setTitle(value: String) = _state.update { it.copy(title = value) }
    fun setDescription(value: String) = _state.update { it.copy(description = value) }
    fun setColor(argb: Int) = _state.update { it.copy(colorArgb = argb) }
    fun setIcon(key: String) = _state.update { it.copy(iconKey = key) }
    fun setHabitType(type: HabitType) = _state.update {
        it.copy(
            habitType = type,
            trackingType = if (type == HabitType.QUIT) TrackingType.TICK else it.trackingType,
        )
    }

    fun setFrequencyType(type: FrequencyType) = _state.update { it.copy(frequencyType = type) }
    fun toggleWeekday(day: Int) = _state.update { s ->
        val next = s.weekdays.toMutableSet()
        if (day in next) {
            if (next.size > 1) next.remove(day)
        } else {
            next.add(day)
        }
        s.copy(weekdays = next)
    }

    fun toggleMonthDay(day: Int) = _state.update { s ->
        val next = s.monthDays.toMutableSet()
        if (day in next) {
            if (next.size > 1) next.remove(day)
        } else {
            next.add(day)
        }
        s.copy(monthDays = next)
    }

    fun setPeriodTarget(target: Int) = _state.update { it.copy(periodTarget = target.coerceIn(1, 31)) }
    fun setPeriodUnit(unit: PeriodUnit) = _state.update { it.copy(periodUnit = unit) }
    fun setPeriodCustomDays(days: Int) = _state.update { it.copy(periodCustomDays = days.coerceIn(2, 365)) }
    fun setTrackingType(type: TrackingType) = _state.update { it.copy(trackingType = type) }
    fun setTargetValueText(text: String) = _state.update { it.copy(targetValueText = text) }
    fun setUnit(unit: String) = _state.update { it.copy(unit = unit) }
    fun setStepSizeText(text: String) = _state.update { it.copy(stepSizeText = text) }
    fun setTargetMode(mode: TargetMode) = _state.update { it.copy(targetMode = mode) }

    fun updateChecklistItem(index: Int, text: String) = _state.update { s ->
        val list = s.checklistItems.toMutableList()
        if (index in list.indices) list[index] = text
        s.copy(checklistItems = list)
    }

    fun addChecklistItem() = _state.update { s ->
        s.copy(checklistItems = s.checklistItems + "")
    }

    fun removeChecklistItem(index: Int) = _state.update { s ->
        if (s.checklistItems.size <= 1) s.copy(checklistItems = listOf(""))
        else s.copy(checklistItems = s.checklistItems.filterIndexed { i, _ -> i != index })
    }

    fun moveChecklistItem(index: Int, delta: Int) = _state.update { s ->
        val target = index + delta
        if (index !in s.checklistItems.indices || target !in s.checklistItems.indices) return@update s
        val list = s.checklistItems.toMutableList()
        val item = list.removeAt(index)
        list.add(target, item)
        s.copy(checklistItems = list)
    }

    fun setCategoryId(id: Long?) = _state.update { it.copy(categoryId = id) }

    fun createAndSelectCategory(name: String) {
        val trimmed = name.trim()
        if (trimmed.isEmpty()) return
        viewModelScope.launch {
            val id = repository.createCategory(trimmed)
            _state.update { it.copy(categoryId = id) }
        }
    }

    fun addReminder(hour: Int, minute: Int, daysMask: Int) = _state.update { s ->
        s.copy(reminders = s.reminders + Reminder(habitId = s.habitId, hour = hour, minute = minute, daysMask = daysMask))
    }

    fun removeReminder(index: Int) = _state.update { s ->
        s.copy(reminders = s.reminders.filterIndexed { i, _ -> i != index })
    }

    fun setStartDate(epochDay: Long) = _state.update { s ->
        val adjustedEnd = s.endDate?.let { if (it < epochDay) epochDay else it }
        s.copy(startDate = epochDay, endDate = adjustedEnd)
    }

    fun setEndDate(epochDay: Long?) = _state.update { it.copy(endDate = epochDay) }
    fun setNotesEnabled(enabled: Boolean) = _state.update { it.copy(notesEnabled = enabled) }

    fun save(onSaved: (Long) -> Unit) {
        val s = _state.value
        if (!s.canSave) return
        _state.update { it.copy(isSaving = true) }

        val targetValue = s.targetValueText.toDoubleOrNull()?.takeIf { it > 0.0 } ?: 1.0
        val stepSize = s.stepSizeText.toDoubleOrNull()?.takeIf { it > 0.0 } ?: 1.0
        val cleanChecklist = s.checklistItems.map { it.trim() }.filter { it.isNotEmpty() }
        val effectiveTracking = when {
            s.habitType == HabitType.QUIT -> TrackingType.TICK
            s.trackingType == TrackingType.CHECKLIST && cleanChecklist.isEmpty() -> TrackingType.TICK
            else -> s.trackingType
        }

        val habit = Habit(
            id = s.habitId,
            title = s.title.trim(),
            description = s.description.trim(),
            colorArgb = s.colorArgb,
            iconKey = s.iconKey,
            type = s.habitType,
            frequencyType = s.frequencyType,
            frequencyConfig = FrequencyConfig(
                weekdays = s.weekdays,
                monthDays = s.monthDays,
                periodTarget = s.periodTarget,
                periodUnit = s.periodUnit,
                periodDaysLength = s.periodCustomDays,
            ),
            trackingType = effectiveTracking,
            targetValue = targetValue,
            unit = s.unit.trim(),
            stepSize = stepSize,
            targetMode = s.targetMode,
            categoryId = s.categoryId,
            startDate = s.startDate,
            endDate = s.endDate,
            notesEnabled = s.notesEnabled,
            sortOrder = s.sortOrder,
            archived = s.archived,
            createdAt = s.createdAt,
        )

        viewModelScope.launch {
            val savedId = repository.saveHabit(habit, cleanChecklist, s.reminders)
            _state.update { it.copy(isSaving = false) }
            onSaved(savedId)
        }
    }
}
