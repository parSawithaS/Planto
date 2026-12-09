package com.planto.domain.usecase

import com.planto.data.localDB.entity.TaskEntity
import com.planto.data.mapper.CategoryMapper.toUi
import com.planto.data.mapper.TaskMapper.toUi
import com.planto.data.repository.interfaces.ICategoryRepository
import com.planto.data.repository.interfaces.ITaskRepository
import com.planto.domain.rules.TaskRules
import com.planto.ui.model.CategoryUiModel
import com.planto.ui.model.task.TaskUiModel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine

class ObserveHomeTasksUseCase(
	private val taskRepo: ITaskRepository,
	private val categoryRepo: ICategoryRepository
) {
	operator fun invoke(): Flow<Pair<List<TaskUiModel>, List<CategoryUiModel>>> {
		return combine(taskRepo.getAll(), categoryRepo.getAll()) { taskEntities, categoryEntities ->
			val categoriesUi = categoryEntities.map { it.toUi() }.toMutableList().apply {
				if (none { it.id == CategoryUiModel.ALL_ID }) {
					add(0, CategoryUiModel.allCategoryUiModel)
				}
			}

			val categoryMap = categoriesUi.associateBy { it.id }

			val tasksUi = taskEntities.map { entity ->
				val category = entity.categoryId?.let { categoryMap[it] }
				entity.toUi(category, TaskRules.urgentRule)
			}

			Pair(tasksUi, categoriesUi)
		}
	}
}
