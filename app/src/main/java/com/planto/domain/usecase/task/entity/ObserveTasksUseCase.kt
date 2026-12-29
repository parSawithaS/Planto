package com.planto.domain.usecase.task.entity

import com.planto.data.mapper.CategoryMapper.toUi
import com.planto.data.mapper.TaskMapper.toUi
import com.planto.data.repository.interfaces.ICategoryRepository
import com.planto.data.repository.interfaces.ITaskRepository
import com.planto.data.repository.interfaces.ITaskSeriesRepository
import com.planto.domain.other.TaskRules
import com.planto.domain.recurrence.Recurrence
import com.planto.domain.recurrence.TodayProvider
import com.planto.ui.model.CategoryUiModel
import com.planto.ui.model.task.TaskUiModel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine

class ObserveTasksUseCase(
	private val taskRepo: ITaskRepository,
	private val categoryRepo: ICategoryRepository,
	private val seriesRepo: ITaskSeriesRepository,
	private val todayProvider: TodayProvider
) {
	operator fun invoke(): Flow<List<TaskUiModel>> {
		return combine(
			taskRepo.getAll(),
			categoryRepo.getAll(),
			seriesRepo.getAll(),
			todayProvider.today
		) { taskEntities, categoryEntities, seriesEntities, _ ->
			val categoriesUi = categoryEntities.map { it.toUi() }.toMutableList().apply {
				if (none { it.id == CategoryUiModel.ALL_ID }) {
					add(0, CategoryUiModel.allCategoryUiModel)
				}
			}

			val categoryMap = categoriesUi.associateBy { it.id }
			val seriesMap = seriesEntities.associateBy { it.id }

			val tasksUi = taskEntities.map { entity ->
				val category = entity.categoryId?.let { categoryMap[it] }
				val recurrence = entity.seriesId?.let { seriesId ->
					seriesMap[seriesId]?.let { Recurrence(it.rule, it.missedPolicy) }
				}
				entity.toUi(category, TaskRules.urgentRule, recurrence)
			}

			tasksUi
		}
	}
}
