package com.example.pattern.ui.navigation

import androidx.compose.animation.EnterTransition
import androidx.compose.animation.ExitTransition
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.toRoute
import com.example.pattern.ui.screens.addHabitScreen.HabitFormScreen
import com.example.pattern.ui.screens.homeScreen.HomeScreen
import com.example.pattern.ui.screens.homeScreen.components.HabitListScreen
import com.example.pattern.ui.screens.homeScreen.habitCardDetailScreen.HabitDetailsRoute
import com.example.pattern.ui.screens.onboarding.OnboardingScreen
import com.example.pattern.ui.screens.profileScreen.ProfileScreen
import com.example.pattern.ui.screens.profileScreen.consistency.ConsistencyDetailScreen
import com.example.pattern.ui.screens.profileScreen.rhythm.RhythmDetailScreen
import com.example.pattern.ui.screens.profileScreen.weeklyReport.WeeklyReportScreen
import com.example.pattern.ui.screens.settings.LanguageSelectionScreen
import com.example.pattern.ui.screens.settings.LicensesScreen
import com.example.pattern.ui.screens.settings.SettingsScreen
import com.example.pattern.ui.screens.settings.ThemeSelectionScreen
import com.example.pattern.ui.screens.premium.PremiumPlanScreen

@Composable
fun NavHost(
    navController: NavHostController,
    modifier: Modifier = Modifier,
    isPro: Boolean = false,
    startDestination: Any = Destination.Home,
    onHomeReady: () -> Unit = {},
    onOnboardingFinish: () -> Unit = {}
) {
    val actions = remember(navController) { NavActions(navController) }

    NavHost(
        navController = navController,
        startDestination = startDestination,
        modifier = modifier,
        enterTransition = { pageOpen() },
        exitTransition = { ExitTransition.KeepUntilTransitionsFinished },
        popEnterTransition = { EnterTransition.None },
        popExitTransition = { pageClose() }
    ) {
        composable<Destination.Onboarding> {
            OnboardingScreen(
                onFinish = onOnboardingFinish
            )
        }

        composable<Destination.Home>(
            enterTransition = { tabOpen() },
            popExitTransition = { tabClose() }
        ) {
            HomeScreen(
                navController = navController,
                onOpenMenuScreen = { actions.navigateToHabitList() },
                onSettingsClick = { actions.navigateToSettings() },
                onHabitClick = { id -> actions.navigateToDetail(id) },
                onPremiumClick = { actions.navigateToPremium() },
                onHomeReady = onHomeReady
            )
        }

        composable<Destination.HabitList> { page ->
            HabitListScreen(
                onHabitClick = { id -> actions.navigateToDetail(id) },
                onBack = { actions.close(page) }
            )
        }

        composable<Destination.Add> { page ->
            HabitFormScreen(onClose = { actions.close(page) })
        }

        composable<Destination.Profile>(
            enterTransition = { tabOpen() },
            popExitTransition = { tabClose() }
        ) {
            ProfileScreen(
                navController = navController,
                onOpenMenuSheet = { actions.navigateToHabitList() },
                onOpenSettings = { actions.navigateToSettings() },
                onPremiumClick = { actions.navigateToPremium() },
                onConsistencyClick = { actions.navigateToConsistencyDetail() },
                onRhythmClick = { actions.navigateToRhythmDetail() },
                onWeeklyReportClick = { actions.navigateToWeeklyReport() }
            )
        }

        composable<Destination.WeeklyReport> { page ->
            WeeklyReportScreen(onBack = { actions.close(page) })
        }

        composable<Destination.RhythmDetail> { page ->
            RhythmDetailScreen(onBack = { actions.close(page) })
        }

        composable<Destination.ConsistencyDetail> { page ->
            ConsistencyDetailScreen(onBack = { actions.close(page) })
        }

        composable<Destination.HabitDetail> { page ->
            val detail = page.toRoute<Destination.HabitDetail>()
            HabitDetailsRoute(
                onBack = { actions.close(page) },
                onEdit = { actions.navigateToEdit(detail.habitId) }
            )
        }

        composable<Destination.EditHabit>(
            enterTransition = { sheetOpen() },
            popExitTransition = { sheetClose() }
        ) { page ->
            HabitFormScreen(onClose = { actions.close(page) })
        }

        composable<Destination.Settings> { page ->
            SettingsScreen(
                onBack = { actions.close(page) },
                onThemeClick = { actions.navigateToThemeSelection() },
                onLanguageClick = { actions.navigateToLanguageSelection() },
                onLicensesClick = { actions.navigateToLicenses() }
            )
        }

        composable<Destination.ThemeSelection> { page ->
            ThemeSelectionScreen(onBack = { actions.close(page) })
        }

        composable<Destination.LanguageSelection> { page ->
            LanguageSelectionScreen(onBack = { actions.close(page) })
        }

        composable<Destination.Licenses> { page ->
            LicensesScreen(onBack = { actions.close(page) })
        }

        composable<Destination.Premium>(
            enterTransition = { tabOpen() },
            popExitTransition = { tabClose() }
        ) { page ->
            PremiumPlanScreen(
                onPurchase = { actions.close(page) }
            )
        }
    }
}
