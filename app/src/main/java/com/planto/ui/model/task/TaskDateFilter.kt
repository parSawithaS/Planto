package com.planto.ui.model.task

import com.planto.R

enum class TaskDateFilter {
	AllDates,
	Overdue,
	Today,
	Upcoming,
	Past,
	RecentlyCompleted,
	NoDate,
	Doing,
	Completed;

	fun getLabelRes(): Int = when (this) {
		AllDates -> R.string.all_dates
		Overdue -> R.string.overdue
		Today -> R.string.today
		Upcoming -> R.string.upcoming
		Past -> R.string.past
		NoDate -> R.string.no_date
		RecentlyCompleted -> R.string.recently_completed
		Doing -> R.string.doing
		Completed -> R.string.completed
	}

	fun defaultSortOption(): SortOption = when (this) {
		RecentlyCompleted, Completed, Past -> SortOption.CreateDateNewest
		AllDates, Upcoming, Doing, Overdue, Today -> SortOption.UrgencyASC
		NoDate -> SortOption.CreateDateNewest
	}

	fun dateFilter(): TaskDateFilter = this

	fun isCompletedSection(): Boolean =
		this == Completed || this == RecentlyCompleted || this == Past

	fun equalsToEither(vararg filters: TaskDateFilter): Boolean {
		filters.forEach { if (it == this) return true }
		return false
	}
}
