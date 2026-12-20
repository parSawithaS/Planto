package com.planto.di

import com.planto.ui.screens.calendarScreen.CalendarViewModel
import com.planto.ui.screens.categoryScreen.categoryDetailScreen.CategoryDetailViewModel
import com.planto.ui.screens.categoryScreen.CategoryViewModel
import com.planto.ui.screens.allTasks.state.AllTasksViewModel
import com.planto.ui.screens.archivedTasks.state.ArchivedTasksViewModel
import com.planto.ui.screens.calendarScreen.state.CalendarViewModel
import com.planto.ui.screens.homeScreen.state.HomeViewModel
import com.planto.ui.screens.taskScreen.state.TaskDetailViewModel
import com.planto.ui.screens.calendarScreen.CalendarViewModel
import com.planto.ui.screens.categoryScreen.categoryDetailScreen.CategoryDetailViewModel
import com.planto.ui.screens.categoryScreen.CategoryViewModel
import com.planto.ui.screens.homeScreen.state.HomeViewModel
import org.koin.core.module.Module
import org.koin.core.module.dsl.viewModel
import org.koin.dsl.module

val PlantoUiModules : () -> Module = {
	module {
		viewModel { HomeViewModel(get(), get(), get(), get(), get(), get(), get(), get(), get(), get()) }
		viewModel {
			CalendarViewModel(
				get(), get(), get(), get(), get(), get(), get(), get(), get()
			)
		}
		viewModel { AllTasksViewModel(get(), get(), get(), get(), get(), get(), get(), get(), get(), get()) }
		viewModel { ArchivedTasksViewModel(get(), get(), get(), get(), get(), get(), get()) }
		viewModel { TaskDetailViewModel(get(), get(), get(), get(), get(), get(), get(), get()) }
		viewModel { HomeViewModel(get(), get(), get(), get(), get(), get(), get(), get(), get()) }
		viewModel { CategoryViewModel(get(), get(), get(), get()) }
		viewModel { CategoryDetailViewModel(get(), get(), get(), get(), get(), get()) }
		viewModel { HomeViewModel(get(), get(), get(), get(), get(), get(), get(), get(), get()) }
		viewModel { CategoryViewModel(get(), get(), get(), get()) }
	}
}
