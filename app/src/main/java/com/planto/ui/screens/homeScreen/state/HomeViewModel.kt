package com.planto.ui.screens.homeScreen.state

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.planto.domain.config.FilterTasksConfig
import com.planto.domain.operation.EnumerateTasksOperation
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
import com.planto.ui.model.task.TaskSectionType.RecentlyCompleted
import com.planto.ui.model.task.TaskSectionType.Today
import com.planto.ui.model.task.TaskSectionType.Upcoming
import com.planto.ui.navigation.NavDest.AllTasks
import com.planto.ui.navigation.NavDest.ArchivedTasks
import com.planto.ui.navigation.NavDest.Task
import com.planto.ui.screens.UiEffect
import com.planto.ui.screens.UiEffect.Navigate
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

class HomeViewModel(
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


	private val _uiState = MutableStateFlow(HomeUiState())
	val uiState: StateFlow<HomeUiState> = combine(
		observeTasks(), observeCategories(), _uiState
	) { tasks, categories, state ->
		val nonArchivedTasks = tasks.filter { !it.isArchived }
		val searchText = if (state.searchVisibilityState) state.searchText else ""
		val baseFilterConfig = FilterTasksConfig(
			selectedStatus = TaskSectionType.All,
			searchText = searchText,
			selectedCategoryId = state.selectedCategoryId,
			dateFilter = state.selectedDateFilter,
			maxCount = HOME_SECTION_MAX_COUNT
		)

		val todayTasks = filterAndSortTasks(
			nonArchivedTasks,
			baseFilterConfig.copy(dateFilter = TaskDateFilter.Today)
		)
		val upcomingTasks = filterAndSortTasks(
			nonArchivedTasks,
			baseFilterConfig.copy(dateFilter = TaskDateFilter.Upcoming)
		)
		val recentlyCompleted = filterAndSortTasks(
			nonArchivedTasks,
			baseFilterConfig.copy(
				selectedStatus = TaskSectionType.Completed,
				dateFilter = TaskDateFilter.RecentlyCompleted
			)
		)
		val noDateTasks = filterAndSortTasks(
			nonArchivedTasks,
			baseFilterConfig.copy(dateFilter = TaskDateFilter.NoDate)
		)
		val overdueTasks = filterAndSortTasks(
			nonArchivedTasks,
			baseFilterConfig.copy(dateFilter = TaskDateFilter.Overdue)
		)

		// The numbers shown in task summary grid are only for active tasks (except "RecentlyCompleted")
		val allCount = enumerateTasks.countTasks(
			nonArchivedTasks,
			FilterTasksConfig(
				selectedStatus = TaskSectionType.All,
				dateFilter = TaskDateFilter.AllDates
			)
		)
		val noDateCount = enumerateTasks.countTasks(
			nonArchivedTasks,
			FilterTasksConfig(
				selectedStatus = TaskSectionType.All,
				dateFilter = TaskDateFilter.NoDate
			)
		)
		val todayCount = enumerateTasks.countTasks(
			nonArchivedTasks,
			FilterTasksConfig(
				selectedStatus = TaskSectionType.All,
				dateFilter = TaskDateFilter.Today
			)
		)
		val upcomingCount = enumerateTasks.countTasks(
			nonArchivedTasks,
			FilterTasksConfig(
				selectedStatus = TaskSectionType.Doing,
				dateFilter = TaskDateFilter.Upcoming
			)
		)
		val overdueCount = enumerateTasks.countTasks(
			nonArchivedTasks,
			FilterTasksConfig(
				selectedStatus = TaskSectionType.Doing,
				dateFilter = TaskDateFilter.Overdue
			)
		)
		val completedCount = enumerateTasks.countTasks(
			nonArchivedTasks,
			FilterTasksConfig(
				selectedStatus = TaskSectionType.Completed,
				dateFilter = TaskDateFilter.RecentlyCompleted
			)
		)

		val activeVisibleCount = enumerateTasks.countTasks(nonArchivedTasks, baseFilterConfig)

		val countMap = mapOf(
			TaskDateFilter.AllDates to allCount,
			TaskDateFilter.Today to todayCount,
			TaskDateFilter.Upcoming to upcomingCount,
			TaskDateFilter.Overdue to overdueCount,
			TaskDateFilter.RecentlyCompleted to completedCount,
			TaskDateFilter.NoDate to noDateCount
		)

		state.copy(
			categories = categories,
			taskCountsMap = countMap,
			activeVisibleCount = activeVisibleCount,
			todaySection = state.todaySection.copy(tasks = todayTasks),
			overdueSection = state.overdueSection.copy(tasks = overdueTasks),
			recentlyCompletedSection = state.recentlyCompletedSection.copy(tasks = recentlyCompleted),
			upcomingSection = state.upcomingSection.copy(tasks = upcomingTasks),
			noDateSection = state.noDateSection.copy(tasks = noDateTasks)
		)
	}.stateIn(
		viewModelScope, SharingStarted.WhileSubscribed(5000), HomeUiState()
	)

	private val _uiEffect = MutableSharedFlow<UiEffect>()
	val uiEffect: SharedFlow<UiEffect> = _uiEffect.asSharedFlow()

	fun onEvent(event: HomeUiEvent) {
		viewModelScope.launch {
			when (event) {
				is HomeUiEvent.AddCategoryClicked -> _uiState.update {
					it.copy(addCategoryVisibilityState = event.visibility)
				}

				is HomeUiEvent.AddCategory -> {
					_uiState.update { it.copy(addCategoryVisibilityState = false) }
					saveCategory(event.category)
				}

				is HomeUiEvent.TaskCompletionToggled -> {
					event.taskId?.let { toggleTaskCompletion(it) }
				}

				is HomeUiEvent.TaskStarToggled -> {
					event.taskId?.let { toggleTaskStar(it) }
				}

				is HomeUiEvent.AddTaskClicked -> _uiState.update {
					it.copy(addTaskVisibilityState = event.visibility)
				}

				is HomeUiEvent.TaskClicked -> {
					event.taskId?.let { _uiEffect.emit(Navigate(Task(it))) }
				}

				is HomeUiEvent.TaskOptionClicked -> _uiState.update {
					it.copy(
						taskOptionVisibilityState = event.visibility, selectedTaskId = event.taskId
					)
				}

				is HomeUiEvent.TaskDeleteClicked -> _uiState.update {
					it.copy(taskDeleteVisibilityState = event.visibility)
				}

				is HomeUiEvent.TaskArchiveClicked -> {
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

				is HomeUiEvent.AddTask -> {
					_uiState.update { it.copy(addTaskVisibilityState = false) }
					saveTask(event.task)
				}

				HomeUiEvent.DeleteTask -> {
					val taskId = _uiState.value.selectedTaskId
					if (taskId != null) {
						deleteTask(taskId)
						_uiEffect.emit(ShowSnackbar(SnackbarType.TaskDeleted))
					}
					dismissTaskOption()
				}

				is HomeUiEvent.SearchClicked -> _uiState.update {
					it.copy(
						searchVisibilityState = event.visibility,
						searchText = if (!event.visibility) "" else it.searchText
					)
				}

				is HomeUiEvent.SearchTextChanged -> _uiState.update {
					it.copy(searchText = event.text)
				}

				HomeUiEvent.ArchivedClicked -> _uiEffect.emit(Navigate(ArchivedTasks))

				is HomeUiEvent.NavigateToAllTasks -> _uiEffect.emit(Navigate(AllTasks(event.filters)))

				is HomeUiEvent.NavigationRequest -> {
					event.destination?.let { _uiEffect.emit(Navigate(it)) }
				}

				HomeUiEvent.ClearFiltersClicked -> _uiState.update {
					it.copy(
						selectedDateFilter = TaskDateFilter.AllDates,
						searchText = "",
						searchVisibilityState = false,
						selectedCategoryId = CategoryUiModel.ALL_ID
					)
				}

				is HomeUiEvent.TaskSectionToggled -> _uiState.update {
					val section = event.section.copy(isExpanded = !event.section.isExpanded)
					when (event.section.type) {
						Today -> it.copy(todaySection = section)
						Upcoming -> it.copy(upcomingSection = section)
						RecentlyCompleted -> it.copy(recentlyCompletedSection = section)
						com.planto.ui.model.task.TaskSectionType.Overdue -> it.copy(overdueSection = section)
						com.planto.ui.model.task.TaskSectionType.NoDate -> it.copy(noDateSection = section)
						else -> it
					}
				}

				is HomeUiEvent.DateFilterSelected -> _uiState.update {
					it.copy(selectedDateFilter = event.filter)
				}

				is HomeUiEvent.CategorySelected -> _uiState.update {
					it.copy(selectedCategoryId = event.categoryId)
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

	private companion object {
		const val HOME_SECTION_MAX_COUNT = 5
	}
}
