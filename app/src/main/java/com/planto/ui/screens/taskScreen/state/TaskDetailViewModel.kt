package com.planto.ui.screens.taskScreen.state

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.planto.domain.other.TaskRules
import com.planto.domain.usecase.ObserveCategoriesUseCase
import com.planto.domain.usecase.SaveCategoryUseCase
import com.planto.domain.usecase.task.entity.ArchiveTaskUseCase
import com.planto.domain.usecase.task.entity.DeleteTaskUseCase
import com.planto.domain.usecase.task.entity.ObserveTasksUseCase
import com.planto.domain.usecase.task.entity.SaveTaskUseCase
import com.planto.domain.usecase.task.entity.ToggleTaskCompletionUseCase
import com.planto.domain.usecase.task.entity.ToggleTaskStarUseCase
import com.planto.ui.model.task.TaskUiModel
import com.planto.ui.screens.UiEffect
import com.planto.utils.simpleDate.PlantoDate
import com.planto.utils.simpleDate.helpers.now
import com.planto.utils.simpleDate.helpers.stripTimeDetails
import com.planto.utils.simpleDate.isDateNone
import com.planto.utils.simpleDate.setTime
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

@Suppress("unused")
class TaskDetailViewModel(
	observeTasksUseCase: ObserveTasksUseCase,
	observeCategoriesUseCase: ObserveCategoriesUseCase,
	private val saveTaskUseCase: SaveTaskUseCase,
	private val toggleTaskCompletionUseCase: ToggleTaskCompletionUseCase,
	private val toggleTaskStarUseCase: ToggleTaskStarUseCase,
	private val archiveTaskUseCase: ArchiveTaskUseCase,
	private val deleteTaskUseCase: DeleteTaskUseCase,
	private val saveCategoryUseCase: SaveCategoryUseCase
) : ViewModel() {

	private val taskIdFlow = MutableStateFlow<Int?>(null)
	private val initialTaskFlow = MutableStateFlow<TaskUiModel?>(null)
	private val draftTaskFlow = MutableStateFlow<TaskUiModel?>(null)
	private val undoStackFlow = MutableStateFlow<List<TaskUiModel>>(emptyList())
	private val localState = MutableStateFlow(TaskDetailUiState())

	val uiState: StateFlow<TaskDetailUiState> = combine(
		taskIdFlow,
		observeTasksUseCase(),
		observeCategoriesUseCase(),
		draftTaskFlow,
		undoStackFlow,
		localState
	) { values ->
		val taskId = values[0] as Int?

		@Suppress("UNCHECKED_CAST")
		val tasks = values[1] as List<TaskUiModel>

		@Suppress("UNCHECKED_CAST")
		val categories = values[2] as List<com.planto.ui.model.CategoryUiModel>
		val draft = values[3] as TaskUiModel?

		@Suppress("UNCHECKED_CAST")
		val undoStack = values[4] as List<TaskUiModel>
		val state = values[5] as TaskDetailUiState

		if (draft == null && taskId != null) {
			val matched = tasks.find { it.id == taskId }
			if (matched != null) {
				initialTaskFlow.value = matched
				draftTaskFlow.value = matched
			}
		}

		val currentTask = draftTaskFlow.value ?: taskId?.let { id -> tasks.find { it.id == id } }
		val initial = initialTaskFlow.value
		val hasChanges = initial != null && currentTask != null && currentTask != initial

		state.copy(
			task = currentTask,
			categories = categories,
			canUndo = undoStack.isNotEmpty() && hasChanges,
			hasChanges = hasChanges,
			isLoading = false
		)
	}.stateIn(
		scope = viewModelScope,
		started = SharingStarted.WhileSubscribed(5_000),
		initialValue = TaskDetailUiState()
	)

	private val _uiEffect = MutableSharedFlow<UiEffect>()
	val uiEffect = _uiEffect.asSharedFlow()

	fun onEvent(event: TaskDetailUiEvent) {
		when (event) {
			is TaskDetailUiEvent.LoadTask -> {
				if (taskIdFlow.value != event.taskId) {
					taskIdFlow.value = event.taskId
					initialTaskFlow.value = null
					draftTaskFlow.value = null
					undoStackFlow.value = emptyList()
				}
			}

			TaskDetailUiEvent.BackClicked -> {
				if (uiState.value.hasChanges) {
					localState.update { it.copy(saveDiscardDialogVisible = true) }
				} else {
					emitEffect(UiEffect.PopBackStack())
				}
			}

			TaskDetailUiEvent.UndoClicked -> {
				val stack = undoStackFlow.value
				if (stack.isNotEmpty()) {
					val previous = stack.last()
					undoStackFlow.value = stack.dropLast(1)
					draftTaskFlow.value = previous
					localState.update { it.copy(undoVersion = it.undoVersion + 1) }
				}
			}

			TaskDetailUiEvent.SaveClicked -> {
				val taskToSave = draftTaskFlow.value ?: return
				val initial = initialTaskFlow.value
				val isRepeating = taskToSave.seriesId != null || taskToSave.recurrence != null
				val keyFieldsChanged = initial != null && (
						taskToSave.title != initial.title ||
								taskToSave.description != initial.description ||
								taskToSave.category?.id != initial.category?.id ||
								taskToSave.dueDate != initial.dueDate ||
								taskToSave.recurrence != initial.recurrence
						)
				if (isRepeating && keyFieldsChanged) {
					localState.update { it.copy(editScopeDialogVisible = true) }
				} else {
					viewModelScope.launch {
						saveTaskUseCase(taskToSave)
						initialTaskFlow.value = taskToSave
						undoStackFlow.value = emptyList()
					}
				}
			}

			is TaskDetailUiEvent.ConfirmEditScope -> {
				localState.update { it.copy(editScopeDialogVisible = false) }
				val taskToSave = draftTaskFlow.value ?: return
				viewModelScope.launch {
					saveTaskUseCase(taskToSave, scope = event.scope)
					initialTaskFlow.value = taskToSave
					undoStackFlow.value = emptyList()
				}
			}

			TaskDetailUiEvent.SaveAndExit -> {
				val taskToSave = draftTaskFlow.value ?: return
				viewModelScope.launch {
					saveTaskUseCase(taskToSave)
					localState.update { it.copy(saveDiscardDialogVisible = false) }
					_uiEffect.emit(UiEffect.PopBackStack())
				}
			}

			TaskDetailUiEvent.DiscardAndExit -> {
				localState.update { it.copy(saveDiscardDialogVisible = false) }
				emitEffect(UiEffect.PopBackStack())
			}

			TaskDetailUiEvent.DismissSaveDiscardDialog -> {
				localState.update { it.copy(saveDiscardDialogVisible = false) }
			}

			is TaskDetailUiEvent.TitleChanged -> editDraft { it.copy(title = event.title) }
			is TaskDetailUiEvent.DescriptionChanged -> editDraft { it.copy(description = event.description) }
			TaskDetailUiEvent.ToggleComplete -> editDraft { current ->
				val newCompleted = !current.isCompleted
				val newCompletedDate =
					if (newCompleted) PlantoDate.NormalDate(now.stripTimeDetails()) else null
				val updated =
					current.copy(isCompleted = newCompleted, completedDate = newCompletedDate)
				updated.copy(urgency = TaskRules.uiUrgentRule(updated))
			}

			TaskDetailUiEvent.ToggleStar -> editDraft { it.copy(isStarred = !it.isStarred) }
			TaskDetailUiEvent.ToggleArchive -> editDraft { it.copy(isArchived = !it.isArchived) }
			is TaskDetailUiEvent.DeleteClicked -> {
				localState.update { it.copy(deleteDialogVisible = event.visible) }
			}

			TaskDetailUiEvent.ConfirmDelete -> {
				val taskId = uiState.value.task?.id ?: return
				viewModelScope.launch {
					deleteTaskUseCase(taskId)
					localState.update { it.copy(deleteDialogVisible = false) }
					_uiEffect.emit(UiEffect.PopBackStack())
				}
			}

			is TaskDetailUiEvent.ConfirmDeleteWithScope -> {
				val taskId = uiState.value.task?.id ?: return
				viewModelScope.launch {
					deleteTaskUseCase(taskId, scope = event.scope)
					localState.update { it.copy(deleteDialogVisible = false) }
					_uiEffect.emit(UiEffect.PopBackStack())
				}
			}

			is TaskDetailUiEvent.DateClicked -> {
				localState.update {
					it.copy(
						activeDatePickerField = event.field,
						activeTimePickerField = null,
						pendingPickedDate = null
					)
				}
			}

			is TaskDetailUiEvent.DatePicked -> {
				val field = localState.value.activeDatePickerField ?: return
				localState.update {
					it.copy(
						activeDatePickerField = null,
						activeTimePickerField = field,
						pendingPickedDate = event.date
					)
				}
			}

			is TaskDetailUiEvent.TimePicked -> {
				val field = localState.value.activeTimePickerField ?: return
				val baseDate = localState.value.pendingPickedDate ?: return
				val combinedDate = baseDate.setTime(event.time)
				localState.update {
					it.copy(
						activeTimePickerField = null,
						pendingPickedDate = null
					)
				}
				applyDateChange(field, combinedDate)
			}

			TaskDetailUiEvent.DismissDateTimePicker -> {
				val field = localState.value.activeTimePickerField
				val pendingDate = localState.value.pendingPickedDate
				localState.update {
					it.copy(
						activeDatePickerField = null,
						activeTimePickerField = null,
						pendingPickedDate = null
					)
				}
				if (field != null && pendingDate != null) {
					applyDateChange(field, pendingDate)
				}
			}

			is TaskDetailUiEvent.ClearDate -> applyDateChange(event.field, null)
			is TaskDetailUiEvent.CategoryClicked -> {
				localState.update { it.copy(categoryPickerVisible = event.visible) }
			}

			is TaskDetailUiEvent.CategorySelected -> {
				val category = uiState.value.categories.find { it.id == event.categoryId }
				editDraft { it.copy(category = category) }
				localState.update { it.copy(categoryPickerVisible = false) }
			}

			is TaskDetailUiEvent.AddCategoryClicked -> {
				localState.update { it.copy(addCategoryVisible = event.visible) }
			}

			is TaskDetailUiEvent.AddCategory -> {
				viewModelScope.launch {
					saveCategoryUseCase(event.category)
					localState.update { it.copy(addCategoryVisible = false) }
				}
			}

			TaskDetailUiEvent.AddSubtaskClicked -> Unit
			TaskDetailUiEvent.AddReminderClicked -> Unit
			is TaskDetailUiEvent.RepeatClicked -> {
				localState.update { it.copy(repeatPickerVisible = event.visible) }
			}

			is TaskDetailUiEvent.RecurrenceChanged -> {
				editDraft { it.copy(recurrence = event.recurrence) }
			}
		}
	}

	private fun applyDateChange(field: DateFieldType, newDate: PlantoDate?) {
		editDraft { task ->
			when (field) {
				DateFieldType.CREATED -> task.copy(createdDate = newDate)
				DateFieldType.DUE -> {
					val updated = task.copy(dueDate = newDate)
					updated.copy(urgency = TaskRules.uiUrgentRule(updated))
				}

				DateFieldType.COMPLETED -> {
					val updated = task.copy(
						completedDate = newDate,
						isCompleted = newDate != null && !newDate.isDateNone() || task.isCompleted
					)
					updated.copy(urgency = TaskRules.uiUrgentRule(updated))
				}
			}
		}
	}

	private fun editDraft(transform: (TaskUiModel) -> TaskUiModel) {
		val current = draftTaskFlow.value ?: return
		val updated = transform(current)
		if (updated != current) {
			undoStackFlow.value += current
			draftTaskFlow.value = updated
		}
	}

	private fun emitEffect(effect: UiEffect) {
		viewModelScope.launch { _uiEffect.emit(effect) }
	}
}
