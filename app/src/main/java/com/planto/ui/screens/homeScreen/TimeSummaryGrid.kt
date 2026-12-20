package com.planto.ui.screens.homeScreen

import android.content.res.Configuration.UI_MODE_NIGHT_YES
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.EventNote
import androidx.compose.material.icons.automirrored.outlined.ListAlt
import androidx.compose.material.icons.outlined.CalendarToday
import androidx.compose.material.icons.outlined.EventAvailable
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.planto.R
import com.planto.ui.model.task.TaskDateFilter
import com.planto.ui.theme.PlantoTheme

@Composable
fun TimeSummaryGrid(
	allCount: Int,
	todayCount: Int,
	upcomingCount: Int,
	noDateCount: Int,
	onCardClick: (TaskDateFilter) -> Unit,
	modifier: Modifier = Modifier
) {
	Column(
		modifier = modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(10.dp)
	) {
		Row(
			modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)
		) {
			TimeSummaryCard(
				title = stringResource(R.string.all_tasks),
				count = allCount,
				icon = Icons.AutoMirrored.Outlined.ListAlt,
				containerColor = MaterialTheme.colorScheme.primaryContainer.copy(0.2f),
				contentColor = MaterialTheme.colorScheme.primary,
				onClick = { onCardClick(TaskDateFilter.AllDates) },
				modifier = Modifier.weight(1f)
			)
			TimeSummaryCard(
				title = stringResource(R.string.today),
				count = todayCount,
				icon = Icons.Outlined.CalendarToday,
				containerColor = MaterialTheme.colorScheme.tertiaryContainer.copy(0.2f),
				contentColor = MaterialTheme.colorScheme.tertiary,
				onClick = { onCardClick(TaskDateFilter.Today) },
				modifier = Modifier.weight(1f)
			)
		}

		Row(
			modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)
		) {
			TimeSummaryCard(
				title = stringResource(R.string.upcoming),
				count = upcomingCount,
				icon = Icons.AutoMirrored.Outlined.EventNote,
				containerColor = MaterialTheme.colorScheme.surfaceContainerHighest,
				contentColor = MaterialTheme.colorScheme.onSurface,
				onClick = { onCardClick(TaskDateFilter.Upcoming) },
				modifier = Modifier.weight(1f)
			)
			TimeSummaryCard(
				title = stringResource(R.string.no_date),
				count = noDateCount,
				icon = Icons.Outlined.EventAvailable,
				containerColor = MaterialTheme.colorScheme.surfaceContainerLow,
				contentColor = MaterialTheme.colorScheme.onSurfaceVariant,
				onClick = { onCardClick(TaskDateFilter.NoDate) },
				modifier = Modifier.weight(1f)
			)
		}
	}
}

@Composable
private fun TimeSummaryCard(
	title: String,
	count: Int,
	icon: ImageVector,
	containerColor: Color,
	contentColor: Color,
	onClick: () -> Unit,
	modifier: Modifier = Modifier
) {
	Surface(
		onClick = onClick,
		modifier = modifier,
		shape = RoundedCornerShape(16.dp),
		color = containerColor
	) {
		Column(
			modifier = Modifier.padding(14.dp)
		) {
			Row(
				modifier = Modifier.fillMaxWidth(),
				horizontalArrangement = Arrangement.SpaceBetween,
				verticalAlignment = Alignment.CenterVertically
			) {
				Text(
					text = title, style = MaterialTheme.typography.titleSmall, color = contentColor
				)
				Icon(
					imageVector = icon,
					contentDescription = null,
					modifier = Modifier.size(24.dp),
					tint = contentColor
				)
			}
			Spacer(Modifier.height(8.dp))
			Text(
				text = stringResource(R.string.tasks_count, count),
				style = MaterialTheme.typography.bodyMedium,
				fontWeight = FontWeight.SemiBold,
				color = contentColor
			)
		}
	}
}

@Preview(showBackground = true, uiMode = UI_MODE_NIGHT_YES)
@Composable
private fun TimeSummaryGridPreview() {
	PlantoTheme {
		TimeSummaryGrid(
			allCount = 1, todayCount = 2, upcomingCount = 3, noDateCount = 4, onCardClick = {})
	}
}
