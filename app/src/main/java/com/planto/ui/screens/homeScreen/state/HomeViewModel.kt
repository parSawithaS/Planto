package com.planto.ui.screens.homeScreen.state

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.planto.domain.usecase.ObserveCategoriesUseCase
import com.planto.domain.usecase.SaveCategoryUseCase
import com.planto.domain.usecase.task.entity.ArchiveTaskUseCase
import com.planto.domain.usecase.task.entity.DeleteTaskUseCase
import com.planto.domain.usecase.task.entity.ObserveTasksUseCase
import com.planto.domain.usecase.task.entity.SaveTaskUseCase
import com.planto.domain.usecase.task.entity.ToggleTaskCompletionUseCase
import com.planto.domain.usecase.task.entity.ToggleTaskStarUseCase
import com.planto.domain.usecase.task.nonEntity.GetHomeTaskOverviewUseCase
import com.planto.ui.model.CategoryUiModel
import com.planto.ui.model.SnackbarType
import com.planto.ui.model.task.TaskDateFilter
import com.planto.ui.navigation.NavDest.AllTasks
import com.planto.ui.navigation.NavDest.ArchivedTasks
import com.planto.ui.navigation.NavDest.Task
import com.planto.ui.screens.UiEffect
import com.planto.ui.screens.UiEffect.Navigate
import com.planto.ui.screens.UiEffect.ShowSnackbar
import com.planto.utils.isNull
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

class HomeViewModel(
	observeTasks: ObserveTasksUseCase,
	observeCategories: ObserveCategoriesUseCase,
	private val saveTask: SaveTaskUseCase,
	private val saveCategory: SaveCategoryUseCase,
	private val getHomeTaskOverview: GetHomeTaskOverviewUseCase,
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

		val overview = getHomeTaskOverview(
			nonArchivedTasks = nonArchivedTasks,
			searchText = searchText,
			selectedCategoryId = state.selectedCategoryId,
			selectedDateFilter = state.selectedDateFilter,
			maxCount = HOME_SECTION_MAX_COUNT
		)

		state.copy(
			categories = categories,
			taskCountsMap = overview.taskCountsMap,
			activeVisibleCount = overview.activeVisibleCount,
			todaySection = state.todaySection.copy(tasks = overview.todayTasks),
			overdueSection = state.overdueSection.copy(tasks = overview.overdueTasks),
			recentlyCompletedSection = state.recentlyCompletedSection.copy(tasks = overview.recentlyCompletedTasks),
			upcomingSection = state.upcomingSection.copy(tasks = overview.upcomingTasks),
			noDateSection = state.noDateSection.copy(tasks = overview.noDateTasks)
		)
	}.stateIn(
		viewModelScope, SharingStarted.WhileSubscribed(5000), HomeUiState()
	)

	private val _uiEffect = MutableSharedFlow<UiEffect>()
	val uiEffect: SharedFlow<UiEffect> = _uiEffect.asSharedFlow()

	private var _taskIdToDelete: Int? = null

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

				is HomeUiEvent.TaskDeleteClicked -> _uiState.update {
					_taskIdToDelete = if (event.visibility) event.id else null
					it.copy(
						taskDeleteVisibilityState = event.visibility,
						selectedTaskIdToDelete = _taskIdToDelete
					)
				}

				is HomeUiEvent.TaskArchiveClicked -> {
					if (event.id != null) {
						archiveTask(event.id, true)
						_uiEffect.emit(
							ShowSnackbar(
								snackbarType = SnackbarType.TaskArchived, action = {
									viewModelScope.launch {
										archiveTask(event.id, false)
									}
								})
						)
					}
				}

				is HomeUiEvent.AddTask -> {
					_uiState.update { it.copy(addTaskVisibilityState = false) }
					saveTask(event.task)
					_uiEffect.emit(ShowSnackbar(snackbarType = SnackbarType.TaskAdded))
				}

				HomeUiEvent.DeleteTask -> {
					if (_taskIdToDelete != null) {
						deleteTask(_taskIdToDelete!!)
						_taskIdToDelete = null
						_uiEffect.emit(ShowSnackbar(SnackbarType.TaskDeleted))
					}
					_uiState.update { it.copy(taskDeleteVisibilityState = false) }
				}

				is HomeUiEvent.ConfirmDeleteWithScope -> {
					if (_taskIdToDelete != null) {
						deleteTask(_taskIdToDelete!!, event.scope)
						_taskIdToDelete = null
						_uiEffect.emit(ShowSnackbar(SnackbarType.TaskDeleted))
					}
					_uiState.update { it.copy(taskDeleteVisibilityState = false) }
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
						TaskDateFilter.Today -> it.copy(todaySection = section)
						TaskDateFilter.Upcoming -> it.copy(upcomingSection = section)
						TaskDateFilter.RecentlyCompleted -> it.copy(recentlyCompletedSection = section)
						TaskDateFilter.Overdue -> it.copy(overdueSection = section)
						TaskDateFilter.NoDate -> it.copy(noDateSection = section)
						else -> it
					}
				}

				is HomeUiEvent.DateFilterSelected -> _uiState.update {
					it.copy(selectedDateFilter = event.filter)
				}

				is HomeUiEvent.CategorySelected -> _uiState.update {
					it.copy(selectedCategoryId = event.categoryId)
				}

				is HomeUiEvent.TaskSectionOptionClicked -> _uiState.update {
					it.copy(visibleTaskOptionMenu = event.section)
				}

				is HomeUiEvent.ArchiveAllCompletedOfSection -> {
					if (event.section?.tasks.isNull()) return@launch
					event.section!!.tasks.forEach {
						if (it.isCompleted) archiveTask(it.id, true)
					}
				}
				is HomeUiEvent.ArchiveAllOfSection -> {
					if (event.section?.tasks.isNull()) return@launch
					event.section!!.tasks.forEach { archiveTask(it.id, true) }
				}
				is HomeUiEvent.DeleteAllCompletedOfSection -> {
					if (event.section?.tasks.isNull()) return@launch
					event.section!!.tasks.forEach {
						if (it.isCompleted) deleteTask(it.id)
					}
				}
				is HomeUiEvent.DeleteAllOfSection -> {
					if (event.section?.tasks.isNull()) return@launch
					event.section!!.tasks.forEach { deleteTask(it.id) }
				}
			}
		}
	}



	private companion object {
		const val HOME_SECTION_MAX_COUNT = 5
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
