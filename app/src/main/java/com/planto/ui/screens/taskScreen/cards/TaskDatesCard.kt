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
import androidx.compose.material.icons.outlined.Repeat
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.planto.R
import com.planto.ui.animation.rememberAnimatedColor
import com.planto.ui.animation.taskBadgeEnterTransition
import com.planto.ui.animation.taskBadgeExitTransition
import com.planto.ui.components.CustomIconButton
import com.planto.ui.model.task.TaskUiModel
import com.planto.ui.model.task.TaskUrgency
import com.planto.ui.model.task.toSummaryString
import com.planto.ui.screens.taskScreen.state.DateFieldType
import com.planto.ui.theme.PlantoTheme
import com.planto.utils.simpleDate.PlantoDate
import com.planto.utils.simpleDate.helpers.tomorrow
import com.planto.utils.simpleDate.helpers.yesterday
import com.planto.utils.simpleDate.isDateNone
import com.planto.utils.simpleDate.model.DateDisplayFormat
import com.planto.utils.simpleDate.toDisplayString

@Composable
fun TaskDatesCard(
	task: TaskUiModel,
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
				text = stringResource(R.string.dates),
				style = MaterialTheme.typography.titleMedium,
				fontWeight = FontWeight.SemiBold
			)

			DateInfoRow(
				icon = Icons.Outlined.Schedule,
				label = stringResource(R.string.created),
				value = if (hasCreatedDate) {
					task.createdDate.toDisplayString(
						DateDisplayFormat.SMART_RELATIVE,
						includeTime = true
					)
				} else {
					stringResource(R.string.not_recorded)
				},
				hasValue = hasCreatedDate,
				onClick = { onDateClick(DateFieldType.CREATED) },
				onClear = { onClearDate(DateFieldType.CREATED) }
			)

			HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f))

			DateInfoRow(
				icon = Icons.Outlined.CalendarToday,
				label = stringResource(R.string.due_date),
				value = if (hasDueDate) {
					task.dueDate.toDisplayString(
						DateDisplayFormat.SMART_RELATIVE,
						includeTime = true,
						lowerRelatives = task.isCompleted
					)
				} else {
					stringResource(R.string.no_due_date)
				},
				valueColor = dueDateColor,
				textDecoration = if (task.isCompleted && hasDueDate) TextDecoration.LineThrough else TextDecoration.None,
				hasValue = hasDueDate,
				supportingText = if (task.isRepeating) task.recurrence.toSummaryString() else null,
				onClick = { onDateClick(DateFieldType.DUE) },
				onClear = { onClearDate(DateFieldType.DUE) }
			)

			HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f))

			DateInfoRow(
				icon = Icons.Outlined.EventAvailable,
				label = stringResource(R.string.completed),
				value = if (hasCompletedDate) {
					task.completedDate.toDisplayString(
						DateDisplayFormat.SMART_RELATIVE,
						includeTime = true,
						lowerRelatives = true
					)
				} else if (task.isCompleted) {
					stringResource(R.string.completed)
				} else {
					stringResource(R.string.not_completed_yet)
				},
				hasValue = hasCompletedDate,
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
	supportingText: String? = null,
	onClick: () -> Unit,
	onClear: () -> Unit
) {
	Row(
		modifier = Modifier
			.fillMaxWidth()
			.clip(RoundedCornerShape(12.dp))
			.clickable(onClick = onClick)
			.padding(vertical = 4.dp),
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
				tint = MaterialTheme.colorScheme.onSurfaceVariant,
				modifier = Modifier.size(20.dp)
			)

			Column {
				Text(
					text = label,
					style = MaterialTheme.typography.bodyLarge,
					color = MaterialTheme.colorScheme.onSurfaceVariant
				)
				if (supportingText != null) {
					Row(
						verticalAlignment = Alignment.CenterVertically,
						horizontalArrangement = Arrangement.spacedBy(4.dp)
					) {
						Icon(
							imageVector = Icons.Outlined.Repeat,
							contentDescription = null,
							tint = MaterialTheme.colorScheme.primary,
							modifier = Modifier.size(14.dp)
						)
						Text(
							text = supportingText,
							style = MaterialTheme.typography.labelMedium,
							color = MaterialTheme.colorScheme.primary,
							maxLines = 1,
							overflow = TextOverflow.Ellipsis
						)
					}
				}
			}
		}

		Row(
			verticalAlignment = Alignment.CenterVertically,
			horizontalArrangement = Arrangement.spacedBy(4.dp)
		) {
			Text(
				text = value,
				style = MaterialTheme.typography.bodyLarge,
				color = valueColor,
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
					tint = MaterialTheme.colorScheme.onSurfaceVariant,
					modifier = Modifier.size(24.dp),
					onClick = onClear
				)
			}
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
				createdDate = PlantoDate.NormalDate(yesterday),
				dueDate = PlantoDate.NormalDate(tomorrow),
				isCompleted = false
			),
			onDateClick = {},
			onClearDate = {}
		)
	}
}
