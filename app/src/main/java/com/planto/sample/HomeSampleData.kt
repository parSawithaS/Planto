package com.planto.sample

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.FitnessCenter
import androidx.compose.material.icons.outlined.GridView
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.School
import androidx.compose.material.icons.outlined.Work
import com.planto.ui.model.CategoryUiModel
import com.planto.ui.model.TaskSectionUiModel
import com.planto.ui.model.TaskUiModel
import com.planto.ui.navigation.NavBottomDests
import com.planto.ui.screens.homeScreen.HomeUiState
import com.planto.ui.screens.homeScreen.TaskSectionType
import com.planto.util.date.simpleDate.SimpleDate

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
			dueDate = SimpleDate(),
			isUrgent = true,
					isStarred = true

		),
		TaskUiModel(
			id = 2,
			title = "Study Compose internals",
			description = "",
			categoryName = study.name,
			categoryIcon = study.icon,
			dueDate =  SimpleDate(),
			isStarred = true
		),
	)

	private val completedTasks = listOf(
		TaskUiModel(
			id = 3,
			title = "Read a book",
			description = "",
			categoryName = personal.name,
			categoryIcon = personal.icon,
			dueDate =  SimpleDate(),
			isCompleted = true,
		),
		TaskUiModel(
			id = 4,
			title = "Go to the gym",
			description = "",
			categoryName = health.name,
			categoryIcon = health.icon,
			dueDate = SimpleDate(),
			isCompleted = true,
		),
	)

	fun initialState(): HomeUiState = HomeUiState(
		tasks = doingTasks.plus(completedTasks),
		categories = listOf(all, work, study, personal, health),
		selectedCategoryId = CategoryUiModel.ALL_ID,
		sections = listOf(
			TaskSectionUiModel(type = TaskSectionType.Doing, isExpanded = true),
			TaskSectionUiModel(
				type = TaskSectionType.Completed,
				isExpanded = true,
			),
		),
		selectedDestination = NavBottomDests.Home,
	)
}