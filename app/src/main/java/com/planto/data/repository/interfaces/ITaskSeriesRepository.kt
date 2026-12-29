package com.planto.data.repository.interfaces

import com.planto.data.localDB.entity.TaskEntity
import com.planto.data.localDB.entity.TaskSeriesEntity
import com.planto.data.repository.BaseRepository

interface ITaskSeriesRepository : BaseRepository<TaskSeriesEntity> {
	suspend fun getAllSeriesList(): List<TaskSeriesEntity>
	suspend fun getSeriesItem(id: Int): TaskSeriesEntity?
	suspend fun getInstances(seriesId: Int): List<TaskEntity>
	suspend fun deleteSeries(id: Int)
	suspend fun deleteTasksByIds(ids: List<Int>)
	suspend fun deleteTasksBySeriesId(seriesId: Int)
	suspend fun <T> transaction(block: suspend () -> T): T
}
