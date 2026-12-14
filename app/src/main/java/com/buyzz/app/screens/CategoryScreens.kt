package com.buyzz.app.screens

import android.net.Uri
import androidx.compose.runtime.Composable
import androidx.navigation.NavController
import com.buyzz.app.components.CategoryHomeScreen
import com.buyzz.app.components.SubListingScreen
import com.buyzz.app.data.beautySubCategories
import com.buyzz.app.data.electronicsSubCategories
import com.buyzz.app.data.fashionSubCategories
import com.buyzz.app.data.furnitureSubCategories
import com.buyzz.app.data.grocerySubCategories
import com.buyzz.app.data.homeDecorSubCategories
import com.buyzz.app.data.toysKidsSubCategories

@Composable
private fun CategorySubScreen(navController: NavController, category: String, key: String) {
    CategoryHomeScreen(
        navController = navController,
        category = category,
        onSubClick = { s -> navController.navigate("${key}_sub_listing/${Uri.encode(s.sub)}") },
        onProductClick = { navController.navigate("product_detail/${it.id}/$key") }
    )
}

@Composable
private fun CategoryListing(navController: NavController, category: String, key: String, subName: String) {
    SubListingScreen(
        navController = navController,
        category = category,
        subName = subName,
        onProductClick = { navController.navigate("product_detail/${it.id}/$key") }
    )
}

@Composable
fun GrocerySubCategoryScreen(navController: NavController) = CategorySubScreen(navController, "Groceries", "grocery")

@Composable
fun FashionSubCategoryScreen(navController: NavController) = CategorySubScreen(navController, "Fashion", "fashion")

@Composable
fun ElectronicsSubCategoryScreen(navController: NavController) = CategorySubScreen(navController, "Electronics", "electronics")

@Composable
fun HomeDecorSubCategoryScreen(navController: NavController) = CategorySubScreen(navController, "Home & Decor", "homedecor")

@Composable
fun BeautySubCategoryScreen(navController: NavController) = CategorySubScreen(navController, "Beauty", "beauty")

@Composable
fun BikesSubCategoryScreen(navController: NavController) = CategorySubScreen(navController, "Bikes", "bikes")

@Composable
fun CarsSubCategoryScreen(navController: NavController) = CategorySubScreen(navController, "Cars", "cars")

@Composable
fun FurnitureSubCategoryScreen(navController: NavController) = CategorySubScreen(navController, "Furniture", "furniture")

@Composable
fun ToysKidsSubCategoryScreen(navController: NavController) = CategorySubScreen(navController, "Toys & Kids", "toyskids")

@Composable
fun GroceryListingScreen(navController: NavController, subCategoryId: String) =
    CategoryListing(navController, "Groceries", "grocery", grocerySubCategories.find { it.id == subCategoryId }?.name ?: subCategoryId)

@Composable
fun FashionListingScreen(navController: NavController, subCategoryId: String) =
    CategoryListing(navController, "Fashion", "fashion", fashionSubCategories.find { it.id == subCategoryId }?.name ?: subCategoryId)

@Composable
fun ElectronicsListingScreen(navController: NavController, subCategoryId: String) =
    CategoryListing(navController, "Electronics", "electronics", electronicsSubCategories.find { it.id == subCategoryId }?.name ?: subCategoryId)

@Composable
fun HomeDecorListingScreen(navController: NavController, subCategoryId: String) =
    CategoryListing(navController, "Home & Decor", "homedecor", homeDecorSubCategories.find { it.id == subCategoryId }?.name ?: subCategoryId)

@Composable
fun BeautyListingScreen(navController: NavController, subCategoryId: String) =
    CategoryListing(navController, "Beauty", "beauty", beautySubCategories.find { it.id == subCategoryId }?.name ?: subCategoryId)

@Composable
fun FurnitureListingScreen(navController: NavController, subCategoryId: String) =
    CategoryListing(navController, "Furniture", "furniture", furnitureSubCategories.find { it.id == subCategoryId }?.name ?: subCategoryId)

@Composable
fun ToysKidsListingScreen(navController: NavController, subCategoryId: String) =
    CategoryListing(navController, "Toys & Kids", "toyskids", toysKidsSubCategories.find { it.id == subCategoryId }?.name ?: subCategoryId)

@Composable
fun CarsListingScreen(navController: NavController, subCategoryId: String) =
    CategoryListing(navController, "Cars", "cars", subCategoryId)

@Composable
fun BikesListingScreen(navController: NavController, brand: String) =
    CategoryListing(navController, "Bikes", "bikes", brand)