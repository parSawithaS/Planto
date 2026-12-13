package com.planto.ui.screens.homeScreen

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
import androidx.compose.foundation.lazy.items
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
import com.planto.sample.HomeSampleData
import com.planto.ui.components.CategoryFilterRow
import com.planto.ui.components.CustomTopBar
import com.planto.ui.components.TaskItem
import com.planto.ui.components.TaskSectionHeader
import com.planto.ui.screens.UiEffect
import com.planto.ui.screens.homeScreen.components.HomeModalEventHandler
import com.planto.ui.screens.homeScreen.state.HomeUiEvent
import com.planto.ui.screens.homeScreen.state.HomeUiState
import com.planto.ui.screens.homeScreen.state.HomeViewModel
import org.koin.androidx.compose.koinViewModel

@Composable
fun ArchivedRoute(
	onNavigate: (String) -> Unit,
	onShowSnackbar: (UiEffect.ShowSnackbar) -> Unit,
	popBackStack: () -> Unit,
	modifier: Modifier = Modifier,
) {
	val viewModel: HomeViewModel = koinViewModel()
	val uiState by viewModel.uiState.collectAsStateWithLifecycle()

	LaunchedEffect(Unit) {
		viewModel.uiEffect.collect { effect ->
			when (effect) {
				is UiEffect.Navigate -> onNavigate(effect.destination.toStringRoute())
				is UiEffect.ShowSnackbar -> onShowSnackbar(effect)
				is UiEffect.PopBackStack -> popBackStack()
			}
		}
	}

	val event: (HomeUiEvent) -> Unit = { viewModel.onEvent(it) }

	HomeModalEventHandler(uiState, event)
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
	state: HomeUiState,
	onEvent: (HomeUiEvent) -> Unit,
	onVisibilityChanged: (Boolean) -> Unit,
	modifier: Modifier = Modifier,
) {
	val focusManager = LocalFocusManager.current

	LazyColumn(
		modifier = modifier
			.fillMaxSize()
			.onVisibilityChanged(
				minFractionVisible = 0.5f, // optional: require 50% visible
				minDurationMs = 200L,     // optional: debounce quick scroll-bys
			) { isVisible ->
				onVisibilityChanged(isVisible)
			},
		contentPadding = PaddingValues(top = 12.dp, bottom = 88.dp, start = 12.dp, end = 12.dp)
	) {
		item {
			CustomTopBar(
				stringResource(R.string.archived_tasks),
				homeButton = true,
				homeAction = { onEvent(HomeUiEvent.PopBackStack) }
			)
		}

		item {
			SearchBar(
				rememberSearchBarState(),
				{
					TextField(
						state.archivedSearchText,
						{ onEvent(HomeUiEvent.ArchivedSearchTextChanged(it)) },
						leadingIcon = {
							Icon(Icons.Outlined.Search, null, Modifier.size(20.dp))
						},
						trailingIcon = {
							Icon(
								Icons.Outlined.Clear, null, Modifier
									.size(20.dp)
									.clickable {
										onEvent(HomeUiEvent.ArchivedSearchTextChanged(""))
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
				selectedCategoryId = state.archivedSelectedCategoryId,
				onCategorySelected = { onEvent(HomeUiEvent.ArchivedCategorySelected(it)) },
				onAddCategoryClicked = {})
		}

		state.archivedSections.forEachIndexed { index, section ->
			if (index > 0) {
				item(key = "gap_${section.type}") {
					Spacer(modifier = Modifier.height(24.dp))
				}
			}

			item(key = "section_${section.type}") {
				TaskSectionHeader(
					section = section,
					tasksSize = section.tasks.size,
					onToggle = { onEvent(HomeUiEvent.SectionToggled(section.type)) },
					modifier = Modifier.animateItem(),
				)
			}

			item { Spacer(Modifier.height(4.dp)) }

			if (section.isExpanded) {
				items(
					items = section.tasks, key = { "task_${it.id}" }) { task ->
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
							.padding(vertical = 3.dp)
							.animateItem()
					)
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
			HomeSampleData.initialState(),
			{},
			{},
			modifier = Modifier.padding(ineerPadding)
		)
	}

}
