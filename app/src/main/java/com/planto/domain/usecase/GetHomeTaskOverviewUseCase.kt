package com.planto.domain.usecase

import com.planto.domain.config.FilterTasksConfig
import com.planto.domain.operation.EnumerateTasksOperation
import com.planto.ui.model.task.TaskDateFilter
import com.planto.ui.model.task.TaskStatusFilter
import com.planto.ui.model.task.TaskUiModel

data class HomeTaskOverview(
	val taskCountsMap: Map<TaskDateFilter, Int>,
	val activeVisibleCount: Int,
	val todayTasks: List<TaskUiModel>,
	val overdueTasks: List<TaskUiModel>,
	val upcomingTasks: List<TaskUiModel>,
	val recentlyCompletedTasks: List<TaskUiModel>,
	val noDateTasks: List<TaskUiModel>
)

class GetHomeTaskOverviewUseCase(
	private val filterAndSortTasks: FilterSortTasksUseCase,
	private val enumerateTasks: EnumerateTasksOperation
) {
	operator fun invoke(
		nonArchivedTasks: List<TaskUiModel>,
		searchText: String,
		selectedCategoryId: Int?,
		selectedDateFilter: TaskDateFilter,
		maxCount: Int = 5
	): HomeTaskOverview {
		val baseFilterConfig = FilterTasksConfig(
			selectedStatus = TaskStatusFilter.Doing,
			searchText = searchText,
			selectedCategoryId = selectedCategoryId,
			dateFilter = selectedDateFilter,
			maxCount = maxCount
		)

		val todayTasks = filterAndSortTasks(
			nonArchivedTasks,
			baseFilterConfig.copy(dateFilter = TaskDateFilter.Today)
		)
		val upcomingTasks = filterAndSortTasks(
			nonArchivedTasks,
			baseFilterConfig.copy(dateFilter = TaskDateFilter.Upcoming)
		)
		val recentlyCompleted = filterAndSortTasks(
			nonArchivedTasks,
			baseFilterConfig.copy(
				selectedStatus = TaskStatusFilter.Completed,
				dateFilter = TaskDateFilter.RecentlyCompleted
			)
		)
		val noDateTasks = filterAndSortTasks(
			nonArchivedTasks,
			baseFilterConfig.copy(dateFilter = TaskDateFilter.NoDate)
		)
		val overdueTasks = filterAndSortTasks(
			nonArchivedTasks,
			baseFilterConfig.copy(dateFilter = TaskDateFilter.Overdue)
		)

		val allCount = enumerateTasks.countTasks(
			nonArchivedTasks,
			FilterTasksConfig(
				selectedStatus = TaskStatusFilter.All,
				dateFilter = TaskDateFilter.AllDates
			)
		)
		val noDateCount = enumerateTasks.countTasks(
			nonArchivedTasks,
			FilterTasksConfig(
				selectedStatus = TaskStatusFilter.All,
				dateFilter = TaskDateFilter.NoDate
			)
		)
		val todayCount = enumerateTasks.countTasks(
			nonArchivedTasks,
			FilterTasksConfig(
				selectedStatus = TaskStatusFilter.All,
				dateFilter = TaskDateFilter.Today
			)
		)
		val upcomingCount = enumerateTasks.countTasks(
			nonArchivedTasks,
			FilterTasksConfig(
				selectedStatus = TaskStatusFilter.Doing,
				dateFilter = TaskDateFilter.Upcoming
			)
		)
		val overdueCount = enumerateTasks.countTasks(
			nonArchivedTasks,
			FilterTasksConfig(
				selectedStatus = TaskStatusFilter.Doing,
				dateFilter = TaskDateFilter.Overdue
			)
		)
		val completedCount = enumerateTasks.countTasks(
			nonArchivedTasks,
			FilterTasksConfig(
				selectedStatus = TaskStatusFilter.Completed,
				dateFilter = TaskDateFilter.RecentlyCompleted
			)
		)

		val activeVisibleCount = enumerateTasks.countTasks(nonArchivedTasks, baseFilterConfig)

		val countMap = mapOf(
			TaskDateFilter.AllDates to allCount,
			TaskDateFilter.Today to todayCount,
			TaskDateFilter.Upcoming to upcomingCount,
			TaskDateFilter.Overdue to overdueCount,
			TaskDateFilter.RecentlyCompleted to completedCount,
			TaskDateFilter.NoDate to noDateCount
		)

		return HomeTaskOverview(
			taskCountsMap = countMap,
			activeVisibleCount = activeVisibleCount,
			todayTasks = todayTasks,
			overdueTasks = overdueTasks,
			upcomingTasks = upcomingTasks,
			recentlyCompletedTasks = recentlyCompleted,
			noDateTasks = noDateTasks
		)
	}
}
