package com.buyzz.app.screens

import com.buyzz.app.components.formatRupees
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.buyzz.app.data.CartStore
import androidx.compose.ui.draw.clip
import com.buyzz.app.components.ProductImage
import com.buyzz.app.components.animatedRupees

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CartScreen(navController: NavController) {
    val items = CartStore.items
    val primary = Color(0xFFFF4D2E)
    val green = Color(0xFF388E3C)

    Scaffold(
        containerColor = Color(0xFFF5F5F5),
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        "My Cart (${CartStore.totalCount()})",
                        fontSize = 18.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                },
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = null)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = Color.White)
            )
        },
        bottomBar = {
            if (items.isNotEmpty()) {
                Surface(shadowElevation = 12.dp, color = Color.White) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column {
                            Text("${formatRupees(CartStore.totalPrice())}", fontSize = 20.sp, fontWeight = FontWeight.Bold)
                            Text("Total amount", fontSize = 12.sp, color = Color.Gray)
                        }
                        Box(
                            modifier = Modifier
                                .background(primary, RoundedCornerShape(10.dp))
                                .clickable {
                                    navController.navigate("checkout")
                                }
                                .padding(horizontal = 36.dp, vertical = 14.dp)
                        ) {
                            Text("Place Order", color = Color.White, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }
    ) { padding ->
        if (items.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text("🛒", fontSize = 64.sp)
                    Spacer(Modifier.height(12.dp))
                    Text("Your cart is empty", fontSize = 18.sp, fontWeight = FontWeight.SemiBold)
                    Spacer(Modifier.height(4.dp))
                    Text("Add something you love", fontSize = 14.sp, color = Color.Gray)
                    Spacer(Modifier.height(20.dp))
                    Box(
                        modifier = Modifier
                            .background(primary, RoundedCornerShape(10.dp))
                            .clickable { navController.popBackStack() }
                            .padding(horizontal = 28.dp, vertical = 12.dp)
                    ) {
                        Text("Continue Shopping", color = Color.White, fontWeight = FontWeight.Bold)
                    }
                }
            }
        } else {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding),
                contentPadding = PaddingValues(12.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                if (CartStore.totalSavings() > 0) {
                    item {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(Color(0xFFE8F5E9), RoundedCornerShape(10.dp))
                                .padding(12.dp)
                        ) {
                            Text(
                                "🎉 You are saving ${formatRupees(CartStore.totalSavings())} on this order",
                                fontSize = 14.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = green
                            )
                        }
                    }
                }

                items(items, key = { it.product.id }) { cartItem ->
                    val product = cartItem.product
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(Color.White, RoundedCornerShape(12.dp))
                            .padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        ProductImage(
                            product = product,
                            modifier = Modifier
                                .size(72.dp)
                                .clip(RoundedCornerShape(10.dp))
                        )
                        Spacer(Modifier.width(12.dp))
                        Column(Modifier.weight(1f)) {
                            Text(product.name, fontSize = 14.sp, fontWeight = FontWeight.SemiBold, maxLines = 2)
                            Text(product.seller, fontSize = 12.sp, color = Color.Gray)
                            Spacer(Modifier.height(4.dp))
                            Text("${formatRupees(product.price * cartItem.qty)}", fontSize = 15.sp, fontWeight = FontWeight.Bold)
                        }
                        Spacer(Modifier.width(8.dp))
                        Row(
                            modifier = Modifier
                                .border(1.dp, primary, RoundedCornerShape(8.dp))
                                .padding(horizontal = 2.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                "−",
                                fontSize = 20.sp,
                                color = primary,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier
                                    .clickable { CartStore.setQty(product, cartItem.qty - 1) }
                                    .padding(horizontal = 10.dp, vertical = 4.dp)
                            )
                            Text(
                                "${cartItem.qty}",
                                fontSize = 15.sp,
                                fontWeight = FontWeight.Bold,
                                textAlign = TextAlign.Center,
                                modifier = Modifier.width(24.dp)
                            )
                            Text(
                                "+",
                                fontSize = 20.sp,
                                color = primary,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier
                                    .clickable { CartStore.setQty(product, cartItem.qty + 1) }
                                    .padding(horizontal = 10.dp, vertical = 4.dp)
                            )
                        }
                    }
                }

                item {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(Color.White, RoundedCornerShape(12.dp))
                            .padding(16.dp)
                    ) {
                        Text("Price Details", fontSize = 16.sp, fontWeight = FontWeight.Bold)
                        Spacer(Modifier.height(10.dp))
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text("Price (${CartStore.totalCount()} items)", fontSize = 14.sp, color = Color.Gray)
                            Text(animatedRupees(CartStore.totalPrice() + CartStore.totalSavings()), fontSize = 14.sp)
                        }
                        Spacer(Modifier.height(6.dp))
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text("Discount", fontSize = 14.sp, color = Color.Gray)
                            Text("− ${animatedRupees(CartStore.totalSavings())}", fontSize = 14.sp, color = green)
                        }
                        Spacer(Modifier.height(6.dp))
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text("Delivery", fontSize = 14.sp, color = Color.Gray)
                            Text("FREE", fontSize = 14.sp, color = green, fontWeight = FontWeight.SemiBold)
                        }
                        HorizontalDivider(Modifier.padding(vertical = 10.dp))
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text("Total Amount", fontSize = 16.sp, fontWeight = FontWeight.Bold)
                            Text(animatedRupees(CartStore.totalPrice()), fontSize = 16.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }
    }
}