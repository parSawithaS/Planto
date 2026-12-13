package com.planto.data.repository.impl

import com.planto.data.localDB.dao.TaskDao
import com.planto.data.localDB.entity.TaskEntity
import com.planto.data.repository.interfaces.ITaskRepository
import kotlinx.coroutines.flow.Flow

class TaskRepositoryImpl(private val taskDao: TaskDao) :
	ITaskRepository {

	override fun getAll(): Flow<List<TaskEntity>> = taskDao.selectAll()
	override suspend fun getItem(id: Int) = taskDao.selectItem(id)
	override suspend fun add(model: TaskEntity) = taskDao.insert(model)
	override suspend fun update(model: TaskEntity) = taskDao.update(model)
	override suspend fun delete(model: TaskEntity) = taskDao.delete(model)
	override suspend fun exists(id: Int?): Boolean = taskDao.idExists(id)
}