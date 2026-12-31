package com.planto.ui.components.scaffoldItems

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.Category
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.outlined.CalendarMonth
import androidx.compose.material.icons.outlined.Category
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.planto.R
import com.planto.ui.navigation.NavDest
import com.planto.ui.theme.PlantoTheme

@Composable
fun AppBottomBar(
	selectedDestination: NavDest,
	onDestinationSelected: (NavDest) -> Unit,
	modifier: Modifier = Modifier,
) {
	val bottomBarDests = listOf(
		NavDest.Home,
		NavDest.Calendar,
		NavDest.Category,
		NavDest.Settings
	)

	Surface(
		modifier = modifier
			.padding(horizontal = 18.dp, vertical = 8.dp)
			.navigationBarsPadding()
			.fillMaxWidth(),
		shape = RoundedCornerShape(30.dp),
		color = MaterialTheme.colorScheme.surfaceContainer,
		shadowElevation = 12.dp,
		tonalElevation = 3.dp,
		border = BorderStroke(
			1.dp,
			MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.3f)
		)
	) {
		Row(
			modifier = Modifier
				.fillMaxWidth()
				.height(70.dp)
				.padding(horizontal = 4.dp, vertical = 4.dp),
			horizontalArrangement = Arrangement.SpaceEvenly,
			verticalAlignment = Alignment.CenterVertically
		) {
			bottomBarDests.forEach { destination ->
				AppBottomBarItem(
					destination = destination,
					isSelected = destination == selectedDestination,
					onClick = { onDestinationSelected(destination) },
					modifier = Modifier.weight(1f)
				)
			}
		}
	}
}

@Composable
private fun AppBottomBarItem(
	destination: NavDest,
	isSelected: Boolean,
	onClick: () -> Unit,
	modifier: Modifier = Modifier,
) {
	val indicatorColor by animateColorAsState(
		targetValue = if (isSelected) {
			MaterialTheme.colorScheme.primaryContainer
		} else {
			Color.Transparent
		},
		animationSpec = tween(
			durationMillis = 350,
			easing = FastOutSlowInEasing
		),
		label = "indicatorColor"
	)

	val iconColor by animateColorAsState(
		targetValue = if (isSelected) {
			MaterialTheme.colorScheme.onPrimaryContainer
		} else {
			MaterialTheme.colorScheme.onSurfaceVariant
		},
		animationSpec = tween(300),
		label = "iconColor"
	)

	val textColor by animateColorAsState(
		targetValue = if (isSelected) {
			MaterialTheme.colorScheme.onPrimaryContainer
		} else {
			MaterialTheme.colorScheme.onSurfaceVariant
		},
		animationSpec = tween(300),
		label = "textColor"
	)

	val iconScale by animateFloatAsState(
		targetValue = if (isSelected) 1.12f else 1f,
		animationSpec = tween(
			durationMillis = 350,
			easing = FastOutSlowInEasing
		),
		label = "iconScale"
	)

	val icon: ImageVector = when (destination) {
		NavDest.Home -> if (isSelected) Icons.Filled.Home else Icons.Outlined.Home
		NavDest.Calendar -> if (isSelected) Icons.Filled.CalendarMonth else Icons.Outlined.CalendarMonth
		NavDest.Category -> if (isSelected) Icons.Filled.Category else Icons.Outlined.Category
		NavDest.Settings -> if (isSelected) Icons.Filled.Settings else Icons.Outlined.Settings
		else -> return
	}

	val labelRes = when (destination) {
		NavDest.Home -> R.string.home
		NavDest.Calendar -> R.string.calendar
		NavDest.Category -> R.string.category
		NavDest.Settings -> R.string.settings
		else -> R.string.home
	}

	val interactionSource = remember {
		MutableInteractionSource()
	}

	Column(
		modifier = modifier
			.height(62.dp)
			.clip(RoundedCornerShape(22.dp))
			.clickable(
				interactionSource = interactionSource,
				indication = null,
				onClick = onClick
			)
			.padding(horizontal = 1.dp, vertical = 1.dp),
		horizontalAlignment = Alignment.CenterHorizontally,
		verticalArrangement = Arrangement.Center
	) {
		Column(
			modifier = Modifier
				.clip(RoundedCornerShape(20.dp))
				.background(indicatorColor)
				.padding(
					horizontal = 17.dp,
					vertical = 7.dp
				),
			horizontalAlignment = Alignment.CenterHorizontally,
			verticalArrangement = Arrangement.spacedBy(1.dp)
		) {
			Icon(
				imageVector = icon,
				contentDescription = stringResource(labelRes),
				modifier = Modifier
					.size(25.dp)
					.graphicsLayer {
						scaleX = iconScale
						scaleY = iconScale
					},
				tint = iconColor
			)

			AnimatedVisibility(
				visible = isSelected,
				enter = fadeIn(
					animationSpec = tween(250)
				) + slideInVertically(
					animationSpec = tween(250)
				) { it / 3 },
				exit = fadeOut(
					animationSpec = tween(150)
				) + slideOutVertically(
					animationSpec = tween(150)
				) { it / 3 }
			) {
				Text(
					text = stringResource(labelRes),
					color = textColor,
					fontSize = 11.sp,
					fontWeight = FontWeight.Bold,
					maxLines = 1
				)
			}
		}
	}
}

@Preview(showSystemUi = true, showBackground = true)
@Composable
private fun AppBottomBarPreview() {
	PlantoTheme {
		Scaffold(
			bottomBar = {
				AppBottomBar(
					selectedDestination = NavDest.Home,
					onDestinationSelected = {}
				)
			}
		) { innerPadding ->
			Surface(
				modifier = Modifier.padding(innerPadding)
			) {}
		}
	}
}