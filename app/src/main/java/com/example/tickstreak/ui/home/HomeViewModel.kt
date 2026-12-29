package com.example.tickstreak.ui.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.tickstreak.data.preferences.AppPreferences
import com.example.tickstreak.data.preferences.HomeLayoutMode
import com.example.tickstreak.data.preferences.UserSettings
import com.example.tickstreak.data.repository.HabitRepository
import com.example.tickstreak.domain.logic.HabitCalculator
import com.example.tickstreak.domain.logic.StreakResult
import com.example.tickstreak.domain.model.ChecklistItem
import com.example.tickstreak.domain.model.Completion
import com.example.tickstreak.domain.model.Habit
import com.example.tickstreak.domain.model.HabitType
import com.example.tickstreak.domain.model.Note
import com.example.tickstreak.domain.model.TrackingType
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.time.LocalDate
import javax.inject.Inject

enum class HomeFilter {
    ALL,
    DUE,
}

data class HomeHabitItem(
    val habit: Habit,
    val streak: StreakResult,
    val completionsByDate: Map<Long, Completion>,
    val checklistItems: List<ChecklistItem>,
    val isDueOnSelectedDate: Boolean,
)

data class HomeUiState(
    val today: LocalDate = LocalDate.now(),
    val selectedDate: LocalDate = LocalDate.now(),
    val filter: HomeFilter = HomeFilter.ALL,
    val layoutMode: HomeLayoutMode = HomeLayoutMode.CARD,
    val showHeatmap: Boolean = true,
    val hapticsEnabled: Boolean = true,
    val allItems: List<HomeHabitItem> = emptyList(),
    val dueCount: Int = 0,
    val overallScore: Double = 0.0,
    val completionsByHabit: Map<Long, Map<Long, Completion>> = emptyMap(),
) {
    val visibleItems: List<HomeHabitItem>
        get() = when (filter) {
            HomeFilter.ALL -> allItems
            HomeFilter.DUE -> allItems.filter { it.isDueOnSelectedDate }
        }
}

@HiltViewModel
class HomeViewModel @Inject constructor(
    private val repository: HabitRepository,
    private val preferences: AppPreferences,
) : ViewModel() {

    private val selectedDateFlow = MutableStateFlow(LocalDate.now())
    private val filterFlow = MutableStateFlow(HomeFilter.ALL)
    private val layoutOverrideFlow = MutableStateFlow<HomeLayoutMode?>(null)

    val uiState: StateFlow<HomeUiState> = combine(
        repository.observeActiveHabits(),
        repository.observeAllCompletions(),
        repository.observeAllChecklistItems(),
        preferences.settings,
        combine(selectedDateFlow, filterFlow, layoutOverrideFlow) { d, f, l -> Triple(d, f, l) },
    ) { habits, completions, checklistItems, settings: UserSettings, ui ->
        val today = LocalDate.now()
        val selectedDate = ui.first
        val selectedEpoch = selectedDate.toEpochDay()
        val todayEpoch = today.toEpochDay()

        val compByHabit = completions.groupBy { it.habitId }
            .mapValues { (_, list) -> list.associateBy { it.date } }
        val checklistByHabit = checklistItems.groupBy { it.habitId }

        val items = habits.map { habit ->
            val hComp = compByHabit[habit.id].orEmpty()
            val streak = HabitCalculator.calculateStreaks(habit, hComp, todayEpoch, settings.weekStartDay)
            val isDue = HabitCalculator.isDueOn(habit, selectedEpoch, hComp, settings.weekStartDay)
            HomeHabitItem(
                habit = habit,
                streak = streak,
                completionsByDate = hComp,
                checklistItems = checklistByHabit[habit.id].orEmpty(),
                isDueOnSelectedDate = isDue,
            )
        }

        val overallScore = if (habits.isEmpty()) {
            0.0
        } else {
            habits.map { habit ->
                val hComp = compByHabit[habit.id].orEmpty()
                HabitCalculator.calculateHabitScore(habit, hComp, todayEpoch, settings.weekStartDay)
            }.average()
        }

        HomeUiState(
            today = today,
            selectedDate = selectedDate,
            filter = ui.second,
            layoutMode = ui.third ?: settings.defaultLayout,
            showHeatmap = settings.showHeatmap,
            hapticsEnabled = settings.hapticsEnabled,
            allItems = items,
            dueCount = items.count { it.isDueOnSelectedDate },
            overallScore = overallScore,
            completionsByHabit = compByHabit,
        )
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), HomeUiState())

    fun selectDate(date: LocalDate) {
        if (!date.isAfter(LocalDate.now())) {
            selectedDateFlow.value = date
        }
    }

    fun setFilter(filter: HomeFilter) {
        filterFlow.value = filter
    }

    fun toggleLayoutMode() {
        val current = uiState.value.layoutMode
        layoutOverrideFlow.value = if (current == HomeLayoutMode.CARD) {
            HomeLayoutMode.LIST
        } else {
            HomeLayoutMode.CARD
        }
    }

    fun dayRatio(epochDay: Long): Float {
        val s = uiState.value
        val habits = s.allItems.map { it.habit }
        return HabitCalculator.dayCompletionRatio(
            habits = habits,
            completionsByHabit = s.completionsByHabit,
            dateEpoch = epochDay,
            todayEpoch = s.today.toEpochDay(),
        )
    }

    fun onPrimaryAction(habit: Habit, dateEpoch: Long) {
        viewModelScope.launch {
            if (habit.type == HabitType.QUIT) {
                repository.toggleTickOrQuit(habit.id, dateEpoch)
            } else {
                when (habit.trackingType) {
                    TrackingType.TICK -> repository.toggleTickOrQuit(habit.id, dateEpoch)
                    TrackingType.COUNT -> repository.incrementCount(habit.id, dateEpoch)
                    TrackingType.CHECKLIST -> Unit // Handled via ChecklistActionSheet
                }
            }
        }
    }

    fun onListCellTap(habit: Habit, dateEpoch: Long) {
        viewModelScope.launch {
            repository.setCompletionFromCalendar(habit.id, dateEpoch)
        }
    }

    fun setCountValue(habitId: Long, dateEpoch: Long, value: Double) {
        viewModelScope.launch {
            repository.setCountValue(habitId, dateEpoch, value)
        }
    }

    fun toggleChecklistItem(habitId: Long, dateEpoch: Long, itemId: Long) {
        viewModelScope.launch {
            repository.toggleChecklistItem(habitId, dateEpoch, itemId)
        }
    }

    fun addNote(habitId: Long, dateEpoch: Long, text: String) {
        viewModelScope.launch {
            repository.saveNote(
                Note(
                    habitId = habitId,
                    date = dateEpoch,
                    text = text,
                ),
            )
        }
    }

    fun archiveHabit(habitId: Long) {
        viewModelScope.launch {
            repository.setArchived(habitId, true)
        }
    }

    fun deleteHabit(habitId: Long) {
        viewModelScope.launch {
            repository.deleteHabit(habitId)
        }
    }
}
