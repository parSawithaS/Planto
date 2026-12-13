package com.planto.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.outlined.CalendarMonth
import androidx.compose.material.icons.outlined.CalendarToday
import androidx.compose.material.icons.outlined.DoneAll
import androidx.compose.material.icons.outlined.KeyboardArrowDown
import androidx.compose.material.icons.outlined.KeyboardArrowUp
import androidx.compose.material.icons.outlined.MoreVert
import androidx.compose.material.icons.outlined.StarBorder
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.planto.R
import com.planto.sample.HomeSampleData
import com.planto.ui.model.task.TaskSectionType
import com.planto.ui.model.task.TaskSectionUiModel
import com.planto.ui.model.task.TaskUiModel
import com.planto.ui.model.task.TaskUrgency
import com.planto.ui.model.task.TaskUrgency.None
import com.planto.ui.model.task.TaskUrgency.Normal
import com.planto.ui.model.task.TaskUrgency.Overdue
import com.planto.ui.model.task.TaskUrgency.Urgent
import com.planto.ui.theme.PlantoTheme
import com.planto.ui.theme.starColor
import com.planto.utils.date.DateDisplayFormat
import com.planto.utils.date.DateDisplayFormat.RELATIVE_AGO_FUTURE
import com.planto.utils.date.DateDisplayFormat.SMART_RELATIVE
import com.planto.utils.isNotNull


@Composable
fun TaskSectionHeader(
	section: TaskSectionUiModel,
	tasksSize: Int,
	onToggle: () -> Unit,
	modifier: Modifier = Modifier,
) {
	val titleRes = when (section.type) {
		TaskSectionType.Doing -> R.string.section_doing
		TaskSectionType.Completed -> R.string.section_completed
	}

	Surface(
		onClick = onToggle,
		modifier = modifier.fillMaxWidth(),
		shape = RoundedCornerShape(20.dp),
		color = MaterialTheme.colorScheme.surfaceContainerHigh,
	) {
		Column(
			modifier = Modifier.padding(horizontal = 16.dp, vertical = 14.dp),
			horizontalAlignment = Alignment.CenterHorizontally
		) {
			Row(
				verticalAlignment = Alignment.CenterVertically,
				horizontalArrangement = Arrangement.spacedBy(12.dp),
			) {
				Text(
					text = stringResource(titleRes),
					style = MaterialTheme.typography.bodyLarge,
					color = MaterialTheme.colorScheme.onSurface,
				)

				Text(
					text = pluralStringResource(
						R.plurals.section_task_count,
						tasksSize,
						tasksSize,
					),
					style = MaterialTheme.typography.bodySmall,
					color = MaterialTheme.colorScheme.onSurfaceVariant,
					modifier = Modifier.weight(1f),
				)

				Icon(
					imageVector = if (section.isExpanded) {
						Icons.Outlined.KeyboardArrowUp
					} else {
						Icons.Outlined.KeyboardArrowDown
					}, contentDescription = stringResource(
						if (section.isExpanded) {
							R.string.section_collapse
						} else {
							R.string.section_expand
						}
					), tint = MaterialTheme.colorScheme.onSurface
				)
			}

			if (section.isExpanded && tasksSize < 1) {
				Spacer(Modifier.height(32.dp))

				Text(
					stringResource(R.string.nothing_here),
					style = MaterialTheme.typography.titleLarge
				)

				Spacer(Modifier.height(32.dp))
			}
		}

	}
}

@Composable
fun TaskItemSecondDesign(
	task: TaskUiModel,
	onCompletionToggle: () -> Unit,
	onStarToggle: () -> Unit,
	onOptionClicked: () -> Unit,
	onClick: () -> Unit,
	modifier: Modifier = Modifier,
) {
	val metaColor = when (task.urgency) {
		Overdue -> MaterialTheme.colorScheme.error
		Normal -> MaterialTheme.colorScheme.onSurface
		Urgent -> MaterialTheme.colorScheme.primary
		None -> MaterialTheme.colorScheme.onSurface
	}

	val urgencyContainerColor = when (task.urgency) {
		Overdue -> MaterialTheme.colorScheme.errorContainer
		Normal -> MaterialTheme.colorScheme.surfaceContainer
		Urgent -> MaterialTheme.colorScheme.primaryContainer
		None -> MaterialTheme.colorScheme.surfaceContainer
	}

	val urgencyTextColor = when (task.urgency) {
		Overdue -> MaterialTheme.colorScheme.onErrorContainer
		Normal -> MaterialTheme.colorScheme.onSurface
		Urgent -> MaterialTheme.colorScheme.onPrimaryContainer
		None -> MaterialTheme.colorScheme.onSurface
	}

	Surface(
		onClick = onClick, modifier = modifier.fillMaxWidth(), shape = RoundedCornerShape(20.dp)
	) {
		Row(
			modifier = Modifier.padding(10.dp),
			verticalAlignment = Alignment.CenterVertically,
		) {
			Checkbox(task.isCompleted, null, Modifier.clickable { onCompletionToggle() })

			Spacer(modifier = Modifier.width(10.dp))


			Column(
				modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)
			) {
				Text(
					text = task.title,
					style = MaterialTheme.typography.bodyLarge,
					color = if (task.isCompleted) {
						MaterialTheme.colorScheme.onSurfaceVariant
					} else {
						MaterialTheme.colorScheme.onSurface
					},
					textDecoration = if (task.isCompleted) {
						TextDecoration.LineThrough
					} else {
						TextDecoration.None
					},
					maxLines = 1,
					overflow = TextOverflow.Ellipsis,
				)
				if (task.categoryIcon.isNotNull() && !task.categoryName.isNullOrEmpty()) TaskMetaItem(
					icon = task.categoryIcon!!,
					label = task.categoryName,
					tint = metaColor,
				)

				Row(verticalAlignment = Alignment.CenterVertically) {
					if (task.dueDate.isNotNull()) TaskMetaItem(
						icon = Icons.Outlined.CalendarToday,
						label = task.dueDate!!.toDisplayString(),
						tint = metaColor,
					)

					Spacer(Modifier.width(8.dp))
					if (task.urgency != Normal && task.urgency != None) Card(
						colors = CardDefaults.cardColors(
							urgencyContainerColor
						)
					) {
						Text(
							task.urgency.toString(),
							color = urgencyTextColor,
							style = MaterialTheme.typography.bodySmall,
							modifier = Modifier.padding(6.dp, 4.dp, 6.dp, 4.dp)
						)
					}

				}

			}
			IconButton(onClick = onStarToggle, modifier = Modifier.size(32.dp)) {
				Icon(
					imageVector = if (task.isStarred) Icons.Default.Star else Icons.Outlined.StarBorder,
					contentDescription = stringResource(R.string.task_star),
					modifier = Modifier.size(20.dp),
					tint = if (task.isStarred) starColor else MaterialTheme.colorScheme.onSurfaceVariant,
				)
			}

			IconButton(onClick = onOptionClicked, modifier = Modifier.size(32.dp)) {
				Icon(
					imageVector = Icons.Outlined.MoreVert,
					contentDescription = null,
					modifier = Modifier.size(20.dp),
					tint = MaterialTheme.colorScheme.error,
				)
			}

		}
	}
}

@Composable
fun TaskItem(
	task: TaskUiModel,
	onCompletionToggle: () -> Unit,
	onStarToggle: () -> Unit,
	onOptionClicked: () -> Unit,
	onClick: () -> Unit,
	modifier: Modifier = Modifier,
	showFullDateMeta: Boolean = false
) {
	val metaColor =
		if (task.isCompleted) MaterialTheme.colorScheme.onSurfaceVariant else when (task.urgency) {
			Overdue -> MaterialTheme.colorScheme.error
			Normal -> MaterialTheme.colorScheme.onSurface
			Urgent -> MaterialTheme.colorScheme.primary
			None -> MaterialTheme.colorScheme.onSurface
		}

	Surface(
		onClick = onClick,
		modifier = modifier.fillMaxWidth(),
		shape = RoundedCornerShape(20.dp),
		color = MaterialTheme.colorScheme.surfaceContainerLow
	) {
		Column(
			Modifier.padding(16.dp, 12.dp, 16.dp, 12.dp),
			verticalArrangement = Arrangement.spacedBy(6.dp)
		) {
			Row(verticalAlignment = Alignment.CenterVertically) {
				TaskCheckBox(toggle = task.isCompleted, onToggle = onCompletionToggle)
				Spacer(modifier = Modifier.width(6.dp))
				Text(
					text = task.title,
					style = MaterialTheme.typography.bodyLarge,
					color = if (task.isCompleted) {
						MaterialTheme.colorScheme.onSurfaceVariant
					} else {
						MaterialTheme.colorScheme.onSurface
					},
					textDecoration = if (task.isCompleted) {
						TextDecoration.LineThrough
					} else {
						TextDecoration.None
					},
					maxLines = 1,
					overflow = TextOverflow.Ellipsis,
				)

				Spacer(Modifier.weight(1f))

				IconButton(onClick = onStarToggle, modifier = Modifier.size(22.dp)) {
					Icon(
						imageVector = if (task.isStarred) Icons.Default.Star else Icons.Outlined.StarBorder,
						contentDescription = stringResource(R.string.task_star),
						modifier = Modifier.size(24.dp),
						tint = if (task.isStarred && !task.isCompleted) starColor else MaterialTheme.colorScheme.onSurfaceVariant,
					)
				}
				Spacer(Modifier.width(4.dp))
				IconButton(onClick = onOptionClicked, modifier = Modifier.size(22.dp)) {
					Icon(
						imageVector = Icons.Outlined.MoreVert,
						contentDescription = null,
						modifier = Modifier.size(24.dp),
						tint = MaterialTheme.colorScheme.onSurfaceVariant,
					)
				}
			}

			if (task.anyValidMeta) Column(
				modifier = Modifier, verticalArrangement = Arrangement.spacedBy(4.dp)
			) {
				if (task.categoryIcon.isNotNull() && !task.categoryName.isNullOrEmpty()) TaskMetaItem(
					icon = task.categoryIcon!!,
					label = task.categoryName,
					tint = metaColor,
				)

				if (task.anyValidDate) if (!showFullDateMeta) {
					val dateLabel = when {
						task.completedDate.isNotNull() -> task.completedDateLabel(
							SMART_RELATIVE,
							false
						)

						task.dueDate.isNotNull() -> task.dueDateLabel(
							SMART_RELATIVE,
							true
						)

						else -> ""
					}

					DateMetaItem(dateLabel, task.takeIf { !it.isCompleted }?.urgency, metaColor)
				} else {
					if (task.isCompleted && !(task.completedDate?.isDateNone() ?: true)) {
						DateMetaItem(
							task.completedDateLabel(SMART_RELATIVE, false),
							null,
							metaColor,
							icon = Icons.Outlined.DoneAll
						)

						if (!(task.dueDate?.isDateNone() ?: true)) DateMetaItem(
							task.dueDateLabel(SMART_RELATIVE, false),
							null,
							metaColor,
							fontStyle = FontStyle.Italic
						)
					} else if (!(task.dueDate?.isDateNone() ?: true)) DateMetaItem(
						task.dueDateLabel(SMART_RELATIVE, true), null, metaColor
					)
				}
			}
		}
	}
}

@Composable
private fun DateMetaItem(
	dateLabel: String,
	urgency: TaskUrgency? = null,
	metaColor: Color,
	fontStyle: FontStyle = FontStyle.Normal,
	icon: ImageVector = Icons.Outlined.CalendarMonth
) {
	val urgencyContainerColor = when (urgency) {
		Overdue -> MaterialTheme.colorScheme.errorContainer
		Normal -> MaterialTheme.colorScheme.surfaceContainer
		Urgent -> MaterialTheme.colorScheme.primaryContainer
		None -> MaterialTheme.colorScheme.surfaceContainer
		else -> Color.Transparent
	}

	val urgencyTextColor = when (urgency) {
		Overdue -> MaterialTheme.colorScheme.onErrorContainer
		Normal -> MaterialTheme.colorScheme.onSurface
		Urgent -> MaterialTheme.colorScheme.onPrimaryContainer
		None -> MaterialTheme.colorScheme.onSurface
		else -> Color.Transparent
	}

	Row(verticalAlignment = Alignment.CenterVertically) {
		TaskMetaItem(
			icon = icon, label = dateLabel, tint = metaColor, fontStyle = fontStyle
		)

		if (urgency?.isVisibleUrgency() ?: false) {
			Spacer(Modifier.width(8.dp))
			Card(
				colors = CardDefaults.cardColors(
					urgencyContainerColor
				)
			) {
				Text(
					urgency.toString(),
					color = urgencyTextColor,
					style = MaterialTheme.typography.bodySmall,
					modifier = Modifier.padding(6.dp, 4.dp, 6.dp, 4.dp)
				)
			}
		}
	}
}

@Composable
private fun TaskMetaItem(
	icon: ImageVector,
	label: String,
	tint: Color,
	modifier: Modifier = Modifier,
	fontStyle: FontStyle = FontStyle.Normal
) {
	Row(
		modifier = modifier,
		verticalAlignment = Alignment.CenterVertically,
		horizontalArrangement = Arrangement.spacedBy(6.dp),
	) {
		Icon(
			imageVector = icon,
			contentDescription = null,
			modifier = Modifier.size(18.dp),
			tint = tint,
		)
		Text(
			text = label,
			style = MaterialTheme.typography.bodyMedium,
			color = tint,
			maxLines = 1,
			overflow = TextOverflow.Ellipsis,
			fontStyle = fontStyle
		)
	}
}

@Composable
private fun TaskCheckBox(
	size: Dp = 22.dp,
	shape: RoundedCornerShape = RoundedCornerShape(100),
	toggle: Boolean,
	onToggle: () -> Unit
) {
	val containerColor = if (toggle) MaterialTheme.colorScheme.surfaceVariant else Color.Transparent
	val borderColor =
		if (toggle) MaterialTheme.colorScheme.surfaceVariant else MaterialTheme.colorScheme.onSurface

	Box(
		modifier = Modifier
			.size(size)
			.background(containerColor, shape)
			.border(1.5.dp, borderColor, shape)
			.clickable { onToggle() },
		contentAlignment = Alignment.Center
	) {
		if (toggle) {
			Icon(
				Icons.Default.Check,
				null,
				Modifier.padding(2.dp),
				MaterialTheme.colorScheme.onSurfaceVariant
			)
		}
	}
}

@Preview(showBackground = true, showSystemUi = true)
@Composable
private fun Preview() {
	PlantoTheme {
		TaskItem(HomeSampleData.tasks[2], {}, {}, {}, {})
	}
}