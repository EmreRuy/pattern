package com.emreuyar.pattern.ui.navigation

import androidx.navigation.NavBackStackEntry
import androidx.navigation.NavHostController

/**
 * @param canAddHabit whether another habit can be added now; without Pro, the habit form is
 *   replaced by the Pro page once the free habits are used up.
 */
class NavActions(
    private val navController: NavHostController,
    private val canAddHabit: () -> Boolean = { true }
) {

    fun navigateToBottomBarRoute(route: Any) {
        if (route is Destination.Add) {
            open(if (canAddHabit()) route else Destination.Pro)
            return
        }

        navController.navigate(route) {
            // Not the start destination, which is the onboarding on the first launch.
            popUpTo<Destination.Home> { saveState = true }
            launchSingleTop = true
            restoreState = true
        }
    }

    fun finishOnboarding() {
        navController.navigate(Destination.Home) {
            popUpTo<Destination.Onboarding> { inclusive = true }
            launchSingleTop = true
        }
    }

    fun navigateToDetail(habitId: Int) = open(Destination.HabitDetail(habitId))

    fun navigateToEdit(habitId: Int) = open(Destination.EditHabit(habitId))

    fun navigateToConsistencyDetail() = open(Destination.ConsistencyDetail)

    fun navigateToRhythmDetail() = open(Destination.RhythmDetail)

    fun navigateToWeeklyReport() = open(Destination.WeeklyReport)

    fun navigateToSettings() = open(Destination.Settings)

    fun navigateToThemeSelection() = open(Destination.ThemeSelection)

    fun navigateToLanguageSelection() = open(Destination.LanguageSelection)

    fun navigateToLicenses() = open(Destination.Licenses)

    fun navigateToPro() = open(Destination.Pro)

    fun navigateToHabitList() = open(Destination.HabitList)

    /** Closes [page] unless it is already closing, so that a second tap never closes the page below. */
    fun close(page: NavBackStackEntry) {
        if (navController.currentBackStackEntry?.id == page.id) navController.popBackStack()
    }

    /** Opens the page once, however often it is tapped. */
    private fun open(destination: Any) {
        navController.navigate(destination) { launchSingleTop = true }
    }
}
