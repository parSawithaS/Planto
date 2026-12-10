package com.planto.ui.model.task

/** A collapsible group of tasks (e.g. "Doing" / "Completed"). */
data class TaskSectionUiModel(
	val tasks: List<TaskUiModel>,
	val type: TaskSectionType,
	val sortOption: SortOption,
	val isExpanded: Boolean = true
)