package com.planto.ui.components

import android.annotation.SuppressLint
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.SnackbarResult
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalContext
import com.planto.R
import com.planto.ui.model.SnackbarType.TaskAdded
import com.planto.ui.model.SnackbarType.TaskArchived
import com.planto.ui.model.SnackbarType.TaskDeleted
import com.planto.ui.model.SnackbarType.TaskUnarchived
import com.planto.ui.screens.UiEffect
import com.planto.utils.isNotNull
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch

@SuppressLint("LocalContextGetResourceValueCall")
@Composable
fun appSnackbarHost(
	snackbarEffect: UiEffect.ShowSnackbar?
): SnackbarHostState {
	val snackbarHostState = remember { SnackbarHostState() }
	val context = LocalContext.current

	LaunchedEffect(snackbarEffect) {
		if (snackbarEffect.isNotNull()) {
			val (snackbar, action) = snackbarEffect!!
				when (snackbar) {
					TaskDeleted -> snackbarHostState.showSnackbar(
						context.getString(R.string.task_deleted), withDismissAction = true
					)

					TaskAdded -> snackbarHostState.showSnackbar(
						context.getString(R.string.task_added), withDismissAction = true
					)

					TaskArchived, TaskUnarchived -> {
						val messageRes = if (snackbar == TaskArchived) R.string.task_archived else R.string.task_unarchived
						val result = snackbarHostState.showSnackbar(
							context.getString(messageRes),
							withDismissAction = true,
							actionLabel = context.getString(R.string.undo),
							duration = SnackbarDuration.Short
						)
						if (result == SnackbarResult.ActionPerformed) {
							action?.invoke()
						}
					}
				}
		}
	}

	return snackbarHostState
}
