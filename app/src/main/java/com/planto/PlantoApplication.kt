package com.planto

import android.app.Application
import com.planto.di.PlantoModules
import net.time4j.android.ApplicationStarter
import org.koin.android.ext.koin.androidContext
import org.koin.core.context.startKoin

class PlantoApplication : Application() {
	override fun onCreate() {
		super.onCreate()
		ApplicationStarter.initialize(this, true)

		startKoin {
			androidContext(this@PlantoApplication)
			modules(PlantoModules(this@PlantoApplication))
		}
	}

}
