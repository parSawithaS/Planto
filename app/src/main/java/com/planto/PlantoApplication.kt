package com.planto

import android.app.Application
import com.planto.di.PlantoModules
import com.planto.domain.recurrence.RecurrenceSyncer
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import net.time4j.android.ApplicationStarter
import org.koin.android.ext.android.inject
import org.koin.android.ext.koin.androidContext
import org.koin.core.context.startKoin

class PlantoApplication : Application() {
	private val applicationScope = CoroutineScope(SupervisorJob() + Dispatchers.Default)
	private val recurrenceSyncer: RecurrenceSyncer by inject()

	override fun onCreate() {
		super.onCreate()
		ApplicationStarter.initialize(this, true)

		startKoin {
			androidContext(this@PlantoApplication)
			modules(PlantoModules(this@PlantoApplication))
		}

		recurrenceSyncer.start(applicationScope)
	}

}
