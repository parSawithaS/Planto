package com.planto.ui.animation

import androidx.compose.animation.EnterTransition
import androidx.compose.animation.ExitTransition
import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.slideOutHorizontally

private const val ENTER_DURATION_MS = 300
private const val EXIT_DURATION_MS = 250

// Easing curves for cohesive enter and exit feel
private val EnterEasing = CubicBezierEasing(0.2f, 0.0f, 0.0f, 1.0f)
private val ExitEasing = CubicBezierEasing(0.4f, 0.0f, 1.0f, 1.0f)


// ------------------ Screen transitions ------------------
fun navigationEnterTransition(): EnterTransition = slideInHorizontally(
	initialOffsetX = { fullWidth -> (fullWidth * 0.3f).toInt() },
	animationSpec = tween(durationMillis = ENTER_DURATION_MS, easing = EnterEasing)
) + fadeIn(
	animationSpec = tween(durationMillis = ENTER_DURATION_MS, easing = EnterEasing)
)

fun navigationExitTransition(): ExitTransition = slideOutHorizontally(
	targetOffsetX = { fullWidth -> (-fullWidth * 0.2f).toInt() },
	animationSpec = tween(durationMillis = EXIT_DURATION_MS, easing = ExitEasing)
) + fadeOut(
	animationSpec = tween(durationMillis = EXIT_DURATION_MS, easing = ExitEasing)
)

fun navigationPopEnterTransition(): EnterTransition = slideInHorizontally(
	initialOffsetX = { fullWidth -> (-fullWidth * 0.2f).toInt() },
	animationSpec = tween(durationMillis = ENTER_DURATION_MS, easing = EnterEasing)
) + fadeIn(
	animationSpec = tween(durationMillis = ENTER_DURATION_MS, easing = EnterEasing)
)

fun navigationPopExitTransition(): ExitTransition = slideOutHorizontally(
	targetOffsetX = { fullWidth -> (fullWidth * 0.3f).toInt() },
	animationSpec = tween(durationMillis = EXIT_DURATION_MS, easing = ExitEasing)
) + fadeOut(
	animationSpec = tween(durationMillis = EXIT_DURATION_MS, easing = ExitEasing)
)


// ------------------ Root scaffold component transitions ------------------

fun bottomBarEnterTransition(): EnterTransition = slideInHorizontally(
	initialOffsetX = { it / 2 },
	animationSpec = tween(durationMillis = ENTER_DURATION_MS, easing = EnterEasing)
) + fadeIn(
	animationSpec = tween(durationMillis = ENTER_DURATION_MS, easing = EnterEasing)
)

fun bottomBarExitTransition(): ExitTransition = slideOutHorizontally(
	targetOffsetX = { it / 2 },
	animationSpec = tween(durationMillis = EXIT_DURATION_MS, easing = ExitEasing)
) + fadeOut(
	animationSpec = tween(durationMillis = EXIT_DURATION_MS, easing = ExitEasing)
)

fun fabEnterTransition(): EnterTransition = scaleIn(
	initialScale = 0.8f,
	animationSpec = tween(durationMillis = ENTER_DURATION_MS, easing = EnterEasing)
) + fadeIn(
	animationSpec = tween(durationMillis = ENTER_DURATION_MS, easing = EnterEasing)
)

fun fabExitTransition(): ExitTransition = scaleOut(
	targetScale = 0.8f,
	animationSpec = tween(durationMillis = EXIT_DURATION_MS, easing = ExitEasing)
) + fadeOut(
	animationSpec = tween(durationMillis = EXIT_DURATION_MS, easing = ExitEasing)
)
