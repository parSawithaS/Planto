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
import com.planto.domain.config.FilterTasksConfig
import com.planto.ui.components.ScreenHorizontalPadding
import com.planto.ui.components.TaskSectionsSpacing
import com.planto.ui.components.task.ConcretedTaskSection
import com.planto.ui.components.task.EmptyTaskState
import com.planto.ui.model.CategoryUiModel
import com.planto.ui.model.task.TaskDateFilter.AllDates
import com.planto.ui.model.task.TaskDateFilter.NoDate
import com.planto.ui.model.task.TaskDateFilter.Overdue
import com.planto.ui.model.task.TaskDateFilter.RecentlyCompleted
import com.planto.ui.model.task.TaskDateFilter.Today
import com.planto.ui.model.task.TaskDateFilter.Upcoming
import com.planto.ui.model.task.TaskSectionType
import com.planto.ui.model.task.TaskSectionUiModel
import com.planto.ui.model.task.TaskUiModel
import com.planto.ui.screens.allTasks.filter.CategoryFilterRow
import com.planto.ui.screens.allTasks.filter.TaskDateFilterSelector
import com.planto.ui.screens.homeScreen.state.HomeUiEvent
import com.planto.ui.screens.homeScreen.state.HomeUiState
import com.planto.ui.theme.PlantoTheme

private val HomeTaskFilters = listOf(
	AllDates, Today, Overdue, Upcoming, RecentlyCompleted, NoDate
)

@SuppressLint("LocalContextGetResourceValueCall")
@Composable
fun HomeScreen(
	state: HomeUiState, onEvent: (HomeUiEvent) -> Unit, modifier: Modifier = Modifier
) {
	val onSeeAllClicked = {
		onEvent(
			HomeUiEvent.NavigateToAllTasks(
				FilterTasksConfig(selectedStatus = TaskSectionType.All, dateFilter = AllDates)
			)
		)
	}
	val onSeeAllSectionClicked = { section: TaskSectionUiModel ->
		val filter = when (section.type) {
			TaskSectionType.Completed, TaskSectionType.RecentlyCompleted -> FilterTasksConfig(
				selectedStatus = TaskSectionType.Completed, dateFilter = AllDates
			)

			TaskSectionType.Today -> FilterTasksConfig(
				selectedStatus = TaskSectionType.Doing, dateFilter = Today
			)

			TaskSectionType.Upcoming -> FilterTasksConfig(
				selectedStatus = TaskSectionType.Doing, dateFilter = Upcoming
			)

			TaskSectionType.Overdue -> FilterTasksConfig(
				selectedStatus = TaskSectionType.Doing, dateFilter = Overdue
			)

			TaskSectionType.NoDate -> FilterTasksConfig(
				selectedStatus = TaskSectionType.Doing, dateFilter = NoDate
			)

			else -> FilterTasksConfig(
				selectedStatus = TaskSectionType.Doing, dateFilter = AllDates
			)
		}.copy(selectedCategoryId = state.selectedCategoryId)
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

			val allCount = state.taskCountsMap[AllDates] ?: 0
			val todayCount = state.taskCountsMap[Today] ?: 0
			val upcomingCount = state.taskCountsMap[Upcoming] ?: 0
			val noDateCount = state.taskCountsMap[NoDate] ?: 0

			TimeSummaryGrid(
				allCount, todayCount, upcomingCount, noDateCount, onCardClick = { dateFilter ->
					onEvent(
						HomeUiEvent.NavigateToAllTasks(
							FilterTasksConfig(
								selectedStatus = TaskSectionType.All,
								dateFilter = dateFilter
							)
						)
					)
				}, modifier = Modifier.padding(horizontal = ScreenHorizontalPadding)
			)
		}

		// Spacer
		item {
			Spacer(Modifier.height(TaskSectionsSpacing * 0.75f))
		}

		// Overdue banner
		if ((state.taskCountsMap[Overdue] ?: 0) > 0) {
			item("overdue_banner") {
				OverdueBanner(
					count = state.taskCountsMap[Overdue] ?: 0,
					onReviewClick = {
						onEvent(
							HomeUiEvent.NavigateToAllTasks(
								FilterTasksConfig(
									selectedStatus = TaskSectionType.Doing,
									dateFilter = Overdue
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
		item("date_filter") {
			Spacer(Modifier.height(10.dp))
			TaskDateFilterSelector(
				TaskSectionType.All,
				state.selectedDateFilter,
				HomeTaskFilters,
				{ onEvent(HomeUiEvent.DateFilterSelected(it)) },
				Modifier.padding(horizontal = ScreenHorizontalPadding)
			)
		}

		// Category filter row
		item("category_filter_row") {
			Spacer(Modifier.height(10.dp))
			CategoryFilterRow(
				state.categories,
				state.selectedCategoryId,
				Modifier.padding(horizontal = ScreenHorizontalPadding),
				onCategorySelected = { onEvent(HomeUiEvent.CategorySelected(it)) },
				onAddCategoryClicked = { onEvent(HomeUiEvent.AddCategoryClicked(true)) }
			)
		}

		// No active tasks available
		if (state.selectedDateFilter == AllDates && state.selectedCategoryId == CategoryUiModel.ALL_ID) {
			if (state.activeVisibleCount <= 0) {
				item { Spacer(Modifier.height(TaskSectionsSpacing)) }

				item(key = "no_tasks") {
					val title = stringResource(R.string.no_active_tasks)
					val subtitle =
						stringResource(R.string.no_tasks_subtitle_without_filters_add_true)

					EmptyTaskState(
						title = title,
						subtitle = subtitle,
						onAddTaskClick = { onEvent(HomeUiEvent.AddTaskClicked(true)) },
						onClearFiltersClick = null,
						modifier = Modifier
							.padding(horizontal = ScreenHorizontalPadding)
							.animateItem()
					)
				}
			}
		} else {
			if (state.activeVisibleCount <= 0) {
				item { Spacer(Modifier.height(TaskSectionsSpacing)) }

				item(key = "no_tasks") {
					val title = stringResource(R.string.no_tasks_title)
					val subtitle = stringResource(R.string.no_tasks_subtitle_with_filters_add_false)

					EmptyTaskState(
						title = title,
						subtitle = subtitle,
						onClearFiltersClick = { onEvent(HomeUiEvent.ClearFiltersClicked) },
						modifier = Modifier
							.padding(horizontal = ScreenHorizontalPadding)
							.animateItem()
					)
				}
			}
		}

		// Today Tasks Section
		if (state.todaySection.tasks.isNotEmpty() && state.selectedDateFilter.equalsToEither(
				Today, AllDates
			)
		) {
			item { Spacer(Modifier.height(TaskSectionsSpacing)) }

			item(key = "today_group") {
				ConcretedTaskSection(
					state.todaySection.copy(title = stringResource(R.string.today)),
					{
//							onToggleSection,
//							onHeaderOptionClicked,
//							onCompletionToggle,
//							onStarToggle,
//							onOptionClicked,
//							onTaskClick,
//						onSeeAllClicked = onSeeAllSectionClicked
//
					},
					state.taskCountsMap[Today] ?: 0,
					Modifier
						.padding(horizontal = ScreenHorizontalPadding)
						.animateItem(),
					Modifier.animateItem(),
					showSeeAllOption = true,
				)
			}
		}

		// Overdue Tasks Section
		if (state.overdueSection.tasks.isNotEmpty() && state.selectedDateFilter.equalsToEither(
				Overdue, AllDates
			)
		) {
			item { Spacer(Modifier.height(TaskSectionsSpacing)) }

			item(key = "overdue_group") {
				ConcretedTaskSection(
					state.overdueSection.copy(title = stringResource(R.string.overdue)),
					{
//							onToggleSection,
//							onHeaderOptionClicked,
//							onCompletionToggle,
//							onStarToggle,
//							onOptionClicked,
//							onTaskClick,
//						onSeeAllClicked = onSeeAllSectionClicked
//
					},
					state.taskCountsMap[Overdue] ?: 0,

					Modifier
						.padding(horizontal = ScreenHorizontalPadding)
						.animateItem(),
					Modifier.animateItem(),
					showSeeAllOption = true
				)
			}
		}

		// Upcoming Section
		if (state.upcomingSection.tasks.isNotEmpty() && state.selectedDateFilter.equalsToEither(
				Upcoming, AllDates
			)
		) {
			item { Spacer(Modifier.height(TaskSectionsSpacing)) }

			item(key = "upcoming_group") {
				ConcretedTaskSection(
					state.upcomingSection.copy(title = stringResource(R.string.upcoming_tasks)),
					{
//							onToggleSection,
//							onHeaderOptionClicked,
//							onCompletionToggle,
//							onStarToggle,
//							onOptionClicked,
//							onTaskClick,
//						onSeeAllClicked = onSeeAllSectionClicked
//
					},
					state.taskCountsMap[Upcoming] ?: 0,
					Modifier
						.padding(horizontal = ScreenHorizontalPadding)
						.animateItem(),
					Modifier.animateItem(),
					showSeeAllOption = true,
				)
			}
		}

		// NoDate Section
		if (state.noDateSection.tasks.isNotEmpty() && state.selectedDateFilter.equalsToEither(
				NoDate, AllDates
			)
		) {
			item { Spacer(Modifier.height(TaskSectionsSpacing)) }

			item(key = "no_date_group") {
				ConcretedTaskSection(
					state.noDateSection.copy(title = stringResource(R.string.no_date)),
					{
//							onToggleSection,
//							onHeaderOptionClicked,
//							onCompletionToggle,
//							onStarToggle,
//							onOptionClicked,
//							onTaskClick,
//						onSeeAllClicked = onSeeAllSectionClicked
//
					},
					state.taskCountsMap[NoDate] ?: 0,
					Modifier
						.padding(horizontal = ScreenHorizontalPadding)
						.animateItem(),
					Modifier.animateItem(),
					showSeeAllOption = true,
				)
			}
		}

		// Recently Completed Section
		if (state.recentlyCompletedSection.tasks.isNotEmpty() && state.selectedDateFilter.equalsToEither(
				RecentlyCompleted, AllDates
			)
		) {
			item { Spacer(Modifier.height(TaskSectionsSpacing)) }

			item(key = "recently_completed_header") {
				ConcretedTaskSection(
					state.recentlyCompletedSection.copy(title = stringResource(R.string.recently_completed)),
					{
//							onToggleSection,
//							onHeaderOptionClicked,
//							onCompletionToggle,
//							onStarToggle,
//							onOptionClicked,
//							onTaskClick,
//						onSeeAllClicked = onSeeAllSectionClicked
//
					},
					state.taskCountsMap[RecentlyCompleted] ?: 0,
					Modifier
						.padding(horizontal = ScreenHorizontalPadding)
						.animateItem(),
					Modifier.animateItem(),
					showSeeAllOption = true,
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
					)
				), {})
		}
	}
}
