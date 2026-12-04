package com.planto.data.localDB.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Update
import com.planto.data.localDB.entity.TaskEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface BaseDao<T> {
    @Insert
    suspend fun insert(model: T) : Long

    @Update
    suspend fun update(model: T)

    @Delete
    suspend fun delete(model: T)
}