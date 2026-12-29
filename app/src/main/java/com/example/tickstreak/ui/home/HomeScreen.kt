package com.example.tickstreak.ui.home

import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.GridView
import androidx.compose.material.icons.rounded.IosShare
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.Speed
import androidx.compose.material.icons.rounded.ViewAgenda
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.tickstreak.data.preferences.HomeLayoutMode
import com.example.tickstreak.domain.model.Habit
import com.example.tickstreak.domain.model.HabitType
import com.example.tickstreak.domain.model.TrackingType
import com.example.tickstreak.ui.components.ChecklistActionSheet
import com.example.tickstreak.ui.components.CountInputDialog
import com.example.tickstreak.ui.components.DateHeaderTitle
import com.example.tickstreak.ui.components.HabitCard
import com.example.tickstreak.ui.components.ListGridView
import com.example.tickstreak.ui.components.NoteEditorDialog
import com.example.tickstreak.ui.components.TopBarCircleButton
import com.example.tickstreak.ui.components.WeekStrip
import com.example.tickstreak.ui.theme.AppColors
import com.example.tickstreak.ui.theme.LocalAccentColor
import java.util.Locale

@Composable
fun HomeScreen(
    onOpenHabitDetail: (Long) -> Unit,
    onEditHabit: (Long) -> Unit,
    onOpenScore: () -> Unit,
    onOpenSettings: () -> Unit,
    onOpenRearrange: () -> Unit,
    onShareProgress: () -> Unit,
    viewModel: HomeViewModel = hiltViewModel(),
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val accent = LocalAccentColor.current

    var checklistTargetHabitId by remember { mutableStateOf<Long?>(null) }
    var countDialogHabit by remember { mutableStateOf<Habit?>(null) }
    var noteTargetHabit by remember { mutableStateOf<Habit?>(null) }
    var deleteConfirmHabit by remember { mutableStateOf<Habit?>(null) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(AppColors.Bg)
            .statusBarsPadding(),
    ) {
        // Top Header
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            DateHeaderTitle(
                selectedDate = state.selectedDate,
                today = state.today,
                modifier = Modifier.weight(1f),
            )
            TopBarCircleButton(
                icon = if (state.layoutMode == HomeLayoutMode.CARD) {
                    Icons.Rounded.GridView
                } else {
                    Icons.Rounded.ViewAgenda
                },
                contentDescription = "Toggle card or list view",
                onClick = viewModel::toggleLayoutMode,
            )
            Spacer(modifier = Modifier.width(8.dp))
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

        if (state.layoutMode == HomeLayoutMode.CARD) {
            WeekStrip(
                today = state.today,
                selectedDate = state.selectedDate,
                dayRatioProvider = viewModel::dayRatio,
                onSelectDate = viewModel::selectDate,
            )
            Spacer(modifier = Modifier.height(14.dp))
        }

        // Filter & Habit Score row
        FilterAndScoreRow(
            allCount = state.allItems.size,
            dueCount = state.dueCount,
            selectedFilter = state.filter,
            overallScore = state.overallScore,
            accent = accent,
            onSelectFilter = viewModel::setFilter,
            onOpenScore = onOpenScore,
        )

        Spacer(modifier = Modifier.height(10.dp))

        if (state.allItems.isEmpty()) {
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .padding(bottom = 80.dp),
                contentAlignment = Alignment.Center,
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        text = "No habits yet",
                        style = MaterialTheme.typography.titleMedium,
                        color = AppColors.TextSecondary,
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = "Tap + to add your first habit",
                        style = MaterialTheme.typography.bodyMedium,
                        color = AppColors.TextSecondary.copy(alpha = 0.7f),
                        textAlign = TextAlign.Center,
                    )
                }
            }
        } else if (state.visibleItems.isEmpty()) {
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .padding(bottom = 80.dp),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    text = "No habits due on this day",
                    style = MaterialTheme.typography.bodyLarge,
                    color = AppColors.TextSecondary,
                )
            }
        } else if (state.layoutMode == HomeLayoutMode.LIST) {
            ListGridView(
                habits = state.visibleItems.map { it.habit },
                completionsByHabit = state.completionsByHabit,
                today = state.today,
                selectedDate = state.selectedDate,
                dayRatioProvider = viewModel::dayRatio,
                hapticsEnabled = state.hapticsEnabled,
                onSelectDate = viewModel::selectDate,
                onHabitClick = onOpenHabitDetail,
                onCellClick = { habit, epoch ->
                    if (habit.type == HabitType.BUILD && habit.trackingType == TrackingType.CHECKLIST) {
                        checklistTargetHabitId = habit.id
                    } else {
                        viewModel.onListCellTap(habit, epoch)
                    }
                },
                modifier = Modifier.weight(1f),
            )
        } else {
            val selectedEpoch = state.selectedDate.toEpochDay()
            LazyColumn(
                modifier = Modifier.weight(1f),
                contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 4.dp, bottom = 104.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                items(state.visibleItems, key = { it.habit.id }) { item ->
                    HabitCard(
                        habit = item.habit,
                        streak = item.streak,
                        completionsByDate = item.completionsByDate,
                        checklistItems = item.checklistItems,
                        selectedDate = state.selectedDate,
                        today = state.today,
                        showHeatmap = state.showHeatmap,
                        hapticsEnabled = state.hapticsEnabled,
                        onCardClick = { onOpenHabitDetail(item.habit.id) },
                        onPrimaryAction = {
                            if (item.habit.type == HabitType.BUILD &&
                                item.habit.trackingType == TrackingType.CHECKLIST
                            ) {
                                checklistTargetHabitId = item.habit.id
                            } else {
                                viewModel.onPrimaryAction(item.habit, selectedEpoch)
                            }
                        },
                        onPrimaryLongPress = {
                            if (item.habit.type == HabitType.BUILD &&
                                item.habit.trackingType == TrackingType.COUNT
                            ) {
                                countDialogHabit = item.habit
                            }
                        },
                        onAddNoteClick = { noteTargetHabit = item.habit },
                        onEditClick = { onEditHabit(item.habit.id) },
                        onArchiveClick = { viewModel.archiveHabit(item.habit.id) },
                        onDeleteClick = { deleteConfirmHabit = item.habit },
                        onMoveClick = onOpenRearrange,
                    )
                }
            }
        }
    }

    // Checklist sheet
    val checklistItem = checklistTargetHabitId?.let { id ->
        state.allItems.firstOrNull { it.habit.id == id }
    }
    if (checklistItem != null) {
        val epoch = state.selectedDate.toEpochDay()
        ChecklistActionSheet(
            habit = checklistItem.habit,
            items = checklistItem.checklistItems,
            doneIds = checklistItem.completionsByDate[epoch]?.checklistDoneIds.orEmpty(),
            dateEpoch = epoch,
            onToggleItem = { itemId ->
                viewModel.toggleChecklistItem(checklistItem.habit.id, epoch, itemId)
            },
            onDismiss = { checklistTargetHabitId = null },
        )
    }

    // Exact count dialog
    countDialogHabit?.let { habit ->
        val epoch = state.selectedDate.toEpochDay()
        val currentVal = state.completionsByHabit[habit.id]?.get(epoch)?.value ?: 0.0
        CountInputDialog(
            habit = habit,
            currentValue = currentVal,
            onConfirm = { v -> viewModel.setCountValue(habit.id, epoch, v) },
            onDismiss = { countDialogHabit = null },
        )
    }

    // Quick Note dialog
    noteTargetHabit?.let { habit ->
        val epoch = state.selectedDate.toEpochDay()
        NoteEditorDialog(
            title = "Note — ${habit.title}",
            initialText = "",
            onConfirm = { text -> viewModel.addNote(habit.id, epoch, text) },
            onDismiss = { noteTargetHabit = null },
        )
    }

    // Delete confirm dialog
    deleteConfirmHabit?.let { habit ->
        AlertDialog(
            onDismissRequest = { deleteConfirmHabit = null },
            containerColor = AppColors.Surface,
            title = { Text("Delete Habit?", color = AppColors.TextPrimary) },
            text = {
                Text(
                    "Delete \"${habit.title}\" and all its history? This cannot be undone.",
                    color = AppColors.TextSecondary,
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        viewModel.deleteHabit(habit.id)
                        deleteConfirmHabit = null
                    },
                ) {
                    Text("Delete", color = AppColors.QuitRed)
                }
            },
            dismissButton = {
                TextButton(onClick = { deleteConfirmHabit = null }) {
                    Text("Cancel", color = AppColors.TextSecondary)
                }
            },
        )
    }
}

@Composable
private fun FilterAndScoreRow(
    allCount: Int,
    dueCount: Int,
    selectedFilter: HomeFilter,
    overallScore: Double,
    accent: Color,
    onSelectFilter: (HomeFilter) -> Unit,
    onOpenScore: () -> Unit,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.Bottom,
    ) {
        Column {
            Text(
                text = "Filter",
                style = MaterialTheme.typography.bodySmall,
                color = AppColors.TextSecondary,
            )
            Spacer(modifier = Modifier.height(6.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                FilterPill(
                    label = "All ($allCount)",
                    selected = selectedFilter == HomeFilter.ALL,
                    accent = accent,
                    onClick = { onSelectFilter(HomeFilter.ALL) },
                )
                FilterPill(
                    label = "Due ($dueCount)",
                    selected = selectedFilter == HomeFilter.DUE,
                    accent = accent,
                    onClick = { onSelectFilter(HomeFilter.DUE) },
                )
            }
        }

        Column(horizontalAlignment = Alignment.End) {
            Text(
                text = "Habit Score",
                style = MaterialTheme.typography.bodySmall,
                color = AppColors.TextSecondary,
            )
            Spacer(modifier = Modifier.height(6.dp))
            Row(
                modifier = Modifier
                    .clip(RoundedCornerShape(50))
                    .border(1.dp, AppColors.Outline, RoundedCornerShape(50))
                    .background(AppColors.Surface)
                    .clickable(onClick = onOpenScore)
                    .padding(horizontal = 12.dp, vertical = 7.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Icon(
                    imageVector = Icons.Rounded.Speed,
                    contentDescription = "Open Habit Score",
                    tint = accent,
                    modifier = Modifier.size(16.dp),
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = String.format(Locale.ENGLISH, "%.1f%%", overallScore),
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.SemiBold,
                    color = AppColors.TextPrimary,
                )
            }
        }
    }
}

@Composable
private fun FilterPill(
    label: String,
    selected: Boolean,
    accent: Color,
    onClick: () -> Unit,
) {
    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(50))
            .background(if (selected) accent else AppColors.SurfaceHigh)
            .clickable(onClick = onClick)
            .padding(horizontal = 14.dp, vertical = 7.dp),
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelLarge,
            fontWeight = FontWeight.SemiBold,
            color = if (selected) Color.Black else AppColors.TextPrimary,
        )
    }
}
