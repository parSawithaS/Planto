package com.planto.ui.bsh

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material.icons.outlined.CalendarMonth
import androidx.compose.material.icons.outlined.EventRepeat
import androidx.compose.material.icons.outlined.Repeat
import androidx.compose.material.icons.outlined.Schedule
import androidx.compose.material3.Button
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.InputChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.planto.R
import com.planto.data.mapper.RecurrenceMapper
import com.planto.domain.recurrence.CalendarSystem
import com.planto.domain.recurrence.Daily
import com.planto.domain.recurrence.MissedPolicy
import com.planto.domain.recurrence.Monthly
import com.planto.domain.recurrence.Recurrence
import com.planto.domain.recurrence.RepetitionRule
import com.planto.domain.recurrence.SelectedDates
import com.planto.domain.recurrence.Weekly
import com.planto.domain.recurrence.Yearly
import com.planto.ui.dialog.DatePickerDialog
import com.planto.ui.model.task.OrderedWeekDays
import com.planto.ui.model.task.toLocalizedLabel
import com.planto.ui.model.task.toSummaryString
import com.planto.ui.theme.PlantoTheme
import com.planto.utils.simpleDate.PlantoDate
import com.planto.utils.simpleDate.SimpleDate
import com.planto.utils.simpleDate.model.DateDisplayFormat
import com.planto.utils.simpleDate.toDisplayString
import java.time.DayOfWeek
import java.time.LocalDate

private enum class RepeatPreset {
	NONE, DAILY, WEEKLY, MONTHLY, YEARLY, CUSTOM, DATES
}

private enum class CustomUnit {
	DAILY, WEEKLY, MONTHLY, YEARLY
}

@Composable
fun TaskRepetitionBsh(
	initialRecurrence: Recurrence?,
	anchorDate: LocalDate,
	anchorPlantoDate: PlantoDate? = null,
	onDismiss: (() -> Unit)? = null,
	onApply: (Recurrence?) -> Unit
) {
	val displayAnchorDate = remember(anchorDate, anchorPlantoDate) {
		anchorPlantoDate ?: PlantoDate.NormalDate(
			SimpleDate(
				day = anchorDate.dayOfMonth,
				month = anchorDate.monthValue,
				year = anchorDate.year,
				hour = -1,
				min = -1
			)
		)
	}
	val calendarSystem = remember(anchorPlantoDate) {
		anchorPlantoDate?.let { RecurrenceMapper.calendarSystemFromPlantoDate(it) }
			?: CalendarSystem.GREGORIAN
	}

	var selectedPreset by remember {
		mutableStateOf(
			when (val r = initialRecurrence?.rule) {
				null -> RepeatPreset.NONE
				is Daily -> if (r.interval == 1) RepeatPreset.DAILY else RepeatPreset.CUSTOM
				is Weekly -> if (r.interval == 1) RepeatPreset.WEEKLY else RepeatPreset.CUSTOM
				is Monthly -> if (r.interval == 1) RepeatPreset.MONTHLY else RepeatPreset.CUSTOM
				is Yearly -> if (r.interval == 1) RepeatPreset.YEARLY else RepeatPreset.CUSTOM
				is SelectedDates -> RepeatPreset.DATES
			}
		)
	}

	var customUnit by remember {
		mutableStateOf(
			when (initialRecurrence?.rule) {
				is Weekly -> CustomUnit.WEEKLY
				is Monthly -> CustomUnit.MONTHLY
				is Yearly -> CustomUnit.YEARLY
				else -> CustomUnit.DAILY
			}
		)
	}

	var keepAsOverdue by remember {
		mutableStateOf(initialRecurrence?.missedPolicy == MissedPolicy.KEEP_LATEST)
	}

	var interval by remember {
		mutableIntStateOf(
			when (val r = initialRecurrence?.rule) {
				is Daily -> r.interval
				is Weekly -> r.interval
				is Monthly -> r.interval
				is Yearly -> r.interval
				else -> 2
			}.coerceAtLeast(1)
		)
	}

	var selectedDays by remember {
		mutableStateOf(
			(initialRecurrence?.rule as? Weekly)?.days ?: setOf(anchorDate.dayOfWeek)
		)
	}

	var selectedDatesSet by remember {
		mutableStateOf(
			(initialRecurrence?.rule as? SelectedDates)?.dates ?: emptySet()
		)
	}

	var showDatePicker by remember { mutableStateOf(false) }

	if (showDatePicker) {
		DatePickerDialog(
			onChooseDate = { simpleDate ->
				val localDate =
					RecurrenceMapper.plantoDateToLocalDate(PlantoDate.NormalDate(simpleDate))
				selectedDatesSet = selectedDatesSet + localDate
				showDatePicker = false
			},
			onDismiss = { showDatePicker = false }
		)
	}

	val rule: RepetitionRule? = when (selectedPreset) {
		RepeatPreset.NONE -> null
		RepeatPreset.DAILY -> Daily(1)
		RepeatPreset.WEEKLY -> if (selectedDays.isNotEmpty()) Weekly(1, selectedDays) else null
		RepeatPreset.MONTHLY -> Monthly(1)
		RepeatPreset.YEARLY -> Yearly(1)
		RepeatPreset.CUSTOM -> {
			val validInterval = interval.coerceAtLeast(1)
			when (customUnit) {
				CustomUnit.DAILY -> Daily(validInterval)
				CustomUnit.WEEKLY -> if (selectedDays.isNotEmpty()) {
					Weekly(validInterval, selectedDays)
				} else null

				CustomUnit.MONTHLY -> Monthly(validInterval)
				CustomUnit.YEARLY -> Yearly(validInterval)
			}
		}

		RepeatPreset.DATES -> if (selectedDatesSet.isNotEmpty()) {
			SelectedDates(selectedDatesSet)
		} else null
	}

	val recurrence = rule?.let {
		Recurrence(
			rule = it,
			missedPolicy = if (keepAsOverdue) MissedPolicy.KEEP_LATEST else MissedPolicy.SKIP
		)
	}

	val nextDates = remember(rule, anchorDate, calendarSystem) {
		if (rule == null) emptyList()
		else {
			val list = mutableListOf<LocalDate>()
			var curr = anchorDate.minusDays(1)
			repeat(3) {
				val next = rule.nextAfter(curr, anchorDate, calendarSystem)
				if (next != null) {
					list.add(next)
					curr = next
				}
			}
			list
		}
	}

	val isInputValid = selectedPreset == RepeatPreset.NONE || rule != null
	val showWeekDaysPicker = selectedPreset == RepeatPreset.WEEKLY ||
		(selectedPreset == RepeatPreset.CUSTOM && customUnit == CustomUnit.WEEKLY)

	Column(
		modifier = Modifier
			.fillMaxWidth()
			.animateContentSize()
			.verticalScroll(rememberScrollState())
			.padding(horizontal = 20.dp)
			.padding(top = 4.dp, bottom = 24.dp),
		verticalArrangement = Arrangement.spacedBy(16.dp)
	) {
		SheetHeader(
			summaryText = recurrence.toSummaryString(),
			isRepeating = recurrence != null
		)

		PresetChipSelector(
			selectedPreset = selectedPreset,
			onPresetSelected = { selectedPreset = it }
		)

		AnimatedVisibility(
			visible = selectedPreset == RepeatPreset.CUSTOM,
			enter = fadeIn() + expandVertically(),
			exit = fadeOut() + shrinkVertically()
		) {
			CustomIntervalSection(
				interval = interval,
				selectedUnit = customUnit,
				onDecrease = { if (interval > 1) interval-- },
				onIncrease = { interval++ },
				onUnitSelected = { customUnit = it }
			)
		}

		AnimatedVisibility(
			visible = showWeekDaysPicker,
			enter = fadeIn() + expandVertically(),
			exit = fadeOut() + shrinkVertically()
		) {
			WeekDayPickerSection(
				selectedDays = selectedDays,
				onToggleDay = { day ->
					selectedDays = if (day in selectedDays) {
						selectedDays - day
					} else {
						selectedDays + day
					}
				}
			)
		}

		AnimatedVisibility(
			visible = selectedPreset == RepeatPreset.DATES,
			enter = fadeIn() + expandVertically(),
			exit = fadeOut() + shrinkVertically()
		) {
			SpecificDatesSection(
				selectedDates = selectedDatesSet,
				displayAnchorDate = displayAnchorDate,
				onAddDateClick = { showDatePicker = true },
				onRemoveDate = { date -> selectedDatesSet = selectedDatesSet - date }
			)
		}

		AnimatedVisibility(
			visible = selectedPreset != RepeatPreset.NONE,
			enter = fadeIn() + expandVertically(),
			exit = fadeOut() + shrinkVertically()
		) {
			Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
				MissedPolicyCard(
					checked = keepAsOverdue,
					onCheckedChange = { keepAsOverdue = it }
				)

				if (nextDates.isNotEmpty()) {
					NextOccurrencesPreviewCard(
						dates = nextDates,
						displayAnchorDate = displayAnchorDate
					)
				}
			}
		}

		Spacer(modifier = Modifier.height(4.dp))

		Row(
			modifier = Modifier.fillMaxWidth(),
			horizontalArrangement = Arrangement.spacedBy(12.dp),
			verticalAlignment = Alignment.CenterVertically
		) {
			if (onDismiss != null) {
				TextButton(
					onClick = onDismiss,
					modifier = Modifier.weight(1f)
				) {
					Text(stringResource(R.string.cancel))
				}
			}

			val primaryLabel = if (selectedPreset == RepeatPreset.NONE && initialRecurrence != null) {
				stringResource(R.string.repeat_clear)
			} else {
				stringResource(R.string.repeat_apply)
			}

			Button(
				onClick = { if (isInputValid) onApply(recurrence) },
				modifier = Modifier.weight(if (onDismiss != null) 2f else 1f),
				enabled = isInputValid,
				shape = RoundedCornerShape(14.dp)
			) {
				Icon(
					imageVector = Icons.Default.Check,
					contentDescription = null,
					modifier = Modifier.size(18.dp)
				)
				Spacer(modifier = Modifier.width(8.dp))
				Text(primaryLabel, style = MaterialTheme.typography.labelLarge)
			}
		}
	}
}

@Composable
private fun SheetHeader(
	summaryText: String,
	isRepeating: Boolean
) {
	Row(
		modifier = Modifier.fillMaxWidth(),
		verticalAlignment = Alignment.CenterVertically,
		horizontalArrangement = Arrangement.spacedBy(12.dp)
	) {
		Box(
			modifier = Modifier
				.size(44.dp)
				.clip(RoundedCornerShape(14.dp))
				.background(
					if (isRepeating) MaterialTheme.colorScheme.primaryContainer
					else MaterialTheme.colorScheme.surfaceContainerHigh
				),
			contentAlignment = Alignment.Center
		) {
			Icon(
				imageVector = if (isRepeating) Icons.Outlined.EventRepeat else Icons.Outlined.Repeat,
				contentDescription = null,
				tint = if (isRepeating) MaterialTheme.colorScheme.onPrimaryContainer
				else MaterialTheme.colorScheme.onSurfaceVariant,
				modifier = Modifier.size(22.dp)
			)
		}

		Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
			Text(
				text = stringResource(R.string.repeat),
				style = MaterialTheme.typography.titleLarge,
				fontWeight = FontWeight.SemiBold
			)
			Text(
				text = summaryText,
				style = MaterialTheme.typography.bodyMedium,
				color = if (isRepeating) MaterialTheme.colorScheme.primary
				else MaterialTheme.colorScheme.onSurfaceVariant,
				maxLines = 1,
				overflow = TextOverflow.Ellipsis
			)
		}
	}
}

@Composable
private fun PresetChipSelector(
	selectedPreset: RepeatPreset,
	onPresetSelected: (RepeatPreset) -> Unit
) {
	val presets = listOf(
		RepeatPreset.NONE to stringResource(R.string.repeat_preset_none),
		RepeatPreset.DAILY to stringResource(R.string.repeat_preset_daily),
		RepeatPreset.WEEKLY to stringResource(R.string.repeat_preset_weekly),
		RepeatPreset.CUSTOM to stringResource(R.string.custom),
		RepeatPreset.DATES to stringResource(R.string.repeat_preset_dates)
	)

	FlowRow(
		modifier = Modifier.fillMaxWidth(),
		horizontalArrangement = Arrangement.spacedBy(8.dp),
		verticalArrangement = Arrangement.spacedBy(4.dp)
	) {
		presets.forEach { (preset, label) ->
			val selected = selectedPreset == preset
			FilterChip(
				selected = selected,
				onClick = { onPresetSelected(preset) },
				label = { Text(label) },
				leadingIcon = if (selected) {
					{
						Icon(
							imageVector = Icons.Default.Check,
							contentDescription = null,
							modifier = Modifier.size(FilterChipDefaults.IconSize)
						)
					}
				} else null,
				shape = RoundedCornerShape(12.dp)
			)
		}
	}
}

@Composable
private fun CustomIntervalSection(
	interval: Int,
	selectedUnit: CustomUnit,
	onDecrease: () -> Unit,
	onIncrease: () -> Unit,
	onUnitSelected: (CustomUnit) -> Unit
) {
	Surface(
		shape = RoundedCornerShape(16.dp),
		color = MaterialTheme.colorScheme.surfaceContainerLow,
		modifier = Modifier.fillMaxWidth()
	) {
		Column(
			modifier = Modifier.padding(14.dp),
			verticalArrangement = Arrangement.spacedBy(12.dp)
		) {
			Row(
				modifier = Modifier.fillMaxWidth(),
				verticalAlignment = Alignment.CenterVertically,
				horizontalArrangement = Arrangement.SpaceBetween
			) {
				Text(
					text = stringResource(R.string.interval),
					style = MaterialTheme.typography.titleSmall,
					fontWeight = FontWeight.Medium
				)

				Surface(
					shape = RoundedCornerShape(12.dp),
					color = MaterialTheme.colorScheme.surfaceContainerHigh
				) {
					Row(
						verticalAlignment = Alignment.CenterVertically,
						horizontalArrangement = Arrangement.spacedBy(4.dp),
						modifier = Modifier.padding(horizontal = 4.dp, vertical = 2.dp)
					) {
						IconButton(
							onClick = onDecrease,
							enabled = interval > 1,
							modifier = Modifier.size(36.dp)
						) {
							Icon(
								imageVector = Icons.Default.Remove,
								contentDescription = stringResource(R.string.repeat_interval_decrease),
								modifier = Modifier.size(18.dp)
							)
						}
						Text(
							text = "$interval",
							style = MaterialTheme.typography.titleMedium,
							fontWeight = FontWeight.SemiBold,
							textAlign = TextAlign.Center,
							modifier = Modifier.width(32.dp)
						)
						IconButton(
							onClick = onIncrease,
							modifier = Modifier.size(36.dp)
						) {
							Icon(
								imageVector = Icons.Default.Add,
								contentDescription = stringResource(R.string.repeat_interval_increase),
								modifier = Modifier.size(18.dp)
							)
						}
					}
				}
			}

			FlowRow(
				horizontalArrangement = Arrangement.spacedBy(8.dp),
				verticalArrangement = Arrangement.spacedBy(4.dp)
			) {
				CustomUnit.entries.forEach { unit ->
					val label = when (unit) {
						CustomUnit.DAILY -> stringResource(R.string.unit_days)
						CustomUnit.WEEKLY -> stringResource(R.string.unit_weeks)
						CustomUnit.MONTHLY -> stringResource(R.string.unit_months)
						CustomUnit.YEARLY -> stringResource(R.string.unit_years)
					}
					FilterChip(
						selected = selectedUnit == unit,
						onClick = { onUnitSelected(unit) },
						label = { Text(label) },
						shape = RoundedCornerShape(10.dp)
					)
				}
			}
		}
	}
}

@Composable
private fun WeekDayPickerSection(
	selectedDays: Set<DayOfWeek>,
	onToggleDay: (DayOfWeek) -> Unit
) {
	Surface(
		shape = RoundedCornerShape(16.dp),
		color = MaterialTheme.colorScheme.surfaceContainerLow,
		modifier = Modifier.fillMaxWidth()
	) {
		Column(
			modifier = Modifier.padding(14.dp),
			verticalArrangement = Arrangement.spacedBy(10.dp)
		) {
			Text(
				text = stringResource(R.string.repeat_on_days),
				style = MaterialTheme.typography.titleSmall,
				fontWeight = FontWeight.Medium
			)

			Row(
				modifier = Modifier.fillMaxWidth(),
				horizontalArrangement = Arrangement.spacedBy(6.dp)
			) {
				OrderedWeekDays.forEach { day ->
					val isSelected = day in selectedDays
					val label = day.toLocalizedLabel()
					val bgColor by animateColorAsState(
						if (isSelected) MaterialTheme.colorScheme.primary
						else MaterialTheme.colorScheme.surfaceContainerHigh,
						label = "dayBg"
					)
					val contentColor by animateColorAsState(
						if (isSelected) MaterialTheme.colorScheme.onPrimary
						else MaterialTheme.colorScheme.onSurfaceVariant,
						label = "dayContent"
					)

					Surface(
						onClick = { onToggleDay(day) },
						modifier = Modifier
							.weight(1f)
							.height(40.dp),
						shape = CircleShape,
						color = bgColor,
						contentColor = contentColor
					) {
						Box(contentAlignment = Alignment.Center) {
							Text(
								text = label.take(2),
								style = MaterialTheme.typography.labelMedium,
								fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
								maxLines = 1
							)
						}
					}
				}
			}

			if (selectedDays.isEmpty()) {
				Text(
					text = stringResource(R.string.repeat_select_at_least_one_day),
					style = MaterialTheme.typography.bodySmall,
					color = MaterialTheme.colorScheme.error
				)
			}
		}
	}
}

@Composable
private fun SpecificDatesSection(
	selectedDates: Set<LocalDate>,
	displayAnchorDate: PlantoDate,
	onAddDateClick: () -> Unit,
	onRemoveDate: (LocalDate) -> Unit
) {
	Surface(
		shape = RoundedCornerShape(16.dp),
		color = MaterialTheme.colorScheme.surfaceContainerLow,
		modifier = Modifier.fillMaxWidth()
	) {
		Column(
			modifier = Modifier.padding(14.dp),
			verticalArrangement = Arrangement.spacedBy(10.dp)
		) {
			OutlinedButton(
				onClick = onAddDateClick,
				modifier = Modifier.fillMaxWidth(),
				shape = RoundedCornerShape(12.dp)
			) {
				Icon(
					imageVector = Icons.Default.Add,
					contentDescription = null,
					modifier = Modifier.size(18.dp)
				)
				Spacer(modifier = Modifier.width(6.dp))
				Text(stringResource(R.string.repeat_add_date))
			}

			if (selectedDates.isEmpty()) {
				Text(
					text = stringResource(R.string.repeat_select_at_least_one_date),
					style = MaterialTheme.typography.bodySmall,
					color = MaterialTheme.colorScheme.error
				)
			} else {
				FlowRow(
					horizontalArrangement = Arrangement.spacedBy(8.dp),
					verticalArrangement = Arrangement.spacedBy(4.dp)
				) {
					selectedDates.sorted().forEach { date ->
						val formatted = RecurrenceMapper
							.epochDayToPlantoDate(date.toEpochDay(), displayAnchorDate)
							.toDisplayString(DateDisplayFormat.NORMAL)
						InputChip(
							selected = false,
							onClick = { onRemoveDate(date) },
							label = { Text(formatted) },
							trailingIcon = {
								Icon(
									imageVector = Icons.Default.Close,
									contentDescription = stringResource(R.string.repeat_remove_date),
									modifier = Modifier.size(16.dp)
								)
							},
							shape = RoundedCornerShape(10.dp)
						)
					}
				}
			}
		}
	}
}

@Composable
private fun MissedPolicyCard(
	checked: Boolean,
	onCheckedChange: (Boolean) -> Unit
) {
	Surface(
		shape = RoundedCornerShape(16.dp),
		color = MaterialTheme.colorScheme.surfaceContainerLow,
		border = BorderStroke(
			1.dp,
			if (checked) MaterialTheme.colorScheme.primary.copy(alpha = 0.35f)
			else MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f)
		),
		modifier = Modifier
			.fillMaxWidth()
			.clip(RoundedCornerShape(16.dp))
			.clickable { onCheckedChange(!checked) }
	) {
		Row(
			modifier = Modifier
				.fillMaxWidth()
				.padding(horizontal = 14.dp, vertical = 12.dp),
			verticalAlignment = Alignment.CenterVertically,
			horizontalArrangement = Arrangement.spacedBy(12.dp)
		) {
			Icon(
				imageVector = Icons.Outlined.Schedule,
				contentDescription = null,
				tint = if (checked) MaterialTheme.colorScheme.primary
				else MaterialTheme.colorScheme.onSurfaceVariant,
				modifier = Modifier.size(20.dp)
			)

			Column(
				modifier = Modifier.weight(1f),
				verticalArrangement = Arrangement.spacedBy(2.dp)
			) {
				Text(
					text = stringResource(R.string.keep_as_overdue_if_missed),
					style = MaterialTheme.typography.bodyMedium,
					fontWeight = FontWeight.Medium
				)
				Text(
					text = stringResource(
						if (checked) R.string.keep_as_overdue_on_desc
						else R.string.keep_as_overdue_off_desc
					),
					style = MaterialTheme.typography.bodySmall,
					color = MaterialTheme.colorScheme.onSurfaceVariant
				)
			}

			Switch(
				checked = checked,
				onCheckedChange = onCheckedChange
			)
		}
	}
}

@Composable
private fun NextOccurrencesPreviewCard(
	dates: List<LocalDate>,
	displayAnchorDate: PlantoDate
) {
	Surface(
		shape = RoundedCornerShape(16.dp),
		color = MaterialTheme.colorScheme.surfaceContainerLow,
		modifier = Modifier.fillMaxWidth()
	) {
		Column(
			modifier = Modifier.padding(14.dp),
			verticalArrangement = Arrangement.spacedBy(8.dp)
		) {
			Row(
				verticalAlignment = Alignment.CenterVertically,
				horizontalArrangement = Arrangement.spacedBy(6.dp)
			) {
				Icon(
					imageVector = Icons.Outlined.CalendarMonth,
					contentDescription = null,
					tint = MaterialTheme.colorScheme.primary,
					modifier = Modifier.size(16.dp)
				)
				Text(
					text = stringResource(R.string.next_occurrences),
					style = MaterialTheme.typography.titleSmall,
					fontWeight = FontWeight.Medium,
					color = MaterialTheme.colorScheme.onSurface
				)
			}

			FlowRow(
				horizontalArrangement = Arrangement.spacedBy(8.dp),
				verticalArrangement = Arrangement.spacedBy(6.dp)
			) {
				dates.forEach { date ->
					val formatted = RecurrenceMapper
						.epochDayToPlantoDate(date.toEpochDay(), displayAnchorDate)
						.toDisplayString(DateDisplayFormat.NORMAL_RELATIVE)
					Surface(
						shape = RoundedCornerShape(10.dp),
						color = MaterialTheme.colorScheme.secondaryContainer,
						contentColor = MaterialTheme.colorScheme.onSecondaryContainer
					) {
						Text(
							text = formatted,
							style = MaterialTheme.typography.labelMedium,
							modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
						)
					}
				}
			}
		}
	}
}

@Preview(showBackground = true)
@Composable
private fun TaskRepetitionBshPreview() {
	PlantoTheme {
		TaskRepetitionBsh(
			initialRecurrence = Recurrence(
				rule = Weekly(1, setOf(DayOfWeek.MONDAY, DayOfWeek.WEDNESDAY)),
				missedPolicy = MissedPolicy.SKIP
			),
			anchorDate = LocalDate.now(),
			onDismiss = {},
			onApply = {}
		)
	}
}
