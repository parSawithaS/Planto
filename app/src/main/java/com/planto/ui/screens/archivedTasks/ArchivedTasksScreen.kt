package com.planto.ui.screens.archivedTasks

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Clear
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SearchBar
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.material3.rememberSearchBarState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.planto.R
import com.planto.ui.components.scaffoldItems.CustomTopBar
import com.planto.ui.components.task.ConcretedTaskSection
import com.planto.ui.components.task.EmptyTaskState
import com.planto.ui.components.task.TaskItemEvent
import com.planto.ui.components.task.TaskSectionEvent
import com.planto.ui.model.task.TaskDateFilter.Completed
import com.planto.ui.model.task.TaskDateFilter.Doing
import com.planto.ui.model.task.TaskSectionUiModel
import com.planto.ui.components.filter.CategoryFilterRow
import com.planto.ui.screens.archivedTasks.state.ArchivedTasksUiEvent
import com.planto.ui.screens.archivedTasks.state.ArchivedTasksUiState

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ArchivedTasksScreen(
	state: ArchivedTasksUiState,
	onEvent: (ArchivedTasksUiEvent) -> Unit,
	modifier: Modifier = Modifier,
) {
	val focusManager = LocalFocusManager.current
	val totalArchivedTasks = state.archivedSections.sumOf { it.tasks.size }
	val onSectionsEvent: (TaskSectionEvent, TaskSectionUiModel) -> Unit = { event, section ->
		when (event) {
			is TaskSectionEvent.TaskEvent -> {
				when (event.event) {
					TaskItemEvent.OnClick -> {
						onEvent(ArchivedTasksUiEvent.TaskClicked(event.taskId))
					}

					TaskItemEvent.OnCompletionToggle -> onEvent(
						ArchivedTasksUiEvent.TaskCompletionToggled(event.taskId)
					)

					TaskItemEvent.OnArchiveToggle -> onEvent(
						ArchivedTasksUiEvent.TaskUnarchiveClicked(event.taskId)
					)

					TaskItemEvent.OnDelete -> onEvent(
						ArchivedTasksUiEvent.TaskDeleteClicked(
							true, event.taskId
						)
					)

					TaskItemEvent.OnStarToggle -> onEvent(
						ArchivedTasksUiEvent.TaskStarToggled(event.taskId)
					)
				}
			}

			is TaskSectionEvent.OnHeaderOptionClicked -> onEvent(
				ArchivedTasksUiEvent.TaskSectionOptionClicked(event.section)
			)
			is TaskSectionEvent.OnSeeAllClicked -> {}

			is TaskSectionEvent.OnToggle -> onEvent(ArchivedTasksUiEvent.SectionToggled(section.type))
		}
	}

	LazyColumn(
		modifier = modifier.fillMaxSize(),
		contentPadding = PaddingValues(bottom = 88.dp, start = 12.dp, end = 12.dp)
	) {
		item {
			CustomTopBar(
				stringResource(R.string.archived_tasks),
				homeButton = true,
				homeAction = { onEvent(ArchivedTasksUiEvent.PopBackStack) })
		}

		item {
			SearchBar(
				rememberSearchBarState(),
				{
					TextField(
						state.searchText,
						{ onEvent(ArchivedTasksUiEvent.SearchTextChanged(it)) },
						leadingIcon = {
							Icon(Icons.Outlined.Search, null, Modifier.size(20.dp))
						},
						trailingIcon = {
							Icon(
								Icons.Outlined.Clear, null, Modifier
									.size(20.dp)
									.clickable {
										onEvent(ArchivedTasksUiEvent.SearchTextChanged(""))
										focusManager.clearFocus(true)
									})
						},
						label = {
							Text(stringResource(R.string.search_task))
						},
						colors = TextFieldDefaults.colors(
							focusedIndicatorColor = Color.Transparent,
							unfocusedIndicatorColor = Color.Transparent,
							errorIndicatorColor = Color.Transparent,
							disabledIndicatorColor = Color.Transparent,
							unfocusedContainerColor = Color.Transparent,
							errorContainerColor = Color.Transparent,
							disabledContainerColor = Color.Transparent,
							focusedContainerColor = Color.Transparent
						)
					)
				},
				shape = RoundedCornerShape(20),
				modifier = Modifier
					.fillMaxWidth()
					.padding(bottom = 20.dp),
				shadowElevation = 2.dp,
			)
		}

		item {
			CategoryFilterRow(
				modifier = Modifier.padding(bottom = 12.dp),
				categories = state.categories,
				includeAddCategoryChip = false,
				selectedCategoryId = state.selectedCategoryId,
				onCategorySelected = { onEvent(ArchivedTasksUiEvent.CategorySelected(it)) },
				onAddCategoryClicked = {})
		}

		if (totalArchivedTasks < 1) {
			item(key = "no_archived_tasks") {
				EmptyTaskState(modifier = Modifier.animateItem())
			}
		} else {
			val selectedCategory = state.categories.find { it.id == state.selectedCategoryId }
			state.archivedSections.forEach { section ->
				if (section.tasks.isNotEmpty()) {
					item(key = "archived_section_${section.type}") {
						val title = when (section.type) {
							Doing -> stringResource(R.string.section_doing)
							Completed -> stringResource(R.string.completed)
							else -> section.title
						}
						ConcretedTaskSection(
							section = section.copy(title = title),
							onEvent = { onSectionsEvent(it, section) },
							selectedCategory = selectedCategory,
							showFullDateMeta = true,
							showSeeAllOption = false,
							sectionModifier = Modifier.animateItem(),
							taskModifier = Modifier.animateItem()
						)
					}
					item { Spacer(Modifier.height(8.dp)) }
				}
			}
		}
	}
}

@Composable
@Preview
private fun ArchivedTasksScreenPreview() {
	Scaffold { innerPadding ->
		ArchivedTasksScreen(
			state = ArchivedTasksUiState(), onEvent = {}, modifier = Modifier.padding(innerPadding)
		)
	}
}
