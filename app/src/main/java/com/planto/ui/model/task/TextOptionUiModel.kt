package com.planto.ui.model.task

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Archive
import androidx.compose.material.icons.outlined.Delete
import androidx.compose.material.icons.outlined.Unarchive
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextStyle
import com.planto.R

data class TextOptionUiModel(
	val id: Int,
	val text: String,
	val icon: ImageVector? = null,
	val iconTint: Color? = null,
	val enabled: Boolean = true,
	val textStyle: TextStyle? = null,
	val textColor: Color? = null,
	val disabledTextColor: Color? = null
) {
	companion object {
		val getTaskOptionsList = @Composable {
			listOf(
				TextOptionUiModel(
					1,
					stringResource(R.string.delete_task),
					Icons.Outlined.Delete,
					MaterialTheme.colorScheme.error,
					textColor = MaterialTheme.colorScheme.error
				),
				TextOptionUiModel(
					2,
					stringResource(R.string.archive_task),
					Icons.Outlined.Archive
				)
			)
		}
		val getArchivedTaskOptionsList = @Composable {
			listOf(
				TextOptionUiModel(
					1,
					stringResource(R.string.delete_task),
					Icons.Outlined.Delete,
					MaterialTheme.colorScheme.error,
					textColor = MaterialTheme.colorScheme.error
				),
				TextOptionUiModel(
					2,
					stringResource(R.string.unarchive_task),
					Icons.Outlined.Unarchive
				)
			)
		}
	}
}