package com.planto.data.localDB.entity

import androidx.compose.ui.graphics.vector.ImageVector
import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity
data class CategoryEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Int? = null,
    val name: String = "",
    val icon: ImageVector? = null,
    val nameRes: Int = 0,
)
