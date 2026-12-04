package com.planto.ui.screens.homeScreen

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.compose.rememberLifecycleOwner
import androidx.lifecycle.lifecycleScope
import com.planto.utils.debugLog
import com.planto.utils.isNotNull
import kotlinx.coroutines.launch
import org.koin.androidx.compose.koinViewModel

@Composable
internal fun HomeRoute() {
	val viewModel: HomeUiViewModel = koinViewModel()
	val uiState by viewModel.uiState.collectAsStateWithLifecycle()
	val scope = rememberLifecycleOwner().lifecycleScope

	if (uiState.navigateToRoute.isNotNull())
		debugLog("navigate to route : ${uiState.navigateToRoute}")
//		rememberNavController().navigate(uiState.navigateToRoute!!)

	LaunchedEffect(uiState) {
		debugLog("\nState:\n$uiState\n")
	}
	HomeScreen(
		state = uiState,
		onEvent = { scope.launch { viewModel.onEvent(it) } },
	)
}
