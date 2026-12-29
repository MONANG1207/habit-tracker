package com.example.tickstreak.domain.model

import kotlinx.serialization.Serializable

enum class HabitType {
    BUILD,
    QUIT,
}

enum class FrequencyType {
    DAILY,
    WEEKDAYS,
    MONTH_DAYS,
    PERIOD,
}

enum class PeriodUnit {
    WEEK,
    MONTH,
    CUSTOM_DAYS,
}

enum class TrackingType {
    TICK,
    COUNT,
    CHECKLIST,
}

enum class TargetMode {
    AT_LEAST,
    AT_MOST,
}

enum class JournalEventType {
    STARTED,
    STREAK_MILESTONE,
}

@Serializable
data class FrequencyConfig(
    val weekdays: Set<Int> = setOf(1, 2, 3, 4, 5, 6, 7),
    val monthDays: Set<Int> = setOf(1),
    val periodTarget: Int = 3,
    val periodUnit: PeriodUnit = PeriodUnit.WEEK,
    val periodDaysLength: Int = 7,
)

data class Habit(
    val id: Long = 0,
    val title: String,
    val description: String = "",
    val colorArgb: Int,
    val iconKey: String,
    val type: HabitType = HabitType.BUILD,
    val frequencyType: FrequencyType = FrequencyType.DAILY,
    val frequencyConfig: FrequencyConfig = FrequencyConfig(),
    val trackingType: TrackingType = TrackingType.TICK,
    val targetValue: Double = 1.0,
    val unit: String = "",
    val stepSize: Double = 1.0,
    val targetMode: TargetMode = TargetMode.AT_LEAST,
    val categoryId: Long? = null,
    val startDate: Long,
    val endDate: Long? = null,
    val notesEnabled: Boolean = true,
    val sortOrder: Int = 0,
    val archived: Boolean = false,
    val createdAt: Long = System.currentTimeMillis(),
)

data class ChecklistItem(
    val id: Long = 0,
    val habitId: Long,
    val text: String,
    val sortOrder: Int = 0,
)

data class Completion(
    val id: Long = 0,
    val habitId: Long,
    val date: Long,
    val value: Double = 0.0,
    val done: Boolean = false,
    val checklistDoneIds: Set<Long> = emptySet(),
    val updatedAt: Long = System.currentTimeMillis(),
)

data class Note(
    val id: Long = 0,
    val habitId: Long,
    val date: Long,
    val text: String? = null,
    val photoPath: String? = null,
    val createdAt: Long = System.currentTimeMillis(),
)

data class JournalEvent(
    val id: Long = 0,
    val habitId: Long,
    val date: Long,
    val type: JournalEventType,
    val payload: String = "",
)

data class Category(
    val id: Long = 0,
    val name: String,
    val sortOrder: Int = 0,
)

data class Reminder(
    val id: Long = 0,
    val habitId: Long,
    val hour: Int,
    val minute: Int,
    val daysMask: Int = 0b1111111, // bit 0 = Mon .. bit 6 = Sun
)
