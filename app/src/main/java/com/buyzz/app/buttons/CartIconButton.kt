package com.buyzz.app.buttons

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ShoppingCart
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.navigation.NavController
import com.buyzz.app.data.CartStore

@Composable
fun CartIconButton(navController: NavController, tint: Color = LocalContentColor.current) {
    IconButton(onClick = {
        navController.navigate("cart") { launchSingleTop = true }
    }) {
        BadgedBox(
            badge = {
                if (CartStore.totalCount() > 0) {
                    Badge(containerColor = Color(0xFFFF4D2E)) {
                        Text("${CartStore.totalCount()}")
                    }
                }
            }
        ) {
            Icon(Icons.Filled.ShoppingCart, contentDescription = null, tint = tint)
        }
    }
}