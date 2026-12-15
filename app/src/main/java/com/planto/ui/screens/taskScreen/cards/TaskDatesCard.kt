package com.planto.ui.screens.taskScreen.cards

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.CalendarToday
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.EventAvailable
import androidx.compose.material.icons.outlined.Schedule
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.planto.ui.animation.rememberAnimatedColor
import com.planto.ui.animation.taskBadgeEnterTransition
import com.planto.ui.animation.taskBadgeExitTransition
import com.planto.ui.components.CustomIconButton
import com.planto.ui.model.task.TaskUiModel
import com.planto.ui.model.task.TaskUrgency
import com.planto.ui.screens.taskScreen.state.DateFieldError
import com.planto.ui.screens.taskScreen.state.DateFieldType
import com.planto.ui.theme.PlantoTheme
import com.planto.utils.date.DateDisplayFormat
import com.planto.utils.date.SimpleDate

@Composable
fun TaskDatesCard(
	task: TaskUiModel,
	dateError: DateFieldError? = null,
	onDateClick: (DateFieldType) -> Unit,
	onClearDate: (DateFieldType) -> Unit,
	modifier: Modifier = Modifier
) {
	val hasCreatedDate = task.createdDate != null && !task.createdDate.isDateNone()
	val hasDueDate = task.dueDate != null && !task.dueDate.isDateNone()
	val hasCompletedDate = task.completedDate != null && !task.completedDate.isDateNone()

	val targetDueColor = when {
		task.isCompleted -> MaterialTheme.colorScheme.onSurfaceVariant
		task.urgency == TaskUrgency.Overdue -> MaterialTheme.colorScheme.error
		else -> MaterialTheme.colorScheme.onSurface
	}
	val dueDateColor by rememberAnimatedColor(targetDueColor)

	Card(
		modifier = modifier.fillMaxWidth(),
		shape = RoundedCornerShape(20.dp),
		colors = CardDefaults.cardColors(
			containerColor = MaterialTheme.colorScheme.surfaceContainerLow
		)
	) {
		Column(
			modifier = Modifier
				.fillMaxWidth()
				.padding(20.dp),
			verticalArrangement = Arrangement.spacedBy(10.dp)
		) {
			Text(
				text = "Dates",
				style = MaterialTheme.typography.titleMedium,
				fontWeight = FontWeight.SemiBold
			)

			DateInfoRow(
				icon = Icons.Outlined.Schedule,
				label = "Created",
				value = if (hasCreatedDate) {
					task.createdDate.toDisplayString(
						DateDisplayFormat.SMART_RELATIVE,
						includeTime = true
					)
				} else {
					"Not recorded"
				},
				hasValue = hasCreatedDate,
				rowAlpha = if (dateError?.field == DateFieldType.CREATED) 1f else 0.65f,
				errorMessage = if (dateError?.field == DateFieldType.CREATED) stringResource(
					dateError.messageRes
				) else null,
				onClick = { onDateClick(DateFieldType.CREATED) },
				onClear = { onClearDate(DateFieldType.CREATED) }
			)

			HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f))

			DateInfoRow(
				icon = Icons.Outlined.CalendarToday,
				label = "Due date",
				value = if (hasDueDate) {
					task.dueDate.toDisplayString(
						DateDisplayFormat.SMART_RELATIVE,
						includeTime = true,
						lowerRelatives = task.isCompleted
					)
				} else {
					"No due date"
				},
				valueColor = dueDateColor,
				textDecoration = if (task.isCompleted && hasDueDate) TextDecoration.LineThrough else TextDecoration.None,
				hasValue = hasDueDate,
				errorMessage = if (dateError?.field == DateFieldType.DUE) stringResource(dateError.messageRes) else null,
				onClick = { onDateClick(DateFieldType.DUE) },
				onClear = { onClearDate(DateFieldType.DUE) }
			)

			HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f))

			DateInfoRow(
				icon = Icons.Outlined.EventAvailable,
				label = "Completed",
				value = if (hasCompletedDate) {
					task.completedDate.toDisplayString(
						DateDisplayFormat.SMART_RELATIVE,
						includeTime = true,
						lowerRelatives = true
					)
				} else if (task.isCompleted) {
					"Completed"
				} else {
					"Not completed yet"
				},
				hasValue = hasCompletedDate,
				errorMessage = if (dateError?.field == DateFieldType.COMPLETED) stringResource(
					dateError.messageRes
				) else null,
				onClick = { onDateClick(DateFieldType.COMPLETED) },
				onClear = { onClearDate(DateFieldType.COMPLETED) }
			)
		}
	}
}

@Composable
private fun DateInfoRow(
	icon: ImageVector,
	label: String,
	value: String,
	hasValue: Boolean,
	valueColor: Color = MaterialTheme.colorScheme.onSurface,
	textDecoration: TextDecoration = TextDecoration.None,
	rowAlpha: Float = 1f,
	errorMessage: String? = null,
	onClick: () -> Unit,
	onClear: () -> Unit
) {
	val isError = errorMessage != null
	val effectiveIconBg = if (isError) {
		MaterialTheme.colorScheme.errorContainer
	} else {
		MaterialTheme.colorScheme.surfaceContainerHigh
	}
	val effectiveIconTint = if (isError) {
		MaterialTheme.colorScheme.error
	} else {
		MaterialTheme.colorScheme.onSurfaceVariant
	}
	val effectiveLabelColor = if (isError) {
		MaterialTheme.colorScheme.error
	} else {
		MaterialTheme.colorScheme.onSurfaceVariant
	}
	val effectiveValueColor = if (isError) {
		MaterialTheme.colorScheme.error
	} else {
		valueColor
	}

	Column(modifier = Modifier.fillMaxWidth()) {
		Row(
			modifier = Modifier
				.fillMaxWidth()
				.clip(RoundedCornerShape(12.dp))
				.clickable(onClick = onClick)
				.padding(vertical = 4.dp)
				.alpha(rowAlpha),
			verticalAlignment = Alignment.CenterVertically,
			horizontalArrangement = Arrangement.SpaceBetween
		) {
			Row(
				verticalAlignment = Alignment.CenterVertically,
				horizontalArrangement = Arrangement.spacedBy(6.dp)
			) {

				Icon(
					imageVector = icon,
					contentDescription = null,
					tint = effectiveIconTint,
					modifier = Modifier.size(20.dp)
				)

				Text(
					text = label,
					style = MaterialTheme.typography.bodyLarge,
					color = effectiveLabelColor
				)
			}

			Row(
				verticalAlignment = Alignment.CenterVertically,
				horizontalArrangement = Arrangement.spacedBy(4.dp)
			) {
				Text(
					text = value,
					style = MaterialTheme.typography.bodyLarge,
					color = effectiveValueColor,
					textDecoration = textDecoration,
					maxLines = 1,
					overflow = TextOverflow.Ellipsis
				)

				AnimatedVisibility(
					visible = hasValue,
					enter = taskBadgeEnterTransition(),
					exit = taskBadgeExitTransition()
				) {
					CustomIconButton(
						imageVector = Icons.Outlined.Close,
						contentDescription = null,
						clickableArea = 4.dp,
						tint = if (isError) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.onSurfaceVariant,
						modifier = Modifier.size(24.dp),
						onClick = onClear
					)
				}
			}
		}

		AnimatedVisibility(visible = isError) {
			Text(
				text = errorMessage.orEmpty(),
				style = MaterialTheme.typography.bodySmall,
				color = MaterialTheme.colorScheme.error,
				modifier = Modifier.padding(start = 48.dp, top = 4.dp)
			)
		}
	}
}

@Preview
@Composable
private fun TaskDatesCardPreview() {
	PlantoTheme {
		TaskDatesCard(
			task = TaskUiModel(
				id = 1,
				title = "Sample Task",
				createdDate = SimpleDate.yesterday,
				dueDate = SimpleDate.tomorrow,
				isCompleted = false
			),
			onDateClick = {},
			onClearDate = {}
		)
	}
}
