package com.planto.ui.components.bsh

import android.graphics.drawable.Icon
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.planto.ui.model.task.TextOptionUiModel
import com.planto.ui.theme.PlantoTheme
import com.planto.utils.isNotNull

@Composable
fun TextOptionBottomSheet(options: List<TextOptionUiModel>, onSelect: (TextOptionUiModel) -> Unit) {
	LazyColumn(Modifier
		.fillMaxWidth()
		.padding(16.dp)) {
		items(options) {
			val style = it.textStyle.takeIf { isNotNull() } ?: MaterialTheme.typography.titleMedium
			val color = it.textColor.takeIf { isNotNull() } ?: MaterialTheme.colorScheme.onSurface
			val colorDisabled =
				it.textColor.takeIf { isNotNull() } ?: MaterialTheme.colorScheme.inverseOnSurface

			Row(modifier = Modifier.padding(bottom = 16.dp).clickable { onSelect(it) }) {
				if (it.icon.isNotNull())
					Icon(it.icon!!, null,
						tint = it.iconTint ?: MaterialTheme.colorScheme.onSurface,
						modifier = Modifier.padding(end = 10.dp))

				Text(
					it.text,
					style = style,
					color = if (it.enabled) color else colorDisabled,
					fontStyle = if (it.enabled) FontStyle.Normal else FontStyle.Italic,)
			}

		}
	}
}

@Composable
@Preview(showBackground = true)
private fun Preview() {
	PlantoTheme {
		TextOptionBottomSheet(
			listOf(
				TextOptionUiModel(
					1,
					"Item 1"
				),
				TextOptionUiModel(
					1,
					"Item 1"
				),
				TextOptionUiModel(
					1,
					"Item 1"
				)
			)) {}
	}
}