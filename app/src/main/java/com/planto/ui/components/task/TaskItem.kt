package com.planto.ui.components.task

import android.content.res.Configuration.UI_MODE_NIGHT_YES
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.outlined.CalendarToday
import androidx.compose.material.icons.outlined.EventAvailable
import androidx.compose.material.icons.outlined.MoreVert
import androidx.compose.material.icons.outlined.StarBorder
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.planto.sample.AllTasksSampleData
import com.planto.ui.animation.rememberAnimatedColor
import com.planto.ui.animation.rememberCompletedAlpha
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
import com.planto.utils.isNotNull

@Composable
fun TaskItem(
	task: TaskUiModel,
	onCompletionToggle: () -> Unit,
	onStarToggle: () -> Unit,
	onOptionClicked: () -> Unit,
	onClick: () -> Unit,
	modifier: Modifier = Modifier,
	padding: PaddingValues = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
	showFullDateMeta: Boolean = false,
	separatedItems: Boolean = true
) {
	val targetMetaColor =
		if (task.isCompleted) MaterialTheme.colorScheme.onSurfaceVariant else when (task.urgency) {
			Overdue -> MaterialTheme.colorScheme.error
			Normal -> MaterialTheme.colorScheme.secondary
			Urgent -> MaterialTheme.colorScheme.tertiary
			None -> MaterialTheme.colorScheme.onSurface
		}
	val metaColor by rememberAnimatedColor(targetMetaColor)
	val titleColor by rememberAnimatedColor(
		if (task.isCompleted) MaterialTheme.colorScheme.onSurfaceVariant
		else MaterialTheme.colorScheme.onSurface
	)
	val starTint by rememberAnimatedColor(
		if (task.isStarred && !task.isCompleted) starColor
		else MaterialTheme.colorScheme.onSurfaceVariant
	)
	val contentAlpha by rememberCompletedAlpha(task.isCompleted)

	Surface(
		onClick = onClick,
		modifier = modifier.fillMaxWidth(),
		shape = if (separatedItems) RoundedCornerShape(20.dp) else RectangleShape,
		color = if (separatedItems) MaterialTheme.colorScheme.surfaceContainerHighest else Color.Transparent
	) {
		Column(
			Modifier
				.padding(padding)
				.alpha(contentAlpha),
		) {
			Row(verticalAlignment = Alignment.Top) {
				TaskCheckBox(toggle = task.isCompleted, onToggle = onCompletionToggle)
				Spacer(modifier = Modifier.width(6.dp))
				Text(
					text = task.title,
					style = MaterialTheme.typography.bodyLarge,
					color = titleColor,
					textDecoration = if (task.isCompleted) {
						TextDecoration.LineThrough
					} else {
						TextDecoration.None
					},
					maxLines = 1,
					overflow = TextOverflow.Ellipsis,
					modifier = Modifier.weight(1f)
				)
				IconButton(onClick = onStarToggle, modifier = Modifier.size(20.dp)) {
					Icon(
						imageVector = if (task.isStarred) Icons.Default.Star else Icons.Outlined.StarBorder,
						contentDescription = null,
						tint = starTint,
					)
				}

				Spacer(Modifier.width(4.dp))

				IconButton(onClick = onOptionClicked, modifier = Modifier.size(22.dp)) {
					Icon(
						imageVector = Icons.Outlined.MoreVert,
						contentDescription = null,
						tint = MaterialTheme.colorScheme.onSurfaceVariant,
					)
				}
			}

			if (task.description.isNotEmpty()) {
				TaskMetaItem(
					null,
					task.description,
					MaterialTheme.colorScheme.onSurfaceVariant,
					Modifier.padding(top = 2.dp, start = 2.dp),
					maxLines = 2
				)

				Spacer(Modifier.height(2.dp))
			}



			if (task.anyValidMeta) Column(
				verticalArrangement = Arrangement.spacedBy(2.dp),
				modifier = Modifier.padding(start = 2.dp)
			) {
				Spacer(Modifier.height(2.dp))

				if (task.categoryIcon.isNotNull() && !task.categoryName.isNullOrEmpty()) TaskMetaItem(
					icon = task.categoryIcon!!,
					label = task.categoryName,
					tint = metaColor,
				)

				if (task.anyValidDate) if (!showFullDateMeta) {
					val dateLabel = when {
						task.completedDate.isNotNull() -> task.completedDateLabel(
							DateDisplayFormat.NORMAL_RELATIVE, false
						)

						task.dueDate.isNotNull() -> task.dueDateLabel(
							DateDisplayFormat.NORMAL_RELATIVE, true
						)

						else -> ""
					}

					DateMetaItem(
						dateLabel, task.takeIf { !it.isCompleted }?.urgency, metaColor = metaColor
					)
				} else {
					if (task.isCompleted && !(task.completedDate?.isDateNone() ?: true)) {
						DateMetaItem(
							task.completedDateLabel(DateDisplayFormat.NORMAL_RELATIVE, false),
							null,
							icon = Icons.Outlined.EventAvailable,
							metaColor = metaColor
						)

						if (!(task.dueDate?.isDateNone() ?: true)) DateMetaItem(
							task.dueDateLabel(DateDisplayFormat.NORMAL_RELATIVE, false),
							null,
							fontStyle = FontStyle.Italic,
							metaColor = metaColor
						)
					} else if (!(task.dueDate?.isDateNone() ?: true)) DateMetaItem(
						task.dueDateLabel(DateDisplayFormat.NORMAL_RELATIVE, true),
						null,
						metaColor = metaColor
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
	fontStyle: FontStyle = FontStyle.Normal,
	icon: ImageVector = Icons.Outlined.CalendarToday,
	metaColor: Color
) {
	val urgencyContainerColor = when (urgency) {
		Overdue -> MaterialTheme.colorScheme.errorContainer
		Normal -> MaterialTheme.colorScheme.primaryContainer
		Urgent -> MaterialTheme.colorScheme.tertiaryContainer
		None -> MaterialTheme.colorScheme.surfaceContainer
		else -> Color.Transparent
	}

	val urgencyTextColor = when (urgency) {
		Overdue -> MaterialTheme.colorScheme.onErrorContainer
		Normal -> MaterialTheme.colorScheme.onPrimaryContainer
		Urgent -> MaterialTheme.colorScheme.onTertiaryContainer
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
				), shape = RoundedCornerShape(30)
			) {
				Text(
					stringResource(urgency.toStringResource()),
					color = urgencyTextColor,
					style = MaterialTheme.typography.bodySmall,
					modifier = Modifier.padding(vertical = 3.dp, horizontal = 4.dp)
				)
			}
		}
	}
}

@Composable
private fun TaskMetaItem(
	icon: ImageVector?,
	label: String,
	tint: Color,
	modifier: Modifier = Modifier,
	fontStyle: FontStyle = FontStyle.Normal,
	maxLines: Int = 1
) {
	Row(
		modifier = modifier,
		verticalAlignment = Alignment.CenterVertically,
		horizontalArrangement = Arrangement.spacedBy(6.dp),
	) {
		if (icon.isNotNull()) Icon(
			imageVector = icon!!,
			contentDescription = null,
			modifier = Modifier.size(16.dp),
			tint = tint,
		)
		Text(
			text = label,
			style = MaterialTheme.typography.bodyMedium,
			color = tint,
			maxLines = maxLines,
			overflow = TextOverflow.Ellipsis,
			fontStyle = fontStyle
		)
	}
}

@Preview(showBackground = true, uiMode = UI_MODE_NIGHT_YES, locale = "fa")
@Composable
private fun Preview() {
	val tasks = AllTasksSampleData.tasks//listOf(TaskUiModel(1, "fdsfsd"))
	PlantoTheme {
		ConcretedTaskSection(
			TaskSectionUiModel(tasks, TaskSectionType.Today),
			{ },
			{},
			{},
			{},
			{},
			{},
			showSeeAllOption = true
		)
	}
}