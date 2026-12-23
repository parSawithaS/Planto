
package com.planto.ui.screens.categoryScreen

import androidx.compose.runtime.Immutable
import androidx.compose.ui.graphics.Color

@Immutable
data class CategoryCardPalette(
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
    fun container(darkTheme: Boolean): Color =
        if (darkTheme) darkContainer else lightContainer

    fun badge(darkTheme: Boolean): Color =
        if (darkTheme) darkBadge else lightBadge

    fun accent(darkTheme: Boolean): Color =
        if (darkTheme) darkAccent else lightAccent

    fun title(darkTheme: Boolean): Color =
        if (darkTheme) darkTitle else lightTitle

    fun subtitle(darkTheme: Boolean): Color =
        if (darkTheme) darkSubtitle else lightSubtitle
}


object CategoryPaletteGenerator {

    private val palettes = listOf(

        // Lavender
        CategoryCardPalette(
            Color(0xFFECE7FF), Color.White,
            Color(0xFF5B43D6), Color(0xFF1E1B3A),
            Color(0xFF504B6E),

            Color(0xFF272240), Color(0xFF342E54),
            Color(0xFFBDB0FF), Color(0xFFECE8FF),
            Color(0xFFB7B0D6)
        ),

        // Coral
        CategoryCardPalette(
            Color(0xFFFFECE5), Color.White,
            Color(0xFFC2502A), Color(0xFF351E17),
            Color(0xFF69483E),

            Color(0xFF3B251F), Color(0xFF4E3129),
            Color(0xFFFFB59E), Color(0xFFFFECE5),
            Color(0xFFD9B6AA)
        ),

        // Mint
        CategoryCardPalette(
            Color(0xFFE2F5EC), Color.White,
            Color(0xFF1C7552), Color(0xFF142E24),
            Color(0xFF3D5E51),

            Color(0xFF1B332A), Color(0xFF254539),
            Color(0xFF86DFB7), Color(0xFFE2F5EC),
            Color(0xFFA4C9B8)
        ),

        // Amber
        CategoryCardPalette(
            Color(0xFFFFF3D4), Color.White,
            Color(0xFF966600), Color(0xFF332609),
            Color(0xFF63512C),

            Color(0xFF362D18), Color(0xFF483C20),
            Color(0xFFFFD97D), Color(0xFFFFF3D4),
            Color(0xFFD4C39A)
        ),

        // Sky
        CategoryCardPalette(
            Color(0xFFE3F0FF), Color.White,
            Color(0xFF2463A6), Color(0xFF13263B),
            Color(0xFF3F5772),

            Color(0xFF1C2C3F), Color(0xFF253A52),
            Color(0xFF9ACAFF), Color(0xFFE3F0FF),
            Color(0xFFA6C0DB)
        ),

        // Rose
        CategoryCardPalette(
            Color(0xFFFCE6EF), Color.White,
            Color(0xFFA83669), Color(0xFF361726),
            Color(0xFF693F53),

            Color(0xFF38202C), Color(0xFF4B2B3B),
            Color(0xFFFFAAD0), Color(0xFFFCE6EF),
            Color(0xFFD4ABC0)
        ),

        // Aqua
        CategoryCardPalette(
            Color(0xFFDFF5F4), Color.White,
            Color(0xFF167C78), Color(0xFF153331),
            Color(0xFF416966),

            Color(0xFF193735), Color(0xFF254A47),
            Color(0xFF83DAD5), Color(0xFFE0FAF8),
            Color(0xFFA5D0CD)
        ),

        // Peach
        CategoryCardPalette(
            Color(0xFFFFEBDD), Color.White,
            Color(0xFFB85E32), Color(0xFF3D2418),
            Color(0xFF79513E),

            Color(0xFF3C291F), Color(0xFF523729),
            Color(0xFFFFB98F), Color(0xFFFFEBDD),
            Color(0xFFD9B9A5)
        ),

        // Periwinkle
        CategoryCardPalette(
            Color(0xFFE7EAFE), Color.White,
            Color(0xFF5365B8), Color(0xFF202747),
            Color(0xFF535E85),

            Color(0xFF252C49), Color(0xFF343E61),
            Color(0xFFAAB8FF), Color(0xFFE7EAFE),
            Color(0xFFB5BEDF)
        ),

        // Sage
        CategoryCardPalette(
            Color(0xFFEAF0DE), Color.White,
            Color(0xFF617D3D), Color(0xFF28351D),
            Color(0xFF566447),

            Color(0xFF293422), Color(0xFF39482F),
            Color(0xFFB5D58B), Color(0xFFEBF3DF),
            Color(0xFFBDCEA9)
        ),

        // Lilac
        CategoryCardPalette(
            Color(0xFFF1E5F8), Color.White,
            Color(0xFF9255AD), Color(0xFF35213E),
            Color(0xFF70547A),

            Color(0xFF34243D), Color(0xFF483252),
            Color(0xFFD3A8E8), Color(0xFFF1E5F8),
            Color(0xFFCBB3D5)
        ),

        // Powder Blue
        CategoryCardPalette(
            Color(0xFFE5F2F8), Color.White,
            Color(0xFF397D9D), Color(0xFF1C303C),
            Color(0xFF4C6876),

            Color(0xFF20333E), Color(0xFF2D4653),
            Color(0xFF9DD4EA), Color(0xFFE5F2F8),
            Color(0xFFB0CBD7)
        )
    )

    fun createRandomPalettes(count: Int): List<CategoryCardPalette> {
        if (count <= 0) return emptyList()

        val shuffled = palettes.shuffled()

        return buildList {
            while (size < count) {
                addAll(shuffled)
            }
        }.take(count)
    }
    fun getPaletteForCategory(categoryId: String): CategoryCardPalette {
        val index = (categoryId.hashCode() and Int.MAX_VALUE) % palettes.size
        return palettes[index]
    }
}
