package com.planto.domain.usecase

import com.planto.domain.rules.TaskRules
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
import com.planto.ui.model.task.TaskSectionType
import com.planto.ui.model.task.TaskUiModel
import com.planto.utils.date.SimpleDate

class FilterAndSortTasksUseCase {
	operator fun invoke(
		tasks: List<TaskUiModel>,
		sectionType: TaskSectionType,
		selectedCategoryId: Int? = null,
		selectedData: SimpleDate? = null,
		sortOption: SortOption = UrgencyASC,
		searchText: String = "",
		searchVisible: Boolean = false,
		isArchivedView: Boolean  = false
	): List<TaskUiModel> {
		// Filtered for section(Doing, Completed)
		var filtered = tasks.filter { if (sectionType == TaskSectionType.Completed) it.isCompleted else !it.isCompleted }

		// Filtered for archived state
		filtered = filtered.filter { it.isArchived == isArchivedView }

		// Filtered for selected category
		if (selectedCategoryId != null && selectedCategoryId != CategoryUiModel.ALL_ID)
			filtered = filtered.filter { it.categoryId == selectedCategoryId }


		// Filtered for searched text
		if (searchText.isNotBlank() && (isArchivedView || searchVisible))
			filtered = filtered.filter { TaskRules.searchRule(searchText, it) }


		// Filtered for selected data
		if (!(selectedData?.isDateNone() ?: true))
			filtered = filtered.filter { TaskRules.dateMatchRule(selectedData, it) }

		// Sorted based on the passed sort option
		return sortTasks(filtered, sortOption)
	}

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
}
