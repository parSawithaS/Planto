package com.planto.ui.screens.homeScreen

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.compose.rememberLifecycleOwner
import androidx.lifecycle.lifecycleScope
import com.planto.ui.navigation.NavBottomDests
import com.planto.ui.navigation.NavDest
import com.planto.utils.debugLog
import com.planto.utils.isNotNull
import kotlinx.coroutines.launch
import org.koin.androidx.compose.koinViewModel

@Composable
internal fun HomeRoute(
    onNavigate: (String) -> Unit
) {
    val viewModel: HomeUiViewModel = koinViewModel()
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val scope = rememberLifecycleOwner().lifecycleScope

    LaunchedEffect(uiState.navigateToRoute) {
        uiState.navigateToRoute?.let { route ->
            onNavigate(route)
        }
    }

    LaunchedEffect(uiState) {
        debugLog("\nState:\n$uiState\n")
    }

    HomeScreen(
        state = uiState,
        onEvent = { event ->
            scope.launch {
                viewModel.onEvent(event)
            }

            if (event is HomeUiEvent.DestinationSelected) {
                when (event.destination) {
                    NavBottomDests.Home -> onNavigate(NavDest.Home.toStringRoute())
                    NavBottomDests.Calendar -> onNavigate(NavDest.Calendar.toStringRoute())
                    NavBottomDests.Settings -> onNavigate(NavDest.Settings.toStringRoute())
                }
            }
        },
    )
}