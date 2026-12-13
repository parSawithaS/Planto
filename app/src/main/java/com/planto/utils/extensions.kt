package com.planto.utils

import android.content.Context
import android.graphics.drawable.Drawable
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.core.content.ContextCompat
import com.planto.ui.model.task.SortOption
import com.planto.ui.model.task.TaskSectionType
import com.planto.ui.model.task.TaskSectionType.Completed
import com.planto.ui.model.task.TaskSectionType.Doing
import com.planto.ui.model.task.TaskSectionUiModel
import com.planto.ui.model.task.TaskUiModel
import kotlin.contracts.ExperimentalContracts
import kotlin.contracts.contract

fun List<TaskSectionUiModel>.getSortOption(type: TaskSectionType) : SortOption = firstOrNull { it.type == type }?.sortOption ?: type.defaultSortOption()

fun <T>T.isNull() :Boolean = this == null
fun <T>T.isNotNull() :Boolean = this != null

fun List<TaskSectionUiModel>.updateTasks(
	doing: List<TaskUiModel>,
	completed: List<TaskUiModel>
) = map { section ->
	when (section.type) {
		Doing -> section.copy(tasks = doing)
		Completed -> section.copy(tasks = completed)
	}
}