package com.planto.ui.screens.settingsScreen

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material.icons.outlined.Palette
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.planto.R
import com.planto.ui.components.scaffoldItems.CustomTopBar
import com.planto.ui.theme.PlantoTheme

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsScreen(
	modifier: Modifier = Modifier
) {
	Column(
		modifier = modifier
			.fillMaxSize()
			.padding(horizontal = 16.dp),
		verticalArrangement = Arrangement.spacedBy(12.dp)
	) {
		CustomTopBar(stringResource(R.string.settings))

		SettingsItem(
			icon = Icons.Outlined.Palette,
			title = stringResource(R.string.settings),
			subtitle = "Planto Theme & Design"
		)

		SettingsItem(
			icon = Icons.Outlined.Info, title = "About Planto", subtitle = "Version 1.0.0"
		)
	}
}

@Composable
private fun SettingsItem(
	icon: ImageVector, title: String, subtitle: String, modifier: Modifier = Modifier
) {
	Card(
		modifier = modifier.fillMaxWidth(),
		shape = RoundedCornerShape(16.dp),
		colors = CardDefaults.cardColors(
			containerColor = MaterialTheme.colorScheme.surfaceContainerLow
		)
	) {
		Row(
			modifier = Modifier
				.fillMaxWidth()
				.padding(16.dp),
			verticalAlignment = Alignment.CenterVertically,
			horizontalArrangement = Arrangement.spacedBy(16.dp)
		) {
			Icon(
				imageVector = icon,
				contentDescription = null,
				tint = MaterialTheme.colorScheme.primary
			)
			Column {
				Text(
					text = title, style = MaterialTheme.typography.titleMedium
				)
				Spacer(modifier = Modifier.height(2.dp))
				Text(
					text = subtitle,
					style = MaterialTheme.typography.bodyMedium,
					color = MaterialTheme.colorScheme.onSurfaceVariant
				)
			}
		}
	}
}

@Preview
@Composable
private fun SettingsScreenPreview() {
	PlantoTheme {
		SettingsScreen()
	}
}
