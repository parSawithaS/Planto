package com.planto.ui.model

import androidx.annotation.StringRes
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.GridView
import androidx.compose.ui.graphics.vector.ImageVector
import com.planto.R

/**
 * UI-only representation of a task category.
 * Real data/business logic is intentionally left out of this module.
 */
data class CategoryUiModel(
	val id: Int?, val name: String = "", val icon: ImageVector? = null,  @StringRes val nameRes: Int? = null
) {
	companion object {
		/** Synthetic id used by the "All" filter chip. */
		const val ALL_ID = 0

		val allCategoryUiModel = CategoryUiModel(
			id = ALL_ID,
			nameRes = R.string.all,
			icon = Icons.Outlined.GridView,
		)
	}
}
