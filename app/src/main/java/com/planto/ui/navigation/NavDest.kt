package com.planto.ui.navigation

sealed class NavDest {
	data object Home : NavDest()
	data class Task(val taskId: Int?) : NavDest()
	data object Calendar : NavDest()
	data object Settings : NavDest()

	fun toStringRoute(): String = when (this) {
		Home -> "homeScreen"
		is Task -> "taskScreen/$taskId"
		Calendar -> "calendarScreen"
		Settings -> "settingsScreen"
	}
}