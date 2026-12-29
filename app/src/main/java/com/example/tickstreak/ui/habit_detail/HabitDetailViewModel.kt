package com.example.tickstreak.ui.habit_detail

import android.content.Context
import android.net.Uri
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.tickstreak.data.preferences.AppPreferences
import com.example.tickstreak.data.repository.HabitRepository
import com.example.tickstreak.domain.logic.HabitCalculator
import com.example.tickstreak.domain.logic.HabitStatsSummary
import com.example.tickstreak.domain.logic.StreakUnit
import com.example.tickstreak.domain.model.ChecklistItem
import com.example.tickstreak.domain.model.Completion
import com.example.tickstreak.domain.model.Habit
import com.example.tickstreak.domain.model.HabitType
import com.example.tickstreak.domain.model.Note
import com.example.tickstreak.domain.model.TrackingType
import com.example.tickstreak.ui.components.TimelineEntry
import com.example.tickstreak.ui.components.buildTimelineGroups
import dagger.hilt.android.lifecycle.HiltViewModel
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File
import java.time.DayOfWeek
import java.time.LocalDate
import java.time.YearMonth
import javax.inject.Inject

data class HabitDetailUiState(
    val habit: Habit? = null,
    val stats: HabitStatsSummary = HabitStatsSummary(0, 0, StreakUnit.DAYS, 0, 0.0, 0),
    val completionsByDate: Map<Long, Completion> = emptyMap(),
    val checklistItems: List<ChecklistItem> = emptyList(),
    val timelineGroups: List<Pair<YearMonth, List<TimelineEntry>>> = emptyList(),
    val today: LocalDate = LocalDate.now(),
    val hapticsEnabled: Boolean = true,
    val weekStartDay: DayOfWeek = DayOfWeek.MONDAY,
)

@HiltViewModel
class HabitDetailViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    private val repository: HabitRepository,
    preferences: AppPreferences,
    @ApplicationContext private val context: Context,
) : ViewModel() {

    private val habitId: Long = savedStateHandle.get<Long>("habitId") ?: 0L

    val uiState: StateFlow<HabitDetailUiState> = combine(
        repository.observeHabit(habitId),
        repository.observeCompletionsForHabit(habitId),
        repository.observeChecklistForHabit(habitId),
        repository.observeNotesForHabit(habitId),
        combine(
            repository.observeJournalEventsForHabit(habitId),
            preferences.settings,
        ) { events, settings -> events to settings },
    ) { habit, completions, checklist, notes, (events, settings) ->
        val today = LocalDate.now()
        val todayEpoch = today.toEpochDay()
        val compMap = completions.associateBy { it.date }
        val stats = if (habit != null) {
            HabitCalculator.summarizeHabit(habit, compMap, todayEpoch, settings.weekStartDay)
        } else {
            HabitStatsSummary(0, 0, StreakUnit.DAYS, 0, 0.0, 0)
        }
        val groups = if (habit != null) {
            buildTimelineGroups(mapOf(habit.id to habit), notes, events, habit.id)
        } else {
            emptyList()
        }
        HabitDetailUiState(
            habit = habit,
            stats = stats,
            completionsByDate = compMap,
            checklistItems = checklist,
            timelineGroups = groups,
            today = today,
            hapticsEnabled = settings.hapticsEnabled,
            weekStartDay = settings.weekStartDay,
        )
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), HabitDetailUiState())

    fun toggleToday() {
        val habit = uiState.value.habit ?: return
        val todayEpoch = LocalDate.now().toEpochDay()
        viewModelScope.launch {
            if (habit.type == HabitType.QUIT) {
                repository.toggleTickOrQuit(habit.id, todayEpoch)
            } else {
                when (habit.trackingType) {
                    TrackingType.TICK -> repository.toggleTickOrQuit(habit.id, todayEpoch)
                    TrackingType.COUNT -> repository.incrementCount(habit.id, todayEpoch)
                    TrackingType.CHECKLIST -> Unit
                }
            }
        }
    }

    fun setCountValue(value: Double) {
        val habit = uiState.value.habit ?: return
        viewModelScope.launch {
            repository.setCountValue(habit.id, LocalDate.now().toEpochDay(), value)
        }
    }

    fun toggleChecklistItem(itemId: Long) {
        val habit = uiState.value.habit ?: return
        viewModelScope.launch {
            repository.toggleChecklistItem(habit.id, LocalDate.now().toEpochDay(), itemId)
        }
    }

    fun toggleDateFromCalendar(dateEpoch: Long) {
        val habit = uiState.value.habit ?: return
        val todayEpoch = LocalDate.now().toEpochDay()
        if (dateEpoch > todayEpoch) return
        viewModelScope.launch {
            if (dateEpoch < habit.startDate) {
                val updated = habit.copy(startDate = dateEpoch)
                val items = repository.getChecklistForHabitOnce(habit.id).map { it.text }
                val reminders = repository.getRemindersForHabitOnce(habit.id)
                repository.saveHabit(updated, items, reminders)
            }
            repository.setCompletionFromCalendar(habit.id, dateEpoch)
        }
    }

    fun addTextNote(text: String) {
        val habit = uiState.value.habit ?: return
        viewModelScope.launch {
            repository.saveNote(
                Note(
                    habitId = habit.id,
                    date = LocalDate.now().toEpochDay(),
                    text = text,
                ),
            )
        }
    }

    fun savePhotoFromUri(uri: Uri, caption: String?) {
        val habit = uiState.value.habit ?: return
        viewModelScope.launch {
            val savedPath = withContext(Dispatchers.IO) {
                val dir = File(context.filesDir, "habit_photos").apply { mkdirs() }
                val outFile = File(dir, "photo_${habit.id}_${System.currentTimeMillis()}.jpg")
                context.contentResolver.openInputStream(uri)?.use { input ->
                    outFile.outputStream().use { output ->
                        input.copyTo(output)
                    }
                }
                if (outFile.exists() && outFile.length() > 0) outFile.absolutePath else null
            }
            if (savedPath != null) {
                repository.saveNote(
                    Note(
                        habitId = habit.id,
                        date = LocalDate.now().toEpochDay(),
                        text = caption?.takeIf { it.isNotBlank() },
                        photoPath = savedPath,
                    ),
                )
            }
        }
    }

    fun saveCameraPhotoFile(file: File, caption: String?) {
        val habit = uiState.value.habit ?: return
        if (!file.exists() || file.length() == 0L) return
        viewModelScope.launch {
            repository.saveNote(
                Note(
                    habitId = habit.id,
                    date = LocalDate.now().toEpochDay(),
                    text = caption?.takeIf { it.isNotBlank() },
                    photoPath = file.absolutePath,
                ),
            )
        }
    }

    fun createTempCameraFile(): File {
        val dir = File(context.filesDir, "habit_photos").apply { mkdirs() }
        return File(dir, "cam_${habitId}_${System.currentTimeMillis()}.jpg")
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
