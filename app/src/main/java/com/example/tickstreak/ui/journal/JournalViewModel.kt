package com.example.tickstreak.ui.journal

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.tickstreak.data.repository.HabitRepository
import com.example.tickstreak.domain.model.Habit
import com.example.tickstreak.domain.model.Note
import com.example.tickstreak.ui.components.TimelineEntry
import com.example.tickstreak.ui.components.buildTimelineGroups
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.time.LocalDate
import java.time.YearMonth
import javax.inject.Inject

data class JournalUiState(
    val today: LocalDate = LocalDate.now(),
    val habits: List<Habit> = emptyList(),
    val selectedHabitId: Long? = null,
    val groups: List<Pair<YearMonth, List<TimelineEntry>>> = emptyList(),
)

@HiltViewModel
class JournalViewModel @Inject constructor(
    private val repository: HabitRepository,
) : ViewModel() {

    private val selectedHabitIdFlow = MutableStateFlow<Long?>(null)

    val uiState: StateFlow<JournalUiState> = combine(
        repository.observeAllHabits(),
        repository.observeAllNotes(),
        repository.observeAllJournalEvents(),
        selectedHabitIdFlow,
    ) { habits, notes, events, filterId ->
        val byId = habits.associateBy { it.id }
        JournalUiState(
            today = LocalDate.now(),
            habits = habits.filter { !it.archived },
            selectedHabitId = filterId,
            groups = buildTimelineGroups(byId, notes, events, filterId),
        )
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), JournalUiState())

    fun selectHabitFilter(habitId: Long?) {
        selectedHabitIdFlow.value = habitId
    }

    fun updateNoteText(note: Note, newText: String) {
        viewModelScope.launch {
            repository.saveNote(note.copy(text = newText))
        }
    }

    fun deleteNote(noteId: Long) {
        viewModelScope.launch {
            repository.deleteNote(noteId)
        }
    }
}
