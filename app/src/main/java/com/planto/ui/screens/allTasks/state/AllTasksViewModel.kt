package com.planto.ui.screens.allTasks.state

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.planto.domain.config.AllTasksScreenFilterConfig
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
import com.planto.ui.model.task.TaskDateFilter
import com.planto.ui.model.task.TaskSectionType
import com.planto.ui.navigation.NavDest
import com.planto.ui.screens.UiEffect
import com.planto.utils.getSortOption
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
	private val deleteTask: DeleteTaskUseCase
) : ViewModel() {

	private val _uiState = MutableStateFlow(AllTasksUiState())
	private val expandedDateSections = MutableStateFlow<Map<TaskDateFilter, Boolean>>(
		mapOf(
			TaskDateFilter.Overdue to true,
			TaskDateFilter.Today to true,
			TaskDateFilter.Upcoming to true,
			TaskDateFilter.Past to true,
			TaskDateFilter.NoDate to true
		)
	)

	val uiState: StateFlow<AllTasksUiState> = combine(
		observeTasks(), observeCategories(), _uiState, expandedDateSections
	) { tasks, categories, state, expandedMap ->
		val nonArchivedTasks = tasks.filter { !it.isArchived }

		val filteredBySearchAndCategory = filterAndSortTasks(
			tasks = nonArchivedTasks,
			sectionType = state.filters.selectedStatus,
			selectedCategoryId = state.filters.selectedCategoryId,
			dateFilter = state.filters.selectedDateFilter,
			sortOption = state.filters.sortOption,
			searchText = state.filters.searchText
		)

		val dateFilterTypes = if (state.filters.selectedStatus == TaskSectionType.Completed) {
			listOf(
				TaskDateFilter.Today to TaskSectionType.Today,
				TaskDateFilter.Past to TaskSectionType.Past,
				TaskDateFilter.NoDate to TaskSectionType.NoDate
			)
		} else {
			listOf(
				TaskDateFilter.Overdue to TaskSectionType.Overdue,
				TaskDateFilter.Today to TaskSectionType.Today,
				TaskDateFilter.Upcoming to TaskSectionType.Upcoming,
				TaskDateFilter.NoDate to TaskSectionType.NoDate
			)
		}

		val groupedSections =
			if (state.filters.selectedDateFilter == TaskDateFilter.AllDates) {
				dateFilterTypes.map { (df, sectionType) ->
					val groupTasks = filterAndSortTasks(
						tasks = nonArchivedTasks,
						sectionType = state.filters.selectedStatus,
						selectedCategoryId = state.filters.selectedCategoryId,
						dateFilter = df,
						sortOption = state.filters.sortOption,
						searchText = state.filters.searchText
					)
					com.planto.ui.model.task.TaskSectionUiModel(
						tasks = groupTasks,
						type = sectionType,
						isExpanded = expandedMap[df] ?: true
					)
				}
			} else {
				emptyList()
			}

		// Calculate archived tasks sections
		val archivedDoingSort = state.archivedSections.getSortOption(TaskSectionType.Doing)
		val archivedCompletedSort = state.archivedSections.getSortOption(TaskSectionType.Completed)

		val archivedFilteredDoing = filterAndSortTasks(
			tasks = tasks,
			sectionType = TaskSectionType.Doing,
			selectedCategoryId = state.filters.archivedSelectedCategoryId,
			sortOption = archivedDoingSort,
			searchText = state.archivedSearchText,
			isArchivedView = true
		)
		val archivedFilteredCompleted = filterAndSortTasks(
			tasks = tasks,
			sectionType = TaskSectionType.Completed,
			selectedCategoryId = state.filters.archivedSelectedCategoryId,
			sortOption = archivedCompletedSort,
			searchText = state.archivedSearchText,
			isArchivedView = true
		)

		val archivedDoingExpanded =
			state.archivedSections.find { it.type == TaskSectionType.Doing }?.isExpanded ?: true
		val archivedCompletedExpanded =
			state.archivedSections.find { it.type == TaskSectionType.Completed }?.isExpanded ?: true

		val updatedArchivedSections = listOf(
			com.planto.ui.model.task.TaskSectionUiModel(
				tasks = archivedFilteredDoing,
				type = TaskSectionType.Doing,
				isExpanded = archivedDoingExpanded
			),
			com.planto.ui.model.task.TaskSectionUiModel(
				tasks = archivedFilteredCompleted,
				type = TaskSectionType.Completed,
				isExpanded = archivedCompletedExpanded
			)
		)

		val activeCount = nonArchivedTasks.count { !it.isCompleted }
		val completedCount = nonArchivedTasks.count { it.isCompleted }

		state.copy(
			tasks = tasks,
			categories = categories,
			groupedActiveSections = groupedSections,
			filteredTasks = filteredBySearchAndCategory,
			archivedSections = updatedArchivedSections,
			totalTaskCount = nonArchivedTasks.size,
			activeTaskCount = activeCount,
			completedTaskCount = completedCount
		)
	}.stateIn(
		viewModelScope, SharingStarted.WhileSubscribed(5000), AllTasksUiState()
	)

	private val _uiEffect = MutableSharedFlow<UiEffect>()
	val uiEffect: SharedFlow<UiEffect> = _uiEffect.asSharedFlow()

	private var isInitialFilterApplied = false

	fun setInitialFilters(filter: AllTasksScreenFilterConfig) {
		if (isInitialFilterApplied) return
		isInitialFilterApplied = true
		val adjustedFilter =
			if (filter.selectedStatus == TaskSectionType.Completed && (filter.selectedDateFilter == TaskDateFilter.Overdue || filter.selectedDateFilter == TaskDateFilter.Upcoming)) {
				filter.copy(selectedDateFilter = TaskDateFilter.AllDates)
			} else if (filter.selectedStatus == TaskSectionType.Doing && filter.selectedDateFilter == TaskDateFilter.Past) {
				filter.copy(selectedDateFilter = TaskDateFilter.AllDates)
			} else {
				filter
			}
		_uiState.update {
			it.copy(
				filters = adjustedFilter
			)
		}
	}

	fun archivedScreenVisibilityChanged(visibility: Boolean) = _uiState.update {
		it.copy(archivedTasksVisibilityState = visibility)
	}

	fun onEvent(event: AllTasksUiEvent) {
		viewModelScope.launch {
			when (event) {
				is AllTasksUiEvent.StatusSelected -> _uiState.update { currentState ->
					val newStatus = event.status
					val currentFilter = currentState.filters.selectedDateFilter
					val newDateFilter = when {
						newStatus == TaskSectionType.Completed && (currentFilter == TaskDateFilter.Overdue || currentFilter == TaskDateFilter.Upcoming) -> TaskDateFilter.AllDates
						newStatus == TaskSectionType.Doing && currentFilter == TaskDateFilter.Past -> TaskDateFilter.AllDates
						else -> currentFilter
					}
					currentState.copy(
						filters = currentState.filters.copy(
							selectedStatus = newStatus,
							selectedDateFilter = newDateFilter
						)
					)
				}

				is AllTasksUiEvent.DateFilterSelected -> _uiState.update {
					it.copy(filters = it.filters.copy(selectedDateFilter = event.dateFilter))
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
							selectedDateFilter = TaskDateFilter.AllDates,
							searchText = ""
						),
						searchVisibilityState = false
					)
				}

				is AllTasksUiEvent.ArchivedCategorySelected -> _uiState.update {
					it.copy(
						filters = it.filters.copy(
							archivedSelectedCategoryId = event.categoryId ?: CategoryUiModel.ALL_ID
						)
					)
				}

				is AllTasksUiEvent.SortOptionSelected -> _uiState.update {
					it.copy(filters = it.filters.copy(sortOption = event.sortOption))
				}

				is AllTasksUiEvent.DateSectionToggled -> {
					expandedDateSections.update { current ->
						val isExpanded = current[event.dateFilter] ?: true
						current.toMutableMap().apply { put(event.dateFilter, !isExpanded) }
					}
				}

				is AllTasksUiEvent.SectionToggled -> _uiState.update { state ->
					val sections = state.archivedSections.map {
						if (it.type == event.section) it.copy(isExpanded = !it.isExpanded) else it
					}
					state.copy(archivedSections = sections)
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
					event.taskId?.let { _uiEffect.emit(UiEffect.Navigate(NavDest.Task(it))) }
				}

				is AllTasksUiEvent.TaskOptionClicked -> _uiState.update {
					it.copy(
						taskOptionVisibilityState = event.visibility,
						selectedTaskId = event.taskId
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
							UiEffect.ShowSnackbar(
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
					val now = com.planto.utils.date.SimpleDate.now.stripTimeDetails()
					val due = task.dueDate
					val targetDateFilter = when {
						due == null || due.isDateNone() -> TaskDateFilter.NoDate
						due.stripTimeDetails().isBefore(now) -> TaskDateFilter.Overdue
						due.stripTimeDetails() == now -> TaskDateFilter.Today
						else -> TaskDateFilter.Upcoming
					}
					val targetCategoryId = task.categoryId ?: CategoryUiModel.ALL_ID
					_uiState.update {
						it.copy(
							filters = it.filters.copy(
								selectedStatus = TaskSectionType.Doing,
								selectedCategoryId = targetCategoryId,
								selectedDateFilter = targetDateFilter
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
						_uiEffect.emit(UiEffect.ShowSnackbar(SnackbarType.TaskDeleted))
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

				is AllTasksUiEvent.ArchivedSearchTextChanged -> _uiState.update {
					it.copy(archivedSearchText = event.text)
				}

				is AllTasksUiEvent.SortOptionClicked -> _uiState.update {
					it.copy(sortOptionVisibilityState = event.visibility)
				}

				AllTasksUiEvent.ArchivedClicked -> _uiEffect.emit(UiEffect.Navigate(NavDest.ArchivedTasks))

				is AllTasksUiEvent.NavigationRequest -> {
					event.destination?.let { _uiEffect.emit(UiEffect.Navigate(it)) }
				}

				AllTasksUiEvent.PopBackStack -> _uiEffect.emit(UiEffect.PopBackStack())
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
