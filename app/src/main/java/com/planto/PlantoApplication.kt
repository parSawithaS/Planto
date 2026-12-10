package com.planto

import android.app.Application
import com.planto.data.localDB.PlantoLocalDataBase
import com.planto.data.repository.impl.CategoryRepositoryImpl
import com.planto.data.repository.impl.TaskRepositoryImpl
import com.planto.data.repository.interfaces.ICategoryRepository
import com.planto.data.repository.interfaces.ITaskRepository
import com.planto.ui.screens.homeScreen.state.HomeViewModel
import com.planto.ui.screens.calendarScreen.CalendarUiViewModel
import com.planto.utils.SHARED_PREFERENCES_TAG
import net.time4j.android.ApplicationStarter
import org.koin.android.ext.koin.androidContext
import org.koin.core.context.startKoin
import org.koin.core.module.dsl.viewModel
import org.koin.dsl.module

class PlantoApplication : Application() {
	override fun onCreate() {
		super.onCreate()
		ApplicationStarter.initialize(this, true)

		val modules = module {
			single { PlantoLocalDataBase.getPlantoDataBase(this@PlantoApplication) }
			single { get<PlantoLocalDataBase>().taskDao }
			single { get<PlantoLocalDataBase>().categoryDao }
			single<ICategoryRepository> { CategoryRepositoryImpl(get()) }
			single<ITaskRepository> { TaskRepositoryImpl(get()) }
			single { getSharedPreferences(SHARED_PREFERENCES_TAG, MODE_PRIVATE) }
			viewModel { CalendarUiViewModel(get(), get()) }
			viewModel { HomeViewModel(get(), get()) }
		}


		startKoin {
			androidContext(this@PlantoApplication)
			modules(modules)
		}
	}

}
