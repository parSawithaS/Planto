package com.planto.util.date.simpleDate

import com.planto.util.date.PersianDateConvertor
import java.util.Calendar

internal val now: SimpleDate
    get() = Calendar.getInstance().let {
        SimpleDate(
            it.get(Calendar.DAY_OF_MONTH),
            (it.get(Calendar.MONTH) + 1),
            it.get(Calendar.YEAR),
            it.get(Calendar.MINUTE),
            it.get(Calendar.HOUR_OF_DAY),
        ).toJalali()
    }

fun SimpleDate.toJalali(): SimpleDate {
    val date = PersianDateConvertor.gregorianToJalali(this.year, this.month, this.day)
    return SimpleDate(date[0], date[1], date[2], this.min, this.hour)
}

fun SimpleDate.toGeorgian(): SimpleDate {
    val date = PersianDateConvertor.jalaliToGregorian(this.year, this.month, this.day)
    return SimpleDate(
        year = date[0], month = date[1], day = date[2], min = this.min, hour = this.hour
    )
}

fun SimpleDate.isBefore(other: SimpleDate = now): Boolean =
    this.toMillisecond() < other.toMillisecond() && !isDateNone()

fun SimpleDate.isAfter(other: SimpleDate = now): Boolean =
    this.toMillisecond() > other.toMillisecond() || isDateNone()

fun SimpleDate.toDateString(): String = "${this.year}/${this.month}/${this.day}"

fun SimpleDate.getMonthName() = when (month) {
    1 -> "فروردین"
    2 -> "اردیبهشت"
    3 -> "خرداد"
    4 -> "تیر"
    5 -> "مرداد"
    6 -> "شهریور"
    7 -> "مهر"
    8 -> "آبان"
    9 -> "آذر"
    10 -> "دی"
    11 -> "بهمن"
    12 -> "اسفند"
    else -> ""
}
