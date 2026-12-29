package com.example.tickstreak.ui.habit_detail

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.BarChart
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Checklist
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.PhotoCamera
import androidx.compose.material.icons.rounded.PhotoLibrary
import androidx.compose.material.icons.rounded.PostAdd
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.core.content.FileProvider
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.tickstreak.domain.logic.HabitCalculator
import com.example.tickstreak.domain.model.Completion
import com.example.tickstreak.domain.model.Habit
import com.example.tickstreak.domain.model.HabitType
import com.example.tickstreak.domain.model.Note
import com.example.tickstreak.domain.model.TrackingType
import com.example.tickstreak.ui.components.ChecklistActionSheet
import com.example.tickstreak.ui.components.CountInputDialog
import com.example.tickstreak.ui.components.HabitIconCatalog
import com.example.tickstreak.ui.components.NoteEditorDialog
import com.example.tickstreak.ui.components.TimelineRow
import com.example.tickstreak.ui.components.TopBarCircleButton
import com.example.tickstreak.ui.theme.AppColors
import com.example.tickstreak.ui.theme.LocalAccentColor
import java.io.File
import java.time.LocalDate
import java.time.YearMonth
import java.time.format.DateTimeFormatter
import java.util.Locale

@Composable
fun HabitDetailScreen(
    onBack: () -> Unit,
    onEdit: (Long) -> Unit,
    onOpenStats: (Long) -> Unit,
    viewModel: HabitDetailViewModel = hiltViewModel(),
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val habit = state.habit
    val context = LocalContext.current
    val haptics = LocalHapticFeedback.current
    val accent = LocalAccentColor.current

    var showCalendarSheet by remember { mutableStateOf(false) }
    var showNoteDialog by remember { mutableStateOf(false) }
    var showChecklistSheet by remember { mutableStateOf(false) }
    var showCountDialog by remember { mutableStateOf(false) }
    var showPhotoChoiceDialog by remember { mutableStateOf(false) }
    var pendingCaptionUri by remember { mutableStateOf<Uri?>(null) }
    var pendingCameraFile by remember { mutableStateOf<File?>(null) }
    var pendingCaptionCameraFile by remember { mutableStateOf<File?>(null) }
    var editingNote by remember { mutableStateOf<Note?>(null) }

    val photoPickerLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.PickVisualMedia(),
    ) { uri ->
        if (uri != null) {
            pendingCaptionUri = uri
        }
    }

    val cameraLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.TakePicture(),
    ) { success ->
        val file = pendingCameraFile
        pendingCameraFile = null
        if (success && file != null) {
            pendingCaptionCameraFile = file
        }
    }

    if (habit == null) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(AppColors.Bg)
                .statusBarsPadding(),
            contentAlignment = Alignment.Center,
        ) {
            Text("Habit not found", color = AppColors.TextSecondary)
        }
        return
    }

    val habitColor = Color(habit.colorArgb)
    val todayEpoch = state.today.toEpochDay()
    val todayComp = state.completionsByDate[todayEpoch]
    val isCompletedToday = when (habit.type) {
        HabitType.BUILD -> todayComp?.done == true
        HabitType.QUIT -> !HabitCalculator.isQuitSlipped(habit, todayComp)
    }
    val statusText = when {
        habit.type == HabitType.QUIT && HabitCalculator.isQuitSlipped(habit, todayComp) -> "Slipped"
        habit.type == HabitType.QUIT -> "Clean"
        isCompletedToday -> "Completed"
        else -> "Pending"
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(AppColors.Bg)
            .navigationBarsPadding(),
        contentPadding = PaddingValues(bottom = 40.dp),
    ) {
        item {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(
                                habitColor.copy(alpha = 0.25f),
                                AppColors.Bg,
                            ),
                        ),
                    )
                    .statusBarsPadding()
                    .padding(horizontal = 16.dp, vertical = 12.dp),
            ) {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    // Top bar
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        TopBarCircleButton(
                            icon = Icons.AutoMirrored.Rounded.ArrowBack,
                            contentDescription = "Back",
                            onClick = onBack,
                        )
                        Spacer(modifier = Modifier.weight(1f))
                        TopBarCircleButton(
                            icon = Icons.Rounded.Edit,
                            contentDescription = "Edit habit",
                            onClick = { onEdit(habit.id) },
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        TopBarCircleButton(
                            icon = Icons.Rounded.BarChart,
                            contentDescription = "Habit stats",
                            onClick = { onOpenStats(habit.id) },
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        TopBarCircleButton(
                            icon = Icons.Rounded.CalendarMonth,
                            contentDescription = "Backdate calendar",
                            onClick = { showCalendarSheet = true },
                        )
                    }

                    Spacer(modifier = Modifier.height(20.dp))

                    // Large 80dp rounded-square icon
                    Box(
                        modifier = Modifier
                            .size(80.dp)
                            .clip(RoundedCornerShape(22.dp))
                            .background(habitColor.copy(alpha = 0.2f))
                            .border(1.5.dp, habitColor.copy(alpha = 0.5f), RoundedCornerShape(22.dp)),
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(
                            imageVector = HabitIconCatalog.resolve(habit.iconKey),
                            contentDescription = habit.title,
                            tint = habitColor,
                            modifier = Modifier.size(40.dp),
                        )
                    }

                    Spacer(modifier = Modifier.height(14.dp))

                    Text(
                        text = habit.title,
                        style = MaterialTheme.typography.headlineMedium,
                        color = AppColors.TextPrimary,
                        textAlign = TextAlign.Center,
                    )
                    if (habit.description.isNotBlank()) {
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = habit.description,
                            style = MaterialTheme.typography.bodyMedium,
                            color = AppColors.TextSecondary,
                            textAlign = TextAlign.Center,
                        )
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    // Status chip
                    val chipColor = when {
                        habit.type == HabitType.QUIT && HabitCalculator.isQuitSlipped(habit, todayComp) -> AppColors.QuitRed
                        isCompletedToday -> habitColor
                        else -> AppColors.SurfaceHigh
                    }
                    val chipTextColor = if (
                        (habit.type == HabitType.BUILD && isCompletedToday) ||
                        (habit.type == HabitType.QUIT && !HabitCalculator.isQuitSlipped(habit, todayComp))
                    ) {
                        Color.Black
                    } else {
                        AppColors.TextPrimary
                    }
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(50))
                            .background(chipColor)
                            .padding(horizontal = 14.dp, vertical = 6.dp),
                    ) {
                        Text(
                            text = statusText,
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.SemiBold,
                            color = chipTextColor,
                        )
                    }

                    Spacer(modifier = Modifier.height(22.dp))

                    // Three stats
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(22.dp))
                            .background(AppColors.Surface)
                            .padding(vertical = 16.dp),
                        horizontalArrangement = Arrangement.SpaceEvenly,
                    ) {
                        StatColumn(
                            value = "${state.stats.currentStreak}",
                            label = "Current Streak",
                        )
                        StatColumn(
                            value = "${state.stats.bestStreak}",
                            label = "Best Streak",
                        )
                        StatColumn(
                            value = "${state.stats.efficiencyPercent}%",
                            label = "Efficiency",
                        )
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    // Three action buttons
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        val primaryLabel = when {
                            habit.type == HabitType.QUIT -> if (HabitCalculator.isQuitSlipped(habit, todayComp)) "Undo Slip" else "Log Slip"
                            habit.trackingType == TrackingType.COUNT -> "Add Step"
                            habit.trackingType == TrackingType.CHECKLIST -> "Checklist"
                            isCompletedToday -> "Done"
                            else -> "Mark Done"
                        }
                        val primaryIcon = when {
                            habit.type == HabitType.QUIT -> Icons.Rounded.Close
                            habit.trackingType == TrackingType.COUNT && !isCompletedToday -> Icons.Rounded.Add
                            habit.trackingType == TrackingType.CHECKLIST && !isCompletedToday -> Icons.Rounded.Checklist
                            else -> Icons.Rounded.Check
                        }
                        val primaryBg = if (habit.type == HabitType.QUIT) AppColors.QuitRed else habitColor
                        val primaryFg = if (habit.type == HabitType.QUIT) Color.White else Color.Black

                        DetailActionButton(
                            icon = primaryIcon,
                            label = primaryLabel,
                            bgColor = primaryBg,
                            fgColor = primaryFg,
                            onClick = {
                                if (state.hapticsEnabled) {
                                    haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                                }
                                when {
                                    habit.type == HabitType.BUILD && habit.trackingType == TrackingType.CHECKLIST ->
                                        showChecklistSheet = true
                                    habit.type == HabitType.BUILD && habit.trackingType == TrackingType.COUNT ->
                                        viewModel.toggleToday()
                                    else -> viewModel.toggleToday()
                                }
                            },
                            modifier = Modifier.weight(1f),
                        )

                        if (habit.notesEnabled) {
                            DetailActionButton(
                                icon = Icons.Rounded.PostAdd,
                                label = "Add Note",
                                bgColor = AppColors.SurfaceHigh,
                                fgColor = AppColors.TextPrimary,
                                onClick = { showNoteDialog = true },
                                modifier = Modifier.weight(1f),
                            )

                            DetailActionButton(
                                icon = Icons.Rounded.PhotoCamera,
                                label = "Add Photo",
                                bgColor = AppColors.SurfaceHigh,
                                fgColor = AppColors.TextPrimary,
                                onClick = { showPhotoChoiceDialog = true },
                                modifier = Modifier.weight(1f),
                            )
                        }
                    }
                }
            }
        }

        // Habit timeline
        if (state.timelineGroups.isNotEmpty()) {
            val monthFmt = DateTimeFormatter.ofPattern("MMMM yyyy", Locale.ENGLISH)
            state.timelineGroups.forEach { (yearMonth, entries) ->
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
                    Box(modifier = Modifier.padding(horizontal = 16.dp)) {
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

    if (showCalendarSheet) {
        BackdateCalendarSheet(
            habit = habit,
            completionsByDate = state.completionsByDate,
            today = state.today,
            onToggleDate = viewModel::toggleDateFromCalendar,
            onDismiss = { showCalendarSheet = false },
        )
    }

    if (showChecklistSheet) {
        ChecklistActionSheet(
            habit = habit,
            items = state.checklistItems,
            doneIds = todayComp?.checklistDoneIds.orEmpty(),
            dateEpoch = todayEpoch,
            onToggleItem = viewModel::toggleChecklistItem,
            onDismiss = { showChecklistSheet = false },
        )
    }

    if (showCountDialog) {
        CountInputDialog(
            habit = habit,
            currentValue = todayComp?.value ?: 0.0,
            onConfirm = viewModel::setCountValue,
            onDismiss = { showCountDialog = false },
        )
    }

    if (showNoteDialog) {
        NoteEditorDialog(
            title = "Add Note",
            initialText = "",
            onConfirm = viewModel::addTextNote,
            onDismiss = { showNoteDialog = false },
        )
    }

    editingNote?.let { note ->
        NoteEditorDialog(
            title = "Edit Note",
            initialText = note.text.orEmpty(),
            onConfirm = { viewModel.updateNoteText(note, it) },
            onDismiss = { editingNote = null },
        )
    }

    if (showPhotoChoiceDialog) {
        AlertDialog(
            onDismissRequest = { showPhotoChoiceDialog = false },
            containerColor = AppColors.Surface,
            title = { Text("Add Photo", color = AppColors.TextPrimary) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(14.dp))
                            .background(AppColors.SurfaceHigh)
                            .clickable {
                                showPhotoChoiceDialog = false
                                val file = viewModel.createTempCameraFile()
                                pendingCameraFile = file
                                val uri = FileProvider.getUriForFile(
                                    context,
                                    "${context.packageName}.fileprovider",
                                    file,
                                )
                                cameraLauncher.launch(uri)
                            }
                            .padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Icon(Icons.Rounded.PhotoCamera, contentDescription = null, tint = accent)
                        Spacer(modifier = Modifier.width(12.dp))
                        Text("Take Photo", color = AppColors.TextPrimary, style = MaterialTheme.typography.bodyLarge)
                    }
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(14.dp))
                            .background(AppColors.SurfaceHigh)
                            .clickable {
                                showPhotoChoiceDialog = false
                                photoPickerLauncher.launch(
                                    PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly),
                                )
                            }
                            .padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Icon(Icons.Rounded.PhotoLibrary, contentDescription = null, tint = accent)
                        Spacer(modifier = Modifier.width(12.dp))
                        Text("Choose from Gallery", color = AppColors.TextPrimary, style = MaterialTheme.typography.bodyLarge)
                    }
                }
            },
            confirmButton = {},
            dismissButton = {
                TextButton(onClick = { showPhotoChoiceDialog = false }) {
                    Text("Cancel", color = AppColors.TextSecondary)
                }
            },
        )
    }

    pendingCaptionUri?.let { uri ->
        PhotoCaptionDialog(
            onConfirm = { caption ->
                viewModel.savePhotoFromUri(uri, caption)
                pendingCaptionUri = null
            },
            onDismiss = { pendingCaptionUri = null },
        )
    }

    pendingCaptionCameraFile?.let { file ->
        PhotoCaptionDialog(
            onConfirm = { caption ->
                viewModel.saveCameraPhotoFile(file, caption)
                pendingCaptionCameraFile = null
            },
            onDismiss = {
                file.delete()
                pendingCaptionCameraFile = null
            },
        )
    }
}

@Composable
private fun PhotoCaptionDialog(
    onConfirm: (String?) -> Unit,
    onDismiss: () -> Unit,
) {
    val accent = LocalAccentColor.current
    var caption by remember { mutableStateOf("") }
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = AppColors.Surface,
        title = { Text("Add Caption (optional)", color = AppColors.TextPrimary) },
        text = {
            OutlinedTextField(
                value = caption,
                onValueChange = { caption = it },
                placeholder = { Text("Write a caption...") },
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = accent,
                    unfocusedBorderColor = AppColors.Outline,
                    focusedTextColor = AppColors.TextPrimary,
                    unfocusedTextColor = AppColors.TextPrimary,
                ),
                modifier = Modifier.fillMaxWidth(),
            )
        },
        confirmButton = {
            TextButton(onClick = { onConfirm(caption) }) {
                Text("Save", color = accent)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel", color = AppColors.TextSecondary)
            }
        },
    )
}

@Composable
private fun StatColumn(value: String, label: String) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(
            text = value,
            style = MaterialTheme.typography.headlineMedium,
            color = AppColors.TextPrimary,
        )
        Spacer(modifier = Modifier.height(2.dp))
        Text(
            text = label,
            style = MaterialTheme.typography.bodySmall,
            color = AppColors.TextSecondary,
        )
    }
}

@Composable
private fun DetailActionButton(
    icon: ImageVector,
    label: String,
    bgColor: Color,
    fgColor: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(18.dp))
            .background(bgColor)
            .clickable(onClick = onClick)
            .padding(vertical = 12.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Icon(imageVector = icon, contentDescription = label, tint = fgColor, modifier = Modifier.size(22.dp))
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium,
            fontWeight = FontWeight.SemiBold,
            color = fgColor,
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BackdateCalendarSheet(
    habit: Habit,
    completionsByDate: Map<Long, Completion>,
    today: LocalDate,
    onToggleDate: (Long) -> Unit,
    onDismiss: () -> Unit,
) {
    var displayedMonth by remember { mutableStateOf(YearMonth.from(today)) }
    val habitColor = Color(habit.colorArgb)
    val monthTitle = remember(displayedMonth) {
        displayedMonth.format(DateTimeFormatter.ofPattern("MMMM yyyy", Locale.ENGLISH))
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        containerColor = AppColors.Surface,
        contentColor = AppColors.TextPrimary,
        shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp)
                .padding(bottom = 28.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                IconButton(onClick = { displayedMonth = displayedMonth.minusMonths(1) }) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowLeft,
                        contentDescription = "Previous month",
                        tint = AppColors.ScoreAmber,
                    )
                }
                Text(
                    text = monthTitle,
                    style = MaterialTheme.typography.titleLarge,
                    color = AppColors.TextPrimary,
                )
                IconButton(
                    onClick = {
                        if (displayedMonth < YearMonth.from(today)) {
                            displayedMonth = displayedMonth.plusMonths(1)
                        }
                    },
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
                        contentDescription = "Next month",
                        tint = if (displayedMonth < YearMonth.from(today)) AppColors.ScoreAmber else AppColors.Outline,
                    )
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            val weekdays = listOf("Mon", "Tue", "Wed", "Thu", "Fri", "Sat", "Sun")
            Row(modifier = Modifier.fillMaxWidth()) {
                weekdays.forEach { d ->
                    Text(
                        text = d,
                        style = MaterialTheme.typography.labelSmall,
                        color = AppColors.TextSecondary,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.weight(1f),
                    )
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            val firstOfMonth = displayedMonth.atDay(1)
            val leadingBlanks = firstOfMonth.dayOfWeek.value - 1
            val daysInMonth = displayedMonth.lengthOfMonth()
            val totalCells = leadingBlanks + daysInMonth
            val rows = (totalCells + 6) / 7

            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                for (r in 0 until rows) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        for (c in 0 until 7) {
                            val cellIndex = r * 7 + c
                            val dayNum = cellIndex - leadingBlanks + 1
                            if (dayNum in 1..daysInMonth) {
                                val date = displayedMonth.atDay(dayNum)
                                val epoch = date.toEpochDay()
                                val isFuture = date.isAfter(today)
                                val comp = completionsByDate[epoch]
                                val slipped = HabitCalculator.isQuitSlipped(habit, comp)
                                val done = if (habit.type == HabitType.QUIT) {
                                    !isFuture && epoch >= habit.startDate && !slipped && date.isBefore(today)
                                } else {
                                    comp?.done == true
                                }

                                val bgColor = when {
                                    slipped -> AppColors.QuitRed.copy(alpha = 0.35f)
                                    done -> habitColor.copy(alpha = 0.28f)
                                    else -> Color.Transparent
                                }
                                val borderModifier = when {
                                    slipped -> Modifier.border(1.5.dp, AppColors.QuitRed, CircleShape)
                                    done -> Modifier.border(1.5.dp, habitColor, CircleShape)
                                    date == today -> Modifier.border(1.dp, AppColors.Outline, CircleShape)
                                    else -> Modifier
                                }

                                Box(
                                    modifier = Modifier
                                        .weight(1f)
                                        .aspectRatio(1f)
                                        .clip(CircleShape)
                                        .background(bgColor)
                                        .then(borderModifier)
                                        .clickable(enabled = !isFuture) {
                                            onToggleDate(epoch)
                                        },
                                    contentAlignment = Alignment.Center,
                                ) {
                                    Text(
                                        text = dayNum.toString(),
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = when {
                                            isFuture -> AppColors.Outline
                                            done -> habitColor
                                            slipped -> AppColors.QuitRed
                                            else -> AppColors.TextPrimary
                                        },
                                    )
                                }
                            } else {
                                Spacer(modifier = Modifier.weight(1f))
                            }
                        }
                    }
                }
            }
        }
    }
}
