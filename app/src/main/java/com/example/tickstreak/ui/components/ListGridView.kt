package com.example.tickstreak.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.tickstreak.domain.logic.HabitCalculator
import com.example.tickstreak.domain.model.Completion
import com.example.tickstreak.domain.model.Habit
import com.example.tickstreak.domain.model.HabitType
import com.example.tickstreak.ui.theme.AppColors
import com.example.tickstreak.ui.theme.LocalAccentColor
import java.time.LocalDate

/**
 * List View Grid: left column of habit pills with yellow "Habits" header pill,
 * right side horizontally scrollable columns starting with the most recent days.
 */
@Composable
fun ListGridView(
    habits: List<Habit>,
    completionsByHabit: Map<Long, Map<Long, Completion>>,
    today: LocalDate,
    selectedDate: LocalDate,
    dayRatioProvider: (Long) -> Float,
    hapticsEnabled: Boolean,
    onSelectDate: (LocalDate) -> Unit,
    onHabitClick: (Long) -> Unit,
    onCellClick: (Habit, Long) -> Unit,
    modifier: Modifier = Modifier,
) {
    val accent = LocalAccentColor.current
    val haptics = LocalHapticFeedback.current
    // Show 30 days horizontally scrollable, newest 5 visible on right/start
    val days = (0 until 30).map { today.minusDays(it.toLong()) }
    val scrollState = rememberScrollState()

    Column(modifier = modifier.fillMaxSize()) {
        // Header row
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Box(
                modifier = Modifier
                    .width(134.dp)
                    .height(42.dp)
                    .clip(RoundedCornerShape(50))
                    .background(accent),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    text = "Habits",
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    color = Color.Black,
                )
            }

            Spacer(modifier = Modifier.width(10.dp))

            Row(
                modifier = Modifier
                    .weight(1f)
                    .horizontalScroll(scrollState),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                days.forEach { date ->
                    WeekStripDayItem(
                        date = date,
                        isToday = date == today,
                        isSelected = date == selectedDate,
                        ratio = dayRatioProvider(date.toEpochDay()),
                        accent = accent,
                        onClick = { onSelectDate(date) },
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(6.dp))

        LazyColumn(
            modifier = Modifier.weight(1f),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, bottom = 96.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            items(habits, key = { it.id }) { habit ->
                val habitColor = Color(habit.colorArgb)
                val map = completionsByHabit[habit.id].orEmpty()

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Row(
                        modifier = Modifier
                            .width(134.dp)
                            .height(44.dp)
                            .clip(RoundedCornerShape(14.dp))
                            .background(AppColors.Surface)
                            .clickable { onHabitClick(habit.id) }
                            .padding(horizontal = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Icon(
                            imageVector = HabitIconCatalog.resolve(habit.iconKey),
                            contentDescription = null,
                            tint = habitColor,
                            modifier = Modifier.size(18.dp),
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = habit.title,
                            style = MaterialTheme.typography.bodyMedium,
                            fontWeight = FontWeight.Medium,
                            color = AppColors.TextPrimary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }

                    Spacer(modifier = Modifier.width(10.dp))

                    Row(
                        modifier = Modifier
                            .weight(1f)
                            .horizontalScroll(scrollState),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        days.forEach { date ->
                            val epoch = date.toEpochDay()
                            val comp = map[epoch]
                            val beforeStart = epoch < habit.startDate
                            val slipped = HabitCalculator.isQuitSlipped(habit, comp)
                            val done = if (habit.type == HabitType.QUIT) {
                                !beforeStart && !slipped && epoch < today.toEpochDay()
                            } else {
                                comp?.done == true
                            }

                            val cellBg = when {
                                beforeStart -> AppColors.Surface.copy(alpha = 0.5f)
                                slipped -> AppColors.QuitRed
                                done -> habitColor
                                else -> habitColor.copy(alpha = 0.14f)
                            }

                            Box(
                                modifier = Modifier
                                    .size(44.dp)
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(cellBg)
                                    .clickable(enabled = !beforeStart) {
                                        if (hapticsEnabled) {
                                            haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                                        }
                                        onCellClick(habit, epoch)
                                    },
                                contentAlignment = Alignment.Center,
                            ) {
                                if (slipped) {
                                    Icon(
                                        imageVector = Icons.Rounded.Close,
                                        contentDescription = "Slipped",
                                        tint = Color.White,
                                        modifier = Modifier.size(18.dp),
                                    )
                                } else if (done) {
                                    Icon(
                                        imageVector = Icons.Rounded.Check,
                                        contentDescription = "Done",
                                        tint = Color.Black,
                                        modifier = Modifier.size(18.dp),
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
