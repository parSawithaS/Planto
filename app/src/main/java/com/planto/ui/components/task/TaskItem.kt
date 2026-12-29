package com.planto.ui.components.task

import android.content.res.Configuration.UI_MODE_NIGHT_YES
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Archive
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Circle
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.Unarchive
import androidx.compose.material.icons.outlined.CalendarToday
import androidx.compose.material.icons.outlined.EventAvailable
import androidx.compose.material.icons.outlined.Repeat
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
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.Layout
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.dp
import com.planto.R
import com.planto.data.CategoryResources
import com.planto.ui.animation.rememberAnimatedColor
import com.planto.ui.animation.rememberCompletedAlpha
import com.planto.ui.model.CategoryPalette
import com.planto.ui.model.CategoryUiModel
import com.planto.ui.model.task.TaskUiModel
import com.planto.ui.model.task.TaskUrgency
import com.planto.ui.model.task.TaskUrgency.None
import com.planto.ui.model.task.TaskUrgency.Normal
import com.planto.ui.model.task.TaskUrgency.Overdue
import com.planto.ui.model.task.TaskUrgency.Urgent
import com.planto.ui.model.task.toSummaryString
import com.planto.ui.theme.PlantoTheme
import com.planto.ui.theme.starColor
import com.planto.utils.isNotNull
import com.planto.utils.isNull
import com.planto.utils.simpleDate.PlantoDate
import com.planto.utils.simpleDate.helpers.tomorrow
import com.planto.utils.simpleDate.isDateNone
import com.planto.utils.simpleDate.model.DateDisplayFormat
import com.planto.utils.simpleDate.toDisplayString
import kotlinx.coroutines.launch
import kotlin.math.roundToInt

sealed interface TaskItemEvent {
	data object OnCompletionToggle : TaskItemEvent
	data object OnStarToggle : TaskItemEvent
	data object OnClick : TaskItemEvent
	data object OnDelete : TaskItemEvent
	data object OnArchiveToggle : TaskItemEvent
}

@Composable
fun TaskItem(
	task: TaskUiModel,
	onEvent: (TaskItemEvent) -> Unit,
	modifier: Modifier = Modifier,
	padding: PaddingValues = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
	showFullDateMeta: Boolean = false,
	enableSwipe: Boolean = true,
	initialRevealed: Boolean = false
) {
	val scope = rememberCoroutineScope()
	val density = LocalDensity.current

	val actionWidth = 72.dp
	val revealWidth = actionWidth * 3
	val revealWidthPx = with(density) { revealWidth.toPx() }

	val initialOffset = if (initialRevealed) -revealWidthPx else 0f
	val offsetX = remember { Animatable(initialOffset) }
	val isOpen = offsetX.value < -10f

	val progress = (-offsetX.value / revealWidthPx).coerceIn(0f, 1f)

	val dragModifier = if (enableSwipe) {
		Modifier.pointerInput(revealWidthPx) {
			detectHorizontalDragGestures(
				onDragEnd = {
					scope.launch {
						val target = if (offsetX.value < -revealWidthPx / 2f) -revealWidthPx else 0f
						offsetX.animateTo(
							targetValue = target,
							animationSpec = spring(
								dampingRatio = Spring.DampingRatioLowBouncy,
								stiffness = Spring.StiffnessLow
							)
						)
					}
				},
				onDragCancel = {
					scope.launch {
						offsetX.animateTo(
							targetValue = 0f,
							animationSpec = spring(
								dampingRatio = Spring.DampingRatioLowBouncy,
								stiffness = Spring.StiffnessLow
							)
						)
					}
				},
				onHorizontalDrag = { change, dragAmount ->
					change.consume()
					scope.launch {
						val current = offsetX.value
						val target = current + dragAmount
						val clamped = when {
							target < -revealWidthPx -> -revealWidthPx + (target + revealWidthPx) * 0.2f
							target > 0f -> target * 0.2f
							else -> target
						}
						offsetX.snapTo(clamped)
					}
				}
			)
		}
	} else Modifier

	Layout(
		content = {
			// Child 0: Main task item card
			Surface(
				color = Color.Transparent,
				modifier = Modifier.pointerInput(isOpen) {
					detectTapGestures(
						onTap = {
							if (isOpen) {
								scope.launch {
									offsetX.animateTo(
										targetValue = 0f,
										animationSpec = spring(
											dampingRatio = Spring.DampingRatioLowBouncy,
											stiffness = Spring.StiffnessLow
										)
									)
								}
							} else {
								onEvent(TaskItemEvent.OnClick)
							}
						}
					)
				}
			) {
				TaskItemContent(
					task = task,
					onEvent = onEvent,
					padding = padding,
					showFullDateMeta = showFullDateMeta
				)
			}

			// Child 1: Action Menu attached immediately to the right end of the task item
			if (enableSwipe) {
				Row(
					modifier = Modifier.width(revealWidth),
					horizontalArrangement = Arrangement.spacedBy(0.dp)
				) {
					SwipeTaskAction(
						icon = if (task.isCompleted) Icons.Default.Refresh else Icons.Default.Check,
						label = if (task.isCompleted) stringResource(R.string.do_it_again) else stringResource(
							R.string.complete
						),
						containerColor = if (task.isCompleted) MaterialTheme.colorScheme.tertiaryContainer else MaterialTheme.colorScheme.primaryContainer,
						contentColor = if (task.isCompleted) MaterialTheme.colorScheme.onTertiaryContainer else MaterialTheme.colorScheme.onPrimaryContainer,
						progress = progress,
						modifier = Modifier.weight(1f),
						onClick = {
							scope.launch { offsetX.animateTo(0f) }
							onEvent(TaskItemEvent.OnCompletionToggle)
						}
					)

					SwipeTaskAction(
						icon = if (task.isArchived) Icons.Default.Unarchive else Icons.Default.Archive,
						label = if (task.isArchived) stringResource(R.string.unarchive) else stringResource(
							R.string.archive
						),
						containerColor = MaterialTheme.colorScheme.secondaryContainer,
						contentColor = MaterialTheme.colorScheme.onSecondaryContainer,
						progress = progress,
						modifier = Modifier.weight(1f),
						onClick = {
							scope.launch { offsetX.animateTo(0f) }
							onEvent(TaskItemEvent.OnArchiveToggle)
						}
					)

					SwipeTaskAction(
						icon = Icons.Default.Delete,
						label = stringResource(R.string.delete),
						containerColor = MaterialTheme.colorScheme.errorContainer,
						contentColor = MaterialTheme.colorScheme.onErrorContainer,
						progress = progress,
						modifier = Modifier.weight(1f),
						onClick = {
							scope.launch { offsetX.animateTo(0f) }
							onEvent(TaskItemEvent.OnDelete)
						}
					)
				}
			}
		},
		modifier = modifier
			.fillMaxWidth()
			.clip(RectangleShape)
			.then(dragModifier)
	) { measurables, constraints ->
		val width = constraints.maxWidth
		val taskMeasurable = measurables[0]
		val taskPlaceable = taskMeasurable.measure(
			constraints.copy(minWidth = width, maxWidth = width)
		)

		val height = taskPlaceable.height

		val actionPlaceable = if (enableSwipe && measurables.size > 1) {
			val revealWidthPxInt = revealWidth.roundToPx()
			measurables[1].measure(
				Constraints.fixed(revealWidthPxInt, height)
			)
		} else null

		layout(width, height) {
			val currentOffset = offsetX.value.roundToInt()
			taskPlaceable.placeRelative(currentOffset, 0)
			actionPlaceable?.placeRelative(width + currentOffset, 0)
		}
	}
}

@Composable
private fun TaskItemContent(
	task: TaskUiModel,
	onEvent: (TaskItemEvent) -> Unit,
	padding: PaddingValues,
	showFullDateMeta: Boolean
) {
	val targetDateColor = when {
		task.isCompleted -> MaterialTheme.colorScheme.onSurfaceVariant
		task.urgency == Overdue -> MaterialTheme.colorScheme.error
		task.urgency == Urgent -> MaterialTheme.colorScheme.primary
		else -> MaterialTheme.colorScheme.onSurfaceVariant
	}
	val dateColor by rememberAnimatedColor(targetDateColor)
	val titleColor by rememberAnimatedColor(
		if (task.isCompleted) MaterialTheme.colorScheme.onSurfaceVariant
		else MaterialTheme.colorScheme.onSurface
	)
	val starTint by rememberAnimatedColor(
		if (task.isStarred && !task.isCompleted) starColor
		else MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f)
	)
	val contentAlpha by rememberCompletedAlpha(task.isCompleted)
	val mutedColor = MaterialTheme.colorScheme.onSurfaceVariant

	Column(
		modifier = Modifier
			.padding(padding)
			.alpha(contentAlpha),
	) {
		Row(
			verticalAlignment = Alignment.CenterVertically,
		) {
			TaskCheckBox(
				toggle = task.isCompleted,
				onToggle = { onEvent(TaskItemEvent.OnCompletionToggle) }
			)
			Spacer(modifier = Modifier.width(8.dp))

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

			IconButton(
				onClick = { onEvent(TaskItemEvent.OnStarToggle) },
				modifier = Modifier.size(28.dp)
			) {
				Icon(
					imageVector = if (task.isStarred) Icons.Default.Star else Icons.Outlined.StarBorder,
					contentDescription = stringResource(R.string.task_star),
					tint = starTint,
					modifier = Modifier.size(20.dp)
				)
			}
		}

		if (task.description.isNotEmpty()) {
			Text(
				text = task.description,
				style = MaterialTheme.typography.bodyMedium,
				color = mutedColor,
				maxLines = 1,
				overflow = TextOverflow.Ellipsis,
				modifier = Modifier.padding(start = 2.dp, end = 8.dp)
			)
			Spacer(Modifier.height(4.dp))

		}
		Spacer(Modifier.height(4.dp))


		if (task.anyValidMeta) {
			FlowRow(
				horizontalArrangement = Arrangement.spacedBy(10.dp),
				verticalArrangement = Arrangement.spacedBy(4.dp),
				itemVerticalAlignment = Alignment.CenterVertically,
				modifier = Modifier.padding(start = 2.dp)
			) {
				if (task.category.isNotNull() && (!task.category?.name.isNullOrEmpty() || task.category?.nameRes.isNotNull())) {
					val palette = task.category!!.getColorPalette() ?: CategoryPalette.getPlainPalette()
					val label = if (task.category.nameRes.isNotNull()) {
						stringResource(task.category.nameRes!!)
					} else {
						task.category.name
					}
					Row(
						verticalAlignment = Alignment.CenterVertically,
						horizontalArrangement = Arrangement.spacedBy(4.dp)
					) {
						Icon(
							imageVector = task.category.icon ?: Icons.Default.Circle,
							contentDescription = null,
							tint = if (task.isCompleted) mutedColor else palette.accent(),
							modifier = if (task.category.icon == null) Modifier.size(10.dp) else Modifier.size(18.dp)
						)
						Text(
							text = label,
							style = MaterialTheme.typography.bodyMedium,
							color = if (task.isCompleted) mutedColor else palette.accent(),
							maxLines = 1,
							overflow = TextOverflow.Ellipsis
						)
					}
				}

				if (task.anyValidDate || task.isRepeating) {
					val primaryDateLabel = if (!showFullDateMeta) {
						when {
							task.isCompleted -> task.completedDateLabel(DateDisplayFormat.NORMAL_RELATIVE)
							!task.dueDate.isDateNone() -> task.dueDate.toDisplayString(DateDisplayFormat.NORMAL_RELATIVE)
							else -> null
						}
					} else {
						when {
							task.isCompleted && !task.completedDate.isDateNone() ->
								task.completedDateLabel(DateDisplayFormat.NORMAL_RELATIVE)
							!task.dueDate.isDateNone() ->
								task.dueDateLabel(DateDisplayFormat.NORMAL_RELATIVE)
							else -> null
						}
					}

					if (primaryDateLabel != null) {
						TaskMetaItem(
							icon = if (task.isCompleted) Icons.Outlined.EventAvailable else Icons.Outlined.CalendarToday,
							label = primaryDateLabel,
							tint = dateColor
						)
					}

					if (task.isRepeating) {
						val summary = task.recurrence.toSummaryString()
						TaskMetaItem(
							icon = Icons.Outlined.Repeat,
							label = summary,
							tint = if (task.isCompleted) mutedColor else dateColor,
							iconContentDescription = summary
						)
					}
				}

			}
		}
	}
}

@Composable
private fun UrgencyBadge(urgency: TaskUrgency, modifier: Modifier = Modifier) {
	val urgencyContainerColor = when (urgency) {
		Overdue -> MaterialTheme.colorScheme.errorContainer
		Normal -> MaterialTheme.colorScheme.primaryContainer
		Urgent -> MaterialTheme.colorScheme.tertiaryContainer
		None -> MaterialTheme.colorScheme.surfaceContainer
	}

	val urgencyTextColor = when (urgency) {
		Overdue -> MaterialTheme.colorScheme.onErrorContainer
		Normal -> MaterialTheme.colorScheme.onPrimaryContainer
		Urgent -> MaterialTheme.colorScheme.onTertiaryContainer
		None -> MaterialTheme.colorScheme.onSurface
	}

	Card(
		modifier = modifier, colors = CardDefaults.cardColors(
			urgencyContainerColor
		), shape = RoundedCornerShape(5.dp)
	) {
		Text(
			stringResource(urgency.toStringResource()),
			color = urgencyTextColor,
			style = MaterialTheme.typography.bodySmall,
			modifier = Modifier.padding(vertical = 3.dp, horizontal = 3.dp)
		)
	}
}

@Composable
private fun TaskMetaItem(
	icon: ImageVector?,
	label: String,
	tint: Color,
	modifier: Modifier = Modifier,
	fontStyle: FontStyle = FontStyle.Normal,
	maxLines: Int = 1,
	iconPadding: PaddingValues = PaddingValues(),
	iconContentDescription: String? = null
) {

	Row(
		modifier = modifier,
		verticalAlignment = Alignment.CenterVertically,
		horizontalArrangement = Arrangement.spacedBy(5.dp),
	) {
		if (icon.isNotNull()) Icon(
			imageVector = icon!!,
			contentDescription = iconContentDescription,
			tint = tint,
			modifier = Modifier
				.size(15.dp)
				.padding(iconPadding)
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

@Composable
private fun SwipeTaskAction(
	icon: ImageVector,
	label: String,
	containerColor: Color,
	contentColor: Color,
	progress: Float,
	modifier: Modifier = Modifier,
	onClick: () -> Unit
) {
	Surface(
		onClick = onClick,
		modifier = modifier.fillMaxHeight(),
		color = containerColor.copy(0.45f),
		contentColor = contentColor,
		shape = RectangleShape
	) {
		Column(
			modifier = Modifier
				.padding(horizontal = 4.dp, vertical = 8.dp)
				.graphicsLayer {
					alpha = (progress * 1.5f).coerceIn(0f, 1f)
					scaleX = 0.75f + (progress * 0.25f).coerceIn(0f, 0.25f)
					scaleY = 0.75f + (progress * 0.25f).coerceIn(0f, 0.25f)
				},
			horizontalAlignment = Alignment.CenterHorizontally,
			verticalArrangement = Arrangement.Center
		) {
			Icon(
				imageVector = icon,
				contentDescription = label,
				modifier = Modifier.size(20.dp)
			)
			Spacer(Modifier.height(4.dp))
			Text(
				text = label,
				style = MaterialTheme.typography.labelSmall,
				maxLines = 1,
				overflow = TextOverflow.Ellipsis
			)
		}
	}
}

@Preview(name = "Closed State", showBackground = true, uiMode = UI_MODE_NIGHT_YES)
@Composable
private fun PreviewClosed() {
	val task = TaskUiModel(
		1,
		"Test",
		"Teset desfdsfjkshdklf",
		category = CategoryUiModel(1, "category"),
		dueDate = PlantoDate.NormalDate(tomorrow),
	)
	PlantoTheme {
		Column(
			verticalArrangement = Arrangement.spacedBy(16.dp),
			modifier = Modifier.padding(16.dp)
		) {
			TaskItem(
				task = task,
				onEvent = {}
			)
		}
	}
}

@Preview(name = "Revealed State", showBackground = true, uiMode = UI_MODE_NIGHT_YES)
@Composable
private fun PreviewRevealed() {
	val task = TaskUiModel(1, "Test")
	PlantoTheme {
		Column(
			verticalArrangement = Arrangement.spacedBy(16.dp),
			modifier = Modifier.padding(16.dp)
		) {
			TaskItem(
				task = task,
				onEvent = {},
				initialRevealed = true
			)
		}
	}
}
