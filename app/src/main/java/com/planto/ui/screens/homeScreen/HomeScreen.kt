package com.planto.ui.screens.homeScreen

import android.annotation.SuppressLint
import android.content.res.Configuration.UI_MODE_NIGHT_YES
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.planto.R
import com.planto.domain.config.AllTasksScreenFilterConfig
import com.planto.ui.components.FilterRow
import com.planto.ui.components.ScreenHorizontalPadding
import com.planto.ui.components.TaskSectionsSpacing
import com.planto.ui.components.task.ConcretedTaskSection
import com.planto.ui.components.task.EmptyTaskState
import com.planto.ui.model.CategoryUiModel
import com.planto.ui.model.UiFilterModel
import com.planto.ui.model.task.TaskDateFilter
import com.planto.ui.model.task.TaskSectionType
import com.planto.ui.model.task.TaskSectionUiModel
import com.planto.ui.model.task.TaskUiModel
import com.planto.ui.screens.homeScreen.state.HomeUiEvent
import com.planto.ui.screens.homeScreen.state.HomeUiState
import com.planto.ui.theme.PlantoTheme

private val HomeTaskFilters = listOf(
	UiFilterModel(1, R.string.all),
	UiFilterModel(2, R.string.today),
	UiFilterModel(3, R.string.upcoming),
	UiFilterModel(4, R.string.completed),
	UiFilterModel(5, R.string.no_date)
)

@SuppressLint("LocalContextGetResourceValueCall")
@Composable
fun HomeScreen(
	state: HomeUiState, onEvent: (HomeUiEvent) -> Unit, modifier: Modifier = Modifier
) {
	val onSeeAllClicked = {
		onEvent(HomeUiEvent.NavigateToAllTasks(AllTasksScreenFilterConfig.defaultNoFilter))
	}
	val onSeeAllSectionClicked = { section: TaskSectionUiModel ->
		val filter = when (section.type) {
			TaskSectionType.Completed, TaskSectionType.RecentlyCompleted -> AllTasksScreenFilterConfig(
				selectedStatus = TaskSectionType.Completed,
				selectedDateFilter = TaskDateFilter.AllDates
			)

			TaskSectionType.Today -> AllTasksScreenFilterConfig(
				selectedStatus = TaskSectionType.Doing,
				selectedDateFilter = TaskDateFilter.Today
			)

			TaskSectionType.Upcoming -> AllTasksScreenFilterConfig(
				selectedStatus = TaskSectionType.Doing,
				selectedDateFilter = TaskDateFilter.Upcoming
			)

			else -> AllTasksScreenFilterConfig(
				selectedStatus = TaskSectionType.Doing,
				selectedDateFilter = TaskDateFilter.AllDates
			)
		}
		onEvent(
			HomeUiEvent.NavigateToAllTasks(filter)
		)
	}
	val onHeaderOptionClicked = { section: TaskSectionUiModel -> }
	val onToggleSection =
		{ section: TaskSectionUiModel -> onEvent(HomeUiEvent.TaskSectionToggled(section)) }
	val onCompletionToggle = { id: Int? -> onEvent(HomeUiEvent.TaskCompletionToggled(id)) }
	val onStarToggle = { id: Int? -> onEvent(HomeUiEvent.TaskStarToggled(id)) }
	val onOptionClicked = { id: Int? -> onEvent(HomeUiEvent.TaskOptionClicked(true, id)) }
	val onTaskClick = { id: Int? -> onEvent(HomeUiEvent.TaskClicked(id)) }

	LazyColumn(
		modifier = modifier.fillMaxSize(), contentPadding = PaddingValues(
			top = 12.dp, bottom = 88.dp
		)
	) {

		// --------------- Dashboard section ---------------
		item(key = "dashboard") {
			// Home Top Bar
			HomeHeader(
				searchVisibility = state.searchVisibilityState,
				searchText = state.searchText,
				onSearchClick = { onEvent(HomeUiEvent.SearchClicked(it)) },
				onSearchTextChanged = { onEvent(HomeUiEvent.SearchTextChanged(it)) },
				onArchiveClick = { onEvent(HomeUiEvent.ArchivedClicked) },
				modifier = Modifier.padding(horizontal = ScreenHorizontalPadding)
			)

		}

		// Summary 2x2 grid
		item {
			Spacer(Modifier.height(16.dp))

			val todayCount = state.todaySection.tasks.size
			val upcomingCount = state.todaySection.tasks.size
			val noDateCount = state.todaySection.tasks.size

			TimeSummaryGrid(
				state.allCount, todayCount, upcomingCount, noDateCount,
				onCardClick = { dateFilter ->
					onEvent(
						HomeUiEvent.NavigateToAllTasks(
							AllTasksScreenFilterConfig(
								selectedStatus = TaskSectionType.Doing,
								selectedDateFilter = dateFilter
							)
						)
					)
				},
				modifier = Modifier.padding(horizontal = ScreenHorizontalPadding)
			)
		}

//		// Progress overview
//		item {
//			Spacer(Modifier.height(16.dp))
//
//			ProgressOverviewCard(
//				state.todayActiveCount,
//				state.todayCompletedCount,
//				{},
//				modifier = Modifier.padding(horizontal = ScreenHorizontalPadding)
//			)
//		}

		// Spacer
		item {
			Spacer(Modifier.height(TaskSectionsSpacing * 0.75f))
		}

		// Overdue banner
		if (state.overdueCount > 0) {
			item("overdue_banner") {
				OverdueBanner(
					count = state.overdueCount,
					onReviewClick = {
						onEvent(
							HomeUiEvent.NavigateToAllTasks(
								AllTasksScreenFilterConfig(
									selectedStatus = TaskSectionType.Doing,
									selectedDateFilter = TaskDateFilter.Overdue
								)
							)
						)
					},
					modifier = Modifier
						.padding(horizontal = ScreenHorizontalPadding)
						.animateItem()
				)
			}
		}

		// Spacer
		item {
			Spacer(Modifier.height(16.dp))
		}


		// --------------- Task Sections ---------------
		// Task Sections Title
		item("task_sections_title") {
			Row(
				modifier = Modifier
					.padding(horizontal = ScreenHorizontalPadding)
					.animateItem(),
				verticalAlignment = Alignment.CenterVertically
			) {
				Text(
					stringResource(R.string.tasks),
					style = MaterialTheme.typography.titleLarge,
					fontWeight = FontWeight.SemiBold,
				)

				Spacer(Modifier.weight(1f))

				Text(
					stringResource(R.string.see_all),
					color = MaterialTheme.colorScheme.primary,
					fontWeight = FontWeight.SemiBold,
					textDecoration = TextDecoration.Underline,
					modifier = Modifier.clickable { onSeeAllClicked() })
			}
		}

		// Date filter row
		item("category_selector") {
			Spacer(Modifier.height(10.dp))
			FilterRow(
				HomeTaskFilters,
				state.selectedFilterId,
				{ onEvent(HomeUiEvent.FilterSelected(it)) },
				Modifier.padding(horizontal = ScreenHorizontalPadding),
				true
			)
		}

		// No active tasks available
		if (state.selectedFilterId == 1) {
			if (state.todaySection.tasks.size + state.upcomingSection.tasks.size <= 0) {
				item { Spacer(Modifier.height(TaskSectionsSpacing)) }

				item(key = "no_tasks") {
					val title = stringResource(R.string.no_tasks_title_without_filters)
					val subtitle =
						stringResource(R.string.no_tasks_subtitle_without_filters_add_true)

					EmptyTaskState(
						title = title,
						subtitle = subtitle,
						onAddTaskClick = { onEvent(HomeUiEvent.AddTaskClicked(true)) },
						onClearFiltersClick = if (state.selectedFilterId == 1) null
						else {
							{ onEvent(HomeUiEvent.ClearFiltersClicked) }
						},
						modifier = Modifier
							.padding(horizontal = ScreenHorizontalPadding)
							.animateItem())
				}
			}
		} else {
			val size = when (state.selectedFilterId) {
				2 -> state.todaySection.tasks.size
				3 -> state.upcomingSection.tasks.size
				4 -> state.recentlyCompletedSection.tasks.size
				5 -> state.noDateSection.tasks.size
				else -> 0
			}

			if (size <= 0) {
				item { Spacer(Modifier.height(TaskSectionsSpacing)) }

				item(key = "no_tasks") {
					val title = stringResource(R.string.no_tasks_title_with_filters)
					val subtitle = stringResource(R.string.no_tasks_subtitle_with_filters_add_false)

					EmptyTaskState(
						title = title,
						subtitle = subtitle,
						onClearFiltersClick = if (state.selectedFilterId == 1) null
						else {
							{ onEvent(HomeUiEvent.ClearFiltersClicked) }
						},
						modifier = Modifier
							.padding(horizontal = ScreenHorizontalPadding)
							.animateItem())
				}
			}
		}

		// Today Tasks Section
		if (state.todaySection.tasks.isNotEmpty() && state.selectedFilterId <= 2) {
			item { Spacer(Modifier.height(TaskSectionsSpacing)) }

			item(key = "today_group") {
				ConcretedTaskSection(
					state.todaySection.copy(title = stringResource(R.string.today)),
					onToggleSection,
					onHeaderOptionClicked,
					onCompletionToggle,
					onStarToggle,
					onOptionClicked,
					onTaskClick,
					Modifier
						.padding(horizontal = ScreenHorizontalPadding)
						.animateItem(),
					Modifier.animateItem(),
					showSeeAllOption = true,
					onSeeAllClicked = onSeeAllSectionClicked
				)
			}
		}

		// Upcoming Section
		if (state.upcomingSection.tasks.isNotEmpty() && (state.selectedFilterId == 1 || state.selectedFilterId == 3)) {
			item { Spacer(Modifier.height(TaskSectionsSpacing)) }

			item(key = "upcoming_group") {
				ConcretedTaskSection(
					state.upcomingSection.copy(title = stringResource(R.string.upcoming_tasks)),
					onToggleSection,
					onHeaderOptionClicked,
					onCompletionToggle,
					onStarToggle,
					onOptionClicked,
					onTaskClick,
					Modifier
						.padding(horizontal = ScreenHorizontalPadding)
						.animateItem(),
					Modifier.animateItem(),
					showSeeAllOption = true,
					onSeeAllClicked = onSeeAllSectionClicked
				)
			}
		}

		// NoDate Section
		if (state.noDateSection.tasks.isNotEmpty() && (state.selectedFilterId == 1 || state.selectedFilterId == 5)) {
			item { Spacer(Modifier.height(TaskSectionsSpacing)) }

			item(key = "no_date_group") {
				ConcretedTaskSection(
					state.noDateSection.copy(title = stringResource(R.string.no_date)),
					onToggleSection,
					onHeaderOptionClicked,
					onCompletionToggle,
					onStarToggle,
					onOptionClicked,
					onTaskClick,
					Modifier
						.padding(horizontal = ScreenHorizontalPadding)
						.animateItem(),
					Modifier.animateItem(),
					showSeeAllOption = true,
					onSeeAllClicked = onSeeAllSectionClicked
				)
			}
		}

		// Recently Completed Section
		if (state.recentlyCompletedSection.tasks.isNotEmpty() && (state.selectedFilterId == 1 || state.selectedFilterId == 4)) {
			item { Spacer(Modifier.height(TaskSectionsSpacing)) }

			item(key = "recently_completed_header") {
				ConcretedTaskSection(
					state.recentlyCompletedSection.copy(title = stringResource(R.string.recently_completed)),
					onToggleSection,
					onHeaderOptionClicked,
					onCompletionToggle,
					onStarToggle,
					onOptionClicked,
					onTaskClick,
					Modifier
						.padding(horizontal = ScreenHorizontalPadding)
						.animateItem(),
					Modifier.animateItem(),
					showSeeAllOption = true,
					onSeeAllClicked = onSeeAllSectionClicked
				)
			}
		}

		// --------------- END ---------------
	}
}


@SuppressLint("UnusedMaterial3ScaffoldPaddingParameter")
@Composable
@Preview(uiMode = UI_MODE_NIGHT_YES)
private fun Preview() {
	PlantoTheme {
		Scaffold {
			HomeScreen(
				HomeUiState(
					categories = listOf(
						CategoryUiModel(1, "category"), CategoryUiModel(2, "category")
					), todaySection = TaskSectionUiModel(
						listOf(
							TaskUiModel(1, "task 1"),
							TaskUiModel(2, "task 2"),
							TaskUiModel(3, "task 3")
						), TaskSectionType.Today
					), overdueCount = 4
				), {})
		}
	}
}
