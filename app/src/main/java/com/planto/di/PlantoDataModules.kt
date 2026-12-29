package com.planto.di

import android.content.Context
import android.content.Context.MODE_PRIVATE
import com.planto.data.localDB.PlantoLocalDataBase
import com.planto.data.repository.impl.CategoryRepositoryImpl
import com.planto.data.repository.impl.TaskRepositoryImpl
import com.planto.data.repository.impl.TaskSeriesRepositoryImpl
import com.planto.data.repository.interfaces.ICategoryRepository
import com.planto.data.repository.interfaces.ITaskRepository
import com.planto.data.repository.interfaces.ITaskSeriesRepository
import com.planto.utils.SHARED_PREFERENCES_TAG
import org.koin.core.module.Module
import org.koin.dsl.module

val PlantoDataModules : (Context) -> Module = { context ->
	module {
		single { PlantoLocalDataBase.getPlantoDataBase(context) }
		single { get<PlantoLocalDataBase>().taskDao }
		single { get<PlantoLocalDataBase>().categoryDao }
		single { get<PlantoLocalDataBase>().taskSeriesDao }
		single<ICategoryRepository> { CategoryRepositoryImpl(get()) }
		single<ITaskRepository> { TaskRepositoryImpl(get()) }
		single<ITaskSeriesRepository> { TaskSeriesRepositoryImpl(get(), get(), get()) }
		single { context.getSharedPreferences(SHARED_PREFERENCES_TAG, MODE_PRIVATE) }
	}
}
