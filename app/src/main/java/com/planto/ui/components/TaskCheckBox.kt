package com.planto.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.planto.ui.animation.rememberAnimatedColor
import com.planto.ui.animation.rememberCheckBoxScale
import com.planto.ui.animation.taskCheckEnterTransition
import com.planto.ui.animation.taskCheckExitTransition
import com.planto.ui.theme.PlantoTheme

@Composable
fun TaskCheckBox(
	size: Dp = 22.dp,
	shape: RoundedCornerShape = RoundedCornerShape(100),
	toggle: Boolean,
	onToggle: () -> Unit
) {
	val containerColor by rememberAnimatedColor(
		if (toggle) MaterialTheme.colorScheme.surfaceVariant else Color.Transparent
	)
	val borderColor by rememberAnimatedColor(
		if (toggle) MaterialTheme.colorScheme.surfaceVariant else MaterialTheme.colorScheme.onSurface
	)
	val scale by rememberCheckBoxScale(toggle)

	Box(
		modifier = Modifier
			.size(size)
			.scale(scale)
			.background(containerColor, shape)
			.border(1.5.dp, borderColor, shape)
			.clickable { onToggle() },
		contentAlignment = Alignment.Center
	) {
		AnimatedVisibility(
			visible = toggle,
			enter = taskCheckEnterTransition(),
			exit = taskCheckExitTransition()
		) {
			Icon(
				Icons.Default.Check,
				null,
				Modifier.padding(2.dp),
				MaterialTheme.colorScheme.onSurfaceVariant
			)
		}
	}
}

@Preview
@Composable
private fun TaskCheckBoxPreview() {
	PlantoTheme {
		TaskCheckBox(toggle = true, onToggle = {})
	}
}
