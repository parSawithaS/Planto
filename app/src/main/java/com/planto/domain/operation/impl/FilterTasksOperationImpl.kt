package com.planto.domain.operation.impl

import com.planto.domain.operation.FilterTasksOperation
import com.planto.domain.other.FilterTasksConfig
import com.planto.domain.other.TaskRules
import com.planto.ui.model.CategoryUiModel
import com.planto.ui.model.task.TaskDateFilter
import com.planto.ui.model.task.TaskDateFilter.AllDates
import com.planto.ui.model.task.TaskDateFilter.NoDate
import com.planto.ui.model.task.TaskDateFilter.Overdue
import com.planto.ui.model.task.TaskDateFilter.Past
import com.planto.ui.model.task.TaskDateFilter.RecentlyCompleted
import com.planto.ui.model.task.TaskDateFilter.Today
import com.planto.ui.model.task.TaskDateFilter.Upcoming
import com.planto.ui.model.task.TaskStatusFilter
import com.planto.ui.model.task.TaskUiModel
import com.planto.utils.simpleDate.PlantoDate
import com.planto.utils.simpleDate.isDateNone

class FilterTasksOperationImpl : FilterTasksOperation {

	override fun matches(task: TaskUiModel, config: FilterTasksConfig): Boolean {
		if (task.isArchived != config.isArchivedView) return false
		when (config.selectedStatus) {
			TaskStatusFilter.Doing -> if (task.isCompleted) return false
			TaskStatusFilter.Completed -> if (!task.isCompleted) return false
			TaskStatusFilter.All -> {}
		}

		val matchAllCategories =
			config.selectedCategoryId == CategoryUiModel.ALL_ID || config.selectedCategoryId == null
		if (!matchAllCategories && task.category?.id != config.selectedCategoryId) return false

		if (!TaskRules.searchRule(config.searchText, task)) return false

		val selectedDate = config.selectedDate
		if (!selectedDate.isDateNone() && !TaskRules.dateMatchRule(selectedDate!!, task)) {
			return false
		}

		return matchesDateFilter(task, config.dateFilter)
	}

	override fun filterTasks(
		tasks: List<TaskUiModel>,
		config: FilterTasksConfig
	): List<TaskUiModel> = tasks.filter { matches(it, config) }

	override fun matchesDateFilter(task: TaskUiModel, dateFilter: TaskDateFilter): Boolean =
		when (dateFilter) {
			AllDates -> true
			Overdue -> TaskRules.isOverdue(task)
			Today -> TaskRules.isToday(task)
			Upcoming -> TaskRules.isUpcoming(task)
			Past -> TaskRules.isPast(task)
			NoDate -> TaskRules.isNoDate(task)
			RecentlyCompleted -> task.isCompleted
			TaskDateFilter.Doing -> !task.isCompleted
			TaskDateFilter.Completed -> task.isCompleted
		}

	override fun getTodayTasks(tasks: List<TaskUiModel>): List<TaskUiModel> =
		tasks.filter { TaskRules.isToday(it) }

	override fun getUpcomingTasks(tasks: List<TaskUiModel>): List<TaskUiModel> =
		tasks.filter { TaskRules.isUpcoming(it) }

	override fun getOverdueTasks(tasks: List<TaskUiModel>): List<TaskUiModel> =
		tasks.filter { TaskRules.isOverdue(it) }

	override fun getPastTasks(tasks: List<TaskUiModel>): List<TaskUiModel> =
		tasks.filter { TaskRules.isPast(it) }

	override fun getNoDateTasks(tasks: List<TaskUiModel>): List<TaskUiModel> =
		tasks.filter { TaskRules.isNoDate(it) }

	override fun getRecentlyCompletedTasks(tasks: List<TaskUiModel>): List<TaskUiModel> =
		filterByCompletedState(tasks, true)

	override fun filterByCompletedState(
		tasks: List<TaskUiModel>,
		completed: Boolean
	): List<TaskUiModel> = tasks.filter { it.isCompleted == completed }

	override fun filterByArchivedState(
		tasks: List<TaskUiModel>,
		archived: Boolean
	): List<TaskUiModel> = tasks.filter { it.isArchived == archived }

	override fun filterByCategory(
		tasks: List<TaskUiModel>,
		categoryId: Int?
	): List<TaskUiModel> = tasks.filter {
		categoryId == CategoryUiModel.ALL_ID || categoryId == null || it.category?.id == categoryId
	}

	override fun filterBySearchText(
		tasks: List<TaskUiModel>,
		searchText: String
	): List<TaskUiModel> = tasks.filter { TaskRules.searchRule(searchText, it) }

	override fun filterByDate(
		tasks: List<TaskUiModel>,
		date: PlantoDate
	): List<TaskUiModel> = tasks.filter { TaskRules.dateMatchRule(date, it) }
}
