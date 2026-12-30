package com.planto.ui.screens.calendarScreen.state

import com.planto.ui.model.CategoryUiModel
import com.planto.ui.model.task.TaskSectionType
import com.planto.ui.model.task.TaskSectionUiModel
import com.planto.ui.model.task.TaskUiModel
import com.planto.ui.navigation.NavDest
import com.planto.utils.simpleDate.PlantoDate
import com.planto.utils.simpleDate.helpers.now

/** Complete immutable state of the calendar screen. */
data class CalendarUiState(
	val tasks: List<TaskUiModel> = emptyList(),
	val categories: List<CategoryUiModel> = emptyList(),
	val sections: List<TaskSectionUiModel> = listOf(
		TaskSectionUiModel(emptyList(), TaskSectionType.Doing),
		TaskSectionUiModel(emptyList(), TaskSectionType.Completed)
	),
	val repetitionPreviews: List<TaskUiModel> = emptyList(),
	val totalTaskCount: Int = 0,
	val completedTaskCount: Int = 0,

	val selectedDate: PlantoDate = PlantoDate.NormalDate(now),
	val selectedDestination: NavDest = NavDest.Calendar,
	val selectedCategoryId: Int? = CategoryUiModel.ALL_ID,

	val addTaskVisibilityState: Boolean = false,
	val taskDeleteVisibilityState: Boolean = false,
	val addCategoryVisibilityState: Boolean = false,

	val selectedTaskId: Int? = null,
	val visibleTaskOptionMenu: TaskSectionUiModel? = null
)
