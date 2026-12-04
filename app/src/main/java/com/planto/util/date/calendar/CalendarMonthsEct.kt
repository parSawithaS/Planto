package ir.androidir.todoapp.utils.calendar

import com.planto.util.date.SimpleDate
import ir.androidir.todoapp.utils.calendar.CalendarYearsEct.isLeapYear

object CalendarMonthsEct {
    fun getMaxMonthDays(month: Int = SimpleDate.now.month, leapYear: Boolean = isLeapYear()): Int {
        return if (leapYear) {
            if (month <= 6) 31
            else 30
        } else {
            if (month <= 6) 31
            else if (month == 12) 29
            else 30
        }
    }
}