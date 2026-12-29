package com.example.tickstreak.ui.journal

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.ArrowDropDown
import androidx.compose.material.icons.rounded.IosShare
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.tickstreak.domain.model.Note
import com.example.tickstreak.ui.components.DateHeaderTitle
import com.example.tickstreak.ui.components.NoteEditorDialog
import com.example.tickstreak.ui.components.TimelineRow
import com.example.tickstreak.ui.components.TopBarCircleButton
import com.example.tickstreak.ui.theme.AppColors
import com.example.tickstreak.ui.theme.LocalAccentColor
import java.time.format.DateTimeFormatter
import java.util.Locale

@Composable
fun JournalScreen(
    onOpenSettings: () -> Unit,
    onShareProgress: () -> Unit,
    viewModel: JournalViewModel = hiltViewModel(),
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val accent = LocalAccentColor.current
    var showFilterMenu by remember { mutableStateOf(false) }
    var editingNote by remember { mutableStateOf<Note?>(null) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(AppColors.Bg)
            .statusBarsPadding(),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            DateHeaderTitle(
                selectedDate = state.today,
                today = state.today,
                modifier = Modifier.weight(1f),
            )
            TopBarCircleButton(
                icon = Icons.Rounded.IosShare,
                contentDescription = "Share progress",
                onClick = onShareProgress,
            )
            Spacer(modifier = Modifier.width(8.dp))
            TopBarCircleButton(
                icon = Icons.Rounded.Settings,
                contentDescription = "Settings",
                onClick = onOpenSettings,
            )
        }

        if (state.habits.isNotEmpty()) {
            Box(
                modifier = Modifier
                    .padding(horizontal = 16.dp, vertical = 4.dp),
            ) {
                val selectedName = state.habits.firstOrNull { it.id == state.selectedHabitId }?.title
                    ?: "All Habits"
                Row(
                    modifier = Modifier
                        .clip(RoundedCornerShape(50))
                        .background(AppColors.SurfaceHigh)
                        .clickable { showFilterMenu = true }
                        .padding(horizontal = 14.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = selectedName,
                        style = MaterialTheme.typography.labelLarge,
                        color = accent,
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Icon(
                        imageVector = Icons.Rounded.ArrowDropDown,
                        contentDescription = "Filter by habit",
                        tint = accent,
                        modifier = Modifier.size(18.dp),
                    )
                }

                DropdownMenu(
                    expanded = showFilterMenu,
                    onDismissRequest = { showFilterMenu = false },
                    containerColor = AppColors.SurfaceHigh,
                ) {
                    DropdownMenuItem(
                        text = { Text("All Habits", color = AppColors.TextPrimary) },
                        onClick = {
                            showFilterMenu = false
                            viewModel.selectHabitFilter(null)
                        },
                    )
                    state.habits.forEach { habit ->
                        DropdownMenuItem(
                            text = { Text(habit.title, color = AppColors.TextPrimary) },
                            onClick = {
                                showFilterMenu = false
                                viewModel.selectHabitFilter(habit.id)
                            },
                        )
                    }
                }
            }
        }

        if (state.groups.isEmpty()) {
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .padding(bottom = 80.dp),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    text = "Your journey will appear here",
                    style = MaterialTheme.typography.bodyLarge,
                    color = AppColors.TextSecondary,
                )
            }
        } else {
            val monthFmt = remember { DateTimeFormatter.ofPattern("MMMM yyyy", Locale.ENGLISH) }
            LazyColumn(
                modifier = Modifier.weight(1f),
                contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 104.dp),
            ) {
                state.groups.forEach { (yearMonth, entries) ->
                    item(key = "header_${yearMonth}") {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 12.dp),
                            contentAlignment = Alignment.Center,
                        ) {
                            Text(
                                text = yearMonth.format(monthFmt),
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.SemiBold,
                                color = AppColors.TextSecondary,
                            )
                        }
                    }
                    itemsIndexed(entries, key = { _, e -> e.key }) { idx, entry ->
                        TimelineRow(
                            entry = entry,
                            isLastInSection = idx == entries.lastIndex,
                            onEditNote = { editingNote = it },
                            onDeleteNote = { viewModel.deleteNote(it.id) },
                        )
                    }
                }
            }
        }
    }

    editingNote?.let { note ->
        NoteEditorDialog(
            title = "Edit Note",
            initialText = note.text.orEmpty(),
            onConfirm = { newText -> viewModel.updateNoteText(note, newText) },
            onDismiss = { editingNote = null },
        )
    }
}
