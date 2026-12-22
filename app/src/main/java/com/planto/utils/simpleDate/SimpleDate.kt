package com.planto.utils.simpleDate

import com.planto.utils.simpleDate.helpers.isAfter
import com.planto.utils.simpleDate.helpers.isBefore
import com.planto.utils.simpleDate.helpers.isDateNone
import com.planto.utils.simpleDate.model.SimpleDateType
import java.io.Serializable

// A value equal or less than 0 for all fields means "without date"
data class SimpleDate(
	val day: Int = 0,
	val month: Int = 0,
	val year: Int = 0,
	val min: Int = -1,
	val hour: Int = -1,
	val type: SimpleDateType = SimpleDateType.Jalali
) : Serializable, Comparable<Any> {

	override fun toString(): String =
		"${this.year}/${this.month}/${this.day}  ${this.hour}:${this.min}"

	override fun hashCode(): Int {
		SimpleDate()
		var result = day
		result = 31 * result + month
		result = 31 * result + year
		result = 31 * result + min
		result = 31 * result + hour
		result = 31 * result + type.hashCode()
		return result
	}

	override fun compareTo(other: Any): Int = when {
		this.isDateNone() -> -2
		this.isAfter(other as SimpleDate) -> 1
		this.isBefore(other) -> -1
		else -> 0
	}

	override fun equals(other: Any?): Boolean {
		return other is SimpleDate && this.year == other.year && this.month == other.month && this.day == other.day && this.min == other.min && this.hour == other.hour
	}
}
