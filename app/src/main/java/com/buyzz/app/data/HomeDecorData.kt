package com.buyzz.app.data

data class HomeDecorSubCategory(
    val id: String,
    val name: String,
    val colorHex: String
)

val homeDecorSubCategories = listOf(
    HomeDecorSubCategory("living_room", "Living Room", "#795548"),
    HomeDecorSubCategory("bedroom_decor", "Bedroom Decor", "#6D4C41"),
    HomeDecorSubCategory("storage_organization", "Storage & Organization", "#8D6E63"),
    HomeDecorSubCategory("lighting", "Lighting", "#A1887F"),
    HomeDecorSubCategory("wall_decor", "Wall Decor", "#5D4037"),
    HomeDecorSubCategory("curtains_rugs", "Curtains & Rugs", "#4E342E"),
    HomeDecorSubCategory("kitchen_dining_decor", "Kitchen & Dining Decor", "#3E2723"),
    HomeDecorSubCategory("plants_planters", "Plants & Planters", "#7CB342"),
    HomeDecorSubCategory("candles_fragrance", "Candles & Fragrance", "#BCAAA4")
)