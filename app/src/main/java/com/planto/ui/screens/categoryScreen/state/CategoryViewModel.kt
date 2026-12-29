package com.planto.ui.screens.categoryScreen.state

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.planto.domain.usecase.ObserveCategoriesUseCase
import com.planto.domain.usecase.SaveCategoryUseCase
import com.planto.domain.usecase.task.entity.ObserveTasksUseCase
import com.planto.domain.usecase.task.entity.SaveTaskUseCase
import com.planto.ui.model.CategoryUiModel
import com.planto.ui.navigation.NavDest
import com.planto.ui.screens.UiEffect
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

class CategoryViewModel(
	observeCategories: ObserveCategoriesUseCase,
	observeTasks: ObserveTasksUseCase,
	private val saveCategory: SaveCategoryUseCase,
	private val saveTask: SaveTaskUseCase,
) : ViewModel() {

	private val _uiState = MutableStateFlow(CategoryUiState())
	val uiState: StateFlow<CategoryUiState> = combine(
		observeCategories(), observeTasks(), _uiState
	) { categories, tasks, state ->
		val activeTasks = tasks.filter { !it.isArchived }
		val totalCount = activeTasks.size
		val completedCount = activeTasks.count { it.isCompleted }

		val countsMap = mutableMapOf<Int?, Pair<Int, Int>>()
		countsMap[CategoryUiModel.ALL_ID] = totalCount to completedCount

		categories.forEach { cat ->
			val catId = cat.id
			val catTasks = activeTasks.filter { it.category?.id == catId }
			countsMap[catId] = catTasks.size to catTasks.count { it.isCompleted }
		}

		state.copy(
			categories = categories,
			tasks = activeTasks,
			totalTaskCount = totalCount,
			completedTaskCount = completedCount,
			categoryTaskCounts = countsMap,
		)
	}.stateIn(
		viewModelScope, SharingStarted.WhileSubscribed(5000), CategoryUiState()
	)

	private val _uiEffect = MutableSharedFlow<UiEffect>()
	val uiEffect: SharedFlow<UiEffect> = _uiEffect.asSharedFlow()

	fun onEvent(event: CategoryUiEvent) {
		viewModelScope.launch {
			when (event) {
				is CategoryUiEvent.CategoryClicked -> {
					_uiEffect.emit(UiEffect.Navigate(NavDest.CategoryDetail(event.categoryId)))
				}

				is CategoryUiEvent.AddCategoryClicked -> _uiState.update {
					it.copy(addCategoryVisibilityState = event.visibility)
				}

				is CategoryUiEvent.AddCategory -> {
					_uiState.update { it.copy(addCategoryVisibilityState = false) }
					val id = saveCategory(event.category)
					_uiState.update { it.copy(selectedCategoryId = id) }
				}

				is CategoryUiEvent.AddTaskClicked -> _uiState.update {
					it.copy(addTaskVisibilityState = event.visibility)
				}

				is CategoryUiEvent.AddTask -> {
					_uiState.update { it.copy(addTaskVisibilityState = false) }
					saveTask(event.task)
				}

				is CategoryUiEvent.NavigationRequest -> {
					event.destination?.let { _uiEffect.emit(UiEffect.Navigate(it)) }
				}

				CategoryUiEvent.PopBackStack -> _uiEffect.emit(UiEffect.PopBackStack())
			}
		}
	}
}
