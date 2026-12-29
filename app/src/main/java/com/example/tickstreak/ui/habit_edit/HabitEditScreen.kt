package com.example.tickstreak.ui.habit_edit

import android.Manifest
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.ArrowDownward
import androidx.compose.material.icons.rounded.ArrowUpward
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.RadioButton
import androidx.compose.material3.RadioButtonDefaults
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TimePicker
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.material3.rememberTimePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.tickstreak.domain.model.FrequencyType
import com.example.tickstreak.domain.model.HabitType
import com.example.tickstreak.domain.model.PeriodUnit
import com.example.tickstreak.domain.model.TargetMode
import com.example.tickstreak.domain.model.TrackingType
import com.example.tickstreak.reminders.ReminderScheduler
import com.example.tickstreak.ui.components.ColorPickerSheet
import com.example.tickstreak.ui.components.HabitIconCatalog
import com.example.tickstreak.ui.components.IconPickerSheet
import com.example.tickstreak.ui.components.TopBarCircleButton
import com.example.tickstreak.ui.components.formatFullDate
import com.example.tickstreak.ui.theme.AppColors
import com.example.tickstreak.ui.theme.LocalAccentColor
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneOffset
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HabitEditScreen(
    onBack: () -> Unit,
    onSaved: () -> Unit,
    viewModel: HabitEditViewModel = hiltViewModel(),
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val categories by viewModel.categories.collectAsStateWithLifecycle()
    val inUseIcons by viewModel.inUseIconKeys.collectAsStateWithLifecycle()
    val settings by viewModel.userSettings.collectAsStateWithLifecycle()
    val accent = LocalAccentColor.current
    val context = LocalContext.current

    var showColorPicker by remember { mutableStateOf(false) }
    var showIconPicker by remember { mutableStateOf(false) }
    var showStartDatePicker by remember { mutableStateOf(false) }
    var showEndDatePicker by remember { mutableStateOf(false) }
    var showNewCategoryDialog by remember { mutableStateOf(false) }
    var showReminderDialog by remember { mutableStateOf(false) }

    val notificationPermissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission(),
    ) { _ ->
        showReminderDialog = true
    }

    val fieldColors = OutlinedTextFieldDefaults.colors(
        focusedBorderColor = accent,
        unfocusedBorderColor = AppColors.Outline,
        focusedContainerColor = AppColors.Surface,
        unfocusedContainerColor = AppColors.Surface,
        focusedTextColor = AppColors.TextPrimary,
        unfocusedTextColor = AppColors.TextPrimary,
        cursorColor = accent,
        focusedPlaceholderColor = AppColors.TextSecondary,
        unfocusedPlaceholderColor = AppColors.TextSecondary,
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(AppColors.Bg)
            .statusBarsPadding()
            .navigationBarsPadding(),
    ) {
        // Top bar
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            TopBarCircleButton(
                icon = Icons.AutoMirrored.Rounded.ArrowBack,
                contentDescription = "Back",
                onClick = onBack,
            )
            Spacer(modifier = Modifier.width(14.dp))
            Text(
                text = if (state.isEditing) "Edit Habit" else "Add Habit",
                style = MaterialTheme.typography.headlineMedium,
                color = AppColors.TextPrimary,
                modifier = Modifier.weight(1f),
            )
            Row(
                modifier = Modifier
                    .clip(RoundedCornerShape(50))
                    .background(if (state.canSave) accent else AppColors.SurfaceHigh)
                    .clickable(enabled = state.canSave) {
                        viewModel.save { onSaved() }
                    }
                    .padding(horizontal = 16.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = "Save",
                    style = MaterialTheme.typography.labelLarge,
                    color = if (state.canSave) Color.Black else AppColors.TextSecondary,
                )
                Spacer(modifier = Modifier.width(4.dp))
                Icon(
                    imageVector = Icons.Rounded.Check,
                    contentDescription = "Save habit",
                    tint = if (state.canSave) Color.Black else AppColors.TextSecondary,
                    modifier = Modifier.size(18.dp),
                )
            }
        }

        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp)
                .padding(bottom = 32.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            // 1. Title
            OutlinedTextField(
                value = state.title,
                onValueChange = viewModel::setTitle,
                placeholder = { Text("Enter Habit Title") },
                singleLine = true,
                shape = RoundedCornerShape(18.dp),
                colors = fieldColors,
                modifier = Modifier.fillMaxWidth(),
            )

            // 2. Description
            OutlinedTextField(
                value = state.description,
                onValueChange = viewModel::setDescription,
                placeholder = { Text("Enter Description (optional)") },
                minLines = 2,
                maxLines = 4,
                shape = RoundedCornerShape(18.dp),
                colors = fieldColors,
                modifier = Modifier.fillMaxWidth(),
            )

            // 3. Color & Icon row
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                SectionCard(
                    modifier = Modifier
                        .weight(1f)
                        .clickable { showColorPicker = true },
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                    ) {
                        Text(
                            text = "Color",
                            style = MaterialTheme.typography.titleSmall,
                            color = AppColors.TextPrimary,
                        )
                        Box(
                            modifier = Modifier
                                .size(34.dp)
                                .clip(CircleShape)
                                .background(Color(state.colorArgb))
                                .border(2.dp, Color.White.copy(alpha = 0.25f), CircleShape),
                        )
                    }
                }

                SectionCard(
                    modifier = Modifier
                        .weight(1f)
                        .clickable { showIconPicker = true },
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                    ) {
                        Text(
                            text = "Icon",
                            style = MaterialTheme.typography.titleSmall,
                            color = AppColors.TextPrimary,
                        )
                        Box(
                            modifier = Modifier
                                .size(34.dp)
                                .clip(RoundedCornerShape(10.dp))
                                .background(AppColors.SurfaceHigh),
                            contentAlignment = Alignment.Center,
                        ) {
                            Icon(
                                imageVector = HabitIconCatalog.resolve(state.iconKey),
                                contentDescription = "Selected icon",
                                tint = Color(state.colorArgb),
                                modifier = Modifier.size(20.dp),
                            )
                        }
                    }
                }
            }

            // 4. Type card
            SectionCard {
                Text("Type", style = MaterialTheme.typography.titleSmall, color = AppColors.TextPrimary)
                Spacer(modifier = Modifier.height(10.dp))
                SegmentedRow(
                    options = listOf(HabitType.BUILD to "Build A Habit", HabitType.QUIT to "Quit A Habit"),
                    selected = state.habitType,
                    accent = accent,
                    onSelect = viewModel::setHabitType,
                )
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = if (state.habitType == HabitType.BUILD) {
                        "Do it regularly. Tap to mark it done."
                    } else {
                        "Break a bad habit. Tap X only if you slip."
                    },
                    style = MaterialTheme.typography.bodySmall,
                    color = AppColors.TextSecondary,
                )
            }

            // 5. Frequency card
            SectionCard {
                Text("Frequency", style = MaterialTheme.typography.titleSmall, color = AppColors.TextPrimary)
                Spacer(modifier = Modifier.height(6.dp))

                FrequencyOptionRow(
                    label = "Everyday",
                    selected = state.frequencyType == FrequencyType.DAILY,
                    accent = accent,
                    onClick = { viewModel.setFrequencyType(FrequencyType.DAILY) },
                )

                FrequencyOptionRow(
                    label = "Specific Days of Week",
                    selected = state.frequencyType == FrequencyType.WEEKDAYS,
                    accent = accent,
                    onClick = { viewModel.setFrequencyType(FrequencyType.WEEKDAYS) },
                )
                if (state.frequencyType == FrequencyType.WEEKDAYS) {
                    Spacer(modifier = Modifier.height(6.dp))
                    WeekdayChipsRow(
                        selectedDays = state.weekdays,
                        accent = accent,
                        onToggle = viewModel::toggleWeekday,
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                }

                FrequencyOptionRow(
                    label = "Specific Days of Month",
                    selected = state.frequencyType == FrequencyType.MONTH_DAYS,
                    accent = accent,
                    onClick = { viewModel.setFrequencyType(FrequencyType.MONTH_DAYS) },
                )
                if (state.frequencyType == FrequencyType.MONTH_DAYS) {
                    Spacer(modifier = Modifier.height(6.dp))
                    MonthDaysGrid(
                        selectedDays = state.monthDays,
                        accent = accent,
                        onToggle = viewModel::toggleMonthDay,
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                }

                FrequencyOptionRow(
                    label = "Some Days Per Period",
                    selected = state.frequencyType == FrequencyType.PERIOD,
                    accent = accent,
                    onClick = { viewModel.setFrequencyType(FrequencyType.PERIOD) },
                )
                if (state.frequencyType == FrequencyType.PERIOD) {
                    Spacer(modifier = Modifier.height(8.dp))
                    PeriodConfigEditor(
                        target = state.periodTarget,
                        unit = state.periodUnit,
                        customDays = state.periodCustomDays,
                        accent = accent,
                        onTargetChange = viewModel::setPeriodTarget,
                        onUnitChange = viewModel::setPeriodUnit,
                        onCustomDaysChange = viewModel::setPeriodCustomDays,
                    )
                }
            }

            // 6. Tracking card (only for Build habits)
            if (state.habitType == HabitType.BUILD) {
                SectionCard {
                    Text("Tracking", style = MaterialTheme.typography.titleSmall, color = AppColors.TextPrimary)
                    Spacer(modifier = Modifier.height(10.dp))
                    SegmentedRow(
                        options = listOf(
                            TrackingType.TICK to "Tick",
                            TrackingType.COUNT to "Count",
                            TrackingType.CHECKLIST to "Checklist",
                        ),
                        selected = state.trackingType,
                        accent = accent,
                        onSelect = viewModel::setTrackingType,
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = when (state.trackingType) {
                            TrackingType.TICK -> "Tap once to mark the day done."
                            TrackingType.COUNT -> "Track a numeric target each day (e.g. steps or glasses)."
                            TrackingType.CHECKLIST -> "Complete a list of sub-tasks for this habit."
                        },
                        style = MaterialTheme.typography.bodySmall,
                        color = AppColors.TextSecondary,
                    )

                    if (state.trackingType == TrackingType.COUNT) {
                        Spacer(modifier = Modifier.height(12.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            OutlinedTextField(
                                value = state.targetValueText,
                                onValueChange = viewModel::setTargetValueText,
                                label = { Text("Target") },
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                                singleLine = true,
                                shape = RoundedCornerShape(14.dp),
                                colors = fieldColors,
                                modifier = Modifier.weight(1f),
                            )
                            OutlinedTextField(
                                value = state.unit,
                                onValueChange = viewModel::setUnit,
                                label = { Text("Unit (e.g. Steps)") },
                                singleLine = true,
                                shape = RoundedCornerShape(14.dp),
                                colors = fieldColors,
                                modifier = Modifier.weight(1.3f),
                            )
                        }
                        Spacer(modifier = Modifier.height(10.dp))
                        OutlinedTextField(
                            value = state.stepSizeText,
                            onValueChange = viewModel::setStepSizeText,
                            label = { Text("Step per tap") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                            singleLine = true,
                            shape = RoundedCornerShape(14.dp),
                            colors = fieldColors,
                            modifier = Modifier.fillMaxWidth(),
                        )
                        Spacer(modifier = Modifier.height(10.dp))
                        SegmentedRow(
                            options = listOf(
                                TargetMode.AT_LEAST to "At least",
                                TargetMode.AT_MOST to "At most",
                            ),
                            selected = state.targetMode,
                            accent = accent,
                            onSelect = viewModel::setTargetMode,
                        )
                    }

                    if (state.trackingType == TrackingType.CHECKLIST) {
                        Spacer(modifier = Modifier.height(12.dp))
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            state.checklistItems.forEachIndexed { index, itemText ->
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                                ) {
                                    OutlinedTextField(
                                        value = itemText,
                                        onValueChange = { viewModel.updateChecklistItem(index, it) },
                                        placeholder = { Text("Step ${index + 1}") },
                                        singleLine = true,
                                        shape = RoundedCornerShape(14.dp),
                                        colors = fieldColors,
                                        modifier = Modifier.weight(1f),
                                    )
                                    IconButton(
                                        onClick = { viewModel.moveChecklistItem(index, -1) },
                                        enabled = index > 0,
                                    ) {
                                        Icon(
                                            Icons.Rounded.ArrowUpward,
                                            contentDescription = "Move up",
                                            tint = if (index > 0) AppColors.TextPrimary else AppColors.Outline,
                                        )
                                    }
                                    IconButton(
                                        onClick = { viewModel.moveChecklistItem(index, 1) },
                                        enabled = index < state.checklistItems.lastIndex,
                                    ) {
                                        Icon(
                                            Icons.Rounded.ArrowDownward,
                                            contentDescription = "Move down",
                                            tint = if (index < state.checklistItems.lastIndex) AppColors.TextPrimary else AppColors.Outline,
                                        )
                                    }
                                    IconButton(onClick = { viewModel.removeChecklistItem(index) }) {
                                        Icon(
                                            Icons.Rounded.Close,
                                            contentDescription = "Remove step",
                                            tint = AppColors.TextSecondary,
                                        )
                                    }
                                }
                            }
                            TextButton(
                                onClick = viewModel::addChecklistItem,
                                contentPadding = PaddingValues(horizontal = 4.dp),
                            ) {
                                Icon(Icons.Rounded.Add, contentDescription = null, tint = accent)
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("Add checklist item", color = accent)
                            }
                        }
                    }
                }
            }

            // 7. Category
            SectionCard {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Text("Category", style = MaterialTheme.typography.titleSmall, color = AppColors.TextPrimary)
                    TextButton(onClick = { showNewCategoryDialog = true }) {
                        Icon(Icons.Rounded.Add, contentDescription = null, tint = accent, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("New", color = accent)
                    }
                }
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    val noneSelected = state.categoryId == null
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(50))
                            .background(if (noneSelected) accent else AppColors.SurfaceHigh)
                            .clickable { viewModel.setCategoryId(null) }
                            .padding(horizontal = 14.dp, vertical = 8.dp),
                    ) {
                        Text(
                            text = "None",
                            style = MaterialTheme.typography.labelLarge,
                            color = if (noneSelected) Color.Black else AppColors.TextPrimary,
                        )
                    }
                    categories.forEach { cat ->
                        val isSelected = state.categoryId == cat.id
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(50))
                                .background(if (isSelected) accent else AppColors.SurfaceHigh)
                                .clickable { viewModel.setCategoryId(cat.id) }
                                .padding(horizontal = 14.dp, vertical = 8.dp),
                        ) {
                            Text(
                                text = cat.name,
                                style = MaterialTheme.typography.labelLarge,
                                color = if (isSelected) Color.Black else AppColors.TextPrimary,
                            )
                        }
                    }
                }
            }

            // 8. Reminders
            SectionCard {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Text("Reminders", style = MaterialTheme.typography.titleSmall, color = AppColors.TextPrimary)
                    TextButton(
                        onClick = {
                            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
                                !ReminderScheduler.hasNotificationPermission(context)
                            ) {
                                notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                            } else {
                                showReminderDialog = true
                            }
                        },
                    ) {
                        Icon(Icons.Rounded.NotificationsActive, contentDescription = null, tint = accent, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Add", color = accent)
                    }
                }
                if (state.reminders.isEmpty()) {
                    Text(
                        text = "No reminders set",
                        style = MaterialTheme.typography.bodySmall,
                        color = AppColors.TextSecondary,
                    )
                } else {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        state.reminders.forEachIndexed { idx, rem ->
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(14.dp))
                                    .background(AppColors.SurfaceHigh)
                                    .padding(horizontal = 12.dp, vertical = 8.dp),
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = formatTime(rem.hour, rem.minute, settings.use24HourTime),
                                        style = MaterialTheme.typography.titleSmall,
                                        color = AppColors.TextPrimary,
                                    )
                                    Text(
                                        text = formatDaysMask(rem.daysMask),
                                        style = MaterialTheme.typography.bodySmall,
                                        color = AppColors.TextSecondary,
                                    )
                                }
                                IconButton(onClick = { viewModel.removeReminder(idx) }) {
                                    Icon(
                                        Icons.Rounded.Delete,
                                        contentDescription = "Remove reminder",
                                        tint = AppColors.TextSecondary,
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // 9. Start Date, End Date & Notes enabled
            SectionCard {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { showStartDatePicker = true }
                        .padding(vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Text("Start date", style = MaterialTheme.typography.titleSmall, color = AppColors.TextPrimary)
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            text = formatFullDate(state.startDate),
                            style = MaterialTheme.typography.bodyMedium,
                            color = accent,
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Icon(
                            Icons.Rounded.CalendarMonth,
                            contentDescription = "Change start date",
                            tint = accent,
                            modifier = Modifier.size(18.dp),
                        )
                    }
                }

                Spacer(modifier = Modifier.height(6.dp))

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 4.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text("End date", style = MaterialTheme.typography.titleSmall, color = AppColors.TextPrimary)
                        if (state.endDate != null) {
                            Text(
                                text = formatFullDate(state.endDate!!),
                                style = MaterialTheme.typography.bodySmall,
                                color = accent,
                                modifier = Modifier.clickable { showEndDatePicker = true },
                            )
                        }
                    }
                    Switch(
                        checked = state.endDate != null,
                        onCheckedChange = { enabled ->
                            if (enabled) {
                                showEndDatePicker = true
                            } else {
                                viewModel.setEndDate(null)
                            }
                        },
                        colors = SwitchDefaults.colors(
                            checkedThumbColor = Color.Black,
                            checkedTrackColor = accent,
                        ),
                    )
                }

                Spacer(modifier = Modifier.height(6.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Text("Notes enabled", style = MaterialTheme.typography.titleSmall, color = AppColors.TextPrimary)
                    Switch(
                        checked = state.notesEnabled,
                        onCheckedChange = viewModel::setNotesEnabled,
                        colors = SwitchDefaults.colors(
                            checkedThumbColor = Color.Black,
                            checkedTrackColor = accent,
                        ),
                    )
                }
            }
        }
    }

    if (showColorPicker) {
        ColorPickerSheet(
            selectedColorArgb = state.colorArgb,
            onSelect = viewModel::setColor,
            onDismiss = { showColorPicker = false },
        )
    }

    if (showIconPicker) {
        IconPickerSheet(
            selectedKey = state.iconKey,
            inUseKeys = inUseIcons,
            onSelect = viewModel::setIcon,
            onDismiss = { showIconPicker = false },
        )
    }

    if (showStartDatePicker) {
        val datePickerState = rememberDatePickerState(
            initialSelectedDateMillis = LocalDate.ofEpochDay(state.startDate)
                .atStartOfDay(ZoneOffset.UTC).toInstant().toEpochMilli(),
        )
        DatePickerDialog(
            onDismissRequest = { showStartDatePicker = false },
            confirmButton = {
                TextButton(
                    onClick = {
                        datePickerState.selectedDateMillis?.let { millis ->
                            val picked = Instant.ofEpochMilli(millis).atZone(ZoneOffset.UTC).toLocalDate()
                            viewModel.setStartDate(picked.toEpochDay())
                        }
                        showStartDatePicker = false
                    },
                ) {
                    Text("OK", color = accent)
                }
            },
            dismissButton = {
                TextButton(onClick = { showStartDatePicker = false }) {
                    Text("Cancel", color = AppColors.TextSecondary)
                }
            },
        ) {
            DatePicker(state = datePickerState)
        }
    }

    if (showEndDatePicker) {
        val initDate = state.endDate ?: (state.startDate + 30L)
        val datePickerState = rememberDatePickerState(
            initialSelectedDateMillis = LocalDate.ofEpochDay(initDate)
                .atStartOfDay(ZoneOffset.UTC).toInstant().toEpochMilli(),
        )
        DatePickerDialog(
            onDismissRequest = { showEndDatePicker = false },
            confirmButton = {
                TextButton(
                    onClick = {
                        datePickerState.selectedDateMillis?.let { millis ->
                            val picked = Instant.ofEpochMilli(millis).atZone(ZoneOffset.UTC).toLocalDate()
                            viewModel.setEndDate(picked.toEpochDay().coerceAtLeast(state.startDate))
                        }
                        showEndDatePicker = false
                    },
                ) {
                    Text("OK", color = accent)
                }
            },
            dismissButton = {
                TextButton(onClick = { showEndDatePicker = false }) {
                    Text("Cancel", color = AppColors.TextSecondary)
                }
            },
        ) {
            DatePicker(state = datePickerState)
        }
    }

    if (showNewCategoryDialog) {
        var newName by remember { mutableStateOf("") }
        AlertDialog(
            onDismissRequest = { showNewCategoryDialog = false },
            containerColor = AppColors.Surface,
            titleContentColor = AppColors.TextPrimary,
            title = { Text("New Category") },
            text = {
                OutlinedTextField(
                    value = newName,
                    onValueChange = { newName = it },
                    placeholder = { Text("Category name") },
                    singleLine = true,
                    colors = fieldColors,
                    modifier = Modifier.fillMaxWidth(),
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        viewModel.createAndSelectCategory(newName)
                        showNewCategoryDialog = false
                    },
                ) {
                    Text("Create", color = accent)
                }
            },
            dismissButton = {
                TextButton(onClick = { showNewCategoryDialog = false }) {
                    Text("Cancel", color = AppColors.TextSecondary)
                }
            },
        )
    }

    if (showReminderDialog) {
        AddReminderDialog(
            is24Hour = settings.use24HourTime,
            accent = accent,
            onDismiss = { showReminderDialog = false },
            onAdd = { hour, minute, mask ->
                viewModel.addReminder(hour, minute, mask)
                showReminderDialog = false
            },
        )
    }
}

@Composable
private fun SectionCard(
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit,
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(24.dp))
            .background(AppColors.Surface)
            .padding(16.dp),
    ) {
        content()
    }
}

@Composable
private fun <T> SegmentedRow(
    options: List<Pair<T, String>>,
    selected: T,
    accent: Color,
    onSelect: (T) -> Unit,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(50))
            .background(AppColors.SurfaceHigh)
            .padding(4.dp),
        horizontalArrangement = Arrangement.spacedBy(4.dp),
    ) {
        options.forEach { (value, label) ->
            val isSelected = value == selected
            Box(
                modifier = Modifier
                    .weight(1f)
                    .clip(RoundedCornerShape(50))
                    .background(if (isSelected) accent else Color.Transparent)
                    .clickable { onSelect(value) }
                    .padding(vertical = 10.dp),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    text = label,
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.SemiBold,
                    color = if (isSelected) Color.Black else AppColors.TextPrimary,
                )
            }
        }
    }
}

@Composable
private fun FrequencyOptionRow(
    label: String,
    selected: Boolean,
    accent: Color,
    onClick: () -> Unit,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .clickable(onClick = onClick)
            .padding(vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        RadioButton(
            selected = selected,
            onClick = onClick,
            colors = RadioButtonDefaults.colors(
                selectedColor = accent,
                unselectedColor = AppColors.TextSecondary,
            ),
        )
        Text(
            text = label,
            style = MaterialTheme.typography.bodyLarge,
            color = AppColors.TextPrimary,
        )
    }
}

@Composable
private fun WeekdayChipsRow(
    selectedDays: Set<Int>,
    accent: Color,
    onToggle: (Int) -> Unit,
) {
    val labels = listOf(1 to "M", 2 to "T", 3 to "W", 4 to "T", 5 to "F", 6 to "S", 7 to "S")
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        labels.forEach { (day, label) ->
            val isSelected = day in selectedDays
            Box(
                modifier = Modifier
                    .weight(1f)
                    .aspectRatio(1f)
                    .clip(CircleShape)
                    .background(if (isSelected) accent else AppColors.SurfaceHigh)
                    .clickable { onToggle(day) },
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    text = label,
                    style = MaterialTheme.typography.labelLarge,
                    color = if (isSelected) Color.Black else AppColors.TextPrimary,
                )
            }
        }
    }
}

@Composable
private fun MonthDaysGrid(
    selectedDays: Set<Int>,
    accent: Color,
    onToggle: (Int) -> Unit,
) {
    val rows = (1..31).toList().chunked(7)
    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        rows.forEach { row ->
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                row.forEach { day ->
                    val isSelected = day in selectedDays
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .aspectRatio(1f)
                            .clip(CircleShape)
                            .background(if (isSelected) accent else AppColors.SurfaceHigh)
                            .clickable { onToggle(day) },
                        contentAlignment = Alignment.Center,
                    ) {
                        Text(
                            text = day.toString(),
                            style = MaterialTheme.typography.labelMedium,
                            color = if (isSelected) Color.Black else AppColors.TextPrimary,
                        )
                    }
                }
                repeat(7 - row.size) {
                    Spacer(modifier = Modifier.weight(1f))
                }
            }
        }
    }
}

@Composable
private fun PeriodConfigEditor(
    target: Int,
    unit: PeriodUnit,
    customDays: Int,
    accent: Color,
    onTargetChange: (Int) -> Unit,
    onUnitChange: (PeriodUnit) -> Unit,
    onCustomDaysChange: (Int) -> Unit,
) {
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Text("Times per period", style = MaterialTheme.typography.bodyMedium, color = AppColors.TextPrimary)
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                Box(
                    modifier = Modifier
                        .size(34.dp)
                        .clip(CircleShape)
                        .background(AppColors.SurfaceHigh)
                        .clickable { onTargetChange(target - 1) },
                    contentAlignment = Alignment.Center,
                ) {
                    Text("-", color = AppColors.TextPrimary, style = MaterialTheme.typography.titleMedium)
                }
                Text(
                    text = "$target",
                    style = MaterialTheme.typography.titleMedium,
                    color = accent,
                )
                Box(
                    modifier = Modifier
                        .size(34.dp)
                        .clip(CircleShape)
                        .background(AppColors.SurfaceHigh)
                        .clickable { onTargetChange(target + 1) },
                    contentAlignment = Alignment.Center,
                ) {
                    Text("+", color = AppColors.TextPrimary, style = MaterialTheme.typography.titleMedium)
                }
            }
        }
        SegmentedRow(
            options = listOf(
                PeriodUnit.WEEK to "Week",
                PeriodUnit.MONTH to "Month",
                PeriodUnit.CUSTOM_DAYS to "Custom",
            ),
            selected = unit,
            accent = accent,
            onSelect = onUnitChange,
        )
        if (unit == PeriodUnit.CUSTOM_DAYS) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Text("Period length (days)", style = MaterialTheme.typography.bodyMedium, color = AppColors.TextPrimary)
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    Box(
                        modifier = Modifier
                            .size(34.dp)
                            .clip(CircleShape)
                            .background(AppColors.SurfaceHigh)
                            .clickable { onCustomDaysChange(customDays - 1) },
                        contentAlignment = Alignment.Center,
                    ) {
                        Text("-", color = AppColors.TextPrimary, style = MaterialTheme.typography.titleMedium)
                    }
                    Text(
                        text = "$customDays d",
                        style = MaterialTheme.typography.titleMedium,
                        color = accent,
                    )
                    Box(
                        modifier = Modifier
                            .size(34.dp)
                            .clip(CircleShape)
                            .background(AppColors.SurfaceHigh)
                            .clickable { onCustomDaysChange(customDays + 1) },
                        contentAlignment = Alignment.Center,
                    ) {
                        Text("+", color = AppColors.TextPrimary, style = MaterialTheme.typography.titleMedium)
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun AddReminderDialog(
    is24Hour: Boolean,
    accent: Color,
    onDismiss: () -> Unit,
    onAdd: (hour: Int, minute: Int, daysMask: Int) -> Unit,
) {
    val timeState = rememberTimePickerState(initialHour = 9, initialMinute = 0, is24Hour = is24Hour)
    var daysMask by remember { mutableIntStateOf(0b1111111) }
    val dayLetters = listOf("M", "T", "W", "T", "F", "S", "S")

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = AppColors.Surface,
        title = { Text("Add Reminder", color = AppColors.TextPrimary) },
        text = {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                TimePicker(state = timeState)
                Spacer(modifier = Modifier.height(10.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                    dayLetters.forEachIndexed { idx, letter ->
                        val bit = 1 shl idx
                        val selected = (daysMask and bit) != 0
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .aspectRatio(1f)
                                .clip(CircleShape)
                                .background(if (selected) accent else AppColors.SurfaceHigh)
                                .clickable {
                                    val toggled = daysMask xor bit
                                    if (toggled != 0) daysMask = toggled
                                },
                            contentAlignment = Alignment.Center,
                        ) {
                            Text(
                                text = letter,
                                style = MaterialTheme.typography.labelMedium,
                                color = if (selected) Color.Black else AppColors.TextPrimary,
                            )
                        }
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = { onAdd(timeState.hour, timeState.minute, daysMask) }) {
                Text("Add", color = accent)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel", color = AppColors.TextSecondary)
            }
        },
    )
}

fun formatTime(hour: Int, minute: Int, use24h: Boolean): String {
    return if (use24h) {
        String.format(Locale.ENGLISH, "%02d:%02d", hour, minute)
    } else {
        val amPm = if (hour < 12) "AM" else "PM"
        val h12 = when {
            hour == 0 -> 12
            hour > 12 -> hour - 12
            else -> hour
        }
        String.format(Locale.ENGLISH, "%d:%02d %s", h12, minute, amPm)
    }
}

private fun formatDaysMask(mask: Int): String {
    if (mask == 0b1111111) return "Every day"
    val names = listOf("Mon", "Tue", "Wed", "Thu", "Fri", "Sat", "Sun")
    return names.filterIndexed { idx, _ -> (mask and (1 shl idx)) != 0 }.joinToString(", ")
}
