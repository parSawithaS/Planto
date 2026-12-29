package com.planto.domain.usecase.task

import com.planto.ui.model.task.TaskDateFilter
import com.planto.ui.model.task.TaskUiModel

enum class TaskDeleteScope { ONLY_THIS, THIS_AND_FUTURE }
enum class TaskEditScope { ONLY_THIS, THIS_AND_FUTURE, STOP_REPEAT }

data class HomeTaskOverview(
	val taskCountsMap: Map<TaskDateFilter, Int>,
	val activeVisibleCount: Int,
	val todayTasks: List<TaskUiModel>,
	val overdueTasks: List<TaskUiModel>,
	val upcomingTasks: List<TaskUiModel>,
	val recentlyCompletedTasks: List<TaskUiModel>,
	val noDateTasks: List<TaskUiModel>
)

data class TaskCounts(
	val total: Int,
	val active: Int,
	val completed: Int
)