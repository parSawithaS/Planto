package com.planto.ui.screens.categoryDetailScreen

import com.planto.domain.usecase.task.TaskDeleteScope
import com.planto.ui.model.task.TaskSectionType

sealed interface CategoryDetailUiEvent {
	data class LoadCategory(val categoryId: Int?) : CategoryDetailUiEvent

	data class SectionSelected(val section: TaskSectionType) : CategoryDetailUiEvent
	data class TaskCompletionToggled(val taskId: Int?) : CategoryDetailUiEvent
	data class TaskStarToggled(val taskId: Int?) : CategoryDetailUiEvent
	data class TaskClicked(val taskId: Int?) : CategoryDetailUiEvent
	data class TaskDeleteClicked(val visibility: Boolean, val taskId: Int? = null) : CategoryDetailUiEvent
	data class TaskArchiveClicked(val taskId: Int?) : CategoryDetailUiEvent
	data object DeleteTask : CategoryDetailUiEvent
	data class ConfirmDeleteWithScope(val scope: TaskDeleteScope) : CategoryDetailUiEvent
	data object PopBackStack : CategoryDetailUiEvent
}
