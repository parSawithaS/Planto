package com.planto.ui.screens.archivedTasks.state

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.planto.domain.config.FilterTasksConfig
import com.planto.domain.usecase.ArchiveTaskUseCase
import com.planto.domain.usecase.DeleteTaskUseCase
import com.planto.domain.usecase.FilterSortTasksUseCase
import com.planto.domain.usecase.ObserveCategoriesUseCase
import com.planto.domain.usecase.ObserveTasksUseCase
import com.planto.domain.usecase.ToggleTaskCompletionUseCase
import com.planto.domain.usecase.ToggleTaskStarUseCase
import com.planto.ui.model.CategoryUiModel
import com.planto.ui.model.SnackbarType
import com.planto.ui.model.task.TaskSectionType
import com.planto.ui.model.task.TaskSectionUiModel
import com.planto.ui.navigation.NavDest.Task
import com.planto.ui.screens.UiEffect
import com.planto.ui.screens.UiEffect.Navigate
import com.planto.ui.screens.UiEffect.PopBackStack
import com.planto.ui.screens.UiEffect.ShowSnackbar
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class ArchivedTasksViewModel(
	observeTasks: ObserveTasksUseCase,
	observeCategories: ObserveCategoriesUseCase,
	private val filterAndSortTasks: FilterSortTasksUseCase,
	private val archiveTask: ArchiveTaskUseCase,
	private val toggleTaskCompletion: ToggleTaskCompletionUseCase,
	private val toggleTaskStar: ToggleTaskStarUseCase,
	private val deleteTask: DeleteTaskUseCase
) : ViewModel() {

	private val _uiState = MutableStateFlow(ArchivedTasksUiState())
	private val expandedSections = MutableStateFlow(
		mapOf(
			TaskSectionType.Doing to true,
			TaskSectionType.Completed to true
		)
	)

	val uiState: StateFlow<ArchivedTasksUiState> = combine(
		observeTasks(), observeCategories(), _uiState, expandedSections
	) { tasks, categories, state, expandedMap ->
		val archivedTasks = tasks.filter { it.isArchived }
		val baseConfig = FilterTasksConfig(
			selectedStatus = TaskSectionType.All,
			selectedCategoryId = state.selectedCategoryId,
			searchText = state.searchText,
			isArchivedView = true
		)

		val doingTasks = filterAndSortTasks(
			archivedTasks,
			baseConfig.copy(selectedStatus = TaskSectionType.Doing)
		)
		val completedTasks =
			filterAndSortTasks(
				archivedTasks,
				baseConfig.copy(selectedStatus = TaskSectionType.Completed)
			)

		val sections = listOfNotNull(
			doingTasks.takeIf { it.isNotEmpty() }?.let {
				TaskSectionUiModel(
					tasks = it,
					type = TaskSectionType.Doing,
					isExpanded = expandedMap[TaskSectionType.Doing] ?: true
				)
			},
			completedTasks.takeIf { it.isNotEmpty() }?.let {
				TaskSectionUiModel(
					tasks = it,
					type = TaskSectionType.Completed,
					isExpanded = expandedMap[TaskSectionType.Completed] ?: true
				)
			}
		)

		state.copy(
			categories = categories,
			archivedSections = sections
		)
	}.stateIn(
		viewModelScope, SharingStarted.WhileSubscribed(5000), ArchivedTasksUiState()
	)

	private val _uiEffect = MutableSharedFlow<UiEffect>()
	val uiEffect: SharedFlow<UiEffect> = _uiEffect.asSharedFlow()

	fun onEvent(event: ArchivedTasksUiEvent) {
		viewModelScope.launch {
			when (event) {
				is ArchivedTasksUiEvent.CategorySelected -> _uiState.update {
					it.copy(selectedCategoryId = event.categoryId ?: CategoryUiModel.ALL_ID)
				}

				is ArchivedTasksUiEvent.SearchTextChanged -> _uiState.update {
					it.copy(searchText = event.text)
				}

				is ArchivedTasksUiEvent.SectionToggled -> {
					expandedSections.update { current ->
						val isExpanded = current[event.sectionType] ?: true
						current.toMutableMap().apply { put(event.sectionType, !isExpanded) }
					}
				}

				is ArchivedTasksUiEvent.TaskCompletionToggled -> {
					event.taskId?.let { toggleTaskCompletion(it) }
				}

				is ArchivedTasksUiEvent.TaskStarToggled -> {
					event.taskId?.let { toggleTaskStar(it) }
				}

				is ArchivedTasksUiEvent.TaskClicked -> {
					event.taskId?.let { _uiEffect.emit(Navigate(Task(it))) }
				}

				is ArchivedTasksUiEvent.TaskOptionClicked -> _uiState.update {
					it.copy(
						taskOptionVisibilityState = event.visibility,
						selectedTaskId = event.taskId
					)
				}

				is ArchivedTasksUiEvent.TaskDeleteClicked -> _uiState.update {
					it.copy(taskDeleteVisibilityState = event.visibility)
				}

				ArchivedTasksUiEvent.TaskUnarchiveClicked -> {
					val taskId = _uiState.value.selectedTaskId
					if (taskId != null) {
						archiveTask(taskId, false)
						_uiEffect.emit(
							ShowSnackbar(
								snackbarType = SnackbarType.TaskUnarchived,
								action = {
									viewModelScope.launch {
										archiveTask(taskId, true)
									}
								}
							)
						)
					}
					dismissTaskOption()
				}

				ArchivedTasksUiEvent.DeleteTask -> {
					val taskId = _uiState.value.selectedTaskId
					if (taskId != null) {
						deleteTask(taskId)
						_uiEffect.emit(ShowSnackbar(SnackbarType.TaskDeleted))
					}
					dismissTaskOption()
				}

				ArchivedTasksUiEvent.PopBackStack -> _uiEffect.emit(PopBackStack())
			}
		}
	}

	private fun dismissTaskOption() = _uiState.update {
		it.copy(
			taskDeleteVisibilityState = false,
			taskOptionVisibilityState = false,
			selectedTaskId = null
		)
	}
}
