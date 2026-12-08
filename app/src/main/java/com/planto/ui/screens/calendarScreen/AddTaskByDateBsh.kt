package com.planto.ui.screens.calendarScreen

import androidx.compose.foundation.clickable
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
import androidx.compose.material.icons.filled.AccessTime
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.outlined.Cancel
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.planto.R
import com.planto.data.localDB.entity.TaskEntity
import com.planto.domain.rules.TaskRules
import com.planto.ui.components.DatePickerDialog
import com.planto.ui.components.TimePickerDialog
import com.planto.ui.model.CategoryUiModel
import com.planto.ui.components.CategoryFilterRow
import com.planto.ui.theme.PlantoTheme
import com.planto.utils.date.SimpleDate
import com.planto.utils.isNotNull

@Composable
fun AddTaskByDateBottomSheet(
    state: CalendarUiState,
    onEvent: (CalendarUiEvent) -> Unit
) {
    var taskName by remember { mutableStateOf("") }
    var taskDescription by remember { mutableStateOf("") }
    var taskDate by remember(state.selectedDate) { mutableStateOf<SimpleDate?>(state.selectedDate) }
    var taskCategoryId by remember(state.categories) { mutableIntStateOf(state.selectedCategoryId) }
    var showDatePickerDialog by remember { mutableStateOf(false) }
    var showTimePickerDialog by remember { mutableStateOf(false) }
    var errorState by remember { mutableStateOf(false) }

    if (showDatePickerDialog) DatePickerDialog(
        taskDate ?: TaskRules.DefaultTaskDate,
        onChooseDate = { taskDate = it; showDatePickerDialog = false }) {
        showDatePickerDialog = false
    }

    if (showTimePickerDialog) TimePickerDialog(
        taskDate.takeIf { it?.hasTime() ?: false } ?: TaskRules.DefaultTaskTime,
        onChooseTime = { taskDate = taskDate?.setTime(it); showTimePickerDialog = false }) {
        showTimePickerDialog = false
    }

    Column(modifier = Modifier.padding(start = 16.dp, end = 16.dp)) {
        Text(stringResource(R.string.new_task), style = MaterialTheme.typography.titleLarge)

        Spacer(modifier = Modifier.height(16.dp))

        OutlinedTextField(
            value = taskName,
            onValueChange = {
                taskName = it
                errorState = taskName.isEmpty()
            },
            modifier = Modifier.fillMaxWidth(),
            textStyle = MaterialTheme.typography.bodyMedium,
            label = { Text(stringResource(R.string.new_task_name)) },
            isError = errorState,
            supportingText ={
                if (errorState)
                    Text("*This field is necessary")
            }
        )

        OutlinedTextField(
            value = taskDescription,
            onValueChange = { taskDescription = it },
            modifier = Modifier.fillMaxWidth(),
            textStyle = MaterialTheme.typography.bodyMedium,
            label = { Text(stringResource(R.string.task_description_label)) })

        Spacer(modifier = Modifier.height(20.dp))

        Text(stringResource(R.string.date_time))
        Spacer(modifier = Modifier.height(8.dp))

        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            if (!(taskDate?.isDateNone() ?: false)) {
                Card(
                    shape = RoundedCornerShape(14.dp), modifier = Modifier.clickable {
                        showDatePickerDialog = true
                    }) {
                    Row(
                        modifier = Modifier.padding(6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Spacer(Modifier)

                        Icon(
                            Icons.Default.CalendarMonth,
                            null,
                            tint = if (!(taskDate?.isDateNone()
                                    ?: true)
                            ) MaterialTheme.colorScheme.primary
                            else MaterialTheme.colorScheme.onSurfaceVariant
                        )

                        Text(
                            taskDate?.toDisplayString(includeTime = false)
                                ?: stringResource(R.string.without_date),
                            color = if (!(taskDate?.isDateNone()
                                    ?: true)
                            ) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        if (taskDate.isNotNull()) {
                            Icon(
                                Icons.Outlined.Cancel,
                                null,
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier
                                    .size(20.dp)
                                    .clickable { taskDate = null })
                        }

                        Spacer(Modifier)
                    }
                }

                if (taskDate.isNotNull()) Card(
                    shape = RoundedCornerShape(14.dp), modifier = Modifier.clickable {
                        showTimePickerDialog = true
                    }) {
                    Spacer(Modifier)

                    Row(
                        modifier = Modifier.padding(6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Icon(
                            Icons.Default.AccessTime,
                            null,
                            tint = if (taskDate!!.hasTime()) MaterialTheme.colorScheme.primary
                            else MaterialTheme.colorScheme.onSurfaceVariant
                        )

                        if (taskDate!!.hasTime()) {
                            Text(
                                taskDate!!.getTime(),
                                color = if (!taskDate!!.isDateNone()) MaterialTheme.colorScheme.primary
                                else MaterialTheme.colorScheme.onSurfaceVariant
                            )

                            Icon(
                                Icons.Outlined.Cancel,
                                null,
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier
                                    .size(20.dp)
                                    .clickable { taskDate = null })

                            Spacer(Modifier)
                        }

                    }
                }

            }
        }

        Spacer(modifier = Modifier.height(20.dp))

        Text(stringResource(R.string.category))
        Spacer(modifier = Modifier.height(8.dp))
        CategoryFilterRow(
            categories = state.categories,
            selectedCategoryId = taskCategoryId,
            onCategorySelected = { taskCategoryId = it },
            onAddCategoryClicked = { onEvent(CalendarUiEvent.AddCategoryClicked) }
        )

        Spacer(modifier = Modifier.height(16.dp))

        Button(
            onClick = {
                val entity = TaskEntity(
                    id = null,
                    title = taskName,
                    description = taskDescription,
                    dueDate = taskDate,
                    categoryId = taskCategoryId.takeIf { it != CategoryUiModel.ALL_ID }
                )
                if (TaskRules.isTaskValidToAdd(entity))
                    onEvent(CalendarUiEvent.AddTask(entity))
                else errorState = true
            }, modifier = Modifier.fillMaxWidth(), enabled = taskName.isNotEmpty()
        ) {
            Text(stringResource(R.string.add_task), style = MaterialTheme.typography.bodyLarge)
        }
        Spacer(modifier = Modifier.height(16.dp)) // avoid content hugging nav bar/gesture area
    }
}

@Composable
@Preview(showBackground = true)
private fun Preview() {
    PlantoTheme {
        AddTaskByDateBottomSheet(CalendarUiState()) {}
    }
}