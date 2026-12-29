package com.planto.ui.components.filter

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.Tag
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.planto.R
import com.planto.ui.components.scrollOffset
import com.planto.ui.model.CategoryPalette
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

//val containerColor by animateColorAsState(
//	targetValue = if (isSelected) MaterialTheme.colorScheme.primary
//	else  MaterialTheme.colorScheme.surfaceContainerHigh,
//	animationSpec = tween(200),
//	label = "catBg"
//)
//val contentColor by animateColorAsState(
//	targetValue = if (isSelected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurfaceVariant,
//	animationSpec = tween(200),
//	label = "catFg"
//)
//val markerColor by animateColorAsState(
//	targetValue = if (isSelected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.primary,
//	animationSpec = tween(200),
//	label = "catMarker"
//)


@Composable
private fun CategoryChip(
	category: CategoryUiModel,
	isSelected: Boolean,
	onClick: () -> Unit,
	modifier: Modifier = Modifier,
) {
	val palette = category.getColorPalette() ?: CategoryPalette.getPlainPalette()
	val containerColor by animateColorAsState(
		targetValue = if (isSelected) palette.accent()
		else palette.container().copy(0.5f),
		animationSpec = tween(200),
		label = "catBg"
	)
	val contentColor by animateColorAsState(
		targetValue = if (isSelected) palette.badge() else palette.accent(),
		animationSpec = tween(200),
		label = "catFg"
	)
	val markerColor by animateColorAsState(
		targetValue = if (isSelected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.primary,
		animationSpec = tween(200),
		label = "catMarker"
	)

	val icon = category.icon
		?: if (category.id == CategoryUiModel.ALL_ID) Icons.Outlined.Tag else null

	Surface(
		onClick = onClick,
		shape = RoundedCornerShape(50),
		color = containerColor,
		contentColor = contentColor,
		tonalElevation = if (isSelected) 2.dp else 0.dp,
		border = null,
		modifier = modifier
	) {
		Row(
			modifier = Modifier.padding(
				start = if (icon != null) 10.dp else 12.dp,
				end = 14.dp,
				top = 7.dp,
				bottom = 7.dp
			),
			verticalAlignment = Alignment.CenterVertically
		) {
			if (icon != null) {
				Icon(
					imageVector = icon,
					contentDescription = null,
					modifier = Modifier.size(16.dp),
				)
			} else {
				Box(
					modifier = Modifier
						.size(8.dp)
						.clip(CircleShape)
						.background(contentColor.copy(alpha = if (isSelected) 1f else 0.7f))
				)
			}
			Spacer(Modifier.width(7.dp))
			Text(
				text = if (category.nameRes != null) stringResource(category.nameRes) else category.name,
				style = MaterialTheme.typography.labelLarge,
				fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Medium,
				maxLines = 1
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
		shape = CircleShape,
		color = Color.Transparent,
		contentColor = MaterialTheme.colorScheme.primary,
		border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.45f)),
		modifier = modifier.size(34.dp)
	) {
		Box(contentAlignment = Alignment.Center) {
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
			categories = listOf(
				CategoryUiModel.allCategoryUiModel,
				CategoryUiModel(1, "Work"),
				CategoryUiModel(2, "Personal")
			),
			selectedCategoryId = 1,
			onCategorySelected = {},
			onAddCategoryClicked = {}
		)
	}
}
