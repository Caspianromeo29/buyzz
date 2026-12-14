package com.buyzz.app.ui.theme

import androidx.compose.ui.graphics.Color

val Purple80 = Color(0xFFD0BCFF)
val PurpleGrey80 = Color(0xFFCCC2DC)
val Pink80 = Color(0xFFEFB8C8)

val Purple40 = Color(0xFF6650a4)
val PurpleGrey40 = Color(0xFF625b71)
val Pink40 = Color(0xFF7D5260)

data class CategoryPalette(
    val key: String,
    val primary: Color,
    val secondary: Color,
    val deep: Color,
    val soft: Color,
    val gradientStart: Color,
    val gradientEnd: Color,
    val confetti: List<Color>
)

val BikesPalette = CategoryPalette(
    "bikes", Color(0xFFD32F2F), Color(0xFF212121), Color(0xFF8E0000), Color(0xFFFFEBEE),
    Color(0xFF1A1A1A), Color(0xFFB71C1C),
    listOf(Color(0xFFD32F2F), Color(0xFF212121), Color(0xFFFFFFFF), Color(0xFFFF8A80))
)

val CarsPalette = CategoryPalette(
    "cars", Color(0xFF1E88E5), Color(0xFFB0BEC5), Color(0xFF0D47A1), Color(0xFFECEFF1),
    Color(0xFF263238), Color(0xFF1565C0),
    listOf(Color(0xFF1E88E5), Color(0xFFB0BEC5), Color(0xFFFFFFFF), Color(0xFF90CAF9))
)

val GroceryPalette = CategoryPalette(
    "grocery", Color(0xFF4CAF50), Color(0xFF8BC34A), Color(0xFF1B5E20), Color(0xFFE8F5E9),
    Color(0xFF66BB6A), Color(0xFF2E7D32),
    listOf(Color(0xFF4CAF50), Color(0xFF8BC34A), Color(0xFFFFEB3B), Color(0xFFFF7043))
)

val FashionPalette = CategoryPalette(
    "fashion", Color(0xFFE91E63), Color(0xFFD4AF37), Color(0xFFAD1457), Color(0xFFFCE4EC),
    Color(0xFFF06292), Color(0xFFAD1457),
    listOf(Color(0xFFE91E63), Color(0xFFD4AF37), Color(0xFFFFFFFF), Color(0xFFF8BBD0))
)

val ElectronicsPalette = CategoryPalette(
    "electronics", Color(0xFF2979FF), Color(0xFF00E5FF), Color(0xFF1A237E), Color(0xFFE8EEFF),
    Color(0xFF2979FF), Color(0xFF1A237E),
    listOf(Color(0xFF2979FF), Color(0xFF00E5FF), Color(0xFF651FFF), Color(0xFFFFFFFF))
)

val BeautyPalette = CategoryPalette(
    "beauty", Color(0xFFAB47BC), Color(0xFFF48FB1), Color(0xFF6A1B9A), Color(0xFFF3E5F5),
    Color(0xFFCE93D8), Color(0xFF8E24AA),
    listOf(Color(0xFFAB47BC), Color(0xFFF48FB1), Color(0xFFE1BEE7), Color(0xFFFFFFFF))
)

val HomeDecorPalette = CategoryPalette(
    "homedecor", Color(0xFFB5651D), Color(0xFFE0B97A), Color(0xFF6D3A10), Color(0xFFF7EBDD),
    Color(0xFFD08A4A), Color(0xFF8D5524),
    listOf(Color(0xFFB5651D), Color(0xFFE0B97A), Color(0xFFFFF3E0), Color(0xFF8D6E63))
)

val FurniturePalette = CategoryPalette(
    "furniture", Color(0xFF6D4C41), Color(0xFFC8A27A), Color(0xFF3E2723), Color(0xFFEFEBE9),
    Color(0xFF8D6E63), Color(0xFF4E342E),
    listOf(Color(0xFF6D4C41), Color(0xFFC8A27A), Color(0xFFFFFFFF), Color(0xFFBCAAA4))
)

val ToysKidsPalette = CategoryPalette(
    "toyskids", Color(0xFF00BCD4), Color(0xFFFFC107), Color(0xFF00838F), Color(0xFFE0F7FA),
    Color(0xFF26C6DA), Color(0xFF7E57C2),
    listOf(Color(0xFF00BCD4), Color(0xFFFFC107), Color(0xFFFF4081), Color(0xFF7E57C2))
)

fun paletteFor(key: String): CategoryPalette = when (key) {
    "bikes" -> BikesPalette
    "cars" -> CarsPalette
    "grocery" -> GroceryPalette
    "fashion" -> FashionPalette
    "electronics" -> ElectronicsPalette
    "beauty" -> BeautyPalette
    "homedecor" -> HomeDecorPalette
    "furniture" -> FurniturePalette
    "toyskids" -> ToysKidsPalette
    else -> GroceryPalette
}