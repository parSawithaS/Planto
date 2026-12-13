package com.planto.ui.screens.taskScreen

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
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.planto.R
import com.planto.ui.components.CustomTopBar
import com.planto.ui.screens.UiEffect

@Composable
fun TaskDetailScreen(
	taskId: Int?,
	modifier: Modifier = Modifier,
	popBackStack: () -> Unit
) {
	Column(
		modifier = modifier
			.fillMaxSize()
			.padding(16.dp),
		verticalArrangement = Arrangement.spacedBy(16.dp)
	) {
		CustomTopBar("", homeButton = true, homeAction = popBackStack)

		Card(
			modifier = Modifier.fillMaxWidth(),
			shape = RoundedCornerShape(16.dp),
			colors = CardDefaults.cardColors(
				containerColor = MaterialTheme.colorScheme.surfaceContainerLow
			)
		) {
			Column(
				modifier = Modifier
					.fillMaxWidth()
					.padding(20.dp)
			) {
				Text(
					text = stringResource(R.string.task_description_label),
					style = MaterialTheme.typography.titleMedium,
					fontWeight = FontWeight.SemiBold
				)
				Spacer(modifier = Modifier.height(8.dp))
				Text(
					text = if (taskId != null) "Task #$taskId" else "Task Details",
					style = MaterialTheme.typography.bodyLarge,
					color = MaterialTheme.colorScheme.onSurfaceVariant
				)
			}
		}
	}
}
