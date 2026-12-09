package com.planto.ui.screens

import androidx.compose.runtime.Composable
import com.planto.ui.navigation.AppNavHost
import com.planto.ui.theme.PlantoTheme

@Composable
fun AppRoot() {
	PlantoTheme {
		AppNavHost()
	}
}