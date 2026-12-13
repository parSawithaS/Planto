package com.planto.data.localDB.dao

import androidx.room.Dao
import androidx.room.Query
import androidx.room.Update
import com.planto.data.localDB.entity.TaskEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface TaskDao : BaseDao<TaskEntity> {
    @Query("SELECT * FROM TaskEntity")
    fun selectAll(): Flow<List<TaskEntity>>

    @Query("SELECT * FROM TaskEntity WHERE id = :id")
    suspend fun selectItem(id: Int): TaskEntity

    @Query("SELECT EXISTS(SELECT 1 FROM TaskEntity WHERE id = :id)")
    suspend fun idExists(id: Int?): Boolean
}
