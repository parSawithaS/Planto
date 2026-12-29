package com.planto.data.localDB.converter

import androidx.room.TypeConverter
import com.planto.domain.recurrence.Daily
import com.planto.domain.recurrence.MissedPolicy
import com.planto.domain.recurrence.Monthly
import com.planto.domain.recurrence.RepetitionRule
import com.planto.domain.recurrence.SelectedDates
import com.planto.domain.recurrence.Weekly
import com.planto.domain.recurrence.Yearly
import java.time.DayOfWeek
import java.time.LocalDate

/**
 * Room TypeConverter for serializing and deserializing RepetitionRule and MissedPolicy objects
 * to and from database-compatible string representations.
 */
class RepetitionRuleConverter {

	@TypeConverter
	fun fromRepetitionRule(rule: RepetitionRule?): String? {
		if (rule == null) return null
		return when (rule) {
			is Daily -> "DAILY:${rule.interval}"
			is Weekly -> "WEEKLY:${rule.interval}:${rule.days.joinToString(",") { it.name }}"
			is Monthly -> "MONTHLY:${rule.interval}"
			is Yearly -> "YEARLY:${rule.interval}"
			is SelectedDates -> "DATES:${rule.dates.joinToString(",") { it.toEpochDay().toString() }}"
		}
	}

	@TypeConverter
	fun toRepetitionRule(value: String?): RepetitionRule? {
		if (value.isNullOrEmpty()) return null
		val parts = value.split(":")
		if (parts.isEmpty()) return null
		return try {
			when (parts[0]) {
				"DAILY" -> Daily(parts.getOrNull(1)?.toInt() ?: 1)
				"WEEKLY" -> {
					val interval = parts.getOrNull(1)?.toInt() ?: 1
					val daysStr = parts.getOrNull(2) ?: ""
					val days = if (daysStr.isEmpty()) emptySet() else daysStr.split(",").map { DayOfWeek.valueOf(it) }.toSet()
					Weekly(interval, days)
				}
				"MONTHLY" -> Monthly(parts.getOrNull(1)?.toInt() ?: 1)
				"YEARLY" -> Yearly(parts.getOrNull(1)?.toInt() ?: 1)
				"DATES" -> {
					val datesStr = parts.getOrNull(1) ?: ""
					val dates = if (datesStr.isEmpty()) emptySet() else datesStr.split(",").map { LocalDate.ofEpochDay(it.toLong()) }.toSet()
					SelectedDates(dates)
				}
				else -> null
			}
		} catch (e: Exception) {
			null
		}
	}

	@TypeConverter
	fun fromMissedPolicy(policy: MissedPolicy?): String? = policy?.name

	@TypeConverter
	fun toMissedPolicy(value: String?): MissedPolicy? {
		if (value.isNullOrEmpty()) return null
		return try {
			MissedPolicy.valueOf(value)
		} catch (e: Exception) {
			null
		}
	}
}
