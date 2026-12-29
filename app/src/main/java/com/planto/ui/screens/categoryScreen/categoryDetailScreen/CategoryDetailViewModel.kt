package com.planto.ui.screens.categoryScreen.categoryDetailScreen

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.planto.domain.usecase.ObserveCategoriesUseCase
import com.planto.domain.usecase.task.entity.ArchiveTaskUseCase
import com.planto.domain.usecase.task.entity.DeleteTaskUseCase
import com.planto.domain.usecase.task.entity.ObserveTasksUseCase
import com.planto.domain.usecase.task.entity.ToggleTaskCompletionUseCase
import com.planto.domain.usecase.task.entity.ToggleTaskStarUseCase
import com.planto.ui.model.CategoryUiModel
import com.planto.ui.model.task.TaskSectionType
import com.planto.ui.navigation.NavDest
import com.planto.ui.screens.UiEffect
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class CategoryDetailViewModel(
	observeCategories: ObserveCategoriesUseCase,
	observeTasks: ObserveTasksUseCase,
	private val toggleTaskCompletion: ToggleTaskCompletionUseCase,
	private val toggleTaskStar: ToggleTaskStarUseCase,
	private val archiveTask: ArchiveTaskUseCase,
	private val deleteTask: DeleteTaskUseCase,
) : ViewModel() {

	private val _selectedCategoryId = MutableStateFlow<Int?>(null)
	private val _selectedSection = MutableStateFlow(TaskSectionType.Doing)
	private val _isLoaded = MutableStateFlow(false)

	private val _taskOptionVisibilityState = MutableStateFlow(false)
	private val _taskDeleteVisibilityState = MutableStateFlow(false)
	private val _selectedTaskId = MutableStateFlow<Int?>(null)

	private val _uiEffect = MutableSharedFlow<UiEffect>()
	val uiEffect: SharedFlow<UiEffect> = _uiEffect.asSharedFlow()

	private val categoryContent = combine(
		observeCategories(),
		observeTasks(),
		_selectedCategoryId,
		_selectedSection,
		_isLoaded,
	) { categories, tasks, categoryId, section, isLoaded ->

		when {
			!isLoaded -> {
				CategoryDetailUiState(
					isLoading = true,
					categoryId = categoryId,
					selectedSection = section,
				)
			}

			categoryId == null -> {
				CategoryDetailUiState(
					category = null,
					tasks = emptyList(),
					isLoading = false,
					isNotFound = true,
					categoryId = null,
					selectedSection = section,
				)
			}

			categoryId == CategoryUiModel.ALL_ID -> {
				val activeTasks = tasks.filter { !it.isArchived }

				CategoryDetailUiState(
					category = CategoryUiModel.allCategoryUiModel,
					tasks = activeTasks,
					selectedSection = section,
					isLoading = false,
					isNotFound = false,
					categoryId = categoryId,
				)
			}

			else -> {
				val category = categories.find { it.id == categoryId }

				if (category != null) {
					val categoryTasks = tasks.filter {
						!it.isArchived && it.category?.id == categoryId
					}

					CategoryDetailUiState(
						category = category,
						tasks = categoryTasks,
						selectedSection = section,
						isLoading = false,
						isNotFound = false,
						categoryId = categoryId,
					)
				} else {
					CategoryDetailUiState(
						category = null,
						tasks = emptyList(),
						selectedSection = section,
						isLoading = false,
						isNotFound = true,
						categoryId = categoryId,
					)
				}
			}
		}
	}

	val uiState: StateFlow<CategoryDetailUiState> = combine(
		categoryContent,
		_taskOptionVisibilityState,
		_selectedTaskId,
		_taskDeleteVisibilityState,
	) { state, taskOptionVisibility, selectedTaskId, taskDeleteVisibility ->

		state.copy(
			taskOptionVisibilityState = taskOptionVisibility,
			selectedTaskId = selectedTaskId,
			taskDeleteVisibilityState = taskDeleteVisibility,
		)

	}.stateIn(
		viewModelScope,
		SharingStarted.WhileSubscribed(5000),
		CategoryDetailUiState(isLoading = true)
	)

	fun onEvent(event: CategoryDetailUiEvent) {
		viewModelScope.launch {
			when (event) {

				is CategoryDetailUiEvent.LoadCategory -> {
					_selectedCategoryId.value = event.categoryId
					_isLoaded.value = true
				}

				is CategoryDetailUiEvent.SectionSelected -> {
					_selectedSection.value = event.section
				}

				is CategoryDetailUiEvent.TaskOptionClicked -> {
					_taskOptionVisibilityState.value = event.visibility
					_selectedTaskId.value =
						if (event.visibility) event.taskId else null
				}

				is CategoryDetailUiEvent.TaskDeleteClicked -> {
					_taskDeleteVisibilityState.value = event.visibility
				}

				CategoryDetailUiEvent.DeleteTask -> {
					val taskId = _selectedTaskId.value ?: return@launch

					deleteTask(taskId)
					dismissTaskOption()
				}

				is CategoryDetailUiEvent.ConfirmDeleteWithScope -> {
					val taskId = _selectedTaskId.value ?: return@launch

					deleteTask(taskId, event.scope)
					dismissTaskOption()
				}

				CategoryDetailUiEvent.TaskArchiveClicked -> {
					val taskId = _selectedTaskId.value ?: return@launch

					archiveTask(taskId)
					dismissTaskOption()
				}

				is CategoryDetailUiEvent.TaskCompletionToggled -> {
					event.taskId?.let {
						toggleTaskCompletion(it)
					}
				}

				is CategoryDetailUiEvent.TaskStarToggled -> {
					event.taskId?.let {
						toggleTaskStar(it)
					}
				}

				is CategoryDetailUiEvent.TaskClicked -> {
					event.taskId?.let {
						_uiEffect.emit(
							UiEffect.Navigate(NavDest.Task(it))
						)
					}
				}

				CategoryDetailUiEvent.PopBackStack -> {
					_uiEffect.emit(UiEffect.PopBackStack())
				}
			}
		}
	}

	private fun dismissTaskOption() {
		_taskOptionVisibilityState.value = false
		_taskDeleteVisibilityState.value = false
		_selectedTaskId.value = null
	}
}
