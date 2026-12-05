package com.planto.ui.screens.calendarScreen

import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberCoroutineScope
import androidx.lifecycle.viewmodel.compose.viewModel
import com.planto.ui.screens.homeScreen.HomeUiViewModel
import kotlinx.coroutines.launch
import org.koin.androidx.compose.koinViewModel
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle

@Composable
fun CalendarRoute(
    onNavigate: (String) -> Unit
) {
    val viewModel = koinViewModel<HomeUiViewModel>()
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    val scope = rememberCoroutineScope()

    CalendarScreen(
        tasks = uiState.tasks,

        onEvent = { event ->
            scope.launch {
                viewModel.onEvent(event)
            }
        }
    )
}