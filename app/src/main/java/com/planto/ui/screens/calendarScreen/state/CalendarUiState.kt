package com.planto.ui.screens.calendarScreen.state

import com.planto.ui.model.CategoryUiModel
import com.planto.ui.model.task.TaskSectionType.Completed
import com.planto.ui.model.task.TaskSectionType.Doing
import com.planto.ui.model.task.TaskSectionUiModel
import com.planto.ui.model.task.TaskUiModel
import com.planto.ui.navigation.NavDest
import com.planto.utils.date.SimpleDate

/** Complete immutable state of the calendar screen. */
data class CalendarUiState(
	val tasks: List<TaskUiModel> = emptyList(),
	val categories: List<CategoryUiModel> = emptyList(),
	val sections: List<TaskSectionUiModel> = listOf(
		TaskSectionUiModel(emptyList(), Doing, Doing.defaultSortOption(), true),
		TaskSectionUiModel(emptyList(), Completed, Completed.defaultSortOption(), true)
	),
	val totalTaskCount: Int = 0,
	val completedTaskCount: Int = 0,

	val selectedDate: SimpleDate = SimpleDate.now,
	val selectedDestination: NavDest = NavDest.Calendar,
	val selectedCategoryId: Int? = null,	// Used in AddTaskBsh

	val addTaskVisibilityState: Boolean = false,
	val taskOptionVisibilityState: Boolean = false,
	val taskDeleteVisibilityState: Boolean = false,
	val addCategoryVisibilityState: Boolean = false,	// Used in AddTaskBsh

	val selectedTaskId: Int? = null
)