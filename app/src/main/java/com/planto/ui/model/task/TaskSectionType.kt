package com.planto.ui.model.task

enum class TaskSectionType {
	All, Doing, Completed, Upcoming, RecentlyCompleted, Overdue, Today, Past, NoDate;

	fun defaultSortOption(): SortOption = when (this) {
		RecentlyCompleted, Completed -> SortOption.CreateDateNewest
		All, Upcoming, Doing, Overdue, Today, Past -> SortOption.UrgencyASC
		NoDate -> SortOption.CreateDateNewest
	}

	fun dateFilter(): TaskDateFilter = when (this) {
		Upcoming -> TaskDateFilter.Upcoming
		Overdue -> TaskDateFilter.Overdue
		Today -> TaskDateFilter.Today
		RecentlyCompleted -> TaskDateFilter.RecentlyCompleted
		Past -> TaskDateFilter.Past
		NoDate -> TaskDateFilter.NoDate
		else -> TaskDateFilter.AllDates
	}

	fun isCompletedSection() =
		this == Completed || this == RecentlyCompleted

}
