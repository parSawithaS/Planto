package ir.androidir.todoapp.utils.calendar

import com.planto.util.date.simpleDate.now

object CalendarYearsEct {
    fun isLeapYear(year: Int = now.year): Boolean {
        val matches = arrayOf(1, 5, 9, 13, 17, 22, 26, 30)
        val modulus = year % 33
        return matches.contains(modulus)
    }

}

