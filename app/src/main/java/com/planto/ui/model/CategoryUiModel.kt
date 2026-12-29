package com.planto.ui.model

import androidx.annotation.StringRes
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import com.planto.R
import com.planto.ui.theme.primaryLight

/**
 * UI-only representation of a task category.
 * Real data/business logic is intentionally left out of this module.
 */
data class CategoryUiModel(
	val id: Int?,
	val name: String = "",
	val icon: ImageVector? = null,
	val color: Color? = null,
	@StringRes val nameRes: Int? = null
) {
	fun getColorPalette(): CategoryPalette? =
		color?.let { CategoryPalette.fromSourceColor(this.color) }

	companion object {
		/** Synthetic id used by the "All" filter chip. */
		const val ALL_ID = 0

		val allCategoryUiModel = CategoryUiModel(
			id = ALL_ID,
			nameRes = R.string.all_categories,
			icon = null,
			color = primaryLight
		)
	}
}
