package com.planto.ui.dialog

import android.annotation.SuppressLint
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material.icons.outlined.EventRepeat
import androidx.compose.material.icons.outlined.RepeatOne
import androidx.compose.material.icons.outlined.Update
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.planto.R
import com.planto.domain.usecase.task.TaskEditScope
import com.planto.ui.theme.PlantoTheme

@Composable
fun TaskEditScopeDialog(
	onCancel: () -> Unit,
	onConfirm: (TaskEditScope) -> Unit
) {
	AlertDialog(
		onDismissRequest = onCancel,
		icon = {
			Icon(
				imageVector = Icons.Outlined.EventRepeat,
				contentDescription = null,
				tint = MaterialTheme.colorScheme.primary
			)
		},
		title = {
			Text(
				text = stringResource(R.string.edit_scope_title),
				style = MaterialTheme.typography.titleLarge,
				fontWeight = FontWeight.SemiBold
			)
		},
		text = {
			Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
				Text(
					text = stringResource(R.string.edit_scope_message),
					style = MaterialTheme.typography.bodyMedium,
					color = MaterialTheme.colorScheme.onSurfaceVariant
				)

				DialogOptionCard(
					icon = Icons.Outlined.Edit,
					title = stringResource(R.string.edit_only_this),
					description = stringResource(R.string.edit_only_this_desc),
					accentColor = MaterialTheme.colorScheme.onSurface,
					containerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
					onClick = { onConfirm(TaskEditScope.ONLY_THIS) }
				)

				DialogOptionCard(
					icon = Icons.Outlined.Update,
					title = stringResource(R.string.edit_this_and_future),
					description = stringResource(R.string.edit_this_and_future_desc),
					accentColor = MaterialTheme.colorScheme.primary,
					containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.55f),
					borderColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.35f),
					onClick = { onConfirm(TaskEditScope.THIS_AND_FUTURE) }
				)

				DialogOptionCard(
					icon = Icons.Outlined.RepeatOne,
					title = stringResource(R.string.stop_repeating),
					description = stringResource(R.string.stop_repeating_desc),
					accentColor = MaterialTheme.colorScheme.error,
					containerColor = MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.55f),
					borderColor = MaterialTheme.colorScheme.error.copy(alpha = 0.35f),
					onClick = { onConfirm(TaskEditScope.STOP_REPEAT) }
				)
			}
		},
		dismissButton = {
			TextButton(onClick = onCancel) {
				Text(stringResource(R.string.cancel))
			}
		},
		confirmButton = {}
	)
}

@SuppressLint("UnusedMaterial3ScaffoldPaddingParameter")
@Preview(showBackground = true)
@Composable
private fun TaskEditScopeDialogPreview() {
	PlantoTheme {
		Scaffold(

		) {
			TaskEditScopeDialog(
				onCancel = {},
				onConfirm = {}
			)
		}

	}
}
