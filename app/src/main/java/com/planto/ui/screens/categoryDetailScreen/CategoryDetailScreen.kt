package com.planto.ui.screens.categoryDetailScreen

import android.content.res.Configuration.UI_MODE_NIGHT_YES
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.TaskAlt
import androidx.compose.material.icons.rounded.Category
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.planto.R
import com.planto.ui.components.scaffoldItems.CustomTopBar
import com.planto.ui.components.task.TaskItem
import com.planto.ui.components.task.TaskItemEvent
import com.planto.ui.model.CategoryPalette
import com.planto.ui.model.CategoryUiModel
import com.planto.ui.model.task.TaskSectionType
import com.planto.ui.theme.PlantoTheme
import com.planto.ui.theme.errorDark

@Composable
fun CategoryDetailScreen(
	state: CategoryDetailUiState = CategoryDetailUiState(),
	onEvent: (CategoryDetailUiEvent) -> Unit = {},
	modifier: Modifier = Modifier,
	popBackStack: () -> Unit = {},
) {
	val darkTheme = isSystemInDarkTheme()
	val categoryIdStr = (state.category?.id ?: state.categoryId ?: 0).toString()
	val palette = state.category?.getColorPalette() ?: CategoryPalette.getPlainPalette()

	val containerColor = palette.container(darkTheme)
	val accentColor = palette.accent(darkTheme)
	val titleColor = palette.title(darkTheme)
	val subtitleColor = palette.subtitle(darkTheme)
	val badgeColor = palette.badge(darkTheme)

	val categoryTitle = when {
		state.isLoading -> stringResource(R.string.loading)
		state.isNotFound -> stringResource(R.string.category_not_found)
		state.category?.nameRes != null -> stringResource(state.category.nameRes)
		!state.category?.name.isNullOrEmpty() -> state.category.name
		else -> stringResource(R.string.category)
	}

	val categoryIcon = state.category?.icon ?: Icons.Rounded.Category

	Column(
		modifier = modifier
			.fillMaxSize()
			.background(MaterialTheme.colorScheme.background),
	) {
		CustomTopBar(
			title = "",
			homeButton = true,
			homeAction = popBackStack,
			modifier = Modifier.padding(horizontal = 16.dp),
		)

		LazyColumn(
			modifier = Modifier.fillMaxSize(),
			contentPadding = PaddingValues(bottom = 24.dp),
		) {
			item(key = "header_card") {
				CategoryHeaderCard(
					title = categoryTitle,
					icon = categoryIcon,
					taskCount = state.totalTaskCount,
					completedCount = state.completedTaskCount,
					progressRatio = state.progressRatio,
					isLoading = state.isLoading,
					isNotFound = state.isNotFound,
					containerColor = containerColor,
					accentColor = accentColor,
					titleColor = titleColor,
					subtitleColor = subtitleColor,
					badgeColor = badgeColor,
					modifier = Modifier
						.fillMaxWidth()
						.padding(horizontal = 16.dp, vertical = 8.dp),
				)
			}

			if (!state.isLoading && !state.isNotFound) {
				item(key = "task_tabs") {
					TaskSectionTabs(
						selectedSection = state.selectedSection,
						doingCount = state.doingTasks.size,
						completedCount = state.completedTasks.size,
						onSectionSelected = { section ->
							onEvent(CategoryDetailUiEvent.SectionSelected(section))
						},
						accentColor = accentColor,
						modifier = Modifier
							.fillMaxWidth()
							.padding(horizontal = 16.dp, vertical = 12.dp),
					)
				}

				val currentTasks = state.currentSectionTasks

				if (currentTasks.isEmpty()) {
					item(key = "empty_state") {
						EmptyTaskState(
							section = state.selectedSection,
							modifier = Modifier
								.fillMaxWidth()
								.padding(horizontal = 32.dp, vertical = 36.dp),
						)
					}
				} else {
					items(
						items = currentTasks,
						key = { "task_${it.id}" },
					) { task ->
						TaskItem(
							task = task,
							onEvent = { taskItemEvent ->
								when (taskItemEvent) {
									TaskItemEvent.OnClick -> onEvent(CategoryDetailUiEvent.TaskClicked(task.id))
									TaskItemEvent.OnCompletionToggle -> onEvent(CategoryDetailUiEvent.TaskCompletionToggled(task.id))
									TaskItemEvent.OnArchiveToggle -> onEvent(CategoryDetailUiEvent.TaskArchiveClicked(task.id))
									TaskItemEvent.OnDelete -> onEvent(CategoryDetailUiEvent.TaskDeleteClicked(true, task.id))
									TaskItemEvent.OnStarToggle -> onEvent(CategoryDetailUiEvent.TaskStarToggled(task.id))
								}
							},
							modifier = Modifier
								.padding(horizontal = 16.dp, vertical = 4.dp)
								.animateItem(),
						)
					}
				}
			}
		}
	}
}

@Composable
private fun CategoryHeaderCard(
	title: String,
	icon: ImageVector,
	taskCount: Int,
	completedCount: Int,
	progressRatio: Float,
	isLoading: Boolean,
	isNotFound: Boolean,
	containerColor: Color,
	accentColor: Color,
	titleColor: Color,
	subtitleColor: Color,
	badgeColor: Color,
	modifier: Modifier = Modifier,
) {
	Card(
		modifier = modifier,
		shape = RoundedCornerShape(28.dp),
		colors = CardDefaults.cardColors(containerColor = containerColor),
		elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
	) {
		Column(
			modifier = Modifier
				.fillMaxWidth()
				.padding(horizontal = 24.dp, vertical = 20.dp),
			horizontalAlignment = Alignment.CenterHorizontally,
		) {
			// Pushed-up Compact Category Icon Badge (No top color dots, saves space for tasks)
			Box(
				modifier = Modifier
					.size(68.dp)
					.clip(CircleShape)
					.background(badgeColor)
					.border(2.dp, accentColor.copy(alpha = 0.25f), CircleShape),
				contentAlignment = Alignment.Center,
			) {
				Icon(
					imageVector = icon,
					contentDescription = title,
					modifier = Modifier.size(36.dp),
					tint = accentColor,
				)
			}

			Spacer(modifier = Modifier.height(16.dp))

			// Title & Task Count Row ("Modern Chair" & "$69" layout style)
			Row(
				modifier = Modifier.fillMaxWidth(),
				horizontalArrangement = Arrangement.SpaceBetween,
				verticalAlignment = Alignment.CenterVertically,
			) {
				Text(
					text = title,
					style = MaterialTheme.typography.headlineSmall,
					fontWeight = FontWeight.Bold,
					color = titleColor,
					modifier = Modifier.weight(1f),
				)

				if (!isLoading && !isNotFound) {
					Surface(
						shape = RoundedCornerShape(16.dp),
						color = accentColor,
					) {
						Text(
							text = "$taskCount Tasks",
							style = MaterialTheme.typography.labelLarge,
							fontWeight = FontWeight.SemiBold,
							color = badgeColor,
							modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp),
						)
					}
				}
			}

			Spacer(modifier = Modifier.height(8.dp))

			// Subtitle & Progress
			if (!isLoading && !isNotFound) {
				Row(
					modifier = Modifier.fillMaxWidth(),
					horizontalArrangement = Arrangement.SpaceBetween,
					verticalAlignment = Alignment.CenterVertically,
				) {
					Text(
						text = "$completedCount of $taskCount completed",
						style = MaterialTheme.typography.bodyMedium,
						color = subtitleColor,
					)
					Text(
						text = "${(progressRatio * 100).toInt()}%",
						style = MaterialTheme.typography.labelLarge,
						fontWeight = FontWeight.Bold,
						color = accentColor,
					)
				}

				Spacer(modifier = Modifier.height(10.dp))

				LinearProgressIndicator(
					progress = { progressRatio },
					modifier = Modifier
						.fillMaxWidth()
						.height(8.dp)
						.clip(RoundedCornerShape(4.dp)),
					color = accentColor,
					trackColor = badgeColor,
					strokeCap = StrokeCap.Round,
				)
			} else {
				Text(
					text = if (isNotFound) "This category does not exist" else "Loading...",
					style = MaterialTheme.typography.bodyMedium,
					color = subtitleColor,
				)
			}
		}
	}
}

@Composable
private fun TaskSectionTabs(
	selectedSection: TaskSectionType,
	doingCount: Int,
	completedCount: Int,
	onSectionSelected: (TaskSectionType) -> Unit,
	accentColor: Color,
	modifier: Modifier = Modifier,
) {
	Surface(
		modifier = modifier,
		shape = RoundedCornerShape(20.dp),
		color = MaterialTheme.colorScheme.surfaceContainerLow,
	) {
		Row(
			modifier = Modifier
				.fillMaxWidth()
				.padding(4.dp),
		) {
			TaskTabChip(
				title = stringResource(R.string.section_doing),
				count = doingCount,
				isSelected = selectedSection == TaskSectionType.Doing,
				onClick = { onSectionSelected(TaskSectionType.Doing) },
				accentColor = accentColor,
				modifier = Modifier.weight(1f),
			)
			Spacer(modifier = Modifier.width(4.dp))
			TaskTabChip(
				title = stringResource(R.string.section_completed),
				count = completedCount,
				isSelected = selectedSection == TaskSectionType.Completed,
				onClick = { onSectionSelected(TaskSectionType.Completed) },
				accentColor = accentColor,
				modifier = Modifier.weight(1f),
			)
		}
	}
}

@Composable
private fun TaskTabChip(
	title: String,
	count: Int,
	isSelected: Boolean,
	onClick: () -> Unit,
	accentColor: Color,
	modifier: Modifier = Modifier,
) {
	val containerColor = if (isSelected) {
		MaterialTheme.colorScheme.surface
	} else {
		Color.Transparent
	}

	val contentColor = if (isSelected) {
		accentColor
	} else {
		MaterialTheme.colorScheme.onSurfaceVariant
	}

	Surface(
		onClick = onClick,
		modifier = modifier,
		shape = RoundedCornerShape(16.dp),
		color = containerColor,
		tonalElevation = if (isSelected) 3.dp else 0.dp,
		shadowElevation = if (isSelected) 1.dp else 0.dp,
	) {
		Row(
			modifier = Modifier
				.fillMaxWidth()
				.padding(vertical = 10.dp, horizontal = 12.dp),
			horizontalArrangement = Arrangement.Center,
			verticalAlignment = Alignment.CenterVertically,
		) {
			Text(
				text = title,
				style = MaterialTheme.typography.titleSmall,
				fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
				color = contentColor,
			)
			Spacer(modifier = Modifier.width(6.dp))
			Surface(
				shape = CircleShape,
				color = if (isSelected) accentColor.copy(alpha = 0.15f) else MaterialTheme.colorScheme.surfaceContainerHigh,
			) {
				Text(
					text = "$count",
					style = MaterialTheme.typography.labelSmall,
					fontWeight = FontWeight.Bold,
					color = contentColor,
					modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp),
				)
			}
		}
	}
}

@Composable
private fun EmptyTaskState(
	section: TaskSectionType,
	modifier: Modifier = Modifier,
) {
	Column(
		modifier = modifier,
		horizontalAlignment = Alignment.CenterHorizontally,
		verticalArrangement = Arrangement.Center,
	) {
		val icon = if (section == TaskSectionType.Completed) {
			Icons.Outlined.CheckCircle
		} else {
			Icons.Outlined.TaskAlt
		}

		val message = if (section == TaskSectionType.Completed) {
			"No completed tasks in this category yet"
		} else {
			"All caught up! No pending tasks in this category"
		}

		Icon(
			imageVector = icon,
			contentDescription = null,
			modifier = Modifier.size(56.dp),
			tint = MaterialTheme.colorScheme.outline.copy(alpha = 0.6f),
		)

		Spacer(modifier = Modifier.height(12.dp))

		Text(
			text = message,
			style = MaterialTheme.typography.bodyMedium,
			color = MaterialTheme.colorScheme.onSurfaceVariant,
			textAlign = TextAlign.Center,
		)
	}
}

@Preview(showBackground = true, showSystemUi = true, name = "Light")
@Composable
private fun CategoryDetailScreenPreview() {
	PlantoTheme(darkTheme = false) {
		Surface(color = MaterialTheme.colorScheme.background) {
			CategoryDetailScreen(
				state = CategoryDetailUiState(
					category = CategoryUiModel(id = 1, name = "Work"),
					tasks = listOf(
//						TaskUiModel(id = 1, title = "Finish project report", categoryId = 1),
//						TaskUiModel(
//							id = 2,
//							title = "Send email to team",
//							categoryId = 1,
//							isCompleted = true
//						),
					),
					isLoading = false,
				),
				popBackStack = {},
			)
		}
	}
}

@Preview(
	showBackground = true,
	showSystemUi = true,
	uiMode = UI_MODE_NIGHT_YES,
	name = "Dark",
)
@Composable
private fun CategoryDetailScreenDarkPreview() {
	PlantoTheme(darkTheme = true) {
		Surface(color = MaterialTheme.colorScheme.background) {
			CategoryDetailScreen(
				state = CategoryDetailUiState(
					category = CategoryUiModel(id = 1, name = "Work"),
					tasks = listOf(
//						TaskUiModel(id = 1, title = "Finish project report", categoryId = 1),
//						TaskUiModel(
//							id = 2,
//							title = "Send email to team",
//							categoryId = 1,
//							isCompleted = true
//						),
					),
					isLoading = false,
				),
				popBackStack = {},
			)
		}
	}
}
