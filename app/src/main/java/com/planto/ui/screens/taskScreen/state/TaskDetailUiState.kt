package com.planto.ui.screens.taskScreen.state

import com.planto.ui.model.CategoryUiModel
import com.planto.ui.model.task.TaskUiModel
import com.planto.utils.simpleDate.PlantoDate

enum class DateFieldType {
	CREATED, DUE, COMPLETED
}

data class TaskDetailUiState(
	val task: TaskUiModel? = null,
	val categories: List<CategoryUiModel> = emptyList(),
	val canUndo: Boolean = false,
	val undoVersion: Int = 0,
	val hasChanges: Boolean = false,
	val deleteDialogVisible: Boolean = false,
	val saveDiscardDialogVisible: Boolean = false,
	val repeatPickerVisible: Boolean = false,
	val editScopeDialogVisible: Boolean = false,
	val activeDatePickerField: DateFieldType? = null,
	val activeTimePickerField: DateFieldType? = null,
	val pendingPickedDate: PlantoDate? = null,
	val categoryPickerVisible: Boolean = false,
	val addCategoryVisible: Boolean = false,
	val isLoading: Boolean = true
)
