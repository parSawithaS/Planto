package com.planto.data.localDB.converter

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Category
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.room.TypeConverter

class ImageVectorConverter {
	@TypeConverter
	fun fromImageVector(vector: ImageVector?): String? =
		"vector"

	@TypeConverter
	fun toImageVector(string: String?): ImageVector? = when(string) {
		else -> Icons.Default.Category
	}
}