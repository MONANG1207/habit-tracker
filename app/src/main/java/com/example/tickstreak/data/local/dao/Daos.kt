package com.example.tickstreak.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.example.tickstreak.data.local.entity.CategoryEntity
import com.example.tickstreak.data.local.entity.ChecklistItemEntity
import com.example.tickstreak.data.local.entity.CompletionEntity
import com.example.tickstreak.data.local.entity.HabitEntity
import com.example.tickstreak.data.local.entity.JournalEventEntity
import com.example.tickstreak.data.local.entity.NoteEntity
import com.example.tickstreak.data.local.entity.ReminderEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface HabitDao {
    @Query("SELECT * FROM habits WHERE archived = 0 ORDER BY sortOrder ASC, createdAt ASC")
    fun observeActiveHabits(): Flow<List<HabitEntity>>

    @Query("SELECT * FROM habits WHERE archived = 1 ORDER BY sortOrder ASC, createdAt ASC")
    fun observeArchivedHabits(): Flow<List<HabitEntity>>

    @Query("SELECT * FROM habits ORDER BY sortOrder ASC, createdAt ASC")
    fun observeAllHabits(): Flow<List<HabitEntity>>

    @Query("SELECT * FROM habits WHERE id = :id")
    fun observeHabit(id: Long): Flow<HabitEntity?>

    @Query("SELECT * FROM habits WHERE id = :id")
    suspend fun getHabitById(id: Long): HabitEntity?

    @Query("SELECT * FROM habits ORDER BY sortOrder ASC, createdAt ASC")
    suspend fun getAllHabitsOnce(): List<HabitEntity>

    @Query("SELECT COALESCE(MAX(sortOrder), -1) + 1 FROM habits")
    suspend fun nextSortOrder(): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(habit: HabitEntity): Long

    @Update
    suspend fun update(habit: HabitEntity)

    @Query("UPDATE habits SET archived = :archived WHERE id = :id")
    suspend fun setArchived(id: Long, archived: Boolean)

    @Query("UPDATE habits SET sortOrder = :sortOrder WHERE id = :id")
    suspend fun updateSortOrder(id: Long, sortOrder: Int)

    @Query("UPDATE habits SET categoryId = :categoryId WHERE id = :habitId")
    suspend fun updateCategory(habitId: Long, categoryId: Long?)

    @Query("DELETE FROM habits WHERE id = :id")
    suspend fun deleteById(id: Long)

    @Query("DELETE FROM habits")
    suspend fun deleteAll()
}

@Dao
interface ChecklistDao {
    @Query("SELECT * FROM checklist_items ORDER BY sortOrder ASC, id ASC")
    fun observeAll(): Flow<List<ChecklistItemEntity>>

    @Query("SELECT * FROM checklist_items WHERE habitId = :habitId ORDER BY sortOrder ASC, id ASC")
    fun observeForHabit(habitId: Long): Flow<List<ChecklistItemEntity>>

    @Query("SELECT * FROM checklist_items WHERE habitId = :habitId ORDER BY sortOrder ASC, id ASC")
    suspend fun getForHabitOnce(habitId: Long): List<ChecklistItemEntity>

    @Query("SELECT * FROM checklist_items ORDER BY sortOrder ASC, id ASC")
    suspend fun getAllOnce(): List<ChecklistItemEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(items: List<ChecklistItemEntity>): List<Long>

    @Query("DELETE FROM checklist_items WHERE habitId = :habitId")
    suspend fun deleteForHabit(habitId: Long)

    @Query("DELETE FROM checklist_items")
    suspend fun deleteAll()
}

@Dao
interface CompletionDao {
    @Query("SELECT * FROM completions")
    fun observeAll(): Flow<List<CompletionEntity>>

    @Query("SELECT * FROM completions WHERE habitId = :habitId")
    fun observeForHabit(habitId: Long): Flow<List<CompletionEntity>>

    @Query("SELECT * FROM completions WHERE habitId = :habitId AND date = :date LIMIT 1")
    suspend fun get(habitId: Long, date: Long): CompletionEntity?

    @Query("SELECT * FROM completions WHERE habitId = :habitId")
    suspend fun getForHabitOnce(habitId: Long): List<CompletionEntity>

    @Query("SELECT * FROM completions")
    suspend fun getAllOnce(): List<CompletionEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(completion: CompletionEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(completions: List<CompletionEntity>)

    @Query("DELETE FROM completions WHERE habitId = :habitId AND date = :date")
    suspend fun delete(habitId: Long, date: Long)

    @Query("DELETE FROM completions")
    suspend fun deleteAll()
}

@Dao
interface NoteDao {
    @Query("SELECT * FROM notes ORDER BY date DESC, createdAt DESC")
    fun observeAll(): Flow<List<NoteEntity>>

    @Query("SELECT * FROM notes WHERE habitId = :habitId ORDER BY date DESC, createdAt DESC")
    fun observeForHabit(habitId: Long): Flow<List<NoteEntity>>

    @Query("SELECT * FROM notes WHERE id = :id")
    suspend fun getById(id: Long): NoteEntity?

    @Query("SELECT * FROM notes ORDER BY date DESC, createdAt DESC")
    suspend fun getAllOnce(): List<NoteEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(note: NoteEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(notes: List<NoteEntity>)

    @Query("DELETE FROM notes WHERE id = :id")
    suspend fun deleteById(id: Long)

    @Query("DELETE FROM notes")
    suspend fun deleteAll()
}

@Dao
interface JournalEventDao {
    @Query("SELECT * FROM journal_events ORDER BY date DESC, id DESC")
    fun observeAll(): Flow<List<JournalEventEntity>>

    @Query("SELECT * FROM journal_events WHERE habitId = :habitId ORDER BY date DESC, id DESC")
    fun observeForHabit(habitId: Long): Flow<List<JournalEventEntity>>

    @Query("SELECT * FROM journal_events WHERE habitId = :habitId")
    suspend fun getForHabitOnce(habitId: Long): List<JournalEventEntity>

    @Query("SELECT * FROM journal_events")
    suspend fun getAllOnce(): List<JournalEventEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(event: JournalEventEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(events: List<JournalEventEntity>)

    @Query("DELETE FROM journal_events WHERE habitId = :habitId AND type = :type")
    suspend fun deleteForHabitByType(habitId: Long, type: String)

    @Query("DELETE FROM journal_events WHERE id = :id")
    suspend fun deleteById(id: Long)

    @Query("DELETE FROM journal_events")
    suspend fun deleteAll()
}

@Dao
interface CategoryDao {
    @Query("SELECT * FROM categories ORDER BY sortOrder ASC, id ASC")
    fun observeAll(): Flow<List<CategoryEntity>>

    @Query("SELECT * FROM categories ORDER BY sortOrder ASC, id ASC")
    suspend fun getAllOnce(): List<CategoryEntity>

    @Query("SELECT COALESCE(MAX(sortOrder), -1) + 1 FROM categories")
    suspend fun nextSortOrder(): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(category: CategoryEntity): Long

    @Update
    suspend fun update(category: CategoryEntity)

    @Query("DELETE FROM categories WHERE id = :id")
    suspend fun deleteById(id: Long)

    @Query("DELETE FROM categories")
    suspend fun deleteAll()
}

@Dao
interface ReminderDao {
    @Query("SELECT * FROM reminders ORDER BY timeOfDay ASC")
    fun observeAll(): Flow<List<ReminderEntity>>

    @Query("SELECT * FROM reminders WHERE habitId = :habitId ORDER BY timeOfDay ASC")
    fun observeForHabit(habitId: Long): Flow<List<ReminderEntity>>

    @Query("SELECT * FROM reminders WHERE habitId = :habitId ORDER BY timeOfDay ASC")
    suspend fun getForHabitOnce(habitId: Long): List<ReminderEntity>

    @Query("SELECT * FROM reminders")
    suspend fun getAllOnce(): List<ReminderEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(reminders: List<ReminderEntity>)

    @Query("DELETE FROM reminders WHERE habitId = :habitId")
    suspend fun deleteForHabit(habitId: Long)

    @Query("DELETE FROM reminders")
    suspend fun deleteAll()
}
