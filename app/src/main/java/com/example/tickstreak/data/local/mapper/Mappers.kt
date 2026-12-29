package com.example.tickstreak.data.local.mapper

import com.example.tickstreak.data.local.entity.CategoryEntity
import com.example.tickstreak.data.local.entity.ChecklistItemEntity
import com.example.tickstreak.data.local.entity.CompletionEntity
import com.example.tickstreak.data.local.entity.HabitEntity
import com.example.tickstreak.data.local.entity.JournalEventEntity
import com.example.tickstreak.data.local.entity.NoteEntity
import com.example.tickstreak.data.local.entity.ReminderEntity
import com.example.tickstreak.domain.model.Category
import com.example.tickstreak.domain.model.ChecklistItem
import com.example.tickstreak.domain.model.Completion
import com.example.tickstreak.domain.model.FrequencyConfig
import com.example.tickstreak.domain.model.FrequencyType
import com.example.tickstreak.domain.model.Habit
import com.example.tickstreak.domain.model.HabitType
import com.example.tickstreak.domain.model.JournalEvent
import com.example.tickstreak.domain.model.JournalEventType
import com.example.tickstreak.domain.model.Note
import com.example.tickstreak.domain.model.Reminder
import com.example.tickstreak.domain.model.TargetMode
import com.example.tickstreak.domain.model.TrackingType
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json

private val json = Json {
    ignoreUnknownKeys = true
    encodeDefaults = true
}

fun HabitEntity.toDomain(): Habit {
    val freqConfig = runCatching {
        json.decodeFromString<FrequencyConfig>(frequencyData)
    }.getOrDefault(FrequencyConfig())
    return Habit(
        id = id,
        title = title,
        description = description,
        colorArgb = colorArgb,
        iconKey = iconKey,
        type = HabitType.valueOf(type),
        frequencyType = FrequencyType.valueOf(frequencyType),
        frequencyConfig = freqConfig,
        trackingType = TrackingType.valueOf(trackingType),
        targetValue = targetValue,
        unit = unit,
        stepSize = stepSize,
        targetMode = TargetMode.valueOf(targetMode),
        categoryId = categoryId,
        startDate = startDate,
        endDate = endDate,
        notesEnabled = notesEnabled,
        sortOrder = sortOrder,
        archived = archived,
        createdAt = createdAt,
    )
}

fun Habit.toEntity(): HabitEntity = HabitEntity(
    id = id,
    title = title,
    description = description,
    colorArgb = colorArgb,
    iconKey = iconKey,
    type = type.name,
    frequencyType = frequencyType.name,
    frequencyData = json.encodeToString(frequencyConfig),
    trackingType = trackingType.name,
    targetValue = targetValue,
    unit = unit,
    stepSize = stepSize,
    targetMode = targetMode.name,
    categoryId = categoryId,
    startDate = startDate,
    endDate = endDate,
    notesEnabled = notesEnabled,
    sortOrder = sortOrder,
    archived = archived,
    createdAt = createdAt,
)

fun ChecklistItemEntity.toDomain(): ChecklistItem = ChecklistItem(
    id = id,
    habitId = habitId,
    text = text,
    sortOrder = sortOrder,
)

fun ChecklistItem.toEntity(): ChecklistItemEntity = ChecklistItemEntity(
    id = id,
    habitId = habitId,
    text = text,
    sortOrder = sortOrder,
)

fun CompletionEntity.toDomain(): Completion {
    val raw = checklistDoneJson
    val doneIds = if (raw.isNullOrBlank()) {
        emptySet()
    } else {
        runCatching { json.decodeFromString<Set<Long>>(raw) }.getOrDefault(emptySet())
    }
    return Completion(
        id = id,
        habitId = habitId,
        date = date,
        value = value,
        done = done,
        checklistDoneIds = doneIds,
        updatedAt = updatedAt,
    )
}

fun Completion.toEntity(): CompletionEntity = CompletionEntity(
    id = id,
    habitId = habitId,
    date = date,
    value = value,
    done = done,
    checklistDoneJson = if (checklistDoneIds.isEmpty()) null else json.encodeToString(checklistDoneIds.toList()),
    updatedAt = updatedAt,
)

fun NoteEntity.toDomain(): Note = Note(
    id = id,
    habitId = habitId,
    date = date,
    text = text,
    photoPath = photoPath,
    createdAt = createdAt,
)

fun Note.toEntity(): NoteEntity = NoteEntity(
    id = id,
    habitId = habitId,
    date = date,
    text = text,
    photoPath = photoPath,
    createdAt = createdAt,
)

fun JournalEventEntity.toDomain(): JournalEvent = JournalEvent(
    id = id,
    habitId = habitId,
    date = date,
    type = JournalEventType.valueOf(type),
    payload = payload,
)

fun JournalEvent.toEntity(): JournalEventEntity = JournalEventEntity(
    id = id,
    habitId = habitId,
    date = date,
    type = type.name,
    payload = payload,
)

fun CategoryEntity.toDomain(): Category = Category(
    id = id,
    name = name,
    sortOrder = sortOrder,
)

fun Category.toEntity(): CategoryEntity = CategoryEntity(
    id = id,
    name = name,
    sortOrder = sortOrder,
)

fun ReminderEntity.toDomain(): Reminder = Reminder(
    id = id,
    habitId = habitId,
    hour = timeOfDay / 60,
    minute = timeOfDay % 60,
    daysMask = daysMask,
)

fun Reminder.toEntity(): ReminderEntity = ReminderEntity(
    id = id,
    habitId = habitId,
    timeOfDay = hour * 60 + minute,
    daysMask = daysMask,
)
