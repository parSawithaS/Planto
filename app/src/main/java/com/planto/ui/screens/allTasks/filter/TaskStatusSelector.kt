package com.planto.ui.screens.allTasks.filter

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AllOut
import androidx.compose.material.icons.outlined.RadioButtonUnchecked
import androidx.compose.material.icons.outlined.TaskAlt
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.planto.R
import com.planto.ui.model.task.TaskSectionType
import com.planto.ui.theme.PlantoTheme
import com.planto.utils.isNotNull

@Composable
fun TaskStatusSelector(
	selectedStatus: TaskSectionType,
	onStatusSelected: (TaskSectionType) -> Unit,
	modifier: Modifier = Modifier,
	activeCount: Int? = null,
	completedCount: Int? = null
) {
	Surface(
		modifier = modifier.fillMaxWidth(),
		shape = RoundedCornerShape(20.dp),
		color = MaterialTheme.colorScheme.surfaceContainerHigh,
		shadowElevation = 1.dp
	) {
		Row(
			modifier = Modifier
				.fillMaxWidth()
				.padding(5.dp)
		) {
			val options = listOf(TaskSectionType.All, TaskSectionType.Doing, TaskSectionType.Completed)
			options.forEach { status ->
				val isSelected = status == selectedStatus
				val containerColor by animateColorAsState(
					targetValue = if (isSelected) MaterialTheme.colorScheme.primary else Color.Transparent,
					animationSpec = tween(200),
					label = "statusBg"
				)
				val contentColor by animateColorAsState(
					targetValue = if (isSelected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurfaceVariant,
					animationSpec = tween(200),
					label = "statusFg"
				)

				val icon = when (status) {
					TaskSectionType.Doing -> Icons.Outlined.RadioButtonUnchecked
					TaskSectionType.Completed -> Icons.Outlined.TaskAlt
					else -> null
				}

				val label = when (status) {
					TaskSectionType.Doing -> stringResource(R.string.doing) + if (activeCount.isNotNull()) " ($activeCount)" else ""

					TaskSectionType.Completed ->  stringResource(R.string.done) + if (completedCount.isNotNull()) " ($completedCount)" else ""

					TaskSectionType.All ->
						stringResource(R.string.all) + if (activeCount.isNotNull() || completedCount.isNotNull())  " (${(completedCount ?: 0) + (activeCount ?: 0)})" else ""
					else -> ""
				}

				Row(
					modifier = Modifier
						.weight(1f)
						.height(44.dp)
						.clip(RoundedCornerShape(16.dp))
						.background(containerColor)
						.clickable { onStatusSelected(status) },
					horizontalArrangement = Arrangement.Center,
					verticalAlignment = Alignment.CenterVertically
				) {
					if (icon.isNotNull()) {
						Icon(
							imageVector = icon!!,
							contentDescription = null,
							modifier = Modifier.size(18.dp),
							tint = contentColor
						)
						Spacer(Modifier.width(4.dp))
					}
					Text(
						text = label,
						style = MaterialTheme.typography.bodyMedium,
						fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
						color = contentColor,
						maxLines = 1
					)
				}
			}
		}
	}
}

@Preview
@Composable
private fun TaskStatusSelectorPreview() {
	PlantoTheme {
		TaskStatusSelector(
			selectedStatus = TaskSectionType.All,
			onStatusSelected = {},
			activeCount = 3,
			completedCount = 5
		)
	}
}
