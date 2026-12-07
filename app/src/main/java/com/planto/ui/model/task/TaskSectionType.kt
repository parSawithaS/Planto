package com.planto.ui.model.task

/** The two task groups rendered on the home screen. */
enum class TaskSectionType {
	Doing, Completed;

	fun defaultSortOption() = when(this) {
		Doing -> SortOption.UrgencyASC
		Completed -> SortOption.CompletedDateNewest
	}
}
