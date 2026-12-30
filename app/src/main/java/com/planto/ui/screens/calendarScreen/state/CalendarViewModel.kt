package com.planto.ui.screens.calendarScreen.state

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.planto.data.mapper.RecurrenceMapper
import com.planto.data.repository.interfaces.ITaskSeriesRepository
import com.planto.domain.recurrence.TodayProvider
import com.planto.domain.usecase.ObserveCategoriesUseCase
import com.planto.domain.usecase.SaveCategoryUseCase
import com.planto.domain.usecase.recurrence.GetRepetitionPreviewsUseCase
import com.planto.domain.usecase.task.entity.ArchiveTaskUseCase
import com.planto.domain.usecase.task.entity.DeleteTaskUseCase
import com.planto.domain.usecase.task.entity.ObserveTasksUseCase
import com.planto.domain.usecase.task.entity.SaveTaskUseCase
import com.planto.domain.usecase.task.entity.ToggleTaskCompletionUseCase
import com.planto.domain.usecase.task.entity.ToggleTaskStarUseCase
import com.planto.domain.usecase.task.nonEntity.FilterSortTasksUseCase
import com.planto.ui.model.CategoryUiModel
import com.planto.ui.model.SnackbarType
import com.planto.ui.model.task.TaskDateFilter.Completed
import com.planto.ui.model.task.TaskDateFilter.Doing
import com.planto.ui.model.task.TaskSectionUiModel
import com.planto.ui.model.task.TaskStatusFilter
import com.planto.ui.navigation.NavDest.AllTasks
import com.planto.ui.navigation.NavDest.Task
import com.planto.ui.screens.UiEffect
import com.planto.ui.screens.UiEffect.Navigate
import com.planto.ui.screens.UiEffect.ShowSnackbar
import com.planto.ui.screens.calendarScreen.state.CalendarUiEvent.AddCategory
import com.planto.ui.screens.calendarScreen.state.CalendarUiEvent.AddCategoryClicked
import com.planto.ui.screens.calendarScreen.state.CalendarUiEvent.AddTask
import com.planto.ui.screens.calendarScreen.state.CalendarUiEvent.AddTaskClicked
import com.planto.ui.screens.calendarScreen.state.CalendarUiEvent.CategorySelected
import com.planto.ui.screens.calendarScreen.state.CalendarUiEvent.DateSelected
import com.planto.ui.screens.calendarScreen.state.CalendarUiEvent.DeleteTask
import com.planto.ui.screens.calendarScreen.state.CalendarUiEvent.NavigationRequest
import com.planto.ui.screens.calendarScreen.state.CalendarUiEvent.SectionToggled
import com.planto.ui.screens.calendarScreen.state.CalendarUiEvent.TaskArchiveClicked
import com.planto.ui.screens.calendarScreen.state.CalendarUiEvent.TaskClicked
import com.planto.ui.screens.calendarScreen.state.CalendarUiEvent.TaskCompletionToggled
import com.planto.ui.screens.calendarScreen.state.CalendarUiEvent.TaskDeleteClicked
import com.planto.ui.screens.calendarScreen.state.CalendarUiEvent.TaskStarToggled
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

class CalendarViewModel(
	observeCategories: ObserveCategoriesUseCase,
	observeTasks: ObserveTasksUseCase,
	private val todayProvider: TodayProvider,
	private val getRepetitionPreviewsUseCase: GetRepetitionPreviewsUseCase,
	private val seriesRepo: ITaskSeriesRepository,
	private val saveTask: SaveTaskUseCase,
	private val saveCategory: SaveCategoryUseCase,
	private val filterAndSortTasks: FilterSortTasksUseCase,
	private val archiveTask: ArchiveTaskUseCase,
	private val toggleTaskCompletion: ToggleTaskCompletionUseCase,
	private val toggleTaskStar: ToggleTaskStarUseCase,
	private val deleteTask: DeleteTaskUseCase
) : ViewModel() {

	private val _uiState = MutableStateFlow(CalendarUiState())
	val uiState: StateFlow<CalendarUiState> = combine(
		observeTasks(),
		observeCategories(),
		todayProvider.today,
		_uiState
	) { tasks, categories, todayLocalDate, state ->
		val doingSort =
			state.sections.find { it.type == Doing }?.sortOption ?: Doing.defaultSortOption()
		val completedSort =
			state.sections.find { it.type == Completed }?.sortOption
				?: Completed.defaultSortOption()

		val activeFiltered = filterAndSortTasks(
			tasks,
			selectedStatus = TaskStatusFilter.Doing,
			selectedCategoryId = state.selectedCategoryId,
			selectedDate = state.selectedDate,
			sortOption = doingSort
		)
		val activeCompletedFiltered = filterAndSortTasks(
			tasks,
			selectedStatus = TaskStatusFilter.Completed,
			selectedCategoryId = state.selectedCategoryId,
			selectedDate = state.selectedDate,
			sortOption = completedSort
		)

		val doingExpanded = state.sections.find { it.type == Doing }?.isExpanded ?: true
		val completedExpanded = state.sections.find { it.type == Completed }?.isExpanded ?: true

		val selectedLocalDate = RecurrenceMapper.plantoDateToLocalDate(state.selectedDate)
		val previews = getRepetitionPreviewsUseCase(selectedLocalDate, todayLocalDate)

		val updatedSections = listOf(
			TaskSectionUiModel(
				tasks = activeFiltered,
				type = Doing,
				isExpanded = doingExpanded
			),
			TaskSectionUiModel(
				tasks = activeCompletedFiltered,
				type = Completed,
				isExpanded = completedExpanded
			)
		)

		state.copy(
			tasks = tasks,
			categories = categories,
			sections = updatedSections,
			repetitionPreviews = previews,
			totalTaskCount = tasks.count { !it.isArchived },
			completedTaskCount = tasks.count { it.isCompleted && !it.isArchived }
		)
	}.stateIn(
		viewModelScope, SharingStarted.WhileSubscribed(5000), CalendarUiState()
	)

	private val _uiEffect = MutableSharedFlow<UiEffect>()
	val uiEffect: SharedFlow<UiEffect> = _uiEffect.asSharedFlow()

	fun onEvent(event: CalendarUiEvent) {
		viewModelScope.launch {
			when (event) {
				is TaskCompletionToggled -> {
					event.taskId?.let { toggleTaskCompletion(it) }
				}

				is TaskStarToggled -> {
					event.taskId?.let { toggleTaskStar(it) }
				}

				is NavigationRequest -> {
					event.destination?.let { _uiEffect.emit(Navigate(it)) }
				}

				is AddTaskClicked -> _uiState.update {
					it.copy(addTaskVisibilityState = event.visibility)
				}

				is TaskClicked -> {
					event.taskId?.let { _uiEffect.emit(Navigate(Task(it))) }
				}

				is TaskDeleteClicked -> _uiState.update {
					it.copy(
						taskDeleteVisibilityState = event.visibility,
						selectedTaskId = event.taskId ?: it.selectedTaskId
					)
				}

				is AddTask -> {
					_uiState.update { it.copy(addTaskVisibilityState = false) }
					saveTask(event.task)
				}

				DeleteTask -> {
					val taskId = _uiState.value.selectedTaskId
					if (taskId != null) {
						deleteTask(taskId)
						_uiEffect.emit(ShowSnackbar(SnackbarType.TaskDeleted))
					}
					dismissTaskOption()
				}

				is CalendarUiEvent.ConfirmDeleteWithScope -> {
					val taskId = _uiState.value.selectedTaskId
					if (taskId != null) {
						deleteTask(taskId, event.scope)
						_uiEffect.emit(ShowSnackbar(SnackbarType.TaskDeleted))
					}
					dismissTaskOption()
				}

				is DateSelected -> _uiState.update {
					it.copy(selectedDate = event.date)
				}

				is SectionToggled -> _uiState.update { state ->
					val sections = state.sections.map {
						if (it.type == event.section) it.copy(isExpanded = !it.isExpanded) else it
					}
					state.copy(sections = sections)
				}

				is TaskArchiveClicked -> {
					val taskId = event.taskId ?: _uiState.value.selectedTaskId
					if (taskId != null) {
						val archived = archiveTask(taskId)
						val snackbarType =
							if (archived
									?: return@launch
							) SnackbarType.TaskArchived else SnackbarType.TaskUnarchived
						_uiEffect.emit(
							ShowSnackbar(
								snackbarType = snackbarType, action = {
									viewModelScope.launch {
										archiveTask(taskId)
									}
								})
						)
					}
					dismissTaskOption()
				}

				is AddCategory -> {
					_uiState.update { it.copy(addCategoryVisibilityState = false) }
					val id = saveCategory(event.category)
					_uiState.update { it.copy(selectedCategoryId = id) }
				}

				is AddCategoryClicked -> _uiState.update {
					it.copy(addCategoryVisibilityState = event.visibility)
				}

				is CategorySelected -> _uiState.update {
					it.copy(selectedCategoryId = event.categoryId ?: CategoryUiModel.ALL_ID)
				}

				is CalendarUiEvent.PreviewClicked -> {
					val instances = seriesRepo.getInstances(event.seriesId)
					val target = instances.find { !it.isCompleted && !it.isArchived }
						?: instances.lastOrNull()
					if (target?.id != null) {
						_uiEffect.emit(Navigate(Task(target.id)))
					}
				}

				is CalendarUiEvent.TaskSectionOptionClicked -> _uiState.update {
					it.copy(visibleTaskOptionMenu = event.section)
				}

				is CalendarUiEvent.ArchiveAllCompletedOfSection -> {
					event.section?.tasks?.forEach {
						if (it.isCompleted) archiveTask(it.id)
					}
				}

				is CalendarUiEvent.ArchiveAllOfSection -> {
					event.section?.tasks?.forEach { archiveTask(it.id) }
				}

				is CalendarUiEvent.DeleteAllCompletedOfSection -> {
					event.section?.tasks?.forEach {
						if (it.isCompleted) deleteTask(it.id)
					}
				}

				is CalendarUiEvent.DeleteAllOfSection -> {
					event.section?.tasks?.forEach { deleteTask(it.id) }
				}

				is CalendarUiEvent.NavigateToAllTasks -> {
					_uiEffect.emit(Navigate(AllTasks(event.filters)))
				}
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
