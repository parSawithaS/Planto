package com.planto.domain.config

import com.planto.ui.model.CategoryUiModel
import com.planto.ui.model.task.TaskDateFilter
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
) : Serializable
