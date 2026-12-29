package com.example.tickstreak.ui.score

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.tickstreak.data.preferences.AppPreferences
import com.example.tickstreak.data.repository.HabitRepository
import com.example.tickstreak.domain.logic.HabitCalculator
import com.example.tickstreak.domain.model.Category
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import java.time.LocalDate
import javax.inject.Inject

data class ScoreCardItem(
    val id: String,
    val title: String,
    val score: Double,
    val accentArgb: Int? = null,
)

data class ScoreUiState(
    val overallScore: Double = 0.0,
    val categories: List<Category> = emptyList(),
    val selectedCategoryId: Long? = null,
    val gridTitle: String = "Habits (0)",
    val cards: List<ScoreCardItem> = emptyList(),
)

@HiltViewModel
class ScoreViewModel @Inject constructor(
    repository: HabitRepository,
    preferences: AppPreferences,
) : ViewModel() {

    private val selectedCategoryIdFlow = MutableStateFlow<Long?>(null)

    val uiState: StateFlow<ScoreUiState> = combine(
        repository.observeActiveHabits(),
        repository.observeAllCompletions(),
        repository.observeCategories(),
        preferences.settings,
        selectedCategoryIdFlow,
    ) { habits, completions, categories, settings, selectedCatId ->
        val todayEpoch = LocalDate.now().toEpochDay()
        val compByHabit = completions.groupBy { it.habitId }
            .mapValues { (_, list) -> list.associateBy { it.date } }

        val habitScores = habits.associateWith { habit ->
            HabitCalculator.calculateHabitScore(
                habit = habit,
                completionsByDate = compByHabit[habit.id].orEmpty(),
                todayEpoch = todayEpoch,
                weekStartDay = settings.weekStartDay,
            )
        }

        val overall = if (habits.isEmpty()) 0.0 else habitScores.values.average()

        val (gridTitle, cards) = when {
            categories.isEmpty() -> {
                "Habits (${habits.size})" to habits.map { h ->
                    ScoreCardItem(
                        id = "h_${h.id}",
                        title = h.title,
                        score = habitScores[h] ?: 0.0,
                        accentArgb = h.colorArgb,
                    )
                }
            }
            selectedCatId == null -> {
                val catCards = categories.map { cat ->
                    val inCat = habits.filter { it.categoryId == cat.id }
                    val avg = if (inCat.isEmpty()) 0.0 else inCat.map { habitScores[it] ?: 0.0 }.average()
                    ScoreCardItem(
                        id = "c_${cat.id}",
                        title = cat.name,
                        score = avg,
                    )
                }
                val uncategorized = habits.filter { it.categoryId == null }
                val extra = if (uncategorized.isNotEmpty()) {
                    listOf(
                        ScoreCardItem(
                            id = "c_uncat",
                            title = "Uncategorized",
                            score = uncategorized.map { habitScores[it] ?: 0.0 }.average(),
                        ),
                    )
                } else {
                    emptyList()
                }
                "Categories (${categories.size})" to (catCards + extra)
            }
            else -> {
                val filtered = habits.filter { it.categoryId == selectedCatId }
                val catName = categories.firstOrNull { it.id == selectedCatId }?.name ?: "Category"
                "$catName (${filtered.size})" to filtered.map { h ->
                    ScoreCardItem(
                        id = "h_${h.id}",
                        title = h.title,
                        score = habitScores[h] ?: 0.0,
                        accentArgb = h.colorArgb,
                    )
                }
            }
        }

        ScoreUiState(
            overallScore = overall,
            categories = categories,
            selectedCategoryId = selectedCatId,
            gridTitle = gridTitle,
            cards = cards,
        )
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), ScoreUiState())

    fun selectCategory(categoryId: Long?) {
        selectedCategoryIdFlow.value = categoryId
    }
}
