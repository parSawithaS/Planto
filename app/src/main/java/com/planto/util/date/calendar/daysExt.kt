package ir.androidir.todoapp.utils.calendar

fun Int.toDays(): Days = Days.entries[this.mod(7)]

operator fun Days.plus(value: Days): Days {
    val result = this.toInt() + value.toInt()
    while (result > 7) {
        result - 7
    }
    return result.toDays()
}
