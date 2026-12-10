package com.planto.ui.model.task

import androidx.compose.ui.graphics.vector.ImageVector
import com.planto.utils.date.SimpleDate

/**
 * UI-only representation of a single task row.
 * Real data/business logic is intentionally left out of this module.
 */
data class TaskUiModel(
	val id: Int?,
	val title: String,
	val description: String = "",
	val categoryId: Int? = null,
	val categoryName: String? = null,
	val categoryIcon: ImageVector? = null,
	val dueDate: SimpleDate? = null,
	val completedDate: SimpleDate? = null,
	val createdDate: SimpleDate? = null,
	val isCompleted: Boolean = false,
	val isStarred: Boolean = false,
	val isArchived: Boolean = false,
	val urgency: TaskUrgency = TaskUrgency.None
)