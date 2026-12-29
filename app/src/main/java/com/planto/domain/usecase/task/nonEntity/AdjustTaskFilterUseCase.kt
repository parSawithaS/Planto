package com.planto.domain.usecase.task.nonEntity

import com.planto.domain.other.FilterTasksConfig
import com.planto.ui.model.task.TaskDateFilter
import com.planto.ui.model.task.TaskStatusFilter

// Match different fields of FilterTasksConfig with each other.
// Stages :
//		1. Adjust date filter(Today, Upcoming...) based on selected status(Doing, Completed, All).
//		   Makes sure to show the valid date filters for the selected status;
//		   for instance if completed is selected, then overdue is invalid.
class AdjustTaskFilterUseCase {

	operator fun invoke(config: FilterTasksConfig): FilterTasksConfig {
		val available = getAvailableDateFilters(config.selectedStatus)
		val adjustedDateFilter = if (config.dateFilter !in available) TaskDateFilter.AllDates
		else config.dateFilter


		return config.copy(dateFilter = adjustedDateFilter)
	}

	fun getAvailableDateFilters(status: TaskStatusFilter): List<TaskDateFilter> = when (status) {
		TaskStatusFilter.All -> listOf(
			TaskDateFilter.AllDates,
			TaskDateFilter.Overdue,
			TaskDateFilter.Today,
			TaskDateFilter.Upcoming,
			TaskDateFilter.Completed,
			TaskDateFilter.NoDate
		)

		TaskStatusFilter.Doing -> listOf(
			TaskDateFilter.AllDates,
			TaskDateFilter.Overdue,
			TaskDateFilter.Today,
			TaskDateFilter.Upcoming,
			TaskDateFilter.NoDate
		)

		TaskStatusFilter.Completed -> listOf(
			TaskDateFilter.AllDates,
			TaskDateFilter.NoDate
		)
	}
}
