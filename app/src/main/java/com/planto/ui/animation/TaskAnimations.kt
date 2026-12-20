package com.planto.ui.animation

import androidx.compose.animation.EnterTransition
import androidx.compose.animation.ExitTransition
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandHorizontally
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.shrinkHorizontally
import androidx.compose.animation.shrinkVertically
import androidx.compose.runtime.Composable
import androidx.compose.runtime.State
import androidx.compose.ui.graphics.Color

private const val STATE_ANIM_DURATION_MS = 220

@Composable
fun rememberAnimatedColor(targetColor: Color): State<Color> = animateColorAsState(
	targetValue = targetColor,
	animationSpec = tween(durationMillis = STATE_ANIM_DURATION_MS),
	label = "TaskColorAnimation"
)

@Composable
fun rememberCheckBoxScale(checked: Boolean): State<Float> = animateFloatAsState(
	targetValue = if (checked) 1.0f else 0.96f,
	animationSpec = spring(
		dampingRatio = Spring.DampingRatioMediumBouncy,
		stiffness = Spring.StiffnessMedium
	),
	label = "CheckBoxScaleAnimation"
)

@Composable
fun rememberCompletedAlpha(isCompleted: Boolean): State<Float> = animateFloatAsState(
	targetValue = if (isCompleted) 0.7f else 1f,
	animationSpec = tween(durationMillis = STATE_ANIM_DURATION_MS),
	label = "CompletedAlphaAnimation"
)

fun taskCheckEnterTransition(): EnterTransition = scaleIn(
	initialScale = 0.4f,
	animationSpec = spring(
		dampingRatio = Spring.DampingRatioMediumBouncy,
		stiffness = Spring.StiffnessMedium
	)
) + fadeIn(animationSpec = tween(durationMillis = 150))

fun taskCheckExitTransition(): ExitTransition = scaleOut(
	targetScale = 0.4f,
	animationSpec = tween(durationMillis = 120)
) + fadeOut(animationSpec = tween(durationMillis = 120))

fun taskBadgeEnterTransition(): EnterTransition = fadeIn(
	animationSpec = tween(durationMillis = STATE_ANIM_DURATION_MS)
) + expandHorizontally(
	animationSpec = tween(durationMillis = STATE_ANIM_DURATION_MS)
)

fun taskBadgeExitTransition(): ExitTransition = fadeOut(
	animationSpec = tween(durationMillis = 180)
) + shrinkHorizontally(
	animationSpec = tween(durationMillis = 180)
)

@Composable
fun rememberSectionArrowRotation(isExpanded: Boolean): State<Float> = animateFloatAsState(
	targetValue = if (isExpanded) 180f else 0f,
	animationSpec = spring(
		dampingRatio = Spring.DampingRatioNoBouncy,
		stiffness = Spring.StiffnessLow
	),
	label = "SectionArrowRotationAnimation"
)

fun taskSectionExpandEnter(): EnterTransition = expandVertically(
	animationSpec = spring(
		dampingRatio = Spring.DampingRatioNoBouncy,
		stiffness = Spring.StiffnessLow
	)
)

fun taskSectionCollapseExit(): ExitTransition = shrinkVertically(
	animationSpec = spring(
		dampingRatio = Spring.DampingRatioNoBouncy,
		stiffness = Spring.StiffnessLow
	)
)