package com.planto.ui.components.bsh

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.planto.R
import com.planto.ui.model.task.SortOption
import com.planto.ui.theme.PlantoTheme

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SortOptionBottomSheet(
	currentSort: SortOption,
	onSortSelected: (SortOption) -> Unit,
	onDismissRequest: () -> Unit
) {
	ModalBottomSheet(onDismissRequest = onDismissRequest) {
		Column(
			modifier = Modifier
				.fillMaxWidth()
				.padding(horizontal = 24.dp, vertical = 16.dp)
		) {
			Text(
				text = stringResource(R.string.sort_by),
				style = MaterialTheme.typography.titleMedium,
				color = MaterialTheme.colorScheme.onSurface
			)

			Spacer(Modifier.height(16.dp))

			val options = listOf(
				SortOption.UrgencyASC to stringResource(R.string.priority),
				SortOption.DueDateNewest to stringResource(R.string.due_date),
				SortOption.CreateDateNewest to stringResource(R.string.creation_date),
			)

			options.forEach { (option, label) ->
				val isSelected = option == currentSort
				Row(
					modifier = Modifier
						.fillMaxWidth()
						.clickable {
							onSortSelected(option)
							onDismissRequest()
						}
						.padding(vertical = 12.dp),
					verticalAlignment = Alignment.CenterVertically
				) {
					Text(
						text = label,
						style = MaterialTheme.typography.bodyLarge,
						color = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface,
						modifier = Modifier.weight(1f)
					)

					if (isSelected) {
						Icon(
							imageVector = Icons.Default.Check,
							contentDescription = null,
							tint = MaterialTheme.colorScheme.primary
						)
					}
				}
			}

			Spacer(Modifier.height(24.dp))
		}
	}
}

@Preview
@Composable
private fun SortOptionBottomSheetPreview() {
	PlantoTheme {
		SortOptionBottomSheet(
			currentSort = SortOption.UrgencyASC,
			onSortSelected = {},
			onDismissRequest = {}
		)
	}
}
