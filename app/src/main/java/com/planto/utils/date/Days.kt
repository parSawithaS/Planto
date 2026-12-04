package com.planto.utils.date

import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource
import com.planto.R

enum class Days {
    Saturday, Sunday, Monday, Tuesday, Wednesday, Thursday, Friday;

    fun toInt() : Int = when(this) {
		Saturday -> 1
		Sunday -> 2
		Monday -> 3
		Tuesday -> 4
		Wednesday -> 5
		Thursday -> 6
		Friday -> 7
    }

    @Composable
    fun toDayName() : String = when(this) {
		Saturday -> stringResource(R.string.saturday)
		Sunday -> stringResource(R.string.sunday)
		Monday -> stringResource(R.string.monday)
		Tuesday -> stringResource(R.string.tuesday)
		Wednesday-> stringResource(R.string.wednesday)
		Thursday -> stringResource(R.string.thursday)
		Friday -> stringResource(R.string.friday)
    }

    companion object {
        val WEEK_FIRST_DAY = Saturday
        val WEEK_LAST_DAY = Friday

		fun Int.toDays(): Days = entries[this.mod(7)]
    }
}