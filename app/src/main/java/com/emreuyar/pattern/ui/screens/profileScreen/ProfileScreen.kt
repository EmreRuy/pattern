package com.emreuyar.pattern.ui.screens.profileScreen

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavHostController
import com.emreuyar.pattern.R
import com.emreuyar.pattern.ui.navigation.LocalNavActions
import com.emreuyar.pattern.ui.screens.homeScreen.components.CustomBottomBar
import com.emreuyar.pattern.ui.screens.homeScreen.components.EmptyStateMessage
import com.emreuyar.pattern.ui.screens.homeScreen.components.HomeTopBar
import com.emreuyar.pattern.ui.screens.profileScreen.components.LockedInsights
import com.emreuyar.pattern.ui.screens.profileScreen.components.StreakPerformanceCard
import com.emreuyar.pattern.ui.screens.profileScreen.components.XPDistributionCard
import com.emreuyar.pattern.ui.screens.profileScreen.components.dashboard.ConsistencyCard
import com.emreuyar.pattern.ui.screens.profileScreen.components.dashboard.RhythmCard
import com.emreuyar.pattern.ui.screens.profileScreen.components.dashboard.SuccessScoreCard
import com.emreuyar.pattern.ui.screens.profileScreen.components.dashboard.TimeInvestedCard
import com.emreuyar.pattern.ui.theme.Spacing

/** The cards are composed lazily, since the charts are too heavy to be composed at once. */
@Composable
fun ProfileScreen(
    navController: NavHostController,
    viewModel: ProfileViewModel = hiltViewModel(),
    onOpenMenuSheet: () -> Unit,
    onProClick: () -> Unit,
    onConsistencyClick: () -> Unit,
    onRhythmClick: () -> Unit,
    onWeeklyReportClick: () -> Unit,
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
        val topBar = @Composable {
            HomeTopBar(
                onMenuClick = onOpenMenuSheet,
                onSettingsClick = onOpenSettings
            )
        }
        val modifier = Modifier
            .fillMaxSize()
            .padding(paddingValues)
            .background(MaterialTheme.colorScheme.background)

        if (uiState.isEmpty) {
            // Like the home page, a single message instead of a page of empty insights.
            Column(modifier = modifier) {
                topBar()
                EmptyStateMessage(PaddingValues(), stringResource(R.string.insights_empty_no_habits))
            }
            return@Scaffold
        }

        if (uiState.isLocked) {
            Column(modifier = modifier) {
                topBar()
                LockedInsights(onUnlockClick = onProClick, modifier = Modifier.weight(1f)) {
                    LazyColumn(userScrollEnabled = false) {
                        if (!uiState.isLoading) {
                            insightCards(
                                uiState = uiState,
                                onConsistencyClick = {},
                                onRhythmClick = {},
                                onWeeklyReportClick = {}
                            )
                        }
                    }
                }
            }
            return@Scaffold
        }

        LazyColumn(
            state = listState,
            modifier = modifier,
            contentPadding = PaddingValues(bottom = Spacing.large)
        ) {
            item(key = "top_bar") { topBar() }

            // Without data the cards would show zeros first and then change their size.
            if (!uiState.isLoading) insightCards(uiState, onConsistencyClick, onRhythmClick, onWeeklyReportClick)
        }
    }
}

/**
 * A summary, one section for each question: how it is going, which habits carry it and how long
 * they were kept up, when they get done best, and the time and XP they earned. Each shows only its
 * main point; the advice of the week, the habits that need attention and the keystone habit live on
 * the pages they belong to, a tap away.
 */
private fun LazyListScope.insightCards(
    uiState: ProfileUiState,
    onConsistencyClick: () -> Unit,
    onRhythmClick: () -> Unit,
    onWeeklyReportClick: () -> Unit
) {
    // The first card follows the top bar as closely as the habit cards follow the calendar of the
    // home page; each other insight is a section, as far from the last as the sections of the habit form.
    val firstCardModifier = Modifier.padding(start = Spacing.cardGap, top = Spacing.small, end = Spacing.cardGap)
    val modifier = Modifier.padding(start = Spacing.cardGap, top = Spacing.extraLarge, end = Spacing.cardGap)

    item(key = "success_card") {
        SuccessScoreCard(
            uiState = uiState.successScore,
            lastWeek = uiState.lastWeek,
            onWeeklyReportClick = onWeeklyReportClick,
            modifier = firstCardModifier
        )
    }
    item(key = "consistency_card") {
        ConsistencyCard(uiState = uiState.consistency, onClick = onConsistencyClick, modifier = modifier)
    }
    item(key = "streaks_card") {
        StreakPerformanceCard(
            bestStreaks = uiState.bestStreaks,
            insight = uiState.streakInsight,
            modifier = modifier
        )
    }
    item(key = "rhythm_card") {
        RhythmCard(uiState = uiState.rhythm, onClick = onRhythmClick, modifier = modifier)
    }
    item(key = "time_invested_card") {
        TimeInvestedCard(uiState = uiState.timeInvested, modifier = modifier)
    }
    item(key = "xp_dist_card") {
        XPDistributionCard(distribution = uiState.xpDistribution, modifier = modifier)
    }
}
