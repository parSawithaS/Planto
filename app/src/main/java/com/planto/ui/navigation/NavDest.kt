package com.planto.ui.navigation

sealed class NavDest {
	data object AllTasks : NavDest()
	data class Task(val taskId: Int?) : NavDest()
	data object Calendar : NavDest()
	data object Category : NavDest()
	data class CategoryDetail(val categoryId: Int?) : NavDest()
	data object Settings : NavDest()
	data object ArchivedTasks : NavDest()

	fun toStringRoute(): String = when (this) {
		AllTasks -> "allTasksScreen"
		is Task -> "taskScreen/$taskId"
		Calendar -> "calendarScreen"
		Category -> "categoryScreen"
		is CategoryDetail -> "categoryDetailScreen/$categoryId"
		Settings -> "settingsScreen"
		ArchivedTasks -> "archivedTasksScreen"
	}

	fun hasBottomBar() = when (this) {
		AllTasks -> true
		Calendar -> true
		Category -> true
		Settings -> true
		else -> false
	}

	companion object {
		fun fromStringRoute(route: String?): NavDest = when {
			route.isNullOrEmpty() -> AllTasks
			route.contains("allTasksScreen") -> AllTasks
			route.contains("taskScreen") -> {
				val parts = route.split("/")
				val taskId = parts.getOrNull(1)?.toIntOrNull()
				Task(taskId)
			}
			route.contains("calendarScreen") -> Calendar
			route.contains("categoryDetailScreen") -> {
				val parts = route.split("/")
				val categoryId = parts.getOrNull(1)?.toIntOrNull()
				CategoryDetail(categoryId)
			}
			route.contains("categoryScreen") -> Category
			route.contains("settingsScreen") -> Settings
			route.contains("archivedTasksScreen") -> ArchivedTasks
			else -> AllTasks
		}
	}
}