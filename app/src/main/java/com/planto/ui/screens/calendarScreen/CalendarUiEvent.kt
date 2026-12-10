package com.planto.ui.screens.calendarScreen

import com.planto.data.localDB.entity.CategoryEntity
import com.planto.data.localDB.entity.TaskEntity
import com.planto.ui.navigation.NavBottomDests
import com.planto.utils.date.SimpleDate

/** Every user intent the calendar screen can emit. */
sealed interface CalendarUiEvent {

    data class DateSelected(val date: SimpleDate) : CalendarUiEvent

    data object AddTaskClicked : CalendarUiEvent

    data class TaskCompletionToggled(val taskId: Int?) : CalendarUiEvent
    data class TaskStarToggled(val taskId: Int?) : CalendarUiEvent
    data class TaskClicked(val taskId: Int?) : CalendarUiEvent
    data class TaskDeleteClicked(val taskId: Int?) : CalendarUiEvent

    data class DestinationSelected(
        val destination: NavBottomDests
    ) : CalendarUiEvent

    data class AddTask(val task: TaskEntity) : CalendarUiEvent
    data object AddCategoryClicked : CalendarUiEvent
    data class AddCategory(val category: CategoryEntity) : CalendarUiEvent

    data object DeleteTask : CalendarUiEvent

    data object ScreenEventDismissed : CalendarUiEvent
}
