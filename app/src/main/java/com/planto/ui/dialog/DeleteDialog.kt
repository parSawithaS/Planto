package com.planto.ui.dialog

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.width
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.planto.R
import com.planto.ui.theme.PlantoTheme

@Composable
fun DeleteDialog(onCancel: () -> Unit, onConfirm: () -> Unit) {
	val buttonElevation = ButtonDefaults.buttonElevation(
		defaultElevation = 8.dp,
		focusedElevation = 8.dp,
		hoveredElevation = 8.dp,
		pressedElevation = 12.dp
	)

	AlertDialog(onDismissRequest = onCancel, confirmButton = {
		Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
			Button(
				{ onCancel() },
				colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.surfaceContainer),
				elevation = buttonElevation,
				modifier = Modifier.weight(1f)
			) {
				Text(
					stringResource(R.string.cancel),
					style = MaterialTheme.typography.bodyLarge,
					color = MaterialTheme.colorScheme.onSurface
				)
			}

			Spacer(Modifier.width(12.dp))

			Button(
				{ onConfirm() }, colors = ButtonDefaults.buttonColors(
					containerColor = MaterialTheme.colorScheme.error
				), elevation = buttonElevation, modifier = Modifier.weight(1f)
			) {
				Text(stringResource(R.string.delete), style = MaterialTheme.typography.bodyLarge)
			}
		}
	}, title = {
		Text(
			stringResource(R.string.delete_task_title),
			style = MaterialTheme.typography.titleLarge,
			fontWeight = FontWeight.SemiBold
		)
	}, text = {
		Text(stringResource(R.string.this_action_will_delete_the_task_permanently_and_cannot_be_undo))
	})

}

@Preview
@Composable
private fun DeleteDialogPreview() {
	PlantoTheme {
		DeleteDialog(
			onCancel = {},
			onConfirm = {}
		)
	}
}
