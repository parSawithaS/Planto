package com.planto.ui.components.filter

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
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
import androidx.compose.material.icons.outlined.RadioButtonUnchecked
import androidx.compose.material.icons.outlined.TaskAlt
import androidx.compose.material.icons.outlined.WarningAmber
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.planto.ui.components.scrollOffset
import com.planto.ui.model.task.TaskDateFilter
import com.planto.ui.model.task.TaskDateFilter.AllDates
import com.planto.ui.model.task.TaskDateFilter.Completed
import com.planto.ui.model.task.TaskDateFilter.Doing
import com.planto.ui.model.task.TaskDateFilter.NoDate
import com.planto.ui.model.task.TaskDateFilter.Overdue
import com.planto.ui.model.task.TaskDateFilter.Past
import com.planto.ui.model.task.TaskDateFilter.RecentlyCompleted
import com.planto.ui.model.task.TaskDateFilter.Today
import com.planto.ui.model.task.TaskDateFilter.Upcoming
import com.planto.ui.model.task.TaskStatusFilter
import com.planto.ui.theme.PlantoTheme
import com.planto.utils.isNotNull

@Composable
fun TaskDateFilterSelector(
	selectedStatus: TaskStatusFilter,
	selectedFilter: TaskDateFilter,
	defaultFilters: List<TaskDateFilter>? = null,
	onFilterSelected: (TaskDateFilter) -> Unit,
	modifier: Modifier = Modifier,
	contentPadding: PaddingValues = PaddingValues(0.dp)
) {
	val filters = defaultFilters.takeIf { it.isNotNull() } ?: when (selectedStatus) {
		TaskStatusFilter.All -> listOf(
			AllDates,
			Today,
			Overdue,
			Upcoming,
			Completed,
			NoDate
		)

		TaskStatusFilter.Doing -> listOf(
			AllDates,
			Today,
			Overdue,
			Upcoming,
			NoDate
		)

		TaskStatusFilter.Completed -> listOf(
			AllDates,
			NoDate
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

	Column(modifier = modifier.fillMaxWidth()) {
		LazyRow(
			state = listState,
			modifier = Modifier.fillMaxWidth(),
			horizontalArrangement = Arrangement.spacedBy(20.dp),
			contentPadding = contentPadding
		) {
			items(filters, key = { it.name }) { dateFilter ->
				DateFilterTab(
					dateFilter = dateFilter,
					isSelected = dateFilter == selectedFilter,
					onClick = { onFilterSelected(dateFilter) }
				)
			}
		}
		HorizontalDivider(
			modifier = Modifier.padding(contentPadding),
			thickness = 1.dp,
			color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.35f)
		)
	}
}

@Composable
private fun DateFilterTab(
	dateFilter: TaskDateFilter,
	isSelected: Boolean,
	onClick: () -> Unit,
	modifier: Modifier = Modifier
) {
	val accentColor = when (dateFilter) {
		AllDates -> MaterialTheme.colorScheme.primary
		Upcoming -> MaterialTheme.colorScheme.secondary
		Today -> MaterialTheme.colorScheme.tertiary
		Overdue -> MaterialTheme.colorScheme.error
		Past, RecentlyCompleted, NoDate, Doing, Completed -> MaterialTheme.colorScheme.onSurface
	}

	val contentColor by animateColorAsState(
		targetValue = if (isSelected) accentColor else MaterialTheme.colorScheme.onSurfaceVariant.copy(
			alpha = 0.78f
		),
		animationSpec = tween(200),
		label = "dateFg"
	)
	val indicatorAlpha by animateFloatAsState(
		targetValue = if (isSelected) 1f else 0f,
		animationSpec = tween(200),
		label = "dateIndicator"
	)

	val icon = when (dateFilter) {
		AllDates -> Icons.Outlined.DateRange
		Overdue -> Icons.Outlined.WarningAmber
		Today -> Icons.Outlined.CalendarToday
		Upcoming -> Icons.AutoMirrored.Outlined.EventNote
		Past -> Icons.Outlined.History
		NoDate -> Icons.Outlined.EventAvailable
		RecentlyCompleted, Completed -> Icons.Outlined.TaskAlt
		Doing -> Icons.Outlined.RadioButtonUnchecked
	}

	Column(
		modifier = modifier
			.width(IntrinsicSize.Max)
			.clip(RoundedCornerShape(topStart = 8.dp, topEnd = 8.dp))
			.clickable(
				interactionSource = remember { MutableInteractionSource() },
				indication = ripple(color = accentColor),
				onClick = onClick
			),
		horizontalAlignment = Alignment.CenterHorizontally
	) {
		Row(
			modifier = Modifier.padding(horizontal = 4.dp, vertical = 10.dp),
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
				fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
				color = contentColor,
				maxLines = 1
			)
		}
		Box(
			modifier = Modifier
				.alpha(indicatorAlpha)
				.fillMaxWidth()
				.height(3.dp)
				.clip(RoundedCornerShape(topStart = 3.dp, topEnd = 3.dp))
				.background(accentColor)
		)
	}
}

@Preview(showBackground = true)
@Composable
private fun TaskDateFilterSelectorPreview() {
	PlantoTheme {
		TaskDateFilterSelector(
			selectedStatus = TaskStatusFilter.All,
			selectedFilter = Today,
			onFilterSelected = {}
		)
	}
}
