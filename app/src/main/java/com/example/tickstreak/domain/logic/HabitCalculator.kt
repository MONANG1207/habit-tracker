package com.example.tickstreak.domain.logic

import com.example.tickstreak.domain.model.Completion
import com.example.tickstreak.domain.model.FrequencyType
import com.example.tickstreak.domain.model.Habit
import com.example.tickstreak.domain.model.HabitType
import com.example.tickstreak.domain.model.PeriodUnit
import com.example.tickstreak.domain.model.TrackingType
import java.time.DayOfWeek
import java.time.LocalDate
import java.time.temporal.TemporalAdjusters
import kotlin.math.max
import kotlin.math.min
import kotlin.math.pow
import kotlin.math.roundToInt
import kotlin.math.sqrt

data class StreakResult(
    val current: Int,
    val best: Int,
    val unit: StreakUnit,
    val milestoneDates: Map<Int, Long>,
)

enum class StreakUnit {
    DAYS,
    WEEKS,
    MONTHS,
    PERIODS,
}

data class HabitStatsSummary(
    val currentStreak: Int,
    val bestStreak: Int,
    val streakUnit: StreakUnit,
    val efficiencyPercent: Int,
    val score: Double,
    val totalCompletions: Int,
)

object HabitCalculator {
    val MILESTONES = listOf(3, 7, 14, 21, 30, 50, 100, 200, 365)

    fun isWithinActiveDates(habit: Habit, dateEpoch: Long): Boolean {
        if (dateEpoch < habit.startDate) return false
        val end = habit.endDate
        if (end != null && dateEpoch > end) return false
        return true
    }

    fun matchesCalendarSchedule(habit: Habit, dateEpoch: Long): Boolean {
        if (!isWithinActiveDates(habit, dateEpoch)) return false
        return when (habit.frequencyType) {
            FrequencyType.DAILY, FrequencyType.PERIOD -> true
            FrequencyType.WEEKDAYS -> {
                val dow = LocalDate.ofEpochDay(dateEpoch).dayOfWeek.value
                dow in habit.frequencyConfig.weekdays
            }
            FrequencyType.MONTH_DAYS -> {
                val date = LocalDate.ofEpochDay(dateEpoch)
                val dom = date.dayOfMonth
                val lastDom = date.lengthOfMonth()
                dom in habit.frequencyConfig.monthDays ||
                    (dom == lastDom && habit.frequencyConfig.monthDays.any { it > lastDom })
            }
        }
    }

    fun periodBoundsFor(
        habit: Habit,
        dateEpoch: Long,
        weekStartDay: DayOfWeek = DayOfWeek.MONDAY,
    ): Pair<Long, Long> {
        val date = LocalDate.ofEpochDay(dateEpoch)
        val (rawStart, rawEnd) = when (habit.frequencyConfig.periodUnit) {
            PeriodUnit.WEEK -> {
                val start = date.with(TemporalAdjusters.previousOrSame(weekStartDay))
                start.toEpochDay() to start.plusDays(6).toEpochDay()
            }
            PeriodUnit.MONTH -> {
                val start = date.withDayOfMonth(1)
                val end = date.withDayOfMonth(date.lengthOfMonth())
                start.toEpochDay() to end.toEpochDay()
            }
            PeriodUnit.CUSTOM_DAYS -> {
                val len = habit.frequencyConfig.periodDaysLength.coerceAtLeast(1).toLong()
                val offset = (dateEpoch - habit.startDate).coerceAtLeast(0L)
                val idx = offset / len
                val start = habit.startDate + idx * len
                start to (start + len - 1L)
            }
        }
        val clampedStart = max(rawStart, habit.startDate)
        val clampedEnd = habit.endDate?.let { min(rawEnd, it) } ?: rawEnd
        return clampedStart to clampedEnd
    }

    fun isDueOn(
        habit: Habit,
        dateEpoch: Long,
        completionsByDate: Map<Long, Completion>,
        weekStartDay: DayOfWeek = DayOfWeek.MONDAY,
    ): Boolean {
        if (!isWithinActiveDates(habit, dateEpoch)) return false
        if (habit.frequencyType != FrequencyType.PERIOD) {
            return matchesCalendarSchedule(habit, dateEpoch)
        }
        val (pStart, pEnd) = periodBoundsFor(habit, dateEpoch, weekStartDay)
        val target = habit.frequencyConfig.periodTarget.coerceAtLeast(1)
        val isDoneToday = isDayCompleted(habit, dateEpoch, completionsByDate[dateEpoch], todayEpoch = Long.MAX_VALUE)
        return if (isDoneToday) {
            var doneBefore = 0
            for (d in pStart until dateEpoch) {
                if (isDayCompleted(habit, d, completionsByDate[d], todayEpoch = Long.MAX_VALUE)) {
                    doneBefore++
                }
            }
            doneBefore < target
        } else {
            var otherDone = 0
            for (d in pStart..pEnd) {
                if (d != dateEpoch && isDayCompleted(habit, d, completionsByDate[d], todayEpoch = Long.MAX_VALUE)) {
                    otherDone++
                }
            }
            otherDone < target
        }
    }

    fun isDayCompleted(
        habit: Habit,
        dateEpoch: Long,
        completion: Completion?,
        todayEpoch: Long,
    ): Boolean {
        if (!isWithinActiveDates(habit, dateEpoch)) return false
        return when (habit.type) {
            HabitType.BUILD -> completion?.done == true
            HabitType.QUIT -> {
                if (completion != null && !completion.done) return false
                dateEpoch < todayEpoch
            }
        }
    }

    fun isQuitSlipped(habit: Habit, completion: Completion?): Boolean {
        return habit.type == HabitType.QUIT && completion != null && !completion.done
    }

    fun calculateStreaks(
        habit: Habit,
        completionsByDate: Map<Long, Completion>,
        todayEpoch: Long,
        weekStartDay: DayOfWeek = DayOfWeek.MONDAY,
    ): StreakResult {
        if (todayEpoch < habit.startDate) {
            return StreakResult(0, 0, streakUnitFor(habit), emptyMap())
        }
        val endEpoch = habit.endDate?.let { min(it, todayEpoch) } ?: todayEpoch

        if (habit.type == HabitType.BUILD && habit.frequencyType == FrequencyType.PERIOD) {
            return calculatePeriodStreaks(habit, completionsByDate, endEpoch, weekStartDay)
        }

        var run = 0
        var best = 0
        val milestoneDates = LinkedHashMap<Int, Long>()

        for (d in habit.startDate..endEpoch) {
            if (habit.type == HabitType.QUIT) {
                if (matchesCalendarSchedule(habit, d)) {
                    val slipped = isQuitSlipped(habit, completionsByDate[d])
                    if (slipped) {
                        run = 0
                    } else if (d < todayEpoch) {
                        run++
                        best = max(best, run)
                        if (run in MILESTONES && run !in milestoneDates) {
                            milestoneDates[run] = d
                        }
                    }
                }
            } else {
                if (matchesCalendarSchedule(habit, d)) {
                    if (completionsByDate[d]?.done == true) {
                        run++
                        best = max(best, run)
                        if (run in MILESTONES && run !in milestoneDates) {
                            milestoneDates[run] = d
                        }
                    } else if (d < todayEpoch) {
                        run = 0
                    }
                }
            }
        }

        return StreakResult(
            current = run,
            best = best,
            unit = StreakUnit.DAYS,
            milestoneDates = milestoneDates,
        )
    }

    private fun calculatePeriodStreaks(
        habit: Habit,
        completionsByDate: Map<Long, Completion>,
        endEpoch: Long,
        weekStartDay: DayOfWeek,
    ): StreakResult {
        val target = habit.frequencyConfig.periodTarget.coerceAtLeast(1)
        val unit = when (habit.frequencyConfig.periodUnit) {
            PeriodUnit.WEEK -> StreakUnit.WEEKS
            PeriodUnit.MONTH -> StreakUnit.MONTHS
            PeriodUnit.CUSTOM_DAYS -> StreakUnit.PERIODS
        }

        val periods = mutableListOf<Pair<Long, Long>>()
        var cursor = habit.startDate
        while (cursor <= endEpoch) {
            val (pStart, pEnd) = periodBoundsFor(habit, cursor, weekStartDay)
            periods.add(pStart to min(pEnd, endEpoch))
            cursor = pEnd + 1L
        }

        var run = 0
        var best = 0
        val milestoneDates = LinkedHashMap<Int, Long>()

        for ((index, period) in periods.withIndex()) {
            val (pStart, pEnd) = period
            var count = 0
            var milestoneAchievedDay: Long? = null
            for (d in pStart..pEnd) {
                if (completionsByDate[d]?.done == true) {
                    count++
                    if (count == target && milestoneAchievedDay == null) {
                        milestoneAchievedDay = d
                    }
                }
            }
            val met = count >= target
            val isCurrentOngoingPeriod = index == periods.lastIndex
            if (met) {
                run++
                best = max(best, run)
                if (run in MILESTONES && run !in milestoneDates && milestoneAchievedDay != null) {
                    milestoneDates[run] = milestoneAchievedDay
                }
            } else if (!isCurrentOngoingPeriod) {
                run = 0
            }
        }

        return StreakResult(
            current = run,
            best = best,
            unit = unit,
            milestoneDates = milestoneDates,
        )
    }

    private fun streakUnitFor(habit: Habit): StreakUnit {
        if (habit.type == HabitType.BUILD && habit.frequencyType == FrequencyType.PERIOD) {
            return when (habit.frequencyConfig.periodUnit) {
                PeriodUnit.WEEK -> StreakUnit.WEEKS
                PeriodUnit.MONTH -> StreakUnit.MONTHS
                PeriodUnit.CUSTOM_DAYS -> StreakUnit.PERIODS
            }
        }
        return StreakUnit.DAYS
    }

    fun calculateEfficiencyPercent(
        habit: Habit,
        completionsByDate: Map<Long, Completion>,
        todayEpoch: Long,
        weekStartDay: DayOfWeek = DayOfWeek.MONDAY,
    ): Int {
        if (todayEpoch < habit.startDate) return 0
        val endEpoch = habit.endDate?.let { min(it, todayEpoch) } ?: todayEpoch
        var dueDays = 0
        var doneDays = 0

        for (d in habit.startDate..endEpoch) {
            if (habit.type == HabitType.QUIT) {
                if (!matchesCalendarSchedule(habit, d)) continue
                val slipped = isQuitSlipped(habit, completionsByDate[d])
                if (d < todayEpoch || slipped) {
                    dueDays++
                    if (!slipped) doneDays++
                }
            } else {
                if (!isDueOn(habit, d, completionsByDate, weekStartDay)) continue
                dueDays++
                if (completionsByDate[d]?.done == true) {
                    doneDays++
                }
            }
        }
        if (dueDays == 0) return 0
        return ((doneDays.toDouble() / dueDays.toDouble()) * 100.0).roundToInt().coerceIn(0, 100)
    }

    fun expectedFrequencyPerDay(habit: Habit): Double {
        return when (habit.frequencyType) {
            FrequencyType.DAILY -> 1.0
            FrequencyType.WEEKDAYS -> habit.frequencyConfig.weekdays.size.coerceAtLeast(1) / 7.0
            FrequencyType.MONTH_DAYS -> habit.frequencyConfig.monthDays.size.coerceAtLeast(1) / 30.4375
            FrequencyType.PERIOD -> {
                val target = habit.frequencyConfig.periodTarget.coerceAtLeast(1).toDouble()
                when (habit.frequencyConfig.periodUnit) {
                    PeriodUnit.WEEK -> (target / 7.0).coerceAtMost(1.0)
                    PeriodUnit.MONTH -> (target / 30.4375).coerceAtMost(1.0)
                    PeriodUnit.CUSTOM_DAYS -> (target / habit.frequencyConfig.periodDaysLength.coerceAtLeast(1)).coerceAtMost(1.0)
                }
            }
        }
    }

    /**
     * Exponentially weighted moving average score in [0.0, 100.0].
     */
    fun calculateHabitScore(
        habit: Habit,
        completionsByDate: Map<Long, Completion>,
        todayEpoch: Long,
        weekStartDay: DayOfWeek = DayOfWeek.MONDAY,
    ): Double {
        if (todayEpoch < habit.startDate) return 0.0
        val endEpoch = habit.endDate?.let { min(it, todayEpoch) } ?: todayEpoch
        val freqPerDay = expectedFrequencyPerDay(habit)
        val multiplier = 0.5.pow(sqrt(freqPerDay) / 13.0)
        var score = 0.0

        for (d in habit.startDate..endEpoch) {
            if (habit.type == HabitType.QUIT) {
                if (!matchesCalendarSchedule(habit, d)) continue
                val slipped = isQuitSlipped(habit, completionsByDate[d])
                if (d < todayEpoch || slipped) {
                    val sample = if (slipped) 0.0 else 1.0
                    score = score * multiplier + sample * (1.0 - multiplier)
                }
            } else {
                val done = completionsByDate[d]?.done == true
                if (!isDueOn(habit, d, completionsByDate, weekStartDay)) continue
                if (d < todayEpoch || done) {
                    val sample = if (done) 1.0 else 0.0
                    score = score * multiplier + sample * (1.0 - multiplier)
                }
            }
        }
        return (score * 100.0).coerceIn(0.0, 100.0)
    }

    fun calculateTotalCompletions(
        habit: Habit,
        completionsByDate: Map<Long, Completion>,
        todayEpoch: Long,
    ): Int {
        if (todayEpoch < habit.startDate) return 0
        val endEpoch = habit.endDate?.let { min(it, todayEpoch) } ?: todayEpoch
        return if (habit.type == HabitType.BUILD) {
            (habit.startDate..endEpoch).count { completionsByDate[it]?.done == true }
        } else {
            (habit.startDate until endEpoch).count { d ->
                matchesCalendarSchedule(habit, d) && !isQuitSlipped(habit, completionsByDate[d])
            }
        }
    }

    fun summarizeHabit(
        habit: Habit,
        completionsByDate: Map<Long, Completion>,
        todayEpoch: Long,
        weekStartDay: DayOfWeek = DayOfWeek.MONDAY,
    ): HabitStatsSummary {
        val streak = calculateStreaks(habit, completionsByDate, todayEpoch, weekStartDay)
        return HabitStatsSummary(
            currentStreak = streak.current,
            bestStreak = streak.best,
            streakUnit = streak.unit,
            efficiencyPercent = calculateEfficiencyPercent(habit, completionsByDate, todayEpoch, weekStartDay),
            score = calculateHabitScore(habit, completionsByDate, todayEpoch, weekStartDay),
            totalCompletions = calculateTotalCompletions(habit, completionsByDate, todayEpoch),
        )
    }

    fun dayCompletionRatio(
        habits: List<Habit>,
        completionsByHabit: Map<Long, Map<Long, Completion>>,
        dateEpoch: Long,
        todayEpoch: Long,
        weekStartDay: DayOfWeek = DayOfWeek.MONDAY,
    ): Float {
        var dueCount = 0
        var doneCount = 0
        for (habit in habits) {
            if (habit.archived) continue
            val map = completionsByHabit[habit.id].orEmpty()
            if (!isDueOn(habit, dateEpoch, map, weekStartDay)) continue
            dueCount++
            if (habit.type == HabitType.BUILD) {
                if (map[dateEpoch]?.done == true) doneCount++
            } else {
                val slipped = isQuitSlipped(habit, map[dateEpoch])
                if (dateEpoch < todayEpoch && !slipped) doneCount++
            }
        }
        if (dueCount == 0) return 0f
        return (doneCount.toFloat() / dueCount.toFloat()).coerceIn(0f, 1f)
    }

    fun formatStreakLength(count: Int, unit: StreakUnit): String {
        return when (unit) {
            StreakUnit.DAYS -> when {
                count <= 0 -> "0 days"
                count == 1 -> "1 day"
                count < 7 -> "$count days"
                else -> {
                    val weeks = count / 7
                    if (weeks == 1) "1 week" else "$weeks weeks"
                }
            }
            StreakUnit.WEEKS -> if (count == 1) "1 week" else "$count weeks"
            StreakUnit.MONTHS -> if (count == 1) "1 month" else "$count months"
            StreakUnit.PERIODS -> if (count == 1) "1 period" else "$count periods"
        }
    }

    fun formatHabitCardSubtitle(
        habit: Habit,
        streak: StreakResult,
        completionOnSelectedDate: Completion?,
    ): String {
        if (habit.trackingType == TrackingType.COUNT && habit.type == HabitType.BUILD) {
            val currentVal = completionOnSelectedDate?.value ?: 0.0
            val curStr = formatNumber(currentVal)
            val targetStr = formatNumber(habit.targetValue)
            val unitSuffix = if (habit.unit.isNotBlank()) " ${habit.unit}" else ""
            return "$curStr/$targetStr$unitSuffix"
        }
        return "Streak: ${formatStreakLength(streak.current, streak.unit)}"
    }

    fun formatNumber(value: Double): String {
        return if (value % 1.0 == 0.0) {
            value.toLong().toString()
        } else {
            String.format("%.1f", value)
        }
    }
}
