package com.planto.ui.screens.taskScreen.state

import androidx.annotation.StringRes
import com.planto.ui.model.CategoryUiModel
import com.planto.ui.model.task.TaskUiModel
import com.planto.utils.date.SimpleDate

enum class DateFieldType {
	CREATED, DUE, COMPLETED
}

data class DateFieldError(
	val field: DateFieldType,
	@param:StringRes val messageRes: Int
)

data class TaskDetailUiState(
	val task: TaskUiModel? = null,
	val categories: List<CategoryUiModel> = emptyList(),
	val canUndo: Boolean = false,
	val undoVersion: Int = 0,
	val hasChanges: Boolean = false,
	val deleteDialogVisible: Boolean = false,
	val saveDiscardDialogVisible: Boolean = false,
	val activeDatePickerField: DateFieldType? = null,
	val activeTimePickerField: DateFieldType? = null,
	val pendingPickedDate: SimpleDate? = null,
	val dateError: DateFieldError? = null,
	val categoryPickerVisible: Boolean = false,
	val addCategoryVisible: Boolean = false,
	val isLoading: Boolean = true
)
