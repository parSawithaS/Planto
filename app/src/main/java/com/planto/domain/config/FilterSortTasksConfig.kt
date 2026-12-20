package com.planto.domain.config

import com.planto.ui.model.task.SortOption
import com.planto.ui.model.task.TaskDateFilter
import com.planto.ui.model.task.TaskSectionType
import com.planto.ui.model.task.TaskUiModel
import com.planto.utils.date.SimpleDate

data class FilterSortTasksConfig(
	val tasks: List<TaskUiModel>,
	val sectionType: TaskSectionType,
	val selectedCategoryId: Int? = null,
	val selectedDate: SimpleDate? = null,
	val dateFilter: TaskDateFilter? = null,
	val sortOption: SortOption? = null,
	val searchText: String = "",
	val maxCount: Int? = null,
	val isArchivedView: Boolean = false
)
