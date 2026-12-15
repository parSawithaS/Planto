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
import androidx.compose.foundation.lazy.items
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
import com.planto.ui.components.TaskItem
import com.planto.ui.components.TaskSectionHeader
import com.planto.ui.model.task.TaskSectionUiModel
import com.planto.ui.model.task.TaskUiModel
import com.planto.ui.screens.calendarScreen.state.CalendarUiEvent
import com.planto.ui.screens.calendarScreen.state.CalendarUiState
import com.planto.ui.theme.PlantoTheme
import com.planto.utils.date.DateDisplayFormat
import com.planto.utils.date.SimpleDate
import com.planto.utils.date.SimpleDate.Companion.toSimpleDate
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
	LazyColumn(
		modifier = modifier
			.fillMaxSize()
			.padding(12.dp)
	) {

			item(key = "calendar_content") {
				CalendarContent(
					onDateChange = {
						onEvent(CalendarUiEvent.DateSelected(it.toSimpleDate()))
					}, modifier = Modifier.animateItem())
			}

			item { Spacer(Modifier.height(SectionSpacing)) }

			item(key = "day_info_card") {
				DayInfoHeader(
					selectedDate = state.selectedDate,
					sections = state.sections,
					onEvent = onEvent,
					modifier = Modifier.padding(horizontal = 8.dp).animateItem()
				)
			}

			state.sections.forEach { section ->
				item { Spacer(Modifier.height(SectionSpacing)) }

				item(key = "section_${section.type}") {
					TaskSectionHeader(
						section = section,
						tasksSize = section.tasks.size,
						onToggle = { onEvent(CalendarUiEvent.SectionToggled(section.type)) },
						modifier = Modifier.animateItem(),
					)
				}

				if (section.isExpanded) {
					items(
						items = section.tasks, key = { "task_${it.id}" },
					) { task ->
						TaskItem(
							task = task,
							onCompletionToggle = {
								onEvent(CalendarUiEvent.TaskCompletionToggled(task.id))
							},
							onStarToggle = { onEvent(CalendarUiEvent.TaskStarToggled(task.id)) },
							onOptionClicked = {
								onEvent(
									CalendarUiEvent.TaskOptionClicked(
										true, task.id
									)
								)
							},
							onClick = { onEvent(CalendarUiEvent.TaskClicked(task.id)) },
							modifier = Modifier.padding(top = 4.dp).animateItem(),
							showFullDateMeta = true
						)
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
	selectedDate: SimpleDate,
	sections: List<TaskSectionUiModel>,
	onEvent: (CalendarUiEvent) -> Unit,
	modifier: Modifier = Modifier
) {
	val tasksSize = sections.let {
		var size = 0
		sections.forEach {
			size += it.tasks.size
		}
		size
	}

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
				text = selectedDate.toDisplayString(DateDisplayFormat.COMPACT,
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


//	Card(
//		modifier = modifier
//			.fillMaxWidth()
//			.padding(horizontal = 12.dp), shape = RoundedCornerShape(
//			topStart = 24.dp, topEnd = 24.dp
//		), colors = CardDefaults.cardColors(
//			containerColor = MaterialTheme.colorScheme.surfaceContainerLow
//		)
//	) {
//		Column(
//			modifier = Modifier
//				.fillMaxSize()
//				.padding(16.dp)
//		) {
//
//			Spacer(Modifier.height(12.dp))
//
//			LazyColumn(
//				modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(8.dp)
//			) {
//				sections.forEachIndexed { index, section ->
//					if (index > 0) {
//						item(key = "gap_${section.type}") {
//							Spacer(modifier = Modifier.height(SectionSpacing))
//						}
//					}
//
//					item(key = "section_${section.type}") {
//						TaskSectionHeader(
//							section = section,
//							tasksSize = section.tasks.size,
//							onToggle = { onEvent(CalendarUiEvent.SectionToggled(section.type)) },
//							modifier = Modifier
//								.animateItem(),
//						)
//					}
//
//					item { Spacer(Modifier.height(4.dp)) }
//
//					if (section.isExpanded) {
//						items(
//							items = section.tasks, key = { "task_${it.id}" },
//						) { task ->
//							TaskItem(
//								task = task,
//								onCompletionToggle = {
//									onEvent(CalendarUiEvent.TaskCompletionToggled(task.id))
//								},
//								onStarToggle = { onEvent(CalendarUiEvent.TaskStarToggled(task.id)) },
//								onOptionClicked = {
//									onEvent(
//										CalendarUiEvent.TaskOptionClicked(
//											true, task.id
//										)
//									)
//								},
//								onClick = { onEvent(CalendarUiEvent.TaskClicked(task.id)) },
//								modifier = Modifier
//									.padding(
//										vertical = ItemsVerticalPadding
//									)
//									.animateItem()
//							)
//						}
//
//					}
//				}
//			}
//
//		}
//	}
}


@Preview(showBackground = true, showSystemUi = true, uiMode = UI_MODE_NIGHT_YES)
@Composable
fun CalendarScreenPreview() {
	PlantoTheme {
		CalendarScreen(
			state = CalendarUiState(
				selectedDate = SimpleDate.now, tasks = listOf(
					TaskUiModel(
						id = 1,
						title = "Task 1",
						isCompleted = false,
						isStarred = true,
						dueDate = SimpleDate.now
					), TaskUiModel(
						id = 2,
						title = "Task 2",
						isCompleted = true,
						isStarred = false,
						dueDate = SimpleDate.now
					)
				)
			), onEvent = {})
	}
}
