@file:OptIn(ExperimentalMaterial3Api::class)

package com.planto.ui.screens.homeScreen

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Archive
import androidx.compose.material.icons.outlined.Clear
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SearchBar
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
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.planto.R
import com.planto.ui.theme.PlantoTheme
import com.planto.utils.simpleDate.helpers.now
import com.planto.utils.simpleDate.helpers.toDisplayString
import com.planto.utils.simpleDate.model.DateDisplayFormat
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.time.Duration.Companion.seconds

@Composable
fun HomeHeader(
	searchVisibility: Boolean,
	searchText: String,
	onSearchClick: (Boolean) -> Unit,
	onSearchTextChanged: (String) -> Unit,
	onArchiveClick: (Boolean) -> Unit,
	modifier: Modifier = Modifier
) {
	val searchFocusRequester = remember { FocusRequester() }
	var searchFocus by remember { mutableStateOf(false) }
	var searchVisibilityJob by remember { mutableStateOf<Job?>(null) }

	var timeNow by remember { mutableStateOf(now) }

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
			Column(modifier = Modifier.weight(1f)) {
				Text(
					text = stringResource(R.string.app_name),
					style = MaterialTheme.typography.headlineMedium,
					color = MaterialTheme.colorScheme.onBackground,
				)

				Spacer(Modifier.height(4.dp))

				Text(
					text = timeNow.toDisplayString(DateDisplayFormat.NORMAL),
					style = MaterialTheme.typography.bodyMedium,
					color = MaterialTheme.colorScheme.onSurfaceVariant,
				)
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
				IconButton(onClick = { onArchiveClick(true) }) {
					Icon(
						imageVector = Icons.Outlined.Archive,
						contentDescription = null,
						tint = MaterialTheme.colorScheme.onSurface,
					)
				}
			}
		}
	}
}

@Preview(showBackground = true)
@Composable
private fun HomeHeaderPreview() {
	PlantoTheme {
		HomeHeader(
			searchVisibility = false,
			searchText = "",
			onSearchClick = {},
			onSearchTextChanged = {},
			onArchiveClick = {},
			modifier = Modifier.padding(8.dp)
		)
	}
}
