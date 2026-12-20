package com.planto.domain.config

import android.os.Parcelable
import com.planto.ui.model.CategoryUiModel
import com.planto.ui.model.task.SortOption
import com.planto.ui.model.task.TaskDateFilter
import com.planto.ui.model.task.TaskSectionType
import com.planto.ui.model.task.TaskSectionUiModel
import kotlinx.parcelize.Parcelize

@Parcelize
data class AllTasksScreenFilterConfig(
	val selectedStatus: TaskSectionType = TaskSectionType.Doing,
	val selectedDateFilter: TaskDateFilter = TaskDateFilter.AllDates,
	val selectedCategoryId: Int? = CategoryUiModel.ALL_ID,
	val archivedSelectedCategoryId: Int? = CategoryUiModel.ALL_ID,
	val sortOption: SortOption = SortOption.UrgencyASC,
	val searchText: String = ""
) : Parcelable {
	companion object {
		val defaultNoFilter = AllTasksScreenFilterConfig()

		fun fromTaskSection(
			section: TaskSectionUiModel,
			selectedCategoryId: Int?,
			searchText: String
		): AllTasksScreenFilterConfig =
			AllTasksScreenFilterConfig(
				selectedStatus = TaskSectionType.Doing,
				selectedDateFilter = TaskDateFilter.AllDates,
				selectedCategoryId = selectedCategoryId,
				sortOption = section.sortOption,
				searchText = searchText
			)

	}
}
