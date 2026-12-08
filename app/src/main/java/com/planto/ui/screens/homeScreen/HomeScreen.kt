@file:OptIn(ExperimentalMaterial3Api::class)

package com.planto.ui.screens.homeScreen

import android.content.res.Configuration.UI_MODE_NIGHT_YES
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.clickable
import androidx.compose.foundation.focusable
import androidx.compose.foundation.interaction.FocusInteraction
import androidx.compose.foundation.interaction.Interaction
import androidx.compose.foundation.interaction.MutableInteractionSource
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.outlined.Clear
import androidx.compose.material.icons.outlined.MoreVert
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.SearchBar
import androidx.compose.material3.SheetState
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.material3.rememberSearchBarState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.lifecycle.compose.rememberLifecycleOwner
import androidx.lifecycle.lifecycleScope
import com.planto.R
import com.planto.sample.HomeSampleData
import com.planto.ui.components.CategoryFilterRow
import com.planto.ui.components.TaskItem
import com.planto.ui.components.TaskSectionHeader
import com.planto.ui.components.dialog.DeleteDialog
import com.planto.ui.screens.categoryListScreen.AddCategoryBottomSheet
import com.planto.ui.screens.homeScreen.uiState.HomeUiEvent
import com.planto.ui.screens.homeScreen.uiState.HomeUiState
import com.planto.ui.screens.taskListScreen.AddTaskBottomSheet
import com.planto.ui.theme.PlantoTheme
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch
import kotlin.time.Duration.Companion.milliseconds
import kotlin.time.Duration.Companion.seconds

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
			modifier = Modifier.fillMaxSize(), contentPadding = PaddingValues(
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
					onMoreClick = { onEvent(HomeUiEvent.MoreClicked(it)) },
					modifier = Modifier.padding(horizontal = ScreenHorizontalPadding),
				)
			}

			item { Spacer(Modifier.height(20.dp)) }

			item(key = "categories") {
				CategoryFilterRow(
					Modifier.padding(start = ScreenHorizontalPadding),
					state.categories,
					state.selectedCategoryId,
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
							onDeleteClick = { onEvent(HomeUiEvent.TaskDeleteClicked(task.id)) },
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

		FloatingActionButton(
			onClick = { onEvent(HomeUiEvent.AddTaskClicked(true)) },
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
	val getSheetState : @Composable () -> SheetState = {
		rememberModalBottomSheetState(
			skipPartiallyExpanded = true
		)
	}

	if (state.addTaskVisibilityState) ModalBottomSheet(
		{ onEvent(HomeUiEvent.AddTaskClicked(false)) }, sheetState = rememberModalBottomSheetState(
			skipPartiallyExpanded = true
		)
	) {
		AddTaskBottomSheet(
			state.categories,
			state.selectedCategoryId,
			{ onEvent(HomeUiEvent.AddCategoryClicked(true)) },
			{ onEvent(HomeUiEvent.AddTask(it)) })
	}
	if (state.addCategoryVisibilityState) ModalBottomSheet(
		{ onEvent(HomeUiEvent.AddCategoryClicked(false)) }, sheetState = rememberModalBottomSheetState(
			skipPartiallyExpanded = true
		)
	) {
		AddCategoryBottomSheet { onEvent(HomeUiEvent.AddCategory(it)) }
	}

	if (state.taskDeleteVisibilityState) Dialog({ onEvent(HomeUiEvent.ScreenEventDismissed) }) {
		DeleteDialog({ onEvent(HomeUiEvent.TaskDeleteClicked(null)) }) {
			onEvent(HomeUiEvent.DeleteTask)
		}
	}
}


// ------ Header ------

@Composable
private fun HomeHeader(
	totalTaskCount: Int,
	completedTaskCount: Int,
	searchVisibility: Boolean,
	searchText: String,
	onSearchClick: (Boolean) -> Unit,
	onSearchTextChanged: (String) -> Unit,
	onMoreClick: (Boolean) -> Unit,
	modifier: Modifier = Modifier,
) {
	val searchFocusRequester = remember { FocusRequester() }
	var searchFocus by remember { mutableStateOf(false) }
	var searchVisibilityJob by remember { mutableStateOf<Job?>(null) }

	LaunchedEffect(searchVisibility) {
		if (searchVisibility && !searchFocus) searchFocusRequester.requestFocus()
	}

	LaunchedEffect(searchFocus) {
		if (!searchFocus && searchVisibility && searchText.isEmpty()) {
			searchVisibilityJob?.cancel()
			searchVisibilityJob = launch {
				delay(3.seconds)
				onSearchClick(false)
			}
		}
	}

	Row(
		modifier = modifier
			.fillMaxWidth()
			.height(TextFieldDefaults.MinHeight),
		verticalAlignment = Alignment.CenterVertically,
		horizontalArrangement = Arrangement.SpaceBetween
	) {
		AnimatedVisibility(!searchVisibility) {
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
		}
		AnimatedVisibility(searchVisibility, modifier = Modifier.weight(1f)) {
			SearchBar(
				rememberSearchBarState(),
				{
					TextField(
						searchText, { onSearchTextChanged(it) }, leadingIcon = {
						Icon(Icons.Outlined.Search, null, Modifier.size(20.dp))
					}, trailingIcon = {
						Icon(
							Icons.Outlined.Clear,
							null,
							Modifier
								.size(20.dp)
								.clickable { onSearchClick(false) })
					}, modifier = Modifier
							.focusRequester(searchFocusRequester)
							.onFocusChanged {
								searchFocus = it.isFocused
							},

					)
				},
			)
		}
		AnimatedVisibility(!searchVisibility) {

			Row(verticalAlignment = Alignment.CenterVertically) {

				IconButton(onClick = { onSearchClick(true) }) {
					Icon(
						imageVector = Icons.Outlined.Search,
						contentDescription = stringResource(R.string.search),
						tint = MaterialTheme.colorScheme.onSurface,
					)
				}
				IconButton(onClick = { onMoreClick(true) }) {
					Icon(
						imageVector = Icons.Outlined.MoreVert,
						contentDescription = stringResource(R.string.more_options),
						tint = MaterialTheme.colorScheme.onSurface,
					)
				}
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
			modifier = Modifier.padding(top = 20.dp)
		)
	}
}
