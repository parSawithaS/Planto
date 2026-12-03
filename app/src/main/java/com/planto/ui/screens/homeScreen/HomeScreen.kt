@file:OptIn(ExperimentalMaterial3Api::class)

package com.planto.ui.screens.homeScreen

import android.content.res.Configuration.UI_MODE_NIGHT_YES
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.CalendarToday
import androidx.compose.material.icons.outlined.Delete
import androidx.compose.material.icons.outlined.KeyboardArrowDown
import androidx.compose.material.icons.outlined.KeyboardArrowUp
import androidx.compose.material.icons.outlined.MoreVert
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material.icons.outlined.StarBorder
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import com.planto.R
import com.planto.sample.HomeSampleData
import com.planto.ui.components.AppBottomBar
import com.planto.ui.components.DeleteDialog
import com.planto.ui.components.TextOptionBottomSheet
import com.planto.ui.components.TextOptionUiModel
import com.planto.ui.model.CategoryUiModel
import com.planto.ui.model.TaskSectionUiModel
import com.planto.ui.model.TaskUiModel
import com.planto.ui.screens.categoryListScreen.AddCategoryBottomSheet
import com.planto.ui.screens.taskListScreen.AddTaskBottomSheet
import com.planto.ui.theme.PlantoTheme
import com.planto.ui.theme.starColor
import com.planto.ui.theme.starColorDark
import com.planto.ui.theme.starColorLight
import com.planto.util.ext.isNotNull

// ------ Screen Values ------
private val ScreenHorizontalPadding = 16.dp
private val ItemsVerticalPadding = 3.dp
private val SectionSpacing = 32.dp



// ------ Home Screen Composable ------

@Composable
fun HomeScreen(
	state: HomeUiState,
	onEvent: (HomeUiEvent) -> Unit,
	modifier: Modifier = Modifier,
) {
	ScreenEventHandler(state, onEvent)

	Scaffold(
		modifier = modifier.fillMaxSize(),
		containerColor = MaterialTheme.colorScheme.background,
		bottomBar = {
			AppBottomBar(
				selectedDestination = state.selectedDestination,
				onDestinationSelected = { onEvent(HomeUiEvent.DestinationSelected(it)) },
			)
		},
		floatingActionButton = {
			FloatingActionButton(
				onClick = { onEvent(HomeUiEvent.AddTaskClicked) },
				modifier = Modifier.size(56.dp),
				shape = RoundedCornerShape(18.dp),
				containerColor = MaterialTheme.colorScheme.primary,
				contentColor = MaterialTheme.colorScheme.onPrimary,
			) {
				Icon(
					imageVector = Icons.Filled.Add,
					contentDescription = stringResource(R.string.add_task),
					modifier = Modifier.size(28.dp),
				)
			}
		},
	) { innerPadding ->
		LazyColumn(
			modifier = Modifier
				.fillMaxSize()
				.padding(innerPadding),
			contentPadding = PaddingValues(top = 8.dp, bottom = 24.dp)
		) {
			item(key = "header") {
				HomeHeader(
					totalTaskCount = state.totalTaskCount,
					completedTaskCount = state.completedTaskCount,
					onSearchClick = { onEvent(HomeUiEvent.SearchClicked) },
					onMoreClick = { onEvent(HomeUiEvent.MoreClicked) },
					modifier = Modifier.padding(horizontal = ScreenHorizontalPadding),
				)
			}

			item { Spacer(Modifier.height(20.dp)) }

			item(key = "categories") {
				CategoryFilterRow(
					categories = state.categories,
					selectedCategoryId = state.selectedCategoryId,
					onCategorySelected = { onEvent(HomeUiEvent.CategorySelected(it)) },
					onAddCategoryClick = { onEvent(HomeUiEvent.AddCategoryClicked) },
					modifier = Modifier.padding(start = ScreenHorizontalPadding),
				)
			}

			item { Spacer(Modifier.height(24.dp)) }

			state.sections.forEachIndexed { index, section ->
				if (index > 0) {
					item(key = "gap_${section.type}") {
						Spacer(modifier = Modifier.height(SectionSpacing))
					}
				}

				item(key = "section_${section.type}") {
					TaskSectionHeader(
						section = section,
						tasksSize = state.tasksForSection(section).size,
						onToggle = { onEvent(HomeUiEvent.SectionToggled(section.type)) },
						modifier = Modifier.padding(horizontal = ScreenHorizontalPadding),
					)
				}

				item { Spacer(Modifier.height(4.dp)) }

				if (section.isExpanded) {
					items(
						items = state.tasksForSection(section), key = { "task_${it.id}" }) { task ->
						TaskItem(
							task = task,
							onCompletionToggle = {
								onEvent(HomeUiEvent.TaskCompletionToggled(task.id))
							},
							onStarToggle = { onEvent(HomeUiEvent.TaskStarToggled(task.id)) },
							onDeleteClick = { onEvent(HomeUiEvent.TaskDeleteClicked(task.id)) },
							onClick = { onEvent(HomeUiEvent.TaskClicked(task.id)) },
							modifier = Modifier.padding(
								horizontal = ScreenHorizontalPadding,
								vertical = ItemsVerticalPadding
							),
						)
					}

				}
			}
		}
	}
}

@Composable
private fun ScreenEventHandler(state: HomeUiState, onEvent: (HomeUiEvent) -> Unit) {
	if (state.addTaskState) ModalBottomSheet({ onEvent(HomeUiEvent.ScreenEventDismissed) }) {
		AddTaskBottomSheet { onEvent(HomeUiEvent.AddTask(it)) }
	}
	if (state.addCategoryState) ModalBottomSheet({ onEvent(HomeUiEvent.ScreenEventDismissed) }) {
		AddCategoryBottomSheet { onEvent(HomeUiEvent.AddCategory(it)) }
	}

	if (state.taskDeleteState.isNotNull()) Dialog({ onEvent(HomeUiEvent.ScreenEventDismissed) }) {
		DeleteDialog({ onEvent(HomeUiEvent.ScreenEventDismissed) }) { onEvent(HomeUiEvent.DeleteTask(state.taskDeleteState)) }
	}
}



// ------ Header ------

@Composable
private fun HomeHeader(
	totalTaskCount: Int,
	completedTaskCount: Int,
	onSearchClick: () -> Unit,
	onMoreClick: () -> Unit,
	modifier: Modifier = Modifier,
) {
	Row(
		modifier = modifier.fillMaxWidth(),
		verticalAlignment = Alignment.CenterVertically,
		horizontalArrangement = Arrangement.SpaceBetween,
	) {
		Column(modifier = Modifier.weight(1f)) {
			Text(
				text = stringResource(R.string.app_name),
				style = MaterialTheme.typography.headlineMedium,
				color = MaterialTheme.colorScheme.onBackground,
			)

			Spacer(Modifier.height(6.dp))

			Text(
				text = stringResource(
					R.string.tasks_summary,
					totalTaskCount,
					completedTaskCount,
				),
				style = MaterialTheme.typography.bodyMedium,
				color = MaterialTheme.colorScheme.onSurfaceVariant,
			)
		}

		Row(verticalAlignment = Alignment.CenterVertically) {
			IconButton(onClick = onSearchClick) {
				Icon(
					imageVector = Icons.Outlined.Search,
					contentDescription = stringResource(R.string.search),
					tint = MaterialTheme.colorScheme.onSurface,
				)
			}
			IconButton(onClick = onMoreClick) {
				Icon(
					imageVector = Icons.Outlined.MoreVert,
					contentDescription = stringResource(R.string.more_options),
					tint = MaterialTheme.colorScheme.onSurface,
				)
			}
		}
	}
}



// ------ Category Filter Row ------

@Composable
private fun CategoryFilterRow(
	categories: List<CategoryUiModel>,
	selectedCategoryId: Int,
	onCategorySelected: (Int) -> Unit,
	onAddCategoryClick: () -> Unit,
	modifier: Modifier = Modifier,
) {
	LazyRow(
		modifier = modifier.fillMaxWidth(),
		horizontalArrangement = Arrangement.spacedBy(8.dp),
		contentPadding = PaddingValues(end = 16.dp),
	) {
		items(items = categories, key = { it.id }) { category ->
			CategoryChip(
				category = category,
				isSelected = category.id == selectedCategoryId,
				onClick = { onCategorySelected(category.id) },
			)
		}
		item(key = "add_category") {
			AddCategoryChip(onClick = onAddCategoryClick)
		}
	}
}

@Composable
private fun CategoryChip(
	category: CategoryUiModel,
	isSelected: Boolean,
	onClick: () -> Unit,
	modifier: Modifier = Modifier,
) {
	val contentColor = if (isSelected) {
		MaterialTheme.colorScheme.onPrimary
	} else {
		MaterialTheme.colorScheme.onSurfaceVariant
	}

	Surface(
		onClick = onClick,
		modifier = modifier.height(40.dp),
		shape = RoundedCornerShape(16.dp),
		color = if (isSelected) {
			MaterialTheme.colorScheme.primary
		} else {
			MaterialTheme.colorScheme.surfaceContainerHigh
		},
	) {
		Row(
			modifier = Modifier.padding(start = 10.dp, end = 14.dp),
			verticalAlignment = Alignment.CenterVertically,
		) {
			if (category.icon.isNotNull()) {
				Icon(
					imageVector = category.icon!!,
					contentDescription = null,
					modifier = Modifier.size(18.dp),
					tint = contentColor,
				)
				Spacer(modifier = Modifier.width(4.dp))
			}
			Text(
				text = if (category.nameRes > 0) stringResource(category.nameRes) else category.name,
				style = MaterialTheme.typography.bodySmall,
				color = contentColor,
			)
		}
	}
}

@Composable
private fun AddCategoryChip(
	onClick: () -> Unit,
	modifier: Modifier = Modifier,
) {
	Surface(
		onClick = onClick,
		modifier = modifier.size(44.dp),
		shape = CircleShape,
		color = MaterialTheme.colorScheme.surfaceContainerHigh,
	) {
		Row(
			modifier = Modifier.fillMaxWidth(),
			verticalAlignment = Alignment.CenterVertically,
			horizontalArrangement = Arrangement.Center,
		) {
			Icon(
				imageVector = Icons.Outlined.Add,
				contentDescription = stringResource(R.string.add_category),
				modifier = Modifier.size(20.dp),
				tint = MaterialTheme.colorScheme.onSurface,
			)
		}
	}
}



// ------ Tasks Section ------

@Composable
private fun TaskSectionHeader(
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
					},
					contentDescription = stringResource(
						if (section.isExpanded) {
							R.string.section_collapse
						} else {
							R.string.section_expand
						}
					),
					tint = MaterialTheme.colorScheme.onSurface,
				)
			}

			if (section.isExpanded && tasksSize < 1) {
				Spacer(Modifier.height(32.dp))

				Text(
					stringResource(R.string.nothing_here),
					style = MaterialTheme.typography.titleLarge
				)
			}
		}

	}
}

@Composable
private fun TaskItem(
	task: TaskUiModel,
	onCompletionToggle: () -> Unit,
	onStarToggle: () -> Unit,
	onDeleteClick: () -> Unit,
	onClick: () -> Unit,
	modifier: Modifier = Modifier,
) {
	val metaColor = if (task.isUrgent && !task.isCompleted) {
		MaterialTheme.colorScheme.primary
	} else {
		MaterialTheme.colorScheme.onSurfaceVariant
	}

	Surface(
		onClick = onClick,
		modifier = modifier.fillMaxWidth(),
		shape = RoundedCornerShape(20.dp),
		color = MaterialTheme.colorScheme.surfaceContainerLowest,
	) {
		Row(
			modifier = Modifier.padding(horizontal = 16.dp, vertical = 14.dp),
			verticalAlignment = Alignment.CenterVertically,
		) {
			TaskCheckCircle(isCompleted = task.isCompleted, onClick = onCompletionToggle)

			Spacer(modifier = Modifier.width(14.dp))

			Column(modifier = Modifier.weight(1f)) {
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

				Spacer(modifier = Modifier.height(4.dp))

				Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
					if (task.categoryIcon.isNotNull() && task.categoryName.isNotNull()) TaskMetaItem(
						icon = task.categoryIcon!!,
						label = task.categoryName!!,
						tint = metaColor,
					)
					if (task.dueDate.isNotNull()) TaskMetaItem(
						icon = Icons.Outlined.CalendarToday,
						label = task.dueDate!!.toDisplayString(),
						tint = metaColor,
					)
				}
			}

			IconButton(onClick = onStarToggle, modifier = Modifier.size(32.dp)) {
				Icon(
					imageVector = if (task.isStarred) Icons.Default.Star else Icons.Outlined.StarBorder,
					contentDescription = stringResource(R.string.task_star),
					modifier = Modifier.size(22.dp),
					tint = if (task.isStarred) starColor else MaterialTheme.colorScheme.onSurfaceVariant,
				)
			}

			IconButton(onClick = onDeleteClick, modifier = Modifier.size(32.dp)) {
				Icon(
					imageVector = Icons.Outlined.Delete,
					contentDescription = stringResource(R.string.delete_task),
					modifier = Modifier.size(20.dp),
					tint = MaterialTheme.colorScheme.error,
				)
			}
		}
	}
}

@Composable
private fun TaskCheckCircle(
	isCompleted: Boolean,
	onClick: () -> Unit,
	modifier: Modifier = Modifier,
) {
	if (isCompleted) {
		Box(
			modifier = modifier
				.size(28.dp)
				.clip(CircleShape)
				.background(MaterialTheme.colorScheme.primary)
				.clickable(onClick = onClick),
			contentAlignment = Alignment.Center,
		) {
			Icon(
				imageVector = Icons.Filled.Check,
				contentDescription = stringResource(R.string.task_mark_incomplete),
				modifier = Modifier.size(18.dp),
				tint = MaterialTheme.colorScheme.onPrimary,
			)
		}
	} else {
		Box(
			modifier = modifier
				.size(28.dp)
				.clip(CircleShape)
				.border(2.dp, MaterialTheme.colorScheme.outline, CircleShape)
				.clickable(onClick = onClick),
		)
	}
}

@Composable
private fun TaskMetaItem(
	icon: ImageVector,
	label: String,
	tint: androidx.compose.ui.graphics.Color,
	modifier: Modifier = Modifier,
) {
	Row(
		modifier = modifier,
		verticalAlignment = Alignment.CenterVertically,
		horizontalArrangement = Arrangement.spacedBy(6.dp),
	) {
		Icon(
			imageVector = icon,
			contentDescription = null,
			modifier = Modifier.size(14.dp),
			tint = tint,
		)
		Text(
			text = label,
			style = MaterialTheme.typography.bodyMedium,
			color = tint,
			maxLines = 1,
			overflow = TextOverflow.Ellipsis,
		)
	}
}



// ------ Preview ------
@Preview(showBackground = true, showSystemUi = true, uiMode = UI_MODE_NIGHT_YES)
@Composable
private fun HomeScreenPreview() {
	PlantoTheme {
		HomeScreen(
			state = HomeSampleData.initialState(),
			onEvent = {},
		)
	}
}
