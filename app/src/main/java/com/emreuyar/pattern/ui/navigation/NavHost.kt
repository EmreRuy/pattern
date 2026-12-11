package com.emreuyar.pattern.ui.navigation

import androidx.compose.animation.EnterTransition
import androidx.compose.animation.ExitTransition
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.toRoute
import com.emreuyar.pattern.ui.screens.addHabitScreen.HabitFormScreen
import com.emreuyar.pattern.ui.screens.homeScreen.HomeScreen
import com.emreuyar.pattern.ui.screens.homeScreen.components.HabitListScreen
import com.emreuyar.pattern.ui.screens.homeScreen.habitCardDetailScreen.HabitDetailsRoute
import com.emreuyar.pattern.ui.screens.onboarding.OnboardingScreen
import com.emreuyar.pattern.ui.screens.pro.ProScreen
import com.emreuyar.pattern.ui.screens.profileScreen.ProfileScreen
import com.emreuyar.pattern.ui.screens.profileScreen.consistency.ConsistencyDetailScreen
import com.emreuyar.pattern.ui.screens.profileScreen.rhythm.RhythmDetailScreen
import com.emreuyar.pattern.ui.screens.profileScreen.weeklyReport.WeeklyReportScreen
import com.emreuyar.pattern.ui.screens.settings.LanguageSelectionScreen
import com.emreuyar.pattern.ui.screens.settings.LicensesScreen
import com.emreuyar.pattern.ui.screens.settings.SettingsScreen
import com.emreuyar.pattern.ui.screens.settings.ThemeSelectionScreen

@Composable
fun NavHost(
    navController: NavHostController,
    modifier: Modifier = Modifier,
    startDestination: Any = Destination.Home,
    onHomeReady: () -> Unit = {},
    onOnboardingFinish: () -> Unit = {}
) {
    val actions = LocalNavActions.current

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
            HabitFormScreen(onClose = { actions.close(page) }, onOpenPro = { actions.navigateToPro() })
        }

        composable<Destination.Profile>(
            enterTransition = { tabOpen() },
            popExitTransition = { tabClose() }
        ) {
            ProfileScreen(
                navController = navController,
                onOpenMenuSheet = { actions.navigateToHabitList() },
                onOpenSettings = { actions.navigateToSettings() },
                onProClick = { actions.navigateToPro() },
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
            HabitFormScreen(onClose = { actions.close(page) }, onOpenPro = { actions.navigateToPro() })
        }

        composable<Destination.Settings> { page ->
            SettingsScreen(
                onBack = { actions.close(page) },
                onThemeClick = { actions.navigateToThemeSelection() },
                onLanguageClick = { actions.navigateToLanguageSelection() },
                onLicensesClick = { actions.navigateToLicenses() },
                onProClick = { actions.navigateToPro() }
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

        composable<Destination.Pro>(
            enterTransition = { tabOpen() },
            popExitTransition = { tabClose() }
        ) { page ->
            ProScreen(onClose = { actions.close(page) })
        }
    }
}
