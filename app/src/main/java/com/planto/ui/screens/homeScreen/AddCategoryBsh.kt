@file:OptIn(ExperimentalMaterial3Api::class)

package com.planto.ui.screens.categoryListScreen

import android.content.res.Configuration.UI_MODE_NIGHT_YES
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsFocusedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Category
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.material3.TextFieldDefaults.indicatorLine
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.planto.R
import com.planto.data.CategoryIcons
import com.planto.data.localDB.entity.CategoryEntity
import com.planto.ui.theme.PlantoTheme

@Composable
fun AddCategoryBottomSheet(onAdd: (CategoryEntity) -> Unit) {
	var categoryName by remember { mutableStateOf("") }
	var categoryIcon by remember { mutableStateOf(Icons.Outlined.Category) }

	var iconPickerVisible by remember { mutableStateOf(false) }

	val interactionSource = remember { MutableInteractionSource() }
	val textFieldFocus by interactionSource.collectIsFocusedAsState()

	val borderFocusedColor = OutlinedTextFieldDefaults.colors().focusedIndicatorColor
	val borderUnfocusedColor = OutlinedTextFieldDefaults.colors().unfocusedIndicatorColor
	var borderColor by remember { mutableStateOf(if (textFieldFocus) borderFocusedColor else borderUnfocusedColor) }
	val iconShape = RoundedCornerShape(12)

	if (iconPickerVisible)
		ModalBottomSheet({iconPickerVisible = false},) {
			IconPickerBottomSheet({categoryIcon = it;iconPickerVisible = false})
		}
	Column(modifier = Modifier.padding(start = 16.dp, end = 16.dp)) {
		Text(stringResource(R.string.new_category), style = MaterialTheme.typography.titleLarge)

		Spacer(modifier = Modifier.height(16.dp))

		Row(verticalAlignment = Alignment.CenterVertically) {
			Icon(
				categoryIcon,
				null,
				modifier = Modifier
					.padding(top = 8.dp)
					.clickable { iconPickerVisible = true }
					.size(56.dp)
					.border(
						2.dp,
						borderColor,
						iconShape
					)
					.clip(iconShape)
					.background(TextFieldDefaults.colors().unfocusedContainerColor)
					.padding(16.dp)
			)

			OutlinedTextField(
				value = categoryName,
				onValueChange = { categoryName = it },
				modifier = Modifier
					.padding(start = 8.dp)
					.fillMaxWidth(),
				textStyle = MaterialTheme.typography.bodyMedium,
				label = { Text(stringResource(R.string.new_category_name)) },
				interactionSource = interactionSource
			)

		}

		Spacer(modifier = Modifier.height(16.dp))

		Button(
			onClick = {
				onAdd(
					CategoryEntity(
						id = null, name = categoryName, icon = categoryIcon
					)
				)
			}, modifier = Modifier.fillMaxWidth(), enabled = categoryName.isNotEmpty()
		) {
			Text(stringResource(R.string.add_category), style = MaterialTheme.typography.bodyLarge)
		}
		Spacer(modifier = Modifier.height(16.dp)) // avoid content hugging nav bar/gesture area
	}
}

@Composable
private fun IconPickerBottomSheet(onSelect: (ImageVector) -> Unit) {
	var iconsMode by remember { mutableStateOf(CategoryIcons.Mode.Outlined) }
	val icons = remember { if (iconsMode == CategoryIcons.Mode.Outlined) CategoryIcons.outlined else CategoryIcons.filled }

	LazyVerticalGrid(modifier = Modifier
		.fillMaxWidth()
		.padding(16.dp), columns = GridCells.Fixed(6), horizontalArrangement = Arrangement.spacedBy(16.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
		item(span = { GridItemSpan(6) }) {
			Column {
				Text("Pick an icon", style = MaterialTheme.typography.titleLarge)
				Spacer(Modifier.height(8.dp))

				SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
					Spacer(Modifier.weight(1f))

					SegmentedButton(iconsMode == CategoryIcons.Mode.Outlined, onClick = {
						iconsMode = CategoryIcons.Mode.Outlined
					},
						icon = {}, shape = RoundedCornerShape(16)) {
						Text(stringResource(R.string.outlined),
							style = MaterialTheme.typography.bodyMedium)
					}
					Spacer(Modifier.width(8.dp))
					SegmentedButton(iconsMode == CategoryIcons.Mode.Filled, onClick = {
						iconsMode = CategoryIcons.Mode.Filled
					},
						icon = {}, shape = RoundedCornerShape(16)) {
						Text(stringResource(R.string.filled),
							style = MaterialTheme.typography.bodyMedium,)

					}
					Spacer(Modifier.weight(1f))
				}

				HorizontalDivider(modifier = Modifier.padding(top = 10.dp, bottom = 8.dp))
			}

		}
		items(icons.size) {
			Icon(icons[it], null,
				modifier = Modifier.size(40.dp).clickable { onSelect(icons[it]) })
		}
	}
}

@Composable
@Preview(showBackground = true)
private fun Preview() {
	PlantoTheme {
		IconPickerBottomSheet { }
	}
}
