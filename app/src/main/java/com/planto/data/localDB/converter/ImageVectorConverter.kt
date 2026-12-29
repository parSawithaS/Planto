package com.planto.data.localDB.converter

import androidx.compose.ui.graphics.vector.ImageVector
import androidx.room.TypeConverter
import com.planto.data.CategoryResources
import com.planto.utils.isNull
import com.planto.utils.warningLog

class ImageVectorConverter {
	@TypeConverter
	fun fromImageVector(vector: ImageVector?): String? = vector?.name

	@TypeConverter
	fun toImageVector(string: String?): ImageVector? = getByVectorName(string)

	private fun getByVectorName(name: String?): ImageVector? {
		if (name.isNull()) return null
		CategoryResources.iconsOutlined.forEach { if (name == it.name) return it }
		CategoryResources.iconsFilled.forEach { if (name == it.name) return it }

		warningLog("Invalid vector name : $name")
		return null
	}
}