package com.example.tickstreak.ui.score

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
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.ArrowDropDown
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.IosShare
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.tickstreak.ui.components.TopBarCircleButton
import com.example.tickstreak.ui.theme.AppColors
import com.example.tickstreak.ui.theme.LocalAccentColor
import java.util.Locale

@Composable
fun ScoreScreen(
    onBack: () -> Unit,
    onShareProgress: () -> Unit,
    viewModel: ScoreViewModel = hiltViewModel(),
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val accent = LocalAccentColor.current
    var showInfoDialog by remember { mutableStateOf(false) }
    var showCategoryMenu by remember { mutableStateOf(false) }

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
            Spacer(modifier = Modifier.width(12.dp))
            Text(
                text = "Habit Score",
                style = MaterialTheme.typography.headlineMedium,
                color = AppColors.TextPrimary,
            )
            IconButton(onClick = { showInfoDialog = true }) {
                Icon(
                    imageVector = Icons.Rounded.Info,
                    contentDescription = "How Habit Score works",
                    tint = AppColors.TextSecondary,
                    modifier = Modifier.size(20.dp),
                )
            }
            Spacer(modifier = Modifier.weight(1f))
            TopBarCircleButton(
                icon = Icons.Rounded.IosShare,
                contentDescription = "Share progress",
                onClick = onShareProgress,
            )
        }

        LazyColumn(
            modifier = Modifier.weight(1f),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            // Overall Score card
            item {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(24.dp))
                        .background(AppColors.Surface)
                        .padding(20.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    Text(
                        text = "Overall Score",
                        style = MaterialTheme.typography.titleMedium,
                        color = AppColors.TextPrimary,
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    ScoreGauge(
                        scorePercent = state.overallScore,
                        height = 165.dp,
                        strokeWidth = 20.dp,
                    )
                    Spacer(modifier = Modifier.height(14.dp))
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(50))
                            .background(AppColors.SurfaceHigh)
                            .padding(horizontal = 18.dp, vertical = 8.dp),
                    ) {
                        Text(
                            text = String.format(Locale.ENGLISH, "%.2f out of 100", state.overallScore),
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.SemiBold,
                            color = AppColors.TextPrimary,
                        )
                    }
                }
            }

            // Categories / Habits header with dropdown
            item {
                Box {
                    Row(
                        modifier = Modifier
                            .clip(RoundedCornerShape(12.dp))
                            .clickable(enabled = state.categories.isNotEmpty()) { showCategoryMenu = true }
                            .padding(vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(
                            text = state.gridTitle,
                            style = MaterialTheme.typography.titleMedium,
                            color = accent,
                        )
                        if (state.categories.isNotEmpty()) {
                            Spacer(modifier = Modifier.width(4.dp))
                            Icon(
                                imageVector = Icons.Rounded.ArrowDropDown,
                                contentDescription = "Filter category",
                                tint = accent,
                            )
                        }
                    }

                    DropdownMenu(
                        expanded = showCategoryMenu,
                        onDismissRequest = { showCategoryMenu = false },
                        containerColor = AppColors.SurfaceHigh,
                    ) {
                        DropdownMenuItem(
                            text = { Text("All Categories", color = AppColors.TextPrimary) },
                            onClick = {
                                showCategoryMenu = false
                                viewModel.selectCategory(null)
                            },
                        )
                        state.categories.forEach { cat ->
                            DropdownMenuItem(
                                text = { Text(cat.name, color = AppColors.TextPrimary) },
                                onClick = {
                                    showCategoryMenu = false
                                    viewModel.selectCategory(cat.id)
                                },
                            )
                        }
                    }
                }
            }

            if (state.cards.isEmpty()) {
                item {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 32.dp),
                        contentAlignment = Alignment.Center,
                    ) {
                        Text(
                            text = "Add a habit to see individual scores",
                            style = MaterialTheme.typography.bodyMedium,
                            color = AppColors.TextSecondary,
                        )
                    }
                }
            } else {
                val rows = state.cards.chunked(2)
                items(rows.size) { rowIdx ->
                    val pair = rows[rowIdx]
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        pair.forEach { card ->
                            MiniScoreCard(
                                item = card,
                                modifier = Modifier.weight(1f),
                            )
                        }
                        if (pair.size == 1) {
                            Spacer(modifier = Modifier.weight(1f))
                        }
                    }
                }
            }
        }
    }

    if (showInfoDialog) {
        AlertDialog(
            onDismissRequest = { showInfoDialog = false },
            containerColor = AppColors.Surface,
            title = { Text("How Habit Score Works", color = AppColors.TextPrimary) },
            text = {
                Text(
                    "Each habit starts at 0 and builds momentum over time using an exponentially weighted moving average. Consistent completions push your score toward 100, while missed due days gently pull it down rather than wiping out your progress.\n\n" +
                        "• 0 – 33: Red zone (building foundation)\n" +
                        "• 34 – 66: Amber zone (gaining consistency)\n" +
                        "• 67 – 100: Green zone (strong habit)",
                    style = MaterialTheme.typography.bodyMedium,
                    color = AppColors.TextSecondary,
                )
            },
            confirmButton = {
                TextButton(onClick = { showInfoDialog = false }) {
                    Text("Got it", color = accent)
                }
            },
        )
    }
}

@Composable
private fun MiniScoreCard(
    item: ScoreCardItem,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(22.dp))
            .background(AppColors.Surface)
            .padding(14.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Text(
            text = item.title,
            style = MaterialTheme.typography.titleSmall,
            color = AppColors.TextPrimary,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
        Spacer(modifier = Modifier.height(6.dp))
        ScoreGauge(
            scorePercent = item.score,
            height = 84.dp,
            strokeWidth = 10.dp,
        )
        Spacer(modifier = Modifier.height(8.dp))
        Box(
            modifier = Modifier
                .clip(RoundedCornerShape(50))
                .background(AppColors.SurfaceHigh)
                .padding(horizontal = 12.dp, vertical = 4.dp),
        ) {
            Text(
                text = String.format(Locale.ENGLISH, "%.1f%%", item.score),
                style = MaterialTheme.typography.labelMedium,
                color = AppColors.TextPrimary,
            )
        }
    }
}
