package com.example.tickstreak.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.Flag
import androidx.compose.material.icons.rounded.MoreHoriz
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.tickstreak.domain.model.Habit
import com.example.tickstreak.domain.model.JournalEvent
import com.example.tickstreak.domain.model.JournalEventType
import com.example.tickstreak.domain.model.Note
import com.example.tickstreak.ui.theme.AppColors
import java.io.File
import java.time.YearMonth

sealed interface TimelineEntry {
    val sortDate: Long
    val sortTimestamp: Long
    val habit: Habit
    val key: String

    data class NoteEntry(
        val note: Note,
        override val habit: Habit,
    ) : TimelineEntry {
        override val sortDate: Long get() = note.date
        override val sortTimestamp: Long get() = note.createdAt
        override val key: String get() = "note_${note.id}"
    }

    data class EventEntry(
        val event: JournalEvent,
        override val habit: Habit,
    ) : TimelineEntry {
        override val sortDate: Long get() = event.date
        override val sortTimestamp: Long get() = if (event.type == JournalEventType.STARTED) 0L else Long.MAX_VALUE / 2
        override val key: String get() = "event_${event.id}"
    }
}

fun buildTimelineGroups(
    habitsById: Map<Long, Habit>,
    notes: List<Note>,
    events: List<JournalEvent>,
    filterHabitId: Long? = null,
): List<Pair<YearMonth, List<TimelineEntry>>> {
    val entries = buildList {
        notes.forEach { note ->
            if (filterHabitId != null && note.habitId != filterHabitId) return@forEach
            val habit = habitsById[note.habitId] ?: return@forEach
            add(TimelineEntry.NoteEntry(note, habit))
        }
        events.forEach { event ->
            if (filterHabitId != null && event.habitId != filterHabitId) return@forEach
            val habit = habitsById[event.habitId] ?: return@forEach
            add(TimelineEntry.EventEntry(event, habit))
        }
    }.sortedWith(
        compareByDescending<TimelineEntry> { it.sortDate }
            .thenByDescending { it.sortTimestamp },
    )

    return entries
        .groupBy { entry ->
            val d = java.time.LocalDate.ofEpochDay(entry.sortDate)
            YearMonth.of(d.year, d.month)
        }
        .entries
        .sortedByDescending { it.key }
        .map { it.key to it.value }
}

@Composable
fun TimelineRow(
    entry: TimelineEntry,
    isLastInSection: Boolean,
    onEditNote: (Note) -> Unit,
    onDeleteNote: (Note) -> Unit,
) {
    val habitColor = Color(entry.habit.colorArgb)
    var showMenu by remember { mutableStateOf(false) }

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(IntrinsicSize.Min),
    ) {
        // Left timeline rail + icon dot
        Box(
            modifier = Modifier
                .width(42.dp)
                .fillMaxHeight(),
            contentAlignment = Alignment.TopCenter,
        ) {
            Box(
                modifier = Modifier
                    .width(2.dp)
                    .fillMaxHeight()
                    .padding(top = 18.dp, bottom = if (isLastInSection) 18.dp else 0.dp)
                    .background(AppColors.Outline),
            )
            Box(
                modifier = Modifier
                    .padding(top = 6.dp)
                    .size(34.dp)
                    .clip(CircleShape)
                    .background(habitColor.copy(alpha = 0.2f)),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = HabitIconCatalog.resolve(entry.habit.iconKey),
                    contentDescription = entry.habit.title,
                    tint = habitColor,
                    modifier = Modifier.size(18.dp),
                )
            }
        }

        Spacer(modifier = Modifier.width(10.dp))

        // Right card
        Column(
            modifier = Modifier
                .weight(1f)
                .padding(bottom = 14.dp)
                .clip(RoundedCornerShape(20.dp))
                .background(AppColors.Surface)
                .padding(14.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = entry.habit.title,
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.SemiBold,
                    color = habitColor,
                    modifier = Modifier.weight(1f),
                )
                Text(
                    text = formatShortDate(entry.sortDate),
                    style = MaterialTheme.typography.bodySmall,
                    color = AppColors.TextSecondary,
                )
                if (entry is TimelineEntry.NoteEntry) {
                    Box {
                        IconButton(
                            onClick = { showMenu = true },
                            modifier = Modifier.size(28.dp),
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.MoreHoriz,
                                contentDescription = "Note options",
                                tint = AppColors.TextSecondary,
                                modifier = Modifier.size(18.dp),
                            )
                        }
                        DropdownMenu(
                            expanded = showMenu,
                            onDismissRequest = { showMenu = false },
                            containerColor = AppColors.SurfaceHigh,
                        ) {
                            DropdownMenuItem(
                                text = { Text("Edit", color = AppColors.TextPrimary) },
                                onClick = {
                                    showMenu = false
                                    onEditNote(entry.note)
                                },
                            )
                            DropdownMenuItem(
                                text = { Text("Delete", color = AppColors.QuitRed) },
                                onClick = {
                                    showMenu = false
                                    onDeleteNote(entry.note)
                                },
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            when (entry) {
                is TimelineEntry.EventEntry -> {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        val isStarted = entry.event.type == JournalEventType.STARTED
                        Icon(
                            imageVector = if (isStarted) Icons.Rounded.Flag else Icons.Rounded.Bolt,
                            contentDescription = null,
                            tint = habitColor,
                            modifier = Modifier.size(18.dp),
                        )
                        Text(
                            text = if (isStarted) "Task Started" else entry.event.payload,
                            style = MaterialTheme.typography.bodyMedium,
                            fontWeight = FontWeight.Medium,
                            color = AppColors.TextPrimary,
                        )
                    }
                }

                is TimelineEntry.NoteEntry -> {
                    val note = entry.note
                    if (!note.photoPath.isNullOrBlank()) {
                        AsyncImage(
                            model = File(note.photoPath),
                            contentDescription = note.text ?: "Habit photo",
                            contentScale = ContentScale.Crop,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(190.dp)
                                .clip(RoundedCornerShape(14.dp)),
                        )
                        if (!note.text.isNullOrBlank()) {
                            Spacer(modifier = Modifier.height(8.dp))
                        }
                    }
                    if (!note.text.isNullOrBlank()) {
                        Text(
                            text = note.text,
                            style = MaterialTheme.typography.bodyMedium,
                            color = AppColors.TextPrimary,
                        )
                    }
                }
            }
        }
    }
}
