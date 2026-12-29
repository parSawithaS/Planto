package com.planto.data.localDB.converter

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.fromColorLong
import androidx.compose.ui.graphics.toColorLong
import androidx.room.TypeConverter

class ColorConverter {
	@TypeConverter
	fun fromColor(color: Color?): Long? = color?.toColorLong()

	@TypeConverter
	fun toColor(color: Long?): Color? = color?.let { Color.fromColorLong(color) }
}