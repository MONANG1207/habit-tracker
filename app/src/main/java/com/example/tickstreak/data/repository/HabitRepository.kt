package com.example.tickstreak.data.repository

import android.content.Context
import androidx.room.withTransaction
import com.example.tickstreak.data.local.TickStreakDatabase
import com.example.tickstreak.data.local.entity.ChecklistItemEntity
import com.example.tickstreak.data.local.entity.CompletionEntity
import com.example.tickstreak.data.local.entity.JournalEventEntity
import com.example.tickstreak.data.local.entity.ReminderEntity
import com.example.tickstreak.data.local.mapper.toDomain
import com.example.tickstreak.data.local.mapper.toEntity
import com.example.tickstreak.data.preferences.AppPreferences
import com.example.tickstreak.domain.logic.HabitCalculator
import com.example.tickstreak.domain.model.Category
import com.example.tickstreak.domain.model.ChecklistItem
import com.example.tickstreak.domain.model.Completion
import com.example.tickstreak.domain.model.Habit
import com.example.tickstreak.domain.model.HabitType
import com.example.tickstreak.domain.model.JournalEvent
import com.example.tickstreak.domain.model.JournalEventType
import com.example.tickstreak.domain.model.Note
import com.example.tickstreak.domain.model.Reminder
import com.example.tickstreak.domain.model.TargetMode
import com.example.tickstreak.domain.model.TrackingType
import com.example.tickstreak.reminders.ReminderScheduler
import com.example.tickstreak.widget.WidgetUpdater
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import java.io.File
import java.time.DayOfWeek
import java.time.LocalDate
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class HabitRepository @Inject constructor(
    private val db: TickStreakDatabase,
    private val preferences: AppPreferences,
    @ApplicationContext private val context: Context,
) {
    private val habitDao = db.habitDao()
    private val checklistDao = db.checklistDao()
    private val completionDao = db.completionDao()
    private val noteDao = db.noteDao()
    private val journalEventDao = db.journalEventDao()
    private val categoryDao = db.categoryDao()
    private val reminderDao = db.reminderDao()

    fun observeActiveHabits(): Flow<List<Habit>> =
        habitDao.observeActiveHabits().map { list -> list.map { it.toDomain() } }

    fun observeArchivedHabits(): Flow<List<Habit>> =
        habitDao.observeArchivedHabits().map { list -> list.map { it.toDomain() } }

    fun observeAllHabits(): Flow<List<Habit>> =
        habitDao.observeAllHabits().map { list -> list.map { it.toDomain() } }

    fun observeHabit(id: Long): Flow<Habit?> =
        habitDao.observeHabit(id).map { it?.toDomain() }

    fun observeAllChecklistItems(): Flow<List<ChecklistItem>> =
        checklistDao.observeAll().map { list -> list.map { it.toDomain() } }

    fun observeChecklistForHabit(habitId: Long): Flow<List<ChecklistItem>> =
        checklistDao.observeForHabit(habitId).map { list -> list.map { it.toDomain() } }

    fun observeAllCompletions(): Flow<List<Completion>> =
        completionDao.observeAll().map { list -> list.map { it.toDomain() } }

    fun observeCompletionsForHabit(habitId: Long): Flow<List<Completion>> =
        completionDao.observeForHabit(habitId).map { list -> list.map { it.toDomain() } }

    fun observeAllNotes(): Flow<List<Note>> =
        noteDao.observeAll().map { list -> list.map { it.toDomain() } }

    fun observeNotesForHabit(habitId: Long): Flow<List<Note>> =
        noteDao.observeForHabit(habitId).map { list -> list.map { it.toDomain() } }

    fun observeAllJournalEvents(): Flow<List<JournalEvent>> =
        journalEventDao.observeAll().map { list -> list.map { it.toDomain() } }

    fun observeJournalEventsForHabit(habitId: Long): Flow<List<JournalEvent>> =
        journalEventDao.observeForHabit(habitId).map { list -> list.map { it.toDomain() } }

    fun observeCategories(): Flow<List<Category>> =
        categoryDao.observeAll().map { list -> list.map { it.toDomain() } }

    fun observeAllReminders(): Flow<List<Reminder>> =
        reminderDao.observeAll().map { list -> list.map { it.toDomain() } }

    fun observeRemindersForHabit(habitId: Long): Flow<List<Reminder>> =
        reminderDao.observeForHabit(habitId).map { list -> list.map { it.toDomain() } }

    suspend fun getHabitOnce(id: Long): Habit? = habitDao.getHabitById(id)?.toDomain()

    suspend fun getChecklistForHabitOnce(habitId: Long): List<ChecklistItem> =
        checklistDao.getForHabitOnce(habitId).map { it.toDomain() }

    suspend fun getCompletionsForHabitOnce(habitId: Long): List<Completion> =
        completionDao.getForHabitOnce(habitId).map { it.toDomain() }

    suspend fun getRemindersForHabitOnce(habitId: Long): List<Reminder> =
        reminderDao.getForHabitOnce(habitId).map { it.toDomain() }

    suspend fun saveHabit(
        habit: Habit,
        checklistItems: List<String>,
        reminders: List<Reminder>,
    ): Long {
        val isNew = habit.id == 0L
        val savedId = db.withTransaction {
            val id = if (isNew) {
                val order = habitDao.nextSortOrder()
                habitDao.insert(habit.copy(sortOrder = order).toEntity())
            } else {
                habitDao.update(habit.toEntity())
                habit.id
            }

            checklistDao.deleteForHabit(id)
            if (habit.trackingType == TrackingType.CHECKLIST && checklistItems.isNotEmpty()) {
                checklistDao.insertAll(
                    checklistItems.mapIndexed { idx, text ->
                        ChecklistItemEntity(
                            habitId = id,
                            text = text.trim(),
                            sortOrder = idx,
                        )
                    },
                )
            }

            reminderDao.deleteForHabit(id)
            if (reminders.isNotEmpty()) {
                reminderDao.insertAll(
                    reminders.map { r ->
                        ReminderEntity(
                            habitId = id,
                            timeOfDay = r.hour * 60 + r.minute,
                            daysMask = r.daysMask,
                        )
                    },
                )
            }

            if (isNew) {
                journalEventDao.insert(
                    JournalEventEntity(
                        habitId = id,
                        date = habit.startDate,
                        type = JournalEventType.STARTED.name,
                        payload = habit.title,
                    ),
                )
            } else {
                // Keep STARTED event date synced with startDate
                journalEventDao.deleteForHabitByType(id, JournalEventType.STARTED.name)
                journalEventDao.insert(
                    JournalEventEntity(
                        habitId = id,
                        date = habit.startDate,
                        type = JournalEventType.STARTED.name,
                        payload = habit.title,
                    ),
                )
            }
            id
        }

        recomputeMilestones(savedId)
        ReminderScheduler.rescheduleAll(context, this)
        WidgetUpdater.updateAll(context)
        return savedId
    }

    private suspend fun ensureStartDateCovers(habit: Habit, dateEpoch: Long) {
        if (dateEpoch < habit.startDate) {
            habitDao.update(habit.copy(startDate = dateEpoch).toEntity())
            journalEventDao.deleteForHabitByType(habit.id, JournalEventType.STARTED.name)
            journalEventDao.insert(
                JournalEventEntity(
                    habitId = habit.id,
                    date = dateEpoch,
                    type = JournalEventType.STARTED.name,
                    payload = habit.title,
                ),
            )
        }
    }

    suspend fun toggleTickOrQuit(habitId: Long, dateEpoch: Long) {
        val habit = habitDao.getHabitById(habitId)?.toDomain() ?: return
        val existing = completionDao.get(habitId, dateEpoch)?.toDomain()
        if (habit.type == HabitType.QUIT) {
            if (existing != null && !existing.done) {
                completionDao.delete(habitId, dateEpoch)
            } else {
                ensureStartDateCovers(habit, dateEpoch)
                completionDao.upsert(
                    CompletionEntity(
                        id = existing?.id ?: 0,
                        habitId = habitId,
                        date = dateEpoch,
                        value = 1.0,
                        done = false,
                        checklistDoneJson = null,
                        updatedAt = System.currentTimeMillis(),
                    ),
                )
            }
        } else {
            val newDone = existing?.done != true
            if (!newDone) {
                completionDao.delete(habitId, dateEpoch)
            } else {
                ensureStartDateCovers(habit, dateEpoch)
                completionDao.upsert(
                    CompletionEntity(
                        id = existing?.id ?: 0,
                        habitId = habitId,
                        date = dateEpoch,
                        value = 1.0,
                        done = true,
                        checklistDoneJson = null,
                        updatedAt = System.currentTimeMillis(),
                    ),
                )
            }
        }
        recomputeMilestones(habitId)
        WidgetUpdater.updateAll(context)
    }

    suspend fun incrementCount(habitId: Long, dateEpoch: Long) {
        val habit = habitDao.getHabitById(habitId)?.toDomain() ?: return
        val existing = completionDao.get(habitId, dateEpoch)?.toDomain()
        val nextVal = (existing?.value ?: 0.0) + habit.stepSize
        setCountValue(habitId, dateEpoch, nextVal)
    }

    suspend fun setCountValue(habitId: Long, dateEpoch: Long, value: Double) {
        val habit = habitDao.getHabitById(habitId)?.toDomain() ?: return
        val clamped = value.coerceAtLeast(0.0)
        val existing = completionDao.get(habitId, dateEpoch)
        val done = when (habit.targetMode) {
            TargetMode.AT_LEAST -> clamped >= habit.targetValue
            TargetMode.AT_MOST -> clamped <= habit.targetValue
        }
        if (clamped == 0.0 && habit.targetMode == TargetMode.AT_LEAST) {
            completionDao.delete(habitId, dateEpoch)
        } else {
            ensureStartDateCovers(habit, dateEpoch)
            completionDao.upsert(
                CompletionEntity(
                    id = existing?.id ?: 0,
                    habitId = habitId,
                    date = dateEpoch,
                    value = clamped,
                    done = done,
                    checklistDoneJson = null,
                    updatedAt = System.currentTimeMillis(),
                ),
            )
        }
        recomputeMilestones(habitId)
        WidgetUpdater.updateAll(context)
    }

    suspend fun toggleChecklistItem(habitId: Long, dateEpoch: Long, itemId: Long) {
        val habit = habitDao.getHabitById(habitId)?.toDomain() ?: return
        val items = checklistDao.getForHabitOnce(habitId)
        val existing = completionDao.get(habitId, dateEpoch)?.toDomain()
        val currentSet = existing?.checklistDoneIds.orEmpty().toMutableSet()
        if (itemId in currentSet) {
            currentSet.remove(itemId)
        } else {
            currentSet.add(itemId)
        }
        if (currentSet.isEmpty()) {
            completionDao.delete(habitId, dateEpoch)
        } else {
            ensureStartDateCovers(habit, dateEpoch)
            val allDone = items.isNotEmpty() && items.all { it.id in currentSet }
            completionDao.upsert(
                Completion(
                    id = existing?.id ?: 0,
                    habitId = habitId,
                    date = dateEpoch,
                    value = currentSet.size.toDouble(),
                    done = allDone,
                    checklistDoneIds = currentSet,
                    updatedAt = System.currentTimeMillis(),
                ).toEntity(),
            )
        }
        recomputeMilestones(habitId)
        WidgetUpdater.updateAll(context)
    }

    suspend fun setCompletionFromCalendar(habitId: Long, dateEpoch: Long) {
        val habit = habitDao.getHabitById(habitId)?.toDomain() ?: return
        val existing = completionDao.get(habitId, dateEpoch)?.toDomain()
        when (habit.type) {
            HabitType.QUIT -> toggleTickOrQuit(habitId, dateEpoch)
            HabitType.BUILD -> when (habit.trackingType) {
                TrackingType.TICK -> toggleTickOrQuit(habitId, dateEpoch)
                TrackingType.COUNT -> {
                    val isDone = existing?.done == true
                    if (isDone) {
                        completionDao.delete(habitId, dateEpoch)
                        recomputeMilestones(habitId)
                        WidgetUpdater.updateAll(context)
                    } else {
                        setCountValue(habitId, dateEpoch, habit.targetValue)
                    }
                }
                TrackingType.CHECKLIST -> {
                    val items = checklistDao.getForHabitOnce(habitId)
                    val isDone = existing?.done == true
                    if (isDone) {
                        completionDao.delete(habitId, dateEpoch)
                    } else {
                        ensureStartDateCovers(habit, dateEpoch)
                        val allIds = items.map { it.id }.toSet()
                        completionDao.upsert(
                            Completion(
                                id = existing?.id ?: 0,
                                habitId = habitId,
                                date = dateEpoch,
                                value = allIds.size.toDouble(),
                                done = true,
                                checklistDoneIds = allIds,
                                updatedAt = System.currentTimeMillis(),
                            ).toEntity(),
                        )
                    }
                    recomputeMilestones(habitId)
                    WidgetUpdater.updateAll(context)
                }
            }
        }
    }

    suspend fun recomputeMilestones(habitId: Long) {
        val habit = habitDao.getHabitById(habitId)?.toDomain() ?: return
        val completions = completionDao.getForHabitOnce(habitId).associate { it.date to it.toDomain() }
        val weekStartDay = preferences.settings.first().weekStartDay
        val today = LocalDate.now().toEpochDay()
        val streakResult = HabitCalculator.calculateStreaks(habit, completions, today, weekStartDay)
        val unitLabel = when (streakResult.unit) {
            com.example.tickstreak.domain.logic.StreakUnit.DAYS -> "days"
            com.example.tickstreak.domain.logic.StreakUnit.WEEKS -> "weeks"
            com.example.tickstreak.domain.logic.StreakUnit.MONTHS -> "months"
            com.example.tickstreak.domain.logic.StreakUnit.PERIODS -> "periods"
        }

        db.withTransaction {
            journalEventDao.deleteForHabitByType(habitId, JournalEventType.STREAK_MILESTONE.name)
            val events = streakResult.milestoneDates.entries.map { (milestone, date) ->
                JournalEventEntity(
                    habitId = habitId,
                    date = date,
                    type = JournalEventType.STREAK_MILESTONE.name,
                    payload = "$milestone $unitLabel streak ongoing",
                )
            }
            if (events.isNotEmpty()) {
                journalEventDao.insertAll(events)
            }
        }
    }

    suspend fun saveNote(note: Note): Long {
        val id = noteDao.upsert(note.toEntity())
        WidgetUpdater.updateAll(context)
        return id
    }

    suspend fun deleteNote(noteId: Long) {
        val existing = noteDao.getById(noteId)
        if (existing?.photoPath != null) {
            runCatching { File(existing.photoPath).delete() }
        }
        noteDao.deleteById(noteId)
    }

    suspend fun setArchived(habitId: Long, archived: Boolean) {
        habitDao.setArchived(habitId, archived)
        ReminderScheduler.rescheduleAll(context, this)
        WidgetUpdater.updateAll(context)
    }

    suspend fun deleteHabit(habitId: Long) {
        val notes = noteDao.getAllOnce().filter { it.habitId == habitId }
        notes.forEach { n -> n.photoPath?.let { runCatching { File(it).delete() } } }
        habitDao.deleteById(habitId)
        ReminderScheduler.rescheduleAll(context, this)
        WidgetUpdater.updateAll(context)
    }

    suspend fun reorderHabits(orderedIds: List<Long>) {
        db.withTransaction {
            orderedIds.forEachIndexed { index, id ->
                habitDao.updateSortOrder(id, index)
            }
        }
        WidgetUpdater.updateAll(context)
    }

    suspend fun createCategory(name: String): Long {
        val order = categoryDao.nextSortOrder()
        return categoryDao.insert(Category(name = name.trim(), sortOrder = order).toEntity())
    }

    suspend fun renameCategory(category: Category, newName: String) {
        categoryDao.update(category.copy(name = newName.trim()).toEntity())
    }

    suspend fun deleteCategory(categoryId: Long) {
        categoryDao.deleteById(categoryId)
    }

    suspend fun assignHabitCategory(habitId: Long, categoryId: Long?) {
        habitDao.updateCategory(habitId, categoryId)
    }

    suspend fun getAllRemindersOnce(): List<Reminder> =
        reminderDao.getAllOnce().map { it.toDomain() }

    suspend fun getAllActiveHabitsOnce(): List<Habit> =
        habitDao.getAllHabitsOnce().filter { !it.archived }.map { it.toDomain() }

    suspend fun getWeekStartDay(): DayOfWeek = preferences.settings.first().weekStartDay
}
