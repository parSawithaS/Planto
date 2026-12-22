package com.planto.ui.screens.calendarScreen

import android.content.res.Configuration.UI_MODE_NIGHT_YES
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.CalendarToday
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.planto.R
import com.planto.ui.components.SectionSpacing
import com.planto.ui.components.task.ConcretedTaskSection
import com.planto.ui.components.task.EmptyTaskState
import com.planto.ui.model.task.TaskSectionType
import com.planto.ui.model.task.TaskSectionUiModel
import com.planto.ui.model.task.TaskUiModel
import com.planto.ui.screens.calendarScreen.state.CalendarUiEvent
import com.planto.ui.screens.calendarScreen.state.CalendarUiState
import com.planto.ui.theme.PlantoTheme
import com.planto.utils.simpleDate.PlantoDate
import com.planto.utils.simpleDate.helpers.now
import com.planto.utils.simpleDate.helpers.toSimpleDate
import com.planto.utils.simpleDate.model.DateDisplayFormat
import com.planto.utils.simpleDate.toDisplayString
import io.github.alirezajavan.shamsipicker.model.ShamsiDate
import io.github.alirezajavan.shamsipicker.model.ShamsiDatePickerConfig
import io.github.alirezajavan.shamsipicker.model.ShamsiDatePickerStyle
import io.github.alirezajavan.shamsipicker.ui.ShamsiDatePicker

@Composable
fun CalendarScreen(
	state: CalendarUiState,
	onEvent: (CalendarUiEvent) -> Unit,
	modifier: Modifier = Modifier,
) {
	val totalTasks = state.sections.sumOf { it.tasks.size }

	LazyColumn(
		modifier = modifier
			.fillMaxSize()
			.padding(12.dp)
	) {
		item(key = "calendar_content") {
			CalendarContent(
				onDateChange = {
					onEvent(CalendarUiEvent.DateSelected(PlantoDate.NormalDate(it.toSimpleDate())))
				}, modifier = Modifier.animateItem()
			)
		}

		item { Spacer(Modifier.height(SectionSpacing)) }

		item(key = "day_info_card") {
			DayInfoHeader(
				selectedDate = state.selectedDate,
				sections = state.sections,
				onEvent = onEvent,
				modifier = Modifier
					.padding(horizontal = 8.dp)
					.animateItem()
			)
		}

		item { Spacer(Modifier.height(SectionSpacing)) }

		if (totalTasks < 1) {
			item(key = "no_tasks") {
				EmptyTaskState(
					onAddTaskClick = { onEvent(CalendarUiEvent.AddTaskClicked(true)) },
					modifier = Modifier.animateItem()
				)
			}
		} else {
			state.sections.forEach { section ->
				if (section.tasks.isNotEmpty()) {
					item(key = "section_${section.type}") {
						val sectionTitle = when (section.type) {
							TaskSectionType.Doing -> stringResource(R.string.active)
							TaskSectionType.Completed -> stringResource(R.string.completed)
							else -> section.title
						}
						ConcretedTaskSection(
							section = section.copy(title = sectionTitle),
							onToggle = { onEvent(CalendarUiEvent.SectionToggled(it.type)) },
							onHeaderOptionClicked = {},
							onCompletionToggle = { id ->
								onEvent(
									CalendarUiEvent.TaskCompletionToggled(
										id
									)
								)
							},
							onStarToggle = { id -> onEvent(CalendarUiEvent.TaskStarToggled(id)) },
							onOptionClicked = { id ->
								onEvent(
									CalendarUiEvent.TaskOptionClicked(
										true,
										id
									)
								)
							},
							onTaskClick = { id -> onEvent(CalendarUiEvent.TaskClicked(id)) },
							sectionModifier = Modifier.animateItem(),
							taskModifier = Modifier.animateItem(),
							showFullDateMeta = section.type.isCompletedSection()
						)
					}
					item { Spacer(Modifier.height(8.dp)) }
				}
			}
		}
	}
}

@Composable
private fun CalendarContent(
	onDateChange: (ShamsiDate) -> Unit,
	modifier: Modifier = Modifier,
) {
	Card(
		modifier = modifier.fillMaxWidth(),
		shape = RoundedCornerShape(24.dp),
		colors = CardDefaults.cardColors(
			containerColor = MaterialTheme.colorScheme.surfaceContainerLow
		),
		elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
	) {
		Column(
			modifier = Modifier
				.fillMaxWidth()
				.padding(8.dp),
			horizontalAlignment = Alignment.CenterHorizontally,
		) {
			ShamsiDatePicker(
				onValueChange = onDateChange, config = ShamsiDatePickerConfig(
					style = ShamsiDatePickerStyle.Calendar
				)
			)
		}
	}
}

@Composable
private fun DayInfoHeader(
	selectedDate: PlantoDate,
	sections: List<TaskSectionUiModel>,
	onEvent: (CalendarUiEvent) -> Unit,
	modifier: Modifier = Modifier
) {
	val tasksSize = sections.sumOf { it.tasks.size }

	Row(
		modifier = modifier.fillMaxWidth(),
		verticalAlignment = Alignment.CenterVertically,
		horizontalArrangement = Arrangement.SpaceBetween
	) {
		Row(
			verticalAlignment = Alignment.CenterVertically,
			horizontalArrangement = Arrangement.spacedBy(8.dp)
		) {
			Icon(
				imageVector = Icons.Outlined.CalendarToday,
				contentDescription = null,
				tint = MaterialTheme.colorScheme.primary,
				modifier = Modifier.size(20.dp)
			)
			Text(
				text = selectedDate.toDisplayString(
					DateDisplayFormat.COMPACT,
					includeTime = false,
					lowerRelatives = false
				),
				style = MaterialTheme.typography.titleMedium,
				fontWeight = FontWeight.SemiBold
			)
		}

		Text(
			text = if (tasksSize < 1) stringResource(R.string.no_tasks) else stringResource(
				R.string.tasks_size, tasksSize
			),
			style = MaterialTheme.typography.bodySmall,
			color = MaterialTheme.colorScheme.onSurfaceVariant
		)
	}
}

@Preview(showBackground = true, showSystemUi = true, uiMode = UI_MODE_NIGHT_YES)
@Composable
fun CalendarScreenPreview() {
	PlantoTheme {
		CalendarScreen(
			state = CalendarUiState(
				selectedDate = PlantoDate.NormalDate(now), tasks = listOf(
					TaskUiModel(
						id = 1,
						title = "Task 1",
						isCompleted = false,
						isStarred = true,
						dueDate = PlantoDate.NormalDate(now)
					), TaskUiModel(
						id = 2,
						title = "Task 2",
						isCompleted = true,
						isStarred = false,
						dueDate = PlantoDate.NormalDate(now)
					)
				)
			), onEvent = {})
	}
}
