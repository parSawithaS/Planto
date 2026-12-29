package com.planto.data

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AttachMoney
import androidx.compose.material.icons.filled.Category
import androidx.compose.material.icons.filled.Circle
import androidx.compose.material.icons.filled.GridView
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.ShoppingCart
import androidx.compose.material.icons.filled.StarOutline
import androidx.compose.material.icons.filled.Store
import androidx.compose.material.icons.outlined.AttachMoney
import androidx.compose.material.icons.outlined.Category
import androidx.compose.material.icons.outlined.GridView
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.ShoppingCart
import androidx.compose.material.icons.outlined.StarOutline
import androidx.compose.material.icons.outlined.Store
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.VectorPath
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

data object CategoryResources {
	val iconsOutlined = listOf(
		Icons.Outlined.Category,
		Icons.Outlined.GridView,
		Icons.Outlined.StarOutline,
		Icons.Outlined.Home,
		Icons.Outlined.Store,
		Icons.Outlined.AttachMoney,
		Icons.Outlined.ShoppingCart
	)

	val iconsFilled = listOf(
		Icons.Filled.Category,
		Icons.Filled.GridView,
		Icons.Filled.StarOutline,
		Icons.Filled.Home,
		Icons.Filled.Store,
		Icons.Filled.AttachMoney,
		Icons.Filled.ShoppingCart
	)

	@Composable
	fun colors() =
		listOf(
			Color.Red,
			Color.Blue,
			Color.Green,
			Color.Yellow,
			Color.Cyan,
			Color.Magenta
		)


	val getDefaultIcon = Icons.Default.Circle

	@Composable
	fun getDefaultColor() = colors()[0]

	enum class Mode {
		Filled, Outlined
	}
}