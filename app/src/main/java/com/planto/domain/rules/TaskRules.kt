package com.planto.domain.rules

import com.planto.data.localDB.entity.TaskEntity
import com.planto.ui.model.task.TaskUiModel
import com.planto.ui.model.task.TaskUrgency
import com.planto.utils.date.SimpleDate
import com.planto.utils.date.SimpleDate.Companion.isDateNone
import com.planto.utils.warningLog

object TaskRules {
	val urgentRule : (TaskEntity) -> TaskUrgency = {
		val comparedDate = if (it.isCompleted && !(it.completedDate?.isDateNone() ?: true)) it.completedDate else SimpleDate.now
		when {
			it.dueDate?.isDateNone() ?: true  -> TaskUrgency.None
			it.dueDate.stripTimeDetails() == comparedDate.stripTimeDetails() -> TaskUrgency.Urgent
			it.dueDate.isBefore(comparedDate) -> TaskUrgency.Overdue
			it.dueDate.isAfter(comparedDate) -> TaskUrgency.Normal
			else -> TaskUrgency.None
		}
	}
	val uiUrgentRule : (TaskUiModel) -> TaskUrgency = {
		val comparedDate = if (it.isCompleted && !(it.completedDate?.isDateNone() ?: true)) it.completedDate else SimpleDate.now
		when {
			it.dueDate?.isDateNone() ?: true  -> TaskUrgency.None
			it.dueDate.stripTimeDetails() == comparedDate.stripTimeDetails() -> TaskUrgency.Urgent
			it.dueDate.isBefore(comparedDate) -> TaskUrgency.Overdue
			it.dueDate.isAfter(comparedDate) -> TaskUrgency.Normal
			else -> TaskUrgency.None
		}
	}
	val DefaultTaskDate = SimpleDate.now.stripTimeDetails()
	val DefaultTaskTime = SimpleDate.now
	val isTaskValidToAdd : (TaskUiModel) -> Boolean = { it.title.isNotEmpty() }
	val searchRule : (String, TaskUiModel) -> Boolean = { text, task ->
		task.title.contains(text, true) || task.description.contains(text, true)
	}
	val dateMatchRule : (SimpleDate, TaskUiModel) -> Boolean = { date, task ->
		(task.dueDate?.stripTimeDetails() == date.stripTimeDetails())
			.or((task.completedDate?.stripTimeDetails() == date.stripTimeDetails()))
	}

	fun isOverdue(task: TaskUiModel, now: SimpleDate = SimpleDate.now.stripTimeDetails()): Boolean =
		 !task.isCompleted && task.dueDate?.stripTimeDetails()?.isBefore(now) ?: false

	fun isToday(task: TaskUiModel, now: SimpleDate = SimpleDate.now): Boolean {
		val targetDate = if (task.isCompleted) task.completedDate else task.dueDate
		return !targetDate.isDateNone() && targetDate!!.stripTimeDetails() == now.stripTimeDetails()
	}
	fun isPast(task: TaskUiModel, now: SimpleDate = SimpleDate.now): Boolean =
		if (task.isCompleted) task.completedDate?.isBefore(now.stripTimeDetails()) ?: false
		else {
			warningLog("WARNING : Past & Active tasks in an invalid variation.")
			task.dueDate?.isBefore() ?: false
		}

	fun isUpcoming(task: TaskUiModel, now: SimpleDate = SimpleDate.now): Boolean =
		 !task.isCompleted && task.dueDate?.isAfter(now.stripTimeDetails()) ?: false

	fun isNoDate(task: TaskUiModel) =
		if (task.isCompleted) task.dueDate.isDateNone() || task.completedDate.isDateNone()
		else task.dueDate.isDateNone()
}