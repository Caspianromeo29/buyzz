package com.buyzz.app.data

data class ToysKidsSubCategory(
    val id: String,
    val name: String,
    val colorHex: String
)

val toysKidsSubCategories = listOf(
    ToysKidsSubCategory("building_construction", "Building & Construction", "#FF7043"),
    ToysKidsSubCategory("rc_vehicles", "RC & Vehicles", "#FF5722"),
    ToysKidsSubCategory("soft_toys", "Soft Toys", "#FFAB91"),
    ToysKidsSubCategory("dolls_doll_houses", "Dolls & Doll Houses", "#FF80AB"),
    ToysKidsSubCategory("educational_stem", "Educational & STEM Toys", "#42A5F5"),
    ToysKidsSubCategory("outdoor_sports_toys", "Outdoor & Sports Toys", "#66BB6A"),
    ToysKidsSubCategory("board_games_puzzles", "Board Games & Puzzles", "#AB47BC"),
    ToysKidsSubCategory("art_craft", "Art & Craft", "#FFCA28"),
    ToysKidsSubCategory("baby_toys", "Baby Toys", "#4DD0E1")
)