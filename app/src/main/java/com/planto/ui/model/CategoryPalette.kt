package com.planto.ui.model

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.ui.graphics.Color

@Immutable
data class CategoryPalette(
	val lightContainer: Color,
	val lightBadge: Color,
	val lightAccent: Color,
	val lightTitle: Color,
	val lightSubtitle: Color,

	val darkContainer: Color,
	val darkBadge: Color,
	val darkAccent: Color,
	val darkTitle: Color,
	val darkSubtitle: Color
) {
	@Composable
	fun container(darkTheme: Boolean = isSystemInDarkTheme()): Color =
		if (darkTheme) darkContainer else lightContainer

	@Composable
	fun badge(darkTheme: Boolean = isSystemInDarkTheme()): Color =
		if (darkTheme) darkBadge else lightBadge

	@Composable
	fun accent(darkTheme: Boolean = isSystemInDarkTheme()): Color =
		if (darkTheme) darkAccent else lightAccent

	@Composable
	fun title(darkTheme: Boolean = isSystemInDarkTheme()): Color =
		if (darkTheme) darkTitle else lightTitle

	@Composable
	fun subtitle(darkTheme: Boolean = isSystemInDarkTheme()): Color =
		if (darkTheme) darkSubtitle else lightSubtitle

	companion object {
		@Composable
		fun getPlainPalette() = fromSourceColor(MaterialTheme.colorScheme.onSurface)

		fun fromSourceColor(source: Color): CategoryPalette {
			val hsl = FloatArray(3)
			colorToHsl(source, hsl)
			val rawHue = hsl[0]
			val s = hsl[1]
			val l = hsl[2]

			// Adjust hue for problematic ranges (e.g., pure blue 230-255 -> sky/azure blue 212-222; yellow 55-65 -> warm amber 42-48)
			val h = when (rawHue) {
				in 230f..255f -> 212f + (rawHue - 230f) * (10f / 25f)
				in 55f..65f -> 42f + (rawHue - 55f) * (6f / 10f)
				else -> rawHue
			}

			// Soft background container saturation (never loud/harsh)
			val containerSat = (s * 0.25f + 0.12f).coerceIn(0.10f, 0.28f)
			// Refined accent lightness (ensures text/icons on light/dark backgrounds remain vibrant & legible)
			val lightAccentColor = hslToColor(h, s.coerceIn(0.55f, 0.85f), l.coerceIn(0.35f, 0.48f))

			return CategoryPalette(
				lightContainer = hslToColor(h, containerSat, 0.95f),
				lightBadge = Color.White,
				lightAccent = lightAccentColor,
				lightTitle = hslToColor(h, (s * 0.35f).coerceIn(0.15f, 0.35f), 0.15f),
				lightSubtitle = hslToColor(h, (s * 0.30f).coerceIn(0.12f, 0.28f), 0.36f),

				darkContainer = hslToColor(h, (s * 0.30f).coerceIn(0.12f, 0.28f), 0.16f),
				darkBadge = hslToColor(h, (s * 0.30f).coerceIn(0.12f, 0.28f), 0.23f),
				darkAccent = hslToColor(h, (s * 0.70f).coerceIn(0.50f, 0.80f), 0.78f),
				darkTitle = hslToColor(h, containerSat, 0.94f),
				darkSubtitle = hslToColor(h, (s * 0.30f).coerceIn(0.12f, 0.28f), 0.74f)
			)
		}

		private fun colorToHsl(color: Color, outHsl: FloatArray) {
			val r = color.red
			val g = color.green
			val b = color.blue

			val max = maxOf(r, maxOf(g, b))
			val min = minOf(r, minOf(g, b))
			val delta = max - min

			val lightness = (max + min) / 2f

			val saturation = when {
				delta == 0f -> 0f
				lightness <= 0.5f -> delta / (max + min)
				else -> delta / (2f - max - min)
			}

			val hue = when {
				delta == 0f -> 0f
				max == r -> ((g - b) / delta + (if (g < b) 6f else 0f)) * 60f
				max == g -> ((b - r) / delta + 2f) * 60f
				else -> ((r - g) / delta + 4f) * 60f
			}

			outHsl[0] = hue
			outHsl[1] = saturation
			outHsl[2] = lightness
		}

		private fun hslToColor(hue: Float, saturation: Float, lightness: Float, alpha: Float = 1f): Color {
			val h = (hue % 360f + 360f) % 360f
			val s = saturation.coerceIn(0f, 1f)
			val l = lightness.coerceIn(0f, 1f)

			if (s == 0f) {
				return Color(l, l, l, alpha)
			}

			val q = if (l < 0.5f) l * (1f + s) else l + s - l * s
			val p = 2f * l - q

			fun hueToRgb(p: Float, q: Float, t: Float): Float {
				var temp = t
				if (temp < 0f) temp += 1f
				if (temp > 1f) temp -= 1f
				return when {
					temp < 1f / 6f -> p + (q - p) * 6f * temp
					temp < 1f / 2f -> q
					temp < 2f / 3f -> p + (q - p) * (2f / 3f - temp) * 6f
					else -> p
				}
			}

			val r = hueToRgb(p, q, h / 360f + 1f / 3f)
			val g = hueToRgb(p, q, h / 360f)
			val b = hueToRgb(p, q, h / 360f - 1f / 3f)

			return Color(r.coerceIn(0f, 1f), g.coerceIn(0f, 1f), b.coerceIn(0f, 1f), alpha)
		}
	}
}
