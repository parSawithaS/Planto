package com.planto.data.mapper

import com.planto.data.localDB.entity.TaskEntity
import com.planto.domain.recurrence.Recurrence
import com.planto.ui.model.CategoryUiModel
import com.planto.ui.model.task.TaskUiModel
import com.planto.ui.model.task.TaskUrgency

object TaskMapper {
	fun TaskEntity.toUi(
		category: CategoryUiModel?,
		urgentRule: (TaskEntity) -> TaskUrgency,
		recurrence: Recurrence? = null
	): TaskUiModel = TaskUiModel(
		id = this.id,
		title = this.title,
		description = this.description,
		category = category,
		dueDate = this.dueDate,
		completedDate = this.completedDate,
		createdDate = this.createdDate,
		isCompleted = this.isCompleted,
		isStarred = this.isStarred,
		isArchived = this.isArchived,
		urgency = urgentRule(this),
		seriesId = this.seriesId,
		occurrenceDay = this.occurrenceDay,
		recurrence = recurrence
	)

	fun TaskUiModel.toEntity(): TaskEntity = TaskEntity(
		id = this.id,
		title = this.title,
		description = this.description,
		categoryId = this.category?.id,
		dueDate = this.dueDate,
		completedDate = this.completedDate,
		createdDate = this.createdDate,
		isStarred = this.isStarred,
		isCompleted = this.isCompleted,
		isArchived = this.isArchived,
		seriesId = this.seriesId,
		occurrenceDay = this.occurrenceDay
	)
}
