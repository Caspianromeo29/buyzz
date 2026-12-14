package com.buyzz.app.data

data class GrocerySubCategory(
    val id: String,
    val name: String,
    val colorHex: String
)

val grocerySubCategories = listOf(
    GrocerySubCategory("fresh_veg", "Fresh Vegetables", "#4CAF50"),
    GrocerySubCategory("fruits", "Fruits", "#FF9800"),
    GrocerySubCategory("dairy_bread_eggs", "Dairy, Bread & Eggs", "#03A9F4"),
    GrocerySubCategory("meat_fish", "Meat & Fish", "#E53935"),
    GrocerySubCategory("staples", "Atta, Rice & Dals", "#8D6E63"),
    GrocerySubCategory("besan_sattu", "Besan & Sattu", "#FBC02D"),
    GrocerySubCategory("spices", "Spices & Masalas", "#D84315"),
    GrocerySubCategory("oil_ghee", "Oil & Ghee", "#F9A825"),
    GrocerySubCategory("snacks", "Snacks & Munchies", "#AB47BC"),
    GrocerySubCategory("bakery", "Bakery & Biscuits", "#6D4C41"),
    GrocerySubCategory("beverages", "Beverages", "#00897B"),
    GrocerySubCategory("kitchen_utensils", "Kitchen & Utensils", "#607D8B")
)