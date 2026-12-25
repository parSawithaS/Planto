package com.planto.di

import com.planto.domain.operation.EnumerateTasksOperation
import com.planto.domain.operation.FilterTasksOperation
import com.planto.domain.operation.SortTasksOperation
import com.planto.domain.operation.impl.EnumerateTasksOperationImpl
import com.planto.domain.operation.impl.FilterTasksOperationImpl
import com.planto.domain.operation.impl.SortTasksOperationImpl
import com.planto.domain.usecase.AdjustTaskFilterUseCase
import com.planto.domain.usecase.ArchiveTaskUseCase
import com.planto.domain.usecase.DeleteTaskUseCase
import com.planto.domain.usecase.FilterSortTasksUseCase
import com.planto.domain.usecase.GetGroupedTaskSectionsUseCase
import com.planto.domain.usecase.GetHomeTaskOverviewUseCase
import com.planto.domain.usecase.GetTaskCountsUseCase
import com.planto.domain.usecase.ObserveCategoriesUseCase
import com.planto.domain.usecase.ObserveTasksUseCase
import com.planto.domain.usecase.SaveCategoryUseCase
import com.planto.domain.usecase.SaveTaskUseCase
import com.planto.domain.usecase.ToggleTaskCompletionUseCase
import com.planto.domain.usecase.ToggleTaskStarUseCase
import org.koin.core.module.Module
import org.koin.dsl.module

val PlantoDomainModules: () -> Module = {
	module {
		single { ArchiveTaskUseCase(get()) }
		single { DeleteTaskUseCase(get()) }
		single<SortTasksOperation> { SortTasksOperationImpl() }
		single<FilterTasksOperation> { FilterTasksOperationImpl() }
		single<EnumerateTasksOperation> { EnumerateTasksOperationImpl(get()) }
		single { FilterSortTasksUseCase(get(), get()) }
		single { ObserveCategoriesUseCase(get()) }
		single { ObserveTasksUseCase(get(), get()) }
		single { SaveCategoryUseCase(get()) }
		single { SaveTaskUseCase(get()) }
		single { ToggleTaskCompletionUseCase(get()) }
		single { ToggleTaskStarUseCase(get()) }
		single { AdjustTaskFilterUseCase() }
		single { GetGroupedTaskSectionsUseCase(get()) }
		single { GetTaskCountsUseCase(get()) }
		single { GetHomeTaskOverviewUseCase(get(), get()) }
	}
}
