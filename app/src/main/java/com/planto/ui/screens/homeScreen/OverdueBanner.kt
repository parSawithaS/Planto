package com.planto.ui.screens.homeScreen

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Warning
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.planto.R
import com.planto.ui.theme.PlantoTheme

@Composable
fun OverdueBanner(
	count: Int,
	onReviewClick: () -> Unit,
	modifier: Modifier = Modifier,
) {
	if (count <= 0) return

	Surface(
		onClick = onReviewClick,
		modifier = modifier.fillMaxWidth(),
		shape = MaterialTheme.shapes.large,
		color = MaterialTheme.colorScheme.errorContainer,
		contentColor = MaterialTheme.colorScheme.onErrorContainer,
		shadowElevation = 2.dp
	) {
		FlowRow(
			modifier = Modifier.padding(12.dp),
			horizontalArrangement = Arrangement.SpaceBetween,
			verticalArrangement = Arrangement.spacedBy(8.dp),
		) {
			Row(
				modifier = Modifier.align(Alignment.CenterVertically),
				verticalAlignment = Alignment.CenterVertically,
				horizontalArrangement = Arrangement.spacedBy(8.dp),
			) {
				Icon(
					imageVector = Icons.Rounded.Warning,
					contentDescription = null,
					modifier = Modifier.size(36.dp)
				)
				Text(
					text = if (count == 1) stringResource(R.string._1_overdue_task) else stringResource(
						R.string.overdue_tasks, count
					),
					style = MaterialTheme.typography.titleMedium,
				)
			}
			Button(
				onClick = onReviewClick,
				modifier = Modifier.align(Alignment.CenterVertically),
				colors = ButtonDefaults.buttonColors(
					containerColor = MaterialTheme.colorScheme.error,
					contentColor = MaterialTheme.colorScheme.onError,
				),
				contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
				shape = RoundedCornerShape(40)
			) {
				Text(
					text = stringResource(R.string.review),
					style = MaterialTheme.typography.bodyLarge
				)
			}
		}
	}
}

@Preview
@Composable
private fun OverdueBannerPreview() {
	PlantoTheme {
		OverdueBanner(count = 14, onReviewClick = {})
	}
}
