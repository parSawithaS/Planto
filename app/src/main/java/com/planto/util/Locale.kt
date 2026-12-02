package ir.androidir.gofteh.ui.utils

import androidx.compose.runtime.staticCompositionLocalOf
import java.util.Locale

enum class Locales {
    En,Fa;

    companion object {
        fun fromString(value: String): Locales = when(value) {
            "en" -> En
            "fa" -> Fa
            else -> Fa
        }


    }
}

fun Locales.toString(value: Locales): String = when(value) {
    Locales.En -> "en"
    Locales.Fa -> "fa"
}

val LocalLocale = staticCompositionLocalOf { Locale.getDefault() }