package ir.androidir.todoapp.utils.ext

import android.view.View
import androidx.compose.foundation.gestures.snapping.SnapPosition
import ir.androidir.todoapp.utils.calendar.Days

fun String.safeSubstring(range: Int): String = if (this.length >= range) this.substring(0, range)
else this

/**If the string value is equals to 'check' return 'value', otherwise return 'string' **/
fun String.getIf(check: String, value: String): String = if (this == check) value else this

fun String.ifNotBlank(block: String.() -> Unit) = if (this.isNotBlank()) block() else Unit

fun String.ellipsize(size: Int, direction: String = "end") = when(direction) {
    "end" -> if (this.length > size) this.safeSubstring(size) + "..." else this
    "start" -> if (this.length > size) "..." + this.safeSubstring(size) else this
    else -> throw IllegalArgumentException("Ellipsize direction not found")
}

//fun String.toLanguage(): Language = when (this) {
//    "en" -> Language.En
//    "fa" -> Language.Fa
//    else -> throw IllegalStateException("Language for this string doesn't exist")
//}
//
//fun String.toTheme(): Themes = when (this) {
//    "light" -> Themes.Light
//    "dark" -> Themes.Dark
//    "default" -> Themes.Default
//    else -> throw IllegalStateException("Theme for this string doesn't exist")
//}

fun String.toDaysList(): List<Days> {
    return removeSurrounding("[", "]").split(", ").mapNotNull { dayString ->
            try {
                Days.valueOf(dayString)
            } catch (e: IllegalArgumentException) {
                println("Warning: Invalid day name: $dayString")
                null
            }
        }
}