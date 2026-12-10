@file:OptIn(ExperimentalMaterial3Api::class)

package com.planto.ui.screens.homeScreen

import android.annotation.SuppressLint
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.planto.R
import com.planto.ui.components.AppBottomBar
import com.planto.ui.components.CategoryFilterRow
import com.planto.ui.components.TaskItem
import com.planto.ui.components.TaskSectionHeader
import com.planto.ui.navigation.NavDest
import com.planto.ui.screens.homeScreen.components.HomeHeader
import com.planto.ui.screens.homeScreen.state.HomeUiEvent
import com.planto.ui.screens.homeScreen.state.HomeUiState
import com.planto.utils.debugLog

// ------ Screen Values ------
private val ScreenHorizontalPadding = 12.dp
private val ItemsVerticalPadding = 3.dp
private val SectionSpacing = 24.dp


// ------ Home Screen Composable ------

@SuppressLint("LocalContextGetResourceValueCall")
@Composable
fun HomeScreen(
	state: HomeUiState,
	snackbarHost: SnackbarHostState,
	onEvent: (HomeUiEvent) -> Unit,
) {
	Scaffold(
		modifier = Modifier.fillMaxSize(),
		floatingActionButton = {
			FloatingActionButton(
				onClick = { onEvent(HomeUiEvent.AddTaskClicked(true)) },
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
		bottomBar = {
			AppBottomBar(
				selectedDestination = NavDest.Home, onDestinationSelected = { destination ->
					onEvent(HomeUiEvent.NavigationRequest(destination))
				})
		},
		snackbarHost = { SnackbarHost(snackbarHost) },
	) { innerPadding ->
		LazyColumn(
			modifier = Modifier
				.padding(innerPadding)
				.fillMaxSize(), contentPadding = PaddingValues(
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
					onArchiveClick = { onEvent(HomeUiEvent.ArchivedClicked(it)) },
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
}
