package com.buyzz.app.data

data class FashionSubCategory(
    val id: String,
    val name: String,
    val colorHex: String
)

val fashionSubCategories = listOf(
    FashionSubCategory("mens_clothing", "Men's Clothing", "#E91E63"),
    FashionSubCategory("womens_clothing", "Women's Clothing", "#D81B60"),
    FashionSubCategory("footwear", "Footwear", "#AD1457"),
    FashionSubCategory("ethnic_wear", "Ethnic Wear", "#C2185B"),
    FashionSubCategory("winter_wear", "Winter Wear", "#880E4F"),
    FashionSubCategory("sportswear", "Sportswear", "#F06292"),
    FashionSubCategory("bags_backpacks", "Bags & Backpacks", "#EC407A"),
    FashionSubCategory("watches_jewellery", "Watches & Jewellery", "#F48FB1"),
    FashionSubCategory("kids_fashion", "Kids Fashion", "#FF80AB")
)