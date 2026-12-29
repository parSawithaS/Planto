package com.planto.data.localDB.entity

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey
import com.planto.utils.simpleDate.PlantoDate

@Entity(
	indices = [
		Index(value = ["seriesId", "occurrenceDay"], unique = true)
	]
)
data class TaskEntity(
	@PrimaryKey(autoGenerate = true)
	val id: Int? = null,
	val title: String = "",
	val description: String = "",
	val categoryId: Int? = null,
	val dueDate: PlantoDate? = null,
	val completedDate: PlantoDate? = null,
	val createdDate: PlantoDate? = null,
	val isStarred: Boolean = false,
	val isCompleted: Boolean = false,
	val isArchived: Boolean = false,
	val seriesId: Int? = null,
	val occurrenceDay: Long? = null
)
