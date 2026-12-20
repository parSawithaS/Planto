package com.planto.ui.screens.allTasks

import android.annotation.SuppressLint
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
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.onVisibilityChanged
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.planto.R
import com.planto.sample.AllTasksSampleData
import com.planto.ui.components.scaffoldItems.CustomTopBar
import com.planto.ui.components.task.ConcretedTaskSection
import com.planto.ui.components.task.EmptyTaskState
import com.planto.ui.model.task.TaskSectionType
import com.planto.ui.navigation.NavDest
import com.planto.ui.screens.UiEffect
import com.planto.ui.screens.allTasks.filter.CategoryFilterRow
import com.planto.ui.screens.allTasks.state.AllTasksUiEvent
import com.planto.ui.screens.allTasks.state.AllTasksUiState
import com.planto.ui.screens.allTasks.state.AllTasksViewModel
import org.koin.androidx.compose.koinViewModel

@Composable
fun ArchivedRoute(
	onNavigate: (NavDest) -> Unit,
	onShowSnackbar: (UiEffect.ShowSnackbar) -> Unit,
	popBackStack: () -> Unit,
	modifier: Modifier = Modifier,
) {
	val viewModel: AllTasksViewModel = koinViewModel()
	val uiState by viewModel.uiState.collectAsStateWithLifecycle()

	LaunchedEffect(Unit) {
		viewModel.uiEffect.collect { effect ->
			when (effect) {
				is UiEffect.Navigate -> onNavigate(effect.destination)
				is UiEffect.ShowSnackbar -> onShowSnackbar(effect)
				is UiEffect.PopBackStack -> popBackStack()
			}
		}
	}

	val event: (AllTasksUiEvent) -> Unit = { viewModel.onEvent(it) }

	AllTasksModalEventHandler(uiState, event)
	ArchivedTasksScreen(
		state = uiState,
		onEvent = event,
		onVisibilityChanged = viewModel::archivedScreenVisibilityChanged,
		modifier = modifier
	)
}

@SuppressLint("LocalContextGetResourceValueCall")
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ArchivedTasksScreen(
	state: AllTasksUiState, // TODO("Wrong")
	onEvent: (AllTasksUiEvent) -> Unit,
	onVisibilityChanged: (Boolean) -> Unit,
	modifier: Modifier = Modifier,
) {
	val focusManager = LocalFocusManager.current
	val totalArchivedTasks = state.archivedSections.sumOf { it.tasks.size }

	LazyColumn(
		modifier = modifier
			.fillMaxSize()
			.onVisibilityChanged(
				minFractionVisible = 0.5f,
				minDurationMs = 200L,
			) { isVisible ->
				onVisibilityChanged(isVisible)
			},
		contentPadding = PaddingValues(top = 12.dp, bottom = 88.dp, start = 12.dp, end = 12.dp)
	) {
		item {
			CustomTopBar(
				stringResource(R.string.archived_tasks),
				homeButton = true,
				homeAction = { onEvent(AllTasksUiEvent.PopBackStack) }
			)
		}

		item {
			SearchBar(
				rememberSearchBarState(),
				{
					TextField(
						state.archivedSearchText,
						{ onEvent(AllTasksUiEvent.ArchivedSearchTextChanged(it)) },
						leadingIcon = {
							Icon(Icons.Outlined.Search, null, Modifier.size(20.dp))
						},
						trailingIcon = {
							Icon(
								Icons.Outlined.Clear, null, Modifier
									.size(20.dp)
									.clickable {
										onEvent(AllTasksUiEvent.ArchivedSearchTextChanged(""))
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
				selectedCategoryId = state.filters.archivedSelectedCategoryId,
				onCategorySelected = { onEvent(AllTasksUiEvent.ArchivedCategorySelected(it)) },
				onAddCategoryClicked = {})
		}

		if (totalArchivedTasks < 1) {
			item(key = "no_archived_tasks") {
				EmptyTaskState(modifier = Modifier.animateItem())
			}
		} else {
			val selectedCategory =
				state.categories.find { it.id == state.filters.archivedSelectedCategoryId }
			state.archivedSections.forEach { section ->
				if (section.tasks.isNotEmpty()) {
					item(key = "archived_section_${section.type}") {
						val title = when (section.type) {
							TaskSectionType.Doing -> stringResource(R.string.section_doing)
							TaskSectionType.Completed -> stringResource(R.string.completed)
							else -> section.title
						}
						ConcretedTaskSection(
							section = section.copy(title = title),
							onToggle = { onEvent(AllTasksUiEvent.SectionToggled(it.type)) },
							onHeaderOptionClicked = {},
							onCompletionToggle = { id ->
								onEvent(
									AllTasksUiEvent.TaskCompletionToggled(
										id
									)
								)
							},
							onStarToggle = { id -> onEvent(AllTasksUiEvent.TaskStarToggled(id)) },
							onOptionClicked = { id ->
								onEvent(
									AllTasksUiEvent.TaskOptionClicked(
										true,
										id
									)
								)
							},
							onTaskClick = { id -> onEvent(AllTasksUiEvent.TaskClicked(id)) },
							sectionModifier = Modifier.animateItem(),
							taskModifier = Modifier.animateItem(),
							showFullDateMeta = true,
							selectedCategory = selectedCategory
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
private fun Preview() {
	Scaffold { ineerPadding ->
		ArchivedTasksScreen(
			AllTasksSampleData.initialState(),
			{},
			{},
			modifier = Modifier.padding(ineerPadding)
		)
	}
}
