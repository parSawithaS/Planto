package com.planto.domain.other

import com.planto.ui.model.CategoryUiModel
import com.planto.ui.model.task.TaskDateFilter
import com.planto.ui.model.task.TaskSectionUiModel
import com.planto.ui.model.task.TaskStatusFilter
import com.planto.utils.simpleDate.PlantoDate
import java.io.Serializable

data class FilterTasksConfig(
	val selectedStatus: TaskStatusFilter = TaskStatusFilter.All,
	val selectedCategoryId: Int? = CategoryUiModel.ALL_ID,
	val selectedDate: PlantoDate? = null,
	val dateFilter: TaskDateFilter = TaskDateFilter.AllDates,
	val searchText: String = "",
	val isArchivedView: Boolean = false,
	val maxCount: Int? = null
) : Serializable {

	companion object {
		fun fromTaskSection(section: TaskSectionUiModel): FilterTasksConfig {
			val status = if (section.tasks.all { it.isCompleted }) TaskStatusFilter.Completed
			else if (section.tasks.all { !it.isCompleted }) TaskStatusFilter.Doing
			else TaskStatusFilter.All

			val dateFilter = when {
				section.tasks.all { TaskRules.isToday(it) } -> TaskDateFilter.Today
				section.tasks.all { TaskRules.isUpcoming(it) } -> TaskDateFilter.Upcoming
				section.tasks.all { it.isCompleted } -> TaskDateFilter.Completed
				section.tasks.all { TaskRules.isOverdue(it) } -> TaskDateFilter.Overdue
				section.tasks.all { TaskRules.isNoDate(it) } -> TaskDateFilter.NoDate
				else -> TaskDateFilter.AllDates
			}

			return FilterTasksConfig(
				selectedStatus = status, dateFilter = dateFilter
			)
		}
	}
}
