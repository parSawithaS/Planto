package com.planto.ui.screens.calendarScreen

import android.content.res.Configuration.UI_MODE_NIGHT_YES
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Card
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import io.github.alirezajavan.shamsipicker.model.ShamsiDate
import io.github.alirezajavan.shamsipicker.model.ShamsiDatePickerConfig
import io.github.alirezajavan.shamsipicker.model.ShamsiDatePickerStyle
import io.github.alirezajavan.shamsipicker.ui.ShamsiDatePicker
import io.github.alirezajavan.shamsipicker.calendar.CalendarType
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.outlined.CalendarToday
import androidx.compose.material.icons.outlined.Delete
import androidx.compose.material.icons.outlined.MoreVert
import androidx.compose.material.icons.outlined.StarBorder
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import com.planto.R
import io.github.alirezajavan.shamsipicker.ui.theme.ShamsiPickerDefaults
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import com.planto.ui.model.TaskUiModel
import com.planto.ui.screens.homeScreen.HomeUiEvent
import com.planto.ui.screens.homeScreen.TaskCheckCircle
import com.planto.ui.screens.homeScreen.TaskMetaItem
import com.planto.ui.theme.starColor
import com.planto.utils.date.SimpleDate.Companion.toSimpleDate
import com.planto.utils.isNotNull
import com.planto.utils.date.SimpleDate
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.filled.Add
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.ui.window.Dialog
import com.planto.ui.components.DeleteDialog
import com.planto.ui.screens.categoryListScreen.AddCategoryBottomSheet
import com.planto.ui.theme.PlantoTheme
import com.planto.utils.date.SimpleDate.Companion.toShamsiDate

@Composable
fun CalendarScreen(
    state: CalendarUiState,
    onEvent: (CalendarUiEvent) -> Unit
) {
    ScreenEventHandler(state, onEvent)
    val selectedDate = remember(state.selectedDate) {
        state.selectedDate.toShamsiDate()
    }

    val simpleDate = remember(selectedDate) {
        selectedDate.toSimpleDate()
    }

    Surface(
        modifier = Modifier.fillMaxSize(),
        color = MaterialTheme.colorScheme.background
    ) {
        Box(
            modifier = Modifier.fillMaxSize()
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(vertical = 12.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                CalendarContent(
                    onDateChange = {
                        onEvent(CalendarUiEvent.DateSelected(it.toSimpleDate()))
                    }
                )

                DayInfoCard(
                    selectedDate = state.selectedDate,
                    tasks = state.tasks,
                    onEvent = onEvent,
                    modifier = Modifier.weight(1f)
                )
            }

            FloatingActionButton(
                onClick = { onEvent(CalendarUiEvent.AddTaskClicked) },
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .padding(16.dp)
                    .size(56.dp),
                shape = RoundedCornerShape(18.dp),
                containerColor = MaterialTheme.colorScheme.primary,
                contentColor = MaterialTheme.colorScheme.onPrimary,
            ) {
                Icon(
                    imageVector = Icons.Filled.Add,
                    contentDescription = stringResource(R.string.add_task),
                    modifier = Modifier.size(28.dp),
                )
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
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 12.dp),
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
                onValueChange = onDateChange,
                config = ShamsiDatePickerConfig(
                    style = ShamsiDatePickerStyle.Calendar
                )
            )
        }
    }
}

@Composable
private fun DayInfoCard(
    selectedDate: SimpleDate,
    tasks: List<TaskUiModel>,
    onEvent: (CalendarUiEvent) -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 12.dp),
        shape = RoundedCornerShape(
            topStart = 24.dp,
            topEnd = 24.dp
        ),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceContainerLow
        )
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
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
                        text = "${selectedDate.year}/${selectedDate.month}/${selectedDate.day}",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.SemiBold
                    )
                }

                Text(
                    text = if (tasks.isEmpty()) stringResource(R.string.no_tasks) else "${tasks.size} tasks",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            Spacer(Modifier.height(12.dp))

            if (tasks.isEmpty()) {

                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = stringResource(R.string.there_is_no_task_for_this_day),
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        style = MaterialTheme.typography.bodyMedium
                    )
                }

            } else {

                LazyColumn(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(
                        items = tasks,
                        key = { "task_${it.id}" }
                    ) { task ->

                        TaskItem(
                            task = task,

                            onCompletionToggle = {
                                onEvent(
                                    CalendarUiEvent.TaskCompletionToggled(task.id)
                                )
                            },

                            onStarToggle = {
                                onEvent(
                                    CalendarUiEvent.TaskStarToggled(task.id)
                                )
                            },

                            onDeleteClick = {
                                onEvent(
                                    CalendarUiEvent.TaskDeleteClicked(task.id)
                                )
                            },

                            onClick = {
                                onEvent(
                                    CalendarUiEvent.TaskClicked(task.id)
                                )
                            }
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun TaskItem(
    task: TaskUiModel,
    onCompletionToggle: () -> Unit,
    onStarToggle: () -> Unit,
    onDeleteClick: () -> Unit,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val metaColor = if (task.isUrgent && !task.isCompleted) {
        MaterialTheme.colorScheme.primary
    } else {
        MaterialTheme.colorScheme.onSurfaceVariant
    }

    Surface(
        onClick = onClick,
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        color = MaterialTheme.colorScheme.surfaceContainerLowest,
    ) {
        Row(
            modifier = Modifier.padding(10.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            TaskCheckCircle(isCompleted = task.isCompleted, onClick = onCompletionToggle)

            Spacer(modifier = Modifier.width(10.dp))

            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Text(
                    text = task.title,
                    style = MaterialTheme.typography.bodyLarge,
                    color = if (task.isCompleted) {
                        MaterialTheme.colorScheme.onSurfaceVariant
                    } else {
                        MaterialTheme.colorScheme.onSurface
                    },
                    textDecoration = if (task.isCompleted) {
                        TextDecoration.LineThrough
                    } else {
                        TextDecoration.None
                    },
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )

                if (task.categoryIcon.isNotNull() && !task.categoryName.isNullOrEmpty()) TaskMetaItem(
                    icon = task.categoryIcon!!,
                    label = task.categoryName,
                    tint = metaColor,
                )


                if (task.dueDate.isNotNull()) TaskMetaItem(
                    icon = Icons.Outlined.CalendarToday,
                    label = task.dueDate!!.toDisplayString(),
                    tint = metaColor,
                )
            }

            Column {

            }
            IconButton(onClick = onStarToggle, modifier = Modifier.size(32.dp)) {
                Icon(
                    imageVector = if (task.isStarred) Icons.Default.Star else Icons.Outlined.StarBorder,
                    contentDescription = stringResource(R.string.task_star),
                    modifier = Modifier.size(22.dp),
                    tint = if (task.isStarred) starColor else MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }

            IconButton(onClick = onDeleteClick, modifier = Modifier.size(32.dp)) {
                Icon(
                    imageVector = Icons.Outlined.Delete,
                    contentDescription = stringResource(R.string.delete_task),
                    modifier = Modifier.size(20.dp),
                    tint = MaterialTheme.colorScheme.error,
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun ScreenEventHandler(state: CalendarUiState, onEvent: (CalendarUiEvent) -> Unit) {
    if (state.taskDeleteVisibilityState) Dialog({ onEvent(CalendarUiEvent.ScreenEventDismissed) }) {
        DeleteDialog({ onEvent(CalendarUiEvent.ScreenEventDismissed) }) {
            onEvent(CalendarUiEvent.DeleteTask)
        }
    }
    if (state.addTaskVisibilityState) ModalBottomSheet({ onEvent(CalendarUiEvent.ScreenEventDismissed) }) {
        AddTaskByDateBottomSheet(state, onEvent)
    }
    if (state.addCategoryVisibilityState) ModalBottomSheet({ onEvent(CalendarUiEvent.ScreenEventDismissed) }) {
        AddCategoryBottomSheet { onEvent(CalendarUiEvent.AddCategory(it)) }
    }
}

@Preview(showBackground = true, showSystemUi = true, uiMode = UI_MODE_NIGHT_YES)
@Composable
fun CalendarScreenPreview() {
    PlantoTheme {
        CalendarScreen(
            state = CalendarUiState(
                selectedDate = SimpleDate.now,
                tasks = listOf(
                    TaskUiModel(
                        id = 1,
                        title = "Task 1",
                        isCompleted = false,
                        isStarred = true
                    ),
                    TaskUiModel(
                        id = 2,
                        title = "Task 2",
                        isCompleted = true,
                        isStarred = false
                    )
                )
            ),
            onEvent = {}
        )
    }
}
