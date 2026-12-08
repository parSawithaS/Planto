package com.planto.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.planto.R
import com.planto.ui.model.CategoryUiModel
import com.planto.ui.screens.homeScreen.HomeUiState
import com.planto.utils.isNotNull

@Composable
fun CategoryFilterRow(
	modifier: Modifier = Modifier,
	categories: List<CategoryUiModel>,
	selectedCategoryId: Int?,
	onCategorySelected: (Int) -> Unit,
	onAddCategoryClicked: (() -> Unit)? = null
) {
	LazyRow(
		modifier = modifier.fillMaxWidth(),
		horizontalArrangement = Arrangement.spacedBy(8.dp),
		contentPadding = PaddingValues(end = 16.dp),
	) {
		items(items = categories, key = { it.id }) { category ->
			CategoryChip(
				category = category,
				isSelected = category.id == selectedCategoryId,
				onClick = { onCategorySelected(category.id) },
			)
		}
		if (onAddCategoryClicked != null) {
			item(key = "add_category") {
				AddCategoryChip(onClick = onAddCategoryClicked)
			}
		}
	}
}

/*@Composable
fun CategoryFilterRow(
	modifier: Modifier = Modifier,
	state: HomeUiState,
	onCategorySelected: (Int) -> Unit,
	onAddCategoryClicked: () -> Unit
) {
	CategoryFilterRow(
		modifier = modifier,
		categories = state.categories,
		selectedCategoryId = state.selectedCategoryId,
		onCategorySelected = onCategorySelected,
		onAddCategoryClicked = onAddCategoryClicked
	)
}*/

@Composable
private fun CategoryChip(
	category: CategoryUiModel,
	isSelected: Boolean,
	onClick: () -> Unit,
	modifier: Modifier = Modifier,
) {
	val contentColor = if (isSelected) {
		MaterialTheme.colorScheme.onPrimary
	} else {
		MaterialTheme.colorScheme.onSurfaceVariant
	}

	Surface(
		onClick = onClick,
		modifier = modifier.height(40.dp),
		shape = RoundedCornerShape(16.dp),
		color = if (isSelected) {
			MaterialTheme.colorScheme.primary
		} else {
			MaterialTheme.colorScheme.surfaceContainerHigh
		},
	) {
		Row(
			modifier = Modifier.padding(start = 10.dp, end = 14.dp),
			verticalAlignment = Alignment.CenterVertically,
		) {
			if (category.icon.isNotNull()) {
				Icon(
					imageVector = category.icon!!,
					contentDescription = null,
					modifier = Modifier.size(18.dp),
					tint = contentColor,
				)
				Spacer(modifier = Modifier.width(4.dp))
			}
			Text(
				text = if (category.nameRes.isNotNull()) stringResource(category.nameRes!!) else category.name,
				style = MaterialTheme.typography.bodySmall,
				color = contentColor,
			)
		}
	}
}

@Composable
private fun AddCategoryChip(
	onClick: () -> Unit,
	modifier: Modifier = Modifier,
) {
	Surface(
		onClick = onClick,
		modifier = modifier.size(44.dp),
		shape = CircleShape,
		color = MaterialTheme.colorScheme.surfaceContainerHigh,
	) {
		Row(
			modifier = Modifier.fillMaxWidth(),
			verticalAlignment = Alignment.CenterVertically,
			horizontalArrangement = Arrangement.Center,
		) {
			Icon(
				imageVector = Icons.Outlined.Add,
				contentDescription = stringResource(R.string.add_category),
				modifier = Modifier.size(20.dp),
				tint = MaterialTheme.colorScheme.onSurface,
			)
		}
	}
}
