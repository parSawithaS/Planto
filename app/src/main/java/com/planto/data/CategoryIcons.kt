package com.planto.data

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AttachMoney
import androidx.compose.material.icons.outlined.Category
import androidx.compose.material.icons.outlined.GridView
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.ShoppingCart
import androidx.compose.material.icons.outlined.Star
import androidx.compose.material.icons.outlined.StarOutline
import androidx.compose.material.icons.outlined.Store

data object CategoryIcons {
	val outlined = listOf(
		Icons.Outlined.Category,
		Icons.Outlined.GridView,
		Icons.Outlined.StarOutline,
		Icons.Outlined.Home,
		Icons.Outlined.Store,
		Icons.Outlined.AttachMoney,
		Icons.Outlined.ShoppingCart
	)

	val filled = listOf(
		Icons.Outlined.Category,
		Icons.Outlined.GridView,
		Icons.Outlined.StarOutline,
		Icons.Outlined.Home,
		Icons.Outlined.Store,
		Icons.Outlined.AttachMoney,
		Icons.Outlined.ShoppingCart
	)

	enum class Mode {
		Filled, Outlined
	}
}