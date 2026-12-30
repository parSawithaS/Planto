package com.planto.ui.screens.homeScreen.state

import com.planto.ui.model.CategoryUiModel
import com.planto.ui.model.task.TaskDateFilter
import com.planto.ui.model.task.TaskSectionType
import com.planto.ui.model.task.TaskSectionUiModel

data class HomeUiState(
	val categories: List<CategoryUiModel> = emptyList(),
	val selectedDateFilter: TaskDateFilter = TaskDateFilter.AllDates,
	val selectedCategoryId: Int? = CategoryUiModel.ALL_ID,

	val taskCountsMap: Map<TaskDateFilter, Int> = emptyMap(),
	val activeVisibleCount: Int = 0,
	val todaySection: TaskSectionUiModel = TaskSectionUiModel(emptyList(), TaskSectionType.Today),
	val overdueSection: TaskSectionUiModel = TaskSectionUiModel(
		emptyList(),
		TaskSectionType.Overdue
	),
	val recentlyCompletedSection: TaskSectionUiModel = TaskSectionUiModel(
		emptyList(),
		TaskSectionType.RecentlyCompleted
	),
	val upcomingSection: TaskSectionUiModel = TaskSectionUiModel(
		emptyList(),
		TaskSectionType.Upcoming
	),
	val noDateSection: TaskSectionUiModel = TaskSectionUiModel(
		emptyList(),
		TaskSectionType.NoDate
	),

	val searchText: String = "",
	val searchVisibilityState: Boolean = false,
	val addTaskVisibilityState: Boolean = false,
	val addCategoryVisibilityState: Boolean = false,
	val taskDeleteVisibilityState: Boolean = false,
	val visibleTaskOptionMenu: TaskSectionUiModel? = null,
	val selectedTaskIdToDelete: Int? = null
)