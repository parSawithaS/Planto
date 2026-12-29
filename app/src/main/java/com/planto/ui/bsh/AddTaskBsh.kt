package com.planto.ui.bsh

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.EditCalendar
import androidx.compose.material.icons.filled.EventAvailable
import androidx.compose.material.icons.outlined.AccessTime
import androidx.compose.material.icons.outlined.ChevronRight
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.automirrored.outlined.Notes
import androidx.compose.material.icons.outlined.Repeat
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.planto.R
import com.planto.domain.other.TaskRules
import com.planto.domain.recurrence.Recurrence
import com.planto.sample.AllTasksSampleData
import com.planto.ui.components.filter.CategoryFilterRow
import com.planto.ui.dialog.DatePickerDialog
import com.planto.ui.dialog.TimePickerDialog
import com.planto.ui.model.CategoryUiModel
import com.planto.ui.model.task.TaskUiModel
import com.planto.ui.model.task.toSummaryString
import com.planto.ui.theme.PlantoTheme
import com.planto.utils.isNotNull
import com.planto.utils.simpleDate.PlantoDate
import com.planto.utils.simpleDate.SimpleDate
import com.planto.utils.simpleDate.SimpleDateRange
import com.planto.utils.simpleDate.hasTime
import com.planto.utils.simpleDate.helpers.now
import com.planto.utils.simpleDate.helpers.stripTimeDetails
import com.planto.utils.simpleDate.helpers.tomorrow
import com.planto.utils.simpleDate.isDateNone
import com.planto.utils.simpleDate.model.DateDisplayFormat
import com.planto.utils.simpleDate.setTime
import com.planto.utils.simpleDate.stripTimeDetails
import com.planto.utils.simpleDate.toDisplayString
import java.time.LocalDate

private enum class ScheduleMode {
	DATE,
	REPEAT
}

private val dateList = listOf(
	PlantoDate.NormalDate(SimpleDate()),
	PlantoDate.NormalDate(now.stripTimeDetails()),
	PlantoDate.NormalDate(tomorrow.stripTimeDetails()),
	PlantoDate.DateRange(SimpleDateRange.thisWeek),
	PlantoDate.DateRange(SimpleDateRange.thisMonth)
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddTaskBottomSheet(
	categories: List<CategoryUiModel>,
	selectedCategoryId: Int?,
	date: PlantoDate? = TaskRules.DefaultTaskDate,
	addCategoryClicked: () -> Unit,
	addTask: (TaskUiModel) -> Unit
) {
	var taskName by remember { mutableStateOf("") }
	var taskDescription by remember { mutableStateOf("") }
	var showDescription by remember { mutableStateOf(false) }

	var scheduleMode by remember { mutableStateOf(ScheduleMode.DATE) }
	var taskDate by remember { mutableStateOf(date) }
	var hasTime by remember { mutableStateOf(false) }
	var isCustomDate by remember { mutableStateOf(false) }

	var taskCategoryId by remember(selectedCategoryId) {
		mutableStateOf<Int?>(
			selectedCategoryId ?: CategoryUiModel.ALL_ID
		)
	}
	var taskRecurrence by remember { mutableStateOf<Recurrence?>(null) }
	var showRepeatBsh by remember { mutableStateOf(false) }

	var showDatePickerDialog by remember { mutableStateOf(false) }
	var showTimePickerDialog by remember { mutableStateOf(false) }
	var errorState by remember { mutableStateOf(false) }

	if (showRepeatBsh) {
		ModalBottomSheet(
			onDismissRequest = { showRepeatBsh = false },
			sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
		) {
			val anchorDate = LocalDate.now()
			TaskRepetitionBsh(
				initialRecurrence = taskRecurrence,
				anchorDate = anchorDate,
				anchorPlantoDate = if (taskDate is PlantoDate.DateRange) {
					PlantoDate.NormalDate(now.stripTimeDetails())
				} else {
					taskDate
				},
				onDismiss = { showRepeatBsh = false },
				onApply = { rec ->
					taskRecurrence = rec
					scheduleMode = if (rec != null) ScheduleMode.REPEAT else ScheduleMode.DATE
					showRepeatBsh = false
				}
			)
		}
	}

	if (showDatePickerDialog) DatePickerDialog(
		initialDate = if (isCustomDate && !taskDate.isDateNone()) taskDate!!.startDate else TaskRules.DefaultTaskDate.date,
		onChooseDate = {
			taskDate = PlantoDate.NormalDate(it)
			showDatePickerDialog = false
			isCustomDate = true
			hasTime = false
		}
	) {
		showDatePickerDialog = false
	}

	if (showTimePickerDialog) TimePickerDialog(
		initialTime = if (taskDate.hasTime()) taskDate!!.startDate else TaskRules.DefaultTaskTime.startDate,
		onChooseTime = {
			val baseDate = if (taskDate.isDateNone()) {
				PlantoDate.NormalDate(now.stripTimeDetails())
			} else {
				taskDate!!
			}
			taskDate = baseDate.setTime(it)
			hasTime = true
			showTimePickerDialog = false
		}
	) {
		showTimePickerDialog = false
	}

	val canPickTime = taskDate is PlantoDate.NormalDate && !taskDate.isDateNone()

	Column(
		modifier = Modifier
			.padding(horizontal = 16.dp)
			.verticalScroll(rememberScrollState())
	) {
		Row(
			modifier = Modifier.fillMaxWidth(),
			horizontalArrangement = Arrangement.SpaceBetween,
			verticalAlignment = Alignment.CenterVertically
		) {
			Text(stringResource(R.string.new_task), style = MaterialTheme.typography.titleLarge)
			TextButton(onClick = { showDescription = !showDescription }) {
				Icon(
					imageVector = Icons.AutoMirrored.Outlined.Notes,
					contentDescription = null,
					modifier = Modifier.size(16.dp)
				)
				Spacer(Modifier.width(4.dp))
				Text(
					text = stringResource(R.string.add_description),
					style = MaterialTheme.typography.labelLarge
				)
			}
		}

		Spacer(modifier = Modifier.height(6.dp))

		OutlinedTextField(
			value = taskName,
			onValueChange = {
				taskName = it
				errorState = taskName.isEmpty()
			},
			modifier = Modifier.fillMaxWidth(),
			singleLine = true,
			textStyle = MaterialTheme.typography.bodyLarge,
			label = { Text(stringResource(R.string.new_task_name)) },
			isError = errorState,
			supportingText = if (errorState) {
				{ Text(stringResource(R.string.this_field_is_necessary)) }
			} else null
		)

		AnimatedVisibility(visible = showDescription || taskDescription.isNotEmpty()) {
			OutlinedTextField(
				value = taskDescription,
				onValueChange = { taskDescription = it },
				modifier = Modifier
					.fillMaxWidth()
					.padding(top = 8.dp),
				maxLines = 3,
				textStyle = MaterialTheme.typography.bodyMedium,
				label = { Text(stringResource(R.string.task_description_label)) }
			)
		}

		Spacer(modifier = Modifier.height(14.dp))

		// Single mutually-exclusive Schedule selector: Due Date OR Repeat
		SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
			SegmentedButton(
				selected = scheduleMode == ScheduleMode.DATE,
				onClick = { scheduleMode = ScheduleMode.DATE },
				shape = SegmentedButtonDefaults.itemShape(index = 0, count = 2),
				icon = {
					SegmentedButtonDefaults.Icon(active = scheduleMode == ScheduleMode.DATE) {
						Icon(
							imageVector = Icons.Default.CalendarMonth,
							contentDescription = null,
							modifier = Modifier.size(16.dp)
						)
					}
				}
			) {
				Text(stringResource(R.string.date))
			}

			SegmentedButton(
				selected = scheduleMode == ScheduleMode.REPEAT,
				onClick = {
					scheduleMode = ScheduleMode.REPEAT
					if (taskRecurrence == null) {
						showRepeatBsh = true
					}
				},
				shape = SegmentedButtonDefaults.itemShape(index = 1, count = 2),
				icon = {
					SegmentedButtonDefaults.Icon(active = scheduleMode == ScheduleMode.REPEAT) {
						Icon(
							imageVector = Icons.Outlined.Repeat,
							contentDescription = null,
							modifier = Modifier.size(16.dp)
						)
					}
				}
			) {
				Text(stringResource(R.string.repeat))
			}
		}

		Spacer(modifier = Modifier.height(10.dp))

		AnimatedContent(
			targetState = scheduleMode,
			label = "schedule_mode_content"
		) { mode ->
			when (mode) {
				ScheduleMode.DATE -> {
					Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
						FlowRow(
							horizontalArrangement = Arrangement.spacedBy(6.dp),
							verticalArrangement = Arrangement.spacedBy(6.dp),
							itemVerticalAlignment = Alignment.CenterVertically
						) {
							dateList.forEach {
								val dateString = it.toDisplayString()
								val isSelected =
									(it.stripTimeDetails() == taskDate?.stripTimeDetails()) && !isCustomDate
								ScheduleChip(
									text = dateString,
									isSelected = isSelected
								) {
									taskDate = it
									isCustomDate = false
									if (it is PlantoDate.DateRange || it.isDateNone()) {
										hasTime = false
									}
								}
							}

							val customDateLabel = if (!isCustomDate) {
								stringResource(R.string.pick_another_date)
							} else {
								taskDate.toDisplayString(DateDisplayFormat.NORMAL_RELATIVE)
							}
							val customDateIcon = if (!isCustomDate) {
								Icons.Default.EditCalendar
							} else {
								Icons.Default.EventAvailable
							}

							ScheduleChip(
								text = customDateLabel,
								icon = customDateIcon,
								isSelected = isCustomDate
							) {
								showDatePickerDialog = true
							}
						}

						AnimatedVisibility(visible = canPickTime) {
							Row(
								verticalAlignment = Alignment.CenterVertically,
								horizontalArrangement = Arrangement.spacedBy(6.dp)
							) {
								val timeLabel = if (hasTime && !taskDate.isDateNone()) {
									taskDate.toDisplayString(
										format = DateDisplayFormat.NORMAL_RELATIVE,
										includeTime = true
									)
								} else {
									stringResource(R.string.add_time)
								}
								ScheduleChip(
									text = timeLabel,
									icon = Icons.Outlined.AccessTime,
									isSelected = hasTime
								) {
									showTimePickerDialog = true
								}
								if (hasTime) {
									IconButton(
										onClick = {
											taskDate = taskDate?.stripTimeDetails()
											hasTime = false
										},
										modifier = Modifier.size(28.dp)
									) {
										Icon(
											imageVector = Icons.Outlined.Close,
											contentDescription = stringResource(R.string.clear_time),
											tint = MaterialTheme.colorScheme.onSurfaceVariant,
											modifier = Modifier.size(16.dp)
										)
									}
								}
							}
						}
					}
				}

				ScheduleMode.REPEAT -> {
					Surface(
						onClick = { showRepeatBsh = true },
						shape = RoundedCornerShape(12.dp),
						color = if (taskRecurrence != null) {
							MaterialTheme.colorScheme.primaryContainer
						} else {
							MaterialTheme.colorScheme.surfaceContainerHigh
						},
						contentColor = if (taskRecurrence != null) {
							MaterialTheme.colorScheme.onPrimaryContainer
						} else {
							MaterialTheme.colorScheme.onSurfaceVariant
						},
						modifier = Modifier.fillMaxWidth()
					) {
						Row(
							modifier = Modifier.padding(horizontal = 12.dp, vertical = 12.dp),
							verticalAlignment = Alignment.CenterVertically,
							horizontalArrangement = Arrangement.SpaceBetween
						) {
							Row(
								verticalAlignment = Alignment.CenterVertically,
								horizontalArrangement = Arrangement.spacedBy(8.dp),
								modifier = Modifier.weight(1f)
							) {
								Icon(
									imageVector = Icons.Outlined.Repeat,
									contentDescription = null,
									modifier = Modifier.size(18.dp)
								)
								Text(
									text = if (taskRecurrence != null) {
										taskRecurrence.toSummaryString()
									} else {
										stringResource(R.string.repeat_set_rule)
									},
									style = MaterialTheme.typography.bodyMedium,
									maxLines = 1,
									overflow = TextOverflow.Ellipsis
								)
							}
							Icon(
								imageVector = Icons.Outlined.ChevronRight,
								contentDescription = null,
								modifier = Modifier.size(18.dp)
							)
						}
					}
				}
			}
		}

		Spacer(modifier = Modifier.height(14.dp))

		Text(
			text = stringResource(R.string.category),
			style = MaterialTheme.typography.labelLarge,
			color = MaterialTheme.colorScheme.onSurfaceVariant
		)
		Spacer(modifier = Modifier.height(6.dp))
		CategoryFilterRow(
			categories = categories,
			selectedCategoryId = taskCategoryId,
			onCategorySelected = { taskCategoryId = it },
			onAddCategoryClicked = addCategoryClicked
		)

		Spacer(modifier = Modifier.height(14.dp))

		Button(
			onClick = {
				val isRepeating = scheduleMode == ScheduleMode.REPEAT && taskRecurrence != null
				val resolvedDueDate = if (isRepeating) {
					PlantoDate.NormalDate(now.stripTimeDetails())
				} else {
					taskDate
				}
				val model = TaskUiModel(
					id = null,
					title = taskName,
					description = taskDescription,
					dueDate = resolvedDueDate,
					category = CategoryUiModel(taskCategoryId),
					createdDate = PlantoDate.NormalDate(now),
					recurrence = if (isRepeating) taskRecurrence else null
				)
				if (TaskRules.isTaskValidToAdd(model)) addTask(model)
				else errorState = true
			},
			modifier = Modifier.fillMaxWidth(),
			enabled = taskName.isNotEmpty()
		) {
			Text(stringResource(R.string.add_task), style = MaterialTheme.typography.bodyLarge)
		}
		Spacer(modifier = Modifier.height(12.dp))
	}
}

@Composable
private fun ScheduleChip(
	text: String,
	icon: ImageVector? = null,
	isSelected: Boolean,
	trailingIcon: ImageVector? = null,
	enabled: Boolean = true,
	onClick: () -> Unit
) {
	val containerColor = animateColorAsState(
		when {
			!enabled -> MaterialTheme.colorScheme.surfaceContainerLow
			isSelected -> MaterialTheme.colorScheme.primaryContainer
			else -> MaterialTheme.colorScheme.surfaceContainerHigh
		},
		label = "schedule_chip_container"
	)
	val contentColor = animateColorAsState(
		when {
			!enabled -> MaterialTheme.colorScheme.onSurface.copy(alpha = 0.38f)
			isSelected -> MaterialTheme.colorScheme.onPrimaryContainer
			else -> MaterialTheme.colorScheme.onSurfaceVariant
		},
		label = "schedule_chip_content"
	)

	Surface(
		onClick = onClick,
		enabled = enabled,
		shape = RoundedCornerShape(12.dp),
		color = containerColor.value,
		contentColor = contentColor.value
	) {
		Row(
			verticalAlignment = Alignment.CenterVertically,
			modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp)
		) {
			if (icon.isNotNull()) {
				Icon(
					imageVector = icon!!,
					contentDescription = null,
					modifier = Modifier
						.padding(end = 5.dp)
						.size(16.dp)
				)
			}

			Text(
				text = text,
				style = MaterialTheme.typography.bodyMedium,
				maxLines = 1,
				overflow = TextOverflow.Ellipsis
			)

			if (trailingIcon.isNotNull()) {
				Icon(
					imageVector = trailingIcon!!,
					contentDescription = null,
					modifier = Modifier
						.padding(start = 2.dp)
						.size(16.dp)
				)
			}
		}
	}
}

@Preview(showBackground = true)
@Composable
private fun AddTaskBottomSheetPreview() {
	PlantoTheme {
		AddTaskBottomSheet(
			AllTasksSampleData.initialState().categories,
			1,
			PlantoDate.NormalDate(now),
			{},
			{}
		)
	}
}
