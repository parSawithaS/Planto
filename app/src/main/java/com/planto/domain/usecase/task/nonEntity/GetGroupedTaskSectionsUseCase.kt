package com.planto.domain.usecase.task.nonEntity

import com.planto.domain.other.FilterTasksConfig
import com.planto.ui.model.task.SortOption
import com.planto.ui.model.task.TaskDateFilter
import com.planto.ui.model.task.TaskSectionUiModel
import com.planto.ui.model.task.TaskStatusFilter.All
import com.planto.ui.model.task.TaskStatusFilter.Completed
import com.planto.ui.model.task.TaskStatusFilter.Doing
import com.planto.ui.model.task.TaskUiModel

class GetGroupedTaskSectionsUseCase(
	private val filterAndSortTasks: FilterSortTasksUseCase
) {
	operator fun invoke(
		tasks: List<TaskUiModel>,
		baseConfig: FilterTasksConfig,
		sortOption: SortOption,
		expandedMap: Map<TaskDateFilter, Boolean>
	): List<TaskSectionUiModel> {
		if (baseConfig.dateFilter == TaskDateFilter.NoDate && baseConfig.selectedStatus == All) {
			val completedNoDate = filterAndSortTasks(
				tasks, baseConfig.copy(
					selectedStatus = Completed, dateFilter = TaskDateFilter.NoDate
				), sortOption
			)
			val activeNoDate = filterAndSortTasks(
				tasks, baseConfig.copy(
					selectedStatus = Doing, dateFilter = TaskDateFilter.NoDate
				), sortOption
			)
			val combined = completedNoDate + activeNoDate
			return listOf(
				TaskSectionUiModel(
					tasks = combined,
					type = TaskDateFilter.NoDate,
					isExpanded = expandedMap[TaskDateFilter.NoDate] ?: true
				)
			)
		}

		if (baseConfig.dateFilter != TaskDateFilter.AllDates) return emptyList()

		return when (baseConfig.selectedStatus) {
			All -> {
				val overdue = filterAndSortTasks(
					tasks,
					baseConfig.copy(selectedStatus = Doing, dateFilter = TaskDateFilter.Overdue),
					sortOption
				)
				val today = filterAndSortTasks(
					tasks,
					baseConfig.copy(selectedStatus = Doing, dateFilter = TaskDateFilter.Today),
					sortOption
				)
				val upcoming = filterAndSortTasks(
					tasks,
					baseConfig.copy(selectedStatus = Doing, dateFilter = TaskDateFilter.Upcoming),
					sortOption
				)
				val completed = filterAndSortTasks(
					tasks,
					baseConfig.copy(selectedStatus = Completed, dateFilter = TaskDateFilter.Past),
					sortOption
				)

				// No date section in All times: completed tasks first, then active tasks
				val completedNoDate = filterAndSortTasks(
					tasks, baseConfig.copy(
						selectedStatus = Completed, dateFilter = TaskDateFilter.NoDate
					), sortOption
				)
				val activeNoDate = filterAndSortTasks(
					tasks, baseConfig.copy(
						selectedStatus = Doing, dateFilter = TaskDateFilter.NoDate
					), sortOption
				)
				val combinedNoDate = completedNoDate + activeNoDate

				listOf(
					TaskSectionUiModel(
						tasks = overdue,
						type = TaskDateFilter.Overdue,
						isExpanded = expandedMap[TaskDateFilter.Overdue] ?: true
					), TaskSectionUiModel(
						tasks = today,
						type = TaskDateFilter.Today,
						isExpanded = expandedMap[TaskDateFilter.Today] ?: true
					), TaskSectionUiModel(
						tasks = upcoming,
						type = TaskDateFilter.Upcoming,
						isExpanded = expandedMap[TaskDateFilter.Upcoming] ?: true
					), TaskSectionUiModel(
						tasks = completed,
						type = TaskDateFilter.Completed,
						isExpanded = expandedMap[TaskDateFilter.Completed] ?: true
					), TaskSectionUiModel(
						tasks = combinedNoDate,
						type = TaskDateFilter.NoDate,
						isExpanded = expandedMap[TaskDateFilter.NoDate] ?: true
					)
				)
			}

			Doing -> {
				val overdue = filterAndSortTasks(
					tasks,
					baseConfig.copy(selectedStatus = Doing, dateFilter = TaskDateFilter.Overdue),
					sortOption
				)
				val today = filterAndSortTasks(
					tasks,
					baseConfig.copy(selectedStatus = Doing, dateFilter = TaskDateFilter.Today),
					sortOption
				)
				val upcoming = filterAndSortTasks(
					tasks,
					baseConfig.copy(selectedStatus = Doing, dateFilter = TaskDateFilter.Upcoming),
					sortOption
				)
				val noDate = filterAndSortTasks(
					tasks, baseConfig.copy(
						selectedStatus = Doing, dateFilter = TaskDateFilter.NoDate
					), sortOption
				)

				listOf(
					TaskSectionUiModel(
						tasks = overdue,
						type = TaskDateFilter.Overdue,
						isExpanded = expandedMap[TaskDateFilter.Overdue] ?: true
					), TaskSectionUiModel(
						tasks = today,
						type = TaskDateFilter.Today,
						isExpanded = expandedMap[TaskDateFilter.Today] ?: true
					), TaskSectionUiModel(
						tasks = upcoming,
						type = TaskDateFilter.Upcoming,
						isExpanded = expandedMap[TaskDateFilter.Upcoming] ?: true
					), TaskSectionUiModel(
						tasks = noDate,
						type = TaskDateFilter.NoDate,
						isExpanded = expandedMap[TaskDateFilter.NoDate] ?: true
					)
				)
			}

			Completed -> {
				val completedWithDate = filterAndSortTasks(
					tasks, baseConfig.copy(
						selectedStatus = Completed, dateFilter = TaskDateFilter.Past
					), sortOption
				)
				val completedNoDate = filterAndSortTasks(
					tasks, baseConfig.copy(
						selectedStatus = Completed, dateFilter = TaskDateFilter.NoDate
					), sortOption
				)
				listOf(
					TaskSectionUiModel(
						tasks = completedWithDate,
						type = TaskDateFilter.AllDates,
						isExpanded = expandedMap[TaskDateFilter.AllDates] ?: true
					), TaskSectionUiModel(
						tasks = completedNoDate,
						type = TaskDateFilter.NoDate,
						isExpanded = expandedMap[TaskDateFilter.NoDate] ?: true
					)
				)
			}
		}
	}
}
