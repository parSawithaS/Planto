package com.planto.ui.model.task

import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource
import com.planto.R
import com.planto.domain.recurrence.Recurrence
import com.planto.ui.model.CategoryUiModel
import com.planto.utils.isNotNull
import com.planto.utils.simpleDate.PlantoDate
import com.planto.utils.simpleDate.isDateNone
import com.planto.utils.simpleDate.model.DateDisplayFormat
import com.planto.utils.simpleDate.toDisplayString
import java.io.Serializable

/**
 * UI-only representation of a single task row.
 * Real data/business logic is intentionally left out of this module.
 */
data class TaskUiModel(
	val id: Int?,
	val title: String,
	val description: String = "",
	val category: CategoryUiModel? = null,
	val dueDate: PlantoDate? = null,
	val completedDate: PlantoDate? = null,
	val createdDate: PlantoDate? = null,
	val isCompleted: Boolean = false,
	val isStarred: Boolean = false,
	val isArchived: Boolean = false,
	val urgency: TaskUrgency = TaskUrgency.None,
	val seriesId: Int? = null,
	val occurrenceDay: Long? = null,
	val recurrence: Recurrence? = null
) : Serializable {
	val isRepeating = seriesId != null && recurrence != null
	val anyValidDate =
		(!dueDate.isDateNone() && !isCompleted) || (!completedDate.isDateNone() && isCompleted)
	val anyValidMeta =
		anyValidDate || !category?.name.isNullOrEmpty() || category?.nameRes.isNotNull() || isRepeating

	@Composable
	fun completedDateLabel(format: DateDisplayFormat, includeTime: Boolean = !isCompleted): String =
		stringResource(
			R.string.completed_at_date,
			completedDate.toDisplayString(format, includeTime)
		)

	@Composable
	fun dueDateLabel(format: DateDisplayFormat, includeTime: Boolean = !isCompleted): String =
		stringResource(R.string.due, dueDate.toDisplayString(format, includeTime))

	@Composable
	fun createdDateLabel(format: DateDisplayFormat, includeTime: Boolean): String =
		"${stringResource(R.string.created)} ${
			createdDate.toDisplayString(
				format, includeTime
			).lowercase()
		}"
}
