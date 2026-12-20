package com.planto.ui.screens

import androidx.compose.runtime.Composable
import com.planto.ui.navigation.AppNavHost
import com.planto.ui.theme.PlantoTheme
import com.planto.utils.Locales

@Composable
fun AppRoot() {
	PlantoTheme(locale = Locales.Fa) {
		AppNavHost()
	}
}