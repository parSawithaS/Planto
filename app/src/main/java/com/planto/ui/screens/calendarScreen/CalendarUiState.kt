package com.planto.ui.screens.calendarScreen

import com.planto.ui.model.CategoryUiModel
import com.planto.ui.model.TaskSectionUiModel
import com.planto.ui.model.TaskUiModel
import com.planto.ui.navigation.NavBottomDests
import com.planto.ui.screens.homeScreen.TaskSectionType.*
import com.planto.utils.date.SimpleDate
import io.github.alirezajavan.shamsipicker.model.ShamsiDate

/** Complete immutable state of the calendar screen. */
data class CalendarUiState(
    val tasks: List<TaskUiModel> = emptyList(),
    val categories: List<CategoryUiModel> = emptyList(),
    val selectedCategoryId: Int = CategoryUiModel.ALL_ID,
    val selectedDate: SimpleDate = SimpleDate.now,
    val selectedDestination: NavBottomDests = NavBottomDests.Calendar,
    val addTaskVisibilityState: Boolean = false,
    val addCategoryVisibilityState: Boolean = false,
    val taskDeleteVisibilityState: Boolean = false,
    val taskIdToDelete: Int? = null,
    val navigateToRoute: String? = null
) {
    val totalTaskCount: Int
        get() = tasks.size

    val completedTaskCount: Int
        get() = tasks.count { it.isCompleted }
}
