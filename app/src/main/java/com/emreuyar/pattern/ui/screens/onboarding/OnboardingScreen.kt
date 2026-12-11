package com.emreuyar.pattern.ui.screens.onboarding

import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.LocalFireDepartment
import androidx.compose.material.icons.rounded.NightsStay
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.emreuyar.pattern.R
import com.emreuyar.pattern.domain.experience.ExperienceUtils
import com.emreuyar.pattern.ui.components.HabitProgressCard
import com.emreuyar.pattern.ui.components.LargeButton
import com.emreuyar.pattern.ui.components.PageIndicator
import com.emreuyar.pattern.ui.theme.AppTheme
import com.emreuyar.pattern.ui.theme.Spacing
import com.emreuyar.pattern.ui.theme.supportingText
import kotlinx.coroutines.launch

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun OnboardingScreen(
    onFinish: () -> Unit
) {
    val pages = listOf(
        OnboardingPage.Identity,
        OnboardingPage.Mastery,
        OnboardingPage.Discipline
    )
    val pagerState = rememberPagerState(pageCount = { pages.size })
    val scope = rememberCoroutineScope()

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        // Subtle ambient gradient for premium feel
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.radialGradient(
                        colors = listOf(
                            MaterialTheme.colorScheme.primary.copy(alpha = 0.08f),
                            Color.Transparent
                        ),
                        radius = 2000f
                    )
                )
        )

        Column(modifier = Modifier.fillMaxSize()) {
            HorizontalPager(
                state = pagerState,
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth(),
                // Snap settings for "snappier" feeling
                pageSpacing = Spacing.large
            ) { position ->
                OnboardingPagerItem(page = pages[position], isVisible = pagerState.currentPage == position)
            }

            // Bottom Navigation
            Column(
                modifier = Modifier
                    .navigationBarsPadding()
                    .padding(Spacing.extraLarge),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(Spacing.extraLarge)
            ) {
                PageIndicator(pageCount = pages.size, currentPage = pagerState.currentPage)

                val isLastPage = pagerState.currentPage == pages.lastIndex
                LargeButton(
                    text = stringResource(
                        if (isLastPage) R.string.onboarding_btn_start else R.string.onboarding_btn_next
                    ),
                    onClick = {
                        if (isLastPage) {
                            onFinish()
                        } else {
                            scope.launch {
                                pagerState.animateScrollToPage(
                                    pagerState.currentPage + 1,
                                    animationSpec = tween(500, easing = FastOutSlowInEasing)
                                )
                            }
                        }
                    }
                )
            }
        }

        // Top Skip Button - Minimalist
        if (pagerState.currentPage < pages.size - 1) {
            TextButton(
                onClick = onFinish,
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .statusBarsPadding()
                    .padding(Spacing.small)
            ) {
                Text(
                    text = stringResource(R.string.onboarding_btn_skip),
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.4f)
                )
            }
        }
    }
}

@Composable
fun OnboardingPagerItem(page: OnboardingPage, isVisible: Boolean) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(Spacing.huge),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        // Visual Area with entry animation
        Box(
            modifier = Modifier
                .weight(1.2f)
                .fillMaxWidth(),
            contentAlignment = Alignment.Center
        ) {
            this@Column.AnimatedVisibility(
                visible = isVisible,
                enter = fadeIn(tween(600)) + scaleIn(tween(600, easing = BackOut)),
                exit = fadeOut(tween(300))
            ) {
                when (page) {
                    OnboardingPage.Identity -> IdentityVisual()
                    OnboardingPage.Mastery -> MasteryVisual()
                    OnboardingPage.Discipline -> DisciplineVisual()
                }
            }
        }

        // Text Area - Taking inspiration from HabitProgressCard labels
        Column(
            modifier = Modifier.weight(1f),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Top
        ) {
            Text(
                text = stringResource(page.headline),
                style = MaterialTheme.typography.displaySmall,
                textAlign = TextAlign.Center,
                color = MaterialTheme.colorScheme.onBackground
            )

            Spacer(modifier = Modifier.height(Spacing.large))

            Text(
                text = stringResource(page.support),
                style = MaterialTheme.typography.bodyLarge,
                textAlign = TextAlign.Center,
                color = MaterialTheme.colorScheme.supportingText
            )
        }
    }
}

@Composable
fun IdentityVisual() {
    val infiniteTransition = rememberInfiniteTransition(label = "pulse")
    val scale by infiniteTransition.animateFloat(
        initialValue = 1f,
        targetValue = 1.05f,
        animationSpec = infiniteRepeatable(
            animation = tween(2500, easing = EaseInOutSine),
            repeatMode = RepeatMode.Reverse
        ),
        label = "scale"
    )

    Surface(
        modifier = Modifier
            .size(180.dp)
            .scale(scale),
        shape = MaterialTheme.shapes.extraLarge,
        color = AppTheme.extendedColors.card,
    ) {
        //Patterns Logo will be here maybe I Don't know yet
        Box(contentAlignment = Alignment.Center) {
            Icon(
                imageVector = Icons.Default.LocalFireDepartment,
                contentDescription = null,
                modifier = Modifier.size(72.dp),
                tint = MaterialTheme.colorScheme.primary
            )
        }
    }
}

@Composable
fun MasteryVisual() {
    val levelInfo = remember { ExperienceUtils.getLevelInfo(totalXP = 1250) }

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .scale(0.9f)
    ) {
        HabitProgressCard(
            levelInfo = levelInfo,
            accentColor = MaterialTheme.colorScheme.primary
        )
    }
}

@Composable
fun DisciplineVisual() {
    Surface(
        modifier = Modifier.size(240.dp, 100.dp),
        shape = MaterialTheme.shapes.extraLarge,
        color = AppTheme.extendedColors.card,
        shadowElevation = 0.dp,
    ) {
        Row(
            modifier = Modifier.padding(Spacing.content),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(Spacing.large)
        ) {
            Surface(
                modifier = Modifier.size(52.dp),
                shape = CircleShape,
                color = MaterialTheme.colorScheme.primary
            ) {
                Icon(
                    Icons.Rounded.NightsStay,
                    contentDescription = null,
                    modifier = Modifier.padding(Spacing.medium),
                    tint = MaterialTheme.colorScheme.onPrimary
                )
            }
            Column(verticalArrangement = Arrangement.spacedBy(Spacing.small)) {
                Box(
                    modifier = Modifier
                        .size(120.dp, 14.dp)
                        .clip(CircleShape)
                        .background(MaterialTheme.colorScheme.onSurface.copy(alpha = 0.1f))
                )
                Box(
                    modifier = Modifier
                        .size(80.dp, 10.dp)
                        .clip(CircleShape)
                        .background(MaterialTheme.colorScheme.onSurface.copy(alpha = 0.05f))
                )
            }
        }
    }
}

sealed class OnboardingPage(
    val headline: Int,
    val support: Int
) {
    data object Identity : OnboardingPage(R.string.onboarding_1_headline, R.string.onboarding_1_support)
    data object Mastery : OnboardingPage(R.string.onboarding_2_headline, R.string.onboarding_2_support)
    data object Discipline : OnboardingPage(R.string.onboarding_3_headline, R.string.onboarding_3_support)
}

val BackOut = Easing { fraction ->
    val s = 1.70158f
    val f = fraction - 1.0f
    f * f * ((s + 1.0f) * f + s) + 1.0f
}
