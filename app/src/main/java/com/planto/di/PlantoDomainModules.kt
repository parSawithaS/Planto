package com.planto.di

import com.planto.domain.usecase.ArchiveTaskUseCase
import com.planto.domain.usecase.DeleteTaskUseCase
import com.planto.domain.usecase.FilterAndSortTasksUseCase
import com.planto.domain.usecase.ObserveCategoriesUseCase
import com.planto.domain.usecase.ObserveTasksUseCase
import com.planto.domain.usecase.SaveCategoryUseCase
import com.planto.domain.usecase.SaveTaskUseCase
import com.planto.domain.usecase.ToggleTaskCompletionUseCase
import com.planto.domain.usecase.ToggleTaskStarUseCase
import org.koin.core.module.Module
import org.koin.dsl.module

val PlantoDomainModules : () -> Module = {
	module {
		single { ArchiveTaskUseCase(get()) }
		single { DeleteTaskUseCase(get()) }
		single { FilterAndSortTasksUseCase() }
		single { ObserveCategoriesUseCase(get()) }
		single { ObserveTasksUseCase(get(), get()) }
		single { SaveCategoryUseCase(get()) }
		single { SaveTaskUseCase(get()) }
		single { ToggleTaskCompletionUseCase(get()) }
		single { ToggleTaskStarUseCase(get()) }
	}
}