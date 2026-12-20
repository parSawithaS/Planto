package com.planto.ui.screens.allTasks.filter

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.Label
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.planto.R
import com.planto.ui.components.scrollOffset
import com.planto.ui.model.CategoryUiModel
import com.planto.ui.theme.PlantoTheme

@Composable
fun CategoryFilterRow(
	categories: List<CategoryUiModel>,
	selectedCategoryId: Int?,
	modifier: Modifier = Modifier,
	includeAddCategoryChip: Boolean = true,
	onCategorySelected: (Int?) -> Unit,
	onAddCategoryClicked: () -> Unit = {},
	contentPadding: PaddingValues = PaddingValues(0.dp)
) {
	val listState = rememberLazyListState()

	val scrollOffset = scrollOffset()
	LaunchedEffect(selectedCategoryId, categories) {
		val index = categories.indexOfFirst { it.id == selectedCategoryId }
		if (index >= 0) {
			listState.animateScrollToItem(index, scrollOffset)
		}
	}

	LazyRow(
		state = listState,
		modifier = modifier.fillMaxWidth(),
		horizontalArrangement = Arrangement.spacedBy(8.dp),
		contentPadding = contentPadding,
		verticalAlignment = Alignment.CenterVertically
	) {
		items(categories, key = { it.id ?: 0 }) { category ->
			CategoryChip(
				category = category,
				isSelected = category.id == selectedCategoryId,
				onClick = { onCategorySelected(category.id) }
			)
		}
		if (includeAddCategoryChip) {
			item(key = "add_category") {
				AddCategoryChip(onClick = onAddCategoryClicked)
			}
		}
	}
}

@Composable
private fun CategoryChip(
	category: CategoryUiModel,
	isSelected: Boolean,
	onClick: () -> Unit,
	modifier: Modifier = Modifier,
) {
	val containerColor by animateColorAsState(
		targetValue = if (isSelected) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceContainerHigh,
		animationSpec = tween(200),
		label = "catBg"
	)
	val contentColor by animateColorAsState(
		targetValue = if (isSelected) MaterialTheme.colorScheme.onPrimaryContainer else MaterialTheme.colorScheme.onSurfaceVariant,
		animationSpec = tween(200),
		label = "catFg"
	)

	val icon = category.icon
		?: if (category.id == CategoryUiModel.ALL_ID) Icons.AutoMirrored.Outlined.Label else null

	Surface(
		onClick = onClick,
		shape = RoundedCornerShape(10.dp),
		color = containerColor,
		contentColor = contentColor,
		border = BorderStroke(
			1.dp,
			if (isSelected) MaterialTheme.colorScheme.primary.copy(alpha = 0.5f)
			else MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f)
		),
		modifier = modifier
	) {
		Row(
			modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp),
			verticalAlignment = Alignment.CenterVertically
		) {
			if (icon != null) {
				Icon(
					imageVector = icon,
					contentDescription = null,
					modifier = Modifier.size(15.dp),
					tint = contentColor
				)
				Spacer(Modifier.width(6.dp))
			}
			Text(
				text = if (category.nameRes != null) stringResource(category.nameRes) else category.name,
				style = MaterialTheme.typography.labelLarge,
				fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium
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
		shape = RoundedCornerShape(10.dp),
		color = MaterialTheme.colorScheme.surfaceContainerHigh,
		contentColor = MaterialTheme.colorScheme.onSurfaceVariant,
		border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f)),
		modifier = modifier.height(34.dp)
	) {
		Row(
			modifier = Modifier.padding(horizontal = 10.dp),
			verticalAlignment = Alignment.CenterVertically,
			horizontalArrangement = Arrangement.Center
		) {
			Icon(
				imageVector = Icons.Outlined.Add,
				contentDescription = stringResource(R.string.add_category),
				modifier = Modifier.size(18.dp)
			)
		}
	}
}

@Preview(showBackground = true)
@Composable
private fun CategoryFilterRowPreview() {
	PlantoTheme {
		CategoryFilterRow(
			categories = listOf(CategoryUiModel.allCategoryUiModel, CategoryUiModel(1, "Work")),
			selectedCategoryId = 0,
			onCategorySelected = {},
			onAddCategoryClicked = {}
		)
	}
}
