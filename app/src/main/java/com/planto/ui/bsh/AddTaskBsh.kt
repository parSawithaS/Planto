package com.planto.ui.bsh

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
import androidx.compose.material.icons.filled.AccessTime
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.EditCalendar
import androidx.compose.material.icons.filled.EventAvailable
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.planto.R
import com.planto.domain.rules.TaskRules
import com.planto.sample.AllTasksSampleData
import com.planto.ui.dialog.DatePickerDialog
import com.planto.ui.dialog.TimePickerDialog
import com.planto.ui.model.CategoryUiModel
import com.planto.ui.model.task.TaskUiModel
import com.planto.ui.screens.allTasks.filter.CategoryFilterRow
import com.planto.ui.theme.PlantoTheme
import com.planto.utils.isNotNull
import com.planto.utils.isNull
import com.planto.utils.simpleDate.PlantoDate
import com.planto.utils.simpleDate.SimpleDate
import com.planto.utils.simpleDate.SimpleDateRange
import com.planto.utils.simpleDate.helpers.now
import com.planto.utils.simpleDate.helpers.stripTimeDetails
import com.planto.utils.simpleDate.helpers.tomorrow
import com.planto.utils.simpleDate.isDateNone
import com.planto.utils.simpleDate.setTime
import com.planto.utils.simpleDate.stripTimeDetails
import com.planto.utils.simpleDate.toDisplayString
import kotlinx.coroutines.delay
import kotlin.time.Duration.Companion.milliseconds

private val dateList = listOf(
	PlantoDate.NormalDate(SimpleDate()),
	PlantoDate.NormalDate(now.stripTimeDetails()),
	PlantoDate.NormalDate(tomorrow.stripTimeDetails()),
	PlantoDate.DateRange(SimpleDateRange.thisWeek),
	PlantoDate.DateRange(SimpleDateRange.thisMonth)
)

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
	var taskDate by remember { mutableStateOf(date) }
	var isCustomDate by remember { mutableStateOf(false) }
	var taskCategoryId by remember(selectedCategoryId) {
		mutableStateOf<Int?>(
			selectedCategoryId ?: CategoryUiModel.ALL_ID
		)
	}
	var showDatePickerDialog by remember { mutableStateOf(false) }
	var showTimePickerDialog by remember { mutableStateOf(false) }
	var errorState by remember { mutableStateOf(false) }

	if (showDatePickerDialog) DatePickerDialog(
		initialDate = if (isCustomDate && !taskDate.isDateNone()) taskDate!!.startDate else TaskRules.DefaultTaskDate.date,
		onChooseDate = {
			taskDate = PlantoDate.NormalDate(it)
			showDatePickerDialog = false
			isCustomDate = true
		}) {
		showDatePickerDialog = false
	}

	if (showTimePickerDialog) TimePickerDialog(
		initialTime = TaskRules.DefaultTaskDate.date, onChooseTime = {
			taskDate = taskDate?.setTime(it) ?: PlantoDate.NormalDate(it); showTimePickerDialog =
			false
		}) {
		showTimePickerDialog = false
	}

	Column(
		modifier = Modifier
			.padding(start = 16.dp, end = 16.dp)
			.verticalScroll(
				rememberScrollState()
			)
	) {
		Text(stringResource(R.string.new_task), style = MaterialTheme.typography.titleLarge)

		Spacer(modifier = Modifier.height(16.dp))

		OutlinedTextField(
			value = taskName,
			onValueChange = {
				taskName = it
				errorState = taskName.isEmpty()
			},
			modifier = Modifier.fillMaxWidth(),
			textStyle = MaterialTheme.typography.bodyLarge,
			label = { Text(stringResource(R.string.new_task_name)) },
			isError = errorState,
			supportingText = {
				if (errorState) Text(stringResource(R.string.this_field_is_necessary))
			})

		OutlinedTextField(
			value = taskDescription,
			onValueChange = { taskDescription = it },
			modifier = Modifier.fillMaxWidth(),
			textStyle = MaterialTheme.typography.bodyLarge,
			label = { Text(stringResource(R.string.task_description_label)) })

		Spacer(modifier = Modifier.height(20.dp))

		Row(verticalAlignment = Alignment.CenterVertically) {
			Icon(Icons.Default.CalendarMonth, null)
			Spacer(Modifier.width(2.dp))
			Text(stringResource(R.string.date))
			Spacer(Modifier.width(7.dp))
		}

		Spacer(modifier = Modifier.height(8.dp))

		FlowRow(
			horizontalArrangement = Arrangement.spacedBy(6.dp),
			itemVerticalAlignment = Alignment.CenterVertically
		) {
			dateList.forEach {
				val dateString = it.toDisplayString()
				val isSelected =
					(it.stripTimeDetails() == taskDate?.stripTimeDetails()) && !isCustomDate
				DateTimeCard(text = dateString, isSelected = isSelected) {
					taskDate = it
					isCustomDate = false
				}
			}

			val customDateLabel = if (!isCustomDate) stringResource(R.string.pick_another_date)
			else taskDate.toDisplayString()
			val customDateIcon =
				if (!isCustomDate) Icons.Default.EditCalendar else Icons.Default.EventAvailable


			// Default value is null to prevent animating on the first composition
			var visibility by remember { mutableStateOf<Boolean?>(null) }

			LaunchedEffect(isCustomDate) {
				if (visibility.isNull()) {
					visibility = true
					return@LaunchedEffect
				}
				visibility = false
				delay(200.milliseconds)
				visibility = true
			}

			AnimatedVisibility(visibility ?: true) {
				DateTimeCard(customDateLabel, customDateIcon, isCustomDate) {
					showDatePickerDialog = true
				}
			}

		}


		Spacer(modifier = Modifier.height(16.dp))


		Row(verticalAlignment = Alignment.CenterVertically) {
			Icon(Icons.Default.AccessTime, null)
			Spacer(Modifier.width(2.dp))
			Text(stringResource(R.string.time))
		}
		Spacer(modifier = Modifier.height(8.dp))


		Spacer(modifier = Modifier.height(20.dp))


		Text(stringResource(R.string.category))
		Spacer(modifier = Modifier.height(8.dp))
		CategoryFilterRow(
			categories = categories,
			selectedCategoryId = taskCategoryId,
			onCategorySelected = { taskCategoryId = it },
			onAddCategoryClicked = addCategoryClicked
		)

		Spacer(modifier = Modifier.height(16.dp))

		Button(
			onClick = {
				val model = TaskUiModel(
					id = null,
					title = taskName,
					description = taskDescription,
					dueDate = taskDate,
					categoryId = taskCategoryId,
					createdDate = PlantoDate.NormalDate(now)
				)
				if (TaskRules.isTaskValidToAdd(model)) addTask(model)
				else errorState = true
			}, modifier = Modifier.fillMaxWidth(), enabled = taskName.isNotEmpty()
		) {
			Text(stringResource(R.string.add_task), style = MaterialTheme.typography.bodyLarge)
		}
		Spacer(modifier = Modifier.height(16.dp)) // avoid content hugging nav bar/gesture area
	}
}

@Composable
private fun DateTimeCard(
	text: String, icon: ImageVector? = null, isSelected: Boolean, onClick: () -> Unit
) {

	val containerColor = animateColorAsState(
		if (isSelected) MaterialTheme.colorScheme.primaryContainer
		else MaterialTheme.colorScheme.surfaceContainerHigh
	)
	val contentColor = animateColorAsState(
		if (isSelected) MaterialTheme.colorScheme.onPrimaryContainer
		else MaterialTheme.colorScheme.onSurfaceVariant
	)

	Surface(
		onClick = onClick,
		shape = RoundedCornerShape(12.dp),
		color = containerColor.value,
		contentColor = contentColor.value
	) {
		Row(
			verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(8.dp)
		) {
			if (icon.isNotNull()) {
				Icon(
					icon!!, null, Modifier
						.padding(end = 5.dp)
						.size(18.dp)
				)
			}

			Text(
				text = text, style = MaterialTheme.typography.bodyMedium
			)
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
			{})
	}
}
