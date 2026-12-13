@file:OptIn(ExperimentalMaterial3Api::class)

package com.planto.ui.screens.homeScreen

import android.annotation.SuppressLint
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.planto.ui.components.CategoryFilterRow
import com.planto.ui.components.ItemsVerticalPadding
import com.planto.ui.components.ScreenHorizontalPadding
import com.planto.ui.components.SectionSpacing
import com.planto.ui.components.TaskItem
import com.planto.ui.components.TaskSectionHeader
import com.planto.ui.screens.homeScreen.components.HomeHeader
import com.planto.ui.screens.homeScreen.state.HomeUiEvent
import com.planto.ui.screens.homeScreen.state.HomeUiState
import com.planto.utils.debugLog

// ------ Home Screen Composable ------

@SuppressLint("LocalContextGetResourceValueCall")
@Composable
fun HomeScreen(
	state: HomeUiState,
	onEvent: (HomeUiEvent) -> Unit,
	modifier: Modifier = Modifier,
) {
	LazyColumn(
		modifier = modifier.fillMaxSize(),
		contentPadding = PaddingValues(
			top = 12.dp, bottom = 88.dp
		)
	) {
		item(key = "header") {
			HomeHeader(
				totalTaskCount = state.totalTaskCount,
				completedTaskCount = state.completedTaskCount,
				searchVisibility = state.searchVisibilityState,
				searchText = state.searchText,
				onSearchClick = { onEvent(HomeUiEvent.SearchClicked(it)) },
				onSearchTextChanged = { onEvent(HomeUiEvent.SearchTextChanged(it)) },
				onArchiveClick = { onEvent(HomeUiEvent.ArchivedClicked) },
				modifier = Modifier.padding(horizontal = ScreenHorizontalPadding),
			)
		}

		item { Spacer(Modifier.height(20.dp)) }

		item(key = "categories") {
			CategoryFilterRow(
				Modifier.padding(start = ScreenHorizontalPadding),
				state.categories,
				state.selectedCategoryId,
				true,
				{
					onEvent(HomeUiEvent.CategorySelected(it))
				},
				{ onEvent(HomeUiEvent.AddCategoryClicked(true)) })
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
					modifier = Modifier
						.padding(horizontal = ScreenHorizontalPadding)
						.animateItem(),
				)
			}

			item { Spacer(Modifier.height(4.dp)) }

			if (section.isExpanded) {
				items(
					items = section.tasks, key = { "task_${it.id}" },
				) { task ->
					TaskItem(
						task = task,
						onCompletionToggle = {
							onEvent(HomeUiEvent.TaskCompletionToggled(task.id))
						},
						onStarToggle = { onEvent(HomeUiEvent.TaskStarToggled(task.id)) },
						onOptionClicked = {
							onEvent(
								HomeUiEvent.TaskOptionClicked(
									true, task.id
								)
							)
						},
						onClick = { onEvent(HomeUiEvent.TaskClicked(task.id)) },
						modifier = Modifier
							.padding(
								horizontal = ScreenHorizontalPadding,
								vertical = ItemsVerticalPadding
							)
							.animateItem()
					)
				}

			}
		}
	}
}
