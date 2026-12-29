package com.planto.ui.screens.taskScreen

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.planto.R
import com.planto.ui.model.task.TaskUiModel
import com.planto.ui.model.task.TaskUrgency
import com.planto.ui.screens.taskScreen.cards.TaskDatesCard
import com.planto.ui.screens.taskScreen.cards.TaskHeaderCard
import com.planto.ui.screens.taskScreen.cards.TaskScheduleOptionsCard
import com.planto.ui.screens.taskScreen.cards.TaskSubtasksCard
import com.planto.ui.screens.taskScreen.state.TaskDetailUiEvent
import com.planto.ui.screens.taskScreen.state.TaskDetailUiState
import com.planto.ui.theme.PlantoTheme
import com.planto.utils.simpleDate.PlantoDate
import com.planto.utils.simpleDate.helpers.tomorrow
import com.planto.utils.simpleDate.helpers.yesterday

@Composable
fun TaskDetailScreen(
	state: TaskDetailUiState,
	onEvent: (TaskDetailUiEvent) -> Unit,
	modifier: Modifier = Modifier
) {
	val task = state.task

	if (state.isLoading) {
		Box(modifier = modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
			CircularProgressIndicator()
		}
		return
	}

	if (task == null) {
		Column(
			modifier = modifier
				.fillMaxSize()
				.padding(horizontal = 16.dp, vertical = 12.dp)
		) {
			TaskDetailTopBar(
				isStarred = false,
				isArchived = false,
				canUndo = false,
				onBackClick = { onEvent(TaskDetailUiEvent.BackClicked) },
				onUndoClick = {},
				onSaveClick = {},
				onToggleStar = {},
				onToggleArchive = {},
				onDeleteClick = {}
			)
			Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
				Text(
					text = stringResource(R.string.task_not_found),
					style = MaterialTheme.typography.bodyLarge,
					color = MaterialTheme.colorScheme.onSurfaceVariant
				)
			}
		}
		return
	}

	Column(
		modifier = modifier
			.fillMaxSize()
			.verticalScroll(rememberScrollState())
			.padding(horizontal = 16.dp, vertical = 12.dp),
		verticalArrangement = Arrangement.spacedBy(16.dp)
	) {
		TaskDetailTopBar(
			isStarred = task.isStarred,
			isArchived = task.isArchived,
			canUndo = state.canUndo,
			onBackClick = { onEvent(TaskDetailUiEvent.BackClicked) },
			onUndoClick = { onEvent(TaskDetailUiEvent.UndoClicked) },
			onSaveClick = { onEvent(TaskDetailUiEvent.SaveClicked) },
			onToggleStar = { onEvent(TaskDetailUiEvent.ToggleStar) },
			onToggleArchive = { onEvent(TaskDetailUiEvent.ToggleArchive) },
			onDeleteClick = { onEvent(TaskDetailUiEvent.DeleteClicked(true)) }
		)

		TaskHeaderCard(
			task = task,
			selectedCategory = state.categories.find { it.id == task.category?.id },
			undoVersion = state.undoVersion,
			onToggleComplete = { onEvent(TaskDetailUiEvent.ToggleComplete) },
			onTitleChange = { onEvent(TaskDetailUiEvent.TitleChanged(it)) },
			onDescriptionChange = { onEvent(TaskDetailUiEvent.DescriptionChanged(it)) },
			onCategoryClick = { onEvent(TaskDetailUiEvent.CategoryClicked(true)) }
		)

		TaskDatesCard(
			task = task,
			onDateClick = { onEvent(TaskDetailUiEvent.DateClicked(it)) },
			onClearDate = { onEvent(TaskDetailUiEvent.ClearDate(it)) }
		)

		TaskSubtasksCard(
			onAddSubtaskClick = { onEvent(TaskDetailUiEvent.AddSubtaskClicked) }
		)

		TaskScheduleOptionsCard(
			recurrence = task.recurrence,
			onAddReminderClick = { onEvent(TaskDetailUiEvent.AddReminderClicked) },
			onRepeatClick = { onEvent(TaskDetailUiEvent.RepeatClicked(true)) }
		)

		Spacer(modifier = Modifier.height(16.dp))
	}
}

@Preview
@Composable
private fun TaskDetailScreenPreview() {
	PlantoTheme {
		TaskDetailScreen(
			state = TaskDetailUiState(
				task = TaskUiModel(
					id = 1,
					title = "Finish the Android app UI",
					description = "Review animations and date pickers.",
					createdDate = PlantoDate.NormalDate(yesterday),
					dueDate = PlantoDate.NormalDate(tomorrow),
					urgency = TaskUrgency.Urgent,
					isStarred = true
				),
				canUndo = true,
				isLoading = false
			),
			onEvent = {}
		)
	}
}
