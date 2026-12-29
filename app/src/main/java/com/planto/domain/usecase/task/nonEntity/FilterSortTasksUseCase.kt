package com.planto.domain.usecase.task.nonEntity

import com.planto.domain.operation.FilterTasksOperation
import com.planto.domain.operation.SortTasksOperation
import com.planto.domain.other.FilterTasksConfig
import com.planto.ui.model.task.SortOption
import com.planto.ui.model.task.TaskDateFilter
import com.planto.ui.model.task.TaskDateFilter.AllDates
import com.planto.ui.model.task.TaskDateFilter.RecentlyCompleted
import com.planto.ui.model.task.TaskStatusFilter
import com.planto.ui.model.task.TaskUiModel
import com.planto.utils.simpleDate.PlantoDate

class FilterSortTasksUseCase(
	private val filterOp: FilterTasksOperation,
	private val sortOp: SortTasksOperation
) {
	operator fun invoke(
		tasks: List<TaskUiModel>,
		config: FilterTasksConfig,
		sortOption: SortOption? = null
	): List<TaskUiModel> {
		val effectiveSort = sortOption ?: defaultSortFor(config.dateFilter)
		val filtered = filterOp.filterTasks(tasks, config)
		val sorted = sortOp.sortTasks(filtered, effectiveSort)
		return if (config.maxCount != null) sorted.take(config.maxCount) else sorted
	}

	operator fun invoke(
		tasks: List<TaskUiModel>,
		selectedStatus: TaskStatusFilter = TaskStatusFilter.All,
		selectedCategoryId: Int? = null,
		selectedDate: PlantoDate? = null,
		dateFilter: TaskDateFilter = AllDates,
		searchText: String = "",
		isArchivedView: Boolean = false,
		maxCount: Int? = null,
		sortOption: SortOption? = null
	): List<TaskUiModel> = invoke(
		tasks = tasks,
		config = FilterTasksConfig(
			selectedStatus = selectedStatus,
			selectedCategoryId = selectedCategoryId,
			selectedDate = selectedDate,
			dateFilter = dateFilter,
			searchText = searchText,
			isArchivedView = isArchivedView,
			maxCount = maxCount
		),
		sortOption = sortOption
	)

	private fun defaultSortFor(dateFilter: TaskDateFilter): SortOption = when (dateFilter) {
		RecentlyCompleted, TaskDateFilter.Completed -> SortOption.CompletedDateNewest
		else -> SortOption.DueDateNewest
	}
}
