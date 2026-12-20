package com.planto.ui.theme

import androidx.compose.material3.Typography
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import com.planto.R


val RubikFontFamily = FontFamily(
	listOf(
		Font(R.font.rubik_regular, weight = FontWeight.Normal),
		Font(R.font.rubik_medium, weight = FontWeight.Medium),
		Font(R.font.rubik_bold, weight = FontWeight.Bold),
		Font(R.font.rubik_semi_bold, weight = FontWeight.SemiBold),
		Font(R.font.rubik_extra_bold, weight = FontWeight.ExtraBold),
		Font(R.font.rubik_black, weight = FontWeight.Black),
		Font(R.font.rubik_light, weight = FontWeight.Light),

		Font(R.font.rubik_italic, weight = FontWeight.Normal, style = FontStyle.Italic),
		Font(R.font.rubik_italic_medium, weight = FontWeight.Medium, style = FontStyle.Italic),
		Font(R.font.rubik_italic_bold, weight = FontWeight.Bold, style = FontStyle.Italic),
		Font(R.font.rubik_italic_semi_bold, weight = FontWeight.SemiBold, style = FontStyle.Italic),
		Font(
			R.font.rubik_italic_extra_bold, weight = FontWeight.ExtraBold, style = FontStyle.Italic
		),
		Font(R.font.rubik_italic_black, weight = FontWeight.Black, style = FontStyle.Italic),
		Font(R.font.rubik_italic_light, weight = FontWeight.Light, style = FontStyle.Italic)
	)
)

fun buildTypography(fontFamily: FontFamily) = Typography(
	displayLarge = TextStyle(
		fontFamily = fontFamily, fontSize = 36.sp, fontWeight = FontWeight.Medium
	), headlineLarge = TextStyle(
		fontFamily = fontFamily, fontSize = 28.sp, fontWeight = FontWeight.Medium
	), headlineMedium = TextStyle(
		fontFamily = fontFamily, fontSize = 24.sp, fontWeight = FontWeight.Medium
	), titleLarge = TextStyle(
		fontFamily = fontFamily, fontSize = 22.sp, fontWeight = FontWeight.Medium
	), titleMedium = TextStyle(
		fontFamily = fontFamily, fontSize = 20.sp, fontWeight = FontWeight.Medium
	), titleSmall = TextStyle(
		fontFamily = fontFamily, fontSize = 18.sp, fontWeight = FontWeight.Medium
	), bodyLarge = TextStyle(
		fontFamily = fontFamily, fontSize = 16.sp, fontWeight = FontWeight.Medium
	), bodyMedium = TextStyle(
		fontFamily = fontFamily, fontSize = 14.sp, fontWeight = FontWeight.Medium
	), bodySmall = TextStyle(
		fontFamily = fontFamily, fontSize = 12.sp, fontWeight = FontWeight.Medium
	), labelLarge = TextStyle(
		fontFamily = fontFamily, fontSize = 15.sp, fontWeight = FontWeight.Medium
	), labelMedium = TextStyle(
		fontFamily = fontFamily, fontSize = 13.sp, fontWeight = FontWeight.Medium
	), labelSmall = TextStyle(
		fontFamily = fontFamily, fontSize = 11.sp, fontWeight = FontWeight.Medium
	)
)

val PersianTypography = buildTypography(RubikFontFamily)
val EnglishTypography = buildTypography(RubikFontFamily)