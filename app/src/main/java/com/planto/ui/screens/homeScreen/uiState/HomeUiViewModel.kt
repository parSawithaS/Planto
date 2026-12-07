package com.planto.ui.screens.homeScreen.uiState

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.planto.data.localDB.entity.TaskEntity
import com.planto.data.mapper.CategoryMapper.toEntity
import com.planto.data.mapper.CategoryMapper.toUi
import com.planto.data.mapper.TaskMapper.toEntity
import com.planto.data.mapper.TaskMapper.toUi
import com.planto.data.repository.interfaces.ICategoryRepository
import com.planto.data.repository.interfaces.ITaskRepository
import com.planto.domain.rules.TaskRules
import com.planto.ui.model.CategoryUiModel
import com.planto.ui.model.task.SortOption
import com.planto.ui.model.task.SortOption.CompletedDateNewest
import com.planto.ui.model.task.SortOption.CompletedDateOldest
import com.planto.ui.model.task.SortOption.CreateDateNewest
import com.planto.ui.model.task.SortOption.CreateDateOldest
import com.planto.ui.model.task.SortOption.DueDateNewest
import com.planto.ui.model.task.SortOption.DueDateOldest
import com.planto.ui.model.task.SortOption.UrgencyASC
import com.planto.ui.model.task.SortOption.UrgencyDESC
import com.planto.ui.model.task.TaskSectionType.Completed
import com.planto.ui.model.task.TaskUiModel
import com.planto.ui.navigation.NavDest
import com.planto.utils.date.SimpleDate
import com.planto.utils.debugLog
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
class HomeUiViewModel(
	private val taskRepo: ITaskRepository, private val categoryRepo: ICategoryRepository
) : ViewModel() {

	// Data
	private val _taskData =
		taskRepo.getAll().transform { emit(it.map { task -> mapToTaskUiModel(task) }) }
	private val _categoryData =
		categoryRepo.getAll().transform { emit(it.map { category -> category.toUi() }) }
	private val _refreshData = MutableStateFlow(0)

	// IMPORTANT : DATA FLOWS SHOULD BE DEFINED ABOVE THIS TAG
	// Combine data flows and update ui state
	init {
		viewModelScope.launch {
			combine(_taskData, _categoryData, _refreshData) { tasks, categories, _ ->
				debugLog("combining, text: ${_uiState.value.searchText} and it's ${_uiState.value.searchVisibilityState}")
				val mappedCategories = categories.toMutableList().apply {
					takeIf { it.any { category -> category.id == CategoryUiModel.ALL_ID } } ?: add(
						0, CategoryUiModel.allCategoryUiModel
					)
				}
				_uiState.value.copy(
					tasks = tasks,
					categories = mappedCategories,
					sections = _uiState.value.sections.map {
						it.copy(
							tasks = formatTaskData(
								tasks.filter { task -> if (it.type == Completed) task.isCompleted else !task.isCompleted },
								it.sortOption
							)
						)
					},
					totalTaskCount = tasks.size,
					completedTaskCount = tasks.count { it.isCompleted })
			}.collect {
				_uiState.value = it
			}
		}
	}

	// State
	private val _uiState = MutableStateFlow(HomeUiState())
	val uiState: StateFlow<HomeUiState> = _uiState.stateIn(
		viewModelScope, SharingStarted.WhileSubscribed(5000.milliseconds), HomeUiState()
	)

	// UiTask modification
	private fun formatTaskData(
		tasks: List<TaskUiModel>,
		sortOption: SortOption
	): List<TaskUiModel> {
		var data = tasks
		data = filterTasks(data)
		data = sortTasks(data, sortOption)
		return data
	}

	private fun filterTasks(tasks: List<TaskUiModel>): List<TaskUiModel> = tasks
		.filter {
			if (_uiState.value.selectedCategoryId == CategoryUiModel.ALL_ID) true
			else it.categoryId == _uiState.value.selectedCategoryId
		}
		.filter {
			if (_uiState.value.searchVisibilityState) TaskRules.searchRule(_uiState.value.searchText, it)
			else true
		}


	private fun sortTasks(tasks: List<TaskUiModel>, option: SortOption): List<TaskUiModel> =
		when (option) {
			UrgencyASC -> tasks.sortedBy { it.urgency }
			UrgencyDESC -> tasks.sortedBy { it.urgency }.reversed()
			DueDateOldest -> tasks.sortedBy { it.dueDate }.reversed()
			DueDateNewest -> tasks.sortedBy { it.dueDate }
			CreateDateOldest -> tasks.sortedBy { it.createdDate }.reversed()
			CreateDateNewest -> tasks.sortedBy { it.createdDate }
			CompletedDateOldest -> tasks.sortedBy { it.completedDate }.reversed()
			CompletedDateNewest -> tasks.sortedBy { it.completedDate }
		}

	private suspend fun mapToTaskUiModel(entity: TaskEntity): TaskUiModel {
		val category = entity.categoryId?.let { id -> categoryRepo.getItem(id) }?.toUi()
		return entity.toUi(category, TaskRules.urgentRule)
	}


	// Events
	suspend fun onEvent(event: HomeUiEvent) {
		when (event) {
			is HomeUiEvent.CategorySelected -> _uiState.update {
				it.copy(selectedCategoryId = event.categoryId ?: CategoryUiModel.ALL_ID)
			}.also { refreshData() }

			is HomeUiEvent.SectionToggled -> _uiState.update { state ->
				state.copy(
					sections = state.sections.map {
						if (it.type == event.section) it.copy(isExpanded = !it.isExpanded)
						else it
					})
			}

			is HomeUiEvent.TaskCompletionToggled -> updateTask(event.taskId ?: return) {
				it.copy(
					isCompleted = !it.isCompleted,
					completedDate = if (!it.isCompleted) SimpleDate.now.stripTimeDetails() else null
				)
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

			is HomeUiEvent.SearchClicked -> _uiState.update {
				it.copy(searchVisibilityState = event.visibility, searchText = if (!event.visibility) "" else it.searchText)
			}.also { refreshData() }

			is HomeUiEvent.MoreClicked -> _uiState.update {
				it.copy(moreOptionVisibilityState = event.visibility)
			}

			HomeUiEvent.AddTaskClicked -> _uiState.update {
				it.copy(addTaskVisibilityState = true)
			}

			is HomeUiEvent.TaskClicked -> _uiState.update {
				it.copy(navigateToRoute = NavDest.Task.toStringRoute() + "/{${event.taskId}}")
			}

			is HomeUiEvent.TaskDeleteClicked -> _uiState.update {
				it.copy(taskDeleteVisibilityState = true, taskIdToDelete = event.taskId)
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

			is HomeUiEvent.SearchTextChanged -> _uiState.update {
				it.copy(searchText = event.text)
			}.also { refreshData() }
		}
	}

	private fun dismissScreenEvents() = _uiState.update {
		it.copy(
			addCategoryVisibilityState = false,
			addTaskVisibilityState = false,
			taskDeleteVisibilityState = false,
			moreOptionVisibilityState = false,
			taskIdToDelete = null,
			searchVisibilityState = false,
			searchText = ""
		)
	}

	private suspend fun refreshData() = _refreshData.emit(_refreshData.value + 1)

	// Repository calls
	private suspend fun updateTask(taskId: Int, transform: (TaskUiModel) -> TaskUiModel) {
		val newTask = _uiState.value.tasks.find { it.id == taskId }?.let { transform(it) } ?: return
		taskRepo.update(newTask.toEntity())
	}

	private suspend fun addTask(task: TaskUiModel) = taskRepo.add(task.toEntity())
	private suspend fun addCategory(category: CategoryUiModel) =
		categoryRepo.add(category.toEntity())

	private suspend fun deleteTask(id: Int?) = id?.let { taskRepo.delete(taskRepo.getItem(it)) }
}
