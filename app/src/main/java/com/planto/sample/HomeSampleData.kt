package com.planto.sample

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.FitnessCenter
import androidx.compose.material.icons.outlined.GridView
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.School
import androidx.compose.material.icons.outlined.Work
import com.planto.ui.model.CategoryUiModel
import com.planto.ui.model.task.TaskSectionUiModel
import com.planto.ui.model.task.TaskUiModel
import com.planto.ui.model.task.TaskUrgency
import com.planto.ui.navigation.NavBottomDests
import com.planto.ui.screens.homeScreen.uiState.HomeUiState
import com.planto.ui.model.task.TaskSectionType
import com.planto.utils.date.SimpleDate

/**
 * Placeholder content used to render the screen until real data is wired in.
 * Delete this file once the data/domain layers are connected.
 */
object HomeSampleData {

	private val all = CategoryUiModel(
		id = CategoryUiModel.ALL_ID,
		name = "All",
		icon = Icons.Outlined.GridView,
	)

	private val work = CategoryUiModel(id = 1, name = "Work", icon = Icons.Outlined.Work)

	private val study = CategoryUiModel(id = 2, name = "Study", icon = Icons.Outlined.School)

	private val personal = CategoryUiModel(id = 3, name = "Personal", icon = Icons.Outlined.Home)

	private val health =
		CategoryUiModel(id = 4, name = "Health", icon = Icons.Outlined.FitnessCenter)

	private val doingTasks = listOf(
		TaskUiModel(
			id = 5,
			title = "Finish the Android app UI",
			description = "",
			categoryName = work.name,
			categoryIcon = work.icon,
			dueDate = SimpleDate.yesterday,
			isStarred = true,
			urgency = TaskUrgency.Overdue

		),
		TaskUiModel(
			id = 2,
			title = "Study Compose internals",
			description = "",
			categoryName = study.name,
			categoryIcon = study.icon,
			dueDate =  SimpleDate.tomorrow,
			isStarred = true,
			urgency = TaskUrgency.Urgent

		),
	)

	private val completedTasks = listOf(
		TaskUiModel(
			id = 3,
			title = "Read a book",
			description = "",
			categoryName = personal.name,
			categoryIcon = personal.icon,
			dueDate =  SimpleDate.now,
			isCompleted = true,
			urgency = TaskUrgency.Urgent

		),
		TaskUiModel(
			id = 4,
			title = "Go to the gym",
			description = "",
			categoryName = health.name,
			categoryIcon = health.icon,
			isCompleted = true,
			urgency = TaskUrgency.None
		),
	)

	val categories = listOf(all, work, study, personal, health)
	val tasks = doingTasks.plus(completedTasks)

	fun initialState(): HomeUiState = HomeUiState(
		tasks = tasks,
		categories = categories,
		selectedCategoryId = CategoryUiModel.ALL_ID,
		sections = listOf(
			TaskSectionUiModel(type = TaskSectionType.Doing, sortOption = TaskSectionType.Doing.defaultSortOption() ,
				isExpanded = true,
				tasks = doingTasks),
			TaskSectionUiModel(
				type = TaskSectionType.Completed,
				isExpanded = true,
				sortOption = TaskSectionType.Completed.defaultSortOption(),
				tasks = completedTasks
			),
		),
		selectedDestination = NavBottomDests.Home,
	)
}