package com.planto.ui.screens.categoryScreen

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.planto.R
import com.planto.ui.components.CustomTopBar
import com.planto.ui.theme.PlantoTheme

@Composable
fun CategoryScreen(
	state: CategoryUiState,
	onEvent: (CategoryUiEvent) -> Unit,
	modifier: Modifier = Modifier,
) {
	Column(
		modifier = modifier
			.fillMaxSize()
			.padding(16.dp),
		verticalArrangement = Arrangement.spacedBy(12.dp)
	) {
		CustomTopBar(stringResource(R.string.categories))
	}
}

@Preview(showBackground = true)
@Composable
private fun CategoryScreenPreview() {
	PlantoTheme {
		CategoryScreen(
			state = CategoryUiState(),
			onEvent = {}
		)
	}
}
