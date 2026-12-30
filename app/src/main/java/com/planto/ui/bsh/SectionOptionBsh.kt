package com.planto.ui.bsh

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowForward
import androidx.compose.material.icons.outlined.Archive
import androidx.compose.material.icons.outlined.Dangerous
import androidx.compose.material.icons.outlined.DeleteSweep
import androidx.compose.material.icons.outlined.LibraryAddCheck
import androidx.compose.material.icons.outlined.Unarchive
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.planto.R
import com.planto.ui.model.task.TaskSectionType
import com.planto.ui.model.task.TaskSectionUiModel
import com.planto.ui.theme.PlantoTheme
import com.planto.utils.isNotNull

sealed interface SectionOptionEvent {
	data object DeleteAllCompleted : SectionOptionEvent
	data object ToggleArchiveAll : SectionOptionEvent
	data object DeleteAll : SectionOptionEvent
	data object ArchiveAll : SectionOptionEvent
	data object SeeAll : SectionOptionEvent
}

@Composable
fun SectionOptionBottomSheet(
	section: TaskSectionUiModel,
	isArchivedSection: Boolean = false,
	onSelect: (SectionOptionEvent) -> Unit
) {
	val anyTasksAvailable = section.tasks.isNotEmpty()
	val isAllSection = anyTasksAvailable && section.tasks.any{it.isCompleted} && section.tasks.any { !it.isCompleted }
	val isCompletedSection = anyTasksAvailable && (isAllSection || section.tasks.all { it.isCompleted })
	val isActiveSection = anyTasksAvailable && (isAllSection || section.tasks.all { !it.isCompleted })

	val textColor = if (anyTasksAvailable) MaterialTheme.colorScheme.onSurface
	else MaterialTheme.colorScheme.onSurface.copy(0.5f)
	val fontStyle = if (anyTasksAvailable) FontStyle.Normal else FontStyle.Italic


	val deleteColor = if (anyTasksAvailable) MaterialTheme.colorScheme.error
	else MaterialTheme.colorScheme.onSurface.copy(0.5f)


	Column(
		Modifier
			.fillMaxWidth()
	) {
		if (!isArchivedSection)
			SectionOption(
			stringResource(R.string.see_all),
			Icons.AutoMirrored.Outlined.ArrowForward,
			MaterialTheme.colorScheme.onSurface,
			28.dp
		) { onSelect(SectionOptionEvent.SeeAll) }


		if (anyTasksAvailable && !isArchivedSection)
			HorizontalDivider(Modifier.height(8.dp))


		if (isCompletedSection)
			SectionOption(
				if (isArchivedSection) stringResource(R.string.unarchive_completed_tasks)
				else stringResource(R.string.archive_completed_tasks),
				Icons.Outlined.LibraryAddCheck,
				textColor,
				26.dp,
			) { onSelect(SectionOptionEvent.ToggleArchiveAll) }

		if (isActiveSection)
			SectionOption(
				if (isArchivedSection) stringResource(R.string.unarchive_all_tasks)
				else stringResource(R.string.archive_all_tasks),
				if (isArchivedSection) Icons.Outlined.Unarchive else Icons.Outlined.Archive,
				textColor,
				26.dp,
				fontStyle = fontStyle
			) { onSelect(SectionOptionEvent.ArchiveAll) }


		if (isAllSection)
			HorizontalDivider(Modifier.height(8.dp))


		if (isCompletedSection)
			SectionOption(
				stringResource(R.string.delete_completed_tasks),
				Icons.Outlined.DeleteSweep,
				deleteColor,
				28.dp,
				fontStyle = fontStyle
			) { onSelect(SectionOptionEvent.DeleteAllCompleted) }

		if (isActiveSection)
			SectionOption(
				stringResource(R.string.delete_all_tasks),
				Icons.Outlined.Dangerous,
				deleteColor,
				28.dp,
				fontStyle = fontStyle
			) { onSelect(SectionOptionEvent.DeleteAll) }

	}
}

@Composable
private fun SectionOption(
	text: String, icon: ImageVector?,
	color: Color = MaterialTheme.colorScheme.onSurface,
	iconSize: Dp = 24.dp,
	style: TextStyle = MaterialTheme.typography.titleSmall,
	fontStyle: FontStyle = FontStyle.Normal,
	modifier: Modifier = Modifier,
	onSelect: () -> Unit
) {
	Row(
		modifier = modifier
			.fillMaxWidth()
			.clickable { onSelect() }
			.padding(16.dp),
		verticalAlignment = Alignment.CenterVertically) {
		if (icon.isNotNull())
			Icon(
				icon!!, null,
				tint = color,
				modifier = Modifier
					.padding(end = 12.dp)
					.size(iconSize)
			)

		Text(
			text,
			style = style,
			color = color,
			fontStyle = fontStyle
		)
	}

}

@Composable
@Preview(showBackground = true)
private fun Preview() {
	PlantoTheme {
		SectionOptionBottomSheet(TaskSectionUiModel(emptyList(),
			TaskSectionType.AllDates), isArchivedSection = true) {}
	}
}