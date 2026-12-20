package com.planto.ui.model.task

import com.planto.ui.model.task.SortOption.UrgencyASC

/** A collapsible group of tasks (e.g. "Doing" / "Completed"). */
data class TaskSectionUiModel(
	val tasks: List<TaskUiModel>,
	val type: TaskSectionType,
	val title: String = type.toString(),
	val sortOption: SortOption = UrgencyASC,
	val isExpanded: Boolean = true
)