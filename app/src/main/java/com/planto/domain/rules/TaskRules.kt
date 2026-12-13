package com.planto.domain.rules

import com.planto.data.localDB.entity.TaskEntity
import com.planto.ui.model.task.TaskUiModel
import com.planto.ui.model.task.TaskUrgency
import com.planto.utils.date.SimpleDate

object TaskRules {
	val urgentRule : (TaskEntity) -> TaskUrgency = {
		when {
			it.dueDate?.isDateNone() ?: true  -> TaskUrgency.None
			it.dueDate.isNow(it.dueDate.hasTime()) -> TaskUrgency.Urgent
			it.dueDate.isBefore() -> TaskUrgency.Overdue
			it.dueDate.isAfter() -> TaskUrgency.Normal
			else ->TaskUrgency.None
		}
	}
	val DefaultTaskDate = SimpleDate.now.stripTimeDetails()
	val DefaultTaskTime = SimpleDate.now
	val isTaskValidToAdd : (TaskUiModel) -> Boolean = { it.title.isNotEmpty() }
	val searchRule : (String, TaskUiModel) -> Boolean = { text, task ->
		task.title.contains(text) || task.description.contains(text)
	}
	val dateMatchRule : (SimpleDate, TaskUiModel) -> Boolean = { date, task ->
		(task.dueDate?.stripTimeDetails() == date.stripTimeDetails())
			.or((task.completedDate?.stripTimeDetails() == date.stripTimeDetails()))

	}
}