@file:OptIn(ExperimentalMaterial3Api::class)

package com.planto.ui.screens.categoryScreen.components

import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import com.planto.ui.screens.categoryListScreen.AddCategoryBottomSheet
import com.planto.ui.screens.categoryScreen.CategoryUiEvent
import com.planto.ui.screens.categoryScreen.CategoryUiState
import com.planto.ui.screens.taskListScreen.AddTaskBottomSheet

@Composable
fun CategoryModalEventHandler(
	state: CategoryUiState,
	onEvent: (CategoryUiEvent) -> Unit,
) {
	if (state.addTaskVisibilityState) ModalBottomSheet(
		onDismissRequest = { onEvent(CategoryUiEvent.AddTaskClicked(false)) },
		sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
	) {
		AddTaskBottomSheet(
			categories = state.categories,
			selectedCategoryId = state.selectedCategoryId,
			addCategoryClicked = { onEvent(CategoryUiEvent.AddCategoryClicked(true)) },
			addTask = { onEvent(CategoryUiEvent.AddTask(it)) }
		)
	}

	if (state.addCategoryVisibilityState) ModalBottomSheet(
		onDismissRequest = { onEvent(CategoryUiEvent.AddCategoryClicked(false)) },
		sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
	) {
		AddCategoryBottomSheet { onEvent(CategoryUiEvent.AddCategory(it)) }
	}
}
