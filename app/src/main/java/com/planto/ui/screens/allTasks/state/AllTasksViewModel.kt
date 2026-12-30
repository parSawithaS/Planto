package com.planto.ui.screens.allTasks.state

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.planto.domain.other.FilterTasksConfig
import com.planto.domain.other.TaskRules
import com.planto.domain.usecase.ObserveCategoriesUseCase
import com.planto.domain.usecase.SaveCategoryUseCase
import com.planto.domain.usecase.task.entity.ArchiveTaskUseCase
import com.planto.domain.usecase.task.entity.DeleteTaskUseCase
import com.planto.domain.usecase.task.entity.ObserveTasksUseCase
import com.planto.domain.usecase.task.entity.SaveTaskUseCase
import com.planto.domain.usecase.task.entity.ToggleTaskCompletionUseCase
import com.planto.domain.usecase.task.entity.ToggleTaskStarUseCase
import com.planto.domain.usecase.task.nonEntity.AdjustTaskFilterUseCase
import com.planto.domain.usecase.task.nonEntity.FilterSortTasksUseCase
import com.planto.domain.usecase.task.nonEntity.GetGroupedTaskSectionsUseCase
import com.planto.domain.usecase.task.nonEntity.GetTaskCountsUseCase
import com.planto.ui.model.CategoryUiModel
import com.planto.ui.model.SnackbarType
import com.planto.ui.model.task.TaskDateFilter
import com.planto.ui.model.task.TaskDateFilter.AllDates
import com.planto.ui.model.task.TaskDateFilter.NoDate
import com.planto.ui.model.task.TaskDateFilter.Overdue
import com.planto.ui.model.task.TaskDateFilter.Today
import com.planto.ui.model.task.TaskDateFilter.Upcoming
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
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class AllTasksViewModel(
	observeTasks: ObserveTasksUseCase,
	observeCategories: ObserveCategoriesUseCase,
	private val saveTask: SaveTaskUseCase,
	private val saveCategory: SaveCategoryUseCase,
	private val filterAndSortTasks: FilterSortTasksUseCase,
	private val archiveTask: ArchiveTaskUseCase,
	private val toggleTaskCompletion: ToggleTaskCompletionUseCase,
	private val toggleTaskStar: ToggleTaskStarUseCase,
	private val deleteTask: DeleteTaskUseCase,
	private val getGroupedTaskSections: GetGroupedTaskSectionsUseCase,
	private val getTaskCounts: GetTaskCountsUseCase,
	private val adjustTaskFilter: AdjustTaskFilterUseCase
) : ViewModel() {

	private val _uiState = MutableStateFlow(AllTasksUiState())
	private val expandedDateSections = MutableStateFlow(
		mapOf(
			Overdue to true,
			Today to true,
			Upcoming to true,
			NoDate to true,
			TaskDateFilter.Past to true,
			AllDates to true
		)
	)

	val uiState: StateFlow<AllTasksUiState> = combine(
		observeTasks(), observeCategories(), _uiState, expandedDateSections
	) { tasks, categories, state, expandedMap ->
		val nonArchivedTasks = tasks.filter { !it.isArchived }
		val filters = state.filters
		val baseConfig = filters.copy(
			searchText = if (state.searchVisibilityState) filters.searchText else "",
			isArchivedView = false
		)

		val taskCounts = getTaskCounts(nonArchivedTasks, baseConfig)
		val filteredTasks = filterAndSortTasks(nonArchivedTasks, baseConfig, state.sortOption)
		val groupedActiveSections = getGroupedTaskSections(
			tasks = nonArchivedTasks,
			baseConfig = baseConfig,
			sortOption = state.sortOption,
			expandedMap = expandedMap
		)

		state.copy(
			tasks = nonArchivedTasks,
			categories = categories,
			filters = baseConfig,
			groupedActiveSections = groupedActiveSections,
			filteredTasks = filteredTasks,
			totalTaskCount = taskCounts.total,
			activeTaskCount = taskCounts.active,
			completedTaskCount = taskCounts.completed
		)
	}.stateIn(
		viewModelScope, SharingStarted.WhileSubscribed(5000), AllTasksUiState()
	)

	private val _uiEffect = MutableSharedFlow<UiEffect>()
	val uiEffect: SharedFlow<UiEffect> = _uiEffect.asSharedFlow()

	private var isInitialFilterApplied = false

	fun setInitialFilters(filter: FilterTasksConfig) {
		if (isInitialFilterApplied) return
		isInitialFilterApplied = true
		val adjustedFilter = adjustTaskFilter(filter)
		_uiState.update {
			it.copy(
				filters = adjustedFilter
			)
		}
	}

	fun onEvent(event: AllTasksUiEvent) {
		viewModelScope.launch {
			when (event) {
				is AllTasksUiEvent.StatusSelected -> _uiState.update { currentState ->
					val newFilter = adjustTaskFilter(
						currentState.filters.copy(selectedStatus = event.status)
					)
					currentState.copy(filters = newFilter)
				}

				is AllTasksUiEvent.DateFilterSelected -> _uiState.update { currentState ->
					val newFilter = adjustTaskFilter(
						currentState.filters.copy(dateFilter = event.dateFilter)
					)
					currentState.copy(filters = newFilter)
				}

				is AllTasksUiEvent.CategorySelected -> _uiState.update {
					it.copy(
						filters = it.filters.copy(
							selectedCategoryId = event.categoryId ?: CategoryUiModel.ALL_ID
						)
					)
				}

				AllTasksUiEvent.ClearFiltersClicked -> _uiState.update {
					it.copy(
						filters = it.filters.copy(
							selectedCategoryId = CategoryUiModel.ALL_ID,
							dateFilter = AllDates,
							searchText = ""
						), searchVisibilityState = false
					)
				}

				is AllTasksUiEvent.SortOptionSelected -> _uiState.update {
					it.copy(sortOption = event.sortOption)
				}

				is AllTasksUiEvent.DateSectionToggled -> {
					expandedDateSections.update { current ->
						val isExpanded = current[event.dateFilter] ?: true
						current.toMutableMap().apply { put(event.dateFilter, !isExpanded) }
					}
				}

				is AllTasksUiEvent.TaskCompletionToggled -> {
					event.taskId?.let { toggleTaskCompletion(it) }
				}

				is AllTasksUiEvent.TaskStarToggled -> {
					event.taskId?.let { toggleTaskStar(it) }
				}

				is AllTasksUiEvent.AddCategoryClicked -> _uiState.update {
					it.copy(addCategoryVisibilityState = event.visibility)
				}

				is AllTasksUiEvent.AddTaskClicked -> _uiState.update {
					it.copy(addTaskVisibilityState = event.visibility)
				}

				is AllTasksUiEvent.TaskClicked -> {
					event.taskId?.let { _uiEffect.emit(Navigate(Task(it))) }
				}

				is AllTasksUiEvent.TaskDeleteClicked -> _uiState.update {
					it.copy(taskDeleteVisibilityState = event.visibility)
				}

				is AllTasksUiEvent.TaskArchiveClicked -> {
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

				is AllTasksUiEvent.AddTask -> {
					_uiState.update { it.copy(addTaskVisibilityState = false) }
					_uiEffect.emit(ShowSnackbar(snackbarType = SnackbarType.TaskAdded))
					saveTask(event.task)
					val task = event.task
					val targetDateFilter = when {
						TaskRules.isNoDate(task) -> NoDate
						TaskRules.isOverdue(task) -> Overdue
						TaskRules.isToday(task) -> Today
						TaskRules.isUpcoming(task) -> Upcoming
						else -> AllDates
					}
					val targetCategoryId = task.category?.id ?: CategoryUiModel.ALL_ID
					_uiState.update {
						it.copy(
							filters = it.filters.copy(
								selectedStatus = TaskStatusFilter.All,
								selectedCategoryId = targetCategoryId,
								dateFilter = targetDateFilter
							)
						)
					}
				}

				is AllTasksUiEvent.AddCategory -> {
					_uiState.update { it.copy(addCategoryVisibilityState = false) }
					val id = saveCategory(event.category)
					_uiState.update { it.copy(filters = it.filters.copy(selectedCategoryId = id)) }
				}

				AllTasksUiEvent.DeleteTask -> {
					val taskId = _uiState.value.selectedTaskId
					if (taskId != null) {
						deleteTask(taskId)
						_uiEffect.emit(ShowSnackbar(SnackbarType.TaskDeleted))
					}
					dismissTaskOption()
				}

				is AllTasksUiEvent.ConfirmDeleteWithScope -> {
					val taskId = _uiState.value.selectedTaskId
					if (taskId != null) {
						deleteTask(taskId, event.scope)
						_uiEffect.emit(ShowSnackbar(SnackbarType.TaskDeleted))
					}
					dismissTaskOption()
				}

				is AllTasksUiEvent.SearchClicked -> _uiState.update {
					it.copy(
						searchVisibilityState = event.visibility,
						filters = it.filters.copy(searchText = if (!event.visibility) "" else it.filters.searchText),
					)
				}

				is AllTasksUiEvent.SearchTextChanged -> _uiState.update {
					it.copy(filters = it.filters.copy(searchText = event.text))
				}

				is AllTasksUiEvent.SortOptionClicked -> _uiState.update {
					it.copy(sortOptionVisibilityState = event.visibility)
				}

				is AllTasksUiEvent.TaskSectionOptionClicked -> _uiState.update {
					it.copy(visibleTaskOptionMenu = event.section)
				}

				is AllTasksUiEvent.ArchiveAllCompletedOfSection -> {
					event.section?.tasks?.forEach {
						if (it.isCompleted) archiveTask(it.id, true)
					}
				}

				is AllTasksUiEvent.ArchiveAllOfSection -> {
					event.section?.tasks?.forEach { archiveTask(it.id, true) }
				}

				is AllTasksUiEvent.DeleteAllCompletedOfSection -> {
					event.section?.tasks?.forEach {
						if (it.isCompleted) deleteTask(it.id)
					}
				}

				is AllTasksUiEvent.DeleteAllOfSection -> {
					event.section?.tasks?.forEach { deleteTask(it.id) }
				}

				is AllTasksUiEvent.NavigationRequest -> {
					event.destination?.let { _uiEffect.emit(Navigate(it)) }
				}

				AllTasksUiEvent.PopBackStack -> _uiEffect.emit(PopBackStack())
			}
		}
	}

	private fun dismissTaskOption() = _uiState.update {
		it.copy(
			taskDeleteVisibilityState = false,
			selectedTaskId = null
		)
	}
}
