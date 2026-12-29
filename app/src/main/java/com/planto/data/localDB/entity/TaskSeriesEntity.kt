package com.planto.data.localDB.entity

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.planto.domain.recurrence.MissedPolicy
import com.planto.domain.recurrence.RepetitionRule
import com.planto.utils.simpleDate.PlantoDate

/**
 * Entity representing a repeating task series containing its recurrence rule, missed policy, anchor date,
 * template fields, generatedUntil horizon, and lastSyncDay.
 */
@Entity
data class TaskSeriesEntity(
	@PrimaryKey(autoGenerate = true)
	val id: Int? = null,
	/** Repetition rule (Daily, Weekly, Monthly, Yearly, SelectedDates) defining the recurrence pattern. */
	val rule: RepetitionRule,
	/** Policy (SKIP or KEEP_LATEST) for handling missed occurrences. */
	val missedPolicy: MissedPolicy = MissedPolicy.SKIP,
	/** Anchor date and calendar system determining where the series calculation starts. */
	val anchorDate: PlantoDate,
	val title: String = "",
	val description: String = "",
	val categoryId: Int? = null,
	val isStarred: Boolean = false,
	/** Epoch day limit up to which future task instances have been generated. */
	val generatedUntil: Long,
	/** Epoch day of the last date synchronization. */
	val lastSyncDay: Long
)
