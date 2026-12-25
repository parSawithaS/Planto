package com.planto.ui.model.task

import com.planto.R

enum class TaskUrgency {
	Overdue, Urgent, Normal, None;

	fun isVisibleUrgency() = when (this) {
		Overdue -> true
		Urgent -> true
		else -> false
	}

	fun toStringResource() = when (this) {
		Overdue -> R.string.overdue
		Urgent -> R.string.urgent
		Normal -> R.string.normal
		None -> R.string.none
	}
}