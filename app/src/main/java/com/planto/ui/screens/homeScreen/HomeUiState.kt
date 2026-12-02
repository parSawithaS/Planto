package com.planto.ui.screens.homeScreen

import android.app.TaskInfo
import androidx.compose.ui.graphics.painter.BrushPainter
import com.planto.ui.model.CategoryUiModel
import com.planto.ui.model.TaskSectionUiModel
import com.planto.ui.navigation.NavBottomDests
import com.planto.ui.navigation.NavDest

/** Complete immutable state of the home screen. */
data class HomeUiState(
	val categories: List<CategoryUiModel> = emptyList(),
	val selectedCategoryId: Int = CategoryUiModel.ALL_ID,
	val sections: List<TaskSectionUiModel> = emptyList(),
	val selectedDestination: NavBottomDests = NavBottomDests.Home,
	val addTaskState: Boolean = false,
	val addCategoryState: Boolean = false,
	val searchState: Boolean = false,
	val searchText: String = "",
	val moreOptionState: Boolean = false,
	val taskOptionState: Pair<Int, Boolean>? = null,
	val navigateToRoute: String? = null
) {
	val totalTaskCount: Int
		get() = sections.sumOf { it.tasks.size }

	val completedTaskCount: Int
		get() = sections.sumOf { section -> section.tasks.count { it.isCompleted } }
}
