package com.planto.ui.screens.categoryScreen

import android.R.attr.category
import android.content.res.Configuration.UI_MODE_NIGHT_YES
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.isSystemInDarkTheme
import android.content.res.Configuration.UI_MODE_NIGHT_YES
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Category
import androidx.compose.material.icons.rounded.Code
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material.icons.rounded.School
import androidx.compose.material.icons.rounded.Work
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Category
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Work
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.runtime.getValue
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.planto.R
import com.planto.ui.components.CustomTopBar
import com.planto.ui.model.CategoryUiModel
import com.planto.ui.theme.PlantoTheme

private val CardCornerRadius = 24.dp

private val DefaultPalettes =
	CategoryPaletteGenerator.createRandomPalettes(6)


@Immutable
data class CategoryCardData(
	val id: Int,
	val title: String,
	val taskCount: Int,
	val completedCount: Int = 0,
	val icon: ImageVector,
	val palette: CategoryCardPalette,
)

private val DefaultCategories = listOf(
	CategoryCardData(
		id = 1,
		title = "Programming",
		taskCount = 12,
		completedCount = 5,
		icon = Icons.Rounded.Code,
		palette = DefaultPalettes[0],
	),
	CategoryCardData(
		id = 2,
		title = "Design",
		taskCount = 8,
		completedCount = 6,
		icon = Icons.Rounded.Palette,
		palette = DefaultPalettes[1],
	),
	CategoryCardData(
		id = 3,
		title = "Work",
		taskCount = 5,
		completedCount = 2,
		icon = Icons.Rounded.Work,
		palette = DefaultPalettes[2],
	),
	CategoryCardData(
		id = 4,
		title = "Learning",
		taskCount = 9,
		completedCount = 3,
		icon = Icons.Rounded.School,
		palette = DefaultPalettes[3],
	),
	CategoryCardData(
		id = 5,
		title = "Personal",
		taskCount = 4,
		completedCount = 1,
		icon = Icons.Rounded.Home,
		palette = DefaultPalettes[4],
	),
	CategoryCardData(
		id = 6,
		title = "Health",
		taskCount = 1,
		completedCount = 0,
		icon = Icons.Rounded.Favorite,
		palette = DefaultPalettes[5],
	),
)

private val CardCornerRadius = 24.dp

@Immutable
data class CategoryCardData(
	val id: Int,
	val title: String,
	val taskCount: Int,
	val completedCount: Int = 0,
	val icon: ImageVector,
	val palette: CategoryCardPalette,
)

@Composable
fun CategoryScreen(
	modifier: Modifier = Modifier,
	state: CategoryUiState = CategoryUiState(),
	onEvent: (CategoryUiEvent) -> Unit = {},
) {

	val categories = if (state.categories.isNotEmpty()) {
		state.categories.mapIndexed { index, model ->
			val resolvedTitle = model.nameRes?.let { stringResource(it) } ?: model.name
			val (taskCount, completedCount) = if (model.id == com.planto.ui.model.CategoryUiModel.ALL_ID) {
				state.totalTaskCount to state.completedTaskCount
			} else {
				val catTasks = state.tasks.filter { it.categoryId == model.id }
				catTasks.size to catTasks.count { it.isCompleted }
			}
			CategoryCardData(
				id = model.id ?: -(index + 1),
				title = resolvedTitle,
				taskCount = taskCount,
				completedCount = completedCount,
				icon = model.icon ?: Icons.Rounded.Category,
				palette = CategoryPaletteGenerator.getPaletteForCategory(
					(model.id ?: -(index + 1)).toString()
				)
			)
		}
	} else {
		remember { DefaultCategories }
	}

	val totalTasks = if (state.categories.isNotEmpty()) state.totalTaskCount else remember(categories) { categories.sumOf { it.taskCount } }
	val completedTasks = if (state.categories.isNotEmpty()) state.completedTaskCount else remember(categories) { categories.sumOf { it.completedCount } }

	Column(
		modifier = modifier.fillMaxSize(),
	) {
		CategoryHeader(
			totalTasks = totalTasks,
			completedTasks = completedTasks,
			modifier = Modifier
				.fillMaxWidth()
				.padding(start = 16.dp, end = 16.dp, top = 16.dp, bottom = 12.dp),
		)

		CategoryGrid(
			categories = categories,
			onCategoryClick = { category ->
				onEvent(CategoryUiEvent.CategoryClicked(category.id))
			},
			modifier = Modifier.weight(1f),
		)
	}
}

@Composable
private fun CategoryHeader(
	totalTasks: Int,
	completedTasks: Int,
	modifier: Modifier = Modifier,
) {
	Column(modifier = modifier) {
		Text(
			text = stringResource(R.string.categories),
			style = MaterialTheme.typography.headlineMedium,
			color = MaterialTheme.colorScheme.onBackground,
		)
		Spacer(modifier = Modifier.height(4.dp))
		Text(
			text = stringResource(R.string.tasks_summary, totalTasks, completedTasks),
			style = MaterialTheme.typography.bodyMedium,
			color = MaterialTheme.colorScheme.onSurfaceVariant,
		)
	}
}

@Composable
fun CategoryGrid(
	categories: List<CategoryCardData>,
	modifier: Modifier = Modifier,
	onCategoryClick: (CategoryCardData) -> Unit = {},
) {
	LazyVerticalGrid(
		columns = GridCells.Adaptive(minSize = 152.dp),
		modifier = modifier.fillMaxWidth(),
		contentPadding = PaddingValues(
			start = 16.dp,
			end = 16.dp,
			top = 8.dp,
			bottom = 96.dp, // Clear bottom floating action button
		),
		horizontalArrangement = Arrangement.spacedBy(14.dp),
		verticalArrangement = Arrangement.spacedBy(16.dp),
	) {
		items(
			items = categories,
			key = { it.id },
		) { category ->
			CategoryGridItem(
				category = category,
				onClick = { onCategoryClick(category) },
				modifier = Modifier.animateItem(),
			)
		}
	}
}

@Composable
fun CategoryGridItem(
	category: CategoryCardData,
	modifier: Modifier = Modifier,
	state: CategoryUiState = CategoryUiState(),
	onEvent: (CategoryUiEvent) -> Unit = {},
	onClick: () -> Unit = {},
) {
	val categories = state.categories.mapIndexed { index, model ->
		val resolvedTitle = model.nameRes?.let { stringResource(it) } ?: model.name
		val (taskCount, completedCount) = if (model.id == CategoryUiModel.ALL_ID) {
			state.totalTaskCount to state.completedTaskCount
		} else {
			val catTasks = state.tasks.filter { it.categoryId == model.id }
			catTasks.size to catTasks.count { it.isCompleted }
		}
		val categoryId = model.id ?: -(index + 1)
		CategoryCardData(
			id = categoryId,
			title = resolvedTitle,
			taskCount = taskCount,
			completedCount = completedCount,
			icon = model.icon ?: Icons.Rounded.Category,
			palette = CategoryPaletteGenerator.getPaletteForCategory(categoryId.toString()),
		)
	}

	Column(
		modifier = modifier
			.fillMaxSize()
			.padding(16.dp),
		verticalArrangement = Arrangement.spacedBy(12.dp)
	) {
		CustomTopBar(stringResource(R.string.categories))
		CategoryHeader(
			totalTasks = state.totalTaskCount,
			completedTasks = state.completedTaskCount,
			modifier = Modifier
				.fillMaxWidth()
				.padding(start = 16.dp, end = 16.dp, top = 16.dp, bottom = 12.dp),
		)

		CategoryGrid(
			categories = categories,
			onCategoryClick = { category ->
				onEvent(CategoryUiEvent.CategoryClicked(category.id))
			},
			modifier = Modifier.weight(1f),
		)
	}
}

@Composable
private fun CategoryHeader(
	totalTasks: Int,
	completedTasks: Int,
	modifier: Modifier = Modifier,
) {
	Column(modifier = modifier) {
		Text(
			text = stringResource(R.string.categories),
			style = MaterialTheme.typography.headlineMedium,
			color = MaterialTheme.colorScheme.onBackground,
		)
		Spacer(modifier = Modifier.height(4.dp))
		Text(
			text = stringResource(R.string.tasks_summary, totalTasks, completedTasks),
			style = MaterialTheme.typography.bodyMedium,
			color = MaterialTheme.colorScheme.onSurfaceVariant,
		)
	val darkTheme = isSystemInDarkTheme()
	val containerColor = category.palette.container(darkTheme)
	val badgeColor = category.palette.badge(darkTheme)
	val accentColor = category.palette.accent(darkTheme)
	val titleColor = category.palette.title(darkTheme)
	val subtitleColor = category.palette.subtitle(darkTheme)

	val subtitleText = if (category.taskCount == 0) {
		stringResource(R.string.no_tasks)
	} else {
		pluralStringResource(R.plurals.section_task_count, category.taskCount, category.taskCount)
	}

	val targetProgress = if (category.taskCount > 0) {
		(category.completedCount.toFloat() / category.taskCount.toFloat()).coerceIn(0f, 1f)
	} else {
		0f
	}
	val animatedProgress by animateFloatAsState(
		targetValue = targetProgress,
		label = "category_progress",
	)

	Card(
		onClick = onClick,
		modifier = modifier.fillMaxWidth(),
		shape = RoundedCornerShape(CardCornerRadius),
		colors = CardDefaults.cardColors(
			containerColor = containerColor,
			contentColor = titleColor,
		),
		border = BorderStroke(
			width = 1.dp,
			color = accentColor.copy(alpha = if (darkTheme) 0.16f else 0.10f),
		),
		elevation = CardDefaults.cardElevation(
			defaultElevation = if (darkTheme) 0.dp else 1.dp,
		),
	) {
		Column(
			modifier = Modifier
				.fillMaxWidth()
				.padding(12.dp),
		) {
			Row(
				modifier = Modifier.fillMaxWidth(),
				verticalAlignment = Alignment.CenterVertically,
				horizontalArrangement = Arrangement.spacedBy(8.dp),
			) {
				Surface(
					modifier = Modifier.size(34.dp),
					shape = CircleShape,
					color = badgeColor,
					shadowElevation = if (darkTheme) 0.dp else 1.dp,
				) {
					Box(contentAlignment = Alignment.Center) {
						Icon(
							imageVector = category.icon,
							contentDescription = null,
							modifier = Modifier.size(18.dp),
							tint = accentColor,
						)
					}
				}
				Text(
					text = category.title,
					modifier = Modifier.weight(1f),
					style = MaterialTheme.typography.titleSmall,
					fontWeight = FontWeight.SemiBold,
					color = titleColor,
					maxLines = 1,
					overflow = TextOverflow.Ellipsis,
				)
			}

			Spacer(modifier = Modifier.height(14.dp))

			Row(
				modifier = Modifier.fillMaxWidth(),
				horizontalArrangement = Arrangement.SpaceBetween,
				verticalAlignment = Alignment.CenterVertically,
			) {
				Text(
					text = subtitleText,
					style = MaterialTheme.typography.bodySmall,
					color = subtitleColor,
					maxLines = 1,
					overflow = TextOverflow.Ellipsis,
				)
				if (category.taskCount > 0) {
					Text(
						text = "${category.completedCount}/${category.taskCount}",
						style = MaterialTheme.typography.labelSmall,
						color = subtitleColor,
						fontWeight = FontWeight.Medium,
					)
				}
			}

			Spacer(modifier = Modifier.height(8.dp))

			if (category.taskCount > 0) {
				Box(
					modifier = Modifier
						.fillMaxWidth()
						.height(4.dp)
						.clip(CircleShape)
						.background(accentColor.copy(alpha = if (darkTheme) 0.22f else 0.16f)),
				) {
					Box(
						modifier = Modifier
							.fillMaxWidth(animatedProgress)
							.fillMaxHeight()
							.clip(CircleShape)
							.background(accentColor),
					)
				}
			}
		}
	}
}

@Preview(showBackground = true, showSystemUi = true, name = "Light")
@Composable
fun CategoryGrid(
	categories: List<CategoryCardData>,
	modifier: Modifier = Modifier,
	onCategoryClick: (CategoryCardData) -> Unit = {},
) {
	LazyVerticalGrid(
		columns = GridCells.Adaptive(minSize = 152.dp),
		modifier = modifier.fillMaxWidth(),
		contentPadding = PaddingValues(
			start = 16.dp,
			end = 16.dp,
			top = 8.dp,
			bottom = 96.dp,
		),
		horizontalArrangement = Arrangement.spacedBy(14.dp),
		verticalArrangement = Arrangement.spacedBy(16.dp),
	) {
		items(
			items = categories,
			key = { it.id },
		) { category ->
			CategoryGridItem(
				category = category,
				onClick = { onCategoryClick(category) },
				modifier = Modifier.animateItem(),
			)
		}
	}
}

@Composable
fun CategoryGridItem(
	category: CategoryCardData,
	modifier: Modifier = Modifier,
	onClick: () -> Unit = {},
) {
	val darkTheme = isSystemInDarkTheme()
	val containerColor = category.palette.container(darkTheme)
	val badgeColor = category.palette.badge(darkTheme)
	val accentColor = category.palette.accent(darkTheme)
	val titleColor = category.palette.title(darkTheme)
	val subtitleColor = category.palette.subtitle(darkTheme)

	val subtitleText = if (category.taskCount == 0) {
		stringResource(R.string.no_tasks)
	} else {
		pluralStringResource(R.plurals.section_task_count, category.taskCount, category.taskCount)
	}

	val targetProgress = if (category.taskCount > 0) {
		(category.completedCount.toFloat() / category.taskCount.toFloat()).coerceIn(0f, 1f)
	} else {
		0f
	}
	val animatedProgress by animateFloatAsState(
		targetValue = targetProgress,
		label = "category_progress",
	)

	Card(
		onClick = onClick,
		modifier = modifier.fillMaxWidth(),
		shape = RoundedCornerShape(CardCornerRadius),
		colors = CardDefaults.cardColors(
			containerColor = containerColor,
			contentColor = titleColor,
		),
		border = BorderStroke(
			width = 1.dp,
			color = accentColor.copy(alpha = if (darkTheme) 0.16f else 0.10f),
		),
		elevation = CardDefaults.cardElevation(
			defaultElevation = if (darkTheme) 0.dp else 1.dp,
		),
	) {
		Column(
			modifier = Modifier
				.fillMaxWidth()
				.padding(12.dp),
		) {
			Row(
				modifier = Modifier.fillMaxWidth(),
				verticalAlignment = Alignment.CenterVertically,
				horizontalArrangement = Arrangement.spacedBy(8.dp),
			) {
				Surface(
					modifier = Modifier.size(34.dp),
					shape = CircleShape,
					color = badgeColor,
					shadowElevation = if (darkTheme) 0.dp else 1.dp,
				) {
					Box(contentAlignment = Alignment.Center) {
						Icon(
							imageVector = category.icon,
							contentDescription = null,
							modifier = Modifier.size(18.dp),
							tint = accentColor,
						)
					}
				}
				Text(
					text = category.title,
					modifier = Modifier.weight(1f),
					style = MaterialTheme.typography.titleSmall,
					fontWeight = FontWeight.SemiBold,
					color = titleColor,
					maxLines = 1,
					overflow = TextOverflow.Ellipsis,
				)
			}

			Spacer(modifier = Modifier.height(14.dp))

			Row(
				modifier = Modifier.fillMaxWidth(),
				horizontalArrangement = Arrangement.SpaceBetween,
				verticalAlignment = Alignment.CenterVertically,
			) {
				Text(
					text = subtitleText,
					style = MaterialTheme.typography.bodySmall,
					color = subtitleColor,
					maxLines = 1,
					overflow = TextOverflow.Ellipsis,
				)
				if (category.taskCount > 0) {
					Text(
						text = "${category.completedCount}/${category.taskCount}",
						style = MaterialTheme.typography.labelSmall,
						color = subtitleColor,
						fontWeight = FontWeight.Medium,
					)
				}
			}

			Spacer(modifier = Modifier.height(8.dp))

			if (category.taskCount > 0) {
				Box(
					modifier = Modifier
						.fillMaxWidth()
						.height(4.dp)
						.clip(CircleShape)
						.background(accentColor.copy(alpha = if (darkTheme) 0.22f else 0.16f)),
				) {
					Box(
						modifier = Modifier
							.fillMaxWidth(animatedProgress)
							.fillMaxHeight()
							.clip(CircleShape)
							.background(accentColor),
					)
				}
			}
		}
	}
}

@Preview(showBackground = true, showSystemUi = true, name = "Light")
@Composable
private fun CategoryScreenPreview() {
	PlantoTheme(darkTheme = false) {
		Surface(color = MaterialTheme.colorScheme.background) {
			CategoryScreen()
		}
	}
}

@Preview(
	showBackground = true,
	showSystemUi = true,
	uiMode = UI_MODE_NIGHT_YES,
	name = "Dark",
)
@Composable
private fun CategoryScreenDarkPreview() {
	PlantoTheme(darkTheme = true) {
		Surface(color = MaterialTheme.colorScheme.background) {
			CategoryScreen()
		}
	PlantoTheme {
		CategoryScreen(
			state = CategoryUiState(),
			onEvent = {}
		)
	PlantoTheme(darkTheme = false) {
		Surface(color = MaterialTheme.colorScheme.background) {
			CategoryScreen(
				state = CategoryUiState(
					categories = listOf(
						CategoryUiModel(id = 1, name = "Work", icon = Icons.Rounded.Work),
						CategoryUiModel(id = 2, name = "Personal", icon = Icons.Rounded.Home),
					),
					totalTaskCount = 5,
					completedTaskCount = 2,
				)
			)
		}
	}
}

@Preview(
	showBackground = true,
	showSystemUi = true,
	uiMode = UI_MODE_NIGHT_YES,
	name = "Dark",
)
@Composable
private fun CategoryScreenDarkPreview() {
	PlantoTheme(darkTheme = true) {
		Surface(color = MaterialTheme.colorScheme.background) {
			CategoryScreen(
				state = CategoryUiState(
					categories = listOf(
						CategoryUiModel(id = 1, name = "Work", icon = Icons.Rounded.Work),
						CategoryUiModel(id = 2, name = "Personal", icon = Icons.Rounded.Home),
					),
					totalTaskCount = 5,
					completedTaskCount = 2,
				)
			)
		}
	}
}

