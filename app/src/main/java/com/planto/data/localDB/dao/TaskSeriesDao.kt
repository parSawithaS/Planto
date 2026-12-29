package com.planto.data.localDB.dao

import androidx.room.Dao
import androidx.room.Query
import com.planto.data.localDB.entity.TaskSeriesEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface TaskSeriesDao : BaseDao<TaskSeriesEntity> {
	@Query("SELECT * FROM TaskSeriesEntity")
	fun selectAll(): Flow<List<TaskSeriesEntity>>

	@Query("SELECT * FROM TaskSeriesEntity")
	suspend fun selectAllList(): List<TaskSeriesEntity>

	@Query("SELECT * FROM TaskSeriesEntity WHERE id = :id")
	suspend fun selectItem(id: Int): TaskSeriesEntity?

	@Query("SELECT EXISTS(SELECT 1 FROM TaskSeriesEntity WHERE id = :id)")
	suspend fun idExists(id: Int?): Boolean
}
