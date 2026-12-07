package com.planto.domain.rules

import com.planto.data.localDB.entity.TaskEntity
import com.planto.ui.model.TaskUrgency
import com.planto.utils.date.SimpleDate
import com.planto.utils.isNull

object TaskRules {
	val urgentRule : (TaskEntity) -> TaskUrgency = {
		when {
			it.dueDate?.isDateNone() ?: true  -> TaskUrgency.None
			it.dueDate.isNow() -> TaskUrgency.Urgent
			it.dueDate.isBefore() -> TaskUrgency.Overdue
			it.dueDate.isAfter() -> TaskUrgency.Normal
			else ->TaskUrgency.None
		}
	}
	val DefaultTaskDate = SimpleDate.now.stripTimeDetails()
	val DefaultTaskTime = SimpleDate.now
	val isTaskValidToAdd : (TaskEntity) -> Boolean = { it.title.isNotEmpty() }
}