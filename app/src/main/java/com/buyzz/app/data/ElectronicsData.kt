package com.buyzz.app.data

data class ElectronicsSubCategory(
    val id: String,
    val name: String,
    val colorHex: String
)

val electronicsSubCategories = listOf(
    ElectronicsSubCategory("mobiles_accessories", "Mobiles & Accessories", "#1976D2"),
    ElectronicsSubCategory("laptops_computers", "Laptops & Computers", "#1565C0"),
    ElectronicsSubCategory("audio", "Audio", "#0D47A1"),
    ElectronicsSubCategory("tv_home_theatre", "TVs & Home Theatre", "#2196F3"),
    ElectronicsSubCategory("cameras", "Cameras", "#42A5F5"),
    ElectronicsSubCategory("wearables", "Wearables", "#64B5F6"),
    ElectronicsSubCategory("gaming", "Gaming", "#0288D1"),
    ElectronicsSubCategory("computer_accessories", "Computer Accessories", "#039BE5"),
    ElectronicsSubCategory("power_chargers", "Power Banks & Chargers", "#03A9F4")
)