package com.planto.data.localDB.dao

import androidx.room.Dao
import androidx.room.Query
import androidx.room.Update
import com.planto.data.localDB.entity.CategoryEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface CategoryDao : BaseDao<CategoryEntity> {
    @Query("SELECT * FROM CategoryEntity")
    fun selectAll(): Flow<List<CategoryEntity>>

    @Query("SELECT * FROM CategoryEntity WHERE id = :id")
    suspend fun selectItem(id: Int): CategoryEntity

    @Query("DELETE FROM CategoryEntity WHERE id = :id")
    suspend fun deleteCategory(id: Int)

    @Query("SELECT EXISTS(SELECT 1 FROM CategoryEntity WHERE id = :id)")
    suspend fun idExists(id: Int?): Boolean
}