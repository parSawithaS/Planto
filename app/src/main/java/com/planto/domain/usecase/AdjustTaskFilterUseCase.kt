package com.planto.domain.usecase

import com.planto.domain.config.FilterTasksConfig
import com.planto.ui.model.task.TaskDateFilter
import com.planto.ui.model.task.TaskStatusFilter

class AdjustTaskFilterUseCase {

	operator fun invoke(config: FilterTasksConfig): FilterTasksConfig {
		val available = getAvailableDateFilters(config.selectedStatus)
		val adjustedDateFilter = if (config.dateFilter !in available) {
			TaskDateFilter.AllDates
		} else {
			config.dateFilter
		}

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
