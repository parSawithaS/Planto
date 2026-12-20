package com.planto.domain.usecase

import com.planto.domain.config.FilterSortTasksConfig
import com.planto.domain.rules.TaskRules
import com.planto.domain.rules.TaskRules.isToday
import com.planto.ui.model.CategoryUiModel
import com.planto.ui.model.task.SortOption
import com.planto.ui.model.task.SortOption.CompletedDateNewest
import com.planto.ui.model.task.SortOption.CompletedDateOldest
import com.planto.ui.model.task.SortOption.CreateDateNewest
import com.planto.ui.model.task.SortOption.CreateDateOldest
import com.planto.ui.model.task.SortOption.DueDateNewest
import com.planto.ui.model.task.SortOption.DueDateOldest
import com.planto.ui.model.task.SortOption.UrgencyASC
import com.planto.ui.model.task.SortOption.UrgencyDESC
import com.planto.ui.model.task.TaskDateFilter
import com.planto.ui.model.task.TaskSectionType
import com.planto.ui.model.task.TaskUiModel
import com.planto.utils.date.SimpleDate
import com.planto.utils.date.SimpleDate.Companion.isDateNone
import com.planto.utils.isNotNull

class FilterSortTasksUseCase {
	operator fun invoke(
		tasks: List<TaskUiModel>,
		sectionType: TaskSectionType,
		selectedCategoryId: Int? = null,
		selectedDate: SimpleDate? = null,
		dateFilter: TaskDateFilter? = null,
		sortOption: SortOption? = null,
		searchText: String = "",
		maxCount: Int? = null,
		isArchivedView: Boolean = false
	): List<TaskUiModel> {
		var filtered = tasks

		val isCompletedSection =
			sectionType == TaskSectionType.Completed || sectionType == TaskSectionType.RecentlyCompleted

		// Filtered for archived state
		filtered = filtered.filter { it.isArchived == isArchivedView }

		// Filtered for completed or active
		filtered = filtered.filter { it.isCompleted == isCompletedSection }

		// Filtered for selected category
		if (selectedCategoryId != null && selectedCategoryId != CategoryUiModel.ALL_ID)
			filtered = filtered.filter { it.categoryId == selectedCategoryId }

		// Filtered for searched text
		if (searchText.isNotBlank()) filtered =
			filtered.filter { TaskRules.searchRule(searchText, it) }

		// Filtered for selected data
		if (!selectedDate.isDateNone()) filtered =
			filtered.filter { TaskRules.dateMatchRule(selectedDate!!, it) }

		// Filtered for date filter
		filtered = when (dateFilter ?: sectionType.dateFilter()) {
			TaskDateFilter.AllDates -> filtered
			TaskDateFilter.Overdue -> getOverdueTasks(tasks)
			TaskDateFilter.Today -> getTodayTasks(tasks)
			TaskDateFilter.Upcoming -> getUpcomingTasks(filtered)
			TaskDateFilter.Past -> getPastTasks(filtered)
			TaskDateFilter.NoDate -> getNoDateTasks(filtered)
		}

		// Sorted based on the passed sort option, take only maxCount number of tasks
		return (if (sortOption.isNotNull()) sortTasks(filtered, sortOption!!) else filtered)
			.take(maxCount ?: Int.MAX_VALUE)
	}

	operator fun invoke(config: FilterSortTasksConfig) = invoke(
		tasks = config.tasks,
		sectionType = config.sectionType,
		selectedCategoryId = config.selectedCategoryId,
		selectedDate = config.selectedDate,
		dateFilter = config.dateFilter,
		sortOption = config.sortOption,
		searchText = config.searchText,
		isArchivedView = config.isArchivedView,
		maxCount = config.maxCount
	)

	private fun sortTasks(tasks: List<TaskUiModel>, option: SortOption): List<TaskUiModel> =
		when (option) {
			UrgencyASC -> tasks.sortedBy { it.urgency }
			UrgencyDESC -> tasks.sortedBy { it.urgency }.reversed()
			DueDateOldest -> tasks.sortedBy { it.dueDate }.reversed()
			DueDateNewest -> tasks.sortedBy { it.dueDate }
			CreateDateOldest -> tasks.sortedBy { it.createdDate }.reversed()
			CreateDateNewest -> tasks.sortedBy { it.createdDate }
			CompletedDateOldest -> tasks.sortedBy { it.completedDate }.reversed()
			CompletedDateNewest -> tasks.sortedBy { it.completedDate }
		}

	private fun getTodayTasks(
		tasks: List<TaskUiModel>
	): List<TaskUiModel> = tasks.filter { !it.isCompleted && !it.isArchived && isToday(it) }

	private fun getUpcomingTasks(tasks: List<TaskUiModel>) =
		tasks.filter { TaskRules.isUpcoming(it) }

	private fun getOverdueTasks(tasks: List<TaskUiModel>) = tasks.filter { TaskRules.isOverdue(it) }
	private fun getPastTasks(tasks: List<TaskUiModel>) = tasks.filter { TaskRules.isPast(it) }
	private fun getNoDateTasks(tasks: List<TaskUiModel>) = tasks.filter { TaskRules.isNoDate(it) }
}
