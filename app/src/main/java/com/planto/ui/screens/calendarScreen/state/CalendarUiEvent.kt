package com.planto.ui.screens.calendarScreen.state

import com.planto.domain.other.FilterTasksConfig
import com.planto.domain.usecase.task.TaskDeleteScope
import com.planto.ui.model.CategoryUiModel
import com.planto.ui.model.task.TaskSectionType
import com.planto.ui.model.task.TaskSectionUiModel
import com.planto.ui.model.task.TaskUiModel
import com.planto.ui.navigation.NavDest
import com.planto.utils.simpleDate.PlantoDate

/** Every user intent the calendar screen can emit. */
sealed interface CalendarUiEvent {
	data class DateSelected(val date: PlantoDate) : CalendarUiEvent
	data class NavigationRequest(val destination: NavDest? = null) : CalendarUiEvent

	data class TaskCompletionToggled(val taskId: Int?) : CalendarUiEvent
	data class TaskStarToggled(val taskId: Int?) : CalendarUiEvent
	data class TaskClicked(val taskId: Int?) : CalendarUiEvent
	data class AddTaskClicked(val visibility: Boolean) : CalendarUiEvent
	data class AddTask(val task: TaskUiModel) : CalendarUiEvent
	data class TaskDeleteClicked(val visibility: Boolean, val taskId: Int? = null) : CalendarUiEvent
	data object DeleteTask : CalendarUiEvent
	data class ConfirmDeleteWithScope(val scope: TaskDeleteScope) : CalendarUiEvent
	data class TaskArchiveClicked(val taskId: Int?) : CalendarUiEvent
	data class SectionToggled(val section: TaskSectionType) : CalendarUiEvent
	data class AddCategoryClicked(val visibility: Boolean) : CalendarUiEvent
	data class AddCategory(val category: CategoryUiModel) : CalendarUiEvent
	data class CategorySelected(val categoryId: Int?) : CalendarUiEvent
	data class PreviewClicked(val seriesId: Int) : CalendarUiEvent

	data class TaskSectionOptionClicked(val section: TaskSectionUiModel?) : CalendarUiEvent
	data class DeleteAllCompletedOfSection(val section: TaskSectionUiModel?) : CalendarUiEvent
	data class DeleteAllOfSection(val section: TaskSectionUiModel?) : CalendarUiEvent
	data class ArchiveAllCompletedOfSection(val section: TaskSectionUiModel?) : CalendarUiEvent
	data class ArchiveAllOfSection(val section: TaskSectionUiModel?) : CalendarUiEvent
	data class NavigateToAllTasks(val filters: FilterTasksConfig) : CalendarUiEvent
}
