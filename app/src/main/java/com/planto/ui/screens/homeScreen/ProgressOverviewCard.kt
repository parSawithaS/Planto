package com.planto.ui.screens.homeScreen

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.TaskAlt
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.planto.R
import com.planto.ui.theme.PlantoTheme
import kotlin.math.roundToInt

@Composable
fun ProgressOverviewCard(
	activeCount: Int,
	completedCount: Int,
	onClick: () -> Unit,
	modifier: Modifier = Modifier
) {
	val totalCount = activeCount + completedCount
	val progress = if (totalCount > 0) completedCount.toFloat() / totalCount.toFloat() else 0f
	val percentage = (progress * 100).roundToInt()

	Surface(
		onClick = onClick,
		modifier = modifier.fillMaxWidth(),
		shape = RoundedCornerShape(24.dp),
		color = MaterialTheme.colorScheme.surfaceContainerHigh,
		border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.3f))
	) {
		Column(
			modifier = Modifier.padding(18.dp)
		) {
			Row(
				verticalAlignment = Alignment.CenterVertically,
				horizontalArrangement = Arrangement.SpaceBetween,
				modifier = Modifier.fillMaxWidth()
			) {
				Row(
					verticalAlignment = Alignment.CenterVertically,
					horizontalArrangement = Arrangement.spacedBy(10.dp)
				) {
					Box(
						modifier = Modifier
							.size(42.dp)
							.clip(CircleShape)
							.background(MaterialTheme.colorScheme.primaryContainer),
						contentAlignment = Alignment.Center
					) {
						Icon(
							imageVector = Icons.Rounded.TaskAlt,
							contentDescription = null,
							tint = MaterialTheme.colorScheme.onPrimaryContainer,
							modifier = Modifier.size(24.dp)
						)
					}

					Column {
						Text(
							text = stringResource(R.string.progress),
							style = MaterialTheme.typography.titleMedium,
							fontWeight = FontWeight.Bold,
							color = MaterialTheme.colorScheme.onSurface
						)
						Text(
							text = stringResource(R.string.tasks_completed_today_count, completedCount, totalCount),
							style = MaterialTheme.typography.bodySmall,
							color = MaterialTheme.colorScheme.onSurfaceVariant
						)
					}
				}

				Surface(
					shape = CircleShape,
					color = MaterialTheme.colorScheme.primaryContainer,
					contentColor = MaterialTheme.colorScheme.onPrimaryContainer
				) {
					Text(
						text = "$percentage%",
						style = MaterialTheme.typography.labelMedium,
						fontWeight = FontWeight.ExtraBold,
						modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
					)
				}
			}

			Spacer(Modifier.height(14.dp))

			LinearProgressIndicator(
				progress = { progress },
				modifier = Modifier
					.fillMaxWidth()
					.height(8.dp)
					.clip(CircleShape),
				color = MaterialTheme.colorScheme.primary,
				trackColor = MaterialTheme.colorScheme.surfaceContainerHighest
			)
		}
	}
}

@Preview
@Composable
private fun ProgressOverviewCardPreview() {
	PlantoTheme {
		ProgressOverviewCard(
			activeCount = 2, completedCount = 4, onClick = {})
	}
}
