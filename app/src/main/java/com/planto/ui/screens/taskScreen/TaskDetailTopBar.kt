package com.planto.ui.screens.taskScreen

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowBack
import androidx.compose.material.icons.automirrored.outlined.Undo
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.outlined.Archive
import androidx.compose.material.icons.outlined.Delete
import androidx.compose.material.icons.outlined.Save
import androidx.compose.material.icons.outlined.StarBorder
import androidx.compose.material.icons.outlined.Unarchive
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.planto.ui.animation.rememberAnimatedColor
import com.planto.ui.animation.taskBadgeEnterTransition
import com.planto.ui.animation.taskBadgeExitTransition
import com.planto.ui.components.CustomIconButton
import com.planto.ui.theme.PlantoTheme
import com.planto.ui.theme.starColor

@Composable
fun TaskDetailTopBar(
	isStarred: Boolean,
	isArchived: Boolean,
	canUndo: Boolean,
	onBackClick: () -> Unit,
	onUndoClick: () -> Unit,
	onSaveClick: () -> Unit,
	onToggleStar: () -> Unit,
	onToggleArchive: () -> Unit,
	onDeleteClick: () -> Unit,
	modifier: Modifier = Modifier
) {
	val starTint by rememberAnimatedColor(
		if (isStarred) starColor else MaterialTheme.colorScheme.onSurfaceVariant
	)
	val archiveTint by rememberAnimatedColor(
		if (isArchived) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant
	)

	Row(
		modifier = modifier.fillMaxWidth(),
		verticalAlignment = Alignment.CenterVertically,
		horizontalArrangement = Arrangement.SpaceBetween
	) {
		CustomIconButton(
			imageVector = Icons.AutoMirrored.Outlined.ArrowBack,
			contentDescription = null,
			clickableArea = 8.dp,
			onClick = onBackClick
		)

		Row(
			verticalAlignment = Alignment.CenterVertically,
			horizontalArrangement = Arrangement.spacedBy(8.dp)
		) {
			AnimatedVisibility(
				visible = canUndo,
				enter = taskBadgeEnterTransition(),
				exit = taskBadgeExitTransition()
			) {
				CustomIconButton(
					imageVector = Icons.AutoMirrored.Outlined.Undo,
					contentDescription = null,
					clickableArea = 8.dp,
					tint = MaterialTheme.colorScheme.primary,
					modifier = Modifier.size(40.dp),
					onClick = onUndoClick
				)
			}
			AnimatedVisibility(
				visible = canUndo,
				enter = taskBadgeEnterTransition(),
				exit = taskBadgeExitTransition()
			) {
				CustomIconButton(
					imageVector = Icons.Outlined.Save,
					contentDescription = null,
					clickableArea = 8.dp,
					tint = MaterialTheme.colorScheme.primary,
					modifier = Modifier.size(40.dp),
					onClick = onSaveClick
				)
			}
			CustomIconButton(
				imageVector = if (isStarred) Icons.Filled.Star else Icons.Outlined.StarBorder,
				contentDescription = null,
				clickableArea = 8.dp,
				tint = starTint,
				modifier = Modifier.size(40.dp),
				onClick = onToggleStar
			)
			CustomIconButton(
				imageVector = if (isArchived) Icons.Outlined.Unarchive else Icons.Outlined.Archive,
				contentDescription = null,
				clickableArea = 8.dp,
				tint = archiveTint,
				modifier = Modifier.size(40.dp),
				onClick = onToggleArchive
			)
			CustomIconButton(
				imageVector = Icons.Outlined.Delete,
				contentDescription = null,
				clickableArea = 8.dp,
				tint = MaterialTheme.colorScheme.error,
				modifier = Modifier.size(40.dp),
				onClick = onDeleteClick
			)
		}
	}
}

@Preview
@Composable
private fun TaskDetailTopBarPreview() {
	PlantoTheme {
		TaskDetailTopBar(
			isStarred = true,
			isArchived = false,
			canUndo = true,
			onBackClick = {},
			onUndoClick = {},
			onSaveClick = {},
			onToggleStar = {},
			onToggleArchive = {},
			onDeleteClick = {}
		)
	}
}
