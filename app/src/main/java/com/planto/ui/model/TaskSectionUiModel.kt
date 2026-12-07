package com.planto.ui.model

import com.planto.ui.screens.homeScreen.SortOption
import com.planto.ui.screens.homeScreen.TaskSectionType

/** A collapsible group of tasks (e.g. "Doing" / "Completed"). */
data class TaskSectionUiModel(
	val tasks: List<TaskUiModel>,
	val type: TaskSectionType,
	val sortOption: SortOption,
	val isExpanded: Boolean = true
)