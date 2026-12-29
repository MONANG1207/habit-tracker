package com.example.tickstreak

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.AutoStories
import androidx.compose.material.icons.rounded.Dashboard
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavDestination.Companion.hasRoute
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.tickstreak.data.preferences.AppPreferences
import com.example.tickstreak.data.preferences.UserSettings
import com.example.tickstreak.data.repository.HabitRepository
import com.example.tickstreak.ui.habit_detail.HabitDetailScreen
import com.example.tickstreak.ui.habit_detail.HabitStatsScreen
import com.example.tickstreak.ui.habit_edit.HabitEditScreen
import com.example.tickstreak.ui.home.HomeScreen
import com.example.tickstreak.ui.journal.JournalScreen
import com.example.tickstreak.ui.score.ScoreScreen
import com.example.tickstreak.ui.settings.ArchiveSettingsScreen
import com.example.tickstreak.ui.settings.CategoriesSettingsScreen
import com.example.tickstreak.ui.settings.GeneralSettingsScreen
import com.example.tickstreak.ui.settings.LayoutSettingsScreen
import com.example.tickstreak.ui.settings.RearrangeHabitsScreen
import com.example.tickstreak.ui.settings.SettingsScreen
import com.example.tickstreak.ui.settings.ThemeSettingsScreen
import com.example.tickstreak.ui.settings.WidgetsGuideScreen
import com.example.tickstreak.ui.share.ShareProgressHelper
import com.example.tickstreak.ui.theme.AppColors
import com.example.tickstreak.ui.theme.LocalAccentColor
import com.example.tickstreak.ui.theme.TickStreakTheme
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.launch
import kotlinx.serialization.Serializable
import javax.inject.Inject

@Serializable object HomeRoute
@Serializable object JournalRoute
@Serializable data class HabitEditRoute(val habitId: Long = 0L)
@Serializable data class HabitDetailRoute(val habitId: Long)
@Serializable data class HabitStatsRoute(val habitId: Long)
@Serializable object ScoreRoute
@Serializable object SettingsRoute
@Serializable object ThemeSettingsRoute
@Serializable object LayoutSettingsRoute
@Serializable object WidgetsSettingsRoute
@Serializable object GeneralSettingsRoute
@Serializable object RearrangeSettingsRoute
@Serializable object CategoriesSettingsRoute
@Serializable object ArchiveSettingsRoute

@AndroidEntryPoint
class MainActivity : ComponentActivity() {

    @Inject
    lateinit var preferences: AppPreferences

    @Inject
    lateinit var repository: HabitRepository

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(android.graphics.Color.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.dark(android.graphics.Color.BLACK),
        )

        setContent {
            val settings by preferences.settings.collectAsStateWithLifecycle(initialValue = UserSettings())
            TickStreakTheme(
                accentColor = Color(settings.accentColorArgb),
                fontScale = settings.fontScale,
            ) {
                TickStreakRoot(repository = repository)
            }
        }
    }
}

@Composable
private fun TickStreakRoot(repository: HabitRepository) {
    val navController = rememberNavController()
    val backStackEntry by navController.currentBackStackEntryAsState()
    val destination = backStackEntry?.destination
    val scope = rememberCoroutineScope()
    val context = LocalContext.current

    val isHome = destination?.hasRoute<HomeRoute>() == true
    val isJournal = destination?.hasRoute<JournalRoute>() == true
    val showBottomBar = isHome || isJournal

    val shareAction: () -> Unit = {
        scope.launch {
            ShareProgressHelper.shareProgressCard(context, repository)
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(AppColors.Bg),
    ) {
        NavHost(
            navController = navController,
            startDestination = HomeRoute,
            modifier = Modifier.fillMaxSize(),
        ) {
            composable<HomeRoute> {
                HomeScreen(
                    onOpenHabitDetail = { id -> navController.navigate(HabitDetailRoute(id)) },
                    onEditHabit = { id -> navController.navigate(HabitEditRoute(id)) },
                    onOpenScore = { navController.navigate(ScoreRoute) },
                    onOpenSettings = { navController.navigate(SettingsRoute) },
                    onOpenRearrange = { navController.navigate(RearrangeSettingsRoute) },
                    onShareProgress = shareAction,
                )
            }

            composable<JournalRoute> {
                JournalScreen(
                    onOpenSettings = { navController.navigate(SettingsRoute) },
                    onShareProgress = shareAction,
                )
            }

            composable<HabitEditRoute> {
                HabitEditScreen(
                    onBack = { navController.popBackStack() },
                    onSaved = { navController.popBackStack() },
                )
            }

            composable<HabitDetailRoute> {
                HabitDetailScreen(
                    onBack = { navController.popBackStack() },
                    onEdit = { id -> navController.navigate(HabitEditRoute(id)) },
                    onOpenStats = { id -> navController.navigate(HabitStatsRoute(id)) },
                )
            }

            composable<HabitStatsRoute> {
                HabitStatsScreen(
                    onBack = { navController.popBackStack() },
                )
            }

            composable<ScoreRoute> {
                ScoreScreen(
                    onBack = { navController.popBackStack() },
                    onShareProgress = shareAction,
                )
            }

            composable<SettingsRoute> {
                SettingsScreen(
                    onBack = { navController.popBackStack() },
                    onShareProgress = shareAction,
                    onOpenTheme = { navController.navigate(ThemeSettingsRoute) },
                    onOpenLayout = { navController.navigate(LayoutSettingsRoute) },
                    onOpenWidgets = { navController.navigate(WidgetsSettingsRoute) },
                    onOpenGeneral = { navController.navigate(GeneralSettingsRoute) },
                    onOpenRearrange = { navController.navigate(RearrangeSettingsRoute) },
                    onOpenCategories = { navController.navigate(CategoriesSettingsRoute) },
                    onOpenArchive = { navController.navigate(ArchiveSettingsRoute) },
                )
            }

            composable<ThemeSettingsRoute> {
                ThemeSettingsScreen(onBack = { navController.popBackStack() })
            }
            composable<LayoutSettingsRoute> {
                LayoutSettingsScreen(onBack = { navController.popBackStack() })
            }
            composable<WidgetsSettingsRoute> {
                WidgetsGuideScreen(onBack = { navController.popBackStack() })
            }
            composable<GeneralSettingsRoute> {
                GeneralSettingsScreen(onBack = { navController.popBackStack() })
            }
            composable<RearrangeSettingsRoute> {
                RearrangeHabitsScreen(onBack = { navController.popBackStack() })
            }
            composable<CategoriesSettingsRoute> {
                CategoriesSettingsScreen(onBack = { navController.popBackStack() })
            }
            composable<ArchiveSettingsRoute> {
                ArchiveSettingsScreen(onBack = { navController.popBackStack() })
            }
        }

        if (showBottomBar) {
            BottomNavBar(
                isHomeActive = isHome,
                isJournalActive = isJournal,
                onSelectHome = {
                    if (!isHome) {
                        navController.navigate(HomeRoute) {
                            popUpTo(HomeRoute) { inclusive = false }
                            launchSingleTop = true
                        }
                    }
                },
                onAddHabit = {
                    navController.navigate(HabitEditRoute(0L))
                },
                onSelectJournal = {
                    if (!isJournal) {
                        navController.navigate(JournalRoute) {
                            popUpTo(HomeRoute) { inclusive = false }
                            launchSingleTop = true
                        }
                    }
                },
                modifier = Modifier.align(Alignment.BottomCenter),
            )
        }
    }
}

@Composable
private fun BottomNavBar(
    isHomeActive: Boolean,
    isJournalActive: Boolean,
    onSelectHome: () -> Unit,
    onAddHabit: () -> Unit,
    onSelectJournal: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val accent = LocalAccentColor.current
    Column(
        modifier = modifier
            .fillMaxWidth()
            .background(AppColors.Bg.copy(alpha = 0.96f))
            .navigationBarsPadding(),
    ) {
        HorizontalDivider(color = AppColors.Outline, thickness = 0.5.dp)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(68.dp)
                .padding(horizontal = 24.dp),
            horizontalArrangement = Arrangement.SpaceEvenly,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            IconButton(
                onClick = onSelectHome,
                modifier = Modifier.size(48.dp),
            ) {
                Icon(
                    imageVector = Icons.Rounded.Dashboard,
                    contentDescription = "Habits tab",
                    tint = if (isHomeActive) accent else AppColors.TextSecondary,
                    modifier = Modifier.size(26.dp),
                )
            }

            Box(
                modifier = Modifier
                    .size(48.dp)
                    .clip(RoundedCornerShape(16.dp))
                    .background(AppColors.FabBg)
                    .clickable(onClick = onAddHabit),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = Icons.Rounded.Add,
                    contentDescription = "Add habit",
                    tint = AppColors.FabFg,
                    modifier = Modifier.size(28.dp),
                )
            }

            IconButton(
                onClick = onSelectJournal,
                modifier = Modifier.size(48.dp),
            ) {
                Icon(
                    imageVector = Icons.Rounded.AutoStories,
                    contentDescription = "Journal tab",
                    tint = if (isJournalActive) accent else AppColors.TextSecondary,
                    modifier = Modifier.size(26.dp),
                )
            }
        }
    }
}
