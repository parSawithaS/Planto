package com.planto.ui.screens.calendarScreen

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.planto.data.localDB.entity.CategoryEntity
import com.planto.data.localDB.entity.TaskEntity
import com.planto.data.mapper.CategoryMapper.toUi
import com.planto.data.mapper.TaskMapper.toEntity
import com.planto.data.mapper.TaskMapper.toUi
import com.planto.data.repository.interfaces.ICategoryRepository
import com.planto.data.repository.interfaces.ITaskRepository
import com.planto.domain.rules.TaskRules
import com.planto.ui.model.TaskUiModel
import com.planto.ui.navigation.NavDest
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

/**
 * UI-only view model. It holds no repositories and performs no business logic —
 * it only mutates the presentation state. Wire real data through [onEvent] later.
 */
class CalendarUiViewModel(
    private val taskRepo: ITaskRepository,
    private val categoryRepo: ICategoryRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(CalendarUiState())

    val uiState: StateFlow<CalendarUiState> = _uiState.asStateFlow()

    private val _taskData = taskRepo.getAll().map { tasks ->
        tasks.map { task ->
            mapToUiModel(task)
        }
    }

    private val _categoryData = categoryRepo.getAll().map { categories ->
        categories.map { category -> category.toUi() }.toMutableList().apply {
            if (none { it.id == com.planto.ui.model.CategoryUiModel.ALL_ID }) {
                add(0, com.planto.ui.model.CategoryUiModel.allCategoryUiModel)
            }
        }
    }

    init {
        viewModelScope.launch {
            combine(
                _taskData,
                _categoryData,
                _uiState.map { it.selectedDate }.distinctUntilChanged()
            ) { tasks, categories, selectedDate ->
                val filteredTasks = tasks.filter { task ->
                    val dueDate = task.dueDate
                    dueDate != null &&
                            !dueDate.isDateNone() &&
                            dueDate.year == selectedDate.year &&
                            dueDate.month == selectedDate.month &&
                            dueDate.day == selectedDate.day
                }.sortedBy { task ->
                    (if (task.isStarred) 1 else 0) +
                            (if (task.isUrgent && !task.isCompleted) 2 else 0)
                }.reversed()

                _uiState.update {
                    it.copy(
                        tasks = filteredTasks,
                        categories = categories
                    )
                }
            }.collect {}
        }
    }


    suspend fun onEvent(event: CalendarUiEvent) {
        when (event) {
            is CalendarUiEvent.DateSelected -> _uiState.update {
                it.copy(selectedDate = event.date)
            }

            is CalendarUiEvent.TaskCompletionToggled -> updateTask(event.taskId ?: return) {
                it.copy(isCompleted = !it.isCompleted)
            }

            is CalendarUiEvent.TaskStarToggled -> updateTask(event.taskId ?: return) {
                it.copy(isStarred = !it.isStarred)
            }

            is CalendarUiEvent.DestinationSelected -> _uiState.update {
                it.copy(selectedDestination = event.destination)
            }

            CalendarUiEvent.AddTaskClicked -> _uiState.update {
                it.copy(addTaskVisibilityState = true)
            }

            CalendarUiEvent.AddCategoryClicked -> _uiState.update {
                it.copy(addCategoryVisibilityState = true)
            }

            is CalendarUiEvent.TaskClicked -> _uiState.update {
                it.copy(navigateToRoute = NavDest.Task.toStringRoute() + "/{${event.taskId}}")
            }

            is CalendarUiEvent.TaskDeleteClicked -> _uiState.update {
                it.copy(
                    taskDeleteVisibilityState = true,
                    taskIdToDelete = event.taskId
                )
            }

            is CalendarUiEvent.AddTask -> {
                _uiState.update {
                    it.copy(addTaskVisibilityState = false)
                }
                addTask(event.task)
            }

            is CalendarUiEvent.AddCategory -> {
                _uiState.update {
                    it.copy(addCategoryVisibilityState = false)
                }
                val id = addCategory(event.category)
                _uiState.update { it.copy(selectedCategoryId = id.toInt()) }
            }

            CalendarUiEvent.ScreenEventDismissed -> dismissScreenEvents()

            CalendarUiEvent.DeleteTask -> {
                deleteTask(_uiState.value.taskIdToDelete)
                _uiState.update {
                    it.copy(taskIdToDelete = null)
                }
                dismissScreenEvents()
            }
        }
    }

    private fun dismissScreenEvents() = _uiState.update {
        it.copy(
            addCategoryVisibilityState = false,
            addTaskVisibilityState = false,
            taskDeleteVisibilityState = false,
            taskIdToDelete = null
        )
    }
    private suspend fun updateTask(taskId: Int, transform: (TaskUiModel) -> TaskUiModel) {
        val newTask = _uiState.value.tasks.find { it.id == taskId }?.let { transform(it) } ?: return
        taskRepo.update(newTask.toEntity())
    }
    private suspend fun addTask(task: TaskEntity) = taskRepo.add(task)
    private suspend fun addCategory(category: CategoryEntity) = categoryRepo.add(category)
    private suspend fun deleteTask(id: Int?) = id?.let { taskRepo.delete(taskRepo.getItem(it)) }
    private suspend fun mapToUiModel(entity: TaskEntity): TaskUiModel {
        val category = entity.categoryId?.let { id -> categoryRepo.getItem(id) }?.toUi()
        return entity.toUi(category, TaskRules.urgentRule)
    }
}
