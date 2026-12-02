package com.planto.domain.rules

import com.planto.data.localDB.entity.TaskEntity

object TaskRules {
	val urgentRule : (TaskEntity) -> Boolean = {
		it.dueDate?.isNow() ?: false
	}
}