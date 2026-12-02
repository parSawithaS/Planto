package com.planto.ui.navigation

enum class NavDest {
	Home, Task, Calendar, Settings;

	fun toStringRoute(): String = when (this) {
		Home -> "homeScreen"
		Task -> "taskScreen"
		Calendar -> "calendarScreen"
		Settings -> "settingsScreen"
	}
}