package com.planto.domain.usecase.task.nonEntity

import com.planto.domain.other.FilterTasksConfig
import com.planto.ui.model.task.SortOption
import com.planto.ui.model.task.TaskDateFilter
import com.planto.ui.model.task.TaskSectionUiModel
import com.planto.ui.model.task.TaskStatusFilter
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
		if (baseConfig.dateFilter == TaskDateFilter.NoDate && baseConfig.selectedStatus == TaskStatusFilter.All) {
			val completedNoDate = filterAndSortCompleted(
				tasks,
				baseConfig.copy(
					selectedStatus = TaskStatusFilter.Completed,
					dateFilter = TaskDateFilter.NoDate
				),
				sortOption
			)
			val activeNoDate = filterAndSortActive(
				tasks,
				baseConfig.copy(
					selectedStatus = TaskStatusFilter.Doing,
					dateFilter = TaskDateFilter.NoDate
				),
				sortOption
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
			TaskStatusFilter.All -> {
				val overdue = filterAndSortActive(
					tasks,
					baseConfig.copy(
						selectedStatus = TaskStatusFilter.Doing,
						dateFilter = TaskDateFilter.Overdue
					),
					sortOption
				)
				val today = filterAndSortActive(
					tasks,
					baseConfig.copy(
						selectedStatus = TaskStatusFilter.Doing,
						dateFilter = TaskDateFilter.Today
					),
					sortOption
				)
				val upcoming = filterAndSortActive(
					tasks,
					baseConfig.copy(
						selectedStatus = TaskStatusFilter.Doing,
						dateFilter = TaskDateFilter.Upcoming
					),
					sortOption
				)
				val completed = filterAndSortCompleted(
					tasks,
					baseConfig.copy(
						selectedStatus = TaskStatusFilter.Completed,
						dateFilter = TaskDateFilter.Past
					),
					sortOption
				)

				// No date section in All times: completed tasks first, then active tasks
				val completedNoDate = filterAndSortCompleted(
					tasks,
					baseConfig.copy(
						selectedStatus = TaskStatusFilter.Completed,
						dateFilter = TaskDateFilter.NoDate
					),
					sortOption
				)
				val activeNoDate = filterAndSortActive(
					tasks,
					baseConfig.copy(
						selectedStatus = TaskStatusFilter.Doing,
						dateFilter = TaskDateFilter.NoDate
					),
					sortOption
				)
				val combinedNoDate = completedNoDate + activeNoDate

				listOf(
					TaskSectionUiModel(
						tasks = overdue,
						type = TaskDateFilter.Overdue,
						isExpanded = expandedMap[TaskDateFilter.Overdue] ?: true
					),
					TaskSectionUiModel(
						tasks = today,
						type = TaskDateFilter.Today,
						isExpanded = expandedMap[TaskDateFilter.Today] ?: true
					),
					TaskSectionUiModel(
						tasks = upcoming,
						type = TaskDateFilter.Upcoming,
						isExpanded = expandedMap[TaskDateFilter.Upcoming] ?: true
					),
					TaskSectionUiModel(
						tasks = completed,
						type = TaskDateFilter.Completed,
						isExpanded = expandedMap[TaskDateFilter.Completed] ?: true
					),
					TaskSectionUiModel(
						tasks = combinedNoDate,
						type = TaskDateFilter.NoDate,
						isExpanded = expandedMap[TaskDateFilter.NoDate] ?: true
					)
				)
			}

			TaskStatusFilter.Doing -> {
				val overdue = filterAndSortActive(
					tasks,
					baseConfig.copy(
						selectedStatus = TaskStatusFilter.Doing,
						dateFilter = TaskDateFilter.Overdue
					),
					sortOption
				)
				val today = filterAndSortActive(
					tasks,
					baseConfig.copy(
						selectedStatus = TaskStatusFilter.Doing,
						dateFilter = TaskDateFilter.Today
					),
					sortOption
				)
				val upcoming = filterAndSortActive(
					tasks,
					baseConfig.copy(
						selectedStatus = TaskStatusFilter.Doing,
						dateFilter = TaskDateFilter.Upcoming
					),
					sortOption
				)
				val noDate = filterAndSortActive(
					tasks,
					baseConfig.copy(
						selectedStatus = TaskStatusFilter.Doing,
						dateFilter = TaskDateFilter.NoDate
					),
					sortOption
				)

				listOf(
					TaskSectionUiModel(
						tasks = overdue,
						type = TaskDateFilter.Overdue,
						isExpanded = expandedMap[TaskDateFilter.Overdue] ?: true
					),
					TaskSectionUiModel(
						tasks = today,
						type = TaskDateFilter.Today,
						isExpanded = expandedMap[TaskDateFilter.Today] ?: true
					),
					TaskSectionUiModel(
						tasks = upcoming,
						type = TaskDateFilter.Upcoming,
						isExpanded = expandedMap[TaskDateFilter.Upcoming] ?: true
					),
					TaskSectionUiModel(
						tasks = noDate,
						type = TaskDateFilter.NoDate,
						isExpanded = expandedMap[TaskDateFilter.NoDate] ?: true
					)
				)
			}

			TaskStatusFilter.Completed -> {
				val completedWithDate = filterAndSortCompleted(
					tasks,
					baseConfig.copy(
						selectedStatus = TaskStatusFilter.Completed,
						dateFilter = TaskDateFilter.Past
					),
					sortOption
				)
				val completedNoDate = filterAndSortCompleted(
					tasks,
					baseConfig.copy(
						selectedStatus = TaskStatusFilter.Completed,
						dateFilter = TaskDateFilter.NoDate
					),
					sortOption
				)

				listOf(
					TaskSectionUiModel(
						tasks = completedWithDate,
						type = TaskDateFilter.AllDates,
						isExpanded = expandedMap[TaskDateFilter.AllDates] ?: true
					),
					TaskSectionUiModel(
						tasks = completedNoDate,
						type = TaskDateFilter.NoDate,
						isExpanded = expandedMap[TaskDateFilter.NoDate] ?: true
					)
				)
			}
		}
	}

	private fun filterAndSortActive(
		tasks: List<TaskUiModel>,
		config: FilterTasksConfig,
		sortOption: SortOption
	): List<TaskUiModel> {
		val result = filterAndSortTasks(tasks, config, sortOption)
		// Active tasks sorted by dueDate ASC (earliest due date first, nearest to today first)
		return result.sortedWith(compareBy(nullsLast()) { it.dueDate })
	}

	private fun filterAndSortCompleted(
		tasks: List<TaskUiModel>,
		config: FilterTasksConfig,
		sortOption: SortOption
	): List<TaskUiModel> {
		val result = filterAndSortTasks(tasks, config, sortOption)
		// Completed tasks sorted by completedDate DESC (most recently completed first)
		return result.sortedWith(compareByDescending(nullsLast()) {
			it.completedDate ?: it.dueDate
		})
	}
}
