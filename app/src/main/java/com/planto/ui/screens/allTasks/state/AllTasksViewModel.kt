package com.planto.ui.screens.allTasks.state

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.planto.domain.config.FilterTasksConfig
import com.planto.domain.operation.EnumerateTasksOperation
import com.planto.domain.rules.TaskRules
import com.planto.domain.usecase.ArchiveTaskUseCase
import com.planto.domain.usecase.DeleteTaskUseCase
import com.planto.domain.usecase.FilterSortTasksUseCase
import com.planto.domain.usecase.ObserveCategoriesUseCase
import com.planto.domain.usecase.ObserveTasksUseCase
import com.planto.domain.usecase.SaveCategoryUseCase
import com.planto.domain.usecase.SaveTaskUseCase
import com.planto.domain.usecase.ToggleTaskCompletionUseCase
import com.planto.domain.usecase.ToggleTaskStarUseCase
import com.planto.ui.model.CategoryUiModel
import com.planto.ui.model.SnackbarType
import com.planto.ui.model.task.TaskDateFilter.AllDates
import com.planto.ui.model.task.TaskDateFilter.NoDate
import com.planto.ui.model.task.TaskDateFilter.Overdue
import com.planto.ui.model.task.TaskDateFilter.Past
import com.planto.ui.model.task.TaskDateFilter.Today
import com.planto.ui.model.task.TaskDateFilter.Upcoming
import com.planto.ui.model.task.TaskSectionType
import com.planto.ui.model.task.TaskSectionType.All
import com.planto.ui.model.task.TaskSectionType.Completed
import com.planto.ui.model.task.TaskSectionType.Doing
import com.planto.ui.model.task.TaskSectionUiModel
import com.planto.ui.navigation.NavDest.Task
import com.planto.ui.screens.UiEffect
import com.planto.ui.screens.UiEffect.Navigate
import com.planto.ui.screens.UiEffect.PopBackStack
import com.planto.ui.screens.UiEffect.ShowSnackbar
import com.planto.utils.debugLog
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
	private val enumerateTasks: EnumerateTasksOperation,
	private val archiveTask: ArchiveTaskUseCase,
	private val toggleTaskCompletion: ToggleTaskCompletionUseCase,
	private val toggleTaskStar: ToggleTaskStarUseCase,
	private val deleteTask: DeleteTaskUseCase
) : ViewModel() {

	private val _uiState = MutableStateFlow(AllTasksUiState())
	private val expandedDateSections = MutableStateFlow(
		mapOf(
			Overdue to true, Today to true, Upcoming to true, Past to true, NoDate to true
		)
	)

	val uiState: StateFlow<AllTasksUiState> = combine(
		observeTasks(), observeCategories(), _uiState, expandedDateSections
	) { tasks, categories, state, expandedMap ->
		val nonArchivedTasks = tasks.filter { !it.isArchived }
		val filters = state.filters
		val effectiveDateFilter = filters.dateFilter
		val baseConfig = filters.copy(
			dateFilter = effectiveDateFilter,
			searchText = if (state.searchVisibilityState) filters.searchText else "",
			isArchivedView = false
		)
		debugLog("config : \n$baseConfig")

		val activeTaskCount = enumerateTasks.countTasks(
			nonArchivedTasks, baseConfig.copy(
				selectedStatus = Doing,
				selectedCategoryId = CategoryUiModel.ALL_ID,
				dateFilter = AllDates
			)
		)
		val completedTaskCount = enumerateTasks.countTasks(
			nonArchivedTasks, baseConfig.copy(
				selectedStatus = Completed,
				selectedCategoryId = CategoryUiModel.ALL_ID,
				dateFilter = AllDates
			)
		)

		val filteredTasks = filterAndSortTasks(nonArchivedTasks, baseConfig, state.sortOption)

		val groupedActiveSections = if (effectiveDateFilter == AllDates) {
			val dateFilters = when (filters.selectedStatus) {
				Completed -> listOf(Today, Past, NoDate)
				Doing -> listOf(Overdue, Today, Upcoming, NoDate)
				else -> listOf(Overdue, Today, Upcoming, Past, NoDate)
			}

			dateFilters.map { df ->
				val sectionType = when (df) {
					Overdue -> TaskSectionType.Overdue
					Today -> TaskSectionType.Today
					Upcoming -> TaskSectionType.Upcoming
					Past -> TaskSectionType.Past
					NoDate -> TaskSectionType.NoDate
					else -> when (filters.selectedStatus) {
						Doing -> Doing
						Completed -> Completed
						else -> All
					}
				}
				val sectionTasks = filterAndSortTasks(
					tasks = nonArchivedTasks,
					config = baseConfig.copy(dateFilter = df),
					sortOption = state.sortOption
				)

				TaskSectionUiModel(
					tasks = sectionTasks, type = sectionType, isExpanded = expandedMap[df] ?: true
				)

			}
		} else emptyList()

		state.copy(
			tasks = nonArchivedTasks,
			categories = categories,
			filters = baseConfig,
			groupedActiveSections = groupedActiveSections,
			filteredTasks = filteredTasks,
			totalTaskCount = nonArchivedTasks.size,
			activeTaskCount = activeTaskCount,
			completedTaskCount = completedTaskCount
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
		val dateFilter = filter.dateFilter
		val adjustedFilter =
			when (filter.selectedStatus) {
				Completed if (dateFilter == Overdue || dateFilter == Upcoming) -> {
					filter.copy(dateFilter = AllDates)
				}

				Doing if dateFilter == Past -> {
					filter.copy(dateFilter = AllDates)
				}

				else -> {
					filter
				}
			}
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
					val newStatus = event.status
					val currentFilter = currentState.filters.dateFilter
					val newDateFilter = when (newStatus) {
						Completed if (currentFilter == Overdue || currentFilter == Upcoming) -> AllDates
						Doing if currentFilter == Past -> AllDates
						else -> currentFilter
					}
					currentState.copy(
						filters = currentState.filters.copy(
							selectedStatus = newStatus, dateFilter = newDateFilter
						)
					)
				}

				is AllTasksUiEvent.DateFilterSelected -> _uiState.update {
					it.copy(filters = it.filters.copy(dateFilter = event.dateFilter))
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

				is AllTasksUiEvent.TaskOptionClicked -> _uiState.update {
					it.copy(
						taskOptionVisibilityState = event.visibility, selectedTaskId = event.taskId
					)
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
					saveTask(event.task)
					val task = event.task
					val targetDateFilter = when {
						TaskRules.isNoDate(task) -> NoDate
						TaskRules.isOverdue(task) -> Overdue
						TaskRules.isToday(task) -> Today
						TaskRules.isUpcoming(task) -> Upcoming
						else -> AllDates
					}
					val targetCategoryId = task.categoryId ?: CategoryUiModel.ALL_ID
					_uiState.update {
						it.copy(
							filters = it.filters.copy(
								selectedStatus = All,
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
			taskOptionVisibilityState = false,
			selectedTaskId = null
		)
	}
}
