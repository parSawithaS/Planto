package com.planto.ui.screens.homeScreen.state

import com.planto.ui.model.CategoryUiModel
import com.planto.ui.model.task.TaskSectionType
import com.planto.ui.model.task.TaskSectionUiModel

data class HomeUiState(
	val categories: List<CategoryUiModel> = emptyList(),
	val selectedFilterId: Int = 1,

	val overdueCount: Int = 0,
	val allCount: Int = 0,
	val todaySection: TaskSectionUiModel = TaskSectionUiModel(emptyList(), TaskSectionType.Today),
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
	val taskOptionVisibilityState: Boolean = false,
	val taskDeleteVisibilityState: Boolean = false,
	val selectedTaskId: Int? = null
)
