package com.planto.ui.components.filter

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.planto.R
import com.planto.ui.components.scrollOffset
import com.planto.ui.model.UiFilterModel
import com.planto.ui.theme.PlantoTheme
import com.planto.utils.debugLog

@Composable
fun FilterRow(
	filters: List<UiFilterModel>,
	selectedFilterId: Int,
	onFilterSelected: (Int) -> Unit,
	modifier: Modifier = Modifier,
	outlined: Boolean = false
) {
	val listState = rememberLazyListState()

	val scrollOffset = scrollOffset()
	LaunchedEffect(selectedFilterId, filters) {
		val index = filters.indexOfFirst { it.id == selectedFilterId }
		if (index >= 0) {
			debugLog("first visible index = ${listState.firstVisibleItemIndex}")
			listState.animateScrollToItem(index, scrollOffset)
		}
	}

	LazyRow(
		state = listState,
		modifier = modifier.fillMaxWidth(),
		horizontalArrangement = Arrangement.spacedBy(8.dp),
		contentPadding = PaddingValues(end = 16.dp)
	) {
		items(filters, key = { it.id }) { filter ->
			val isSelected = filter.id == selectedFilterId
			if (outlined) OutlinedFilterChip(
				stringResource(filter.nameRes), isSelected
			) { onFilterSelected(filter.id) }
			else FilledFilterChip(
				stringResource(filter.nameRes), isSelected
			) { onFilterSelected(filter.id) }

		}
	}
}

@Composable
private fun FilledFilterChip(
	name: String,
	isSelected: Boolean,
	modifier: Modifier = Modifier,
	onFilterSelected: () -> Unit
) {
	Surface(
		onClick = { onFilterSelected() },
		shape = RoundedCornerShape(16.dp),
		color = if (isSelected) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceContainerHigh,
		modifier = modifier
	) {
		Text(
			text = name,
			style = MaterialTheme.typography.labelLarge,
			color = if (isSelected) MaterialTheme.colorScheme.onPrimaryContainer else MaterialTheme.colorScheme.onSurfaceVariant,
			modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp)
		)
	}
}

@Composable
private fun OutlinedFilterChip(
	name: String,
	isSelected: Boolean,
	modifier: Modifier = Modifier,
	onFilterSelected: () -> Unit
) {
	Box(
		modifier
			.width(IntrinsicSize.Max)
			.height(38.dp)
			.padding(bottom = 6.dp)
	) {
		Surface(
			onClick = onFilterSelected,
			shape = RoundedCornerShape(16.dp),
			color = if (isSelected)
				MaterialTheme.colorScheme.primaryContainer.copy(0.3f)
			else
				MaterialTheme.colorScheme.surfaceContainer,
		) {
			Text(
				text = name,
				style = MaterialTheme.typography.labelLarge,
				color = if (isSelected) MaterialTheme.colorScheme.onPrimaryContainer
				else MaterialTheme.colorScheme.onSurfaceVariant,
				modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp),

				)

		}

		if (isSelected) {
			Box(
				modifier = Modifier
					.align(Alignment.BottomCenter)
					.fillMaxWidth()
					.height(2.dp)
					.clip(RoundedCornerShape(100))
					.background(
						Brush
							.horizontalGradient(
								listOf(
									MaterialTheme.colorScheme.primary.copy(0.8f),
									MaterialTheme.colorScheme.primary,
									MaterialTheme.colorScheme.primary.copy(0.8f)
								),
							)
					)
			)
		}
	}


}


@Composable
@Preview(showBackground = true)
private fun Preview() {
	PlantoTheme {
		FilterRow(
			listOf(UiFilterModel(1, R.string.all), UiFilterModel(2, R.string.tasks)),
			1,
			{},
			Modifier.padding(10.dp),
			true
		)
	}
}