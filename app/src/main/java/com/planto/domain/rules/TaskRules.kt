package com.planto.domain.rules

import com.planto.data.localDB.entity.TaskEntity
import com.planto.ui.model.task.TaskUiModel
import com.planto.ui.model.task.TaskUrgency
import com.planto.utils.isNotNull
import com.planto.utils.simpleDate.PlantoDate
import com.planto.utils.simpleDate.helpers.isNow
import com.planto.utils.simpleDate.helpers.now
import com.planto.utils.simpleDate.helpers.stripTimeDetails
import com.planto.utils.simpleDate.isAfter
import com.planto.utils.simpleDate.isBefore
import com.planto.utils.simpleDate.isDateNone
import com.planto.utils.simpleDate.matchesDate
import com.planto.utils.simpleDate.stripTimeDetails
import com.planto.utils.warningLog

object TaskRules {
	private fun urgencyRule(
		dueDate: PlantoDate?,
		completedDate: PlantoDate?,
		isCompleted: Boolean
	): TaskUrgency {
		val tempModel = TaskUiModel(
			id = null,
			title = "",
			dueDate = dueDate,
			completedDate = completedDate,
			isCompleted = isCompleted
		)
		return if (!isCompleted) when {
			dueDate?.isDateNone() ?: true -> TaskUrgency.None
			isToday(tempModel) -> TaskUrgency.Urgent

			isUpcoming(tempModel) -> TaskUrgency.Normal
			isOverdue(tempModel) -> TaskUrgency.Overdue
			else -> TaskUrgency.None
		} else when {
			completedDate.isDateNone() || dueDate.isDateNone() -> TaskUrgency.None
			dueDate!!.stripTimeDetails() == completedDate!!.stripTimeDetails() -> TaskUrgency.Urgent
			completedDate.isAfter(dueDate) -> TaskUrgency.Overdue
			completedDate.isBefore(dueDate) -> TaskUrgency.Normal
			else -> TaskUrgency.None
		}
	}

	val urgentRule: (TaskEntity) -> TaskUrgency =
		{ urgencyRule(it.dueDate, it.completedDate, it.isCompleted) }
	val uiUrgentRule: (TaskUiModel) -> TaskUrgency =
		{ urgencyRule(it.dueDate, it.completedDate, it.isCompleted) }

	val DefaultTaskDate: PlantoDate.NormalDate = PlantoDate.NormalDate(now.stripTimeDetails())
	val DefaultTaskTime: PlantoDate = PlantoDate.NormalDate(now)

	val isTaskValidToAdd: (TaskUiModel) -> Boolean = { it.title.isNotEmpty() }
	val searchRule: (String, TaskUiModel) -> Boolean = { text, task ->
		text.isEmpty() || task.title.contains(text, true) || task.description.contains(text, true)
	}

	val dateMatchRule: (PlantoDate, TaskUiModel) -> Boolean = { date, task ->
		(task.dueDate.isNotNull() && task.dueDate!!.stripTimeDetails()
			.matchesDate(date.stripTimeDetails())).or(
			task.completedDate != null && task.completedDate.stripTimeDetails()
				.matchesDate(date.stripTimeDetails())
		)
	}

	fun isOverdue(task: TaskUiModel): Boolean =
		!task.isCompleted && (task.dueDate?.stripTimeDetails()?.isBefore(now.stripTimeDetails())
			?: false)

	fun isToday(task: TaskUiModel): Boolean {
		return if (task.isCompleted) {
			when (val completed = task.completedDate) {
				is PlantoDate.DateRange -> false
				is PlantoDate.NormalDate -> completed.date.isNow()
				null -> false
			}
		} else task.dueDate?.stripTimeDetails()?.endDate?.isNow() ?: false
	}

	fun isPast(task: TaskUiModel): Boolean {
		val today = now.stripTimeDetails()
		return if (task.isCompleted) {
			when (val completed = task.completedDate) {
				is PlantoDate.DateRange -> true
				is PlantoDate.NormalDate -> completed.stripTimeDetails().isBefore(today)
				null -> true
			}
		} else {
			warningLog("WARNING : Active & Past task is an invalid combination")
			false //task.dueDate.takeIf { isNotNull() }?.isBefore(now) ?: false
		}
	}

	fun isUpcoming(task: TaskUiModel): Boolean =
		!task.isCompleted && !task.dueDate.isDateNone() && (
				task.dueDate!!.stripTimeDetails().isAfter(now.stripTimeDetails()) ||
						(task.dueDate is PlantoDate.DateRange && !task.dueDate.endDate.isNow())
				)

	fun isNoDate(task: TaskUiModel): Boolean =
		if (task.isCompleted) task.completedDate.isDateNone() else task.dueDate.isDateNone()
}
