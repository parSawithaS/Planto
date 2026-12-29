package com.planto.di

import com.planto.domain.operation.EnumerateTasksOperation
import com.planto.domain.operation.FilterTasksOperation
import com.planto.domain.operation.SortTasksOperation
import com.planto.domain.operation.impl.EnumerateTasksOperationImpl
import com.planto.domain.operation.impl.FilterTasksOperationImpl
import com.planto.domain.operation.impl.SortTasksOperationImpl
import com.planto.domain.recurrence.RecurrenceSyncer
import com.planto.domain.recurrence.TodayProvider
import com.planto.domain.usecase.ObserveCategoriesUseCase
import com.planto.domain.usecase.SaveCategoryUseCase
import com.planto.domain.usecase.recurrence.DeleteSeriesFromUseCase
import com.planto.domain.usecase.recurrence.GetRepetitionPreviewsUseCase
import com.planto.domain.usecase.recurrence.StartSeriesUseCase
import com.planto.domain.usecase.recurrence.StopSeriesUseCase
import com.planto.domain.usecase.recurrence.SyncTaskSeriesUseCase
import com.planto.domain.usecase.recurrence.UpdateSeriesFromUseCase
import com.planto.domain.usecase.task.entity.ArchiveTaskUseCase
import com.planto.domain.usecase.task.entity.DeleteTaskUseCase
import com.planto.domain.usecase.task.entity.ObserveTasksUseCase
import com.planto.domain.usecase.task.entity.SaveTaskUseCase
import com.planto.domain.usecase.task.entity.ToggleTaskCompletionUseCase
import com.planto.domain.usecase.task.entity.ToggleTaskStarUseCase
import com.planto.domain.usecase.task.nonEntity.AdjustTaskFilterUseCase
import com.planto.domain.usecase.task.nonEntity.FilterSortTasksUseCase
import com.planto.domain.usecase.task.nonEntity.GetGroupedTaskSectionsUseCase
import com.planto.domain.usecase.task.nonEntity.GetHomeTaskOverviewUseCase
import com.planto.domain.usecase.task.nonEntity.GetTaskCountsUseCase
import org.koin.core.module.Module
import org.koin.dsl.module

val PlantoDomainModules: () -> Module = {
	module {
		single { ArchiveTaskUseCase(get()) }
		single { DeleteSeriesFromUseCase(get(), get()) }
		single { DeleteTaskUseCase(get(), get()) }
		single<SortTasksOperation> { SortTasksOperationImpl() }
		single<FilterTasksOperation> { FilterTasksOperationImpl() }
		single<EnumerateTasksOperation> { EnumerateTasksOperationImpl(get()) }
		single { FilterSortTasksUseCase(get(), get()) }
		single { ObserveCategoriesUseCase(get()) }
		single { TodayProvider(get()) }
		single { SyncTaskSeriesUseCase(get(), get()) }
		single { StartSeriesUseCase(get(), get()) }
		single { UpdateSeriesFromUseCase(get(), get()) }
		single { StopSeriesUseCase(get(), get()) }
		single { RecurrenceSyncer(get(), get(), get(), get()) }
		single { ObserveTasksUseCase(get(), get(), get(), get()) }
		single { SaveCategoryUseCase(get()) }
		single { SaveTaskUseCase(get(), get(), get(), get()) }
		single { ToggleTaskCompletionUseCase(get()) }
		single { ToggleTaskStarUseCase(get()) }
		single { AdjustTaskFilterUseCase() }
		single { GetGroupedTaskSectionsUseCase(get()) }
		single { GetTaskCountsUseCase(get()) }
		single { GetHomeTaskOverviewUseCase(get(), get()) }
		single { GetRepetitionPreviewsUseCase(get()) }
	}
}
