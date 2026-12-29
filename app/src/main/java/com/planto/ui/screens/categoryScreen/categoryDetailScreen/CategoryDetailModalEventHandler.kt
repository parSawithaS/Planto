package com.planto.ui.screens.categoryScreen.categoryDetailScreen

import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.ui.window.Dialog
import com.planto.ui.bsh.TextOptionBottomSheet
import com.planto.ui.dialog.DeleteDialog
import com.planto.ui.model.task.TextOptionUiModel

import com.planto.ui.dialog.TaskDeleteDialog

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CategoryDetailModalEventHandler(
    state: CategoryDetailUiState,
    onEvent: (CategoryDetailUiEvent) -> Unit
) {
    if (state.taskOptionVisibilityState) {
        ModalBottomSheet(
            onDismissRequest = {
                onEvent(CategoryDetailUiEvent.TaskOptionClicked(false, null))
            },
            sheetState = rememberModalBottomSheetState(
                skipPartiallyExpanded = true
            )
        ) {
            TextOptionBottomSheet(
                TextOptionUiModel.getTaskOptionsList()
            ) {
                when (it.id) {
                    1 -> onEvent(
                        CategoryDetailUiEvent.TaskDeleteClicked(true)
                    )

                    2 -> onEvent(
                        CategoryDetailUiEvent.TaskArchiveClicked
                    )
                }
            }
        }
    }

    if (state.taskDeleteVisibilityState) {
        Dialog(
            onDismissRequest = {
                onEvent(CategoryDetailUiEvent.TaskDeleteClicked(false))
            }
        ) {
            val selectedTask = state.tasks.find { it.id == state.selectedTaskId }
            val isRepeating = selectedTask?.seriesId != null && !selectedTask.isCompleted
            TaskDeleteDialog(
                isRepeating = isRepeating,
                onCancel = {
                    onEvent(CategoryDetailUiEvent.TaskDeleteClicked(false))
                },
                onConfirm = { scope ->
                    onEvent(CategoryDetailUiEvent.ConfirmDeleteWithScope(scope))
                }
            )
        }
    }
}
