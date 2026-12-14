package com.buyzz.app.data

data class BeautySubCategory(
    val id: String,
    val name: String,
    val colorHex: String
)

val beautySubCategories = listOf(
    BeautySubCategory("makeup", "Makeup", "#E91E63"),
    BeautySubCategory("skincare", "Skincare", "#F48FB1"),
    BeautySubCategory("haircare", "Haircare", "#AD1457"),
    BeautySubCategory("fragrance", "Fragrance", "#CE93D8"),
    BeautySubCategory("bath_body", "Bath & Body", "#F8BBD0"),
    BeautySubCategory("mens_grooming", "Men's Grooming", "#8E24AA"),
    BeautySubCategory("beauty_tools", "Beauty Tools", "#EC407A"),
    BeautySubCategory("wellness_nutrition", "Wellness & Nutrition", "#4CAF50")
)