package com.planto.ui.model

enum class TaskUrgency {
	Overdue,Urgent, Normal , None;

	fun isVisibleUrgency() = when(this) {
		Overdue -> true
		Urgent -> true
		else -> false
	}
}