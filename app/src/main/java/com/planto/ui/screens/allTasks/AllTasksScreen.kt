@file:OptIn(ExperimentalMaterial3Api::class)

package com.planto.ui.screens.allTasks

import android.annotation.SuppressLint
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Archive
import androidx.compose.material.icons.outlined.Clear
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SearchBar
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.material3.TextFieldDefaults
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
import androidx.compose.ui.unit.dp
import com.planto.R
import com.planto.ui.components.CategoryFilterRow
import com.planto.ui.components.ItemsVerticalPadding
import com.planto.ui.components.ScreenHorizontalPadding
import com.planto.ui.components.SectionSpacing
import com.planto.ui.components.TaskItem
import com.planto.ui.components.TaskSectionHeader
import com.planto.ui.screens.allTasks.state.AllTasksUiEvent
import com.planto.ui.screens.allTasks.state.AllTasksUiState
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.time.Duration.Companion.seconds

// ------ AllTasks Screen Composable ------

@SuppressLint("LocalContextGetResourceValueCall")
@Composable
fun AllTasksScreen(
	state: AllTasksUiState,
	onEvent: (AllTasksUiEvent) -> Unit,
	modifier: Modifier = Modifier,
) {
	LazyColumn(
		modifier = modifier.fillMaxSize(),
		contentPadding = PaddingValues(
			top = 12.dp, bottom = 88.dp
		)
	) {
		item(key = "header") {
			AllTasksHeader(
				totalTaskCount = state.totalTaskCount,
				completedTaskCount = state.completedTaskCount,
				searchVisibility = state.searchVisibilityState,
				searchText = state.searchText,
				onSearchClick = { onEvent(AllTasksUiEvent.SearchClicked(it)) },
				onSearchTextChanged = { onEvent(AllTasksUiEvent.SearchTextChanged(it)) },
				onArchiveClick = { onEvent(AllTasksUiEvent.ArchivedClicked) },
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
					onEvent(AllTasksUiEvent.CategorySelected(it))
				},
				{ onEvent(AllTasksUiEvent.AddCategoryClicked(true)) })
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
					onToggle = { onEvent(AllTasksUiEvent.SectionToggled(section.type)) },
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
							onEvent(AllTasksUiEvent.TaskCompletionToggled(task.id))
						},
						onStarToggle = { onEvent(AllTasksUiEvent.TaskStarToggled(task.id)) },
						onOptionClicked = {
							onEvent(
								AllTasksUiEvent.TaskOptionClicked(
									true, task.id
								)
							)
						},
						onClick = { onEvent(AllTasksUiEvent.TaskClicked(task.id)) },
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

@Composable
fun AllTasksHeader(
	totalTaskCount: Int,
	completedTaskCount: Int,
	searchVisibility: Boolean,
	searchText: String,
	onSearchClick: (Boolean) -> Unit,
	onSearchTextChanged: (String) -> Unit,
	onArchiveClick: (Boolean) -> Unit,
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
							}, label = {
						Text(stringResource(R.string.search_task))
					})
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
				IconButton(onClick = { onArchiveClick(true) }) {
					Icon(
						imageVector = Icons.Outlined.Archive,
						contentDescription = null,
						tint = MaterialTheme.colorScheme.onSurface,
					)
				}
			}
		}
	}
}
