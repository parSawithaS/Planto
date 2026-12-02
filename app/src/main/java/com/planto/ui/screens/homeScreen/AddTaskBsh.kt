package com.planto.ui.screens.taskListScreen

import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccessTime
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.outlined.Cancel
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.planto.R
import com.planto.data.localDB.entity.TaskEntity
import com.planto.ui.theme.PlantoTheme
import com.planto.util.date.simpleDate.SimpleDate
import com.planto.util.date.simpleDate.now
import com.planto.util.date.simpleDate.toDateString

@Composable
fun AddTaskBottomSheet(onAdd: (TaskEntity) -> Unit) {
	var taskName by remember { mutableStateOf("") }
	var taskDescription by remember { mutableStateOf("") }
	var taskDate by remember { mutableStateOf(SimpleDate()) }
	var hasDescription by remember { mutableStateOf(false) }
	var categoryId by remember { mutableStateOf<Int?>(null) }

	Column(modifier = Modifier.padding(start = 16.dp, end = 16.dp)) {
		Text(stringResource(R.string.new_task), style = MaterialTheme.typography.titleLarge)

		Spacer(modifier = Modifier.height(16.dp))

		OutlinedTextField(
			value = taskName,
			onValueChange = { taskName = it },
			modifier = Modifier.fillMaxWidth(),
			textStyle = MaterialTheme.typography.bodyMedium,
			label = { Text(stringResource(R.string.new_task_name)) })

		if (hasDescription) {
			Spacer(modifier = Modifier.height(16.dp))
			OutlinedTextField(
				value = taskDescription,
				onValueChange = { taskDescription = it },
				modifier = Modifier.fillMaxWidth(),
				textStyle = MaterialTheme.typography.bodyMedium,
				label = { Text(stringResource(R.string.task_description)) })
		} else taskDescription = ""

		if (!taskDate.isDateNone()) {
			Spacer(modifier = Modifier.height(16.dp))
			Card {
				Row(
					modifier = Modifier
						.clip(MaterialTheme.shapes.medium)
						.border(
							1.dp, MaterialTheme.colorScheme.outline, MaterialTheme.shapes.medium
						)
						.padding(8.dp), verticalAlignment = Alignment.CenterVertically
				) {
					Text(taskDate.toDateString())
					IconButton(
						{ taskDate = SimpleDate() },
						modifier = Modifier
							.padding(start = 4.dp)
							.size(20.dp)
					) {
						Icon(Icons.Outlined.Cancel, null)
					}
				}
			}

		}
		Spacer(modifier = Modifier.height(16.dp))

		Row {
			IconButton({
				if (taskDate.isDateNone()) taskDate = now else taskDate = SimpleDate()
			}, modifier = Modifier.size(24.dp)) {
				Icon(
					Icons.Default.AccessTime,
					null,
					tint = if (!taskDate.isDateNone()) MaterialTheme.colorScheme.primary
					else MaterialTheme.colorScheme.onSurfaceVariant
				)
			}
			IconButton({
				hasDescription = !hasDescription
			}, modifier = Modifier
				.padding(start = 8.dp)
				.size(24.dp)) {
				Icon(
					Icons.Default.Description,
					null,
					tint = if (hasDescription) MaterialTheme.colorScheme.primary
					else MaterialTheme.colorScheme.onSurfaceVariant
				)
			}
		}
		Spacer(modifier = Modifier.height(16.dp))
		Button(
			onClick = {
				onAdd(
					TaskEntity(
						id = null,
						title = taskName,
						description = taskDescription,
						dueDate = taskDate,
						categoryId = categoryId
					)
				)
			}, modifier = Modifier.fillMaxWidth(), enabled = taskName.isNotEmpty()
		) {
			Text(stringResource(R.string.add_task), style = MaterialTheme.typography.bodyLarge)
		}
		Spacer(modifier = Modifier.height(16.dp)) // avoid content hugging nav bar/gesture area
	}
}

@Composable
@Preview(showBackground=true)
private fun Preview() {
	PlantoTheme {
		AddTaskBottomSheet() { }
	}
}