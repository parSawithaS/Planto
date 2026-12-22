package com.planto.domain.operation

import com.planto.domain.config.FilterTasksConfig
import com.planto.ui.model.task.TaskDateFilter
import com.planto.ui.model.task.TaskUiModel
import com.planto.utils.simpleDate.PlantoDate

interface FilterTasksOperation {
	fun matches(task: TaskUiModel, config: FilterTasksConfig): Boolean
	fun filterTasks(tasks: List<TaskUiModel>, config: FilterTasksConfig): List<TaskUiModel>
	fun matchesDateFilter(task: TaskUiModel, dateFilter: TaskDateFilter): Boolean

	fun getTodayTasks(tasks: List<TaskUiModel>): List<TaskUiModel>
	fun getUpcomingTasks(tasks: List<TaskUiModel>): List<TaskUiModel>
	fun getOverdueTasks(tasks: List<TaskUiModel>): List<TaskUiModel>
	fun getPastTasks(tasks: List<TaskUiModel>): List<TaskUiModel>
	fun getNoDateTasks(tasks: List<TaskUiModel>): List<TaskUiModel>
	fun getRecentlyCompletedTasks(tasks: List<TaskUiModel>): List<TaskUiModel>

	fun filterByArchivedState(tasks: List<TaskUiModel>, archived: Boolean): List<TaskUiModel>
	fun filterByCompletedState(tasks: List<TaskUiModel>, completed: Boolean): List<TaskUiModel>
	fun filterByCategory(tasks: List<TaskUiModel>, categoryId: Int?): List<TaskUiModel>
	fun filterBySearchText(tasks: List<TaskUiModel>, searchText: String): List<TaskUiModel>
	fun filterByDate(tasks: List<TaskUiModel>, date: PlantoDate): List<TaskUiModel>
}
