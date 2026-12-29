package com.example.tickstreak.ui.settings

import android.content.Intent
import android.provider.Settings
import androidx.activity.compose.rememberLauncherForActivityResult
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
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.automirrored.rounded.ViewQuilt
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Archive
import androidx.compose.material.icons.rounded.ArrowDownward
import androidx.compose.material.icons.rounded.ArrowUpward
import androidx.compose.material.icons.rounded.Backup
import androidx.compose.material.icons.rounded.Category
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.IosShare
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material.icons.rounded.Reorder
import androidx.compose.material.icons.rounded.Restore
import androidx.compose.material.icons.rounded.TableChart
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material.icons.rounded.ViewQuilt
import androidx.compose.material.icons.rounded.Whatshot
import androidx.compose.material.icons.rounded.Widgets
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.tickstreak.data.preferences.HomeLayoutMode
import com.example.tickstreak.domain.model.Category
import com.example.tickstreak.reminders.ReminderScheduler
import com.example.tickstreak.ui.components.HabitIconCatalog
import com.example.tickstreak.ui.components.TopBarCircleButton
import com.example.tickstreak.ui.theme.AppColors
import com.example.tickstreak.ui.theme.HabitPalette
import com.example.tickstreak.ui.theme.LocalAccentColor
import java.time.DayOfWeek

@Composable
fun SettingsScreen(
    onBack: () -> Unit,
    onShareProgress: () -> Unit,
    onOpenTheme: () -> Unit,
    onOpenLayout: () -> Unit,
    onOpenWidgets: () -> Unit,
    onOpenGeneral: () -> Unit,
    onOpenRearrange: () -> Unit,
    onOpenCategories: () -> Unit,
    onOpenArchive: () -> Unit,
    viewModel: SettingsViewModel = hiltViewModel(),
) {
    val statusMsg by viewModel.statusMessage.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }
    val accent = LocalAccentColor.current

    val exportBackupLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.CreateDocument("application/json"),
    ) { uri ->
        uri?.let(viewModel::exportBackupToUri)
    }

    val importBackupLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.OpenDocument(),
    ) { uri ->
        uri?.let(viewModel::importBackupFromUri)
    }

    val exportCsvLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.CreateDocument("text/csv"),
    ) { uri ->
        uri?.let(viewModel::exportCsvToUri)
    }

    var showBackupDialog by remember { mutableStateOf(false) }

    LaunchedEffect(statusMsg) {
        statusMsg?.let {
            snackbarHostState.showSnackbar(it)
            viewModel.clearStatusMessage()
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(AppColors.Bg)
            .statusBarsPadding()
            .navigationBarsPadding(),
    ) {
        Column(modifier = Modifier.fillMaxSize()) {
            SettingsTopBar(title = "Settings", onBack = onBack)

            LazyColumn(
                modifier = Modifier.weight(1f),
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp),
            ) {
                // Group 1
                item {
                    SettingsGroupCard {
                        SettingsRow(
                            icon = Icons.Rounded.IosShare,
                            label = "Share Progress",
                            onClick = onShareProgress,
                        )
                    }
                }

                // Group 2
                item {
                    SettingsGroupCard {
                        SettingsRow(
                            icon = Icons.Rounded.Palette,
                            label = "Theme",
                            onClick = onOpenTheme,
                        )
                        SettingsDivider()
                        SettingsRow(
                            icon = Icons.AutoMirrored.Rounded.ViewQuilt,
                            label = "Layout",
                            onClick = onOpenLayout,
                        )
                        SettingsDivider()
                        SettingsRow(
                            icon = Icons.Rounded.Widgets,
                            label = "Widgets",
                            onClick = onOpenWidgets,
                        )
                    }
                }

                // Group 3
                item {
                    SettingsGroupCard {
                        SettingsRow(
                            icon = Icons.Rounded.Tune,
                            label = "General",
                            onClick = onOpenGeneral,
                        )
                        SettingsDivider()
                        SettingsRow(
                            icon = Icons.Rounded.Reorder,
                            label = "Rearrange",
                            onClick = onOpenRearrange,
                        )
                        SettingsDivider()
                        SettingsRow(
                            icon = Icons.Rounded.Category,
                            label = "Categories",
                            onClick = onOpenCategories,
                        )
                        SettingsDivider()
                        SettingsRow(
                            icon = Icons.Rounded.Archive,
                            label = "Archive",
                            onClick = onOpenArchive,
                        )
                    }
                }

                // Group 4
                item {
                    SettingsGroupCard {
                        SettingsRow(
                            icon = Icons.Rounded.Backup,
                            label = "Backup & Restore",
                            onClick = { showBackupDialog = true },
                        )
                        SettingsDivider()
                        SettingsRow(
                            icon = Icons.Rounded.TableChart,
                            label = "Export Data",
                            onClick = { exportCsvLauncher.launch("tickstreak_export.csv") },
                        )
                    }
                }
            }
        }

        SnackbarHost(
            hostState = snackbarHostState,
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(16.dp),
        )
    }

    if (showBackupDialog) {
        AlertDialog(
            onDismissRequest = { showBackupDialog = false },
            containerColor = AppColors.Surface,
            title = { Text("Backup & Restore", color = AppColors.TextPrimary) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(14.dp))
                            .background(AppColors.SurfaceHigh)
                            .clickable {
                                showBackupDialog = false
                                exportBackupLauncher.launch("tickstreak_backup.json")
                            }
                            .padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Icon(Icons.Rounded.Download, contentDescription = null, tint = accent)
                        Spacer(modifier = Modifier.width(12.dp))
                        Column {
                            Text("Export Backup (JSON)", color = AppColors.TextPrimary, style = MaterialTheme.typography.titleSmall)
                            Text("Save all habits, completions, and notes locally", color = AppColors.TextSecondary, style = MaterialTheme.typography.bodySmall)
                        }
                    }
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(14.dp))
                            .background(AppColors.SurfaceHigh)
                            .clickable {
                                showBackupDialog = false
                                importBackupLauncher.launch(arrayOf("application/json", "*/*"))
                            }
                            .padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Icon(Icons.Rounded.Restore, contentDescription = null, tint = accent)
                        Spacer(modifier = Modifier.width(12.dp))
                        Column {
                            Text("Restore from JSON", color = AppColors.TextPrimary, style = MaterialTheme.typography.titleSmall)
                            Text("Replaces current data with backup file", color = AppColors.TextSecondary, style = MaterialTheme.typography.bodySmall)
                        }
                    }
                }
            },
            confirmButton = {},
            dismissButton = {
                TextButton(onClick = { showBackupDialog = false }) {
                    Text("Close", color = AppColors.TextSecondary)
                }
            },
        )
    }
}

@Composable
fun ThemeSettingsScreen(
    onBack: () -> Unit,
    viewModel: SettingsViewModel = hiltViewModel(),
) {
    val settings by viewModel.settings.collectAsStateWithLifecycle()
    val accent = LocalAccentColor.current

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(AppColors.Bg)
            .statusBarsPadding()
            .navigationBarsPadding(),
    ) {
        SettingsTopBar(title = "Theme", onBack = onBack)
        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            SettingsGroupCard {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text("Accent Color", style = MaterialTheme.typography.titleMedium, color = AppColors.TextPrimary)
                    Spacer(modifier = Modifier.height(14.dp))
                    val rows = HabitPalette.chunked(4)
                    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        rows.forEach { row ->
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(12.dp),
                            ) {
                                row.forEach { opt ->
                                    val selected = opt.argb == settings.accentColorArgb
                                    Box(
                                        modifier = Modifier
                                            .size(48.dp)
                                            .clip(CircleShape)
                                            .background(opt.color)
                                            .then(
                                                if (selected) Modifier.border(3.dp, Color.White, CircleShape)
                                                else Modifier,
                                            )
                                            .clickable { viewModel.setAccentColor(opt.argb) },
                                        contentAlignment = Alignment.Center,
                                    ) {
                                        if (selected) {
                                            Icon(Icons.Rounded.Check, contentDescription = opt.name, tint = Color.Black)
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }

            SettingsGroupCard {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text("Font Size", style = MaterialTheme.typography.titleMedium, color = AppColors.TextPrimary)
                    Spacer(modifier = Modifier.height(12.dp))
                    val sizes = listOf(0.9f to "Small", 1.0f to "Default", 1.15f to "Large")
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        sizes.forEach { (scale, label) ->
                            val selected = kotlin.math.abs(settings.fontScale - scale) < 0.02f
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .clip(RoundedCornerShape(50))
                                    .background(if (selected) accent else AppColors.SurfaceHigh)
                                    .clickable { viewModel.setFontScale(scale) }
                                    .padding(vertical = 10.dp),
                                contentAlignment = Alignment.Center,
                            ) {
                                Text(
                                    text = label,
                                    style = MaterialTheme.typography.labelLarge,
                                    color = if (selected) Color.Black else AppColors.TextPrimary,
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun LayoutSettingsScreen(
    onBack: () -> Unit,
    viewModel: SettingsViewModel = hiltViewModel(),
) {
    val settings by viewModel.settings.collectAsStateWithLifecycle()
    val accent = LocalAccentColor.current

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(AppColors.Bg)
            .statusBarsPadding()
            .navigationBarsPadding(),
    ) {
        SettingsTopBar(title = "Layout", onBack = onBack)
        Column(
            modifier = Modifier
                .weight(1f)
                .padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            SettingsGroupCard {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text("Default Home View", style = MaterialTheme.typography.titleMedium, color = AppColors.TextPrimary)
                    Spacer(modifier = Modifier.height(10.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        listOf(HomeLayoutMode.CARD to "Card View", HomeLayoutMode.LIST to "List View").forEach { (mode, label) ->
                            val selected = settings.defaultLayout == mode
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .clip(RoundedCornerShape(50))
                                    .background(if (selected) accent else AppColors.SurfaceHigh)
                                    .clickable { viewModel.setDefaultLayout(mode) }
                                    .padding(vertical = 10.dp),
                                contentAlignment = Alignment.Center,
                            ) {
                                Text(
                                    text = label,
                                    style = MaterialTheme.typography.labelLarge,
                                    color = if (selected) Color.Black else AppColors.TextPrimary,
                                )
                            }
                        }
                    }
                }
            }

            SettingsGroupCard {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text("Show Heatmaps on Cards", style = MaterialTheme.typography.titleSmall, color = AppColors.TextPrimary)
                        Text("Display 23-week history grid on Home cards", style = MaterialTheme.typography.bodySmall, color = AppColors.TextSecondary)
                    }
                    Switch(
                        checked = settings.showHeatmap,
                        onCheckedChange = viewModel::setShowHeatmap,
                        colors = SwitchDefaults.colors(checkedThumbColor = Color.Black, checkedTrackColor = accent),
                    )
                }
                SettingsDivider()
                WeekStartRow(
                    selected = settings.weekStartDay,
                    accent = accent,
                    onSelect = viewModel::setWeekStartDay,
                )
            }
        }
    }
}

@Composable
fun GeneralSettingsScreen(
    onBack: () -> Unit,
    viewModel: SettingsViewModel = hiltViewModel(),
) {
    val settings by viewModel.settings.collectAsStateWithLifecycle()
    val accent = LocalAccentColor.current
    val context = LocalContext.current
    val notifAllowed = ReminderScheduler.hasNotificationPermission(context)

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(AppColors.Bg)
            .statusBarsPadding()
            .navigationBarsPadding(),
    ) {
        SettingsTopBar(title = "General", onBack = onBack)
        Column(
            modifier = Modifier
                .weight(1f)
                .padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            SettingsGroupCard {
                WeekStartRow(
                    selected = settings.weekStartDay,
                    accent = accent,
                    onSelect = viewModel::setWeekStartDay,
                )
                SettingsDivider()
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text("Haptic Feedback", style = MaterialTheme.typography.titleSmall, color = AppColors.TextPrimary)
                        Text("Vibrate subtly when ticking a habit", style = MaterialTheme.typography.bodySmall, color = AppColors.TextSecondary)
                    }
                    Switch(
                        checked = settings.hapticsEnabled,
                        onCheckedChange = viewModel::setHapticsEnabled,
                        colors = SwitchDefaults.colors(checkedThumbColor = Color.Black, checkedTrackColor = accent),
                    )
                }
                SettingsDivider()
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text("24-Hour Time", style = MaterialTheme.typography.titleSmall, color = AppColors.TextPrimary)
                        Text("Format reminder times in 24-hour clock", style = MaterialTheme.typography.bodySmall, color = AppColors.TextSecondary)
                    }
                    Switch(
                        checked = settings.use24HourTime,
                        onCheckedChange = viewModel::setUse24HourTime,
                        colors = SwitchDefaults.colors(checkedThumbColor = Color.Black, checkedTrackColor = accent),
                    )
                }
                SettingsDivider()
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable {
                            val intent = Intent(Settings.ACTION_APP_NOTIFICATION_SETTINGS).apply {
                                putExtra(Settings.EXTRA_APP_PACKAGE, context.packageName)
                            }
                            context.startActivity(intent)
                        }
                        .padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text("Notifications Permission", style = MaterialTheme.typography.titleSmall, color = AppColors.TextPrimary)
                        Text(
                            if (notifAllowed) "Allowed — tap to manage in system settings"
                            else "Disabled — tap to enable in system settings",
                            style = MaterialTheme.typography.bodySmall,
                            color = AppColors.TextSecondary,
                        )
                    }
                    Icon(Icons.AutoMirrored.Rounded.KeyboardArrowRight, contentDescription = null, tint = AppColors.TextSecondary)
                }
            }
        }
    }
}

@Composable
fun WidgetsGuideScreen(onBack: () -> Unit) {
    val accent = LocalAccentColor.current
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(AppColors.Bg)
            .statusBarsPadding()
            .navigationBarsPadding(),
    ) {
        SettingsTopBar(title = "Widgets", onBack = onBack)
        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            SettingsGroupCard {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("How to add a widget", style = MaterialTheme.typography.titleMedium, color = AppColors.TextPrimary)
                    Text(
                        "1. Long-press an empty space on your phone's home screen.\n" +
                            "2. Tap Widgets and find TickStreak.\n" +
                            "3. Drag Small (2x1), Monthly Heatmap (3x3), or 4-Month Heatmap (4x2) onto your home screen.\n" +
                            "4. Choose which habit the widget tracks. You can tap the check circle directly on the widget!",
                        style = MaterialTheme.typography.bodyMedium,
                        color = AppColors.TextSecondary,
                    )
                }
            }

            // Preview cards of the 3 widget styles
            Text("Available Widgets", style = MaterialTheme.typography.titleSmall, color = AppColors.TextSecondary)

            // 1. Small 2x1 preview
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(22.dp))
                    .background(AppColors.Surface)
                    .padding(16.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text("Small (2x1)", style = MaterialTheme.typography.titleMedium, color = AppColors.TextPrimary)
                    Spacer(modifier = Modifier.height(4.dp))
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Rounded.Whatshot, contentDescription = null, tint = accent, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("1 DAY", style = MaterialTheme.typography.labelMedium, color = AppColors.TextSecondary)
                    }
                }
                Box(
                    modifier = Modifier
                        .size(40.dp)
                        .clip(CircleShape)
                        .background(accent),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(Icons.Rounded.Check, contentDescription = null, tint = Color.Black)
                }
            }

            // 2. Medium monthly heatmap preview
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(22.dp))
                    .background(AppColors.Surface)
                    .padding(16.dp),
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier
                                .size(30.dp)
                                .clip(CircleShape)
                                .background(accent),
                            contentAlignment = Alignment.Center,
                        ) {
                            Icon(Icons.Rounded.Check, contentDescription = null, tint = Color.Black, modifier = Modifier.size(18.dp))
                        }
                        Spacer(modifier = Modifier.width(10.dp))
                        Text("Monthly Heatmap (3x3)", style = MaterialTheme.typography.titleSmall, color = AppColors.TextPrimary)
                    }
                    Text("Streak", style = MaterialTheme.typography.labelMedium, color = accent)
                }
                Spacer(modifier = Modifier.height(10.dp))
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    listOf("S", "M", "T", "W", "T", "F", "S").forEach {
                        Text(it, style = MaterialTheme.typography.labelSmall, color = AppColors.TextSecondary)
                    }
                }
                Spacer(modifier = Modifier.height(6.dp))
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    repeat(4) { r ->
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            repeat(7) { c ->
                                val filled = (r + c) % 3 == 0
                                Box(
                                    modifier = Modifier
                                        .size(18.dp)
                                        .clip(RoundedCornerShape(4.dp))
                                        .background(if (filled) accent else accent.copy(alpha = 0.14f)),
                                )
                            }
                        }
                    }
                }
            }

            // 3. Wide 4-month heatmap preview
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(22.dp))
                    .background(AppColors.Surface)
                    .padding(16.dp),
            ) {
                Text("4-Month Heatmap (4x2)", style = MaterialTheme.typography.titleSmall, color = AppColors.TextPrimary)
                Spacer(modifier = Modifier.height(10.dp))
                Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
                    repeat(7) { r ->
                        Row(horizontalArrangement = Arrangement.spacedBy(3.dp)) {
                            repeat(18) { c ->
                                val filled = (r * 3 + c) % 4 == 0
                                Box(
                                    modifier = Modifier
                                        .size(10.dp)
                                        .clip(RoundedCornerShape(2.dp))
                                        .background(if (filled) accent else accent.copy(alpha = 0.14f)),
                                )
                            }
                        }
                    }
                }
            }
            Spacer(modifier = Modifier.height(16.dp))
        }
    }
}

@Composable
fun RearrangeHabitsScreen(
    onBack: () -> Unit,
    viewModel: SettingsViewModel = hiltViewModel(),
) {
    val habits by viewModel.activeHabits.collectAsStateWithLifecycle()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(AppColors.Bg)
            .statusBarsPadding()
            .navigationBarsPadding(),
    ) {
        SettingsTopBar(title = "Rearrange", onBack = onBack)
        if (habits.isEmpty()) {
            Box(modifier = Modifier.weight(1f).fillMaxWidth(), contentAlignment = Alignment.Center) {
                Text("No active habits to rearrange", color = AppColors.TextSecondary)
            }
        } else {
            LazyColumn(
                modifier = Modifier.weight(1f),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                itemsIndexed(habits, key = { _, h -> h.id }) { idx, habit ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(18.dp))
                            .background(AppColors.Surface)
                            .padding(horizontal = 14.dp, vertical = 12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Icon(
                            imageVector = HabitIconCatalog.resolve(habit.iconKey),
                            contentDescription = null,
                            tint = Color(habit.colorArgb),
                            modifier = Modifier.size(22.dp),
                        )
                        Spacer(modifier = Modifier.width(12.dp))
                        Text(
                            text = habit.title,
                            style = MaterialTheme.typography.titleSmall,
                            color = AppColors.TextPrimary,
                            modifier = Modifier.weight(1f),
                        )
                        IconButton(
                            onClick = { viewModel.moveHabit(habits, idx, idx - 1) },
                            enabled = idx > 0,
                        ) {
                            Icon(
                                Icons.Rounded.ArrowUpward,
                                contentDescription = "Move up",
                                tint = if (idx > 0) AppColors.TextPrimary else AppColors.Outline,
                            )
                        }
                        IconButton(
                            onClick = { viewModel.moveHabit(habits, idx, idx + 1) },
                            enabled = idx < habits.lastIndex,
                        ) {
                            Icon(
                                Icons.Rounded.ArrowDownward,
                                contentDescription = "Move down",
                                tint = if (idx < habits.lastIndex) AppColors.TextPrimary else AppColors.Outline,
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun CategoriesSettingsScreen(
    onBack: () -> Unit,
    viewModel: SettingsViewModel = hiltViewModel(),
) {
    val categories by viewModel.categories.collectAsStateWithLifecycle()
    val habits by viewModel.activeHabits.collectAsStateWithLifecycle()
    val accent = LocalAccentColor.current

    var showCreateDialog by remember { mutableStateOf(false) }
    var renameTarget by remember { mutableStateOf<Category?>(null) }
    var assignTarget by remember { mutableStateOf<Category?>(null) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(AppColors.Bg)
            .statusBarsPadding()
            .navigationBarsPadding(),
    ) {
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
            Text("Categories", style = MaterialTheme.typography.headlineMedium, color = AppColors.TextPrimary, modifier = Modifier.weight(1f))
            TopBarCircleButton(
                icon = Icons.Rounded.Add,
                contentDescription = "Add category",
                onClick = { showCreateDialog = true },
                tint = accent,
            )
        }

        if (categories.isEmpty()) {
            Box(modifier = Modifier.weight(1f).fillMaxWidth(), contentAlignment = Alignment.Center) {
                Text("No categories yet. Tap + to create one.", color = AppColors.TextSecondary)
            }
        } else {
            LazyColumn(
                modifier = Modifier.weight(1f),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                items(categories, key = { it.id }) { cat ->
                    val count = habits.count { it.categoryId == cat.id }
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(18.dp))
                            .background(AppColors.Surface)
                            .clickable { assignTarget = cat }
                            .padding(horizontal = 16.dp, vertical = 12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(cat.name, style = MaterialTheme.typography.titleSmall, color = AppColors.TextPrimary)
                            Text("$count habit(s) — tap to assign", style = MaterialTheme.typography.bodySmall, color = AppColors.TextSecondary)
                        }
                        IconButton(onClick = { renameTarget = cat }) {
                            Icon(Icons.Rounded.Edit, contentDescription = "Rename category", tint = AppColors.TextSecondary)
                        }
                        IconButton(onClick = { viewModel.deleteCategory(cat.id) }) {
                            Icon(Icons.Rounded.Delete, contentDescription = "Delete category", tint = AppColors.QuitRed)
                        }
                    }
                }
            }
        }
    }

    if (showCreateDialog) {
        CategoryNameDialog(
            title = "New Category",
            initialName = "",
            accent = accent,
            onConfirm = viewModel::createCategory,
            onDismiss = { showCreateDialog = false },
        )
    }

    renameTarget?.let { cat ->
        CategoryNameDialog(
            title = "Rename Category",
            initialName = cat.name,
            accent = accent,
            onConfirm = { newName -> viewModel.renameCategory(cat, newName) },
            onDismiss = { renameTarget = null },
        )
    }

    assignTarget?.let { cat ->
        AlertDialog(
            onDismissRequest = { assignTarget = null },
            containerColor = AppColors.Surface,
            title = { Text("Assign to ${cat.name}", color = AppColors.TextPrimary) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    if (habits.isEmpty()) {
                        Text("No active habits yet", color = AppColors.TextSecondary)
                    } else {
                        habits.forEach { h ->
                            val inCat = h.categoryId == cat.id
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(AppColors.SurfaceHigh)
                                    .clickable {
                                        viewModel.assignHabitCategory(h.id, if (inCat) null else cat.id)
                                    }
                                    .padding(horizontal = 12.dp, vertical = 10.dp),
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Text(h.title, color = AppColors.TextPrimary, modifier = Modifier.weight(1f))
                                if (inCat) {
                                    Icon(Icons.Rounded.Check, contentDescription = "Assigned", tint = accent)
                                }
                            }
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { assignTarget = null }) {
                    Text("Done", color = accent)
                }
            },
        )
    }
}

@Composable
fun ArchiveSettingsScreen(
    onBack: () -> Unit,
    viewModel: SettingsViewModel = hiltViewModel(),
) {
    val archived by viewModel.archivedHabits.collectAsStateWithLifecycle()
    val accent = LocalAccentColor.current

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(AppColors.Bg)
            .statusBarsPadding()
            .navigationBarsPadding(),
    ) {
        SettingsTopBar(title = "Archive", onBack = onBack)
        if (archived.isEmpty()) {
            Box(modifier = Modifier.weight(1f).fillMaxWidth(), contentAlignment = Alignment.Center) {
                Text("No archived habits", color = AppColors.TextSecondary)
            }
        } else {
            LazyColumn(
                modifier = Modifier.weight(1f),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                items(archived, key = { it.id }) { habit ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(18.dp))
                            .background(AppColors.Surface)
                            .padding(horizontal = 14.dp, vertical = 12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Icon(
                            imageVector = HabitIconCatalog.resolve(habit.iconKey),
                            contentDescription = null,
                            tint = Color(habit.colorArgb),
                            modifier = Modifier.size(22.dp),
                        )
                        Spacer(modifier = Modifier.width(12.dp))
                        Text(
                            text = habit.title,
                            style = MaterialTheme.typography.titleSmall,
                            color = AppColors.TextPrimary,
                            modifier = Modifier.weight(1f),
                        )
                        IconButton(onClick = { viewModel.restoreHabit(habit.id) }) {
                            Icon(Icons.Rounded.Restore, contentDescription = "Restore habit", tint = accent)
                        }
                        IconButton(onClick = { viewModel.deleteHabitPermanently(habit.id) }) {
                            Icon(Icons.Rounded.Delete, contentDescription = "Delete permanently", tint = AppColors.QuitRed)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun CategoryNameDialog(
    title: String,
    initialName: String,
    accent: Color,
    onConfirm: (String) -> Unit,
    onDismiss: () -> Unit,
) {
    var text by remember { mutableStateOf(initialName) }
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = AppColors.Surface,
        title = { Text(title, color = AppColors.TextPrimary) },
        text = {
            OutlinedTextField(
                value = text,
                onValueChange = { text = it },
                placeholder = { Text("Category name") },
                singleLine = true,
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
            TextButton(
                enabled = text.trim().isNotEmpty(),
                onClick = {
                    onConfirm(text.trim())
                    onDismiss()
                },
            ) {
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
private fun WeekStartRow(
    selected: DayOfWeek,
    accent: Color,
    onSelect: (DayOfWeek) -> Unit,
) {
    Column(modifier = Modifier.padding(16.dp)) {
        Text("Week Starts On", style = MaterialTheme.typography.titleSmall, color = AppColors.TextPrimary)
        Spacer(modifier = Modifier.height(10.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            listOf(DayOfWeek.MONDAY to "Monday", DayOfWeek.SUNDAY to "Sunday").forEach { (day, label) ->
                val isSelected = selected == day
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(50))
                        .background(if (isSelected) accent else AppColors.SurfaceHigh)
                        .clickable { onSelect(day) }
                        .padding(vertical = 10.dp),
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
}

@Composable
private fun SettingsTopBar(title: String, onBack: () -> Unit) {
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
            text = title,
            style = MaterialTheme.typography.headlineMedium,
            color = AppColors.TextPrimary,
        )
    }
}

@Composable
private fun SettingsGroupCard(content: @Composable () -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(24.dp))
            .background(AppColors.Surface),
    ) {
        content()
    }
}

@Composable
private fun SettingsRow(
    icon: ImageVector,
    label: String,
    onClick: () -> Unit,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 16.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = AppColors.TextPrimary,
            modifier = Modifier.size(22.dp),
        )
        Spacer(modifier = Modifier.width(14.dp))
        Text(
            text = label,
            style = MaterialTheme.typography.bodyLarge,
            fontWeight = FontWeight.Medium,
            color = AppColors.TextPrimary,
            modifier = Modifier.weight(1f),
        )
        Icon(
            imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
            contentDescription = null,
            tint = AppColors.TextSecondary,
        )
    }
}

@Composable
private fun SettingsDivider() {
    HorizontalDivider(
        color = AppColors.Outline,
        thickness = 0.75.dp,
        modifier = Modifier.padding(horizontal = 16.dp),
    )
}
