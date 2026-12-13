package com.planto.di

import android.content.Context
import org.koin.core.module.Module

val PlantoModules: (Context) -> List<Module> = { context ->
	PlantoDataModules(context) + PlantoDomainModules()+ PlantoUiModules()
}