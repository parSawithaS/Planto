package com.planto.utils.simpleDate.model

enum class SimpleDateType {
	Jalali, Georgian;

	fun isJalali() = this == Jalali
	fun isGeorgian() = this == Georgian

	companion object {
		fun fromString(value: String) = when (value) {
			Jalali.toString() -> Jalali
			Georgian.toString() -> Georgian
			else -> throw IllegalArgumentException("Invalid SimpleDateType for string \"$value\"")
		}
	}
}