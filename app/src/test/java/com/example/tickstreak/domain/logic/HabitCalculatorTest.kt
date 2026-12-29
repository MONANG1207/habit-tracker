package com.example.tickstreak.domain.logic

import com.example.tickstreak.domain.model.Completion
import com.example.tickstreak.domain.model.FrequencyConfig
import com.example.tickstreak.domain.model.FrequencyType
import com.example.tickstreak.domain.model.Habit
import com.example.tickstreak.domain.model.HabitType
import com.example.tickstreak.domain.model.PeriodUnit
import com.example.tickstreak.domain.model.TrackingType
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.DayOfWeek
import java.time.LocalDate

class HabitCalculatorTest {

    private fun dailyHabit(start: LocalDate, type: HabitType = HabitType.BUILD): Habit = Habit(
        id = 1L,
        title = "Gym",
        colorArgb = 0xFFFFD60A.toInt(),
        iconKey = "fitness_center",
        type = type,
        frequencyType = FrequencyType.DAILY,
        trackingType = TrackingType.TICK,
        startDate = start.toEpochDay(),
    )

    private fun doneMap(vararg dates: LocalDate): Map<Long, Completion> =
        dates.associate { d ->
            d.toEpochDay() to Completion(
                habitId = 1L,
                date = d.toEpochDay(),
                value = 1.0,
                done = true,
            )
        }

    @Test
    fun freshDailyHabit_startsAtZeroEverything() {
        val today = LocalDate.of(2026, 12, 2)
        val habit = dailyHabit(today)
        val streaks = HabitCalculator.calculateStreaks(habit, emptyMap(), today.toEpochDay())
        assertEquals(0, streaks.current)
        assertEquals(0, streaks.best)
        assertEquals(0, HabitCalculator.calculateEfficiencyPercent(habit, emptyMap(), today.toEpochDay()))
        assertEquals(0.0, HabitCalculator.calculateHabitScore(habit, emptyMap(), today.toEpochDay()), 1e-6)
    }

    @Test
    fun tickAndUntickToday_updatesAndReversesScoreAndStreak() {
        val today = LocalDate.of(2026, 12, 2)
        val habit = dailyHabit(today)
        val ticked = doneMap(today)

        val streak1 = HabitCalculator.calculateStreaks(habit, ticked, today.toEpochDay())
        assertEquals(1, streak1.current)
        assertEquals(1, streak1.best)
        assertEquals(100, HabitCalculator.calculateEfficiencyPercent(habit, ticked, today.toEpochDay()))
        assertTrue(HabitCalculator.calculateHabitScore(habit, ticked, today.toEpochDay()) > 5.0)

        // Untick reverses everything
        val streak0 = HabitCalculator.calculateStreaks(habit, emptyMap(), today.toEpochDay())
        assertEquals(0, streak0.current)
        assertEquals(0, HabitCalculator.calculateEfficiencyPercent(habit, emptyMap(), today.toEpochDay()))
        assertEquals(0.0, HabitCalculator.calculateHabitScore(habit, emptyMap(), today.toEpochDay()), 1e-6)
    }

    @Test
    fun backdatedCompletion_recalculatesStreakAndMilestones() {
        val start = LocalDate.of(2026, 11, 29)
        val today = LocalDate.of(2026, 12, 2) // 4 days: Nov 29, 30, Dec 1, Dec 2
        val habit = dailyHabit(start)

        // Missing Dec 1 -> streak is only Dec 2 (1 day)
        val gapped = doneMap(LocalDate.of(2026, 11, 29), LocalDate.of(2026, 11, 30), today)
        val gappedStreak = HabitCalculator.calculateStreaks(habit, gapped, today.toEpochDay())
        assertEquals(1, gappedStreak.current)
        assertEquals(2, gappedStreak.best)
        assertTrue(gappedStreak.milestoneDates.isEmpty())

        // Backdate Dec 1 -> streak becomes 4 days, milestone 3 achieved on Dec 1!
        val filled = doneMap(
            LocalDate.of(2026, 11, 29),
            LocalDate.of(2026, 11, 30),
            LocalDate.of(2026, 12, 1),
            today,
        )
        val filledStreak = HabitCalculator.calculateStreaks(habit, filled, today.toEpochDay())
        assertEquals(4, filledStreak.current)
        assertEquals(4, filledStreak.best)
        assertEquals(LocalDate.of(2026, 12, 1).toEpochDay(), filledStreak.milestoneDates[3])
    }

    @Test
    fun specificWeekdays_nonDueDaysDoNotBreakStreak() {
        val mon = LocalDate.of(2026, 11, 23) // Monday
        val wed = LocalDate.of(2026, 11, 25) // Wednesday
        val fri = LocalDate.of(2026, 11, 27) // Friday
        val sat = LocalDate.of(2026, 11, 28) // Saturday (not due)
        val habit = dailyHabit(mon).copy(
            frequencyType = FrequencyType.WEEKDAYS,
            frequencyConfig = FrequencyConfig(weekdays = setOf(1, 3, 5)), // Mon, Wed, Fri
        )
        val completions = doneMap(mon, wed, fri)
        val streak = HabitCalculator.calculateStreaks(habit, completions, sat.toEpochDay())
        assertEquals(3, streak.current)
        assertFalse(HabitCalculator.isDueOn(habit, sat.toEpochDay(), completions))
        assertTrue(HabitCalculator.isDueOn(habit, wed.toEpochDay(), completions))
    }

    @Test
    fun monthDays_31stMapsToLastDayOfShorterMonthIncludingLeapDay() {
        val jan31 = LocalDate.of(2024, 1, 31)
        val feb28Leap = LocalDate.of(2024, 2, 28)
        val feb29Leap = LocalDate.of(2024, 2, 29)
        val feb28NonLeap = LocalDate.of(2025, 2, 28)

        val habit = dailyHabit(jan31).copy(
            frequencyType = FrequencyType.MONTH_DAYS,
            frequencyConfig = FrequencyConfig(monthDays = setOf(31)),
        )

        assertTrue(HabitCalculator.isDueOn(habit, jan31.toEpochDay(), emptyMap()))
        assertFalse(HabitCalculator.isDueOn(habit, feb28Leap.toEpochDay(), emptyMap()))
        assertTrue(HabitCalculator.isDueOn(habit, feb29Leap.toEpochDay(), emptyMap()))
        assertTrue(HabitCalculator.isDueOn(habit, feb28NonLeap.toEpochDay(), emptyMap()))

        val completions = doneMap(jan31, feb29Leap)
        val streak = HabitCalculator.calculateStreaks(habit, completions, feb29Leap.toEpochDay())
        assertEquals(2, streak.current)
    }

    @Test
    fun periodHabit_threeTimesPerWeek_dueAndStreakBehavior() {
        val mon1 = LocalDate.of(2026, 11, 16)
        val wed1 = LocalDate.of(2026, 11, 18)
        val fri1 = LocalDate.of(2026, 11, 20)
        val mon2 = LocalDate.of(2026, 11, 23)
        val tue2 = LocalDate.of(2026, 11, 24)
        val thu2 = LocalDate.of(2026, 11, 26)
        val fri2 = LocalDate.of(2026, 11, 27)
        val mon3 = LocalDate.of(2026, 11, 30)

        val habit = dailyHabit(mon1).copy(
            frequencyType = FrequencyType.PERIOD,
            frequencyConfig = FrequencyConfig(
                periodTarget = 3,
                periodUnit = PeriodUnit.WEEK,
            ),
        )

        val completions = doneMap(mon1, wed1, fri1, mon2, tue2, thu2)
        // Week 2 quota (3) is met on Mon, Tue, Thu -> Friday of week 2 is optional (not due)
        assertFalse(HabitCalculator.isDueOn(habit, fri2.toEpochDay(), completions, DayOfWeek.MONDAY))
        // Mon of week 3 has 0 done -> due
        assertTrue(HabitCalculator.isDueOn(habit, mon3.toEpochDay(), completions, DayOfWeek.MONDAY))

        // On Mon of week 3 (ongoing), weeks 1 and 2 were met -> streak = 2 weeks
        val streak = HabitCalculator.calculateStreaks(habit, completions, mon3.toEpochDay(), DayOfWeek.MONDAY)
        assertEquals(2, streak.current)
        assertEquals(StreakUnit.WEEKS, streak.unit)
        assertEquals("Streak: 2 weeks", HabitCalculator.formatHabitCardSubtitle(habit, streak, null))
    }

    @Test
    fun quitHabit_cleanDaysAndSlipReset() {
        val start = LocalDate.of(2026, 11, 28)
        val slipDay = LocalDate.of(2026, 11, 30)
        val today = LocalDate.of(2026, 12, 2)
        val habit = dailyHabit(start, type = HabitType.QUIT)

        // No slips: Nov 28, 29, 30, Dec 1 = 4 clean past days
        val cleanStreak = HabitCalculator.calculateStreaks(habit, emptyMap(), today.toEpochDay())
        assertEquals(4, cleanStreak.current)

        // Slip on Nov 30: Nov 28, 29 clean (best=2), Nov 30 resets, Dec 1 clean -> current = 1
        val slipped = mapOf(
            slipDay.toEpochDay() to Completion(habitId = 1L, date = slipDay.toEpochDay(), value = 1.0, done = false),
        )
        val afterSlip = HabitCalculator.calculateStreaks(habit, slipped, today.toEpochDay())
        assertEquals(1, afterSlip.current)
        assertEquals(2, afterSlip.best)

        // Slip today resets current to 0
        val slippedToday = mapOf(
            today.toEpochDay() to Completion(habitId = 1L, date = today.toEpochDay(), value = 1.0, done = false),
        )
        val afterTodaySlip = HabitCalculator.calculateStreaks(habit, slippedToday, today.toEpochDay())
        assertEquals(0, afterTodaySlip.current)
    }

    @Test
    fun weekStripRatio_computesDoneOverDue() {
        val today = LocalDate.of(2026, 12, 2)
        val h1 = dailyHabit(today).copy(id = 1L)
        val h2 = dailyHabit(today).copy(id = 2L)
        val completions = mapOf(
            1L to mapOf(today.toEpochDay() to Completion(habitId = 1L, date = today.toEpochDay(), done = true)),
            2L to emptyMap(),
        )
        val ratio = HabitCalculator.dayCompletionRatio(listOf(h1, h2), completions, today.toEpochDay(), today.toEpochDay())
        assertEquals(0.5f, ratio, 0.001f)
    }
}
