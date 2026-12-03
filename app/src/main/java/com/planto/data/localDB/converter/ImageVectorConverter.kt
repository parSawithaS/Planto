package com.planto.data.localDB.converter

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Category
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.room.TypeConverter
import com.planto.util.date.simpleDate.SimpleDate
import ir.androidir.todoapp.utils.ext.toDaysList

class ImageVectorConverter {
	@TypeConverter
	fun fromImageVector(vector: ImageVector?): String? =
		"vector"

	@TypeConverter
	fun toImageVector(string: String?): ImageVector? = when(string) {
		else -> Icons.Default.Category
	}
}