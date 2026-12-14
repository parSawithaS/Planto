package com.planto.ui.components.scaffoldItems

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.outlined.CalendarMonth
import androidx.compose.material.icons.outlined.Category
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.planto.R
import com.planto.ui.navigation.NavDest
import com.planto.ui.theme.PlantoTheme

@Composable
fun AppBottomBar(
	selectedDestination: NavDest,
	onDestinationSelected: (NavDest) -> Unit,
	modifier: Modifier = Modifier,
) {
	val bottomBarDests = listOf(NavDest.Home, NavDest.Calendar, NavDest.Category, NavDest.Settings)
	val bottomBarDests = listOf(NavDest.Home, NavDest.Calendar, NavDest.Category, NavDest.Settings)
	val bottomBarDests = listOf(NavDest.AllTasks, NavDest.Calendar, NavDest.Settings)

	Surface(
		modifier = modifier.fillMaxWidth(),
		color = MaterialTheme.colorScheme.surface,
	) {
		Column {
			HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

			Row(
				modifier = Modifier
					.fillMaxWidth()
					.navigationBarsPadding()
					.padding(vertical = 8.dp),
				horizontalArrangement = Arrangement.SpaceEvenly,
				verticalAlignment = Alignment.CenterVertically,
			) {
				bottomBarDests.forEach { destination ->
					AppBottomBarItem(
						destination = destination,
						isSelected = destination == selectedDestination,
						onClick = { onDestinationSelected(destination) },
						modifier = Modifier.weight(1f),
					)
				}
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
	val contentColor = if (isSelected) {
		MaterialTheme.colorScheme.primary
	} else {
		MaterialTheme.colorScheme.onSurfaceVariant
	}

	val icon: ImageVector = when (destination) {
		NavDest.Home -> Icons.Filled.Home
		NavDest.Calendar -> Icons.Outlined.CalendarMonth
		NavDest.Category -> Icons.Outlined.Category
		NavDest.Settings -> Icons.Outlined.Settings
		else -> return
	}

	val labelRes = when (destination) {
		NavDest.Home -> R.string.home
		NavDest.Calendar -> R.string.calendar
		NavDest.Category -> R.string.categoryscreen
		NavDest.Settings -> R.string.settings
		else -> R.string.home
	}

	Column(
		modifier = modifier
			.clickable(onClick = onClick)
			.padding(vertical = 4.dp),
		horizontalAlignment = Alignment.CenterHorizontally,
	) {
		Icon(
			imageVector = icon,
			contentDescription = stringResource(labelRes),
			modifier = Modifier.size(24.dp),
			tint = contentColor,
		)
		Spacer(modifier = Modifier.height(4.dp))
		Text(
			text = stringResource(labelRes),
			style = MaterialTheme.typography.labelSmall,
			color = contentColor,
		)
	}
}

@Preview
@Composable
private fun AppBottomBarPreview() {
	PlantoTheme {
		AppBottomBar(
			selectedDestination = NavDest.Home,
			onDestinationSelected = {}
		)
	}
}
