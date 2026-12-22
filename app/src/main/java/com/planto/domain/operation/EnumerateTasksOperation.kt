package com.planto.domain.operation

import com.planto.domain.config.FilterTasksConfig
import com.planto.ui.model.task.TaskDateFilter
import com.planto.ui.model.task.TaskUiModel
import com.planto.utils.simpleDate.PlantoDate

interface EnumerateTasksOperation {
	fun countTasks(tasks: List<TaskUiModel>, config: FilterTasksConfig): Int

	fun countTasks(
		tasks: List<TaskUiModel>,
		completedStatus: Boolean = false,
		selectedCategoryId: Int? = null,
		selectedDate: PlantoDate? = null,
		dateFilter: TaskDateFilter = TaskDateFilter.AllDates,
		searchText: String = "",
		isArchivedView: Boolean = false
	): Int = countTasks(
		tasks = tasks,
		config = FilterTasksConfig(
			completedStatus = completedStatus,
			selectedCategoryId = selectedCategoryId,
			selectedDate = selectedDate,
			dateFilter = dateFilter,
			searchText = searchText,
			isArchivedView = isArchivedView
		)
	)
}
