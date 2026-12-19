package com.planto.ui.screens.categoryScreen

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.planto.ui.components.CustomTopBar

@Composable
fun CategoryDetailScreen(
	categoryId: Int?,
	modifier: Modifier = Modifier,
	popBackStack: () -> Unit,
) {
	Column(
		modifier = modifier
			.fillMaxSize()
			.padding(16.dp),
		verticalArrangement = Arrangement.spacedBy(16.dp),
	) {
		CustomTopBar(
			title = "",
			homeButton = true,
			homeAction = popBackStack,
		)

		Card(
			modifier = Modifier.fillMaxWidth(),
			shape = RoundedCornerShape(16.dp),
			colors = CardDefaults.cardColors(
				containerColor = MaterialTheme.colorScheme.surfaceContainerLow,
			),
		) {
			Column(
				modifier = Modifier
					.fillMaxWidth()
					.padding(20.dp),
			) {
				Text(
					text = "Category Tasks",
					style = MaterialTheme.typography.titleMedium,
					fontWeight = FontWeight.SemiBold,
				)
				Spacer(modifier = Modifier.height(8.dp))
				Text(
					text = if (categoryId != null) "Category ID: #$categoryId" else "All Categories",
					style = MaterialTheme.typography.bodyLarge,
					color = MaterialTheme.colorScheme.onSurfaceVariant,
				)
			}
		}
	}
}
