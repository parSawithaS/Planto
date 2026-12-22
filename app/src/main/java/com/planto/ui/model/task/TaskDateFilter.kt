package com.planto.ui.model.task

import com.planto.R

enum class TaskDateFilter {
	AllDates,
	Overdue,
	Today,
	Upcoming,
	Past,
	RecentlyCompleted,
	NoDate;

	fun getLabelRes() = when (this) {
		AllDates -> R.string.all_dates
		Overdue -> R.string.overdue
		Today -> R.string.today
		Upcoming -> R.string.upcoming
		Past -> R.string.past
		NoDate -> R.string.no_date
		RecentlyCompleted -> R.string.recently_completed
	}

	fun equalsToEither(vararg filters: TaskDateFilter): Boolean {
		filters.forEach { if (it == this) return true }
		return false
	}
}

