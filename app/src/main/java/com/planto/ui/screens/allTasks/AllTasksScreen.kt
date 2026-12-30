@file:OptIn(ExperimentalMaterial3Api::class)

package com.planto.ui.screens.allTasks

import android.annotation.SuppressLint
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.outlined.Clear
import androidx.compose.material.icons.outlined.FilterList
import androidx.compose.material.icons.outlined.KeyboardArrowDown
import androidx.compose.material.icons.outlined.KeyboardArrowUp
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SearchBar
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.material3.rememberSearchBarState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.planto.R
import com.planto.ui.components.ScreenHorizontalPadding
import com.planto.ui.components.scaffoldItems.AddFab
import com.planto.ui.components.task.ConcretedTaskSection
import com.planto.ui.components.task.EmptyTaskState
import com.planto.ui.components.task.TaskItemEvent
import com.planto.ui.components.task.TaskSectionEvent
import com.planto.ui.model.CategoryUiModel
import com.planto.ui.model.task.TaskDateFilter
import com.planto.ui.model.task.TaskDateFilter.AllDates
import com.planto.ui.model.task.TaskDateFilter.Completed
import com.planto.ui.model.task.TaskDateFilter.Doing
import com.planto.ui.model.task.TaskDateFilter.NoDate
import com.planto.ui.model.task.TaskDateFilter.Overdue
import com.planto.ui.model.task.TaskDateFilter.Past
import com.planto.ui.model.task.TaskDateFilter.Today
import com.planto.ui.model.task.TaskDateFilter.Upcoming
import com.planto.ui.model.task.TaskSectionUiModel
import com.planto.ui.model.task.TaskStatusFilter
import com.planto.ui.components.filter.CategoryFilterRow
import com.planto.ui.components.filter.TaskDateFilterSelector
import com.planto.ui.components.filter.TaskStatusSelector
import com.planto.ui.screens.allTasks.state.AllTasksUiEvent
import com.planto.ui.screens.allTasks.state.AllTasksUiState
import com.planto.ui.theme.PlantoTheme
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.time.Duration.Companion.seconds

@SuppressLint("LocalContextGetResourceValueCall")
@Composable
fun AllTasksScreen(
	state: AllTasksUiState,
	onEvent: (AllTasksUiEvent) -> Unit,
	modifier: Modifier = Modifier,
) {
	val onSectionsEvent: (TaskSectionEvent, TaskSectionUiModel) -> Unit = { event, section ->
		when (event) {
			is TaskSectionEvent.TaskEvent -> {
				when (event.event) {
					TaskItemEvent.OnClick -> {
						onEvent(AllTasksUiEvent.TaskClicked(event.taskId))
					}

					TaskItemEvent.OnCompletionToggle -> onEvent(
						AllTasksUiEvent.TaskCompletionToggled(event.taskId)
					)

					TaskItemEvent.OnArchiveToggle -> onEvent(
						AllTasksUiEvent.TaskArchiveClicked(
							true
						)
					)

					TaskItemEvent.OnDelete -> onEvent(
						AllTasksUiEvent.TaskDeleteClicked(
							true
						)
					)

					TaskItemEvent.OnStarToggle -> onEvent(
						AllTasksUiEvent.TaskStarToggled(event.taskId)
					)
				}
			}

			is TaskSectionEvent.OnHeaderOptionClicked -> onEvent(
				AllTasksUiEvent.TaskSectionOptionClicked(event.section)
			)
			is TaskSectionEvent.OnSeeAllClicked -> onEvent(
				AllTasksUiEvent.DateFilterSelected(event.section.type)
			)
			is TaskSectionEvent.OnToggle -> onEvent(
				AllTasksUiEvent.DateSectionToggled(
					section.type
				)
			)
		}
	}

	Box(modifier = modifier.fillMaxSize()) {
		LazyColumn(
			modifier = Modifier.fillMaxSize(),
			contentPadding = PaddingValues(top = 12.dp, bottom = 88.dp)
		) {
			// 9.1 Header
			item(key = "header") {
				AllTasksHeader(
					totalTaskCount = state.totalTaskCount,
					searchVisibility = state.searchVisibilityState,
					searchText = state.filters.searchText,
					onBackClick = { onEvent(AllTasksUiEvent.PopBackStack) },
					onSearchClick = { onEvent(AllTasksUiEvent.SearchClicked(it)) },
					onSearchTextChanged = { onEvent(AllTasksUiEvent.SearchTextChanged(it)) },
					onSortClick = { onEvent(AllTasksUiEvent.SortOptionClicked(true)) },
					modifier = Modifier.padding(horizontal = ScreenHorizontalPadding)
				)
			}

			item { Spacer(Modifier.height(16.dp)) }

			// 9.2 A. Status Segmented Control
			item(key = "status_selector") {
				TaskStatusSelector(
					selectedStatus = state.filters.selectedStatus,
					onStatusSelected = { onEvent(AllTasksUiEvent.StatusSelected(it)) },
					activeCount = state.activeTaskCount,
					completedCount = state.completedTaskCount,
					modifier = Modifier.padding(horizontal = ScreenHorizontalPadding)
				)
			}

			item { Spacer(Modifier.height(12.dp)) }

			// 9.2 B. Due Date FilterChips
			item(key = "date_filters") {
				TaskDateFilterSelector(
					selectedStatus = state.filters.selectedStatus,
					selectedFilter = state.filters.dateFilter,
					onFilterSelected = { onEvent(AllTasksUiEvent.DateFilterSelected(it)) },
					modifier = Modifier.padding(start = ScreenHorizontalPadding)
				)
			}

			item { Spacer(Modifier.height(12.dp)) }

			// 9.2 C. Category Selector
			item(key = "category_filters") {
				CategoryFilterRow(
					modifier = Modifier.padding(start = ScreenHorizontalPadding),
					categories = state.categories,
					selectedCategoryId = state.filters.selectedCategoryId,
					includeAddCategoryChip = true,
					onCategorySelected = { onEvent(AllTasksUiEvent.CategorySelected(it)) },
					onAddCategoryClicked = { onEvent(AllTasksUiEvent.AddCategoryClicked(true)) })
			}

			item { Spacer(Modifier.height(16.dp)) }

			val isCategoryFiltered =
				state.filters.selectedCategoryId != null && state.filters.selectedCategoryId != CategoryUiModel.ALL_ID
			val isDateFiltered = state.filters.dateFilter != TaskDateFilter.AllDates
			val isSearchFiltered =
				state.filters.searchText.isNotBlank() && state.searchVisibilityState
			val isAnyFilterSet = isCategoryFiltered || isDateFiltered || isSearchFiltered

			if (isAnyFilterSet) {
				item(key = "clear_filters_top_button") {
					Row(
						modifier = Modifier
							.fillMaxWidth()
							.padding(horizontal = ScreenHorizontalPadding),
						horizontalArrangement = Arrangement.Start
					) {
						Text(
							text = stringResource(R.string.clear_filters),
							style = MaterialTheme.typography.bodyMedium,
							color = MaterialTheme.colorScheme.primary,
							textDecoration = TextDecoration.Underline,
							fontWeight = FontWeight.Medium,
							modifier = Modifier
								.clickable { onEvent(AllTasksUiEvent.ClearFiltersClicked) }
								.padding(4.dp))
					}
					Spacer(Modifier.height(8.dp))
				}
			} else {
				item { Spacer(Modifier.height(4.dp)) }
			}

			val selectedCategory =
				state.categories.find { it.id == state.filters.selectedCategoryId }

			// 9.4 Task List
			val isGroupedView = state.groupedActiveSections.isNotEmpty()
			if (isGroupedView) {
				// Chronological Grouped Sections
				var anyTaskInGroups = false
				state.groupedActiveSections.forEach { section ->
					if (section.tasks.isNotEmpty()) {
						anyTaskInGroups = true
						item(key = "group_header_${section.type}") {
							val titleRes = when (section.type) {
								Overdue -> R.string.overdue
								Today -> R.string.today
								Upcoming -> R.string.upcoming
								Past -> R.string.past
								AllDates -> R.string.all_dates
								Completed -> R.string.completed
								Doing -> R.string.doing
								NoDate -> R.string.no_date
								else -> null
							}
							val sectionTitle =
								if (titleRes != null) stringResource(titleRes) else section.title
							ConcretedTaskSection(
								section = section.copy(title = sectionTitle),
								onEvent = { onSectionsEvent(it, section) },
								sectionModifier = Modifier
									.padding(horizontal = ScreenHorizontalPadding)
									.animateItem(),
								taskModifier = Modifier.animateItem(),
								selectedCategory = selectedCategory
							)
						}

						item { Spacer(Modifier.height(8.dp)) }
					}
				}

				if (!anyTaskInGroups) {
					item(key = "all_grouped_empty") {
						if (isAnyFilterSet) {
							EmptyTaskState(
								title = stringResource(R.string.no_tasks_title),
								subtitle = stringResource(R.string.no_tasks_subtitle_with_filters_add_false),
								onClearFiltersClick = { onEvent(AllTasksUiEvent.ClearFiltersClicked) },
								onAddTaskClick = null,
								modifier = Modifier
									.padding(horizontal = ScreenHorizontalPadding)
									.animateItem()
							)
						} else if (state.filters.selectedStatus == TaskStatusFilter.Completed) {
							EmptyTaskState(
								title = stringResource(R.string.no_completed_tasks_title),
								subtitle = stringResource(R.string.no_completed_tasks_subtitle),
								onClearFiltersClick = null,
								onAddTaskClick = null,
								modifier = Modifier
									.padding(horizontal = ScreenHorizontalPadding)
									.animateItem()
							)
						} else if (state.filters.selectedStatus == TaskStatusFilter.Doing)
							EmptyTaskState(
								title = stringResource(R.string.no_active_tasks),
								subtitle = stringResource(R.string.no_tasks_subtitle_without_filters_add_true),
								onAddTaskClick = { onEvent(AllTasksUiEvent.AddTaskClicked(true)) },
								onClearFiltersClick = null,
								modifier = Modifier
									.padding(horizontal = ScreenHorizontalPadding)
									.animateItem()
							)
						else {
							EmptyTaskState(
								title = stringResource(R.string.no_tasks_title),
								subtitle = stringResource(R.string.no_tasks_subtitle_without_filters_add_true),
								onAddTaskClick = { onEvent(AllTasksUiEvent.AddTaskClicked(true)) },
								onClearFiltersClick = null,
								modifier = Modifier
									.padding(horizontal = ScreenHorizontalPadding)
									.animateItem()
							)
						}
					}
				}
			} else {
				// Flat Filtered Task List
				if (state.filteredTasks.isEmpty()) {
					item(key = "filtered_empty") {
						if (isAnyFilterSet) {
							EmptyTaskState(
								title = stringResource(R.string.no_tasks_title),
								subtitle = stringResource(R.string.no_tasks_subtitle_with_filters_add_false),
								onClearFiltersClick = { onEvent(AllTasksUiEvent.ClearFiltersClicked) },
								onAddTaskClick = null,
								modifier = Modifier
									.padding(horizontal = ScreenHorizontalPadding)
									.animateItem()
							)
						} else if (state.filters.selectedStatus == TaskStatusFilter.Completed) {
							EmptyTaskState(
								title = stringResource(R.string.no_completed_tasks_title),
								subtitle = stringResource(R.string.no_completed_tasks_subtitle),
								onClearFiltersClick = null,
								onAddTaskClick = null,
								modifier = Modifier
									.padding(horizontal = ScreenHorizontalPadding)
									.animateItem()
							)
						} else {
							EmptyTaskState(
								title = stringResource(R.string.no_tasks_title),
								subtitle = stringResource(R.string.no_tasks_subtitle_without_filters_add_true),
								onAddTaskClick = { onEvent(AllTasksUiEvent.AddTaskClicked(true)) },
								onClearFiltersClick = null,
								modifier = Modifier
									.padding(horizontal = ScreenHorizontalPadding)
									.animateItem()
							)
						}
					}
				} else {
					item(key = "filtered_section") {
						val dateFilter = state.filters.dateFilter
						val sectionType = when (dateFilter) {
							Overdue -> Overdue
							Today -> Today
							Upcoming -> Upcoming
							Past -> Past
							NoDate -> NoDate
							else -> when (state.filters.selectedStatus) {
								TaskStatusFilter.Doing -> Doing
								TaskStatusFilter.Completed -> Completed
								else -> AllDates
							}
						}
						val sectionTitle = if (dateFilter != TaskDateFilter.AllDates) {
							stringResource(dateFilter.getLabelRes())
						} else if (state.filters.selectedStatus == TaskStatusFilter.Doing) stringResource(R.string.active)
						else if (state.filters.selectedStatus == TaskStatusFilter.Completed) stringResource(R.string.completed)
						else stringResource(R.string.all)

						val filteredSection = TaskSectionUiModel(
							tasks = state.filteredTasks, type = sectionType, title = sectionTitle
						)
						ConcretedTaskSection(
							section = filteredSection,
							onEvent = { onSectionsEvent(it, filteredSection) },
							sectionModifier = Modifier
								.padding(horizontal = ScreenHorizontalPadding)
								.animateItem(),
							taskModifier = Modifier.animateItem(),
							selectedCategory = selectedCategory
						)
					}
				}
			}
		}

		AddFab(
			onClick = { onEvent(AllTasksUiEvent.AddTaskClicked(true)) },
			modifier = Modifier
				.align(Alignment.BottomEnd)
				.padding(bottom = 24.dp, end = 20.dp)
		)
	}
}

@Composable
fun AllTasksHeader(
	totalTaskCount: Int,
	searchVisibility: Boolean,
	searchText: String,
	onBackClick: () -> Unit,
	onSearchClick: (Boolean) -> Unit,
	onSearchTextChanged: (String) -> Unit,
	onSortClick: () -> Unit,
	modifier: Modifier = Modifier,
) {
	val searchFocusRequester = remember { FocusRequester() }
	var searchFocus by remember { mutableStateOf(false) }
	var searchVisibilityJob by remember { mutableStateOf<Job?>(null) }

	LaunchedEffect(searchVisibility) {
		if (searchVisibility && !searchFocus) searchFocusRequester.requestFocus()
	}

	LaunchedEffect(searchFocus) {
		if (!searchFocus && searchVisibility && searchText.isEmpty()) {
			searchVisibilityJob?.cancel()
			searchVisibilityJob = launch {
				delay(3.seconds)
				onSearchClick(false)
			}
		}
	}

	Row(
		modifier = modifier
			.fillMaxWidth()
			.height(TextFieldDefaults.MinHeight),
		verticalAlignment = Alignment.CenterVertically,
		horizontalArrangement = Arrangement.SpaceBetween
	) {
		AnimatedVisibility(!searchVisibility) {
			Row(
				verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)
			) {
				IconButton(onClick = onBackClick) {
					Icon(
						imageVector = Icons.AutoMirrored.Default.ArrowBack,
						contentDescription = null,
						tint = MaterialTheme.colorScheme.onSurface
					)
				}
				Column(modifier = Modifier.padding(start = 4.dp)) {
					Text(
						text = stringResource(R.string.all_tasks),
						style = MaterialTheme.typography.titleLarge,
						color = MaterialTheme.colorScheme.onBackground,
						fontWeight = FontWeight.SemiBold
					)
					Spacer(Modifier.height(2.dp))
					Text(
						text = stringResource(
							R.string.tasks_summary, totalTaskCount
						),
						style = MaterialTheme.typography.bodySmall,
						color = MaterialTheme.colorScheme.onSurfaceVariant,
					)
				}
			}
		}

		AnimatedVisibility(searchVisibility, modifier = Modifier.weight(1f)) {
			SearchBar(
				rememberSearchBarState(),
				{
					TextField(
						searchText, { onSearchTextChanged(it) }, leadingIcon = {
							Icon(Icons.Outlined.Search, null, Modifier.size(20.dp))
						}, trailingIcon = {
							Icon(
								Icons.Outlined.Clear,
								null,
								Modifier
									.size(20.dp)
									.clickable { onSearchClick(false) })
						}, modifier = Modifier
							.focusRequester(searchFocusRequester)
							.onFocusChanged {
								searchFocus = it.isFocused
							}, label = {
							Text(stringResource(R.string.search_task))
						})
				},
			)
		}

		AnimatedVisibility(!searchVisibility) {
			Row(verticalAlignment = Alignment.CenterVertically) {
				IconButton(onClick = { onSearchClick(true) }) {
					Icon(
						imageVector = Icons.Outlined.Search,
						contentDescription = stringResource(R.string.search),
						tint = MaterialTheme.colorScheme.onSurface,
					)
				}
				IconButton(onClick = onSortClick) {
					Icon(
						imageVector = Icons.Outlined.FilterList,
						contentDescription = stringResource(R.string.sort),
						tint = MaterialTheme.colorScheme.onSurface,
					)
				}
			}
		}
	}
}

@Composable
fun GroupSectionHeader(
	dateFilter: TaskDateFilter,
	tasksSize: Int,
	isExpanded: Boolean,
	onToggle: () -> Unit,
	modifier: Modifier = Modifier
) {
	val isOverdue = dateFilter == Overdue
	val containerColor =
		if (isOverdue) MaterialTheme.colorScheme.errorContainer else MaterialTheme.colorScheme.surfaceContainerHigh
	val textColor =
		if (isOverdue) MaterialTheme.colorScheme.onErrorContainer else MaterialTheme.colorScheme.onSurface

	Surface(
		onClick = onToggle,
		modifier = modifier.fillMaxWidth(),
		shape = RoundedCornerShape(16.dp),
		color = containerColor,
	) {
		Row(
			modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp),
			verticalAlignment = Alignment.CenterVertically,
			horizontalArrangement = Arrangement.SpaceBetween
		) {
			Text(
				text = stringResource(dateFilter.getLabelRes()),
				style = MaterialTheme.typography.titleMedium,
				color = textColor,
				fontWeight = FontWeight.SemiBold
			)

			Row(verticalAlignment = Alignment.CenterVertically) {
				Text(
					text = pluralStringResource(
						R.plurals.section_task_count,
						tasksSize,
						tasksSize,
					),
					style = MaterialTheme.typography.bodyMedium,
					color = textColor.copy(alpha = 0.8f),
				)

				Spacer(Modifier.height(4.dp))

				Icon(
					imageVector = if (isExpanded) {
						Icons.Outlined.KeyboardArrowUp
					} else {
						Icons.Outlined.KeyboardArrowDown
					}, contentDescription = null, tint = textColor
				)
			}
		}
	}
}

@Preview(showBackground = true)
@Composable
private fun AllTasksScreenPreview() {
	PlantoTheme {
		AllTasksScreen(
			state = AllTasksUiState(), onEvent = {})
	}
}
