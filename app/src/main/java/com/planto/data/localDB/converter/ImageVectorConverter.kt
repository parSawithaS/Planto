package com.planto.data.localDB.converter

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Category
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.room.TypeConverter

class ImageVectorConverter {
	@TypeConverter
	fun fromImageVector(vector: ImageVector?): String? = vector?.name

	@TypeConverter
	fun toImageVector(string: String?): ImageVector? = when (string) {
		Icons.Default.Category.name -> Icons.Default.Category
		else -> null
	}
}