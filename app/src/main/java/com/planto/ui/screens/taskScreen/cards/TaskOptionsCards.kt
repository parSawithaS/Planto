package com.planto.ui.screens.taskScreen.cards

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.Checklist
import androidx.compose.material.icons.outlined.NotificationsNone
import androidx.compose.material.icons.outlined.Repeat
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.planto.R
import com.planto.domain.recurrence.Recurrence
import com.planto.ui.model.task.toSummaryString
import com.planto.ui.theme.PlantoTheme

@Composable
fun TaskSubtasksCard(
	onAddSubtaskClick: () -> Unit,
	modifier: Modifier = Modifier
) {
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
			verticalArrangement = Arrangement.spacedBy(12.dp)
		) {
			Row(
				modifier = Modifier.fillMaxWidth(),
				verticalAlignment = Alignment.CenterVertically,
				horizontalArrangement = Arrangement.SpaceBetween
			) {
				Row(
					verticalAlignment = Alignment.CenterVertically,
					horizontalArrangement = Arrangement.spacedBy(8.dp)
				) {
					Icon(
						imageVector = Icons.Outlined.Checklist,
						contentDescription = null,
						tint = MaterialTheme.colorScheme.primary
					)
					Text(
						text = stringResource(R.string.subtasks),
						style = MaterialTheme.typography.titleMedium,
						fontWeight = FontWeight.SemiBold
					)
				}

				TextButton(onClick = onAddSubtaskClick) {
					Icon(
						imageVector = Icons.Outlined.Add,
						contentDescription = null,
						modifier = Modifier.size(18.dp)
					)
					Spacer(modifier = Modifier.width(4.dp))
					Text(stringResource(R.string.add))
				}
			}

			Text(
				text = stringResource(R.string.no_subtasks_yet_break_this_task_down_into_smaller_steps),
				style = MaterialTheme.typography.bodyLarge,
				color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.75f)
			)
		}
	}
}

@Composable
fun TaskScheduleOptionsCard(
	recurrence: Recurrence?,
	onAddReminderClick: () -> Unit,
	onRepeatClick: () -> Unit,
	modifier: Modifier = Modifier
) {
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
			verticalArrangement = Arrangement.spacedBy(14.dp)
		) {
			Text(
				text = stringResource(R.string.options_label),
				style = MaterialTheme.typography.titleMedium,
				fontWeight = FontWeight.SemiBold
			)

			OptionRow(
				icon = Icons.Outlined.NotificationsNone,
				title = stringResource(R.string.reminders),
				subtitle = stringResource(R.string.no_reminder_set),
				onClick = onAddReminderClick
			)

			HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f))

			OptionRow(
				icon = Icons.Outlined.Repeat,
				title = stringResource(R.string.repeat),
				subtitle = recurrence.toSummaryString(),
				onClick = onRepeatClick
			)
		}
	}
}

@Composable
private fun OptionRow(
	icon: ImageVector,
	title: String,
	subtitle: String,
	onClick: () -> Unit
) {
	Surface(
		onClick = onClick,
		shape = RoundedCornerShape(12.dp),
		color = Color.Transparent
	) {
		Row(
			modifier = Modifier
				.fillMaxWidth()
				.padding(vertical = 4.dp),
			verticalAlignment = Alignment.CenterVertically,
			horizontalArrangement = Arrangement.SpaceBetween
		) {
			Row(
				verticalAlignment = Alignment.CenterVertically,
				horizontalArrangement = Arrangement.spacedBy(12.dp)
			) {
				Box(
					modifier = Modifier
						.size(36.dp)
						.clip(CircleShape)
						.background(MaterialTheme.colorScheme.surfaceContainerHigh),
					contentAlignment = Alignment.Center
				) {
					Icon(
						imageVector = icon,
						contentDescription = null,
						tint = MaterialTheme.colorScheme.onSurfaceVariant,
						modifier = Modifier.size(18.dp)
					)
				}
				Column {
					Text(
						text = title,
						style = MaterialTheme.typography.titleSmall,
						fontWeight = FontWeight.Medium
					)
					Text(
						text = subtitle,
						style = MaterialTheme.typography.bodyMedium,
						color = MaterialTheme.colorScheme.onSurfaceVariant
					)
				}
			}

			Icon(
				imageVector = Icons.Outlined.Add,
				contentDescription = null,
				tint = MaterialTheme.colorScheme.primary,
				modifier = Modifier.size(20.dp)
			)
		}
	}
}

@Preview
@Composable
private fun TaskOptionsCardsPreview() {
	PlantoTheme {
		Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
			TaskSubtasksCard(onAddSubtaskClick = {})
			TaskScheduleOptionsCard(recurrence = null, onAddReminderClick = {}, onRepeatClick = {})
		}
	}
}
