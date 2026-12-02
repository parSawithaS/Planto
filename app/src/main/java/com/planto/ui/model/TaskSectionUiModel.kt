package com.planto.ui.model

import com.planto.ui.screens.homeScreen.TaskSectionType

/** A collapsible group of tasks (e.g. "Doing" / "Completed"). */
data class TaskSectionUiModel(
	val type: TaskSectionType,
	val tasks: List<TaskUiModel> = emptyList(),
	val isExpanded: Boolean = true,
)