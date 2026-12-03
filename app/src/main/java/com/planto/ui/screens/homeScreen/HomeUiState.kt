package com.planto.ui.screens.homeScreen

import android.app.TaskInfo
import androidx.compose.ui.graphics.painter.BrushPainter
import com.planto.ui.model.CategoryUiModel
import com.planto.ui.model.TaskSectionUiModel
import com.planto.ui.model.TaskUiModel
import com.planto.ui.navigation.NavBottomDests
import com.planto.ui.navigation.NavDest
import com.planto.ui.screens.homeScreen.TaskSectionType.*

/** Complete immutable state of the home screen. */
data class HomeUiState(
	val tasks: List<TaskUiModel> = emptyList(),
	val categories: List<CategoryUiModel> = emptyList(),
	val selectedCategoryId: Int = CategoryUiModel.ALL_ID,
	val sections: List<TaskSectionUiModel> = emptyList(),
	val selectedDestination: NavBottomDests = NavBottomDests.Home,
	val addTaskState: Boolean = false,
	val addCategoryState: Boolean = false,
	val searchState: Boolean = false,
	val searchText: String = "",
	val moreOptionState: Boolean = false,
	val taskDeleteState: Int? = null,	// This field represent the task's id that is going to be deleted
	val navigateToRoute: String? = null
) {
	val totalTaskCount: Int
		get() = tasks.size

	val completedTaskCount: Int
		get() = tasks.count { it.isCompleted }

	val tasksForSection : (TaskSectionUiModel) -> List<TaskUiModel> = { section -> tasks.filter {
		when(section.type) {
			Doing -> !it.isCompleted
			Completed -> it.isCompleted
		}
	} }
}
