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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Star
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
import androidx.compose.material3.rememberModalBottomSheetState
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
import com.planto.ui.model.TaskSectionUiModel
import com.planto.ui.model.TaskUiModel
import com.planto.ui.screens.categoryListScreen.AddCategoryBottomSheet
import com.planto.ui.screens.taskListScreen.AddTaskBottomSheet
import com.planto.ui.theme.PlantoTheme
import com.planto.ui.theme.starColor
import com.planto.utils.isNotNull

// ------ Screen Values ------
private val ScreenHorizontalPadding = 12.dp
private val ItemsVerticalPadding = 3.dp
private val SectionSpacing = 24.dp


// ------ Home Screen Composable ------

@Composable
fun HomeScreen(
	state: HomeUiState,
	onEvent: (HomeUiEvent) -> Unit,
	modifier: Modifier = Modifier,
) {
	ScreenEventHandler(state, onEvent)

	Box(
		modifier = modifier.fillMaxSize()
	) {
		LazyColumn(
			modifier = Modifier.fillMaxSize(),
			contentPadding = PaddingValues(
				top = 12.dp,
				bottom = 88.dp
			)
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
				CategoryFilterRow(Modifier.padding(start = ScreenHorizontalPadding), state,
					{ onEvent(HomeUiEvent.CategorySelected(it))
					}, { onEvent(HomeUiEvent.AddCategoryClicked) })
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
						tasksSize = section.tasks.size,
						onToggle = { onEvent(HomeUiEvent.SectionToggled(section.type)) },
						modifier = Modifier.padding(horizontal = ScreenHorizontalPadding).animateItem(),
					)
				}

				item { Spacer(Modifier.height(4.dp)) }

				if (section.isExpanded) {
					items(
						items = section.tasks, key = { "task_${it.id}"},) { task ->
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
							).animateItem()
						)
					}

				}
			}
		}

		FloatingActionButton(
			onClick = { onEvent(HomeUiEvent.AddTaskClicked) },
			modifier = Modifier
				.align(Alignment.BottomEnd)
				.padding(16.dp)
				.size(56.dp),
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
	}
}


@Composable
private fun ScreenEventHandler(state: HomeUiState, onEvent: (HomeUiEvent) -> Unit) {
	val sheetState = rememberModalBottomSheetState(
		skipPartiallyExpanded = true
	)

	if (state.addTaskVisibilityState) ModalBottomSheet({ onEvent(HomeUiEvent.ScreenEventDismissed) }, sheetState = sheetState) {
		AddTaskBottomSheet(state, onEvent)
	}
	if (state.addCategoryVisibilityState) ModalBottomSheet({ onEvent(HomeUiEvent.ScreenEventDismissed) }, sheetState = sheetState) {
		AddCategoryBottomSheet { onEvent(HomeUiEvent.AddCategory(it)) }
	}

	if (state.taskDeleteVisibilityState) Dialog({ onEvent(HomeUiEvent.ScreenEventDismissed) }) {
		DeleteDialog({ onEvent(HomeUiEvent.ScreenEventDismissed) }) {
			onEvent(HomeUiEvent.DeleteTask)
		}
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
