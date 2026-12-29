package com.planto.ui.dialog

import android.annotation.SuppressLint
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Delete
import androidx.compose.material.icons.outlined.DeleteSweep
import androidx.compose.material.icons.outlined.EventRepeat
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import com.planto.R
import com.planto.domain.usecase.task.TaskDeleteScope
import com.planto.ui.theme.PlantoTheme

@Composable
fun TaskDeleteDialog(
	isRepeating: Boolean,
	onCancel: () -> Unit,
	onConfirm: (TaskDeleteScope) -> Unit
) {
	AlertDialog(
		onDismissRequest = onCancel,
		icon = {
			Icon(
				imageVector = if (isRepeating) Icons.Outlined.EventRepeat else Icons.Outlined.Delete,
				contentDescription = null,
				tint = MaterialTheme.colorScheme.error,
				modifier = Modifier.size(42.dp)
			)
		},
		title = {
			Text(
				text = stringResource(
					if (isRepeating) R.string.delete_scope_title else R.string.delete_task_title
				),
				style = MaterialTheme.typography.titleLarge,
				fontWeight = FontWeight.SemiBold
			)
		},
		text = {
			if (isRepeating) {
				Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
					Text(
						text = stringResource(R.string.delete_scope_message),
						style = MaterialTheme.typography.labelLarge,
						color = MaterialTheme.colorScheme.onSurfaceVariant
					)

					DialogOptionCard(
						icon = Icons.Outlined.Delete,
						title = stringResource(R.string.edit_only_this),
						description = stringResource(R.string.delete_only_this_desc),
						accentColor = MaterialTheme.colorScheme.onSurface,
						containerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
						onClick = { onConfirm(TaskDeleteScope.ONLY_THIS) }
					)

					DialogOptionCard(
						icon = Icons.Outlined.DeleteSweep,
						title = stringResource(R.string.edit_this_and_future),
						description = stringResource(R.string.delete_this_and_future_desc),
						accentColor = MaterialTheme.colorScheme.error,
						containerColor = MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.55f),
						borderColor = MaterialTheme.colorScheme.error.copy(alpha = 0.35f),
						onClick = { onConfirm(TaskDeleteScope.THIS_AND_FUTURE) }
					)
				}
			} else {
				Text(
					text = stringResource(R.string.this_action_will_delete_the_task_permanently_and_cannot_be_undo),
					style = MaterialTheme.typography.labelLarge,
					color = MaterialTheme.colorScheme.onSurfaceVariant
				)
			}
		},
		dismissButton = {
			TextButton(onClick = onCancel) {
				Text(stringResource(R.string.cancel))
			}
		},
		confirmButton = {
			if (!isRepeating) {
				Button(
					onClick = { onConfirm(TaskDeleteScope.ONLY_THIS) },
					colors = ButtonDefaults.buttonColors(
						containerColor = MaterialTheme.colorScheme.error,
						contentColor = MaterialTheme.colorScheme.onError
					)
				) {
					Text(stringResource(R.string.delete))
				}
			}
		}
	)
}

@Composable
internal fun DialogOptionCard(
	icon: ImageVector,
	title: String,
	description: String,
	accentColor: Color,
	containerColor: Color,
	borderColor: Color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f),
	onClick: () -> Unit
) {
	Surface(
		onClick = onClick,
		shape = RoundedCornerShape(14.dp),
		color = containerColor,
		border = BorderStroke(1.dp, borderColor),
		modifier = Modifier.fillMaxWidth()
	) {
		Row(
			modifier = Modifier
				.fillMaxWidth()
				.padding(12.dp),
			verticalAlignment = Alignment.CenterVertically,
			horizontalArrangement = Arrangement.spacedBy(12.dp)
		) {
			Box(
				modifier = Modifier
					.size(38.dp)
					.clip(RoundedCornerShape(10.dp))
					.background(accentColor.copy(alpha = 0.12f)),
				contentAlignment = Alignment.Center
			) {
				Icon(
					imageVector = icon,
					contentDescription = null,
					tint = accentColor
				)
			}

			Column(
				modifier = Modifier.weight(1f),
				verticalArrangement = Arrangement.spacedBy(2.dp)
			) {
				Text(
					text = title,
					style = MaterialTheme.typography.titleSmall,
					fontWeight = FontWeight.SemiBold,
					color = accentColor
				)
				Text(
					text = description,
					style = MaterialTheme.typography.labelMedium,
					color = MaterialTheme.colorScheme.onSurfaceVariant
				)
			}
		}
	}
}

@SuppressLint("UnusedMaterial3ScaffoldPaddingParameter")
@Preview(showBackground = true)
@Composable
private fun TaskDeleteDialogPreview() {
	PlantoTheme {
		Scaffold {
			TaskDeleteDialog(
				isRepeating = true,
				onCancel = {},
				onConfirm = {}
			)
		}

	}
}
