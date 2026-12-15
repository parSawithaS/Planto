package com.planto.domain.rules

import com.planto.data.localDB.entity.TaskEntity
import com.planto.ui.model.task.TaskUiModel
import com.planto.ui.model.task.TaskUrgency
import com.planto.utils.date.SimpleDate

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
}