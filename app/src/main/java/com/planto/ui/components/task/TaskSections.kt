package com.planto.ui.components.task

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.automirrored.outlined.EventNote
import androidx.compose.material.icons.outlined.CalendarToday
import androidx.compose.material.icons.outlined.Event
import androidx.compose.material.icons.outlined.KeyboardArrowDown
import androidx.compose.material.icons.outlined.TaskAlt
import androidx.compose.material.icons.outlined.WarningAmber
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.planto.R
import com.planto.ui.animation.rememberSectionArrowRotation
import com.planto.ui.animation.taskSectionCollapseExit
import com.planto.ui.animation.taskSectionExpandEnter
import com.planto.ui.model.CategoryUiModel
import com.planto.ui.model.task.TaskSectionType
import com.planto.ui.model.task.TaskSectionUiModel
import com.planto.utils.warningLog

// WARNING : This composable display tasks in a regular, non-lazy, column, so avoid passing it large lists of data
@Composable
fun ConcretedTaskSection(
	section: TaskSectionUiModel,
	onToggle: (TaskSectionUiModel) -> Unit,
	onHeaderOptionClicked: (TaskSectionUiModel) -> Unit,
	onCompletionToggle: (Int?) -> Unit,
	onStarToggle: (Int?) -> Unit,
	onOptionClicked: (Int?) -> Unit,
	onTaskClick: (Int?) -> Unit,
	sectionModifier: Modifier = Modifier,
	taskModifier: Modifier = Modifier,
	showFullDateMeta: Boolean = false,
	showSeeAllOption: Boolean = false,
	onSeeAllClicked: ((TaskSectionUiModel) -> Unit)? = null,
	selectedCategory: CategoryUiModel? = null
) {
	if (section.tasks.size > 10) warningLog(
		"WARNING : ConcretedTaskSection composable displays tasks in a regular, non-lazy, column, so avoid passing it large lists of data\n" + "${section.tasks.size} items was passed to it."
	)

	val (bgColor, borderColor, contentColor, sectionIcon) = when (section.type) {
		TaskSectionType.Overdue -> Quad(
			MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.15f),
			BorderStroke(1.dp, MaterialTheme.colorScheme.error.copy(alpha = 0.25f)),
			MaterialTheme.colorScheme.onErrorContainer,
			Icons.Outlined.WarningAmber
		)

		TaskSectionType.Today -> Quad(
			MaterialTheme.colorScheme.tertiaryContainer.copy(alpha = 0.15f),
			BorderStroke(1.dp, MaterialTheme.colorScheme.tertiary.copy(alpha = 0.25f)),
			MaterialTheme.colorScheme.onTertiaryContainer,
			Icons.Outlined.CalendarToday
		)

		TaskSectionType.Upcoming, TaskSectionType.Past -> Quad(
			MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.15f),
			BorderStroke(1.dp, MaterialTheme.colorScheme.secondary.copy(alpha = 0.25f)),
			MaterialTheme.colorScheme.onSecondaryContainer,
			Icons.AutoMirrored.Outlined.EventNote
		)

		TaskSectionType.NoDate -> Quad(
			MaterialTheme.colorScheme.surfaceContainerHigh.copy(alpha = 0.5f),
			BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.25f)),
			MaterialTheme.colorScheme.onSurfaceVariant,
			Icons.Outlined.Event
		)

		TaskSectionType.Completed -> Quad(
			MaterialTheme.colorScheme.surfaceContainerLow,
			BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.2f)),
			MaterialTheme.colorScheme.onSurface,
			Icons.Outlined.TaskAlt
		)

		TaskSectionType.Doing -> Quad(
			MaterialTheme.colorScheme.surfaceContainer,
			BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.2f)),
			MaterialTheme.colorScheme.onSurface,
			Icons.Outlined.Event
		)

		else -> Quad(
			MaterialTheme.colorScheme.surfaceContainer,
			BorderStroke(1.dp, MaterialTheme.colorScheme.surfaceContainerHigh),
			MaterialTheme.colorScheme.onSurface,
			Icons.Outlined.TaskAlt
		)
	}

	Surface(
		color = bgColor,
		shape = RoundedCornerShape(20.dp),
		border = borderColor,
		modifier = sectionModifier.clickable { onToggle(section) }
	) {

		Column(Modifier.padding(16.dp)) {
			TaskSectionHeader(
				section = section,
				onToggle = onToggle,
				onOptionClicked = onHeaderOptionClicked,
				contentColor = contentColor,
				sectionIcon = sectionIcon,
				selectedCategory = selectedCategory
			)

			AnimatedVisibility(
				visible = section.isExpanded,
				enter = taskSectionExpandEnter(),
				exit = taskSectionCollapseExit()
			) {
				Column {
					if (section.tasks.isEmpty()) {
						Text(
							text = stringResource(R.string.nothing_here),
							style = MaterialTheme.typography.headlineMedium,
							color = MaterialTheme.colorScheme.onSurfaceVariant,
							modifier = Modifier
								.padding(vertical = 24.dp)
								.fillMaxWidth(),
							textAlign = TextAlign.Center
						)
					} else {
						Spacer(Modifier.height(2.dp))

						section.tasks.forEachIndexed { index, task ->
							TaskItem(
								task = task,
								onCompletionToggle = { onCompletionToggle(task.id) },
								onStarToggle = { onStarToggle(task.id) },
								onOptionClicked = { onOptionClicked(task.id) },
								onClick = { onTaskClick(task.id) },
								modifier = taskModifier,
								padding = PaddingValues(top = 16.dp, bottom = 12.dp),
								separatedItems = false,
								showFullDateMeta = showFullDateMeta,
							)

							if (index + 1 < section.tasks.size) HorizontalDivider(
								color = MaterialTheme.colorScheme.surfaceContainerHighest,
							)
						}

						if (showSeeAllOption) {
							Spacer(Modifier.height(4.dp))
							Row(
								modifier = Modifier
									.fillMaxWidth()
									.clickable { onSeeAllClicked?.invoke(section) },
								horizontalArrangement = Arrangement.Center,
								verticalAlignment = Alignment.CenterVertically
							) {
								Text(
									stringResource(R.string.view_all_tasks),
									color = MaterialTheme.colorScheme.primary,
									style = MaterialTheme.typography.bodyLarge
								)
								Spacer(Modifier.width(4.dp))
								Icon(
									Icons.AutoMirrored.Default.ArrowForward, null,
									tint = MaterialTheme.colorScheme.primary
								)
							}
						}
					}
				}
			}
		}
	}
}

private data class Quad<A, B, C, D>(val first: A, val second: B, val third: C, val fourth: D)

@Composable
private fun TaskSectionHeader(
	section: TaskSectionUiModel,
	onToggle: (TaskSectionUiModel) -> Unit,
	onOptionClicked: (TaskSectionUiModel) -> Unit,
	contentColor: Color,
	sectionIcon: ImageVector,
	selectedCategory: CategoryUiModel?,
	modifier: Modifier = Modifier,
) {
	val arrowRotation = rememberSectionArrowRotation(section.isExpanded)

	Row(
		verticalAlignment = Alignment.CenterVertically,
		modifier = modifier.fillMaxWidth()
	) {
		Icon(
			imageVector = sectionIcon,
			contentDescription = null,
			modifier = Modifier.size(20.dp),
			tint = contentColor
		)
		Spacer(Modifier.width(8.dp))
		Text(
			text = section.title,
			style = MaterialTheme.typography.titleMedium,
			color = contentColor,
			fontWeight = FontWeight.SemiBold
		)
		Spacer(Modifier.width(6.dp))
		Text(
			"(",
			style = MaterialTheme.typography.bodyMedium,
			color = contentColor.copy(alpha = 0.7f),
		)
		Text(
			text = section.tasks.size.toString(),
			style = MaterialTheme.typography.bodyMedium,
			color = contentColor.copy(alpha = 0.7f),
			maxLines = 1
		)
		Text(
			")",
			style = MaterialTheme.typography.bodyMedium,
			color = contentColor.copy(alpha = 0.7f),
		)


		if (selectedCategory != null && selectedCategory.id != CategoryUiModel.ALL_ID) {
			Spacer(Modifier.width(8.dp))
			Row(
				verticalAlignment = Alignment.CenterVertically,
				modifier = Modifier
					.clip(RoundedCornerShape(6.dp))
					.background(contentColor.copy(alpha = 0.12f))
					.padding(horizontal = 6.dp, vertical = 2.dp)
			) {
				if (selectedCategory.icon != null) {
					Icon(
						imageVector = selectedCategory.icon,
						contentDescription = null,
						modifier = Modifier.size(12.dp),
						tint = MaterialTheme.colorScheme.onSurfaceVariant
					)
					Spacer(Modifier.width(4.dp))
				}
				Text(
					text = if (selectedCategory.nameRes != null) stringResource(selectedCategory.nameRes) else selectedCategory.name,
					style = MaterialTheme.typography.bodySmall,
					color = MaterialTheme.colorScheme.onSurfaceVariant,
					fontWeight = FontWeight.Medium
				)
			}
		}

		Spacer(Modifier.weight(1f))

		Icon(
			imageVector = Icons.Outlined.KeyboardArrowDown,
			contentDescription = stringResource(
				if (section.isExpanded) {
					R.string.section_collapse
				} else {
					R.string.section_expand
				}
			),
			tint = contentColor,
			modifier = Modifier
				.size(26.dp)
				.rotate(arrowRotation.value)
				.clickable { onToggle(section) }
		)
	}
}
