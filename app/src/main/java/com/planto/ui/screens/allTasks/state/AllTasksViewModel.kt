package com.planto.ui.screens.allTasks.state

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.planto.domain.usecase.ArchiveTaskUseCase
import com.planto.domain.usecase.DeleteTaskUseCase
import com.planto.domain.usecase.FilterAndSortTasksUseCase
import com.planto.domain.usecase.ObserveCategoriesUseCase
import com.planto.domain.usecase.ObserveTasksUseCase
import com.planto.domain.usecase.SaveCategoryUseCase
import com.planto.domain.usecase.SaveTaskUseCase
import com.planto.domain.usecase.ToggleTaskCompletionUseCase
import com.planto.domain.usecase.ToggleTaskStarUseCase
import com.planto.ui.model.CategoryUiModel
import com.planto.ui.model.SnackbarType
import com.planto.ui.model.task.TaskSectionType
import com.planto.ui.model.task.TaskSectionType.Completed
import com.planto.ui.model.task.TaskSectionType.Doing
import com.planto.ui.model.task.TaskSectionUiModel
import com.planto.ui.model.task.TaskUiModel
import com.planto.ui.navigation.NavDest
import com.planto.ui.navigation.NavDest.*
import com.planto.ui.screens.UiEffect
import com.planto.ui.screens.UiEffect.*
import com.planto.ui.screens.allTasks.state.AllTasksUiEvent.AddCategory
import com.planto.ui.screens.allTasks.state.AllTasksUiEvent.AddCategoryClicked
import com.planto.ui.screens.allTasks.state.AllTasksUiEvent.AddTask
import com.planto.ui.screens.allTasks.state.AllTasksUiEvent.AddTaskClicked
import com.planto.ui.screens.allTasks.state.AllTasksUiEvent.ArchivedCategorySelected
import com.planto.ui.screens.allTasks.state.AllTasksUiEvent.ArchivedClicked
import com.planto.ui.screens.allTasks.state.AllTasksUiEvent.ArchivedSearchTextChanged
import com.planto.ui.screens.allTasks.state.AllTasksUiEvent.CategorySelected
import com.planto.ui.screens.allTasks.state.AllTasksUiEvent.DeleteTask
import com.planto.ui.screens.allTasks.state.AllTasksUiEvent.NavigationRequest
import com.planto.ui.screens.allTasks.state.AllTasksUiEvent.SearchClicked
import com.planto.ui.screens.allTasks.state.AllTasksUiEvent.SearchTextChanged
import com.planto.ui.screens.allTasks.state.AllTasksUiEvent.SectionToggled
import com.planto.ui.screens.allTasks.state.AllTasksUiEvent.TaskArchiveClicked
import com.planto.ui.screens.allTasks.state.AllTasksUiEvent.TaskClicked
import com.planto.ui.screens.allTasks.state.AllTasksUiEvent.TaskCompletionToggled
import com.planto.ui.screens.allTasks.state.AllTasksUiEvent.TaskDeleteClicked
import com.planto.ui.screens.allTasks.state.AllTasksUiEvent.TaskOptionClicked
import com.planto.ui.screens.allTasks.state.AllTasksUiEvent.TaskStarToggled
import com.planto.utils.getSortOption
import com.planto.utils.updateTasks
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

class AllTasksViewModel(
	observeTasks: ObserveTasksUseCase,
	observeCategories: ObserveCategoriesUseCase,
	private val saveTask: SaveTaskUseCase,
	private val saveCategory: SaveCategoryUseCase,
	private val filterAndSortTasks: FilterAndSortTasksUseCase,
	private val archiveTask: ArchiveTaskUseCase,
	private val toggleTaskCompletion: ToggleTaskCompletionUseCase,
	private val toggleTaskStar: ToggleTaskStarUseCase,
	private val deleteTask: DeleteTaskUseCase
) : ViewModel() {

	private val _uiState = MutableStateFlow(AllTasksUiState())
	val uiState: StateFlow<AllTasksUiState> = combine(
		observeTasks(), observeCategories(), _uiState
	) { tasks, categories, state ->
		val doingSort = state.sections.getSortOption(Doing)
		val completedSort = state.sections.getSortOption(Completed)

		val archivedDoingSort = state.archivedSections.getSortOption(Doing)
		val archivedCompletedSort = state.archivedSections.getSortOption(Completed)

		val activeFiltered = filterAndSortTasks(
			tasks,
			Doing,
			state.selectedCategoryId,
			null,
			doingSort,
			state.searchText,
			state.searchVisibilityState
		)
		val activeCompletedFiltered = filterAndSortTasks(
			tasks,
			Completed,
			state.selectedCategoryId,
			null,
			completedSort,
			state.searchText,
			state.searchVisibilityState
		)

		val archivedFiltered = filterAndSortTasks(
			tasks,
			Doing,
			state.archivedSelectedCategoryId,
			null,
			archivedDoingSort,
			state.archivedSearchText,
			true,
			true
		)
		val archivedCompletedFiltered = filterAndSortTasks(
			tasks,
			Completed,
			state.archivedSelectedCategoryId,
			null,
			archivedCompletedSort,
			state.archivedSearchText,
			true,
			true
		)

		state.copy(
			tasks = tasks,
			categories = categories,
			sections = state.sections.updateTasks(activeFiltered, activeCompletedFiltered),
			archivedSections = state.archivedSections.updateTasks(
				archivedFiltered,
				archivedCompletedFiltered
			),
			totalTaskCount = tasks.count { !it.isArchived },
			completedTaskCount = tasks.count { it.isCompleted && !it.isArchived })
	}.stateIn(
		viewModelScope, SharingStarted.WhileSubscribed(5000), AllTasksUiState()
	)

	private val _uiEffect = MutableSharedFlow<UiEffect>()
	val uiEffect: SharedFlow<UiEffect> = _uiEffect.asSharedFlow()

	fun onEvent(event: AllTasksUiEvent) {
		viewModelScope.launch {
			when (event) {
				is CategorySelected -> _uiState.update {
					it.copy(selectedCategoryId = event.categoryId ?: CategoryUiModel.ALL_ID)
				}

				is ArchivedCategorySelected -> _uiState.update {
					it.copy(archivedSelectedCategoryId = event.categoryId ?: CategoryUiModel.ALL_ID)
				}

				is SectionToggled -> _uiState.update { state ->
					val sections =
						(if (state.archivedTasksVisibilityState) state.archivedSections else state.sections).map {
							if (it.type == event.section) it.copy(isExpanded = !it.isExpanded) else it
						}
					if (state.archivedTasksVisibilityState) state.copy(archivedSections = sections)
					else state.copy(sections = sections)
				}

				is TaskCompletionToggled -> {
					event.taskId?.let { toggleTaskCompletion(it) }
				}

				is TaskStarToggled -> {
					event.taskId?.let { toggleTaskStar(it) }
				}

				is NavigationRequest -> {
					event.destination?.let { _uiEffect.emit(Navigate(it)) }
				}

				is AddCategoryClicked -> _uiState.update {
					it.copy(addCategoryVisibilityState = event.visibility)
				}

				is SearchClicked -> _uiState.update {
					it.copy(
						searchVisibilityState = event.visibility,
						searchText = if (!event.visibility) "" else it.searchText
					)
				}

				ArchivedClicked -> _uiEffect.emit(Navigate(NavDest.ArchivedTasks))

				is AddTaskClicked -> _uiState.update {
					it.copy(addTaskVisibilityState = event.visibility)
				}

				is TaskClicked -> {
					event.taskId?.let { _uiEffect.emit(Navigate(Task(it))) }
				}

				is TaskDeleteClicked -> _uiState.update {
					it.copy(taskDeleteVisibilityState = event.visibility)
				}

				is TaskOptionClicked -> _uiState.update {
					it.copy(
						taskOptionVisibilityState = event.visibility,
						selectedTaskId = event.taskId
					)
				}

				is TaskArchiveClicked -> {
					val taskId = _uiState.value.selectedTaskId
					if (taskId != null) {
						archiveTask(taskId, event.archived)
						val snackbarType =
							if (event.archived) SnackbarType.TaskArchived else SnackbarType.TaskUnarchived
						val reverseArchivedState = !event.archived
						_uiEffect.emit(
							ShowSnackbar(
								snackbarType = snackbarType, action = {
									viewModelScope.launch {
										archiveTask(taskId, reverseArchivedState)
									}
								})
						)
					}
					dismissTaskOption()
				}

				is AddTask -> {
					_uiState.update { it.copy(addTaskVisibilityState = false) }
					saveTask(event.task)
				}

				is AddCategory -> {
					_uiState.update { it.copy(addCategoryVisibilityState = false) }
					val id = saveCategory(event.category)
					_uiState.update { it.copy(selectedCategoryId = id) }
				}

				DeleteTask -> {
					val taskId = _uiState.value.selectedTaskId
					if (taskId != null) {
						deleteTask(taskId)
						_uiEffect.emit(ShowSnackbar(SnackbarType.TaskDeleted))
					}
					dismissTaskOption()
				}

				is SearchTextChanged -> _uiState.update {
					it.copy(searchText = event.text)
				}

				is ArchivedSearchTextChanged -> _uiState.update {
					it.copy(archivedSearchText = event.text)
				}

				AllTasksUiEvent.PopBackStack -> _uiEffect.emit(PopBackStack())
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

	fun archivedScreenVisibilityChanged(visibility: Boolean) = _uiState.update {
		it.copy(archivedTasksVisibilityState = visibility)
	}
}
