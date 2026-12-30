package com.planto.ui.screens.categoryDetailScreen

import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.runtime.Composable
import androidx.compose.ui.window.Dialog
import com.planto.ui.dialog.TaskDeleteDialog

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CategoryDetailModalEventHandler(
    state: CategoryDetailUiState,
    onEvent: (CategoryDetailUiEvent) -> Unit
) {
    if (state.taskDeleteVisibilityState) {
        Dialog(
            onDismissRequest = {
                onEvent(CategoryDetailUiEvent.TaskDeleteClicked(false, null))
            }
        ) {
            val selectedTask = state.tasks.find { it.id == state.selectedTaskId }
            val isRepeating = selectedTask?.seriesId != null && !selectedTask.isCompleted
            TaskDeleteDialog(
                isRepeating = isRepeating,
                onCancel = {
                    onEvent(CategoryDetailUiEvent.TaskDeleteClicked(false, null))
                },
                onConfirm = { scope ->
                    onEvent(CategoryDetailUiEvent.ConfirmDeleteWithScope(scope))
                }
            )
        }
    }
}
