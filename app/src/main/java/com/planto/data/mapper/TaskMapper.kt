package com.planto.data.mapper

import com.planto.data.localDB.entity.CategoryEntity
import com.planto.data.localDB.entity.TaskEntity
import com.planto.ui.model.TaskUiModel
import com.planto.util.date.simpleDate.SimpleDate

object TaskMapper {
	fun TaskEntity.toUi(category: CategoryEntity?, urgentRule : (TaskEntity) -> Boolean): TaskUiModel = TaskUiModel(
		this.id,
		this.title,
		this.description,
		category?.id,
		category?.name,
		category?.icon,
		this.dueDate,
		this.completedDate,
		this.isCompleted,
		this.isStarred,
		urgentRule(this)
	)

	fun TaskUiModel.toEntity(): TaskEntity = TaskEntity(
		this.id,
		this.title,
		this.description,
		this.categoryId,
		this.dueDate,
		this.completedDate,
		this.isStarred,
		this.isCompleted
	)
}