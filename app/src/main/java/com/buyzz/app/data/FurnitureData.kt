package com.buyzz.app.data

data class FurnitureSubCategory(
    val id: String,
    val name: String,
    val colorHex: String
)

val furnitureSubCategories = listOf(
    FurnitureSubCategory("sofas_seating", "Sofas & Seating", "#8D6E63"),
    FurnitureSubCategory("beds_mattresses", "Beds & Mattresses", "#795548"),
    FurnitureSubCategory("tables", "Tables", "#6D4C41"),
    FurnitureSubCategory("storage_wardrobes", "Storage & Wardrobes", "#5D4037"),
    FurnitureSubCategory("chairs", "Chairs", "#A1887F"),
    FurnitureSubCategory("bookshelves", "Bookshelves", "#4E342E"),
    FurnitureSubCategory("tv_entertainment_units", "TV & Entertainment Units", "#3E2723"),
    FurnitureSubCategory("outdoor_furniture", "Outdoor Furniture", "#00695C")
)