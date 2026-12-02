package com.planto.ui.components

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
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.GridView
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
import androidx.compose.ui.unit.dp
import com.planto.R
import com.planto.ui.navigation.NavBottomDests

@Composable
internal fun AppBottomBar(
	selectedDestination: NavBottomDests,
	onDestinationSelected: (NavBottomDests) -> Unit,
	modifier: Modifier = Modifier,
) {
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
				NavBottomDests.entries.forEach { destination ->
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
	destination: NavBottomDests,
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
		NavBottomDests.Home -> Icons.Filled.Home
		NavBottomDests.Calendar -> Icons.Outlined.CalendarMonth
		NavBottomDests.Settings -> Icons.Outlined.Settings
	}

	val labelRes = when (destination) {
		NavBottomDests.Home -> R.string.nav_home
		NavBottomDests.Calendar -> R.string.nav_calendar
		NavBottomDests.Settings -> R.string.nav_settings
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
