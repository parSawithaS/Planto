package com.planto.utils.date

enum class SimpleDateType {
	Jalali, Georgian;

	fun isJalali() = this == SimpleDateType.Jalali
	fun isGeorgian() = this == SimpleDateType.Georgian

	companion object {
		fun fromString(value: String) = when(value) {
			Jalali.toString() -> Jalali
			Georgian.toString() -> Georgian
			else -> throw IllegalArgumentException("Invalid SimpleDateType for string \"$value\"")
		}
	}
}