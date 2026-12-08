package com.example.pattern.ui.screens.profileScreen

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavHostController
import com.example.pattern.ui.navigation.LocalNavActions
import com.example.pattern.ui.screens.homeScreen.components.CustomBottomBar
import com.example.pattern.ui.screens.homeScreen.components.HomeTopBar
import com.example.pattern.ui.screens.profileScreen.components.*
import com.example.pattern.ui.screens.profileScreen.components.dashboard.ProfileExtraCard
import com.example.pattern.ui.theme.Spacing

/** The cards are composed lazily, since the charts are too heavy to be composed at once. */
@Composable
fun ProfileScreen(
    navController: NavHostController,
    viewModel: ProfileViewModel = hiltViewModel(),
    onOpenMenuSheet: () -> Unit,
    onPremiumClick: () -> Unit,
    onOpenSettings: () -> Unit = {}
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val listState = rememberLazyListState()
    val actions = LocalNavActions.current

    Scaffold(
        bottomBar = {
            CustomBottomBar(
                navController = navController,
                onItemClick = { item -> actions.navigateToBottomBarRoute(item.route) }
            )
        }
    ) { paddingValues ->
        LazyColumn(
            state = listState,
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .background(MaterialTheme.colorScheme.background),
            contentPadding = PaddingValues(bottom = Spacing.large),
            verticalArrangement = Arrangement.spacedBy(Spacing.cardGap)
        ) {
            item(key = "top_bar") {
                HomeTopBar(
                    onMenuClick = onOpenMenuSheet,
                    onSettingsClick = onOpenSettings,
                    onPremiumClick = onPremiumClick
                )
            }

            // Without data the cards would show zeros first and then change their size.
            if (!uiState.isLoading) insightCards(uiState)
        }
    }
}

private fun LazyListScope.insightCards(uiState: ProfileUiState) {
    val modifier = Modifier.padding(horizontal = Spacing.cardGap)

    item(key = "success_card") {
        ProfileExtraCard(uiState = uiState.successDashboard, modifier = modifier)
    }
    item(key = "streak_card") {
        StreakPerformanceCard(
            bestStreaks = uiState.bestStreaks,
            insight = uiState.streakInsight,
            modifier = modifier
        )
    }
    item(key = "active_days_card") {
        ActiveDaysAnalysisCard(analysis = uiState.activeDaysAnalysis, modifier = modifier)
    }
    item(key = "xp_dist_card") {
        XPDistributionCard(distribution = uiState.xpDistribution, modifier = modifier)
    }
    item(key = "xp_chart_card") {
        XPProgressChartCard(
            weeklyDataPoints = uiState.weeklyXpHistory,
            monthlyDataPoints = uiState.xpHistory,
            yearlyDataPoints = uiState.yearlyXpHistory,
            modifier = modifier
        )
    }
}
