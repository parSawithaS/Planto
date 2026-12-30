package com.planto.ui.screens.archivedTasks.state

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.planto.domain.other.FilterTasksConfig
import com.planto.domain.usecase.ObserveCategoriesUseCase
import com.planto.domain.usecase.task.entity.ArchiveTaskUseCase
import com.planto.domain.usecase.task.entity.DeleteTaskUseCase
import com.planto.domain.usecase.task.entity.ObserveTasksUseCase
import com.planto.domain.usecase.task.entity.ToggleTaskCompletionUseCase
import com.planto.domain.usecase.task.entity.ToggleTaskStarUseCase
import com.planto.domain.usecase.task.nonEntity.FilterSortTasksUseCase
import com.planto.ui.model.CategoryUiModel
import com.planto.ui.model.SnackbarType
import com.planto.ui.model.task.TaskDateFilter
import com.planto.ui.model.task.TaskSectionUiModel
import com.planto.ui.model.task.TaskStatusFilter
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
import kotlinx.coroutines.flow.collectLatest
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
			TaskDateFilter.Doing to true,
			TaskDateFilter.Completed to true
		)
	)

	val uiState: StateFlow<ArchivedTasksUiState> = combine(
		observeTasks(), observeCategories(), _uiState, expandedSections
	) { tasks, categories, state, expandedMap ->
		val archivedTasks = tasks.filter { it.isArchived }
		val baseConfig = FilterTasksConfig(
			selectedStatus = TaskStatusFilter.All,
			selectedCategoryId = state.selectedCategoryId,
			searchText = state.searchText,
			isArchivedView = true
		)

		val doingTasks = filterAndSortTasks(
			archivedTasks,
			baseConfig.copy(selectedStatus = TaskStatusFilter.Doing)
		)
		val completedTasks =
			filterAndSortTasks(
				archivedTasks,
				baseConfig.copy(selectedStatus = TaskStatusFilter.Completed)
			)

		val sections = listOfNotNull(
			doingTasks.takeIf { it.isNotEmpty() }?.let {
				TaskSectionUiModel(
					tasks = it,
					type = TaskDateFilter.Doing,
					isExpanded = expandedMap[TaskDateFilter.Doing] ?: true
				)
			},
			completedTasks.takeIf { it.isNotEmpty() }?.let {
				TaskSectionUiModel(
					tasks = it,
					type = TaskDateFilter.Completed,
					isExpanded = expandedMap[TaskDateFilter.Completed] ?: true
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

	private var _taskIdToDelete: Int? = null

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

				is ArchivedTasksUiEvent.TaskDeleteClicked -> _uiState.update {
					_taskIdToDelete = if (event.visibility) event.taskId else null
					it.copy(
						taskDeleteVisibilityState = event.visibility,
						selectedTaskIdToDelete = _taskIdToDelete
					)
				}

				is ArchivedTasksUiEvent.TaskUnarchiveClicked -> {
					if (event.taskId != null) {
						archiveTask(event.taskId, false)
						_uiEffect.emit(
							ShowSnackbar(
								snackbarType = SnackbarType.TaskUnarchived,
								action = {
									viewModelScope.launch {
										archiveTask(event.taskId, true)
									}
								}
							)
						)
					}
				}

				ArchivedTasksUiEvent.DeleteTask -> {
					if (_taskIdToDelete != null) {
						deleteTask(_taskIdToDelete!!)
						_taskIdToDelete = null
						_uiEffect.emit(ShowSnackbar(SnackbarType.TaskDeleted))
					}
					_uiState.update { it.copy(taskDeleteVisibilityState = false) }
				}

				is ArchivedTasksUiEvent.ConfirmDeleteWithScope -> {
					if (_taskIdToDelete != null) {
						deleteTask(_taskIdToDelete!!, event.scope)
						_taskIdToDelete = null
						_uiEffect.emit(ShowSnackbar(SnackbarType.TaskDeleted))
					}
					_uiState.update { it.copy(taskDeleteVisibilityState = false) }
				}

				is ArchivedTasksUiEvent.TaskSectionOptionClicked -> _uiState.update {
					it.copy(visibleTaskOptionMenu = event.section)
				}

				is ArchivedTasksUiEvent.UnarchiveAllCompletedOfSection -> {
					event.section?.tasks?.forEach {
						if (it.isCompleted) archiveTask(it.id, false)
					}
				}

				is ArchivedTasksUiEvent.UnarchiveAllOfSection -> {
					event.section?.tasks?.forEach { archiveTask(it.id, false) }
				}

				is ArchivedTasksUiEvent.DeleteAllCompletedOfSection -> {
					event.section?.tasks?.forEach {
						if (it.isCompleted) deleteTask(it.id)
					}
				}

				is ArchivedTasksUiEvent.DeleteAllOfSection -> {
					event.section?.tasks?.forEach { deleteTask(it.id) }
				}

				ArchivedTasksUiEvent.PopBackStack -> _uiEffect.emit(PopBackStack())
			}
		}
	}

	init {
		viewModelScope.launch {
			_uiState.collectLatest {
				// Make sure _taskIdToDelete clears its value when task delete is not visible
				if (!it.taskDeleteVisibilityState)
					if (_taskIdToDelete != null) _taskIdToDelete = null
			}
		}
	}
}
