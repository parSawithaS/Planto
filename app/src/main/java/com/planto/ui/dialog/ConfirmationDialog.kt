package com.planto.ui.dialog

import android.annotation.SuppressLint
import android.content.res.Configuration.UI_MODE_NIGHT_YES
import androidx.annotation.StringRes
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.WarningAmber
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import com.planto.R
import com.planto.ui.theme.PlantoTheme
import com.planto.utils.debugLog
import com.planto.utils.isNotNull

data class ConfirmationDialogData(
	@StringRes val titleRes: Int,
	@StringRes val subtitleRes: Int,
	@StringRes val cancelButtonRes: Int = R.string.cancel,
	@StringRes val confirmButtonRes: Int = R.string.confirm,
	val titleColor: Color? = null,
	val subtitleColor: Color? = null,
	val cancelButtonColor: Color? = null,
	val confirmButtonColor: Color? = null,
	val cancelTextColor: Color? = null,
	val confirmTextColor: Color? = null,
	val centerTitle: Boolean = false,
	val icon: ImageVector? = null,
	val iconTint: Color? = null,
	val onCancel: () -> Unit = {},
	val onConfirm: () -> Unit,
	val onDismiss: () -> Unit = onCancel
) {

	companion object {
		@Composable
		fun getDefaultDeleteAllDialog(onConfirm: () -> Unit) =
			ConfirmationDialogData(
				R.string.delete_all_tasks_confirm_title,
				R.string.this_action_deletes_all_tasks_of_this_section_and_cannot_be_undo,
				titleColor = MaterialTheme.colorScheme.error,
				centerTitle = true,
				icon = Icons.Default.WarningAmber,
				iconTint = MaterialTheme.colorScheme.error,
				confirmButtonRes = R.string.delete_all,
				confirmTextColor = MaterialTheme.colorScheme.onError,
				confirmButtonColor = MaterialTheme.colorScheme.error,
				onConfirm = onConfirm
			)

		@Composable
		fun getDefaultArchiveAllDialog(onConfirm: () -> Unit) =
			ConfirmationDialogData(
				R.string.archive_all_tasks,
				R.string.archive_all_tasks_subtitle,
				confirmButtonRes = R.string.archive_all,
				confirmButtonColor = MaterialTheme.colorScheme.inverseSurface,
				confirmTextColor = MaterialTheme.colorScheme.inverseOnSurface,
				onConfirm = onConfirm
			)
	}


}

@Composable
fun ConfirmationDialog(
	dialogData: ConfirmationDialogData,
	modifier: Modifier = Modifier,
	onDialogClose: () -> Unit = {}
) {
	val data = dialogData.copy(
		titleColor = dialogData.titleColor.takeIf { it.isNotNull() }
			?: MaterialTheme.colorScheme.onSurface,
		subtitleColor = dialogData.subtitleColor.takeIf { it.isNotNull() }
			?: MaterialTheme.colorScheme.onSurfaceVariant,
		cancelButtonColor = dialogData.cancelButtonColor.takeIf { it.isNotNull() }
			?: MaterialTheme.colorScheme.surfaceContainerHigh,
		confirmButtonColor = dialogData.confirmButtonColor.takeIf { it.isNotNull() }
			?: MaterialTheme.colorScheme.primary,
		cancelTextColor = dialogData.cancelTextColor.takeIf { it.isNotNull() }
			?: MaterialTheme.colorScheme.onSurface,
		confirmTextColor = dialogData.confirmTextColor.takeIf { it.isNotNull() }
			?: MaterialTheme.colorScheme.onPrimary,
	)

	val buttonElevation = ButtonDefaults.buttonElevation(
		defaultElevation = 6.dp,
		focusedElevation = 6.dp,
		hoveredElevation = 6.dp,
		pressedElevation = 10.dp
	)


	Dialog(onDismissRequest = {
		onDialogClose()
		data.onDismiss()
	}) {
		Column(
			modifier = modifier
				.clip(RoundedCornerShape(30.dp))
				.background(MaterialTheme.colorScheme.surfaceContainer)
				.padding(24.dp),
			horizontalAlignment = Alignment.CenterHorizontally
		) {

				if (data.icon.isNotNull()) {
					Icon(
						data.icon!!, null,
						modifier = Modifier.size(52.dp),
						tint = data.iconTint ?: MaterialTheme.colorScheme.onSurface
					)
					Spacer(Modifier.height(12.dp))
				}

				Text(
					stringResource(data.titleRes),
					style = MaterialTheme.typography.titleLarge,
					fontWeight = FontWeight.SemiBold,
					color = data.titleColor!!,
					modifier = Modifier.fillMaxWidth(),
					textAlign = if (data.centerTitle) TextAlign.Center else TextAlign.Start
				)

			Spacer(Modifier.height(16.dp))

			Text(
				stringResource(data.subtitleRes),
				color = data.subtitleColor!!,
				modifier = Modifier.fillMaxWidth(),
				style = MaterialTheme.typography.labelLarge
			)

			Spacer(Modifier.height(24.dp))

			Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
				Button(
					{
						onDialogClose()
						data.onCancel()
					},
					colors = ButtonDefaults.buttonColors(containerColor = data.cancelButtonColor!!),
					elevation = buttonElevation,
					modifier = Modifier.weight(1f)
				) {
					Text(
						stringResource(data.cancelButtonRes),
						style = MaterialTheme.typography.bodyLarge,
						color = data.cancelTextColor!!
					)
				}

				Spacer(Modifier.width(12.dp))

				Button(
					{
						onDialogClose()
						data.onConfirm()
					}, colors = ButtonDefaults.buttonColors(
						containerColor = data.confirmButtonColor!!
					), elevation = buttonElevation, modifier = Modifier.weight(1f)
				) {
					Text(
						stringResource(data.confirmButtonRes),
						style = MaterialTheme.typography.bodyLarge,
						color = data.confirmTextColor!!
					)
				}
			}

		}
	}
}

@Preview(uiMode = UI_MODE_NIGHT_YES)
@Composable
private fun ConfirmationDialogPreview() {
	PlantoTheme {
		Scaffold(modifier = Modifier.fillMaxWidth()) { i ->

				ConfirmationDialog(
					ConfirmationDialogData.getDefaultDeleteAllDialog { },
					modifier = Modifier.padding(i)
				)


		}
	}
}
