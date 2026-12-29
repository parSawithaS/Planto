package com.planto.ui.model

import androidx.compose.ui.graphics.Color
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test

class CategoryPaletteTest {

	@Test
	fun testBlueSourceColorGeneratesSkyBlueContainer() {
		val palette = CategoryPalette.fromSourceColor(Color.Blue)

		// Verify light container is a soft blue tint (Red component should not exceed Blue)
		val lightContainer = palette.lightContainer
		assertTrue(
			"Blue source should generate blue-tinted container, not purple (r=${lightContainer.red}, b=${lightContainer.blue})",
			lightContainer.blue >= lightContainer.red
		)

		// Verify brightness of light container (should be very light pastel > 0.9)
		assertTrue("Container should be light pastel background", lightContainer.red > 0.85f)
		assertTrue("Container should be light pastel background", lightContainer.green > 0.85f)
		assertTrue("Container should be light pastel background", lightContainer.blue > 0.85f)

		// Verify title text has high contrast (dark)
		val lightTitle = palette.lightTitle
		assertTrue("Title text should be dark for readability", lightTitle.red < 0.3f)
		assertTrue("Title text should be dark for readability", lightTitle.green < 0.3f)
	}

	@Test
	fun testPaletteGenerationForAllPrimaryColors() {
		val testColors = listOf(
			Color.Red,
			Color.Blue,
			Color.Green,
			Color.Yellow,
			Color.Cyan,
			Color.Magenta,
			Color(0xFF5B43D6), // Lavender
			Color(0xFFC2502A), // Coral
			Color(0xFF1C7552)  // Mint
		)

		for (source in testColors) {
			val palette = CategoryPalette.fromSourceColor(source)

			assertNotNull(palette.lightContainer)
			assertNotNull(palette.lightBadge)
			assertNotNull(palette.lightAccent)
			assertNotNull(palette.lightTitle)
			assertNotNull(palette.lightSubtitle)

			assertNotNull(palette.darkContainer)
			assertNotNull(palette.darkBadge)
			assertNotNull(palette.darkAccent)
			assertNotNull(palette.darkTitle)
			assertNotNull(palette.darkSubtitle)

			// Light container must be light background (>0.85 in all channels)
			val lc = palette.lightContainer
			assertTrue("Light container for $source must be light", lc.red > 0.85f && lc.green > 0.85f && lc.blue > 0.85f)

			// Dark container must be dark background (<0.30 in all channels)
			val dc = palette.darkContainer
			assertTrue("Dark container for $source must be dark", dc.red < 0.30f && dc.green < 0.30f && dc.blue < 0.30f)
		}
	}
}
