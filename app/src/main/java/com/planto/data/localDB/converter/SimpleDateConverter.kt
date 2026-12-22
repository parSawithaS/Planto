package com.planto.data.localDB.converter

import androidx.room.TypeConverter
import com.planto.utils.simpleDate.PlantoDate
import com.planto.utils.simpleDate.SimpleDate
import com.planto.utils.simpleDate.SimpleDateRange
import com.planto.utils.simpleDate.model.SimpleDateType

class SimpleDateConverter {

	@TypeConverter
	fun fromPlantoDate(date: PlantoDate?): String? = when (date) {
		null -> null
		is PlantoDate.NormalDate -> "NORMAL:${serializeSimpleDate(date.date)}"
		is PlantoDate.DateRange -> "RANGE:${serializeSimpleDate(date.range.start)}|${
			serializeSimpleDate(
				date.range.end
			)
		}"
	}

	@TypeConverter
	fun toPlantoDate(value: String?): PlantoDate? {
		if (value.isNullOrEmpty()) return null
		return when {
			value.startsWith("NORMAL:") -> {
				val d = parseSimpleDate(value.removePrefix("NORMAL:"))
				d?.let { PlantoDate.NormalDate(it) }
			}

			value.startsWith("RANGE:") -> {
				val parts = value.removePrefix("RANGE:").split("|")
				val start = parseSimpleDate(parts.getOrNull(0))
				val end = parseSimpleDate(parts.getOrNull(1))
				if (start != null && end != null) {
					PlantoDate.DateRange(SimpleDateRange(start, end))
				} else null
			}

			else -> {
				// Backward compatibility for legacy SimpleDate strings
				val legacyDate = parseSimpleDate(value)
				legacyDate?.let { PlantoDate.NormalDate(it) }
			}
		}
	}

	private fun serializeSimpleDate(date: SimpleDate): String =
		"${date.day}/${date.month}/${date.year}/${date.min}/${date.hour}/${date.type}"

	private fun parseSimpleDate(value: String?): SimpleDate? {
		if (value.isNullOrEmpty()) return null
		val parts = value.split("/")
		if (parts.size < 6) return null
		return try {
			SimpleDate(
				parts[0].toInt(),
				parts[1].toInt(),
				parts[2].toInt(),
				parts[3].toInt(),
				parts[4].toInt(),
				SimpleDateType.fromString(parts[5])
			)
		} catch (e: Exception) {
			null
		}
	}
}
