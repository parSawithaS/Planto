package com.planto.domain.rules

import com.planto.data.localDB.entity.TaskEntity
import com.planto.utils.date.SimpleDate

object TaskRules {
	val urgentRule : (TaskEntity) -> Boolean = {
		it.dueDate?.isNow() ?: false
	}
	val DefaultTaskDate = SimpleDate.now.stripTimeDetails()
	val DefaultTaskTime = SimpleDate.now
	val isTaskValidToAdd : (TaskEntity) -> Boolean = { it.title.isNotEmpty() }
}