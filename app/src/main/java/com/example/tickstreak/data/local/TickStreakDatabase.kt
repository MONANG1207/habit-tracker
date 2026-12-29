package com.example.tickstreak.data.local

import androidx.room.Database
import androidx.room.RoomDatabase
import com.example.tickstreak.data.local.dao.CategoryDao
import com.example.tickstreak.data.local.dao.ChecklistDao
import com.example.tickstreak.data.local.dao.CompletionDao
import com.example.tickstreak.data.local.dao.HabitDao
import com.example.tickstreak.data.local.dao.JournalEventDao
import com.example.tickstreak.data.local.dao.NoteDao
import com.example.tickstreak.data.local.dao.ReminderDao
import com.example.tickstreak.data.local.entity.CategoryEntity
import com.example.tickstreak.data.local.entity.ChecklistItemEntity
import com.example.tickstreak.data.local.entity.CompletionEntity
import com.example.tickstreak.data.local.entity.HabitEntity
import com.example.tickstreak.data.local.entity.JournalEventEntity
import com.example.tickstreak.data.local.entity.NoteEntity
import com.example.tickstreak.data.local.entity.ReminderEntity

@Database(
    entities = [
        CategoryEntity::class,
        HabitEntity::class,
        ChecklistItemEntity::class,
        CompletionEntity::class,
        NoteEntity::class,
        JournalEventEntity::class,
        ReminderEntity::class,
    ],
    version = 1,
    exportSchema = true,
)
abstract class TickStreakDatabase : RoomDatabase() {
    abstract fun habitDao(): HabitDao
    abstract fun checklistDao(): ChecklistDao
    abstract fun completionDao(): CompletionDao
    abstract fun noteDao(): NoteDao
    abstract fun journalEventDao(): JournalEventDao
    abstract fun categoryDao(): CategoryDao
    abstract fun reminderDao(): ReminderDao
}
