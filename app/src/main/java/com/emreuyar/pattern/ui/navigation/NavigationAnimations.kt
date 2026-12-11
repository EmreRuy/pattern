package com.emreuyar.pattern.ui.navigation

import androidx.compose.animation.AnimatedContentTransitionScope
import androidx.compose.animation.EnterTransition
import androidx.compose.animation.ExitTransition
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.FiniteAnimationSpec
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut

/*
 * Only the upper one of two pages is animated: it appears over the page below when it is opened and
 * disappears from it when it is closed. The page below stays opaque, so that the empty background
 * never shines through. This requires every page to draw its own background.
 */

private const val PageDurationMillis = 300
private const val TabDurationMillis = 200
private const val PageScale = 0.92f

private fun <T> pageSpec(): FiniteAnimationSpec<T> = tween(PageDurationMillis, easing = FastOutSlowInEasing)
private fun <T> tabSpec(): FiniteAnimationSpec<T> = tween(TabDurationMillis, easing = FastOutSlowInEasing)

fun pageOpen(): EnterTransition = fadeIn(pageSpec()) + scaleIn(pageSpec(), initialScale = PageScale)

fun pageClose(): ExitTransition = fadeOut(pageSpec()) + scaleOut(pageSpec(), targetScale = PageScale)

/** Without scaling, so that the bars shared by the tabs do not move. */
fun tabOpen(): EnterTransition = fadeIn(tabSpec())

fun tabClose(): ExitTransition = fadeOut(tabSpec())

fun AnimatedContentTransitionScope<*>.sheetOpen(): EnterTransition =
    slideIntoContainer(AnimatedContentTransitionScope.SlideDirection.Up, pageSpec())

fun AnimatedContentTransitionScope<*>.sheetClose(): ExitTransition =
    slideOutOfContainer(AnimatedContentTransitionScope.SlideDirection.Down, pageSpec())
