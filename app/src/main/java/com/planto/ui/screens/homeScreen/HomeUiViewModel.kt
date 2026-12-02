package com.planto.ui.screens.homeScreen

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.planto.data.localDB.entity.TaskEntity
import com.planto.data.repository.interfaces.ICategoryRepository
import com.planto.data.repository.interfaces.ITaskRepository
import com.planto.ui.model.CategoryUiModel
import com.planto.ui.model.TaskSectionUiModel
import com.planto.ui.model.TaskUiModel
import com.planto.ui.navigation.NavDest
import com.planto.ui.screens.homeScreen.TaskSectionType.Completed
import com.planto.ui.screens.homeScreen.TaskSectionType.Doing
import com.planto.util.ext.debugLog
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.WhileSubscribed
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlin.time.Duration.Companion.milliseconds

/**
 * UI-only view model. It holds no repositories and performs no business logic —
 * it only mutates the presentation state. Wire real data through [onEvent] later.
 */
class HomeUiViewModel(
	private val taskRepo: ITaskRepository, categoryRepo: ICategoryRepository
) : ViewModel() {

	private val _uiState = MutableStateFlow(HomeUiState())

	val uiState: StateFlow<HomeUiState> =
		combine(taskRepo.getAll(), categoryRepo.getAll(), _uiState) { tasks, categories, state ->
			debugLog("\n\n ${state.sections} \n\n")
			state.copy(
				categories = categories, sections = listOf(
					TaskSectionUiModel(
						Doing,
						tasks.filter { !it.isCompleted },
						state.sections.find { it.type == Doing }?.isExpanded ?: true
					), TaskSectionUiModel(
						Completed,
						tasks.filter { it.isCompleted },
						state.sections.find { it.type == Completed }?.isExpanded ?: true
					)
				)
			)
		}.stateIn(
			viewModelScope, SharingStarted.WhileSubscribed(5000.milliseconds), _uiState.value
		)

	suspend fun onEvent(event: HomeUiEvent) {
		debugLog("event : $event")
		when (event) {
			is HomeUiEvent.CategorySelected -> _uiState.update {
				it.copy(selectedCategoryId = event.categoryId ?: CategoryUiModel.ALL_ID)
			}

			is HomeUiEvent.SectionToggled -> _uiState.update { state ->
				state.copy(
					sections = state.sections.map {
						it.copy(isExpanded = !it.isExpanded)
//						if (it.type == event.section) it.copy(isExpanded = !it.isExpanded)
//						else it
					})
			}

			is HomeUiEvent.TaskCompletionToggled -> updateTask(event.taskId ?: return) {
				it.copy(isCompleted = !it.isCompleted)
			}

			is HomeUiEvent.TaskStarToggled -> updateTask(event.taskId ?: return) {
				it.copy(isStarred = !it.isStarred)
			}

			is HomeUiEvent.DestinationSelected -> _uiState.update {
				it.copy(selectedDestination = event.destination)
			}

			HomeUiEvent.AddCategoryClicked -> _uiState.update {
				it.copy(addCategoryState = !it.addCategoryState)
			}

			HomeUiEvent.SearchClicked -> _uiState.update {
				it.copy(searchState = !it.searchState)
			}

			HomeUiEvent.MoreClicked -> _uiState.update {
				it.copy(moreOptionState = !it.moreOptionState)
			}

			HomeUiEvent.AddTaskClicked -> _uiState.update {
				it.copy(addTaskState = !it.addTaskState)
			}

			is HomeUiEvent.TaskClicked -> _uiState.update {
				it.copy(navigateToRoute = NavDest.Task.toStringRoute() + "/{${event.taskId}}")
			}

			is HomeUiEvent.TaskOptionsClicked -> _uiState.update {
				it.copy(taskOptionState = it.taskOptionState)
			}

			is HomeUiEvent.AddTask -> {
				_uiState.update {
					it.copy(addTaskState = false)
				}
				addTask(event.task)
			}
		}
	}

	private fun updateTask(taskId: Int, transform: (TaskUiModel) -> TaskUiModel) {
		_uiState.update { state ->
			state.copy(
				sections = state.sections.map { section ->
					section.copy(
						tasks = section.tasks.map { task ->
							if (task.id == taskId) transform(task) else task
						})
				})
		}
	}

	private suspend fun addTask(task: TaskEntity) = taskRepo.add(task)
}
