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
import com.planto.ui.model.CategoryUiModel
import com.planto.ui.model.TaskSectionUiModel
import com.planto.ui.model.TaskUiModel
import com.planto.ui.navigation.NavDest
import com.planto.ui.screens.homeScreen.HomeUiEvent
import com.planto.ui.screens.homeScreen.HomeUiState
import com.planto.ui.screens.homeScreen.TaskSectionType.Completed
import com.planto.ui.screens.homeScreen.TaskSectionType.Doing
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.WhileSubscribed
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.transform
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlin.time.Duration.Companion.milliseconds

/**
 * UI-only view model. It holds no repositories and performs no business logic —
 * it only mutates the presentation state. Wire real data through [onEvent] later.
 */
class CalendarUiViewModel(
    private val taskRepo: ITaskRepository, private val categoryRepo: ICategoryRepository
) : ViewModel() {

    private val _taskData = taskRepo.getAll().transform { emit(it.map { task -> mapToUiModel(task) }) }
    private val _categoryData = categoryRepo.getAll().transform { emit(it.map { category -> category.toUi() }) }

    init {
        viewModelScope.launch {
            combine(_taskData, _categoryData) { tasks, categories ->
                val mappedCategories = categories.toMutableList().apply {
                    takeIf { it.any { category -> category.id == CategoryUiModel.ALL_ID } }
                        ?: add(
                            0, CategoryUiModel.allCategoryUiModel
                        )
                }
                _uiState.value.copy(
                    tasks = tasks.sortedBy {
                        (if(it.isStarred) 1 else 0) + (if(it.isUrgent && !it.isCompleted) 2 else 0)
                    }.reversed(),
                    categories = mappedCategories,
                    sections = listOf(
                        TaskSectionUiModel(
                            Doing, true
                        ), TaskSectionUiModel(
                            Completed, true
                        )
                    )
                )
            }.collect {
                _uiState.value = it
            }
        }
    }

    private val _uiState = MutableStateFlow(HomeUiState())

    val uiState: StateFlow<HomeUiState> = _uiState.stateIn(
        viewModelScope, SharingStarted.WhileSubscribed(5000.milliseconds), HomeUiState()
    )

    suspend fun onEvent(event: HomeUiEvent) {
        when (event) {
            is HomeUiEvent.CategorySelected -> _uiState.update {
                it.copy(selectedCategoryId = event.categoryId ?: CategoryUiModel.ALL_ID)
            }

            is HomeUiEvent.SectionToggled -> _uiState.update { state ->
                state.copy(
                    sections = state.sections.map {
                        if (it.type == event.section) it.copy(isExpanded = !it.isExpanded)
                        else it
                    })
            }

            is HomeUiEvent.TaskCompletionToggled -> updateTask(event.taskId ?: return) {
                it.copy(isCompleted = !it.isCompleted)
            }

            is HomeUiEvent.TaskStarToggled -> updateTask(event.taskId ?: return) {
                it.copy(isStarred = !it.isStarred)
            }

            is HomeUiEvent.DestinationSelected -> _uiState.update {
                it.copy(selectedDestination = event.destination)
            }

            HomeUiEvent.AddCategoryClicked -> _uiState.update {
                it.copy(addCategoryVisibilityState = true)
            }

            HomeUiEvent.SearchClicked -> _uiState.update {
                it.copy(searchVisibilityState = true)
            }

            HomeUiEvent.MoreClicked -> _uiState.update {
                it.copy(moreOptionVisibilityState = !it.moreOptionVisibilityState)
            }

            HomeUiEvent.AddTaskClicked -> _uiState.update {
                it.copy(addTaskVisibilityState = true)
            }

            is HomeUiEvent.TaskClicked -> _uiState.update {
                it.copy(navigateToRoute = NavDest.Task.toStringRoute() + "/{${event.taskId}}")
            }

            is HomeUiEvent.TaskDeleteClicked -> _uiState.update {
                it.copy(taskDeleteVisibilityState = true)
            }

            is HomeUiEvent.AddTask -> {
                _uiState.update {
                    it.copy(addTaskVisibilityState = false)
                }
                addTask(event.task)
            }

            is HomeUiEvent.AddCategory -> {
                _uiState.update {
                    it.copy(addCategoryVisibilityState = false)
                }
                val id = addCategory(event.category)
                _uiState.update { it.copy(selectedCategoryId = id.toInt()) }
            }

            HomeUiEvent.ScreenEventDismissed -> dismissScreenEvents()

            HomeUiEvent.DeleteTask -> {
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
            moreOptionVisibilityState = false,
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
