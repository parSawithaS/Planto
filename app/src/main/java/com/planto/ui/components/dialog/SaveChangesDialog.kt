package com.planto.ui.components.dialog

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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.planto.ui.theme.PlantoTheme

@Composable
fun SaveChangesDialog(
	onDismiss: () -> Unit,
	onDiscard: () -> Unit,
	onSave: () -> Unit
) {
	val buttonElevation = ButtonDefaults.buttonElevation(
		defaultElevation = 8.dp,
		focusedElevation = 8.dp,
		hoveredElevation = 8.dp,
		pressedElevation = 12.dp
	)

	AlertDialog(
		onDismissRequest = onDismiss,
		title = {
			Text(
				text = "Save changes?",
				style = MaterialTheme.typography.titleLarge,
				fontWeight = FontWeight.SemiBold
			)
		},
		text = {
			Text(text = "You have unsaved changes. Do you want to save them before leaving?")
		},
		confirmButton = {
			Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
				Button(
					onClick = onDiscard,
					colors = ButtonDefaults.buttonColors(
						containerColor = MaterialTheme.colorScheme.surfaceContainer
					),
					elevation = buttonElevation,
					modifier = Modifier.weight(1f)
				) {
					Text(
						text = "Discard",
						style = MaterialTheme.typography.bodyLarge,
						color = MaterialTheme.colorScheme.onSurface
					)
				}

				Spacer(Modifier.width(12.dp))

				Button(
					onClick = onSave,
					colors = ButtonDefaults.buttonColors(
						containerColor = MaterialTheme.colorScheme.primary
					),
					elevation = buttonElevation,
					modifier = Modifier.weight(1f)
				) {
					Text(
						text = "Save",
						style = MaterialTheme.typography.bodyLarge
					)
				}
			}
		}
	)
}

@Preview
@Composable
private fun SaveChangesDialogPreview() {
	PlantoTheme {
		SaveChangesDialog(onDismiss = {}, onDiscard = {}, onSave = {})
	}
}
