package com.planto.ui.components.task

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.TaskAlt
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.planto.R
import com.planto.ui.theme.PlantoTheme
import com.planto.utils.isNotNull

@Composable
fun EmptyTaskState(
	modifier: Modifier = Modifier,
	title: String? = null,
	subtitle: String? = null,
	onAddTaskClick: (() -> Unit)? = null,
	onClearFiltersClick: (() -> Unit)? = null
) {
	Surface(
		modifier = modifier.fillMaxWidth(),
		shape = RoundedCornerShape(20.dp),
		color = MaterialTheme.colorScheme.surfaceContainerLow,
		shadowElevation = 2.dp
	) {
		Column(
			modifier = Modifier.padding(vertical = 16.dp, horizontal = 24.dp),
			horizontalAlignment = Alignment.CenterHorizontally
		) {
			Box(
				modifier = Modifier
					.size(64.dp)
					.background(
						color = MaterialTheme.colorScheme.primaryContainer, shape = CircleShape
					), contentAlignment = Alignment.Center
			) {
				Icon(
					imageVector = Icons.Outlined.TaskAlt,
					contentDescription = null,
					tint = MaterialTheme.colorScheme.onPrimaryContainer,
					modifier = Modifier.size(32.dp)
				)
			}

			Spacer(modifier = Modifier.height(16.dp))

			Text(
				text = title ?: stringResource(R.string.no_tasks_title_without_filters),
				style = MaterialTheme.typography.titleMedium,
				fontWeight = FontWeight.SemiBold,
				color = MaterialTheme.colorScheme.onSurface,
				textAlign = TextAlign.Center
			)

			Spacer(modifier = Modifier.height(8.dp))

			Text(
				text = subtitle ?: stringResource(R.string.no_tasks_subtitle_without_filters_add_true),
				style = MaterialTheme.typography.bodyMedium,
				color = MaterialTheme.colorScheme.onSurfaceVariant,
				textAlign = TextAlign.Center
			)



			if (onClearFiltersClick.isNotNull()) Spacer(modifier = Modifier.height(16.dp))

			AnimatedVisibility(onClearFiltersClick.isNotNull()) {
				Text(
					text = stringResource(R.string.clear_filters),
					style = MaterialTheme.typography.bodyLarge,
					color = MaterialTheme.colorScheme.primary,
					textDecoration = TextDecoration.Underline,
					modifier = Modifier
						.clickable { onClearFiltersClick!!() }
						.padding(8.dp))
			}


			if (onAddTaskClick.isNotNull()) Spacer(modifier = Modifier.height(12.dp))

			AnimatedVisibility(onAddTaskClick.isNotNull()) {

				Button(
					onClick = onAddTaskClick!!,
					shape = RoundedCornerShape(12.dp),
				) {
					Icon(
						imageVector = Icons.Outlined.Add,
						contentDescription = null,
						modifier = Modifier.size(22.dp)
					)
					Spacer(modifier = Modifier.size(3.dp))
					Text(
						text = stringResource(R.string.add_task),
						style = MaterialTheme.typography.bodyLarge
					)
				}
			}
		}
	}
}

@Composable
@Preview
private fun Preview() {
	PlantoTheme {
		EmptyTaskState(onAddTaskClick = {}) { }
	}
}