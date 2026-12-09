package com.planto.data.localDB.entity

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.planto.utils.date.SimpleDate

@Entity
data class TaskEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Int? = null,
    val title: String = "",
    val description: String = "",
    val categoryId: Int? = null,
    val dueDate: SimpleDate? = null,
    val completedDate: SimpleDate? = null,
    val createdDate: SimpleDate? = null,
    val isStarred: Boolean = false,
    val isCompleted: Boolean = false,
    val isArchived: Boolean = false
)