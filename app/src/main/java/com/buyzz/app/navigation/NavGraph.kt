package com.buyzz.app.navigation

import androidx.compose.runtime.Composable
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.buyzz.app.screens.SplashScreen
import com.buyzz.app.screens.AuthChoiceScreen
import com.buyzz.app.screens.HomeScreen
import com.buyzz.app.screens.GroceryListingScreen
import androidx.navigation.navArgument
import androidx.navigation.NavType
import com.buyzz.app.screens.GrocerySubCategoryScreen
import com.buyzz.app.screens.FashionSubCategoryScreen
import com.buyzz.app.screens.FashionListingScreen
import com.buyzz.app.screens.ElectronicsSubCategoryScreen
import com.buyzz.app.screens.ElectronicsListingScreen
import com.buyzz.app.screens.HomeDecorSubCategoryScreen
import com.buyzz.app.screens.HomeDecorListingScreen
import com.buyzz.app.screens.BeautySubCategoryScreen
import com.buyzz.app.screens.BeautyListingScreen
import com.buyzz.app.screens.CarsSubCategoryScreen
import com.buyzz.app.screens.BikesSubCategoryScreen
import com.buyzz.app.screens.BikesListingScreen
import com.buyzz.app.screens.CarsListingScreen
import com.buyzz.app.screens.FurnitureSubCategoryScreen
import com.buyzz.app.screens.FurnitureListingScreen
import com.buyzz.app.screens.ToysKidsSubCategoryScreen
import com.buyzz.app.screens.ToysKidsListingScreen
import com.buyzz.app.screens.ProductDetailScreen
import com.buyzz.app.screens.CartScreen
import com.buyzz.app.screens.OrderSuccessScreen
import com.buyzz.app.screens.SearchScreen
import com.buyzz.app.screens.ProfileScreen
import com.buyzz.app.screens.EditProfileScreen
import com.buyzz.app.screens.OrdersScreen
import com.buyzz.app.screens.OrderDetailScreen
import com.buyzz.app.screens.AddressesScreen
import com.buyzz.app.screens.PrivacyPolicyScreen
import com.buyzz.app.screens.TermsScreen
import com.buyzz.app.screens.HelpScreen
import com.google.firebase.auth.FirebaseAuth
import com.buyzz.app.screens.CheckoutScreen
import com.buyzz.app.screens.WishlistScreen
import com.buyzz.app.screens.StickerAlbumScreen
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut

object Routes {
    const val SPLASH = "splash"
    const val AUTH_CHOICE = "auth_choice"
    const val SIGN_IN = "sign_in"
    const val CREATE_ACCOUNT = "create_account"
    const val HOME = "home"
    const val PROFILE = "profile"
    const val EDIT_PROFILE = "edit_profile"
    const val ORDERS = "orders"
    const val ORDER_DETAIL = "order_detail/{orderId}"
    const val ADDRESSES = "addresses"
    const val PRIVACY = "privacy"
    const val TERMS = "terms"
    const val HELP = "help"
    const val WISHLIST = "wishlist"
    const val STICKERS = "stickers"

    fun orderDetail(orderId: String) = "order_detail/$orderId"
}

@Composable
fun NavGraph(navController: NavHostController = rememberNavController()) {
    NavHost(
        navController = navController,
        startDestination = Routes.SPLASH,
        enterTransition = {
            slideInHorizontally(tween(380, easing = FastOutSlowInEasing)) { it / 4 } +
                    fadeIn(tween(380)) +
                    scaleIn(tween(380, easing = FastOutSlowInEasing), initialScale = 0.96f)
        },
        exitTransition = {
            slideOutHorizontally(tween(380, easing = FastOutSlowInEasing)) { -it / 6 } +
                    fadeOut(tween(260))
        },
        popEnterTransition = {
            slideInHorizontally(tween(380, easing = FastOutSlowInEasing)) { -it / 6 } +
                    fadeIn(tween(380))
        },
        popExitTransition = {
            slideOutHorizontally(tween(380, easing = FastOutSlowInEasing)) { it / 4 } +
                    fadeOut(tween(260)) +
                    scaleOut(tween(380, easing = FastOutSlowInEasing), targetScale = 0.96f)
        }
    ) {
        composable(Routes.SPLASH) {
            SplashScreen(onFinished = {
                val target = if (FirebaseAuth.getInstance().currentUser != null) Routes.HOME else Routes.AUTH_CHOICE
                navController.navigate(target) {
                    popUpTo(Routes.SPLASH) { inclusive = true }
                }
            })
        }
        composable(Routes.AUTH_CHOICE) {
            AuthChoiceScreen(onSignedIn = {
                navController.navigate(Routes.HOME) {
                    popUpTo(Routes.AUTH_CHOICE) { inclusive = true }
                }
            })
        }
        composable(Routes.HOME) {
            HomeScreen(navController = navController, onCategoryClick = { category ->
                when (category) {
                    "Groceries" -> navController.navigate("grocery_sub_category")
                    "Fashion" -> navController.navigate("fashion_sub_category")
                    "Electronics" -> navController.navigate("electronics_sub_category")
                    "Home & Decor" -> navController.navigate("homedecor_sub_category")
                    "Beauty" -> navController.navigate("beauty_sub_category")
                    "Bikes" -> navController.navigate("bikes_sub_category")
                    "Cars" -> navController.navigate("cars_sub_category")
                    "Furniture" -> navController.navigate("furniture_sub_category")
                    "Toys & Kids" -> navController.navigate("toyskids_sub_category")
                }
            })
        }
        composable("search") {
            SearchScreen(navController)
        }
        composable("grocery_sub_category") {
            GrocerySubCategoryScreen(navController)
        }
        composable(
            route = "grocery_sub_listing/{subCategoryId}",
            arguments = listOf(navArgument("subCategoryId") { type = NavType.StringType })
        ) { backStackEntry ->
            val subCategoryId = backStackEntry.arguments?.getString("subCategoryId") ?: ""
            GroceryListingScreen(navController = navController, subCategoryId = subCategoryId)
        }
        composable("fashion_sub_category") {
            FashionSubCategoryScreen(navController)
        }
        composable(
            route = "fashion_sub_listing/{subCategoryId}",
            arguments = listOf(navArgument("subCategoryId") { type = NavType.StringType })
        ) { backStackEntry ->
            val subCategoryId = backStackEntry.arguments?.getString("subCategoryId") ?: ""
            FashionListingScreen(navController = navController, subCategoryId = subCategoryId)
        }
        composable("electronics_sub_category") {
            ElectronicsSubCategoryScreen(navController)
        }
        composable(
            "electronics_sub_listing/{subCategoryId}",
            arguments = listOf(navArgument("subCategoryId") { type = NavType.StringType })
        ) { backStackEntry ->
            val subCategoryId = backStackEntry.arguments?.getString("subCategoryId") ?: ""
            ElectronicsListingScreen(navController, subCategoryId)
        }
        composable("homedecor_sub_category") {
            HomeDecorSubCategoryScreen(navController)
        }
        composable(
            "homedecor_sub_listing/{subCategoryId}",
            arguments = listOf(navArgument("subCategoryId") { type = NavType.StringType })
        ) { backStackEntry ->
            val subCategoryId = backStackEntry.arguments?.getString("subCategoryId") ?: ""
            HomeDecorListingScreen(navController, subCategoryId)
        }
        composable("beauty_sub_category") {
            BeautySubCategoryScreen(navController)
        }
        composable(
            "beauty_sub_listing/{subCategoryId}",
            arguments = listOf(navArgument("subCategoryId") { type = NavType.StringType })
        ) { backStackEntry ->
            val subCategoryId = backStackEntry.arguments?.getString("subCategoryId") ?: ""
            BeautyListingScreen(navController, subCategoryId)
        }
        composable("bikes_sub_category") {
            BikesSubCategoryScreen(navController)
        }
        composable(
            "bikes_sub_listing/{brand}",
            arguments = listOf(navArgument("brand") { type = NavType.StringType })
        ) { backStackEntry ->
            val brand = backStackEntry.arguments?.getString("brand") ?: ""
            BikesListingScreen(navController, brand)
        }
        composable("cars_sub_category") {
            CarsSubCategoryScreen(navController)
        }
        composable(
            "cars_sub_listing/{subCategoryId}",
            arguments = listOf(navArgument("subCategoryId") { type = NavType.StringType })
        ) { backStackEntry ->
            val subCategoryId = backStackEntry.arguments?.getString("subCategoryId") ?: ""
            CarsListingScreen(navController, subCategoryId)
        }
        composable("furniture_sub_category") {
            FurnitureSubCategoryScreen(navController)
        }
        composable(
            "furniture_sub_listing/{subCategoryId}",
            arguments = listOf(navArgument("subCategoryId") { type = NavType.StringType })
        ) { backStackEntry ->
            val subCategoryId = backStackEntry.arguments?.getString("subCategoryId") ?: ""
            FurnitureListingScreen(navController, subCategoryId)
        }
        composable("toyskids_sub_category") {
            ToysKidsSubCategoryScreen(navController)
        }
        composable(
            "toyskids_sub_listing/{subCategoryId}",
            arguments = listOf(navArgument("subCategoryId") { type = NavType.StringType })
        ) { backStackEntry ->
            val subCategoryId = backStackEntry.arguments?.getString("subCategoryId") ?: ""
            ToysKidsListingScreen(navController, subCategoryId)
        }
        composable(
            "product_detail/{productId}/{categoryKey}",
            arguments = listOf(
                navArgument("productId") { type = NavType.StringType },
                navArgument("categoryKey") { type = NavType.StringType }
            )
        ) { entry ->
            ProductDetailScreen(
                navController,
                entry.arguments?.getString("productId") ?: "",
                entry.arguments?.getString("categoryKey") ?: "grocery"
            )
        }
        composable("cart") {
            CartScreen(navController)
        }
        composable(Routes.STICKERS) {
            StickerAlbumScreen(navController)
        }
        composable(Routes.WISHLIST) {
            WishlistScreen(navController)
        }
        composable("checkout") {
            CheckoutScreen(navController)
        }
        composable("order_success") {
            OrderSuccessScreen(navController)
        }
        composable(Routes.PROFILE) {
            ProfileScreen(navController)
        }
        composable(Routes.EDIT_PROFILE) {
            EditProfileScreen(navController)
        }
        composable(Routes.ORDERS) {
            OrdersScreen(navController)
        }
        composable(
            route = Routes.ORDER_DETAIL,
            arguments = listOf(navArgument("orderId") { type = NavType.StringType })
        ) { entry ->
            OrderDetailScreen(navController, entry.arguments?.getString("orderId") ?: "")
        }
        composable(Routes.ADDRESSES) {
            AddressesScreen(navController)
        }
        composable(Routes.PRIVACY) {
            PrivacyPolicyScreen(navController)
        }
        composable(Routes.TERMS) {
            TermsScreen(navController)
        }
        composable(Routes.HELP) {
            HelpScreen(navController)
        }
    }
}