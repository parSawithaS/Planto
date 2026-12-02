package com.planto.data.repository.impl

import com.planto.data.localDB.dao.CategoryDao
import com.planto.data.localDB.dao.TaskDao
import com.planto.data.localDB.entity.TaskEntity
import com.planto.data.mapper.TaskMapper.toUi
import com.planto.data.repository.interfaces.ITaskRepository
import com.planto.domain.rules.TaskRules
import com.planto.ui.model.TaskUiModel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class TaskRepositoryImpl(private val taskDao: TaskDao, private val categoryDao: CategoryDao) :
	ITaskRepository {

	override fun getAll(): Flow<List<TaskUiModel>> = taskDao.selectAll().map {
		it.map { entity -> mapToUiModel(entity) }
	}

	override suspend fun getItem(id: Int) = mapToUiModel(taskDao.selectItem(id))
	override suspend fun add(model: TaskEntity) = taskDao.insert(model)
	override suspend fun update(model: TaskEntity) = taskDao.update(model)
	override suspend fun delete(model: TaskEntity) = taskDao.delete(model)

	private suspend fun mapToUiModel(entity: TaskEntity): TaskUiModel {
		val category = entity.categoryId?.let { id -> categoryDao.selectItem(id) }
		return entity.toUi(category, TaskRules.urgentRule)
	}
}