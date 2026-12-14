package com.buyzz.app.screens

import com.buyzz.app.components.categoryKeyFor

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.buyzz.app.components.AddressBar
import com.buyzz.app.components.formatRupees
import com.buyzz.app.data.CartStore
import com.buyzz.app.data.UserDataStore
import androidx.compose.foundation.clickable
import androidx.compose.foundation.lazy.LazyRow
import com.buyzz.app.components.ProductImage
import com.buyzz.app.data.CatalogLoader
import com.buyzz.app.data.CouponStore
import androidx.compose.foundation.border
import com.buyzz.app.components.animatedRupees
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CheckoutScreen(navController: NavController) {
    val context = LocalContext.current
    val items = CartStore.checkoutItems()

    fun placeOrderAndFinish() {
        val orderDiscount = CouponStore.discount(CouponStore.applied, items.sumOf { it.product.price * it.qty })
        UserDataStore.placeOrder(items, orderDiscount)
        com.buyzz.app.data.RewardStore.orderPlaced(items.sumOf { it.product.price * it.qty } - orderDiscount)
        CouponStore.applied = null
        if (CartStore.buyNowItem != null) CartStore.buyNowItem = null else CartStore.clear()
        navController.navigate("order_success") {
            popUpTo("home") { inclusive = false }
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Checkout", fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    IconButton(onClick = {
                        CartStore.buyNowItem = null
                        navController.popBackStack()
                    }) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = null)
                    }
                }
            )
        },
        bottomBar = {
            Surface(shadowElevation = 12.dp, color = Color.White) {
                Column(modifier = Modifier.padding(16.dp)) {
                    val hasAddress = UserDataStore.selectedAddress() != null

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(
                                formatRupees(CartStore.checkoutTotal() - CouponStore.discount(CouponStore.applied, CartStore.checkoutTotal())),
                                fontSize = 18.sp,
                                fontWeight = FontWeight.Bold
                            )
                            Text("Total amount", fontSize = 12.sp, color = Color.Gray)
                        }
                        Button(onClick = { placeOrderAndFinish() }, enabled = hasAddress && items.isNotEmpty(), shape = RoundedCornerShape(10.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFFF4D2E))
                        ) {
                            Text("Place Order", color = Color.White, fontWeight = FontWeight.Bold)
                        }
                    }

                    if (!hasAddress) {
                        Text(
                            "Add a delivery address to continue",
                            fontSize = 12.sp,
                            color = Color(0xFFD32F2F),
                            modifier = Modifier.padding(top = 6.dp)
                        )
                    }
                }
            }
        }
    ) { padding ->
        LazyColumn(
            modifier = Modifier.fillMaxSize().padding(padding),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            item {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .border(1.dp, Color(0xFFE9E5F5), RoundedCornerShape(12.dp)).background(Color(0xFFFCFBFF), RoundedCornerShape(12.dp))
                        .padding(14.dp)
                ) {
                    Text("Deliver to", fontSize = 14.sp, fontWeight = FontWeight.Bold, color = Color(0xFF1B2A4E))
                    Spacer(Modifier.height(6.dp))
                    AddressBar()
                }
            }
            item {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .border(1.dp, Color(0xFFE9E5F5), RoundedCornerShape(12.dp)).background(Color(0xFFFCFBFF), RoundedCornerShape(12.dp))
                        .padding(14.dp)
                ) {
                    Text("Order Summary", fontSize = 14.sp, fontWeight = FontWeight.Bold, color = Color(0xFF1B2A4E))
                    Spacer(Modifier.height(10.dp))
                    items.forEach { cartItem ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 4.dp),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                "${cartItem.product.name} x ${cartItem.qty}",
                                fontSize = 13.sp,
                                modifier = Modifier.weight(1f)
                            )
                            Text(
                                formatRupees(cartItem.product.price * cartItem.qty),
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Medium
                            )
                        }
                    }
                }
            }
            item {
                val days = items.maxOfOrNull { it.product.deliveryDays } ?: 0
                val arrival = java.time.LocalDate.now().plusDays(days.toLong())
                    .format(java.time.format.DateTimeFormatter.ofPattern("EEE, d MMM", java.util.Locale.ENGLISH))
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .border(1.dp, Color(0xFFE9E5F5), RoundedCornerShape(12.dp)).background(Color(0xFFFCFBFF), RoundedCornerShape(12.dp))
                        .padding(14.dp)
                ) {
                    Text("Delivery", fontSize = 14.sp, fontWeight = FontWeight.Bold, color = Color(0xFF1B2A4E))
                    Spacer(Modifier.height(10.dp))
                    Text(
                        if (days > 0) "Arriving by $arrival" else "Arriving soon",
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Medium
                    )
                    Spacer(Modifier.height(4.dp))
                    Text("Free delivery on this order", fontSize = 12.sp, color = Color(0xFF2E9E5B))
                    Spacer(Modifier.height(4.dp))
                    Text("Easy returns on eligible items", fontSize = 12.sp, color = Color(0xFF555555))
                }
            }
            item {
                val payNow = items.sumOf { it.product.price * it.qty }
                var codeInput by remember { mutableStateOf("") }
                var couponError by remember { mutableStateOf("") }
                var couponOpen by remember { mutableStateOf(false) }
                val applied = CouponStore.applied
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .border(1.dp, Color(0xFFE9E5F5), RoundedCornerShape(12.dp)).background(Color(0xFFFCFBFF), RoundedCornerShape(12.dp))
                        .padding(14.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth().clickable { couponOpen = !couponOpen },
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("Coupons", fontSize = 14.sp, fontWeight = FontWeight.Bold, color = Color(0xFF1B2A4E))
                        Text(
                            if (applied != null) "" else if (couponOpen) "Hide" else "View offers",
                            fontSize = 13.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = Color(0xFF1B2A4E)
                        )
                    }
                    if (couponOpen || applied != null) Spacer(Modifier.height(10.dp))
                    if (!couponOpen && applied == null) {
                    } else if (applied != null) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column {
                                Text("Applied: " + applied.code, fontSize = 13.sp, fontWeight = FontWeight.Bold, color = Color(0xFF2E7D32))
                                Text(
                                    "You save " + formatRupees(CouponStore.discount(applied, payNow)),
                                    fontSize = 12.sp,
                                    color = Color(0xFF388E3C)
                                )
                            }
                            Text(
                                "Remove",
                                fontSize = 13.sp,
                                color = Color(0xFFD32F2F),
                                fontWeight = FontWeight.SemiBold,
                                modifier = Modifier.clickable { CouponStore.applied = null }
                            )
                        }
                    } else {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            OutlinedTextField(
                                value = codeInput,
                                onValueChange = {
                                    codeInput = it.uppercase()
                                    couponError = ""
                                },
                                placeholder = { Text("Enter coupon code") },
                                singleLine = true,
                                modifier = Modifier.weight(1f)
                            )
                            Spacer(Modifier.width(8.dp))
                            Button(
                                onClick = {
                                    val e = CouponStore.check(codeInput, payNow)
                                    if (e == null) CouponStore.applied = CouponStore.find(codeInput) else couponError = e
                                },
                                shape = RoundedCornerShape(10.dp),
                                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFFF4D2E))
                            ) {
                                Text("Apply", color = Color.White, fontWeight = FontWeight.Bold)
                            }
                        }
                        if (couponError.isNotEmpty()) {
                            Spacer(Modifier.height(6.dp))
                            Text(couponError, fontSize = 12.sp, color = Color(0xFFD32F2F))
                        }
                        Spacer(Modifier.height(10.dp))
                        CouponStore.all.forEach { c ->
                            val eligible = payNow >= c.minOrder
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 4.dp)
                                    .background(Color.White, RoundedCornerShape(10.dp))
                                    .padding(12.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(Modifier.weight(1f)) {
                                    Text(
                                        c.code,
                                        fontSize = 13.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = if (eligible) Color(0xFF1A1A1A) else Color(0xFFBDBDBD)
                                    )
                                    Text(
                                        c.title,
                                        fontSize = 12.sp,
                                        color = if (eligible) Color(0xFF555555) else Color(0xFFBDBDBD)
                                    )
                                    if (!eligible) {
                                        Text(
                                            "Add " + formatRupees(c.minOrder - payNow) + " more to unlock",
                                            fontSize = 11.sp,
                                            color = Color(0xFFBDBDBD)
                                        )
                                    }
                                }
                                Spacer(Modifier.width(8.dp))
                                Text(
                                    "APPLY",
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = if (eligible) Color(0xFF00897B) else Color(0xFFBDBDBD),
                                    modifier = Modifier
                                        .clickable(enabled = eligible) { CouponStore.applied = c }
                                        .padding(8.dp)
                                )
                            }
                        }
                    }
                }
            }
            item {
                val mrpTotal = items.sumOf { it.product.originalPrice * it.qty }
                val payTotal = items.sumOf { it.product.price * it.qty }
                val countTotal = items.sumOf { it.qty }
                val couponOff = CouponStore.discount(CouponStore.applied, payTotal)
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .border(1.dp, Color(0xFFE9E5F5), RoundedCornerShape(12.dp)).background(Color(0xFFFCFBFF), RoundedCornerShape(12.dp))
                        .padding(14.dp)
                ) {
                    Text("Price Details", fontSize = 14.sp, fontWeight = FontWeight.Bold, color = Color(0xFF1B2A4E))
                    Spacer(Modifier.height(10.dp))
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text("Price ($countTotal items)", fontSize = 13.sp)
                        Text(animatedRupees(mrpTotal), fontSize = 13.sp)
                    }
                    Spacer(Modifier.height(8.dp))
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text("Discount", fontSize = 13.sp)
                        Text("- " + animatedRupees(mrpTotal - payTotal), fontSize = 13.sp, color = Color(0xFF388E3C))
                    }
                    Spacer(Modifier.height(8.dp))
                    if (couponOff > 0) {
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text("Coupon (" + (CouponStore.applied?.code ?: "") + ")", fontSize = 13.sp)
                            Text("- " + animatedRupees(couponOff), fontSize = 13.sp, color = Color(0xFF388E3C))
                        }
                        Spacer(Modifier.height(8.dp))
                    }
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text("Delivery", fontSize = 13.sp)
                        Text("Free", fontSize = 13.sp, color = Color(0xFF388E3C))
                    }
                    Spacer(Modifier.height(10.dp))
                    HorizontalDivider()
                    Spacer(Modifier.height(10.dp))
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text("Total Amount", fontSize = 14.sp, fontWeight = FontWeight.Bold)
                        Text(animatedRupees(payTotal - couponOff), fontSize = 14.sp, fontWeight = FontWeight.Bold)
                    }
                    if (mrpTotal > payTotal - couponOff) {
                        Spacer(Modifier.height(10.dp))
                        Text(
                            "You will save " + animatedRupees(mrpTotal - payTotal + couponOff) + " on this order",
                            fontSize = 12.sp,
                            color = Color(0xFF388E3C),
                            fontWeight = FontWeight.Medium
                        )
                    }
                }
            }
            item {
                val first = items.firstOrNull()?.product
                val more by produceState(emptyList<com.buyzz.app.data.Product>(), first?.id) {
                    if (first != null) {
                        val ids = items.map { it.product.id }.toSet()
                        value = CatalogLoader.loadSub(context, first.category, first.subCategory)
                            .filter { it.id !in ids }
                            .shuffled()
                            .take(10)
                    }
                }
                if (more.isNotEmpty()) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .border(1.dp, Color(0xFFE9E5F5), RoundedCornerShape(12.dp)).background(Color(0xFFFCFBFF), RoundedCornerShape(12.dp))
                            .padding(14.dp)
                    ) {
                        Text("You may also like", fontSize = 14.sp, fontWeight = FontWeight.Bold, color = Color(0xFF1B2A4E))
                        Spacer(Modifier.height(10.dp))
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            items(more) { p ->
                                Column(
                                    modifier = Modifier
                                        .width(130.dp)
                                        .clickable {
                                            CartStore.buyNowItem = null
                                            navController.navigate("product_detail/${p.id}/${categoryKeyFor(p.category)}")
                                        }
                                ) {
                                    ProductImage(
                                        product = p,
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .aspectRatio(3f / 4f)
                                            .background(Color(0xFFF5F5F5), RoundedCornerShape(10.dp))
                                    )
                                    Spacer(Modifier.height(6.dp))
                                    Text(p.name, fontSize = 12.sp, maxLines = 2, fontWeight = FontWeight.Medium)
                                    Text(formatRupees(p.price), fontSize = 13.sp, fontWeight = FontWeight.Bold)
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}