package com.planto.ui.components.bsh

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.planto.R
import com.planto.sample.AllTasksSampleData
import com.planto.ui.model.CategoryUiModel
import com.planto.ui.screens.allTasks.filter.CategoryFilterRow
import com.planto.ui.theme.PlantoTheme

@Composable
fun SelectCategoryBottomSheet(
	categories: List<CategoryUiModel>,
	selectedCategoryId: Int?,
	onCategorySelected: (Int?) -> Unit,
	onAddCategoryClicked: () -> Unit,
	modifier: Modifier = Modifier
) {
	Column(modifier = modifier.padding(horizontal = 16.dp)) {
		Text(
			text = stringResource(R.string.category),
			style = MaterialTheme.typography.titleLarge
		)

		Spacer(modifier = Modifier.height(16.dp))

		CategoryFilterRow(
			categories = categories,
			selectedCategoryId = selectedCategoryId,
			onCategorySelected = onCategorySelected,
			onAddCategoryClicked = onAddCategoryClicked
		)

		Spacer(modifier = Modifier.height(24.dp))
	}
}

@Preview(showBackground = true)
@Composable
private fun SelectCategoryBottomSheetPreview() {
	PlantoTheme {
		SelectCategoryBottomSheet(
			categories = AllTasksSampleData.initialState().categories,
			selectedCategoryId = 1,
			onCategorySelected = {},
			onAddCategoryClicked = {}
		)
	}
}
