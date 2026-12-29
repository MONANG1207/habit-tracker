package com.example.tickstreak.data.backup

import androidx.room.withTransaction
import com.example.tickstreak.data.local.TickStreakDatabase
import com.example.tickstreak.data.local.entity.CategoryEntity
import com.example.tickstreak.data.local.entity.ChecklistItemEntity
import com.example.tickstreak.data.local.entity.CompletionEntity
import com.example.tickstreak.data.local.entity.HabitEntity
import com.example.tickstreak.data.local.entity.JournalEventEntity
import com.example.tickstreak.data.local.entity.NoteEntity
import com.example.tickstreak.data.local.entity.ReminderEntity
import kotlinx.serialization.Serializable
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import java.time.LocalDate
import javax.inject.Inject
import javax.inject.Singleton

@Serializable
data class BackupCategory(val id: Long, val name: String, val sortOrder: Int)

@Serializable
data class BackupHabit(
    val id: Long,
    val title: String,
    val description: String,
    val colorArgb: Int,
    val iconKey: String,
    val type: String,
    val frequencyType: String,
    val frequencyData: String,
    val trackingType: String,
    val targetValue: Double,
    val unit: String,
    val stepSize: Double,
    val targetMode: String,
    val categoryId: Long?,
    val startDate: Long,
    val endDate: Long?,
    val notesEnabled: Boolean,
    val sortOrder: Int,
    val archived: Boolean,
    val createdAt: Long,
)

@Serializable
data class BackupChecklistItem(val id: Long, val habitId: Long, val text: String, val sortOrder: Int)

@Serializable
data class BackupCompletion(
    val id: Long,
    val habitId: Long,
    val date: Long,
    val value: Double,
    val done: Boolean,
    val checklistDoneJson: String?,
    val updatedAt: Long,
)

@Serializable
data class BackupNote(
    val id: Long,
    val habitId: Long,
    val date: Long,
    val text: String?,
    val photoPath: String?,
    val createdAt: Long,
)

@Serializable
data class BackupJournalEvent(
    val id: Long,
    val habitId: Long,
    val date: Long,
    val type: String,
    val payload: String,
)

@Serializable
data class BackupReminder(
    val id: Long,
    val habitId: Long,
    val timeOfDay: Int,
    val daysMask: Int,
)

@Serializable
data class BackupPayload(
    val version: Int = 1,
    val exportedAt: Long = System.currentTimeMillis(),
    val categories: List<BackupCategory>,
    val habits: List<BackupHabit>,
    val checklistItems: List<BackupChecklistItem>,
    val completions: List<BackupCompletion>,
    val notes: List<BackupNote>,
    val journalEvents: List<BackupJournalEvent>,
    val reminders: List<BackupReminder>,
)

@Singleton
class BackupManager @Inject constructor(
    private val db: TickStreakDatabase,
) {
    private val json = Json {
        prettyPrint = true
        ignoreUnknownKeys = true
        encodeDefaults = true
    }

    suspend fun exportJson(): String {
        val categories = db.categoryDao().getAllOnce().map { BackupCategory(it.id, it.name, it.sortOrder) }
        val habits = db.habitDao().getAllHabitsOnce().map {
            BackupHabit(
                id = it.id,
                title = it.title,
                description = it.description,
                colorArgb = it.colorArgb,
                iconKey = it.iconKey,
                type = it.type,
                frequencyType = it.frequencyType,
                frequencyData = it.frequencyData,
                trackingType = it.trackingType,
                targetValue = it.targetValue,
                unit = it.unit,
                stepSize = it.stepSize,
                targetMode = it.targetMode,
                categoryId = it.categoryId,
                startDate = it.startDate,
                endDate = it.endDate,
                notesEnabled = it.notesEnabled,
                sortOrder = it.sortOrder,
                archived = it.archived,
                createdAt = it.createdAt,
            )
        }
        val items = db.checklistDao().getAllOnce().map { BackupChecklistItem(it.id, it.habitId, it.text, it.sortOrder) }
        val completions = db.completionDao().getAllOnce().map {
            BackupCompletion(it.id, it.habitId, it.date, it.value, it.done, it.checklistDoneJson, it.updatedAt)
        }
        val notes = db.noteDao().getAllOnce().map {
            BackupNote(it.id, it.habitId, it.date, it.text, it.photoPath, it.createdAt)
        }
        val events = db.journalEventDao().getAllOnce().map {
            BackupJournalEvent(it.id, it.habitId, it.date, it.type, it.payload)
        }
        val reminders = db.reminderDao().getAllOnce().map {
            BackupReminder(it.id, it.habitId, it.timeOfDay, it.daysMask)
        }
        return json.encodeToString(
            BackupPayload(
                categories = categories,
                habits = habits,
                checklistItems = items,
                completions = completions,
                notes = notes,
                journalEvents = events,
                reminders = reminders,
            ),
        )
    }

    suspend fun importJson(rawJson: String) {
        val payload = json.decodeFromString<BackupPayload>(rawJson)
        db.withTransaction {
            db.reminderDao().deleteAll()
            db.journalEventDao().deleteAll()
            db.noteDao().deleteAll()
            db.completionDao().deleteAll()
            db.checklistDao().deleteAll()
            db.habitDao().deleteAll()
            db.categoryDao().deleteAll()

            payload.categories.forEach {
                db.categoryDao().insert(CategoryEntity(it.id, it.name, it.sortOrder))
            }
            payload.habits.forEach {
                db.habitDao().insert(
                    HabitEntity(
                        id = it.id,
                        title = it.title,
                        description = it.description,
                        colorArgb = it.colorArgb,
                        iconKey = it.iconKey,
                        type = it.type,
                        frequencyType = it.frequencyType,
                        frequencyData = it.frequencyData,
                        trackingType = it.trackingType,
                        targetValue = it.targetValue,
                        unit = it.unit,
                        stepSize = it.stepSize,
                        targetMode = it.targetMode,
                        categoryId = it.categoryId,
                        startDate = it.startDate,
                        endDate = it.endDate,
                        notesEnabled = it.notesEnabled,
                        sortOrder = it.sortOrder,
                        archived = it.archived,
                        createdAt = it.createdAt,
                    ),
                )
            }
            if (payload.checklistItems.isNotEmpty()) {
                db.checklistDao().insertAll(
                    payload.checklistItems.map { ChecklistItemEntity(it.id, it.habitId, it.text, it.sortOrder) },
                )
            }
            if (payload.completions.isNotEmpty()) {
                db.completionDao().insertAll(
                    payload.completions.map {
                        CompletionEntity(it.id, it.habitId, it.date, it.value, it.done, it.checklistDoneJson, it.updatedAt)
                    },
                )
            }
            if (payload.notes.isNotEmpty()) {
                db.noteDao().insertAll(
                    payload.notes.map { NoteEntity(it.id, it.habitId, it.date, it.text, it.photoPath, it.createdAt) },
                )
            }
            if (payload.journalEvents.isNotEmpty()) {
                db.journalEventDao().insertAll(
                    payload.journalEvents.map { JournalEventEntity(it.id, it.habitId, it.date, it.type, it.payload) },
                )
            }
            if (payload.reminders.isNotEmpty()) {
                db.reminderDao().insertAll(
                    payload.reminders.map { ReminderEntity(it.id, it.habitId, it.timeOfDay, it.daysMask) },
                )
            }
        }
    }

    suspend fun exportCsv(): String {
        val habitsById = db.habitDao().getAllHabitsOnce().associateBy { it.id }
        val completions = db.completionDao().getAllOnce()
        val notes = db.noteDao().getAllOnce()

        val sb = StringBuilder()
        sb.appendLine("RecordType,HabitTitle,Date,Done,Value,Unit,NoteText")
        for (c in completions.sortedByDescending { it.date }) {
            val habit = habitsById[c.habitId] ?: continue
            val dateStr = LocalDate.ofEpochDay(c.date).toString()
            sb.appendLine(
                listOf(
                    "COMPLETION",
                    csvEscape(habit.title),
                    dateStr,
                    c.done.toString(),
                    c.value.toString(),
                    csvEscape(habit.unit),
                    "",
                ).joinToString(","),
            )
        }
        for (n in notes.sortedByDescending { it.date }) {
            val habit = habitsById[n.habitId] ?: continue
            val dateStr = LocalDate.ofEpochDay(n.date).toString()
            sb.appendLine(
                listOf(
                    "NOTE",
                    csvEscape(habit.title),
                    dateStr,
                    "",
                    "",
                    "",
                    csvEscape(n.text.orEmpty()),
                ).joinToString(","),
            )
        }
        return sb.toString()
    }

    private fun csvEscape(raw: String): String {
        val escaped = raw.replace("\"", "\"\"")
        return "\"$escaped\""
    }
}
