package com.planto.ui.screens.homeScreen.state

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.planto.data.mapper.CategoryMapper.toEntity
import com.planto.data.mapper.TaskMapper.toEntity
import com.planto.data.repository.interfaces.ICategoryRepository
import com.planto.data.repository.interfaces.ITaskRepository
import com.planto.domain.usecase.ArchiveTaskUseCase
import com.planto.domain.usecase.DeleteTaskUseCase
import com.planto.domain.usecase.FilterAndSortTasksUseCase
import com.planto.domain.usecase.ObserveHomeTasksUseCase
import com.planto.domain.usecase.ToggleTaskCompletionUseCase
import com.planto.domain.usecase.ToggleTaskStarUseCase
import com.planto.ui.model.CategoryUiModel
import com.planto.ui.model.SnackbarType
import com.planto.ui.model.task.TaskSectionType.Completed
import com.planto.ui.model.task.TaskSectionType.Doing
import com.planto.ui.model.task.TaskSectionUiModel
import com.planto.ui.model.task.TaskUiModel
import com.planto.ui.navigation.NavDest
import com.planto.ui.screens.homeScreen.state.HomeUiEvent.*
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

class HomeViewModel(
	private val taskRepo: ITaskRepository,
	private val categoryRepo: ICategoryRepository,
	private val observeHomeTasks: ObserveHomeTasksUseCase = ObserveHomeTasksUseCase(taskRepo, categoryRepo),
	private val filterAndSortTasks: FilterAndSortTasksUseCase = FilterAndSortTasksUseCase(),
	private val archiveTaskUseCase: ArchiveTaskUseCase = ArchiveTaskUseCase(taskRepo),
	private val toggleTaskCompletionUseCase: ToggleTaskCompletionUseCase = ToggleTaskCompletionUseCase(taskRepo),
	private val toggleTaskStarUseCase: ToggleTaskStarUseCase = ToggleTaskStarUseCase(taskRepo),
	private val deleteTaskUseCase: DeleteTaskUseCase = DeleteTaskUseCase(taskRepo)
) : ViewModel() {

	private val _uiState = MutableStateFlow(HomeUiState())
	val uiState: StateFlow<HomeUiState> = combine(
		observeHomeTasks(),
		_uiState
	) { (tasks, categories), state ->
		val doingSort = state.sections.firstOrNull { it.type == Doing }?.sortOption ?: Doing.defaultSortOption()
		val completedSort = state.sections.firstOrNull { it.type == Completed }?.sortOption ?: Completed.defaultSortOption()

		val archivedDoingSort = state.archivedSections.firstOrNull { it.type == Doing }?.sortOption ?: Doing.defaultSortOption()
		val archivedCompletedSort = state.archivedSections.firstOrNull { it.type == Completed }?.sortOption ?: Completed.defaultSortOption()

		val activeFiltered = filterAndSortTasks(
			tasks, Doing, state.selectedCategoryId, state.searchText, state.searchVisibilityState,
			doingSort, false
		)
		val activeCompletedFiltered = filterAndSortTasks(
			tasks, Completed, state.selectedCategoryId, state.searchText, state.searchVisibilityState,
			completedSort, false
		)

		val archivedFiltered = filterAndSortTasks(
			tasks, Doing, state.archivedSelectedCategoryId, state.archivedSearchText, true,
			archivedDoingSort, true
		)
		val archivedCompletedFiltered = filterAndSortTasks(
			tasks, Completed, state.archivedSelectedCategoryId, state.archivedSearchText, true,
			archivedCompletedSort, true
		)

		state.copy(
			tasks = tasks,
			categories = categories,
			sections = state.sections.updateTasks(activeFiltered, activeCompletedFiltered),
			archivedSections = state.archivedSections.updateTasks(archivedFiltered, archivedCompletedFiltered),
			totalTaskCount = tasks.count { !it.isArchived },
			completedTaskCount = tasks.count { it.isCompleted && !it.isArchived }
		)
	}.stateIn(
		viewModelScope, SharingStarted.WhileSubscribed(5000), HomeUiState()
	)

	private val _uiEffect = MutableSharedFlow<HomeUiEffect>()
	val uiEffect: SharedFlow<HomeUiEffect> = _uiEffect.asSharedFlow()

	fun onEvent(event: HomeUiEvent) {
		viewModelScope.launch {
			when (event) {
				is CategorySelected -> _uiState.update {
					it.copy(selectedCategoryId = event.categoryId ?: CategoryUiModel.ALL_ID)
				}

				is ArchivedCategorySelected -> _uiState.update {
					it.copy(archivedSelectedCategoryId = event.categoryId ?: CategoryUiModel.ALL_ID)
				}

				is SectionToggled -> _uiState.update { state ->
					val sections = (if (state.archivedTasksVisibilityState) state.archivedSections else state.sections).map {
						if (it.type == event.section) it.copy(isExpanded = !it.isExpanded) else it
					}
					if (state.archivedTasksVisibilityState) state.copy(archivedSections = sections)
					else state.copy(sections = sections)
				}

				is TaskCompletionToggled -> {
					event.taskId?.let { toggleTaskCompletionUseCase(it) }
				}

				is TaskStarToggled -> {
					event.taskId?.let { toggleTaskStarUseCase(it) }
				}

				is NavigationRequest -> {
					event.destination?.let { _uiEffect.emit(HomeUiEffect.Navigate(it)) }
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

				is ArchivedClicked -> _uiState.update {
					it.copy(archivedTasksVisibilityState = event.visibility)
				}

				is AddTaskClicked -> _uiState.update {
					it.copy(addTaskVisibilityState = event.visibility)
				}

				is TaskClicked -> {
					event.taskId?.let { _uiEffect.emit(HomeUiEffect.Navigate(NavDest.Task(it))) }
				}

				is TaskDeleteClicked -> _uiState.update {
					it.copy(taskDeleteVisibilityState = event.visibility)
				}

				is TaskOptionClicked -> _uiState.update {
					it.copy(taskOptionVisibilityState = event.visibility, selectedTaskId = event.taskId)
				}

				is TaskArchiveClicked -> {
					val taskId = _uiState.value.selectedTaskId
					if (taskId != null) {
						archiveTaskUseCase(taskId, event.archived)
						val snackbarType = if (event.archived) SnackbarType.TaskArchived else SnackbarType.TaskUnarchived
						val reverseArchivedState = !event.archived
						_uiEffect.emit(
							HomeUiEffect.ShowSnackbar(
								snackbarType = snackbarType,
								action = {
									viewModelScope.launch {
										archiveTaskUseCase(taskId, reverseArchivedState)
									}
								}
							)
						)
					}
					dismissTaskOption()
				}

				is AddTask -> {
					_uiState.update { it.copy(addTaskVisibilityState = false) }
					val taskEntity = event.task.toEntity()
					taskRepo.add(taskEntity)
				}

				is AddCategory -> {
					_uiState.update { it.copy(addCategoryVisibilityState = false) }
					val categoryEntity = event.category.toEntity()
					val id = categoryRepo.add(categoryEntity)
					_uiState.update { it.copy(selectedCategoryId = id.toInt()) }
				}

				DeleteTask -> {
					val taskId = _uiState.value.selectedTaskId
					if (taskId != null) {
						deleteTaskUseCase(taskId)
						_uiEffect.emit(HomeUiEffect.ShowSnackbar(SnackbarType.TaskDeleted))
					}
					dismissTaskOption()
				}

				is SearchTextChanged -> _uiState.update {
					it.copy(searchText = event.text)
				}

				is ArchivedSearchTextChanged -> _uiState.update {
					it.copy(archivedSearchText = event.text)
				}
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

	private fun List<TaskSectionUiModel>.updateTasks(doing: List<TaskUiModel>, completed: List<TaskUiModel>) = map { section ->
		when (section.type) {
			Doing -> section.copy(tasks = doing)
			Completed -> section.copy(tasks = completed)
		}
	}
}
