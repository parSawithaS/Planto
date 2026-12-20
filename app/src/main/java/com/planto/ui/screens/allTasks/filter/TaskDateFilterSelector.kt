package com.planto.ui.screens.allTasks.filter

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.EventNote
import androidx.compose.material.icons.outlined.CalendarToday
import androidx.compose.material.icons.outlined.DateRange
import androidx.compose.material.icons.outlined.EventAvailable
import androidx.compose.material.icons.outlined.History
import androidx.compose.material.icons.outlined.WarningAmber
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.planto.ui.components.scrollOffset
import com.planto.ui.model.task.TaskDateFilter
import com.planto.ui.model.task.TaskSectionType
import com.planto.ui.theme.PlantoTheme

@Composable
fun TaskDateFilterSelector(
	selectedStatus: TaskSectionType,
	selectedFilter: TaskDateFilter,
	onFilterSelected: (TaskDateFilter) -> Unit,
	modifier: Modifier = Modifier,
	contentPadding: PaddingValues = PaddingValues(0.dp)
) {
	val filters = if (selectedStatus == TaskSectionType.Completed) {
		listOf(
			TaskDateFilter.AllDates,
			TaskDateFilter.Today,
			TaskDateFilter.Past,
			TaskDateFilter.NoDate
		)
	} else {
		listOf(
			TaskDateFilter.AllDates,
			TaskDateFilter.Today,
			TaskDateFilter.Overdue,
			TaskDateFilter.Upcoming,
			TaskDateFilter.NoDate
		)
	}

	val listState = rememberLazyListState()

	val scrollOffset = scrollOffset()
	LaunchedEffect(selectedFilter, selectedStatus, filters) {
		val index = filters.indexOfFirst { it == selectedFilter }
		if (index >= 0) {
			listState.animateScrollToItem(index, scrollOffset)
		}
	}

	LazyRow(
		state = listState,
		modifier = modifier.fillMaxWidth(),
		horizontalArrangement = Arrangement.spacedBy(8.dp),
		contentPadding = contentPadding
	) {
		items(filters, key = { it.name }) { dateFilter ->
			DateFilterChip(
				dateFilter = dateFilter,
				isSelected = dateFilter == selectedFilter,
				onClick = { onFilterSelected(dateFilter) }
			)
		}
	}
}

@Composable
private fun DateFilterChip(
	dateFilter: TaskDateFilter,
	isSelected: Boolean,
	onClick: () -> Unit,
	modifier: Modifier = Modifier
) {
	val accentColor = when (dateFilter) {
		TaskDateFilter.AllDates -> MaterialTheme.colorScheme.primary
		TaskDateFilter.Today -> MaterialTheme.colorScheme.tertiary
		TaskDateFilter.Overdue -> MaterialTheme.colorScheme.error
		TaskDateFilter.Upcoming, TaskDateFilter.Past -> MaterialTheme.colorScheme.secondary
		TaskDateFilter.NoDate -> MaterialTheme.colorScheme.onSurfaceVariant
	}

	val containerColor by animateColorAsState(
		targetValue = if (isSelected) accentColor.copy(alpha = 0.2f) else MaterialTheme.colorScheme.surfaceContainer,
		animationSpec = tween(200),
		label = "dateBg"
	)
	val contentColor by animateColorAsState(
		targetValue = if (isSelected) accentColor else MaterialTheme.colorScheme.onSurfaceVariant,
		animationSpec = tween(200),
		label = "dateFg"
	)

	val icon = when (dateFilter) {
		TaskDateFilter.AllDates -> Icons.Outlined.DateRange
		TaskDateFilter.Overdue -> Icons.Outlined.WarningAmber
		TaskDateFilter.Today -> Icons.Outlined.CalendarToday
		TaskDateFilter.Upcoming -> Icons.AutoMirrored.Outlined.EventNote
		TaskDateFilter.Past -> Icons.Outlined.History
		TaskDateFilter.NoDate -> Icons.Outlined.EventAvailable
	}

	Surface(
		onClick = onClick,
		shape = RoundedCornerShape(50),
		color = containerColor,
		contentColor = contentColor,
		border = BorderStroke(
			1.dp,
			if (isSelected) accentColor.copy(alpha = 0.6f)
			else MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f)
		),
		modifier = modifier
	) {
		Row(
			modifier = Modifier.padding(horizontal = 14.dp, vertical = 7.dp),
			verticalAlignment = Alignment.CenterVertically
		) {
			Icon(
				imageVector = icon,
				contentDescription = null,
				modifier = Modifier.size(16.dp),
				tint = contentColor
			)
			Spacer(Modifier.width(6.dp))
			Text(
				text = stringResource(dateFilter.getLabelRes()),
				style = MaterialTheme.typography.labelLarge,
				fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium
			)
		}
	}
}

@Preview(showBackground = true)
@Composable
private fun TaskDateFilterSelectorPreview() {
	PlantoTheme {
		TaskDateFilterSelector(
			selectedStatus = TaskSectionType.Doing,
			selectedFilter = TaskDateFilter.AllDates,
			onFilterSelected = {}
		)
	}
}
