package com.planto.ui.model.task

import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import com.planto.R
import com.planto.utils.date.DateDisplayFormat
import com.planto.utils.date.SimpleDate
import com.planto.utils.isNotNull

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
) {
	val anyValidDate = !(dueDate?.isDateNone() ?: true) || (!(completedDate?.isDateNone()
		?: true) && isCompleted)
	val anyValidMeta = anyValidDate || (categoryIcon.isNotNull() && !categoryName.isNullOrEmpty())


	@Composable
	fun completedDateLabel(format: DateDisplayFormat,includeTime: Boolean) : String =
		//"${stringResource(R.string.completed)} ${
			completedDate?.toDisplayString(
				format, includeTime, isCompleted
			) ?: ""
		//}"

	@Composable
	fun dueDateLabel(format: DateDisplayFormat,includeTime: Boolean) : String =
		//"${if (isCompleted) stringResource(R.string.was_due_on) else stringResource(R.string.due_on)} " +
				dueDate!!.toDisplayString(format, includeTime, isCompleted)


	@Composable
	fun createdDateLabel(format: DateDisplayFormat, includeTime: Boolean) : String =
		"${stringResource(R.string.created)} ${
			createdDate!!.toDisplayString(
				format,includeTime
			).lowercase()
		}"

}