package com.example.pattern.ui.screens.profileScreen.components.dashboard

import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Block
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import com.example.pattern.R
import com.example.pattern.ui.components.AppCard
import com.example.pattern.ui.components.PageIndicator
import com.example.pattern.ui.theme.Spacing

private const val PageCount = 3

/** The overall success rate, followed by the habits completed and missed most. */
@Composable
fun ProfileExtraCard(uiState: SuccessDashboardUiState, modifier: Modifier = Modifier) {
    val pagerState = rememberPagerState(pageCount = { PageCount })

    // The pages have their own side padding, so that they can be swiped up to the card's edges.
    AppCard(
        modifier = modifier,
        contentPadding = PaddingValues(vertical = Spacing.content),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        HorizontalPager(
            state = pagerState,
            contentPadding = PaddingValues(horizontal = Spacing.content),
            pageSpacing = Spacing.content * 2,
            // With all pages composed, the card is as high as the highest one and keeps its size.
            beyondViewportPageCount = PageCount - 1,
            verticalAlignment = Alignment.Top
        ) { page ->
            when (page) {
                0 -> SuccessScoreOverview(
                    percentage = uiState.successRate,
                    statusText = stringResource(uiState.status),
                    doneCount = uiState.doneCount,
                    missedCount = uiState.missedCount,
                    xpPoints = uiState.xpPoints
                )

                1 -> TopHabitsList(
                    title = stringResource(R.string.insights_top_done),
                    icon = Icons.Rounded.EmojiEvents,
                    color = MaterialTheme.colorScheme.primary,
                    habits = uiState.topDoneHabits,
                    emptyMessage = stringResource(R.string.insights_top_done_empty)
                )

                2 -> TopHabitsList(
                    title = stringResource(R.string.insights_top_missed),
                    icon = Icons.Rounded.Block,
                    color = MaterialTheme.colorScheme.error,
                    habits = uiState.topMissedHabits,
                    emptyMessage = stringResource(R.string.insights_top_missed_empty)
                )
            }
        }
        Spacer(Modifier.height(Spacing.large))
        PageIndicator(pageCount = pagerState.pageCount, currentPage = pagerState.currentPage)
    }
}
