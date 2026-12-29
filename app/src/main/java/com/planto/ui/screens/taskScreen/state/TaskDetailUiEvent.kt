package com.planto.ui.screens.taskScreen.state

import com.planto.domain.recurrence.Recurrence
import com.planto.domain.usecase.task.TaskDeleteScope
import com.planto.domain.usecase.task.TaskEditScope
import com.planto.ui.model.CategoryUiModel
import com.planto.utils.simpleDate.PlantoDate
import com.planto.utils.simpleDate.SimpleDate

sealed interface TaskDetailUiEvent {
	data class LoadTask(val taskId: Int?) : TaskDetailUiEvent
	data object BackClicked : TaskDetailUiEvent
	data object UndoClicked : TaskDetailUiEvent
	data object SaveClicked : TaskDetailUiEvent
	data object SaveAndExit : TaskDetailUiEvent
	data object DiscardAndExit : TaskDetailUiEvent
	data object DismissSaveDiscardDialog : TaskDetailUiEvent
	data class TitleChanged(val title: String) : TaskDetailUiEvent
	data class DescriptionChanged(val description: String) : TaskDetailUiEvent
	data object ToggleComplete : TaskDetailUiEvent
	data object ToggleStar : TaskDetailUiEvent
	data object ToggleArchive : TaskDetailUiEvent
	data class DeleteClicked(val visible: Boolean) : TaskDetailUiEvent
	data object ConfirmDelete : TaskDetailUiEvent
	data class ConfirmDeleteWithScope(val scope: TaskDeleteScope) : TaskDetailUiEvent
	data class DateClicked(val field: DateFieldType) : TaskDetailUiEvent
	data class DatePicked(val date: PlantoDate) : TaskDetailUiEvent
	data class TimePicked(val time: SimpleDate) : TaskDetailUiEvent
	data object DismissDateTimePicker : TaskDetailUiEvent
	data class ClearDate(val field: DateFieldType) : TaskDetailUiEvent
	data class CategoryClicked(val visible: Boolean) : TaskDetailUiEvent
	data class CategorySelected(val categoryId: Int?) : TaskDetailUiEvent
	data class AddCategoryClicked(val visible: Boolean) : TaskDetailUiEvent
	data class AddCategory(val category: CategoryUiModel) : TaskDetailUiEvent
	data object AddSubtaskClicked : TaskDetailUiEvent
	data object AddReminderClicked : TaskDetailUiEvent
	data class RepeatClicked(val visible: Boolean) : TaskDetailUiEvent
	data class RecurrenceChanged(val recurrence: Recurrence?) : TaskDetailUiEvent
	data class ConfirmEditScope(val scope: TaskEditScope) : TaskDetailUiEvent
}
