package com.planto.ui.components

import android.graphics.drawable.shapes.Shape
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowBack
import androidx.compose.material3.Icon
import androidx.compose.material3.LocalContentColor
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.Modifier.Companion
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.tooling.preview.Preview
import com.planto.ui.theme.PlantoTheme
import com.planto.ui.screens.allTasks.state.AllTasksUiEvent

@Composable
fun CustomIconButton(
	imageVector: ImageVector,
	modifier: Modifier = Modifier,
	clickableArea: Dp = 4.dp,
	shape: RoundedCornerShape = RoundedCornerShape(100),
	tint: Color = LocalContentColor.current,
	contentDescription: String? = null,
	onClick: () -> Unit
) {
	Icon(
		imageVector = imageVector,
		contentDescription = contentDescription,
		modifier = modifier
			.clip(shape)
			.clickable { onClick() }
			.padding(clickableArea),
		tint = tint
	)
}

@Preview
@Composable
private fun CustomIconButtonPreview() {
	PlantoTheme {
		CustomIconButton(
			imageVector = Icons.AutoMirrored.Outlined.ArrowBack,
			onClick = {}
		)
	}
}