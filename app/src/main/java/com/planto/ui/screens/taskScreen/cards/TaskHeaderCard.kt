package com.planto.ui.screens.taskScreen.cards

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Category
import androidx.compose.material.icons.outlined.KeyboardArrowDown
import androidx.compose.material.icons.outlined.Work
import androidx.compose.material3.AssistChip
import androidx.compose.material3.AssistChipDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.planto.R
import com.planto.data.CategoryResources
import com.planto.ui.animation.rememberAnimatedColor
import com.planto.ui.animation.rememberCompletedAlpha
import com.planto.ui.animation.taskBadgeEnterTransition
import com.planto.ui.animation.taskBadgeExitTransition
import com.planto.ui.components.task.TaskCheckBox
import com.planto.ui.model.CategoryPalette
import com.planto.ui.model.CategoryUiModel
import com.planto.ui.model.task.TaskUiModel
import com.planto.ui.model.task.TaskUrgency
import com.planto.ui.theme.PlantoTheme

@Composable
fun TaskHeaderCard(
	task: TaskUiModel,
	selectedCategory: CategoryUiModel?,
	undoVersion: Int,
	onToggleComplete: () -> Unit,
	onTitleChange: (String) -> Unit,
	onDescriptionChange: (String) -> Unit,
	onCategoryClick: () -> Unit,
	modifier: Modifier = Modifier
) {
	val titleColor by rememberAnimatedColor(
		if (task.isCompleted) MaterialTheme.colorScheme.onSurfaceVariant
		else MaterialTheme.colorScheme.onSurface
	)
	val contentAlpha by rememberCompletedAlpha(task.isCompleted)
	val categoryLabel = selectedCategory?.nameRes?.let { stringResource(it) }
		?: selectedCategory?.name?.takeIf { it.isNotBlank() }
		?: task.category?.name?.takeIf { it.isNotBlank() }
		?: if (task.category?.id == CategoryUiModel.ALL_ID) stringResource(R.string.all)
		else stringResource(R.string.category)
	val categoryIcon =
		selectedCategory?.icon ?: task.category?.icon ?: CategoryResources.getDefaultIcon
	val categoryPalette =selectedCategory?.getColorPalette()?: CategoryPalette.getPlainPalette()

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
				horizontalArrangement = Arrangement.spacedBy(12.dp)
			) {
				TaskCheckBox(
					size = 24.dp,
					toggle = task.isCompleted,
					onToggle = onToggleComplete
				)


				Box(
					modifier = Modifier
						.weight(1f)
						.alpha(contentAlpha)
				) {
					var titleText by remember(task.id, undoVersion) { mutableStateOf(task.title) }
					val titleStyle = MaterialTheme.typography.headlineSmall.copy(
						fontWeight = FontWeight.SemiBold,
						textDecoration = if (task.isCompleted) TextDecoration.LineThrough else TextDecoration.None,
						color = titleColor
					)
					BasicTextField(
						value = titleText,
						onValueChange = { newValue ->
							titleText = newValue
							onTitleChange(newValue)
						},
						textStyle = titleStyle,
						cursorBrush = SolidColor(MaterialTheme.colorScheme.primary),
						modifier = Modifier.fillMaxWidth(),
						decorationBox = { innerTextField ->
							if (titleText.isEmpty()) {
								Text(
									text = stringResource(R.string.task_title),
									style = titleStyle.copy(
										color = MaterialTheme.colorScheme.onSurfaceVariant.copy(
											alpha = 0.5f
										)
									)
								)
							}
							innerTextField()
						}
					)
				}
			}

			FlowRow(
				modifier = Modifier.fillMaxWidth(),
				horizontalArrangement = Arrangement.spacedBy(8.dp),
				verticalArrangement = Arrangement.spacedBy(8.dp),
				itemVerticalAlignment = Alignment.CenterVertically
			) {

				AssistChip(
					onClick = onCategoryClick,
					label = { Text(categoryLabel, color = categoryPalette.accent()) },
					leadingIcon = {
						Icon(
							imageVector = categoryIcon,
							contentDescription = null,
							modifier = Modifier.size(AssistChipDefaults.IconSize),
							tint = categoryPalette.accent()
						)
					},
					trailingIcon = {
						Icon(
							imageVector = Icons.Outlined.KeyboardArrowDown,
							contentDescription = null,
							modifier = Modifier.size(AssistChipDefaults.IconSize),
							tint = categoryPalette.accent()
						)
					}
				)

				if (task.urgency != TaskUrgency.None) {
					UrgencyBadge(
						urgency = task.urgency,
						isCompleted = task.isCompleted
					)
				}

				AnimatedVisibility(
					visible = task.isArchived,
					enter = taskBadgeEnterTransition(),
					exit = taskBadgeExitTransition()
				) {
					Surface(
						shape = RoundedCornerShape(8.dp),
						color = MaterialTheme.colorScheme.secondaryContainer
					) {
						Text(
							text = stringResource(R.string.archived),
							style = MaterialTheme.typography.labelMedium,
							color = MaterialTheme.colorScheme.onSecondaryContainer,
							modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
						)
					}
				}
			}

			HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))

			Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
				Text(
					text = stringResource(R.string.description),
					style = MaterialTheme.typography.labelLarge,
					color = MaterialTheme.colorScheme.onSurfaceVariant
				)
				var descriptionText by remember(
					task.id,
					undoVersion
				) { mutableStateOf(task.description) }
				val descStyle = MaterialTheme.typography.titleSmall.copy(
					color = MaterialTheme.colorScheme.onSurface
				)
				BasicTextField(
					value = descriptionText,
					onValueChange = { newValue ->
						descriptionText = newValue
						onDescriptionChange(newValue)
					},
					textStyle = descStyle,
					cursorBrush = SolidColor(MaterialTheme.colorScheme.primary),
					modifier = Modifier
						.fillMaxWidth()
						.alpha(contentAlpha),
					decorationBox = { innerTextField ->
						if (descriptionText.isEmpty()) {
							Text(
								text = stringResource(R.string.add_a_description),
								style = descStyle.copy(
									color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.6f)
								)
							)
						}
						innerTextField()
					}
				)
			}
		}
	}
}

@Composable
private fun UrgencyBadge(
	urgency: TaskUrgency,
	isCompleted: Boolean
) {
	val (targetContainer, targetContent, label) = if (isCompleted) {
		val text = when (urgency) {
			TaskUrgency.Overdue -> stringResource(R.string.overdue)
			TaskUrgency.Urgent -> stringResource(R.string.urgent)
			TaskUrgency.Normal -> stringResource(R.string.normal)
			TaskUrgency.None -> ""
		}
		Triple(
			MaterialTheme.colorScheme.surfaceVariant,
			MaterialTheme.colorScheme.onSurfaceVariant,
			text
		)
	} else {
		when (urgency) {
			TaskUrgency.Overdue -> Triple(
				MaterialTheme.colorScheme.errorContainer,
				MaterialTheme.colorScheme.onErrorContainer,
				stringResource(R.string.overdue)
			)

			TaskUrgency.Urgent -> Triple(
				MaterialTheme.colorScheme.tertiaryContainer,
				MaterialTheme.colorScheme.onTertiaryContainer,
				stringResource(R.string.urgent)
			)

			TaskUrgency.Normal -> Triple(
				MaterialTheme.colorScheme.primaryContainer,
				MaterialTheme.colorScheme.onPrimaryContainer,
				stringResource(R.string.normal)
			)

			TaskUrgency.None -> Triple(Color.Transparent, Color.Transparent, "")
		}
	}

	val containerColor by rememberAnimatedColor(targetContainer)
	val contentColor by rememberAnimatedColor(targetContent)

	if (label.isNotEmpty()) {
		Surface(
			shape = RoundedCornerShape(8.dp),
			color = containerColor
		) {
			Text(
				text = label,
				style = MaterialTheme.typography.labelMedium,
				color = contentColor,
				fontWeight = FontWeight.Medium,
				modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
			)
		}
	}
}

@Preview
@Composable
private fun TaskHeaderCardPreview() {
	PlantoTheme {
		TaskHeaderCard(
			task = TaskUiModel(
				id = 1,
				title = "Finish the Android app UI",
				description = "Update TaskDetailScreen with undo, date pickers, and animations.",
				urgency = TaskUrgency.Urgent
			),
			selectedCategory = null,
			undoVersion = 0,
			onToggleComplete = {},
			onTitleChange = {},
			onDescriptionChange = {},
			onCategoryClick = {}
		)
	}
}
