package com.example.tickstreak.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Checklist
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.PostAdd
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.tickstreak.domain.logic.HabitCalculator
import com.example.tickstreak.domain.logic.StreakResult
import com.example.tickstreak.domain.model.ChecklistItem
import com.example.tickstreak.domain.model.Completion
import com.example.tickstreak.domain.model.Habit
import com.example.tickstreak.domain.model.HabitType
import com.example.tickstreak.domain.model.TrackingType
import com.example.tickstreak.ui.theme.AppColors
import java.time.LocalDate

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun HabitCard(
    habit: Habit,
    streak: StreakResult,
    completionsByDate: Map<Long, Completion>,
    checklistItems: List<ChecklistItem>,
    selectedDate: LocalDate,
    today: LocalDate,
    showHeatmap: Boolean,
    hapticsEnabled: Boolean,
    onCardClick: () -> Unit,
    onPrimaryAction: () -> Unit,
    onPrimaryLongPress: () -> Unit,
    onAddNoteClick: () -> Unit,
    onEditClick: () -> Unit,
    onArchiveClick: () -> Unit,
    onDeleteClick: () -> Unit,
    onMoveClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val habitColor = Color(habit.colorArgb)
    val selectedEpoch = selectedDate.toEpochDay()
    val completion = completionsByDate[selectedEpoch]
    val haptics = LocalHapticFeedback.current
    var showMenu by remember { mutableStateOf(false) }

    val subtitle = remember(habit, streak, completion) {
        HabitCalculator.formatHabitCardSubtitle(habit, streak, completion)
    }

    Box(modifier = modifier.fillMaxWidth()) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(24.dp))
                .background(AppColors.Surface)
                .combinedClickable(
                    onClick = onCardClick,
                    onLongClick = { showMenu = true },
                )
                .padding(16.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Box(
                    modifier = Modifier
                        .size(44.dp)
                        .clip(CircleShape)
                        .background(AppColors.SurfaceHigh),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        imageVector = HabitIconCatalog.resolve(habit.iconKey),
                        contentDescription = habit.title,
                        tint = habitColor,
                        modifier = Modifier.size(24.dp),
                    )
                }

                Spacer(modifier = Modifier.width(12.dp))

                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = habit.title,
                        style = MaterialTheme.typography.titleMedium,
                        color = AppColors.TextPrimary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                    Text(
                        text = subtitle,
                        style = MaterialTheme.typography.bodyMedium,
                        color = AppColors.TextSecondary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }

                Spacer(modifier = Modifier.width(8.dp))

                if (habit.notesEnabled) {
                    Box(
                        modifier = Modifier
                            .size(38.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(habitColor.copy(alpha = 0.16f))
                            .clickable(onClick = onAddNoteClick),
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.PostAdd,
                            contentDescription = "Add note for ${habit.title}",
                            tint = habitColor,
                            modifier = Modifier.size(20.dp),
                        )
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                }

                HabitActionButton(
                    habit = habit,
                    completion = completion,
                    checklistItems = checklistItems,
                    habitColor = habitColor,
                    onClick = {
                        if (hapticsEnabled) {
                            haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                        }
                        onPrimaryAction()
                    },
                    onLongPress = onPrimaryLongPress,
                )
            }

            if (showHeatmap) {
                Spacer(modifier = Modifier.height(14.dp))
                HabitHeatmap(
                    habit = habit,
                    completionsByDate = completionsByDate,
                    today = today,
                )
            }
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
                    onEditClick()
                },
            )
            DropdownMenuItem(
                text = { Text("Move", color = AppColors.TextPrimary) },
                onClick = {
                    showMenu = false
                    onMoveClick()
                },
            )
            DropdownMenuItem(
                text = { Text("Archive", color = AppColors.TextPrimary) },
                onClick = {
                    showMenu = false
                    onArchiveClick()
                },
            )
            DropdownMenuItem(
                text = { Text("Delete", color = AppColors.QuitRed) },
                onClick = {
                    showMenu = false
                    onDeleteClick()
                },
            )
        }
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun HabitActionButton(
    habit: Habit,
    completion: Completion?,
    checklistItems: List<ChecklistItem>,
    habitColor: Color,
    onClick: () -> Unit,
    onLongPress: () -> Unit,
    modifier: Modifier = Modifier,
) {
    if (habit.type == HabitType.QUIT) {
        val slipped = HabitCalculator.isQuitSlipped(habit, completion)
        val bgColor by animateColorAsState(
            targetValue = if (slipped) AppColors.QuitRed else AppColors.QuitRed.copy(alpha = 0.16f),
            label = "quitBg",
        )
        Box(
            modifier = modifier
                .size(40.dp)
                .clip(CircleShape)
                .background(bgColor)
                .clickable(onClick = onClick),
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                imageVector = Icons.Rounded.Close,
                contentDescription = if (slipped) "Undo slip" else "Log slip",
                tint = if (slipped) Color.White else AppColors.QuitRed,
                modifier = Modifier.size(20.dp),
            )
        }
        return
    }

    when (habit.trackingType) {
        TrackingType.TICK -> {
            val done = completion?.done == true
            val bgColor by animateColorAsState(
                targetValue = if (done) habitColor else habitColor.copy(alpha = 0.16f),
                label = "tickBg",
            )
            Box(
                modifier = modifier
                    .size(40.dp)
                    .clip(CircleShape)
                    .background(bgColor)
                    .clickable(onClick = onClick),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = Icons.Rounded.Check,
                    contentDescription = if (done) "Completed" else "Mark done",
                    tint = if (done) Color.Black else habitColor,
                    modifier = Modifier.size(20.dp),
                )
            }
        }

        TrackingType.COUNT -> {
            val done = completion?.done == true
            val progress = if (habit.targetValue > 0.0) {
                ((completion?.value ?: 0.0) / habit.targetValue).toFloat().coerceIn(0f, 1f)
            } else {
                0f
            }
            val animatedProgress by animateFloatAsState(
                targetValue = progress,
                animationSpec = tween(250),
                label = "countRing",
            )
            Box(
                modifier = modifier
                    .size(40.dp)
                    .clip(CircleShape)
                    .background(if (done) habitColor else habitColor.copy(alpha = 0.12f))
                    .combinedClickable(
                        onClick = onClick,
                        onLongClick = onLongPress,
                    ),
                contentAlignment = Alignment.Center,
            ) {
                if (!done) {
                    Canvas(modifier = Modifier.size(40.dp)) {
                        val sw = 3.dp.toPx()
                        drawArc(
                            color = habitColor.copy(alpha = 0.25f),
                            startAngle = 0f,
                            sweepAngle = 360f,
                            useCenter = false,
                            style = Stroke(width = sw),
                        )
                        if (animatedProgress > 0f) {
                            drawArc(
                                color = habitColor,
                                startAngle = -90f,
                                sweepAngle = 360f * animatedProgress,
                                useCenter = false,
                                style = Stroke(width = sw, cap = StrokeCap.Round),
                            )
                        }
                    }
                }
                Icon(
                    imageVector = if (done) Icons.Rounded.Check else Icons.Rounded.Add,
                    contentDescription = if (done) "Target reached" else "Add step",
                    tint = if (done) Color.Black else habitColor,
                    modifier = Modifier.size(20.dp),
                )
            }
        }

        TrackingType.CHECKLIST -> {
            val done = completion?.done == true
            val total = checklistItems.size
            val doneCount = if (total == 0) 0 else {
                val ids = completion?.checklistDoneIds.orEmpty()
                checklistItems.count { it.id in ids }
            }
            val progress = if (total == 0) 0f else doneCount.toFloat() / total.toFloat()
            val animatedProgress by animateFloatAsState(
                targetValue = progress,
                animationSpec = tween(250),
                label = "checklistRing",
            )
            Box(
                modifier = modifier
                    .size(40.dp)
                    .clip(CircleShape)
                    .background(if (done) habitColor else habitColor.copy(alpha = 0.12f))
                    .clickable(onClick = onClick),
                contentAlignment = Alignment.Center,
            ) {
                if (!done) {
                    Canvas(modifier = Modifier.size(40.dp)) {
                        val sw = 3.dp.toPx()
                        drawArc(
                            color = habitColor.copy(alpha = 0.25f),
                            startAngle = 0f,
                            sweepAngle = 360f,
                            useCenter = false,
                            style = Stroke(width = sw),
                        )
                        if (animatedProgress > 0f) {
                            drawArc(
                                color = habitColor,
                                startAngle = -90f,
                                sweepAngle = 360f * animatedProgress,
                                useCenter = false,
                                style = Stroke(width = sw, cap = StrokeCap.Round),
                            )
                        }
                    }
                }
                Icon(
                    imageVector = if (done) Icons.Rounded.Check else Icons.Rounded.Checklist,
                    contentDescription = "Open checklist",
                    tint = if (done) Color.Black else habitColor,
                    modifier = Modifier.size(20.dp),
                )
            }
        }
    }
}
