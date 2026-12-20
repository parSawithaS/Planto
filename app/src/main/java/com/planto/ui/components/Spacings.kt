package com.planto.ui.components

import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.unit.dp
import kotlin.math.roundToInt

val ScreenHorizontalPadding = 12.dp
val TaskSectionsSpacing = 16.dp
val SectionSpacing = 24.dp

@Composable
fun scrollOffset() = -(LocalConfiguration.current.screenWidthDp * 0.65f).roundToInt()
