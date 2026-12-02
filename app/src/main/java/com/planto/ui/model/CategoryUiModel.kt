package com.planto.ui.model

import androidx.compose.ui.graphics.vector.ImageVector

/**
 * UI-only representation of a task category.
 * Real data/business logic is intentionally left out of this module.
 */
data class CategoryUiModel(
	val id: Int,
	val name: String,
	val icon: ImageVector,
) {
	companion object {
		/** Synthetic id used by the "All" filter chip. */
		const val ALL_ID = 0
	}
}