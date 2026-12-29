package com.planto.data.repository.impl

import androidx.room.withTransaction
import com.planto.data.localDB.PlantoLocalDataBase
import com.planto.data.localDB.dao.TaskDao
import com.planto.data.localDB.dao.TaskSeriesDao
import com.planto.data.localDB.entity.TaskEntity
import com.planto.data.localDB.entity.TaskSeriesEntity
import com.planto.data.repository.interfaces.ITaskSeriesRepository
import kotlinx.coroutines.flow.Flow

/**
 * Implementation of ITaskSeriesRepository managing TaskSeriesEntity database operations,
 * associated task instances, and Room transactions.
 */
class TaskSeriesRepositoryImpl(
	private val db: PlantoLocalDataBase,
	private val taskSeriesDao: TaskSeriesDao,
	private val taskDao: TaskDao
) : ITaskSeriesRepository {

	override fun getAll(): Flow<List<TaskSeriesEntity>> = taskSeriesDao.selectAll()
	override suspend fun getAllSeriesList(): List<TaskSeriesEntity> = taskSeriesDao.selectAllList()
	override suspend fun getItem(id: Int): TaskSeriesEntity =
		taskSeriesDao.selectItem(id) ?: throw IllegalArgumentException("Series not found")

	override suspend fun getSeriesItem(id: Int): TaskSeriesEntity? = taskSeriesDao.selectItem(id)
	override suspend fun add(model: TaskSeriesEntity): Long = taskSeriesDao.insert(model)
	override suspend fun update(model: TaskSeriesEntity) = taskSeriesDao.update(model)
	override suspend fun delete(model: TaskSeriesEntity) = taskSeriesDao.delete(model)
	override suspend fun exists(id: Int?): Boolean = taskSeriesDao.idExists(id)

	override suspend fun getInstances(seriesId: Int): List<TaskEntity> =
		taskDao.selectInstancesForSeries(seriesId)

	override suspend fun deleteSeries(id: Int) {
		val series = taskSeriesDao.selectItem(id)
		if (series != null) {
			taskSeriesDao.delete(series)
		}
	}

	override suspend fun deleteTasksByIds(ids: List<Int>) = taskDao.deleteByIds(ids)
	override suspend fun deleteTasksBySeriesId(seriesId: Int) = taskDao.deleteBySeriesId(seriesId)

	override suspend fun <T> transaction(block: suspend () -> T): T = db.withTransaction(block)
}
